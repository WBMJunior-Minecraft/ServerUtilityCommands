#!/usr/bin/env bash
# Uploads each release jar in a folder to Modrinth as its own version.
#
# Usage: modrinth-publish.sh <jar-folder> <changelog-file>
#
# Environment:
#   MOD_ID             jar prefix, e.g. serverutilitycommands
#   MODRINTH_PROJECT   Modrinth slug or id, e.g. server-utility-commands
#   VERSION            mod version, e.g. 1.0.0
#   VERSION_TYPE       release, beta or alpha
#   DRY_RUN            "true" to only print what would be uploaded
#   MODRINTH_TOKEN     Modrinth personal access token; without it the run is a dry run
#   FABRIC_DEPENDS     space-separated Modrinth slugs the Fabric jar requires (default: fabric-api)
#   NEOFORGE_DEPENDS   space-separated Modrinth slugs the NeoForge jar requires (default: none)
#
# Jars must be named <MOD_ID>-<loader>-<minecraft>-<VERSION>.jar, which is what the
# Gradle build makes. Each jar is listed on Modrinth for every released Minecraft
# version in its minor line (the 26.1.2 jar covers 26.1, 26.1.1 and 26.1.2), because
# that is the range the jar itself declares. Versions already on Modrinth are skipped,
# so the job can be re-run safely.
set -euo pipefail

jar_dir="$1"
changelog_file="$2"
api="https://api.modrinth.com/v2"
ua="ServerUtilityCommands-release-workflow (github.com/${GITHUB_REPOSITORY:-unknown})"
fabric_depends="${FABRIC_DEPENDS-fabric-api}"
neoforge_depends="${NEOFORGE_DEPENDS-}"
summary="${GITHUB_STEP_SUMMARY:-/dev/stdout}"

if [[ "${DRY_RUN}" != "true" && -z "${MODRINTH_TOKEN:-}" ]]; then
  echo "::warning::The MODRINTH_TOKEN secret isn't set, so nothing was uploaded to Modrinth. Add it and re-run this job."
  DRY_RUN=true
fi

get() {
  curl -sS --fail-with-body --retry 3 -H "User-Agent: ${ua}" "$api$1"
}

project_id="$(get "/project/${MODRINTH_PROJECT}" | jq -r '.id')"
echo "Modrinth project ${MODRINTH_PROJECT} is ${project_id}"

dep_json() {
  local slugs="$1" out="[]" id
  for slug in $slugs; do
    id="$(get "/project/${slug}" | jq -r '.id')"
    out="$(jq -c --arg id "$id" '. + [{project_id: $id, dependency_type: "required"}]' <<<"$out")"
  done
  echo "$out"
}
fabric_deps="$(dep_json "$fabric_depends")"
neoforge_deps="$(dep_json "$neoforge_depends")"

game_versions_all="$(get "/tag/game_version")"
existing="$(get "/project/${project_id}/version" | jq -r '.[].version_number')"

{
  echo "### Modrinth ($([[ "${DRY_RUN}" == "true" ]] && echo "dry run, nothing uploaded" || echo "publishing"))"
  echo
  echo "| Jar | Modrinth version | Loader | Game versions | Result |"
  echo "|---|---|---|---|---|"
} >>"$summary"

shopt -s nullglob
jars=("$jar_dir"/"${MOD_ID}"-*-"${VERSION}".jar)
if (( ${#jars[@]} == 0 )); then
  echo "::error::No ${MOD_ID}-*-${VERSION}.jar files in ${jar_dir}"
  exit 1
fi

failed=0
for jar in "${jars[@]}"; do
  name="$(basename "$jar")"
  rest="${name#"${MOD_ID}"-}"
  loader="${rest%%-*}"
  rest="${rest#"${loader}"-}"
  mc="${rest%-"${VERSION}".jar}"
  minor="$(cut -d. -f1-2 <<<"$mc")"

  case "$loader" in
    fabric) deps="$fabric_deps"; loader_name="Fabric" ;;
    neoforge) deps="$neoforge_deps"; loader_name="NeoForge" ;;
    *) echo "::error::Unknown loader in ${name}"; exit 1 ;;
  esac

  game_versions="$(jq -c --arg minor "$minor" '
      [ .[] | select(.version_type == "release")
            | select(.version == $minor or (.version | startswith($minor + "."))) | .version ]
      | sort_by(split(".") | map(tonumber? // 0))' <<<"$game_versions_all")"
  if ! jq -e --arg mc "$mc" 'index($mc) != null' <<<"$game_versions" >/dev/null; then
    echo "::error::Modrinth doesn't list Minecraft ${mc} as a release yet, so ${name} can't be tagged with it."
    failed=1
    continue
  fi

  version_number="${VERSION}+${minor}-${loader}"
  data="$(jq -n \
    --arg name "${VERSION} for ${loader_name} ${minor}" \
    --arg version_number "$version_number" \
    --rawfile changelog "$changelog_file" \
    --argjson game_versions "$game_versions" \
    --arg version_type "$VERSION_TYPE" \
    --arg loader "$loader" \
    --arg project_id "$project_id" \
    --argjson dependencies "$deps" \
    '{name: $name, version_number: $version_number, changelog: $changelog,
      dependencies: $dependencies, game_versions: $game_versions,
      version_type: $version_type, loaders: [$loader], featured: false,
      status: "listed", project_id: $project_id,
      file_parts: ["file"], primary_file: "file"}')"

  gv_text="$(jq -r 'join(", ")' <<<"$game_versions")"
  if grep -qxF "$version_number" <<<"$existing"; then
    result="already on Modrinth, skipped"
  elif [[ "${DRY_RUN}" == "true" ]]; then
    result="would upload"
    echo "Would upload ${name}:"
    jq 'del(.changelog)' <<<"$data"
  else
    data_file="$(mktemp)"
    printf '%s' "$data" >"$data_file"
    if curl -sS --fail-with-body -X POST "$api/version" \
        -H "User-Agent: ${ua}" \
        -H "Authorization: ${MODRINTH_TOKEN}" \
        -F "data=<${data_file};type=application/json" \
        -F "file=@${jar};type=application/java-archive;filename=${name}" \
        -o response.json; then
      result="uploaded"
    else
      echo "::error::Modrinth refused ${name}: $(cat response.json 2>/dev/null)"
      result="failed"
      failed=1
    fi
    rm -f "$data_file" response.json
  fi
  echo "| ${name} | ${version_number} | ${loader_name} | ${gv_text} | ${result} |" >>"$summary"
  echo "${name}: ${result}"
done

exit "$failed"
