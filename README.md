# Welcome to the Spatial GUI GitHub!

Have a question, idea, or general feedback? Go to [GitHub Discussions](https://github.com/tastytrash/Spatial-GUI/discussions)!

For reproducible bugs and crashes, please open a [GitHub Issue](https://github.com/tastytrash/Spatial-GUI/issues).

## AI Policy

AI-generated pull requests are not accepted, partly because of Modrinth's AI policy.

More importantly, you need to fully understand your code, how it affects every supported Minecraft version, and how [Stonecutter](https://stonecutter.kikugie.dev) works. Test your changes in-game before opening a PR.

___
<br><br>

![Spatial GUI Logo](https://cdn.modrinth.com/data/cached_images/0491bbf0b71c806766d4844d1fe96e4c3f8c0662.png)

**A client-side Minecraft mod that turns screens into immersive 3D displays, with fully configurable first-person and third-person modes.**

[![Spatial GUI](https://modfolio.creeperkatze.dev/modrinth/project/spatial-gui/downloads)](https://modrinth.com/mod/spatial-gui)
[![Spatial GUI](https://modfolio.creeperkatze.dev/curseforge/project/1676741/downloads)](https://www.curseforge.com/minecraft/mc-mods/spatial-gui)
___
## Features

### General

* Visual editor
* Per-screen enable and disable lists for mod compatibility
* Screen drop shadow
* Configurable HUD and hotbar visibility
* Adjustable GUI scale, render scale, screen opacity, and FOV-aware scaling
* Screen opening/closing animation
* Auto-detect camera mode, switches the camera mode based on perspective
* World shader effects
* And more!

### First-person Mode
![First-person menu crafting GIF](https://cdn.modrinth.com/data/cached_images/961b53d75867806bf45fb6f7df0e5e34b242b322.gif)

*   Crosshair and mouse modes
*   Screen position, distance, scale, and rotation are all configurable
*   Configurable screen opening animation
*   Curved screen option, especially good with mods that add large GUI extensions, such as JEI

### Third-person Mode
![third-person screenshot](https://cdn.modrinth.com/data/cached_images/74d080ca00474431a2d1fed3da972c82ef43b7c1.png)

*   Camera and screen position, distance, scale, and rotation are all configurable
*   Configurable avatar body rotation
*   Smooth camera transition and configurable screen opening animation
*   Optional fallback to first person when the camera is blocked

## Dependencies

| Loader | Mod                   |
|--------|-----------------------|
| All    | YACL                  |
| Fabric | Fabric API & Mod Menu |

## Configuration

Open the config through the keybind (unbound by default), Mod Menu, or the config file.
Spatial GUI has many options, so it is worth looking through them to tailor the mod to your preferences.

For advanced users and modpack creators, per-screen configuration profiles are supported via `config/spatial-gui/profiles.json5`. This file contains documentation.

### Visual Editor

Spatial GUI includes a built-in visual editor that lets you configure screen position, scale, rotation, and more in real-time. You can also create and manage profiles for different screens. Press the button in the config to enter editor mode, or bind it to a keybind in controls.

![Spatial GUI Editor](https://cdn.modrinth.com/data/cached_images/e89769d11ba073af6a481c6dc51fee8b2067fabc.png)

#### Profile Picker

You can assign different editor profiles to specific screens. Press the profile picker key (backtick/tilde by default) while a screen is open to select a profile.

## Compatibility

Spatial GUI is a client-side mod and does not need to be installed on the server.

However, compatibility isn't guaranteed with every mod. Spatial GUI modifies GUI and camera rendering, which may conflict with mods that modify these as well.

If you find a reproducible incompatibility with another mod, please report it on [GitHub](https://github.com/tastytrash/Spatial-GUI) so it can be investigated. Reporting an issue helps make the mod better for everyone!

Spatial GUI has special compatibility with [Punchy!](https://modrinth.com/mod/punchy-fpa) & [Punchy! Moves](https://modrinth.com/mod/punchymoves)!

**Warning: Lunar Client is not supported.** Lunar Client modifies Minecraft's rendering in ways that are incompatible with Spatial GUI. While it's not completely incompatible and still functions in most cases, issues caused by using Lunar Client will not be addressed.

## FAQ
| Question                                        | Answer                                                                                                                                                                                                                                                                |
|-------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Does Spatial GUI work in multiplayer?**       | Yes. Other players and the server do not need to have Spatial GUI installed.                                                                                                                                                                                          |
| **Does Spatial GUI give a gameplay advantage?** | Spatial GUI is primarily visual and does not add or automate gameplay mechanics. Some settings change how the camera behaves, such as one that keeps your rotation after closing a GUI, so whether it is allowed on a particular server is up to that server's rules. |
| **Is Spatial GUI compatible with _____?**       | Probably! Compatibility isn't guaranteed, especially with mods that modify GUIs, cameras, or rendering. If your GUI behaves strangely, another mod may be the cause. Try to identify it, then check existing GitHub issues or open a new one with steps to reproduce. |
| **Why is my GUI blurry?**                       | This is usually caused by another mod or a client. Try and figure out which mod is causing this, or look in your client settings for terms like 'blur' and 'background'.                                                                                              |

## Notes
*   Feel free to suggest features on the [GitHub](https://github.com/tastytrash/Spatial-GUI) or to me on Discord (`@tastytrash`).
*   Spatial GUI is welcome in modpacks, no additional permission required. Be aware that compatibility with some mods may vary.
*   I have plans for a multiplayer addon... don't expect it soon
    *   Update: development is going well! I'm not sharing details yet, but I'm curious what features you'd want/expect from it. Share them on [GitHub Discussions](https://github.com/tastytrash/Spatial-GUI/discussions) or message me on Discord

## Help Translate Spatial GUI!

The non-English lang files are now out of date, and anything missing falls back to English.
Translations are very welcome. If you'd like to help, reach out to me on Discord (`@tastytrash`) or open a pull request on [GitHub](https://github.com/tastytrash/Spatial-GUI). Let me know if you have any questions!

* Use `en_us.json` as the source, located in `src/main/resources/assets/spatial-gui/lang/`.
* Translations must be written by a human. Please don't submit AI-translated text.

### Special thanks to:
nullsoepic, Dizabanik: code contributions and fixes  
DevPunchyMan & Godku (Punchy Guys Studios): adding Spatial GUI compatibility to their mods
Merzouuu (Polish), BUILDLCS (Brazilian Portuguese), suheckii (Russian): translations  
22SSendo, jankeverse, Talbone: great feature suggestions  
Anyone else who reported bugs or suggested features :)
