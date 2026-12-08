# Female Gender Mod Back Clipping Fix

A small client-side addon for Wildfire's Female Gender Mod. It keeps the breast layer inside the back surface of the player torso when the model moves or rotates.

This issue has been reported across multiple Minecraft versions. The current build is verified with Minecraft 1.21.4, Fabric Loader 0.20.1, Wildfire's Female Gender Mod 4.3.3+1.21.4, and the So Big: 250% addon.

## Install

1. Download [the compiled JAR](https://raw.githubusercontent.com/Miksupe/female-gender-back-clipping-fix/main/fgm-back-clip-fix-1.0.0-mc1.21.4.jar).
2. Put it in the Minecraft instance's mods folder.
3. Keep Fabric API and Wildfire's Female Gender Mod installed.

The addon is client-side. It does not need to be installed on a server.

## Compatibility

| Minecraft | Loader | Female Gender Mod | Status |
| --- | --- | --- | --- |
| 1.21.4 | Fabric | 4.3.3 | Verified |
| Other versions | — | — | Reported, not verified by this build |

Each version of Female Gender Mod can use a different renderer. Do not assume this release works on a version that has not been listed as verified.

## Tested compatibility

The addon was tested alongside So Big: 250% version 1.1.0 for Fabric 1.21.x. It preserves the 250% slider limit. The automated geometry check covered 96 combinations of body size, animation, positioning and skin, clothing and armor layers.

## Report another affected version

Open an issue and include the Minecraft version, mod loader, Female Gender Mod version, addon version, and whether the problem occurs with armor or a jacket layer.

## Build from source

Run build.ps1 in PowerShell with Java 21 installed. The script compiles against the selected local ElyPrismLauncher instance. Override -Launcher and -Instance to select a different local installation.

## AI use

The Java implementation in this repository was generated with AI assistance, then built and checked against the Minecraft 1.21.4 mod profile. No generated images or upstream model assets are included.

## Credits and relationship to other projects

This is an unofficial compatibility addon. It is not affiliated with or endorsed by WildfireRomeo, Female Gender Mod, Modrinth, Mojang, or Microsoft.

- Wildfire's Female Gender Mod: https://modrinth.com/mod/female-gender
- So Big: 250%: https://modrinth.com/mod/beaUzOvu