# Astral Dice

**English** · [中文](README_ZH.md)　|　[Player notes](release/2.0.0-rc.2/PLAYER_CHANGELOG.md) · [In-game gallery](release/2.0.0-rc.1/GALLERY.md)

Equip a die and build a deck in Minecraft survival. In a melee exchange, your roll adds to attack and your opponent’s roll adds to defense. Spend your points on attack cards for a heavier hit, or take Dodge Counter and let your opponent swing first.

![An Astral Anvil beneath cherry blossoms, surrounded by dice, signs and cards](release/2.0.0-rc.1/screenshots/anvil.jpg)

*2.0.0-rc.1 · All three platforms share the same core mechanics. Items were arranged for this shot.*

## Start with two dice

1. **Craft Basic Dice.** Surround a quartz block with 8 redstone dust. Craft twice. Equip one die in your Dice accessory slot and save the other for Mimi.
2. **Try a roll.** Take a sword, wait for a full swing and hit a zombie. Watch both rolls and look for Dice God’s Blessing in your effects. Bare hands and ordinary pickaxes cannot start dice combat.
3. **Recruit Mimi.** Withdraw Star Coins from your wallet. Surround a clay ball with 8 coins to craft a Blank Sign. Use the recipe below and equip the Mimi Sign alongside your die for 1 extra chip slot.
4. **Set up your cards.** Press **H** to open your card inventory. Attack and defense have separate budgets. Keep effect cards in your inventory and play them from your hand. Press **J** to activate your sign skill. Check Controls if you have rebound either key.

| Mimi Sign | Left | Center | Right |
| --- | --- | --- | --- |
| Top | White dye | White dye | White dye |
| Middle | Star Coin | Blank Sign | Star Coin |
| Bottom | Blue dye | Basic Dice | Blue dye |

When a target selector opens, left-click to confirm or right-click to cancel. Use **Ctrl + left-click** to target yourself when the skill allows it.

## What to try next

| Goal | Where to start |
| --- | --- |
| Play a new role | Pick from 42 character signs. Knock enemies airborne with Luka or hand out cards as Ema. Upgrade signs to LV6 at the Astral Anvil. Some characters can also awaken their potential. |
| Build a deck | Choose from 13 dice, 13 battle cards, 22 effect cards and 81 finished chips. Komachi copies every third effect card you play. Each copy adds 1 damage to subsequent effect cards and chips. |
| Explore | Look for Mystery Flash Drives in loot chests and insert them into your Party Community Terminal. The 5 research paths offer 16 assignments and unlock Starlight, Healing, Mark, Charge and Advanced chips. [Materials and objectives in Chinese](docs/features/chip-research.md) |
| Form a party | Invite friends and check the roster from your inventory. Face 14 public events together, send a teammate some coins or defeat Bonnie’s Investigation Target to trigger an Undercover Investigation. [Party rules in Chinese](docs/features/party-system.md) |

![Luka riding through a cherry grove](release/2.0.0-rc.1/screenshots/luka.jpg)

*Luka’s timer starts when you move. Base duration rises from 10 to 12 seconds at LV3. Each cost point of battle cards equipped on activation adds 1 second. The rider wears a racing outfit for this shot.*

For **Dual Drills**, equip chips from two unlocked schools. Activate a sign skill, play an effect card and defeat a boss in any order during **one Dice God’s Blessing**. Keep both schools equipped after your first objective counts. In **Site Siege**, towers, bridges and the ship of a single End City all count toward the same site.

## Installation and integrations

**2.0.0-rc.2 is a release candidate.** Back up worlds and player data before upgrading. Install **Astral Dice 2.0.0-rc.2**, [StarEngine 2.0.0-rc.1](https://github.com/merlin-kitsune/StarEngine) and the matching requirements on both client and server. Remove older copies.

| Minecraft | Java | Loader | Additional requirements |
| --- | --- | --- | --- |
| [1.20.1](forge-1.20.1/gradle.properties) | 17 | Forge 47.1.47 through 47.x | Curios API ≥5.14.1 (<6) and either Mixin Booster ≥0.1.3 or Sinytra Connector |
| [1.21.1](neoforge-1.21.1/gradle.properties) | 21 | NeoForge 21.1.x | Curios API ≥9.6.1 |
| [26.1.2](neoforge-26.1.2/gradle.properties) | 25 | NeoForge 26.1.2.x | Curios API ≥15.0.1 |

- Where available, Patchouli lets you read *Ren’s Rulebook* and search *Mimi’s Design Notes*. JEI offers recipe lookup. Both NeoForge builds support Forgified Fabric API.
- Astral Dice KubeJS ≥1.0.0-pre.3 supports all three platforms. TLMDice ≥1.0.0-pre.6 supports Forge 1.20.1 and NeoForge 1.21.1 only. Each add-on requires its respective base mod.
- Magic Coins and SG-Economy are incompatible even with the wallet disabled. See [compatibility notes in Chinese](KNOWN-ISSUES.md).

## Development and builds

Install Java 17, 21 and 25. Check out the StarEngine commit pinned in [the build workflow](.github/workflows/build.yml). Each platform resolves its library from local Maven.

In the StarEngine repository

```bash
./gradlew :forge-1.20.1:publishToMavenLocal :neoforge-1.21.1:publishToMavenLocal :neoforge-26.1.2:publishToMavenLocal
```

In the Astral Dice repository

```bash
./gradlew :forge-1.20.1:pushToRootBuild :neoforge-1.21.1:pushToRootBuild :neoforge-26.1.2:pushToRootBuild
```

The jars go to `build/libs/`. Third-party mod dependencies come from Curse Maven or Modrinth Maven. Check their sources with `python tools/check_mod_sources.py`. Add-on developers can refer to the [companion and research API guide in Chinese](docs/features/companion-and-research-api.md). The separate `:packageAddons` task checks source dependency versions and updates test directories. Both add-on repositories still pin Astral Dice pre.12 and StarEngine pre.6, so that task cannot rebuild the add-on set against this RC.

Pre-release and RC builds default to verification only. Prepare StarEngine before Astral Dice. Run manual publication from the matching tag. `release_apply` controls GitHub Releases and `cf_apply` controls CurseForge uploads. Both default to off. `cf_only` only selects CurseForge platforms.

[Full changelog](CHANGELOG.md) · [Project layout](docs/multiloader-layout.md) · [Test specification](scripts/test/TESTING-SPEC.md) · [Release history](https://github.com/merlin-kitsune/astral_dice/releases)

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
