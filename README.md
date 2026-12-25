# Donut Client

Client-side Fabric mod for Minecraft Java **1.21.11**.

This repository is a fork of [Raindots/donut-client](https://github.com/Raindots/donut-client). The original license is unchanged, and upstream authors remain credited below.

## Install

- Install Fabric Loader and Fabric API 0.141.4 or newer for Minecraft 1.21.11.
- Put the built JAR from `build/libs/` in your Minecraft `mods` folder.
- Press **Right Shift** to open the menu. Select a module to edit its settings and keybind.

## Interface

The in-game workspace is a scaled ClickGUI with a consistent dark theme:

- **Categories** in the left rail: All modules, Visual, Blatant, Combat, Streaming, Favorites, and Configs.
- **Search** filters by module name, category, and keywords.
- **Toggles and sliders** live in the module inspector, with hover, selection, and open/close animation.
- **Appearance** controls UI scale, corner radius, background dim, animation speed, frosted glass, particles, panel colors, and an **accent color**.
- Layout is computed from the window size so the workspace stays usable across GUI scales and resolutions.

Open **HUD** in the top bar to edit overlays:

- Optional **array list** of enabled modules.
- **Watermark**, **FPS**, and **coordinates** toggles on a compact status card.
- **HUD scale** plus a drag editor for the status card and array list. Positions are stored as normalized screen travel, so they stay on-screen after a resize.
- Progress Bar position and size keep their existing editor.

Press **Right Shift** or the title-screen **Donut** button to open the workspace. Open **HUD**, then **Edit HUD positions**, to drag the status card and array list.

Verified in a development client: the ClickGUI opened from the title screen, search filtered modules, Appearance showed accent presets, HUD toggles and the drag editor worked, and the status card appeared in a singleplayer world with the saved position. `docs/screenshots/` is gitignored in this repository, so the README describes the screens instead of committing capture files.

## Features

- **Crystal Aura** repeats crystal placement and breaking where you aim while holding **Use Item**. Placement and break delays are adjustable.
- **Auto Totem** refills your offhand from inventory or hotbar. **Anchor Macro** runs one or two anchor cycles with optional cover.
- **Triggerbot** has cooldown, shield, and friend controls. **Aim Assist** has adjustable targeting and strength.
- **Base Finder**, **Amethyst Scanner**, **Light Debug**, and **BlockESP** highlight activity clues, amethyst, underground light, and predicted ores.
- **Sound Detector** alerts you to nearby activity. **Staff Detector** shows signals for players on your roster. [Staff Detector guide](docs/staff-detector.md)
- **Freecam**, **Fly**, **Fullbright**, **Player ESP**, and **Time Changer** control camera, movement, and visuals.
- **AutoBuilder** previews and builds schematics. [AutoBuilder guide](AUTOBUILDER.md)
- **Progress Bar** adds milestones and timers. **Name Hider** and **Hotbar** offer privacy controls for streams.

Existing module behavior is unchanged. This fork updates presentation, HUD layout, and settings persistence around those modules.

## Configs

- Settings, including ClickGUI appearance and HUD placement, are saved to `config/donut-client/donut-client.json`.
- Save named profiles with descriptions and colors. Profiles capture module settings, HUD, appearance, and module keybinds.
- Use **Load** to apply a profile and **Update config** to save your current setup to it.
- Share a profile with **Export**. Use **Import** or drag a shared JSON file onto the Configs screen.
- **Open folder** opens `config/donut-client/` in your Minecraft instance.

## Build

Requires **JDK 21**.

```bash
./gradlew build
```

The remapped JAR is written to `build/libs/`. Unit tests run as part of `build`.

To launch a development client:

```bash
./gradlew runClient
```

Runtime GameTests (`./gradlew runClientGameTest`) need a working graphics device. See [TESTING.md](TESTING.md) for the existing validation notes.

## Credits and license

- Original code by Donut Client contributors. Upstream project: [Raindots/donut-client](https://github.com/Raindots/donut-client). [MIT notice](LICENSE)
- Spectre by 4ldenz. Adapted components use GPL-3.0-only. [Attribution and bundled notices](src/main/resources/licenses/)
- Geist and Inter fonts (SIL OFL 1.1) and Name Hider (CC0 1.0). [Geist and Name Hider notices](src/main/resources/licenses/) · [Inter notice](src/main/resources/assets/donut/font/ofl.txt)

Keep the original [LICENSE](LICENSE) file with any redistribution.
