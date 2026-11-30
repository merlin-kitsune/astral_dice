# Astral Dice

**English** | [中文](README_ZH.md)

Astral Dice is a Minecraft survival expansion built around dice combat. Equip a die, build an attack and defense loadout, and trigger Dice Blessing with melee attacks. Signs give you active and passive abilities, and chips let you build around healing, starlight, marks, or charge.

## What's new in 1.6.0

### New block

The **Astral Anvil** upgrades dice from zero to three stars using Star Coins and experience. Upgrades preserve the installed cards and their remaining durability.

### Equipment, combat, and loot

- Five new signs and three new chips expand the roster to 36 signs and the chip pool to 70.
- The card menu and combat HUD share their attack and defense calculation. Each copy of a card keeps its own durability, and a new card goes into an empty slot if the cost limit allows.
- Bonnie can draw Shadow Strike from the battle-card pool. Mimi's reward counts the battle cards actually delivered and reports the Star Coins received.
- Buried treasure reserves one Blank Chip even when loot overflows. Common and End City loot chests roll a Blank Chip at 6%.
- The optional KubeJS add-on exposes content, wallet, damage, and combat-stat hooks for server scripts on Forge 1.20.1 and NeoForge 1.21.1.

[Full player changelog since 1.5.1](release/1.6.0/PLAYER_CHANGELOG.md) · [Version history](CHANGELOG.md)

## Downloads and installation

| Minecraft | Loader | Java | Astral Dice 1.6.0 |
|---|---|---:|---|
| 1.21.1 | NeoForge | 21 | GitHub Releases and CurseForge |
| 1.20.1 | Forge 47.1.47 or newer | 17 | GitHub Releases and CurseForge |
| 26.1.2 | NeoForge | 25 | GitHub Releases and CurseForge |
| 1.20.1 | Fabric Loader 0.19.5 or newer | 17 | GitHub Releases and CurseForge |
| 1.21.1 | Fabric Loader 0.20.1 or newer | 21 | GitHub Releases and CurseForge |

Install **StarEngine 1.2.1** for the same Minecraft version and loader alongside Astral Dice in your `mods` folder. Astral Dice accepts StarEngine 1.2.1 or later below 2.0.0. StarEngine bundles the GeckoLib components used by this release. [Astral Dice on CurseForge](https://www.curseforge.com/minecraft/mc-mods/astral-dice/files) · [StarEngine on CurseForge](https://www.curseforge.com/minecraft/mc-mods/starengine/files) · [GitHub Releases](https://github.com/merlin-kitsune/astral_dice/releases)

- **Forge 1.20.1** requires Curios 5.x and either Mixin Booster 0.1.3 or newer or Sinytra Connector.
- **NeoForge** requires Curios 9 or newer on 1.21.1 and Curios 15 or newer on 26.1.2.
- **Fabric** requires Fabric API with Fabric Data Attachment API and an equipment-slot provider supported by the build. Use Fabric API 0.92.12 or later for Minecraft 1.20.1. Fabric 1.20.1 supports Trinkets or Accessories for manual installs. CurseForge installs Trinkets. Fabric 1.21.1 uses Trinkets and declares Accessories incompatible.
- **Multiplayer** uses protocol 1.6. Upgrade the server and clients together when moving from 1.5.x. Remove Magic Coins and SG-Economy before launching a pack with 1.6.0.
- **Optional** integrations include Patchouli for the in-game handbook and Jade for defense and supported block information. Bountiful support depends on the loader.

## Build

```bash
./gradlew build                      # every subproject
./gradlew :neoforge-1.21.1:build     # 1.21.1 NeoForge
./gradlew :forge-1.20.1:build        # 1.20.1 Forge
./gradlew :neoforge-26.1.2:build     # 26.1.2 NeoForge
./gradlew :fabric-1.20.1:build       # 1.20.1 Fabric
./gradlew :fabric-1.21.1:build       # Fabric 1.21.1
```

- Third-party mods (front-ends included) come only from **Curse Maven** (`curse.maven:`) or **Modrinth Maven** (`maven.modrinth:`). `exclusiveContent` in `build.gradle` enforces this during resolution, and `tools/check_mod_sources.py` checks it statically. Details in `AGENTS.md`. Mod jars are never committed.
- The library resolves from mavenLocal. Publish it first when working on a new version: `./gradlew :<platform>:publishToMavenLocal` inside the StarEngine repository.

## License

- **Source code** — Java sources, Gradle scripts, everything under `tools/` and `scripts/`, and the documentation in `docs/` are free software under the **GNU General Public License v3.0 only** (`GPL-3.0-only`); the full text is in [LICENSE](LICENSE). The source for every published jar is this repository at the matching tag.
- **Releases up to 1.3.7** — every release up to and including **1.3.7** (all loaders, including the `1.3.7-hotfix` refresh and the `1.3.7-alpha` / `1.3.7-beta` pre-releases) stays under the **MIT License**. That grant cannot be withdrawn; the MIT text for those releases is the `LICENSE` file at the corresponding tag (e.g. `1.3.7`), and this working tree no longer ships a separate MIT file.
- **Game assets** — every texture, block/item/entity model, animation, particle sprite, GUI sprite, font, sound effect and music track shipped by this mod, plus the Patchouli guidebook text and illustrations (that is, the contents of each subproject's `src/main/resources/assets/astral_dice/` **except `lang/`**, together with the source material in `models/`, `images/` and `sound/`), are licensed under **CC BY-NC-SA 4.0** — [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](https://creativecommons.org/licenses/by-nc-sa/4.0/). You may share and adapt them for non-commercial purposes as long as you credit *Astral Dice* / MerlinKitsune and release your derivative work under the same terms. The GPL above does not extend to these files.
- **Data and language files** — recipe, loot, tag and worldgen JSON plus `lang/*.json` follow the code license (`GPL-3.0-only`).
- **Commercial use** — paid modpacks, paid server access, paid redistribution or resale of the assets need prior permission from the author; free modpacks, videos and streams need none and are welcome.
- **Exceptions** — assets owned by third parties keep their original licenses; see [Third-party assets](#third-party-assets).

## Third-party assets

- **Iron Elden Ring Pixel Particle Library**: 179 hand-drawn 32x32 particle sprites by shuimo0413 ([repository](https://github.com/shuimo0413/Iron-Elden-Ring-Particle-library), MIT licence). They ship on all four lines under `assets/astral_dice/textures/particle/ier/` and are enumerated by the generated `assets/astral_dice/particles/particle_library.json`. The full licence text and the attribution live in [docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt](docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt).
- In game the sprites are exposed as the particle type `astral_dice:particle_library` with the options `variant`, `scale` and `rgb`:
  - 1.21.1 and 26.1.2: `/particle astral_dice:particle_library{variant:12,scale:1.5,rgb:16755200}`
  - 1.20.1 takes positional arguments, all three required: `/particle astral_dice:particle_library 12 1.5 16755200`
- Regenerate the wiring after adding or removing sprites with `python tools/gen_particle_library.py`; add `--check` to verify without writing. New effects should use these sprites rather than ad-hoc or vanilla particles.
