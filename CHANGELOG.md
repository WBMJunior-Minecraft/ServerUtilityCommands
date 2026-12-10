# Changelog

## 1.0.0 (unreleased)

Rewritten for Minecraft 26.x, with Fabric and NeoForge builds from one codebase.

### Fixed
- The server no longer crashes when a teleport request expires.
- `/home` works after dying or leaving the End, and players who never set a home no longer get one at 0, 0, 0.
- `/tpaccept` only accepts requests that were sent to you.
- `/tpahere` now moves the accepting player to the requester.
- `/tpacancel` no longer errors when the other player is offline.
- The mod's source link now points at this repository.

### Changed
- Teleport requests last 60 seconds instead of 10, and end if either player leaves.
- Accept and Deny buttons in chat.
- Multiple named homes (up to 5), `/homes` list, `/delhome`.
- New `/back` command.

### Added
- `/spawn` and `/setspawn`.
- Warps: `/warp`, `/warps`, `/setwarp`, `/delwarp`.
- `/invsee` and `/endersee` for operators.
- `/vanish` for operators: hidden from the tab list and from other players, with fake leave and join messages.
- `/socialspy` for operators.
- Homes saved by the 1.20.1 version are not carried over.
