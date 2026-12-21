<!--
  OrityClient
  Copyright (c) 2026 Natzxdev (https://github.com/Natzxdev)
  Repository: https://github.com/Natzxdev/OrityClient
  Author profile: https://github.com/Natzxdev
  Licensed under the OrityClient Additional Attribution & Protection Terms and the MIT License. See LICENSE.
-->

<div align="center">

<img src="src/main/resources/assets/orityclient/icon.png" alt="OrityClient logo" width="120" height="120">

# OrityClient

**A fast, clean optimization client for Minecraft Java Edition.**
Dual OpenGL / Vulkan renderer, Iris-friendly, built-in Fullbright and a themeable settings UI.

<a href="https://sociabuzz.com/natzxdev/tribe"><img src="https://img.shields.io/badge/%E2%98%95%20Donate-SociaBuzz-FF5A5F?style=for-the-badge" alt="Donate on SociaBuzz"></a>
<a href="https://github.com/Natzxdev/OrityClient"><img src="https://img.shields.io/badge/GitHub-OrityClient-181717?style=for-the-badge&logo=github" alt="GitHub repository"></a>
<a href="https://ority.site"><img src="https://img.shields.io/badge/Website-ority.site-38BDF8?style=for-the-badge" alt="Website ority.site"></a>
<a href="https://github.com/Natzxdev/Ority-Launcher"><img src="https://img.shields.io/badge/Android-Ority%20Launcher-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Ority Launcher for Android"></a>

![Loader](https://img.shields.io/badge/loader-Fabric-DBB18C?style=flat-square)
![Minecraft](https://img.shields.io/badge/minecraft-1.21.x%20%E2%86%92%2026.4.1-62B47A?style=flat-square)
![Java](https://img.shields.io/badge/java-21%20%7C%2025-F89820?style=flat-square)
![Environment](https://img.shields.io/badge/environment-client-38BDF8?style=flat-square)
![License](https://img.shields.io/badge/license-MIT%20%2B%20attribution-blue?style=flat-square)

[Features](#features) · [Themes](#themes) · [Versions](#supported-versions) · [Build](#build-from-source) · [Ority Launcher](#ority-launcher-for-android) · [Support](#support-the-project) · [License](#license)

</div>

---

> [!NOTE]
> OrityClient is an **early scaffold**. The OpenGL path, Smart Fullbright, theming, config and language system are in place.
> The Vulkan backend, the chunk mesh pipeline, culling and the in-game settings screen are still being written.

## Features

| Area | What you get |
| --- | --- |
| **Render engine** | Switch between OpenGL (AZDO, multi-draw indirect) and Vulkan backends |
| **Iris support** | Shader packs work without a separate Sodium install. OrityClient switches to OpenGL while a pack is on and restores your choice afterwards |
| **Optimization** | Entity culling, particle culling, dynamic FPS when minimized, fewer heap allocations to avoid lag spikes |
| **Settings** | Render engine, quality, details and animations, particles, Ority utilities, with search |
| **Smart Fullbright** | Vanilla mode (gamma) and shader-compatible mode (night vision), intensity 0-100 %, keybind |
| **Hardware auto-preset** | One click picks Potato PC, Balanced, Extreme FPS or Shader Ready |
| **Languages** | English, Indonesian, Spanish. In-game text follows the language chosen in Minecraft |

## Themes

Switch themes instantly from the settings header.

| Theme | Background | Accent |
| --- | --- | --- |
| Ority Midnight (default) | `#0F1117` | `#38BDF8` |
| Obsidian Emerald | `#090D0B` | `#10B981` |
| Crimson Carbon | `#121212` | `#F43F5E` |
| Royal Amethyst | `#130F1D` | `#A855F7` |
| Frost Glass | translucent, blurred | `#7DD3FC` |

## Supported versions

| Minecraft | Java |
| --- | --- |
| 1.21.x | 21 |
| 26.1 to 26.4.1 | 25 |

One source tree is shared across versions with [Stonecutter](https://stonecutter.kikugie.dev/).

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Put the OrityClient JAR for your Minecraft version in the `mods` folder.
3. Optional: add [Iris](https://modrinth.com/mod/iris) for shader packs and [Mod Menu](https://modrinth.com/mod/modmenu).

## Build from source

Fill in `fabric_version` and `modmenu_version` in each `versions/<mc>/gradle.properties`, then run:

```bash
gradle chiseledBuild
```

JARs are written to `versions/<mc>/build/libs/`.

<details>
<summary><b>Project layout</b></summary>

```
OrityClient/
├─ LICENSE
├─ README.md
├─ settings.gradle.kts        Stonecutter version list
├─ stonecutter.gradle.kts     active version
├─ build.gradle.kts           Loom, Java 21 / 25 switch
├─ gradle.properties
├─ versions/<mc>/gradle.properties
└─ src/main/
   ├─ java/com/natzxdev/orityclient/
   │  ├─ OrityClient.java
   │  ├─ config/OrityConfig.java
   │  ├─ render/        RenderBackend, OpenGlBackend, VulkanBackend, RenderBackendManager
   │  ├─ fullbright/    FullbrightManager
   │  ├─ theme/         OrityTheme, OrityThemeManager
   │  └─ mixin/         OptionInstanceMixin
   └─ resources/
      ├─ fabric.mod.json
      ├─ orityclient.mixins.json
      └─ assets/orityclient/   icon.png, lang/*.json
```

</details>

## Ority Launcher for Android

Want to play Minecraft Java on your phone? **Ority Launcher** is our own third-party Minecraft Java launcher for Android, made by the same team.

> [!IMPORTANT]
> Ority Launcher and OrityClient are unofficial community projects. They are **not** made by, endorsed by, or affiliated with Mojang Studios or Microsoft. Minecraft is a trademark of Mojang Studios.

| | |
| --- | --- |
| Launcher repository | https://github.com/Natzxdev/Ority-Launcher |
| Website | https://ority.site |

## Support the project

OrityClient is free and developed in spare time. If it helps you, a donation keeps it going.

<a href="https://sociabuzz.com/natzxdev/tribe"><img src="https://img.shields.io/badge/%E2%98%95%20Donate%20on-SociaBuzz-FF5A5F?style=for-the-badge" alt="Donate on SociaBuzz"></a>

A star on the repo or a share with a friend helps just as much.

## Contributing

Thank you for wanting to help! To keep the code and design consistent, OrityClient is developed in-house, so we are **not accepting pull requests or new contributors** for now. This is not about you or your work, and it may change later.

Here is how you can still help:

- Report a bug or suggest an idea in [Issues](https://github.com/Natzxdev/OrityClient/issues). We read them, but cannot promise a reply or a timeline.
- Star the repo and share it with friends.
- Make your own fork under the terms in [LICENSE](LICENSE). Please keep the attribution and label it as an unofficial fork.

## Credits

Created and maintained by [Natzxdev](https://github.com/Natzxdev).
Canonical repository: https://github.com/Natzxdev/OrityClient

## License

See [LICENSE](LICENSE). Every fork or redistribution must keep the Required Notice and link back to https://github.com/Natzxdev/OrityClient.
