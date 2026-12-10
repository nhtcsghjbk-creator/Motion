# More Motion — Fabric 1.21.11 (Beta 0.2 source)

Client-side first-person animation mod. This is a normal Fabric mod (not a resource pack). The code and animation curves are original and do not use Punchy's source.

## Included in this source revision

- Keeps the existing More Motion Studio layout and green/lime + charcoal palette.
- Opens with **J** (rebindable in Options → Controls → Key Binds).
- Live hand pose editor with X/Y/Z offsets and pitch/yaw/roll; values save to `config/snapshift.properties`.
- Pull-out presets: Snap, Flick, Slide, Pop, Vanilla.
- Swing presets: Jab, Cleave, Hook, Vanilla.
- Original item-specific accents for swords, pickaxes, axes, hoes, shovels, mace, shield, trident, and totem equip movement.
- Mining-tool swings use a faster drive and recovery curve; mace and sword-family swings use separate curves.
- Animation intensity and a master animation toggle.
- No sleeve-armor feature is included; the old sleeve mixin was removed rather than pretending it was held armor.
- Small client-only implementation; no tick-heavy animation system, networking, or external runtime libraries beyond Fabric.

## Important unfinished feature

**Custom 3D armor geometry while an armor item is held in first person is not implemented in this beta.** Vanilla still renders held armor using its normal item model. This source deliberately does not label arm sleeves as held armor. A real held-armor 3D renderer needs custom item-model definitions/render integration and an in-game test pass for each armor family.

## Toolchain

- Minecraft Java Edition 1.21.11
- Java 21
- Fabric Loader 0.19.3
- Fabric API 0.141.7+1.21.11
- Fabric Loom 1.14.10
- Yarn mappings 1.21.11+build.6
- Gradle 9.2.1

## Build locally

From this project directory, with JDK 21 and Gradle 9.2.1 installed:

```sh
gradle build
```

The JAR is created in `build/libs/`. Copy the regular mod JAR (not the `-sources.jar`) into the Minecraft 1.21.11 Fabric `mods` folder. Fabric API must also be installed.

## Build from an iPad (no local Java/Gradle installation)

This project includes `.github/workflows/build.yml` for GitHub Actions:

1. Download and extract this ZIP in the Files app.
2. Create a GitHub repository in Safari, then upload the extracted project files/folders to the repository's `main` branch. Keep the `.github/workflows/build.yml` path intact.
3. Open the repository's **Actions** tab.
4. Select **Build More Motion** and tap **Run workflow** (or push the files to `main`, which also starts a build).
5. Open the completed workflow run, scroll to **Artifacts**, and download `more-motion-fabric-1.21.11`.
6. Extract the artifact ZIP; it contains the built `.jar`.
7. In Amethyst, open the Minecraft 1.21.11 instance's game directory / `mods` folder and add the JAR. Also make sure that instance has Fabric Loader and Fabric API installed.

GitHub may require signing in and enabling Actions for the repository. The workflow runs the build on GitHub's server, so the iPad itself does not need a JDK or Gradle.

## Amethyst / iPad notes

Amethyst advertises support for Fabric and Minecraft Java on iOS/iPadOS, but mod compatibility still depends on the exact Amethyst build, Minecraft profile, Fabric Loader, and rendering backend. This mod targets the standard 1.21.11 Fabric client. Test it in a disposable profile first and keep a backup of worlds. The mod does not intentionally allocate large textures or run background animation tasks.

## Validation status

The JSON resources and project file layout were checked when this source archive was prepared. A Gradle build and in-game render test could not be run in this environment (Gradle is not installed here). Treat this as a source beta, not a verified release JAR. If the GitHub Actions build fails, share the full build log so the exact compile/mapping issue can be fixed.
