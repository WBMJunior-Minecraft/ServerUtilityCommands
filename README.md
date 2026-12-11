# Server Utility Commands

Homes, teleport requests and server management commands for Minecraft 26.x, on Fabric and NeoForge. Only the server needs the mod; players join with a vanilla client.

## Commands

| Command | What it does |
| --- | --- |
| `/sethome [name]` | Saves a home where you stand (up to 5 by default, default name `home`) |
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
| `/rtp` (or `/wild`) | Teleports you to a random safe spot in this world (not the Nether). Players wait 5 minutes between uses unless they have `rtp.nocooldown` (operators do) |
| `/afk` | Marks you as away. Players idle for 5 minutes are marked by themselves, and moving clears it. AFK players show `[AFK]` in the tab list |

### Operator commands

| Command | What it does |
| --- | --- |
| `/setspawn` | Sets where `/spawn` goes (doesn't change the world spawn) |
| `/setwarp <name>` / `/delwarp <name>` | Creates or removes a warp |
| `/invsee <player>` | Opens a player's inventory, armor and offhand to view and edit |
| `/endersee <player>` | Opens a player's ender chest to view and edit |
| `/curiosee <player>` | NeoForge with [Curios](https://modrinth.com/mod/curios) only: opens a player's accessory slots to view and edit |
| `/vanish` (or `/v`) | Hides you from players who aren't operators, with a fake leave message. If you log out vanished, you come back vanished with no join message |
| `/socialspy` | Shows you a copy of every `/msg` between other players |
| `/admin [player]` | Opens the admin dashboard (see below), or one player's panel |
| `/mute <players> [length] [reason]` | Stops players from chatting, using `/me` and sending `/msg`. Length like `30m`, `2h`, `1d` or `1h30m`; leave it out (or use `perm`) for no end. Works on offline players and lasts through restarts |
| `/unmute <players>` / `/mutelist` | Lifts a mute, or lists everyone muted with an Unmute button |
| `/warn <players> <reason>` | Gives a warning, kept on record |
| `/warnings <player>` / `/delwarn <player> <number>` | Lists a player's warnings, or deletes one |
| `/freeze <players>` / `/unfreeze <players>` | Holds players in place until unfrozen, even across log-outs |
| `/whois <player>` | Health, game mode, location, ping, address, play time, mute, warnings, first and last seen |
| `/seen <player>` | When a player was last online |
| `/heal [players]` / `/feed [players]` | Restores health, or hunger and saturation |
| `/fly [player]` / `/god [player]` | Toggles flight, or being unable to take damage |
| `/nick <nickname>` / `/nick off` | Sets your display name in chat and the tab list. `&` color codes work, like `&cRed` |
| `/setnick <player> <nickname>` / `/setnick <player> off` | Sets someone else's nickname |
| `/broadcast <message>` | Sends an announcement to every player |
| `/suc reload` | Rereads the config file (needs level 3) |

### Admin dashboard

`/admin` opens a chest-style menu that works with vanilla clients:

- **Server status:** ticks per second, milliseconds per tick, memory, players and uptime, updated every second.
- **Players:** every online player as their head. Clicking one opens their panel, with buttons to teleport to them or bring them over, open their inventory or ender chest, heal, feed, switch game mode, toggle flight and god mode, freeze, mute (left click 10 minutes, right click 1 hour, shift-click no end) or unmute, and start a warn, kick, ban or nickname in chat.
- **Muted players:** everyone muted, online or not; click to unmute.
- **Warps:** click to teleport; shift-click to delete.
- **World:** day, night, clear weather, rain and thunder, and a broadcast button.

Requests expire after 60 seconds, or when either player leaves. Player data (homes, warnings, nickname, freeze, first and last seen) is saved in `world/serverutilitycommands/players/<uuid>.json`, and spawn, warps and mutes in `world/serverutilitycommands/server.json`.

## Permissions

Every command has a permission node, `serverutilitycommands.command.<name>`, like `serverutilitycommands.command.fly` or `serverutilitycommands.command.warp.manage`. With a permissions mod such as [LuckPerms](https://luckperms.net), give or take any node from any group. Without one, each node needs the op level set for it in the config file: 0 for everyone's commands, 2 (`/op`) for the operator commands, and 3 for `/suc reload` and unlimited homes.

On Fabric, LuckPerms is read through fabric-permissions-api, which LuckPerms includes. On NeoForge, the nodes are registered with NeoForge's permission API.

Nodes that aren't commands: `vanish.see` (see vanished players), `rtp.nocooldown` (skip the `/rtp` wait) and `home.unlimited` (ignore the home limit).

## Config file

`config/serverutilitycommands.json` is written the first time the server starts, with every setting at its default. Change it and run `/suc reload`, or restart.

| Setting | Default | What it does |
| --- | --- | --- |
| `homes.max` | 5 | Homes per player. 0 turns homes off |
| `teleportRequests.timeoutSeconds` | 60 | How long `/tpa` and `/tpahere` requests last |
| `randomTeleport.cooldownSeconds` | 300 | Wait between `/rtp` uses |
| `randomTeleport.maxRadius` | 10000 | The farthest `/rtp` goes from the world's center; the world border also limits it |
| `afk.autoAfkMinutes` | 5 | Idle time before someone is marked AFK. 0 turns this off |
| `nicknames.maxLength` | 24 | Longest nickname, not counting color codes |
| `vanish.lastsThroughLogout` | true | Whether vanished players come back vanished |
| `messages.broadcastPrefix` | `[Broadcast] ` | The text before `/broadcast` messages |
| `permissionLevels` | every node | The op level each node needs when no permissions mod decides |
| `disabledCommands` | none | Node names to switch off for everyone, like `"rtp"` or `"nick"` |

## Supported versions

Minecraft 26.1.x, 26.2, 26.3 and 26.4, each on Fabric (with Fabric API) and NeoForge.

## Building

Java 25 is required. Pick the Minecraft version with `-Pmc`:

```
./gradlew build -Pmc=26.3
```

Jars land in `fabric/build/libs` and `neoforge/build/libs`. The per-version dependency numbers live in `versions/<mc>.properties`.

The build setup is based on [jaredlll08/MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template) (CC0).
