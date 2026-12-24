# Stream Hider

Hides your nickname, other players, server addresses, coordinates and lobby IDs while you stream Minecraft.

---

[![Discord Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/social/discord-singular_64h.png)](https://discord.gg/ubpYRpUknB)
[![Ko-Fi Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/donate/kofi-singular_64h.png)](https://go.deftu.dev/kofi)
[![Modrinth Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/modrinth_64h.png)](https://modrinth.com/mod/stream-hider)
[![CurseForge Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/curseforge_64h.png)](https://www.curseforge.com/minecraft/mc-mods/stream-hider)

---

## What it does

### Your nickname
If you use `/nick` on a server like Hypixel, anyone watching your stream can see it, join your lobby, and snipe you. Stream Hider swaps your nickname and skin back to your real username and skin wherever the game shows them. That would be in chat, the tab list, name tags, scoreboards, HUD mods and the OneConfig menu.

You can show a custom name instead if you want to hide your username completely.

When a server says something along the lines of "You are now nicked as", Stream Hider adds that nickname to the nick list automatically.

### Servers
- The address of the server you're on and of every server in your saved server list. Stream Hider shows stars when you add, edit or join a server.
- IP addresses, like the ones in connection errors.
- Lobby IDs like Hypixel's `mini45B` or "Lobby #3", so nobody can follow you into a game.

### Location
- Coordinates in chat, HUD mods and minimaps, and the location lines on the F3 screen.
- Waypoint editors in Xaero's Minimap and JourneyMap show stars, and Xaero waypoints shared in chat are hidden.
- Your computer's username in file paths, like the one shown after you take a screenshot.

### Chat
- Passwords you type after `/login`, `/register` and similar commands show as stars.
- Private messages and party or guild chat, if you turn them on.

### Other players
If you turn it on, each player gets a numbered name like "Player 4" that stays the same until you close the game. You can give them default skins too.

### Your own rules
You can add anything else, like your real name or socials. A rule can be plain text or a regex, and you can try your rules in a test box whenever you want. Your rules are only saved on your computer.

### Turning it on and off
Press F10 to turn hiding on or off straight away. You can also have it switch on by itself only while OBS, Streamlabs, XSplit, Twitch Studio, PRISM or Meld is open.

## Requirements
- Fabric Loader, or Ornithe on 1.8.9
- [OneConfig][oneconfig]
- Fabric Language Kotlin

Settings are in the OneConfig menu. Run `/streamhider` to open them.

## Supported versions
1.8.9, 1.21.1, 1.21.11, 26.1, 26.2, 26.3 and 26.4.

---

[![BisectHosting](https://www.bisecthosting.com/partners/custom-banners/8fb6621b-811a-473b-9087-c8c42b50e74c.png)](https://go.deftu.dev/bisect)

---

**This project is licensed under [AGPL-3.0-or-later][agpl]**

**&copy; 2026 Deftu**

[oneconfig]: https://modrinth.com/mod/oneconfig
[agpl]: https://www.gnu.org/licenses/agpl-3.0.en.html
