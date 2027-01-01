# Ping Pulse

Color-coded numeric tablist ping and customizable live HUD ping badge for Minecraft (`1.12.2+`) across **Fabric**, **Quilt**, **NeoForge**, and **Forge** — zero dependencies, client-side only.

## Features

- **Numeric tablist ping:** Displays exact latency in milliseconds beside each player and automatically expands tablist columns so text never overlaps names.
- **NPC / fake-player filter:** Hides clutter on 0ms non-self entries, negative ping, and UUID v2 NPCs (ideal for SkyBlock and lobby servers).
- **Safe formatting:** Presets (`%dms`, `%d ms`, `[%dms]`, `(%d)`) with built-in format validation that never throws format exceptions.
- **Customizable HUD ping badge:** Adjustable X/Y position, scale, background opacity, text opacity, drop shadow, and Auto / Gradient / Custom color modes.
- **Simple + Advanced settings UI:** Press **`]`** or open via Mod Menu, OneConfig, or Forge/NeoForge Config button, complete with a live Tablist + HUD preview.

## Building

Requires JDK 25 (`JAVA_HOME` or `-Java`):

```powershell
.\build.ps1
```

Outputs 7 collapsed multi-loader JARs into `jars/` covering Minecraft `1.12.2` through `26.4.1`.

## Bugs & Credits

Report bugs on [GitHub Issues](https://github.com/TG-Minecraft-Mod/Ping-Pulse/issues) or [Discord](https://discord.gg/wQ7ec6Jrbq).
Made by TG. Inspired by [Better Ping Display](https://modrinth.com/mod/better-ping-display-fabric) by Vlad Marica (MIT). Licensed under MIT.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT
