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
| `/rtp` (or `/wild`) | Teleports you to a random safe spot in this world (not the Nether). Players who aren't operators wait 5 minutes between uses |
| `/afk` | Marks you as away. Players idle for 5 minutes are marked by themselves, and moving clears it. AFK players show `[AFK]` in the tab list |

### Operator commands

| Command | What it does |
| --- | --- |
| `/setspawn` | Sets where `/spawn` goes (doesn't change the world spawn) |
| `/setwarp <name>` / `/delwarp <name>` | Creates or removes a warp |
| `/invsee <player>` | Opens a player's inventory, armor and offhand to view and edit |
| `/endersee <player>` | Opens a player's ender chest to view and edit |
| `/vanish` (or `/v`) | Hides you from players who aren't operators, with a fake leave message; ends when you log out |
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

### Admin dashboard

`/admin` opens a chest-style menu that works with vanilla clients:

- **Server status:** ticks per second, milliseconds per tick, memory, players and uptime, updated every second.
- **Players:** every online player as their head. Clicking one opens their panel, with buttons to teleport to them or bring them over, open their inventory or ender chest, heal, feed, switch game mode, toggle flight and god mode, freeze, mute (left click 10 minutes, right click 1 hour, shift-click no end) or unmute, and start a warn, kick, ban or nickname in chat.
- **Muted players:** everyone muted, online or not; click to unmute.
- **Warps:** click to teleport; shift-click to delete.
- **World:** day, night, clear weather, rain and thunder, and a broadcast button.

Requests expire after 60 seconds, or when either player leaves. Player data (homes, warnings, nickname, freeze, first and last seen) is saved in `world/serverutilitycommands/players/<uuid>.json`, and spawn, warps and mutes in `world/serverutilitycommands/server.json`.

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
