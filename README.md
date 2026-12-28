# Astral Dice

**English** · [中文](README_ZH.md)

Equip a die and a character stand, load attack and defense cards, and use the anvil to upgrade your stand. Collect flash drives from loot chests and complete assignments at the terminal to unlock chip schools and advanced chips. Parties, shared events and challenges support multiplayer.

## Getting started

Equip a die and a stand in Curios. Check Controls for your card and skill keys. With Patchouli installed, use the introductory rulebook first and the illustrated reference for recipes, upgrades and combat rules. See the [research guide](docs/features/chip-research.md), [shop catalog](docs/chip-shop-logic-plan.md) and [party guide](docs/features/party-system.md) in Chinese.

## Development targets

| Project | Loader | Java |
| --- | --- | --- |
| [Forge 1.20.1](forge-1.20.1/gradle.properties) | 47.1.47 | 17 |
| [NeoForge 1.21.1](neoforge-1.21.1/gradle.properties) | 21.1.268 | 21 |
| [NeoForge 26.1.2](neoforge-26.1.2/gradle.properties) | 26.1.2.130 | 25 |

Addon developers can use the [companion and terminal research API guide](docs/features/companion-and-research-api.md) and its compile-only Java examples. External equipment sources require Astral Dice 2.0.0-pre.9 and StarEngine 2.0.0-pre.3 or compatible later builds.

Build StarEngine first. The 2.0.0-pre.9 build uses StarEngine 2.0.0-pre.3. Keep pre and rc builds local unless explicitly authorized. On a matching tag, manual release_apply and cf_apply control GitHub and CurseForge independently. Both default to off.

Install matching builds of StarEngine and Curios API. Forge 1.20.1 also requires either Mixin Booster or Sinytra Connector. Each loader project defines the required versions in `gradle.properties`. StarEngine supplies the GeckoLib components. Both NeoForge targets support FFAPI compatibility. Optional integrations vary by platform.

[Development changelog](CHANGELOG.md) · [Repository layout](docs/multiloader-layout.md) · [Release checklist in Chinese](KNOWN-ISSUES.md) · [Published releases](https://github.com/merlin-kitsune/astral_dice/releases)

## Build

```bash
./gradlew assemble
./gradlew :forge-1.20.1:pushToRootBuild
./gradlew :neoforge-1.21.1:pushToRootBuild
./gradlew :neoforge-26.1.2:pushToRootBuild
```

- Third-party mods (front-ends included) come only from **Curse Maven** (`curse.maven:`) or **Modrinth Maven** (`maven.modrinth:`). `exclusiveContent` in `build.gradle` enforces this during resolution, and `tools/check_mod_sources.py` checks it statically. Details in `AGENTS.md`. Mod jars are never committed.
- The library resolves from mavenLocal. Publish it first when working on a new version: `./gradlew :<platform>:publishToMavenLocal` inside the StarEngine repository.

After staging StarEngine and Astral Dice in `build/libs` and installing their matching local Maven artifacts, run `bash gradlew :packageAddons` in the mainline workspace with Python 3.11+, both sibling addon checkouts and the TLMDice local maid dependencies. Both NeoForge test directories must contain the Rhino build pinned in `scripts/test/resources/test-assets.json`. Use this task for combined packaging. Ordinary `build` and single-loader tasks stay independent.

`:packageAddons` also checks the root `build/libs` for older StarEngine jars across all three host platforms. It removes older releases only when both the pinned jar and the older copy match their local Maven SHA-256 hashes. Subproject outputs and Maven caches stay intact.

Production addons go to `build/libs`. All three `run/<platform>/mods` directories get Astral Dice KubeJS and matching KubeJS. Only Forge 1.20.1 and NeoForge 1.21.1 also get TLMDice and Touhou Little Maid. NeoForge 26.1.2 uses its local host production jar for verification. Forge uses Mojmap in development. The task tracks SHA-256 hashes in `run/.astral-addons.json` and stops on conflicting local copies. It does not launch Minecraft or install into a modpack.

## License

- **Source code** — Java sources, Gradle scripts, everything under `tools/` and `scripts/`, and the documentation in `docs/` are free software under the **GNU General Public License v3.0 only** (`GPL-3.0-only`); the full text is in [LICENSE](LICENSE). The source for every published jar is this repository at the matching tag.
- **Releases up to 1.3.7** — every release up to and including **1.3.7** (all loaders, including the `1.3.7-hotfix` refresh and the `1.3.7-alpha` / `1.3.7-beta` pre-releases) stays under the **MIT License**. That grant cannot be withdrawn; the MIT text for those releases is the `LICENSE` file at the corresponding tag (e.g. `1.3.7`), and this working tree no longer ships a separate MIT file.
- **Game assets** — every texture, block/item/entity model, animation, particle sprite, GUI sprite, font, sound effect and music track shipped by this mod, plus the Patchouli guidebook text and illustrations (that is, the contents of each subproject's `src/main/resources/assets/astral_dice/` **except `lang/`**, together with the source material in `models/`, `images/` and `sound/`), are licensed under **CC BY-NC-SA 4.0** — [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](https://creativecommons.org/licenses/by-nc-sa/4.0/). You may share and adapt them for non-commercial purposes as long as you credit *Astral Dice* / MerlinKitsune and release your derivative work under the same terms. The GPL above does not extend to these files.
- **Data and language files** — recipe, loot, tag and worldgen JSON plus `lang/*.json` follow the code license (`GPL-3.0-only`).
- **Commercial use** — paid modpacks, paid server access, paid redistribution or resale of the assets need prior permission from the author; free modpacks, videos and streams need none and are welcome.
- **Exceptions** — assets owned by third parties keep their original licenses; see [Third-party assets](#third-party-assets).

## Third-party assets

- **Iron Elden Ring Pixel Particle Library**: 179 hand-drawn 32x32 particle sprites by shuimo0413 ([repository](https://github.com/shuimo0413/Iron-Elden-Ring-Particle-library), MIT licence). They ship on all three platforms under `assets/astral_dice/textures/particle/ier/` and are enumerated by the generated `assets/astral_dice/particles/particle_library.json`. The full licence text and the attribution live in [docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt](docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt).
- In game the sprites are exposed as the particle type `astral_dice:particle_library` with the options `variant`, `scale` and `rgb`:
  - 1.21.1 and 26.1.2: `/particle astral_dice:particle_library{variant:12,scale:1.5,rgb:16755200}`
  - 1.20.1 takes positional arguments, all three required: `/particle astral_dice:particle_library 12 1.5 16755200`
- Regenerate the wiring after adding or removing sprites with `python tools/gen_particle_library.py`; add `--check` to verify without writing. New effects should use these sprites rather than ad-hoc or vanilla particles.
