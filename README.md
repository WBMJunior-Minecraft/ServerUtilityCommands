# Server Utility Commands

Homes, teleport requests and server management commands for Minecraft 26.x, on Fabric and NeoForge. Only the server needs the mod; players join with a vanilla client.

## Commands

| Command | What it does |
| --- | --- |
| `/sethome [name]` | Saves a home where you stand (up to 5, default name `home`) |
| `/home [name]` | Teleports to a home. With one home, `/home` is enough |
| `/delhome <name>` | Deletes a home |
| `/homes` | Lists your homes; click one to go there |
| `/back` | Returns to where you were before your last teleport or death |
| `/tpa <player>` | Asks to teleport to a player |
| `/tpahere <player>` | Asks a player to teleport to you |
| `/tpaccept [player]` | Accepts a request (the newest one if no name is given) |
| `/tpdeny [player]` | Denies a request |
| `/tpacancel` | Cancels the request you sent |
| `/spawn` | Teleports to the server spawn |
| `/warp [name]` | Teleports to a warp; with no name, lists them |
| `/warps` | Lists the warps; click one to go there |

### Operator commands

| Command | What it does |
| --- | --- |
| `/setspawn` | Sets where `/spawn` goes (doesn't change the world spawn) |
| `/setwarp <name>` / `/delwarp <name>` | Creates or removes a warp |
| `/invsee <player>` | Opens a player's inventory, armor and offhand to view and edit |
| `/endersee <player>` | Opens a player's ender chest to view and edit |
| `/vanish` (or `/v`) | Hides you from players who aren't operators, with a fake leave message; ends when you log out |
| `/socialspy` | Shows you a copy of every `/msg` between other players |

Requests expire after 60 seconds, or when either player leaves. Player data is saved in `world/serverutilitycommands/players/<uuid>.json`, and spawn and warps in `world/serverutilitycommands/server.json`.

Operator commands need permission level 2 (`/op`).

## Supported versions

Minecraft 26.1.x, 26.2, 26.3 and 26.4, each on Fabric (with Fabric API) and NeoForge.

## Building

Java 25 is required. Pick the Minecraft version with `-Pmc`:

```
./gradlew build -Pmc=26.3
```

Jars land in `fabric/build/libs` and `neoforge/build/libs`. The per-version dependency numbers live in `versions/<mc>.properties`.

The build setup is based on [jaredlll08/MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template) (CC0).
