# Changelog (English)

> This file contains the English changelog only. Chinese version: [`CHANGELOG_ZH.md`](CHANGELOG_ZH.md).
> The two files correspond one-to-one by version number: each version appears once in both files, and every change must update both together — never only one side.
> Convention: later edits to an entry already recorded for this version are merged into that entry — only the final version is kept, no “updated again” follow-ups.

## 1.6.4

### Gameplay

- Abyss Reagent grants one point of absorption per point of health actually restored by the periodic Healing pulse, up to 20 absorption points.
- Airbag plays the Totem of Undying sound and bursts with white particles when it negates lethal damage. Whetstone plays the same sound and bursts with brown particles when its protection keeps you at one health.
- While equipped, Ender Dice, Airbag, and Whetstone show a barrier-marked status icon and a countdown after their protection triggers. The icon disappears when the cooldown ends.
- Chip status icons use the unframed chip artwork across all five versions. Status icons based on effect cards show the artwork without the card frame.

### Bug Fixes

- Card, chip, and lottery shops enforce their existing cooldowns after respawn. Card shops also retain the current shelf and transfer limit.
- Active Sign skill cooldowns survive death. If a running skill ends on death, its cooldown starts normally. Skills that use a timed lock as their cooldown keep its original deadline.
- Shop Bonanza has a status icon. Its extra card slots and remaining duration survive death.
- Problem Delivery deals 2 damage on application and again after 5 and 10 seconds. The 15-second mark ends the effect.
- Strange Question Mark shows the remaining event wait in whole seconds.

- Hacker cloak keeps its remaining online duration on reconnect. Breaking cloak, unequipping the Sign and natural expiry preserve potion invisibility. Breaking cloak by attacking still grants +6 ATK for 120 seconds.
- On NeoForge 26.1.2, the Merchant Sign can open the shop with zero Starlight and pays the entry reward into the wallet. The Detective Sign lets you choose between two global events. Confirming or timing out after 15 seconds dispatches one event.
- On NeoForge 26.1.2, HaiQing and Hanna rewards respect the Star Coin wallet settings. A.L. counts cards in the main inventory. Bonnie, Mimi, and Fen now display their current skill rules.
- The Slime Sign has a 15-second interval between hurt triggers and the Mechanic Sign has a 180-second base cooldown across loaders. Foxlight counts attack cards actually received. Temporary combat cards retain their owner when they lose durability.
- LingLing deals 5 additional dice damage to targets caught by Reinforced Repulsion. Vampire healing uses actual health lost. Alana loses Courage when a single melee hit costs more than 10 health.
- Investigation kills now use one registered event and advance the applier's stage with each accepted kill. Fanny and Rin event rewards reach the triggerer's whole team in the same dimension and players within 64 blocks.
- Fixed vanilla debuff selection for Fight Poison with Poison and the saturation bonus from Fate's Guide. Wireless Transmission Pole now requires an equipped die and only shares actual Charge gains.
- NeoForge 26.1.2 restores interactions for Flashlight - Burst, Fortune Stick, Airbag, Sensor Device, Adrenaline, Eagle Scope and Big Bowl of Stew. Fixed card copying, gifting and gravity restoration after Reinforced Repulsion.
- NeoForge 26.1.2 fixes regular potion recipes, 19 card prices and the level 3 Star Coin exchange for both traders. Existing saves retain stock, uses and demand.
- Fixed a crash on Forge 1.20.1 when generating or loading chunks containing sculk shriekers or sculk sensors.

## 1.6.3

[Player release notes and installation requirements](release/1.6.3/PLAYER_CHANGELOG.md).

### Gameplay

- Airbag consumes 6 Charge to negate lethal damage. If you had less than 20 health before it triggered, it restores you to 20 health or your maximum health, whichever is lower. Its save no longer damages the attacker or activates a Counterattack window.

### Bug Fixes

- Both Fabric builds now use the Forge and NeoForge Counterattack rules. A qualifying melee hit spends 1 charge to start a 10-second window. Further counters during the window cost no charges, and Souri gains a Golden Scale when the window starts. Duplicate counters in the same tick resolve once, and Guardian beams count as ranged damage.

## 1.6.2

[Player release notes and installation requirements](release/1.6.2/PLAYER_CHANGELOG.md).

### Bug Fixes

- Removing the Jasmine, Misaki, or Padman Sign now clears its accumulated bonuses and counters, including when the sign is shifted into the inventory.
- Healing now restores health on its independent one-minute cycle. Dice Blessing no longer triggers an early heal. Death clears all Healing layers. On respawn, each retained and equipped chip restores its base layers once. Every minute, the Healing pool is halved and rounded down before equipped Emergency Medkit (+1), Complete Medkit (+3), and Abyss Reagent (+2) chips replenish it. The Healing status indicator follows the actual countdown, including after reconnecting.
- Abyss Reagent grants absorption only when a periodic Healing pulse restores health. It grants twice the actual health restored and tops absorption up to a maximum of 20 points. Damage can consume this absorption without it refilling before another qualifying heal.

## 1.6.1

[Player release notes and installation requirements](release/1.6.1/PLAYER_CHANGELOG.md).

### Gameplay

- **Dice combat** — Axes and the Voracious Pan still trigger dice combat. Pickaxes, shovels, hoes, fishing rods, shears, and other tools no longer trigger it. Multi-tools that count as pickaxes, shovels, or hoes follow the tool rule.

### Bug Fixes

- **NeoForge 1.21.1 and 26.1.2** — Restored Astral Dice rewards in loot chests, Trial Chamber vaults, and mob drops when a cross-loader compatibility layer is installed.
- **Forge 1.20.1 and NeoForge 26.1.2** — Loot chests and mobs now roll Astral Dice rewards once. On 26.1.2, opening an ominous vault only rolls its Golden Star Plate reward once.
- **NeoForge 1.21.1** — Fixed target selection around moving or rotating ships. Hits and outlines follow the target, and ship walls properly obstruct targeting.
- **NeoForge 26.1.2** — Fixed unresponsive pause menu buttons while targeting with a held effect card. Target selection can continue after returning to the game.

## 1.6.0 (2026-11-29)

[Player changes since 1.5.1](release/1.6.0/PLAYER_CHANGELOG.md). Requires StarEngine 1.2.1 or later, below 2.0.0.

## 1.6.0-rc.3

### Bug Fixes

#### Signs & Skills

- Fixed Star Coin rewards from the Mimi Sign active skill. Each returned attack or defense card that reaches the inventory or offhand awards one Star Coin. With automatic deposit enabled, coins go into the wallet up to its capacity. Any remainder is given as physical coins. The action bar counts coins added to the wallet, inventory, or offhand.

- Added the missing Shadow Strike card to the random battle-card pool used by Bonnie’s kill reward and other random battle-card rewards.

#### UI & Interaction

- Restored the original proportions of the combat HUD’s full and half defense icons. The entity tooltip continues to display its full, half, and empty defense icons.
- New cards can be placed in an empty attack or defense slot when its cost limit permits. Copies of the same card retain their own remaining uses, and placing a card leaves equipped cards in their slots.
- The card menu and combat HUD use the same attack and defense values. The HUD shows the lower end of the menu’s range and updates as cards are equipped or removed. Fixed-value cards contribute their listed value, and Meito’s displayed minimum is 1.

#### Items, Chips & Trading

- Buried treasure chests reserve space for one Blank Chip even when generated loot exceeds the available slots. The Blank Chip chance in common and End City loot chests rises from 3% to 6%.

### Requirements

- Requires StarEngine 1.2.1 or later, below 2.0.0.

## 1.6.0-rc.2 (2026-11-27)

- Fix Forge 1.20.1 loot injection timing: inject during loot table load, before the table is finalized. This restores blank chips and the other injected pools that were lost in 1.6.0-rc.1.
- The other four lines (NeoForge 1.21.1 / 26.1.2, Fabric 1.20.1 / 1.21.1) keep their existing injection paths; all five lines compile.
- Fix the 1.6.0 data-pack refactor's loot-rate regression on all five lines: `chests/common` blank chip 1%→3% and star plate 5%→1%; `chests/end_city` blank chip 1%→3%. The injected loot rates now match the pre-refactor values.
- StarEngine prerequisite raised from 1.2.0 to 1.2.1, which carries GeckoLib 4.8.6 (1.20.1), 4.9.5 (1.21.1) and 5.5.3 (26.1.2) along with it. The five jars in this batch are repacked against that pin, so each one now declares `[1.2.1,2.0.0)` (`>=1.2.1 <2.0.0` on Fabric) instead of the 1.2.0 range the previous builds still carried.

## 1.6.0-rc.1 (2026-11-25)

### This release

- The version line leaves the `pre` suffix: all five `mod_version` values go from `1.6.0-pre.5+<loader>` to `1.6.0-rc.1+<loader>`; the prerequisite `starengine_version` is pinned to the stable `1.2.0`, with the Fabric `depends.starengine` range now `>=1.2.0 <2.0.0` and NeoForge/Forge `[1.2.0,2.0.0)`.
- Fixed the Astral Anvil playing no anvil sound on use: on all five lines `AstralAnvilMenu` now fires `levelEvent(1030)` in the same branch that pops the result item (dispatched through `this.access.execute`), distinct from the screen open/close sounds.
- Fixed the End portal sound being far too loud: on all five lines the `InkShadowPortalEntity` sound volumes drop by 30% — `0.5→0.35`, `0.6→0.42`, `0.8→0.56`, 20 entries total.
- Updated the Abyss Larva (`sykes_note`) sign text: across the five lines, 15 language files (`zh_cn` / `en_us` / `ja_jp`) move to the v2 wording and drop the retired retaliation-damage description.
- Prerequisite StarEngine shipped `1.2.0` stable (no functional change from `1.2.0-pre.2`, version metadata only): `publishToMavenLocal` on all five platforms reported `BUILD SUCCESSFUL in 8m 20s` (38 actionable tasks), installing `starengine-{fabric-1.20.1,fabric-1.21.1,forge-1.20.1,neoforge-1.21.1,neoforge-26.1.2}-1.2.0.jar` into `~/.m2/repository`.
- Migration to the D: drive: `org.gradle.java.installations.paths` in `gradle.properties:10` now points at the JDKs actually installed here — `C:/Program Files/Microsoft/jdk-17.0.21.102-hotspot`, `jdk-21.0.13.102-hotspot`, `jdk-25.0.5.102-hotspot`.
- Verification for this batch: one five-line `compileJava` invocation passed — `BUILD SUCCESSFUL in 2m 45s`, 8 actionable tasks; main class output fabric-1.20.1 911 / fabric-1.21.1 901 / forge-1.20.1 681 / neoforge-1.21.1 657 / neoforge-26.1.2 665 classes. Builds must go through the local proxy (`-Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897`); direct connections to maven.neoforged.net and maven.fabricmc.net time out. Not pushed, not tagged, not published.
## 1.6.0-pre.5 (2026-11-23)

### This release

- Fixed the Abyss Tentacle attack animation never stopping: on all five lines, `animation.tentacleattack` in `sykestentacle.animation.json` changes from `loop: true` to `false`. This matches GeckoLib's `RawAnimation.thenPlay` → `LoopType.DEFAULT`, which follows the JSON loop flag, so the attack now plays once.
- Fixed missing item tooltips in the NeoForge 1.21.1 Astral Anvil screen: `AstralAnvilScreen.render` now calls `this.renderTooltip(guiGraphics, mouseX, mouseY)` after `super.render`, restoring vanilla item tooltips for both the input slot and the player inventory. The 26.1.2 line uses the newer render-state API and is unaffected.
- Fixed the attack-power readout briefly counting the old weapon after moving a tool out of the hotbar: all five `DiceCombatModifiers.attackDamageExcludingHeldWeapon` copies remove the "no held weapon → read the attribute directly" early return. They now always recompute from the `AttributeInstance` and exclude both the current and previous tick's held-weapon modifiers (`LAST_HELD_WEAPON_MODIFIERS`, a `WeakHashMap`), eliminating the stale weapon value that the dice screen could show for up to one second (20-tick refresh); on fabric-1.21.1, `heldWeaponModifierIds` now uses `ItemStack.forEachModifier` instead of `Item.getDefaultAttributeModifiers()`, fixing an empty weapon-modifier set after the 1.21.1 component migration that still let the weapon bonus into the readout.
- Abyss Tentacle second pass: removed the 1-point retaliation damage when the tentacle is attacked. Normal hostile mobs keep their aggro on the tentacle; elites/bosses that attack it first receive/stack an Abyss Mark, then their aggro is redirected to the mark's actual owner (only if that player is online, alive, and in the same dimension). If the owner is offline, dead, or in another dimension, the target is left unchanged.
- Implementation: on all five lines `SykeTentacleEntity.hurt` / `hurtServer` now only call `redirectEliteAggro`; the helper gates on `EliteTargets.isEliteOrBoss` and resolves the owner with `AbyssMarkManager.getOwner`. The normal-mob `aggroNearbyEnemies` path is unchanged.
- Fixed the NeoForge 26.1.2 tentacle being unselectable by hostile mobs: `setInvulnerable(true)` in the constructor made `canBeSeenAsEnemy` return false, and 26.1.2's `Mob.setTarget` performs that check. Added `canBeSeenAsEnemy()` returning `isAlive() && !isRemoved()`, keeping damage immunity while restoring targetability.
- Version: all five `mod_version` values bump from `1.6.0-pre.4+<loader>` to `1.6.0-pre.5+<loader>`; `starengine_version` stays `1.2.0-pre.2`.
- Verification for this batch: five-line `compileJava` passed; live regression on all five lines verified the one-shot tentacle attack animation, Astral Anvil item tooltips on both the input and inventory slots, no weapon bonus in the attack-power display after removing a tool, and tentacle v2 (normal mobs keep aggro, elites/bosses are marked and redirected, no retaliation). After the fabric-1.21.1 held-weapon modifier fix, the line was recompiled (`BUILD SUCCESSFUL in 9s`) and retested. Evidence: `work/live-pre5/<line>/evidence.md`. Not pushed, not tagged, not published.

## 1.6.0-pre.4 (2026-11-22)

### This release

- Abyss Larva passive performance: the five `AbyssMarkManager` copies now maintain a `MARKED_BY_OWNER` owner→target-UUID index. `apply` / `setOwner` / `clearOwner` keep it in sync; `countMarkedFor` walks only that owner's targets instead of scanning `ServerLevel.getAllEntities()` on every refresh. The index is rebuilt lazily on the first refresh or a dimension change, skips unloaded entities by UUID lookup, and prunes dead / expired / removed targets.
- Version: all five `mod_version` values bump from `1.6.0-pre.3+<loader>` to `1.6.0-pre.4+<loader>`; `starengine_version` stays `1.2.0-pre.2`.
- Verification for this batch: five-line `compileJava` passed. P0 `neoforge-1.21.1` live: 10 unmarked zombies were not counted by `countMarkedFor`; the player and a second owner (FakePlayer) each reported `count=1` and `ATTACK_DAMAGE=2`; after killing them the values returned to `0/1`; one Husk layer expired after 125s with `stacks=0`, owner retained, `count=0`, `attack=1`, and the Husk alive. The other four lines were not live-tested.
- This batch is not pushed, tagged or published.

## 1.6.0-pre.3 (2026-11-22)

### This release

- Sign recipe fix: on all five lines the 3×3 center ingredient of `al_sign` (Young Master), `inkshadow_sign` (InkShadow) and `souri_sign` (Souri) changes from **blank chip** to **blank sign**. Updated the five `datagen/ModRecipeProvider` files (`.define('C', …)`, `.unlockedBy("has_blank_sign", …)`) plus 15 generated recipe JSONs and 15 advancement JSONs. These three recipes were the only ones inconsistent with every other sign (all of which use a blank sign in the center) and dated back to the first-pass placeholder.
- Sign recipe correction (user follow-up, 2026-11-22): `lingling_sign` (LingLing) changes its center from **redstone block** to **blank sign** (pattern `PDP/DCD/PTP`), updating the five providers plus 5 recipe JSONs and 5 advancement JSONs. Its earlier “user-specified pattern exception” registration is revoked, so all 36 signs follow the unified rule again.
- Full audit of all 36 sign recipes (180 recipes across five lines): 35 now have a blank sign in the center, and `blank_sign` itself is the base-material recipe. No other sign misuses blank chip or a redstone block.
- Abyss Larva sign (`sykes_sign`) passive rework: the first passive now grants 1 Abyss Mark to hostile targets entering the Abyss zone, then +1 stack per Abyss Tentacle hit, capped at 20; the second passive no longer mentions the cap; a new third line grants +1 attack per living target you marked, removed when that target dies.
- Abyss Marks are bound to the applier until the target dies: other players cannot apply a mark, but entering the Abyss zone or being hit by a tentacle still adds stacks. Natural expiry only removes stacks and the attack bonus, not the binding.
- Implementation: five `AbyssMarkManager` copies store the binding in an `astral_dice_abyss_owner:<uuid>` scoreboard tag and count only living `Enemy` targets; `SykesSignItem.curioTick` refreshes the attack bonus every 20 ticks and clears it when unequipped or without dice; `SykeTentacleEntity` scans zone entrants every 5 ticks and adds a stack on `performStrike`; player attacks no longer apply marks, they only scale with existing stacks. 15 language files updated.
- Verification for this batch: five-line `compileJava` passed; sign-recipe gate readings carry over from the earlier run of this version (175/175 blank-sign centers, collisions=0 on the three gated lines).
- Versions: all five `mod_version` values move from `1.6.0-pre.2+<loader>` to `1.6.0-pre.3+<loader>`; `starengine_version` stays `1.2.0-pre.2`. The pre.2 note that pre.3 was only an internal label is superseded by this real release (version label reused).
- Verification: `temp/verify_sign_recipes.py` exits 0 (175 sign blocks / 175 blank-sign centers with no exception; all four target recipes `key.C = astral_dice:blank_sign`); `scripts/verify/verify_crafting_recipe_uniqueness.py` reports shaped=115 / collisions=0 on each of the three gated lines; `tools/verify_sign_display_names.py` passes.
- No live client/server smoke was run in this batch; not pushed, not tagged, not published.

## 1.6.0-pre.2 (2026-11-19)

### This release

This is the final parity build for the 2026-11-19 mainline alignment. The intermediate `1.6.0-pre.3`, `pre.4` and `pre.5` labels were internal iterations and are folded into this entry.

- P1 dedupe: removed 13 local copies that duplicated StarEngine classes — `fabric-1.20.1` (`PartyRelations`, `EffectTimerGuard`, `EliteTargets`, `HoldToSelect`, `SelfTargetable`), `fabric-1.21.1` (the last four) and `neoforge-26.1.2` (`PartyRelations` plus the last three). All references now import `com.merlinkitsune.starengine.{combat,event,target}`.
- Both Fabric lines install `EffectTimerGuard.setTimerSource(new SignTimerSourceAdapter())` after the platform factory; `SignTimerSourceAdapter` and `ModAttachments.EFFECT_TIMER_ENDS` use the library `EffectTimerGuard.TimerEntry` directly with defensive copies. `PartyRelations#reportBackends()` now prints `AP_PARTY:`; the two test fixtures and the Fabric setup comments were retargeted.
- A/B content ownership: moved the 18 StarEngine MobEffect classes to `common/.../astral_dice/effect`, `Rarity` to `.../astral_dice/item`, and the five per-line `AstralRarities` shims to each line's `.../astral_dice/item`; 24 new source files. Rewrote 100 `starengine.effect` references, 25 `starengine.item.Rarity` references and 40 `starengine.item.AstralRarities` references; removed 95 same-package imports; retargeted both NeoForge `META-INF/enumextensions.json` files to `com/merlinkitsune/astral_dice/item/AstralRarities`.
- C split: added `common/.../astral_dice/component/AstralGameplayConstants.java` with 25 content fields and `cardCostForStar(int)`; StarEngine `GameplayConstants` keeps only the eight generic fields. Rewrote 178 consumer files (142 content-only, 36 mixed): 429 new simple references plus 182 new fully-qualified references; `GameplayConfigValues` unchanged.
- Public API parity: StarEngine now owns 37 logical Astral API classes (38 physical files) under `com.merlinkitsune.starengine.api.astral`; `AstralDiceApi` has 103 `public static` methods and `AstralDiceService` has 101. The mainline's old 39 physical API files / 15 unique classes are deleted.
- Mainline implementation: added `apiimpl/AstralDiceServiceImpl` and `PlayerLikeTargetsAdapter`, `item/card/DiceCardLoadout`, five `item/dice/DiceLoadoutAccess`, five `combat/CombatApiAdapters`, and three `item/card/CardUseService`; five entrypoints install `AstralDiceApi.install(new AstralDiceServiceImpl())` before content registration.
- Platform seam: `AstralDicePlatform` now carries the dev-line 207-line contract; all five implementations carry the ~221-line dev version (player-like registration, sign activation, combat modifiers, events/effects, economy, card inventory).
- Events and choice: the four event metadata classes and the `AstralEvent` record are now library-side; the mainline's 25 per-line event API files and five `CardChoiceType` files are gone. Five `CardChoiceManager` copies remain, but import the shared enum and route `matchesCardChoice` through the API.
- Combat and economy seams: five `DiceCombatEvents` now fire `CombatResolutionListeners` on both the player and participant paths; `PlayerLikeWallets.resolve` falls back to `AstralDiceApi.playerLikeWallet` and `PlayerLikeTargets.giveItem` uses `ResourceConversion`.
- Package migration: `TargetType` moved to `api.target`, `HostileTargets` to `api.combat`; the library's five build files pick up `common/src/main/java-rl` for the `ResourceLocation` `AstralEvent`.
- Verification: library `clean publishToMavenLocal --offline --no-daemon` passed in 13s; five m2 `1.2.0-pre.2` jars each carry 47 `api/astral` entries. Mainline five-line `clean assemble --no-daemon --no-configuration-cache` passed in 11s; jars: fabric-1.20.1 3,362,853 B, fabric-1.21.1 3,399,442 B, forge-1.20.1 3,121,422 B, neoforge-1.21.1 3,071,135 B, neoforge-26.1.2 3,290,021 B.
- Artifact checks: every mainline jar contains `apiimpl/AstralDiceServiceImpl.class` and none of the old `AstralDiceApi`, `event/api/AstralEvent` or `choice/CardChoiceType` classes. Forge build-info is `1d376ae0` / 681 classes; NeoForge 1.21.1 is `1d376ae0` / 657 classes.
- No gameplay values changed by the C split; no live client/server smoke was run in this batch. Not pushed, not tagged, not published.

**Internal pre.4, folded into pre.2 (gameplay constants)**

### Constant split verification

- The intermediate library pin was `1.2.0-pre.4`. All five lines passed `clean assemble --offline --no-daemon`. All five mod JARs contained `AstralGameplayConstants` and the five library JARs had no gameplay content fields.
- The content fields became final and derived tick values became compile-time constants. `applyConfig` continued to update the shared configuration fields only.

**Internal pre.3, folded into pre.2 (content ownership)**

### Content migration verification

- The intermediate library pin was `1.2.0-pre.3`. All five lines passed `clean assemble --offline --no-daemon`. The mod JARs carried the 18 effects and the migrated rarity classes, and the library JARs no longer carried those classes.
- The NeoForge enum extension targets changed during the migration. The five rarity entries still needed a client startup check at the time of this build.

**P1 deduplication baseline (pre.2)**

### Platform verification

- Fabric 1.20.1 switched to the library implementation of the timer source. The platform checks found no local copies of the shared classes and verified the library's `TimerEntry` and `setTimerSource` symbols.
- The baseline change touched 135 tracked files. The five mainline JARs and their matching Maven-local StarEngine `1.2.0-pre.2` builds were verified together.
- Removing the local `EliteTargets` and `PartyRelations` copies enabled the library's third-party party backend where the former Fabric `EliteTargets` implementation always returned `false`.

## 1.6.0-pre.1 (2026-11-16)

### This release

- First pre-release of 1.6.0, folding the `26.4-SNAPSHOT.1`–`.76` development line into `multi-main`. The four release lines remain NeoForge 1.21.1, Forge 1.20.1, NeoForge 26.1.2 and Fabric 1.20.1; Fabric 1.21.1 stays on the P1 scaffolding line.
- StarEngine 1.2.0-pre.1 on five platforms: content registries, wallet API, four-phase damage hooks, damage categories, attack/defense stat hooks, vendored GeckoLib and the new fabric-1.21.1 library line. All five main lines pin `1.2.0-pre.1`; the declared upper bound is `2.0.0`.
- `AstralDiceApi` exposes content queries, wallet read/write/transfer, category-filtered damage hooks and `BASE`/`ADDITIVE`/`MULTIPLICATIVE`/`FINAL` attack/defense hooks. NeoForge 1.21.1 and Forge 1.20.1 install the damage classifiers and stat support; the other three lines compile without installing them.
- Companion KubeJS addon `0.0.2` (separate repository): server-script bindings for content, wallet, damage and stat hooks, with the repository-root logo and a required `astral_dice` dependency `[1.6.0-pre.1,)`. Hooks are cleared on script reload and client scripts are rejected.
- Brought the latest development assets and docs into `multi-main`: `images/`, six new `.bbmodel` sources, refreshed AGENTS/DSH rules, and the 1.5.1 release fixes (meito discount NPE, Forge 47.1.47 compatibility, four-line CurseForge upload).
- Validation: five-line release build and the addon's two-line build passed; the NeoForge 1.21.1 and Forge 1.20.1 live KubeJS probes from `26.4-SNAPSHOT.76` cover content counts, freeze state, damage categories, wallet and damage/stat hook registration. That code path is unchanged in this release except for the version pins and the companion addon metadata.
- Sign display names now follow the official wiki: the Z3000 sign reads `Z3000 Sign` / `ゼット3000のスタンド` (English wiki page name and `CharPlayable.nameJapanese`), while the Chinese name stays the community's `垃圾桶立牌` rather than the wiki character title, and the `mamushi_note` tooltips now name the Souri sign by its item names (`Amakawa Souri Sign` / `天川蒼鯉のスタンド`). `tools/sign_display_names.json` now lists 37 signs and `verify_sign_display_names` passes.

- Transfer panel layout: the selected-row arrow moved right (TP_SELECT_X 66 -> 78, keeping 2px clear of the scrollbar thumb) and the player-name column widened from 42px to 52px; synchronized across all five lines.

## 26.4-SNAPSHOT.76

### This line

- Added the public combat API under `com.merlinkitsune.astral_dice.api.combat`: `DamageCategory` (`DICE_MELEE`, `RANGED`, `MAGIC`, `GUN`, `SKILL`, `OTHER`), `DamageCategoryResolver`, `CombatStat` (`ATTACK`, `DEFENSE`), `CombatStatStage` (`BASE`, `ADDITIVE`, `MULTIPLICATIVE`, `FINAL`), `CombatStatContext`, `CombatStatHook`, `CombatStatHandle` and `CombatStatHooks`. Hooks run in descending priority order, exceptions are isolated and logged, display-only contexts bypass hooks, and registration is rejected until the line installs support.
- Extended `AstralDiceApi` with `signs()`, `chips()`, `signIds()`, `chipIds()`, `diceTierIds()`, `isContentFrozen()`; wallet `walletAvailable`/`walletBalance`/`walletHasBalance`/`walletDeposit`/`walletWithdraw`/`walletTransfer` (best-effort transfer with refund); damage-category `installDamageCategoryResolver`/`damageCategory`/`isDamageCategorySupported`; category-filtered `registerDamageHook`; and `installCombatStatSupport`/`isCombatStatSupported`/`registerCombatStatHook`. The existing phase-only `registerDamageHook` and `freezeContent` remain.
- NeoForge 1.21.1 and Forge 1.20.1 install `SpellDamageRegistry::damageCategory` and combat-stat support in common setup; the other three lines compile without installing them. The served lines classify damage as `SKILL` → `GUN` → `MAGIC` → `RANGED` → `DICE_MELEE` → `OTHER`, reusing the existing firearm/spell evidence tables. The gun classification is independent of `GameplayConstants.ALLOW_FIREARM_DAMAGE`, which only affects the spell whitelist.
- Wired combat-stat hooks into `DiceCombatEvents` on both served lines: attack `BASE` after the base attack power and before built-in attack modifiers; attack `ADDITIVE`/`MULTIPLICATIVE` after the built-in loop; attack `FINAL` immediately before `DiceBattleResolver.resolve`; defense `BASE` after the formula and before `defenseBaseDice`/`defenseCardSum`; defense `ADDITIVE`/`MULTIPLICATIVE`/`FINAL` after the padman bypass and before resolution. The combat context uses `display=false`; HUD and tooltip values do not include script hooks.
- Added the standalone KubeJS addon `0.0.1` (separate repository) with a shared two-line reflection binding: content registration/query, wallet read/write, category-filtered damage hooks, attack/defense hooks, the repository-root `logo.png`, and metadata requiring `[26.4-SNAPSHOT.76,)`. The addon is server-script-only; hooks are cleared on reload.
- Validation: five-line `.76` build exit 0 (`BUILD SUCCESSFUL in 8s`, 44 tasks: 32 executed / 12 up-to-date; five `.76` jars), plus the addon's two-line build. NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-202859.log`): `Astral Dice KubeJS 0.0.1 loaded (KubeJS 7, NeoForge 1.21.1)`; probe `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true;magicCategory=magic;diceCategory=dice_melee;walletBalance=166`; behavior probe `cancelHealth=20->20`, `plainHealth=20->16`, attack `BASE` hook `runs=1`, defense `BASE` hook `runs=1`. Forge 1.20.1 live (`scripts/test/win/logs/1.20.1-20261115-203634.log`, with the unrelated Carpet test dependency temporarily excluded via a test-only Gradle init script): `Astral Dice KubeJS 0.0.1 loaded (KubeJS 6, Forge 1.20.1)`; probe `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true`; behavior `cancelSeen=magic/incoming/4/4;cancelHealth=20->20;plainHealth=20->16;statSeen=attack/base/0.20800000056624413;statTargetHealth=0;defenseSeen=defense/base/0;defenseTargetHealth=19`.

## 26.4-SNAPSHOT.75

### This line

- Wired the main mod's built-in signs and chips into the StarEngine content registries. `BuiltinContent` registers 36 signs and 70 chips in common setup on all five lines, before the server-start freeze; `blank_sign` and `blank_chip` are excluded. Sign descriptors use school `generic` and `GameplayConstants.SIGN_ACTIVE_COOLDOWN_TICKS`; chip descriptors use the shop data's school/category, base price 10 and tier weight 6/3/2 (rare/epic/legendary). The tables are static and must be kept in sync with the item/shop data.
- Validation: five-line `.75` `build` exit 0 (`BUILD SUCCESSFUL in 12s`, 44 tasks: 32 executed / 12 up-to-date; five `.75` jars in `build/libs`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-191546.log`): `Signs.size()=36`, `Chips.size()=70`, both frozen after server start; sample descriptors `parunan_sign/generic/3600` and `atm_chip/STARLIGHT/ECONOMY/10/6`; `blank_sign` and `blank_chip` resolve to null; all 70 chip descriptors are non-null. The freeze log is at `:6421`, mod-loaded at `:4795`. The game was stopped after the probe.

## 26.4-SNAPSHOT.74

### This line

- Content registries (`DiceTierRegistry`, `DiceTiers`, `Signs`, `Chips`) now freeze after server start (`ServerStartedEvent` on NeoForge/Forge, `ServerLifecycleEvents.SERVER_STARTED` on Fabric) instead of during common setup. KubeJS server scripts load after common setup; freezing there would reject `AstralDice.registerSign/registerChip` from scripts. Late registration after freeze still throws `IllegalStateException`.
- Documented DEATH-phase cancellation semantics in `DamageBridge`: cancelling only suppresses platform death processing (drops, death message); it does not restore health or keep the entity alive. Use POST to restore health or rewrite the damage in INCOMING/AFTER_ARMOR if survival is intended.
- Validation: five-line `.74` build exit 0 (`BUILD SUCCESSFUL in 24s`, 44 tasks: 37 executed / 7 up-to-date; five `.74` jars in `build/libs`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-185541.log`): the KubeJS pre-freeze script registered `kubejs_prefreeze_sign` at :5964, the freeze log appeared at :6422, and the probe returned `sign=true;signCount=1;frozenSign=true;frozenChip=true;frozenTiers=true;frozenRegistry=true;lateSign=...IllegalStateException: content registry sign is frozen`. No client visual check in this batch.

## 26.4-SNAPSHOT.73

### This line

- Fixed nine shared shop card entries whose item IDs did not match the registered items (`monster_laser_card` → `effect_card_monster_laser`, `chocolate_cake` → `effect_card_chocolate_cake`, `you_have_i_have` → `effect_card_you_have_i_have`, `monster_brick_card` → `effect_card_monster_brick`, `hamburger` → `effect_card_hamburger`, `luxury_feast` → `effect_card_luxury_feast`, `express_delivery` → `effect_card_express_delivery`, `orbital_strike_card` → `effect_card_orbital_strike`, `directional_blast_card` → `effect_card_directional_blast`). All nine resolved to `minecraft:air`, so the card-trade validator logged nine “excluded item: <air>” errors and the shop pool contained empty entries.
- `CardShopCatalog.applyData` now skips unparsable or unregistered card item IDs and logs an error instead of adding an air `PoolEntry`; a bad shop data pack can no longer put empty cards on a shelf.
- Validation: five-line `.73` build exit 0 (`BUILD SUCCESSFUL in 14s`, 44 tasks: 32 executed / 12 up-to-date; five `.73` jars in `build/libs`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-184222.log`): all 23 shop cards resolve to registered items, `CardShopCatalog.entries()` has 23 entries and `CardTradeFilter.validatePool` reports 0 bad; log lines `:6137` (shop pool 23, abnormal 0) and `:7731` (smoke_reload 23, abnormal 0). The three Curios `scroll/feet/spellbook is not a registered slot type!` errors are unrelated to this change.

## 26.4-SNAPSHOT.72

### This line

- Forge 1.20.1 and both Fabric lines now expose all four StarEngine damage phases. Forge still has no native post-health event, so POST is derived from the health delta around `LivingEntity#actuallyHurt`: HEAD records the entry health, RETURN fires POST only when health actually dropped.
- Fabric 1.20.1 / 1.21.1 add AFTER_ARMOR and POST through `LivingDamageBridgeMixin`: it wraps the `setHealth` call inside `LivingEntity#actuallyHurt`, dispatches AFTER_ARMOR with the post-armor/absorption loss (cancel or rewrite), then dispatches POST with the real health loss. This also covers lethal damage, which Fabric 1.21.1's `AFTER_DAMAGE` skips.
- Removed the Fabric 1.21.1 `AFTER_DAMAGE` registration to avoid duplicate POST and the lethal-damage blind spot. `ALLOW_DAMAGE` remains cancel-only and is still mapped to INCOMING.
- Mixin registration: `bridge.LivingDamagePostBridgeMixin` (Forge) and `bridge.LivingDamageBridgeMixin` (both Fabric lines). Damage sources are carried through ThreadLocal stacks so nested damage stays paired.
- Validation: five-line `build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks: 27 executed / 17 up-to-date; `.72` jars in `build/libs`). The Forge refmap maps the mixin to `m_6475_`; the Fabric final jars contain the remapped `method_6074` / `method_6033` targets. No live-client testing in this batch.

## 26.4-SNAPSHOT.71

### This line

- Wired the StarEngine damage-hook chain into the main damage events. NeoForge 1.21.1 and 26.1.2 dispatch all four phases (INCOMING, AFTER_ARMOR, POST, DEATH); Forge 1.20.1 dispatches INCOMING, AFTER_ARMOR and DEATH (no native post event); Fabric 1.21.1 dispatches INCOMING, POST and DEATH; Fabric 1.20.1 dispatches INCOMING and DEATH.
- Fabric's `ALLOW_DAMAGE` can cancel but cannot rewrite the incoming amount; its bridge treats amount changes as advisory. Forge lacks a native post-damage event, and Fabric 1.20.1 lacks a post/after-armor event; these gaps are documented in the bridge classes.
- No hooks are registered by default, so the event wiring is behavior-neutral until a mod registers a hook.
- Validation: five-line `build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks: 32 executed / 12 up-to-date; `.71` jars in `build/libs`). No live-client testing in this batch.

## 26.4-SNAPSHOT.70

### This line

- The card shop and chip shop pools are now data-pack driven on all five lines. `data/<namespace>/astral_dice/shop/*.json` declares the 23-card pool and the 70-chip pool (id, tier, school, category, weight, combat flag and star gate); the built-in pools remain the fallback when no valid file is present.
- Added `ShopData` and a shop snapshot in `AstralDiceDataStore`. Each line registers a shop reload listener; `ChipShopCatalog` and `CardShopCatalog` swap their active pool/index after a reload without restarting the server.
- Fabric 1.20.1/1.21.1 use the same default data; the barricade card continues to resolve through the Fabric `byItemId` helper, so the Fabric pool is semantically identical to the Neo/Forge pool.
- Validation: five-line `build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks: 32 executed / 12 up-to-date; `.70` jars in `build/libs`). No live-client testing in this batch.

## 26.4-SNAPSHOT.69

### This line

- The Astral Anvil and loot injection are now data-pack driven on all five lines. `data/<namespace>/astral_dice/anvil/*.json` controls star-coin costs, XP costs, max star, the material tag and per-item denominations; `data/<namespace>/astral_dice/loot/*.json` controls chest and entity injection through native loot tables.
- Removed the old hardcoded anvil values and the NeoForge GLM / `onLivingDrops` / four-pool paths. The default data lives in `common/src/main/resources`; NeoForge and Forge use deferred reload queues, while Fabric parses the pack from `LootTableEvents.MODIFY` (Fabric 1.21.1 falls back to the packaged default until the server starts).
- Native tables now cover the common/end-city/buried-treasure chests, star coins and the special star-plate tiers (wither, warden, elder guardian, ghast, wither skeleton, guardian, generic monster). Ordinary mob star-plate odds are unified at 1%; wither 5; ender dragon 100%.
- Validation: five-line `build` exit 0 (`BUILD SUCCESSFUL in 14s`, 44 tasks: 32 executed / 12 up-to-date; `.69` jars in `build/libs`). No live-client testing in this batch.

## 26.4-SNAPSHOT.68

### This line

- The Astral Anvil GUI no longer draws the gray `playerInventoryTitle` (“Inventory”) above the player inventory on all five lines. The NeoForge 1.21.1 screen no longer calls `super.renderLabels`; the other four lines drop their explicit inventory-label draw.
- The anvil title is now rendered from a fixed `container.astral_dice.astral_anvil` component with a Chinese fallback, so the screen no longer depends on the menu-provided title (which could be blank or a raw ID on some loaders).
- Validation: five-line `:build` exit 0 (`BUILD SUCCESSFUL in 18s`, 44 tasks: 37 executed / 7 up-to-date; log `temp/build-68.log`). Live clients on NeoForge 1.21.1, Forge 1.20.1, NeoForge 26.1.2, Fabric 1.20.1 and Fabric 1.21.1 all opened the Astral Anvil GUI with the title “星愿铁砧” and no gray inventory label: `run/neoforge-1.21.1/screenshots/2026-11-15_14.26.40.png`, `run/forge-1.20.1/screenshots/2026-11-15_14.28.57.png`, `run/neoforge-26.1.2/screenshots/2026-11-15_14.29.25.png`, `fabric-1.20.1/run/client/screenshots/2026-11-15_14.30.00.png`, `fabric-1.21.1/run/client/screenshots/2026-11-15_14.30.28.png`.

## 26.4-SNAPSHOT.67

### This line

- The Astral Anvil no longer resets star level or returns cards under `experimental_star_upgrade`; both the Astral Anvil and the vanilla anvil now always add exactly one star and keep the input dice's applied cards.
- Moved that reset to dice-tier crafting (plain → golden → diamond). With `experimental_star_upgrade` on, the crafted dice is reset to 0★ with no applied cards and zero used attack/defense cost; its card capacity is reset to the 0★ value. The parent dice's applied cards are returned to the player. Crafting inputs and card costs are not refunded (option B).
- Added `DiceUpgradeCraftHandler` on all five lines (server-side, experimental only); both Fabric lines register it explicitly. Removed the anvil menu/handler reset branch and the `ANVIL_STAR_RESET_CARDS_RETURNED` log.
- The JEI `astral_dice:astral_anvil` page no longer shows `Reset X★ → 0★`; the `star_reset` key was removed from all 15 language files, and the config comments now describe the crafting reset instead of an anvil reset.
- Validation: five-line `compileJava` exit 0 (`BUILD SUCCESSFUL in 17s`, 8 tasks; log `temp/compile-b-all-2.log`). Five-line `.67` `:build` exit 0 (`BUILD SUCCESSFUL in 21s`, 44 tasks; 37 executed, 7 up-to-date; log `temp/build-67.log`); all five `.67` jars contain `DiceUpgradeCraftHandler` and were deployed to `run/<line>/mods`. NeoForge 1.21.1 live with `experimental_star_upgrade=true` (`scripts/test/win/logs/1.21.1-20261115-134430.log`): crafted a `golden_dice` in a crafting table from a carded 2★ `astral_dice:dice` (medium card) + 4 gold ingots + 4 star coins; the result was 0★ with empty `appliedStones`, used attack/defense cost 0/0 and capacity 3/3. Taking it returned one `astral_dice:attack_card_medium` (log `:9453`: `CRAFT_STAR_RESET_CARDS_RETURNED player=Dev source=astral_dice:dice star=2->0 cards=1`), and neither the gold ingots nor the star coins were refunded. A second carded 2★ dice in the Astral Anvil upgraded to 3★ with its medium card retained and 25 star coins consumed (64→39), confirming the anvil no longer resets. Clicking the anvil arrow opened the JEI `astral_dice:astral_anvil` page; it reads `星阶 0→1 · 15 星币 / 升级花费：5` with no `重置` text; screenshot `temp/astral-anvil-evidence/neoforge-1.21.1/jei-67-no-reset.png` (sha256 `1f58b4ca2bb801358fd1539dc6873b79661d2d89bdb23d2172d89a0d9c639a92`). The other four lines were built but not live-tested in this batch.

## 26.4-SNAPSHOT.66

### This line

- Fixed the Astral Anvil JEI entry with empty slots: left-clicking the arrow with no items now opens the `astral_dice:astral_anvil` category and lists all 39 upgrade recipes (13 dice × 0/1/2 stars) instead of requiring the input or result slot to contain an item; the 'Show Recipes' tooltip also appears when the GUI is empty. `AstralAnvilJeiBridge` now accepts an empty stack, and the plugin passes the complete recipe list to `RecipesGui` for that case.
- Validation: five-line `.66` `:build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks; 32 executed, 12 up-to-date; log `temp/build-66.log`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-132255.log`, loading `astral_dice-26.4-SNAPSHOT.66+neoforge_1.21.1.jar`, `experimental_star_upgrade=false`): cleared the inventory, placed an Astral Anvil at `(8,-60,5)`, opened the empty GUI, then left-clicked the arrow; `mc.screen` changed from `AstralAnvilScreen` to JEI `RecipesGui`, the category contained 39 recipes on page `1/14`, all upgrade entries (star 0→1 / 1→2 / 2→3, Upgrade Cost 10); screenshot `run/neoforge-1.21.1/screenshots/2026-11-15_13.23.52.png`. The other four lines were built but not live-tested in this batch.

## 26.4-SNAPSHOT.65

### This line

- Fixed the Astral Anvil JEI page layout on all five lines: the category is now 128 px wide instead of 180 px, so JEI centers the recipe panel instead of leaving a wide empty margin on the right.
- Clicking the anvil arrow now sends all 39 upgrade pages (13 dice × 0/1/2 stars) to JEI, with the page matching the input dice and current star level moved to the front. Previously only that single recipe was sent, so the GUI always showed page `1/1` and only the plain dice cost.
- Each page now reads its own dice and star level: with `experimental_star_upgrade` off every die shows the 10-level cost; with it on, dice in `dice_t0`…`dice_t4` show 5/10/15/20/30 and untiered dice show 5, while star-coin costs remain 15/20/25 by star level.
- Renamed the JEI cost line from `Enchant Cost` to `Upgrade Cost` (zh: 升级花费, ja: アップグレード費用) in all 15 language files.
- Validation: five-line `.65` `:build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks; 32 executed, 12 up-to-date; log `temp/build-65.log`); all five `.65` jars contain `AstralAnvilJeiCategory.recipesStartingWith` and the renamed `Upgrade Cost` strings. NeoForge 1.21.1 live normal mode (`scripts/test/win/logs/1.21.1-20261115-123420.log`, `experimental_star_upgrade=false`): a `diamond_dice` + 64 star coins showed `cost=10`; clicking the arrow opened `astral_dice:astral_anvil` with the panel centered, page `1/14`, and all 39 entries (13 dice × 0/1/2 stars) read `Upgrade Cost: 10`; screenshot `temp/astral-anvil-evidence/neoforge-1.21.1/jei-65-normal.png`. Experimental mode (`scripts/test/win/logs/1.21.1-20261115-123622.log`, option on): a `nether_star_dice` (t4) + 64 star coins showed `cost=30`; the JEI page starts with `Reset 0★ → 0★` and `Upgrade Cost: 30`, and the 39-entry list splits 3/9/15/9/3 across XP 5/10/15/20/30; screenshot `.../jei-65-experimental.png`. The other four lines were built but not live-tested in this batch.

## 26.4-SNAPSHOT.64

### This line

- Added a JEI recipe shortcut to the Astral Anvil screen on all five lines. Left-clicking the gold arrow now opens the dedicated `astral_dice:astral_anvil` JEI category, which lists the 13 dice × 0/1/2 stars (39 upgrade rules) with the astral anvil as catalyst, star coin cost, and XP cost. The exact page is chosen from the input dice's item and current star level, so it shows the anvil star-upgrade rule rather than the dice's crafting recipe. Hovering the arrow shows a 'Show Recipes' tooltip while JEI is available; the screen talks only to the JEI-free `AstralAnvilJeiBridge`, so the mod still loads without JEI. `AstralAnvilJeiPlugin` is discovered by `@JeiPlugin` on NeoForge/Forge and registered under `jei_mod_plugin` in both Fabric `fabric.mod.json` files; all 15 language files carry the new category and tooltip keys.
- Added `DiceStarUpgrade.starLevel(ItemStack)` (non-dice → -1) so the JEI category and arrow match the exact upgrade page without duplicating component-reading logic.
- Made that JEI page mode-aware. With `experimental_star_upgrade` on, every page now reads `Reset X★ → 0★` and keeps the same 15/20/25 star-coin and tiered XP costs as the in-game anvil; with the option off it still reads `Star X→Y · N Star Coins`. All 15 language files carry the new reset key.
- Hid the leftover `astral_dice:vacuum_piece` 'Pipe Prototype' item from gameplay: removed it from all five creative tabs and removed its three NeoForge 1.21.1 language names. The item registration and item model stay because `GrapplingHookRenderer` uses `vacuum_piece` as the internal model carrier for the Z3000 grappling hook; deleting it would break that renderer.
- Validation: five-line `.64` `:build` exit 0 (`BUILD SUCCESSFUL in 3s`, 44 tasks; 21 executed, 23 up-to-date; log `temp/build-64.log`). All five jars contain `AstralAnvilJeiCategory.class`, and every `zh_cn.json` carries `重置 %s★ → 0★`. NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-114726.log`): opened the Astral Anvil GUI, put one `astral_dice:dice` and 64 `astral_dice:star_coin` into the input slots, then left-clicked the arrow. JEI opened `astral_dice:astral_anvil` with page `1/1`: anvil + dice + 15 Star Coins → dice, `重置 0★ → 0★`, `附魔花费: 5` (the test instance has `experimental_star_upgrade=true`; the recipe's own `coinCost` is 15 and `xpCost` is 5). JEI's runtime ingredient inventory returned 1928 item stacks with zero `vacuum_piece` hits, and the creative tab has no Pipe Prototype entry. The other four lines were built but not live-tested in this batch. Screenshot evidence: `temp/astral-anvil-evidence/neoforge-1.21.1/jei-astral-anvil.png` and `...-crop.png` (not committed).


## 26.4-SNAPSHOT.59

### This line

- Fixed the Astral Anvil inventory icon on all five lines. The block model had no `minecraft:block/block` parent, so its item inherited no GUI display transform and rendered as a flat, oversized face instead of a normal block icon. It now inherits the vanilla block GUI transform (30°/225° rotation, 0.625 scale), matching the vanilla anvil item icon. The in-world model, UVs, textures, recipe, and item model are unchanged.
- Validation: five-line `:build` exit 0 (BUILD SUCCESSFUL in 10s, 44 tasks; 32 executed, 12 up-to-date); all five `.59` jars carry the parented block model, and `check_changelog_parity.py` reports `CHANGELOG_PARITY: OK sections=81 entries=1080/1080`. No live run in this batch; this is the standard block GUI display transform, not new rendering code.

## 26.4-SNAPSHOT.58

### This line

- Added the **Astral Anvil** (`astral_dice:astral_anvil`) on all five loader lines: a new anvil-family block that keeps vanilla falling, landing/break sounds, horizontal facing, and never takes durability damage. Its 176×166 anvil-like UI has three input slots (one dice plus two materials) and one result; the material slots are gated by the `astral_dice:astral_anvil_materials` item tag, which starts with only `astral_dice:star_coin`. The block is crafted shapeless from `minecraft:anvil` plus two `astral_dice:star_coin_bag`. It is deliberately not added to the `minecraft:anvil` block tag and its menu never calls `AnvilBlock.damage`, so vanilla anvil damage/removal behavior cannot touch it.
- Vanilla anvil star upgrades remain available. A new common config option, `experimental_star_upgrade` (default `false`, config version 8), controls an experimental path on **both** anvils: when enabled, a successful star upgrade produces a 0★ dice, returns the equipped cards to the player's inventory (survival drops any overflow; creative discards it), and uses tiered XP costs based on the input dice's `astral_dice:dice_t0`…`dice_t4` tags (5/10/15/20/30, fallback 5). With the option off, both anvils keep the existing 10-level cap, star +1, card retention, and 15/20/25 star-coin material costs unchanged.
- Added the five-line assets and wiring: 176×166 GUI texture, 32×32 block texture, block model/blockstate/item model, shapeless recipe, loot table, three-language names/tooltips, pickaxe/needs-iron-tool tags, creative-tab entry, menu type, screen registration, and the 26.1.2 generated blockstate/item-model datagen registrations.
- Validation: five-line `:build` exit 0; an incremental rerun reported BUILD SUCCESSFUL in 2s. All five `.58` jars contain the Astral Anvil classes, GUI/block textures, model, recipe, loot table, and material tag. Review follow-up: the menu's XP-cost `DataSlot` is now written only on the logical server, so a dedicated server with a different `experimental_star_upgrade` value can no longer overwrite the synced cost on the client. Five-line live testing passed on NeoForge 1.21.1, Forge 1.20.1, NeoForge 26.1.2, Fabric 1.20.1, and Fabric 1.21.1: with the option off, a carded 2★ dice upgrades to 3★ with its card retained and shift-click does not duplicate it; the Astral Anvil UI, falling block, and sounds work, and the vanilla anvil block stays intact. With the option on, both anvils produce a 0★ dice, return the card to the player, and apply the 5/10/15/20/30 XP tiers for t0–t4; a full inventory drops the returned card in survival and discards it in creative. Screenshot evidence was captured per line for the block model, both GUIs, the after-take inventory, and the t4 cost.
- Fixed the Astral Anvil block model on all five lines: its UVs were authored in the 32×32 texture's pixel space and exceeded Minecraft's 0–16 model UV range, so the upper sections sampled neighboring atlas sprites and rendered as transparent, colored frames. Every UV pair is now normalized into 0–16; the block texture and model shape are unchanged.
- Fixed a shift-click card duplication in the Astral Anvil menu on NeoForge 1.21.1, Forge 1.20.1, NeoForge 26.1.2, and Fabric 1.21.1: `quickMoveStack` empties the result slot before invoking `onTake`, so the passed stack was empty and the 0★/empty-card check returned the input's cards even when the output still carried them. The menu now recomputes the expected output from the input stack before clearing it. The `cost.set(0)` reset is also server-only now (review P3-A). Fabric 1.20.1 already had the empty-stack fallback and only received the cost guard.
- Fixed the same empty-stack problem in the vanilla anvil's `onAnvilRepair` handler on all five lines: the repair event's `output` is the stack passed to `onTake`, which is empty after a shift-click, so the handler used to skip both card return and chip-shop refresh. It now recomputes the expected output from the left input with `DiceStarUpgrade.resultFor(...)` and uses that for the reset / star +1 checks, then returns cards and grants the refresh as before. This also restores the refresh grant that shift-click could silently lose even with the experimental option off.

## 26.4-SNAPSHOT.53

### This line

- Extended the four flat chip-school tags to Fabric 1.20.1 and Fabric 1.21.1, so all five loader lines now ship `astral_dice:school_starlight` (11 chips), `school_healing` (10), `school_mark` (9), and `school_charge` (11), 41 chips total. The Fabric tag values match the P0 lines byte for byte, follow `ChipShopCatalog.POOL` order, and still exclude the 29 generic chips and `blank_chip`.
- Added `SCHOOL_STARLIGHT` / `SCHOOL_HEALING` / `SCHOOL_MARK` / `SCHOOL_CHARGE` `TagKey<Item>` constants to both Fabric `ModTags.Items`, using each line's `TagKey.create(Registries.ITEM, ...)` factory. The tags remain data-only with no consumer; they are reserved for the future research system.
- Updated `tools/verify_chip_school_tags.py` to require all five lines. Missing or partly missing files, a wrong `item`/`items` directory, extra school files or constants, out-of-order or duplicate values, generic/`blank_chip` leakage, and non-`chips.json` members now fail on every line; Fabric is no longer skipped.
- Validation: the verifier exits 0 on all five lines with `total=41 chips=71`; the five-line `:build` completed with BUILD SUCCESSFUL in 9s (44 tasks; 32 executed, 12 up-to-date), and all five `.53` jars contain the four school JSONs, including both Fabric jars. The eight new Fabric JSONs are byte-identical to the NeoForge 1.21.1 copies, with CRLF, no BOM, and a trailing newline. No live test in this batch: the tags are data-only and still have no in-game consumer.

## 26.4-SNAPSHOT.52

### This line

- Added four flat chip-school item tags on NeoForge 1.21.1, Forge 1.20.1, and NeoForge 26.1.2: `astral_dice:school_starlight` (11 chips), `astral_dice:school_healing` (10), `astral_dice:school_mark` (9), and `astral_dice:school_charge` (11), 41 chips in total. Values follow the `ChipShopCatalog.POOL` order; the 29 generic chips are not tagged, and `blank_chip` is excluded.
- Exposed the tags as `SCHOOL_STARLIGHT` / `SCHOOL_HEALING` / `SCHOOL_MARK` / `SCHOOL_CHARGE` `TagKey<Item>` constants in each line's `ModTags.Items`. They are data-only for now: no consumer uses them yet, and they are reserved for the future research system.
- Added `tools/verify_chip_school_tags.py` to parse each line's POOL and enforce exact tag values/order, three-line mapping identity, the 41/29 split, `chips.json` membership, the platform-specific `item`/`items` directory, no extra `school_generic`, and CRLF/BOM on the new tag files. The two Fabric lines have no school tags yet and are skipped until the files land.
- Validation: the verifier exits 0 with `total=41 chips=71` on all three lines; the five-line `:build` completed with BUILD SUCCESSFUL in 6s (44 tasks; 32 executed, 12 up-to-date), and the three P0 `.52` jars contain the four tag JSONs while the two Fabric jars contain none. No live test in this batch: the tags are data-only and still have no in-game consumer.

## 26.4-SNAPSHOT.51

### This line

- Fixed the missing member tags on the three new chips across all five lines: `sword_in_stone_epic_chip`, `sword_in_stone_legendary_chip`, and `perfect_branch_chip` were present in `astral_dice:exclusive_chips` but absent from `astral_dice:chips` and `curios:chip`. Each is now listed in both member tags, so Curios slot validation and chip logic recognize them.
- Live check on NeoForge 1.21.1: all six exclusive chips report `astral_dice:chips`, `astral_dice:exclusive_chips`, and `curios:chip`; `atm_chip` remains outside `exclusive_chips`.
- FX verification: twelve high-health husks; the legendary chip rained green + gold particles, and two waves dealt 4 damage each only after the particle impact (200 → 192 on every target). Screenshots were captured at 4 TPS slow motion for inspection; the shipped timing remains a 4-tick charge and 3-tick fall.
- Validation: five-line `:build` → BUILD SUCCESSFUL in 7s (44 tasks; 32 executed, 12 up-to-date); all five `.51` jars contain the repaired `chips.json` / `chip.json` and the six-entry `exclusive_chips.json`. The NeoForge 1.21.1 live run used the flat test world. No push or tag.

## 26.4-SNAPSHOT.50

### This line

- Creative-tab / JEI chip order: Cursed Sword, Revenge Halberd, Piercing Gun, Sword in Stone (Epic), Sword in Stone (Legendary), and Perfect Branch now form a dedicated six-chip block at the end of the chip list, immediately before the card-shop entries. NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2 were reordered and their rarity section counts corrected from rare 8 → 7, epic 12 → 10, legendary 9 → 6. The two Fabric lines already had the six chips contiguous in the requested order, so only the section label was added. JEI follows the creative tab, so no JEI code changed.
- Added the `astral_dice:exclusive_chips` item tag on all five lines, with `ModTags.Items.EXCLUSIVE_CHIPS`. The tag lists the same six chips in the same order. It currently has no consumer and does not change shop, villager-trade, bounty-pool, or gameplay behavior. It is deliberately separate from `is_exclusive`, which remains card-only.
- Validation: five-line `:build` → BUILD SUCCESSFUL in 6s (44 tasks; 32 executed, 12 up-to-date); all five `.50` jars contain `exclusive_chips.json` (`tags/item/` on 1.21.1 / 26.1.2 / Fabric 1.21.1, `tags/items/` on both 1.20.1 lines). No live run this round.

## 26.4-SNAPSHOT.49

### This line

- `sword_in_stone_legendary_chip`: the blessing-end magic damage now arrives as a green + gold particle strike. Each hostile target within 24 blocks gets a particle cluster 8 blocks above its hitbox top; the cluster charges for 4 ticks, falls in 3 ticks (about 2.67 blocks/tick), and only then applies `astral_dice:card_spell` damage. Multi-target strikes are staggered by up to 10 ticks. The delayed hit stays inside the internal AOE window, and the particles reuse the bundled Iron Elden Ring particle library (`NATURE_SPARKLE` / `NATURE_GLOW` / `HOLY_STAR` / `HOLY_SPARK`) without new textures.
- Fabric lines explicitly register `SwordInStoneRainManager` in `AstralDiceMod#registerListeners`; Forge / NeoForge use the event-bus annotation. Without that registration the Fabric tick handler would compile but never run.
- Perfect Branch tooltip and handbook entry no longer repeat the per-item "clears all stacks when unequipped" note; clearing on unequip is a shared rule for all chips and signs.
- Validation: five-line `:compileJava` → BUILD SUCCESSFUL in 2s after the final review fixes; an earlier five-line `:build` also passed in 3s. No live run this round, so the FX was not visually inspected.

## 26.4-SNAPSHOT.48

### This line

- Fixed the .47 datagen omission: regenerated the three chip item models, three recipes, and recipe advancements; 26.1.2 also gets its `items/` model definitions and villager-trade JSON. All five `src/generated` trees are now included in the build.
- Added the three chip tooltip branches and `tooltip.astral_dice.chip.*` keys in all 15 lang files; the new keys follow the corner-bracket, half-width duration, and color rules with no new violations.
- Fixed Perfect Branch death-restore ordering: the preserved layer is consumed only after a real restore; if Clone runs before Curios is available, the value is kept for the Respawn fallback; only equipped players with layers are preserved; null checks now precede equip checks in all three chips.
- Asset gate: added the missing `vacuum_piece` to the creative tab on all five lines (the prior gap failed `verify_fabric_assets.py`).
- Validation: five-line `:build` → BUILD SUCCESSFUL in 5s (44 tasks); jars contain the three models, textures, and recipes, and 26.1.2 includes the `items/` definitions and villager trades. No live run this round.

## 26.4-SNAPSHOT.47

### This line

- New chips: `sword_in_stone_epic_chip` (EPIC), `sword_in_stone_legendary_chip` (LEGENDARY), and `perfect_branch_chip` (LEGENDARY), plus effects `holy_sword_guard` and `super_energy`.
- `sword_in_stone_epic_chip`: on Dice Blessing, the holder and party players, plus API-registered dice participants owned by them within 64 blocks of any such player, gain Holy Sword Guard for 1:00 (Attack Power +2, damage taken -2). The -2 is a flat reduction in the chip damage handler and is skipped for `CARD_COST` / `UNREDUCIBLE_DAMAGE` / `SKILL_DAMAGE`; it also applies to non-player participants.
- `sword_in_stone_legendary_chip`: when the holder's Dice Blessing ends, hostile targets within 24 blocks take magic damage equal to `max(4, total effect layers × 2)`. Layers count every active effect as `amplifier + 1` (modded, vanilla, hidden) and exclude the just-ended Dice Blessing.
- `perfect_branch_chip`: on Dice Blessing, gain 1 Super Energy stack (max 10); death removes 1 stack; each stack gives Attack Power +2 and Defense +1. Defense is applied through a transient armor modifier refreshed every tick and cleared on unequip.
- Recipes: epic = emerald / golden sword / emerald; regeneration reagent / blank chip / regeneration reagent; star plate ×3. Legendary = netherite ingot top and bottom, golden star plate left and right, epic chip center. Perfect Branch = dandelion / stick / dandelion; enchanted golden apple / blank chip / enchanted golden apple; golden star plate ×3. All three use the existing `ENABLE_CHIP_RECIPES` condition.
- Wiring: all five lines. Shop pool 67 → 70 (rare 19 / epic 30 / legendary 21); creative-tab order follows the existing rarity groups and JEI follows the tab; item models; 3 Patchouli chip entries per line (English guide pages, with zh_cn / ja_jp guide text keys in the 15 lang files); 8 icons per line (item / shop / effect); 15 lang files (zh_cn / en_us / ja_jp).
- Team targeting uses shared `PartyRelations` and `DiceCombatParticipants`, so API-registered creatures such as TLMDice maids owned by the player or a teammate count as friendly without a hard dependency on the maid mod.
- Validation: five-line `:build` → BUILD SUCCESSFUL in 4s (44 tasks); `.47` jars pushed to every `run/<line>/mods` by `pushToDevRun`. No live run this round.

## 26.4-SNAPSHOT.46

### This line

- Sign order: the creative tab and JEI now follow the current Astral Party Wiki main-page character order (https://astralparty.miraheze.org/wiki/Main_Page). The 36 existing signs were reordered to that sequence; Luka is listed on the wiki but has no sign item yet, so it is skipped, and the mod-original DeepSeek stays last.
- JEI has no separate item-order code: its item list is built from the creative tabs (ItemStackListFactory -> buildContents -> getDisplayItems), so updating the five ModCreativeTabs.java displayItems blocks controls both the creative tab and JEI. BLANK_SIGN remains in the materials section.
- Validation: five-line :build -> BUILD SUCCESSFUL in 7s (44 tasks); the .46 jars were pushed to every run/<line>/mods by pushToDevRun. No live run this round.

## 26.4-SNAPSHOT.45

### This line

- Gourd drinks: both `astral_dice:souri_drink` variants (`GOURD` / `BREW`) now last 10:00 (12,000 ticks) when left unpicked (was 5:00); successful pickup adds an `END_ROD` burst at the drink position on top of the existing cloud/END_ROD feedback. The entity explicitly overrides `kill()` / `kill(ServerLevel)` to `discard()`, so `/kill` always removes it (on 26.1.2 normal damage is filtered by `hurtServer`).
- Added `/astralparty clearportals` (OP level 2): removes every `InkShadowPortalEntity` in all server dimensions and resets online players' pending gate state; emits `AFTERM|type=inkshadow_portal|killed=N|mode=all|radius=-1|dim=all` to `latest.log`. Added `command.astral_dice.astralparty.clearportals.success` in `zh_cn` / `en_us` / `ja_jp` on all five lines.
- Validation: five-line `:build` -> BUILD SUCCESSFUL in 6s (44 tasks); `.45` jars pushed to every `run/<line>/mods`. Live `1.21.1` quick run: both `GOURD` and `BREW` summoned with `Life:20` auto-discarded after the wait; a default summon read `Life=12000`; `/kill` removed the remaining entity. The `clearportals` command was not live-tested.

## 26.4-SNAPSHOT.44

### This line

- Restore: 【仙酿】(`astral_dice:souri_drink`, `Variant=1`) uses the 130-bone / 724-cube `winegourdbetter` model again. The Bedrock export's 180 negative-size cubes were normalized offline to positive AABBs; face keys were x-flipped and each face's UV/rotation was solved against GeckoLib 4.x `GeoQuad.build`, keeping UV space 128 and the original 256×256 texture. The normalized assets are byte-identical across all five lines: geo sha256 `8f2b7b3c15db9588cfafba0994294910c2537585cbb8b0cfa8938f015121d510` (1,639,334 B), texture sha256 `8227d5b2fecafd985500e5a5976ccb8014ff869cd735662aaefc1a5204d4e498` (9,965 B). `neoforge-26.1.2` keeps its `assets/astral_dice/geckolib/models/` path.
- Validation: the built `.44` jar live-tested on `neoforge-1.21.1` with 130 bones / 724 cubes; four-angle close-ups render coherent (`run/neoforge-1.21.1/screenshots/2026-11-14_16.25.15.png` and `2026-11-14_16.25.23.png`..`26.png`). Five-line `:build` -> BUILD SUCCESSFUL in 3s (44 tasks), and the `.44` jars were pushed to every `run/<line>/mods` by `pushToDevRun`.
- Known limitation: this only fixes geometry display. The bottle body's gradient and ornament detail still do not match the Blockbench preview; the root cause is not solved. The normalized asset is kept as a better fallback than the broken signed export.

## 26.4-SNAPSHOT.43

### This line

- Revert: 【仙酿】(`astral_dice:souri_drink` with `Variant=1`) is back on the 64×64 low-poly `winegourdbetter` geometry and texture that predate `26.4-SNAPSHOT.39`. The Bedrock-style 130-bone / 724-cube export still does not render correctly in Java, so all five lines restore the known-good low-poly pair instead of shipping a broken high-detail model. Byte-identical across the five lines: geo sha256 `0b7c63bead05ad803cc53d2959a3ec1e9292454c66645f2cb41bc52dea38b6f4` (98,906 B), texture sha256 `3f2d3b0d81fc9e6cbbacdf55225766a0f70988cbcc090a8854d8b1f1c1066966` (3,450 B).
- Validation: five-line `:build` -> BUILD SUCCESSFUL in 6s; the `.43` jars were pushed to every `run/<line>/mods` by `pushToDevRun`. No live run this round.

## 26.4-SNAPSHOT.42

### This line

- Fix: the HUD defense row and the Jade armor row on `fabric-1.20.1` and `neoforge-26.1.2` still drew the old non-jade `defense_full/half/empty` textures. Both lines now use the jade set (`images/Def_2_jade.png` -> full, `images/Def_1_jade.png` -> half, `images/Def_0_jade.png` -> empty); the other three lines already carried the same bytes. All 15 files are now byte-identical across the five lines: full `8c1f6cccabe0e1740ce091f3011b9b90c9ed419eb5fd3605c8a7ea762957434d`, half `a9bda341395e366bb4dfabd40eddc481c8a2fb3cccf6b3f85c559eed60f7f62f`, empty `64dab94879b17962d1da771d1a366a4a604d9df3a6265a96c48aec337ff5aa63`.
- Files: `fabric-1.20.1/src/main/resources/assets/astral_dice/textures/gui/defense_{full,half,empty}.png` and `neoforge-26.1.2/src/main/resources/assets/astral_dice/textures/gui/defense_{full,half,empty}.png` (6 replaced). No Java change: `CombatPowerHud.DEFENSE_FULL/HALF` drive the HUD row, and the same constants plus `DEFENSE_EMPTY` drive the `ArmorElementIconMixin` / `DisplayHelperArmorIconMixin` Jade hook (`DEFENSE_EMPTY` is Jade-only; the HUD draws no empty slot).
- Validation: five-line `:build` -> BUILD SUCCESSFUL in 7s; the `.42` jars were pushed to every `run/<line>/mods` by `pushToDevRun`.
- Live verification (2026-11-14, fabric-1.20.1 + neoforge-26.1.2, `26.4-SNAPSHOT.42`): fabric HUD defense row = 2 full + 1 half (player armor 10 -> defense 5), Jade armor row = 2 full + 1 half + 7 empty, all jade (`fabric-1.20.1/run/client/screenshots/2026-11-14_15.27.40.png`). 26.1.2 HUD = 2 full + 1 half; its Jade armor row is driven by `ArmorValueProviderMixin` (`CombatFormula.mobDefenseInt`), so a zombie with defense 2/4/8 shows 1/2/4 full jade icons and one with odd defense 5 shows 2 full + 1 half (`run/neoforge-26.1.2/screenshots/2026-11-14_15.35.31.png`). No non-jade defense icon remains in either HUD or Jade.

## 26.4-SNAPSHOT.41

### This line

- Fix: 【仙酿】(`astral_dice:souri_drink` with `Variant=1`) renders the bbmodel again. The exporter had normalized every cube to a positive size and written `texture_width/height` from the bbmodel's 128 `resolution`, although the real PNG is 256×256; the 180 outline cubes lost their signed face direction and the 128 UV scale sampled transparent holes. All five lines now use Blockbench's native signed cube semantics (`origin[0]=-(from.x+size.x)`, signed `size`, up/down UV flip) and 256×256 UV metadata: 130 bones / 724 cubes / 4344 quads / 180 negative-size cubes.
- Files: five `winegourdbetter.geo.json` (four under `assets/astral_dice/geo/`, 26.1.2 under `assets/astral_dice/geckolib/models/`), byte-identical, sha256 `a426c6e20a9ec23df98fbcf47e4e07b64958a2d01cfe2e9ee9042427e3f8e465` (1,473,170 B).
- Validation: five-line `:build` -> BUILD SUCCESSFUL in 15s. Jars: 1.21.1 `b0d25fdb7f8fca099285083e9fd977a78e837ff0e3a3ddf329ef6755b9b8ce43`, 1.20.1 forge `a06fafbc410b7d4fa9e3db40411482c03a07d515de26665836d3e016d99d0e74`, 26.1.2 `fb365552297baa12de9658d06cea61e99178093c2f13bc56405600130d99d9b6`, fabric-1.20.1 `37053486cfa9c4db2fd57635f49044ef9a6cd6af3b71936f0ea8ca2913949233`, fabric-1.21.1 `d21d0ef16969ed66b8c84c08da94d069e3e8a026a671e94ddd8489e6ecb9b1f2`.
- Live verification (2026-11-14, neoforge-26.1.2 + neoforge-1.21.1, `26.4-SNAPSHOT.41`): both lines now match the bbmodel — blue bottle body, gold lower body, blue cage/ribbon, gold cap — instead of the earlier flattened blue bottle / inverted gold shell. Screenshots: `run/neoforge-26.1.2/screenshots/2026-11-14_15.14.58.png`, `run/neoforge-1.21.1/screenshots/brew1211_sky3.png`; 26.1.2 angle sheet `build/tmp-dsh/signed2612_angles.png`. The forge-1.20.1 and two fabric lines carry the same geo bytes but were not live-run this round. Readings: `docs/reports/2026-11-14-brew-uv-41.md`.

## 26.4-SNAPSHOT.40

### This line

- Fix: `astral_dice:skill_damage` now deals equal damage against armor, toughness, enchantment protection, resistance and flat reductions. All five lines add it to `bypasses_enchantments` and `bypasses_resistance` (armor/cooldown were already bypassed), and `ChipDamageHandler` treats `SKILL_DAMAGE` as unreducible, so the whetstone -2, sherry stacks and kangel -1 no longer cut it. Safety nets (airbag, whetstone one-shot protection, RenShield absorption) are unchanged; absorption (yellow hearts) and Moses dodge still settle first.
- Docs: `ModDamageTypes` javadocs and the attack/spell damage chain tables now state the equal-damage contract; N11a records the ruling and the before/after readings.
- Validation: five-line `:build` -> BUILD SUCCESSFUL in 15s. Jars: 1.21.1 sha256 `88a8767cefe935b79ca7c3ead039827110e387b7ee0ddaf4b37d32eb1f09224d`, 1.20.1 `76bbd00e7f73c8cbf0486a20ff54e5614ac10a929e2b32e872aea5ee0b96e21c`, 26.1.2 `483565d1dbe21772978184904e5871f9bc411995e3fba6e4c087fd36a2b7b252`, fabric-1.20.1 `8e5ba7055d000d0e8b256364b5860614f78944c99fa59359e87d3f5284b60bf5`, fabric-1.21.1 `1438531703e02c0f2f56e4bf26a7e2f6b4084d8ecb05c72d576c746dc60996e1`.
- Live verification (2026-11-14, neoforge-1.21.1 + forge-1.20.1, `26.4-SNAPSHOT.40`): with Resistance II + Protection IV, regular `mob_attack` 10 is cut to 3.37 / 3.83, while `skill_damage` 5 deals exactly 5.0 (before the fix: Resistance II alone cut 5 to 3.0, Protection IV alone to 4.2); a real Z3000 4-block pull also removes exactly 5.0 from a buffed zombie. Readings: `docs/reports/2026-11-14-skill-damage-equal-40.md`.

## 26.4-SNAPSHOT.39

### This line

- Asset: 【仙酿】(`astral_dice:souri_drink` with `Variant=1`) now renders the new `models/winegourdbetter.bbmodel` — 130 bones / 724 cubes at 128×128 UV — replacing the copy of the 【葫芦饮】 geometry that the two variants shared before.
- Generated by `build/tmp-dsh/gen_winegdbetter.py`, which maps Blockbench bedrock cubes to GeckoLib `1.12.0` geometry (x mirror, rotation signs `(-x, -y, z)`, per-face UV rules, down-face negative UV height) and self-checks by regenerating the tracked `winegourd.geo.json` from its bbmodel and comparing bone-by-bone (exact).
- Both `geo/winegourdbetter.geo.json` (four lines) and `geckolib/models/winegourdbetter.geo.json` (26.1.2) plus `textures/entity/winegourdbetter.png` are updated on all five lines (identical bytes).
- Validation: `:build` on all five lines → BUILD SUCCESSFUL in 10s. In-game (2026-11-14, neoforge-1.21.1, `26.4-SNAPSHOT.39`): after `/summon astral_dice:souri_drink` with `Variant=1`, screenshots from four yaw angles show the blue bottle body, gold waist band and rope knot, gold cap and base frill matching the bbmodel preview, with the body texture and UVs aligned; the log has no missing-model/texture warnings. The other four lines carry identical bytes (geo sha256 `1c760d12da6b2047`, tex `8227d5b2fecafd98`); only their paths and presence were checked, not a live run. Readings: `docs/reports/2026-11-14-brew-model-39.md`.

## 26.4-SNAPSHOT.38

### This line

- Fix: the Fabric counter gate kept the old "shield or Golden Koi" early return, so a player wearing only Z3000 (no shield) never consumed a Counter stack and never struck back. The gate is now the single `counterCarrier` check (shield OR Golden Koi OR Z3000); 1.20.1 still spends one stack per trigger.
- Fix: fabric-1.20.1's `BonnieSignItem` kill dispatch now claims `DeathTriggerGuard` (`sign_kill`), matching 1.21.1 and the P0 lines, so a nested hurt cannot run `Z3000SignItem.onKill` twice for one death.
- Docs: the Z3000 guide entry on both Fabric lines no longer claims a 10-second counter state (that state machine, `CounterStateManager`, exists only on the P0 lines). It now describes the one-shot counter and the 4-stack cap. Two language keys that a script had merged onto one physical line are split again.
- Validation: `:fabric-1.20.1:build :fabric-1.21.1:build` -> BUILD SUCCESSFUL in 1s. Jars: `astral_dice-26.4-SNAPSHOT.38+fabric_1.20.1.jar` (sha256 `1d65817bbf67d827715e3ac7ca2a51412526955c309a7465292a6e5ae92806a7`) and `astral_dice-26.4-SNAPSHOT.38+fabric_1.21.1.jar` (sha256 `47bfc98f8b95fd9b06465c7e089e869c22d6d79b7ce15b45c20c34b5ab272061`).
- Live verification (2026-11-14, both Fabric lines, `26.4-SNAPSHOT.38`): Z3000-only, no shield, one Counter stack, hit by a hostile zombie -> charges 1 -> 0 and the zombie takes counter damage (1.20.1 1000 -> 999.06, player 20 -> 18.33; 1.21.1 zombie 20 -> 19.06). A dragged target killed afterwards still logs exactly one `AP_Z3000_DRAG_KILL` and raises the counter 0 -> 1. Readings in `docs/reports/2026-11-14-z3000-fabric-37.md`.

## 26.4-SNAPSHOT.37

### This line

- Port: Z3000 (the trash-can sign) now exists on fabric-1.20.1 and fabric-1.21.1 with the same behaviour as the P0 lines. Each Fabric line gains item/sign/Z3000SignItem, entity/GrapplingHookEntity and client/GrapplingHookRenderer, the z3000_attack_stacks / z3000_healthy_kills / z3000_last_cooldown_reduction player attachments, the item and entity registrations, the creative-tab entry and the tooltip branch keyed on z3000_status / z3000_passive.
- Combat wiring: the counter gate in DiceCombatEvents treats Z3000 as a counter carrier next to the Golden Koi sign (1.20.1 additionally routes the charge decrement through the same counterCarrier flag; the gold-scale reward still requires the Golden Koi). RenShieldManager keeps the counter stacks when either sign is equipped, both in voidShield and in cleanupStale.
- Data consistency (all five lines): astral_dice:z3000_sign was missing from both the Curios stand tag and the astral_dice:signs tag while every other sign is listed there. Both tags now include it on every line. (The slot itself is registered by code in AstralDiceMod/SlotTypeMessage on Forge and by Trinkets slot types on Fabric; the tags are membership metadata, not the equip gate.)
- Assets and data: vacuum-head/pipe models and textures plus the z3000 sign texture copied into both Fabric lines; datagen adds the recipe (hopper / redstone / iron ingot / blank sign / iron nugget / dice) and the item model; 11 z3000 language keys per language file (zh_cn / en_us / ja_jp) added to both lines.
- Validation: :fabric-1.20.1:compileJava :fabric-1.21.1:compileJava -> BUILD SUCCESSFUL in 3s; :fabric-1.20.1:runDatagen :fabric-1.21.1:runDatagen -> BUILD SUCCESSFUL in 15s (385 files cached, 5 written); :fabric-1.20.1:build :fabric-1.21.1:build -> BUILD SUCCESSFUL in 4s. The Fabric Curios shim lives under com.merlinkitsune.astral_dice.compat.curios, not top.theillusivec4.curios.api - the copied class imports were adjusted accordingly.
- Live verification (2026-11-14, fabric-1.20.1 + fabric-1.21.1, `26.4-SNAPSHOT.37`): both lines pass the Z3000 matrix - 4.5-block pull 1000 -> 995 ending at 1.5 blocks with the dragged tag, 17-block rejection (`AP_Z3000_REJECT reason=too_far`, cooldown untouched), cooldown gating (cdEnd unchanged, selecting false), a dragged target killed later granting +1 Counter with a -33% cooldown cut, and attack stacks 0 -> 1 (ATTACK_DAMAGE 1.0 -> 2.0) from two 20-health kills. Readings and pitfalls in `docs/reports/2026-11-14-z3000-fabric-37.md`. Not covered: counter consumption, visuals, the 1200-tick throttle under sustained kills.

## 26.4-SNAPSHOT.36

### This line

- Port: the target-selector ActionBar category prompt ("Select a <category> target", closed six-word vocabulary hostile / friendly / neutral / any / player / maid, no skill or effect card name) is ported to fabric-1.20.1 and fabric-1.21.1. Both Fabric lines gain target/TargetPromptCategories with the same TargetType defaults and addon override hook, and drop the same 28 dead language keys (44 -> 23 msg.astral_dice.target_select* keys per language file).
- Validation: :fabric-1.20.1:compileJava :fabric-1.21.1:compileJava -> BUILD SUCCESSFUL in 3s; :fabric-1.20.1:build :fabric-1.21.1:build -> BUILD SUCCESSFUL in 6s. Jars: astral_dice-26.4-SNAPSHOT.36+fabric_1.20.1.jar (sha256 c334b98b65a81951f8ef2630c1d1dd6b23a43f0e37c60fc43b85f1300b6b1b8b) and astral_dice-26.4-SNAPSHOT.36+fabric_1.21.1.jar (sha256 9bf15aacf244b4690747c46c1416e6726dc81de98017235cc1ca07ad45885e88).
- Live verification (2026-11-14, fabric-1.20.1 + fabric-1.21.1, `26.4-SNAPSHOT.36`): real card right-click (hotbar.0 + `gameMode.useItem`) showed friendly / neutral / player wording with the held-card suffix; 1.20.1 read through `TargetSelectionClient.steadyPrompt()`, 1.21.1 through screenshots in `fabric-1.21.1/run/client/screenshots/` (reflection blocked there by the Java 21 restricted lookup). Readings in `docs/reports/2026-11-14-target-selector-actionbar-36-fabric.md`. Reject state and the maid / any words are not covered on Fabric.

## 26.4-SNAPSHOT.35

### This line

- Change: the target selector's ActionBar no longer names the skill or effect card. The steady prompt now starts with "Select a <category> target" over a closed six-word vocabulary: `hostile` / `friendly` / `neutral` / `any` / `player` / `maid` (zh: 敌对 / 友方 / 中立 / 任意 / 玩家 / 女仆).
- API: new `target/TargetPromptCategories` on all three P0 lines. The default category derives from the session `TargetType` (`ENEMY` / `ENEMY_OR_RIVAL` -> hostile; `CREATURE` / `CREATURE_OR_RIVAL` -> neutral; `NON_HOSTILE` -> friendly; `LIVING` -> any; `PLAYER` -> player); an addon can override it per action id through `registerActionCategory(actionId, category)`. The maid word is reserved for the TLMDice addon (registration tracked as P1 debt D13).
- Cleanup (dead entries): removed the 20 `msg.astral_dice.target_select.skill.` keys, the 5 `...valid_target.` keys and the unreferenced `active` / `rejected` / `self_unsupported` keys from all nine language files; removed `skillName()` / `validTargetName()` plus the stale "skill name" javadoc in 11 item classes per line.
- Validation: `:neoforge-1.21.1:compileJava :forge-1.20.1:compileJava :neoforge-26.1.2:compileJava` -> `BUILD SUCCESSFUL in 8s`, exit 0. Live verification is recorded below; the two Fabric lines intentionally keep the old text (P1).
- Live verification (2026-11-14, three P0 lines, `26.4-SNAPSHOT.35`): 1.21.1 showed hostile / friendly / neutral / player / rejected states, 1.20.1 showed hostile + friendly, 26.1.2 showed hostile + player - all with the new wording and no skill name; screenshots and sha256 prefixes in `docs/reports/2026-11-14-target-selector-actionbar-35.md`. The `any` and `maid` words are unreachable today (no `TargetType.LIVING` action; TLMDice registration is P1 debt D13).

## 26.4-SNAPSHOT.34

### This line

- Change: version bumps to `26.4-SNAPSHOT.34` on all five lines; product code changes are one line each in the three renderers.
- Fix: the 3 places `.33` missed - the 1.21.1/1.20.1 `render()` pipe start and the 26.1.2 `shouldRender()` culling AABB still used 0.65; all now use `START_HEIGHT_FACTOR` (0.45), so the pipe really leaves from the player's center. Bytecode check: `GrapplingHookRenderer.class` contains `0.45d` twice and `0.65d` zero times.
- Build: `:neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build` -> `BUILD SUCCESSFUL in 20s`, EXIT=0. SHA-256: 1.21.1 `9f70316fa0e0411d6d0440b7f9fe969064d48f55067b3dca1c8655f41d995244`; 1.20.1 `03fecaf1e6b7521e69cc3cb75b816d6cfa8f18ac184023445f7351d557fcd349`; 26.1.2 `4ca7e6aa6f6eddcf6d9d164f73a829a657cc31e5a6431af99779a02bcd45dc57`.
- Live: .34 re-ran the Z3000 matrix on all P0 three lines (neoforge-1.21.1 / forge-1.20.1 / neoforge-26.1.2): 9-block pull 1000 -> 995 ending at 1.5 blocks, 17-block rejection (`target_too_far`, cooldown untouched) and 16.00-block acceptance, a dragged target killed 5-6 s later still granting +1 Counter with a -33% cooldown cut, Counter cap 4, at most one cooldown cut per 1200 ticks, attack stacks stopping at 12 (base 1 -> 13, base 100 -> 112), <20-health kills excluded, cooldown gating. Pipe-start/attachment visuals confirmed by the user on 2026-11-14 (1.21.1 third-person screenshots). Report: `docs/reports/2026-11-14-z3000-devnext-34-acceptance.md`. No push/tag/CF.

## 26.4-SNAPSHOT.33


### This line

- Change: version bumps to `26.4-SNAPSHOT.33` on all five lines. Product-code/resource changes are on the P0 three lines (neoforge-1.21.1 / forge-1.20.1 / neoforge-26.1.2); the two Fabric lines only receive the version bump.
- Fix (grappling-hook visuals): the `vacuum_piece` model's axis sits at model x=0 while `vacuum_head` is centered at (8,8,8). `ItemRenderer` translates the item pose by -0.5 on every axis, so the pipe ran about half a block off to one side of the head. The renderer now applies `PIPE_X_CENTER_FIX = 0.5` after `rotateToDirection`, so the pipe meets the head's center; the head model itself is unchanged. `START_HEIGHT_FACTOR = 0.45` was defined, but the 1.21.1/1.20.1 `render()` start and the 26.1.2 culling AABB still used 0.65 (the replacement hit the wrong occurrences), so .33 still ran the pipe out of the chest; corrected in .34.
- Tuning: `GrapplingHookEntity.PULL_STEP` 0.175 -> 0.5 blocks per tick, so a dragged target arrives about three times faster (front offset 1.5 and stop distance 1.25 unchanged).
- Fix (drag-kill counter semantics): the counter is no longer granted only when the pull's own 5 skill damage lands the kill. `attach()` now tags the target with `astral_dice.z3000_dragged.<owner uuid>`, and `Z3000SignItem.onKill` grants +1 counter whenever the killer kills a target carrying that killer's tag, no matter when the kill happens. The `grantCounterOnKill` flag, the five-argument constructor and the direct grant in `hitTarget()` are removed, so the kill hook is the single grant path; `DeathTriggerGuard` keeps one death from dispatching the hook twice.
- Localization: zh/en/ja tooltip and guide text on the three lines now say that killing a target you have dragged grants 1 counter stack regardless of timing.
- Compatibility: the 26.1.2 `Z3000SignItem` reads entity tags through `Entity#entityTags()`; 1.20.1 and 1.21.1 keep `getTags()`.
- Validation: `:neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build` -> `BUILD SUCCESSFUL in 3s`, exit 0. SHA-256: 1.21.1 c76e5b8fcb3fa11403f842add19e964a8a12bb5bb73598bcb099176bd688ffd3; 1.20.1 25954b9d92d9ec031f814112fb3e25a0a0fd21e89b8ac1f7295b8af2920f3866; 26.1.2 ea86f9827bbc126ac472caa01b7cd30688cc17067e9ec975573ab789af5585b6.
- Live: .33 passed the Z3000 functional matrix on 1.21.1 (9-block pull 1000->995 ending at 1.5 blocks, 17-block rejection / 16.00-block acceptance, delayed kill +1 stack, counter cap 4, -33% cooldown once per minute, attack stacks stopping at 12, <20-health kills excluded, cooldown gating); 1.20.1/26.1.2 not run. Pipe-start defect tracked in .34. No commit/push/tag/CF.

## 26.4-SNAPSHOT.32

### This line

- Fixed: the 26.1.2 `GrapplingHookRenderer` created its `ItemStack` fields during entity-renderer construction, before item components were bound; resource reload threw `Components not bound yet` (`Failed to create model for astral_dice:grappling_hook`) and the client stayed on the title screen. The pipe/head stacks are now created lazily on the first `extractRenderState`.
- Build: P0 three lines rebuilt successfully; SHA-256: 1.21.1 c4ff8df0e6348d039e86d83670f3548f59d6a18ea7c11b467fcb111d0c3130ca, 1.20.1 9aa7b89dc525ce2b33c58ce411344afcfec469ba04f3271b46ec669e34818cfc, 26.1.2 b1646981ca216380104ef0bbc048dcba8996708f3b3fbe49ecc1439380fee28a.
- Live: after the fix 26.1.2 reached READY and the full Z3000 suite passed (9-block pull + 5 skill damage, 17-block rejection / 16.00-block acceptance, drag kill +1 counter with a 3550->2379 cooldown cut, no second cut in the same minute, attack cap at 12/13, low-health kill excluded, cooldown gating). Report: `docs/reports/2026-11-14-z3000-acceptance.md`.

## 26.4-SNAPSHOT.31

### This line

- Added: the Z3000 trash-can sign z3000_sign (Rare) on the P0 three lines (neoforge-1.21.1 / forge-1.20.1 / neoforge-26.1.2); the two Fabric lines only receive the version bump.
- Active Come Here: pick a hostile target within 16 blocks, spawn a grappling hook that pulls it to 1.5 blocks in front of the player and deals 5 skill damage; if that skill damage directly kills the target, gain 1 counter charge.
- Passive Recycle: a hostile kill shortens the active cooldown by 33%, at most once per minute; every 2 kills of hostile targets with max health >=20 grant +1 attack, up to +12. The attack bonus is refreshed through a fixed-id attribute modifier.
- Compatibility: Z3000 counter charges can trigger the 10-second counter state without the rat shield or Souri; shield cleanup and counter expiry do not clear Z3000 charges.
- Recipe: HRH / ISI / TDT (H=hopper, R=redstone, I=iron ingot, S=blank sign, T=iron nugget, D=dice); recipe and advancement generated on all three lines, and verify_crafting_recipe_uniqueness.py reports collisions=0 on all three.
- Resources and localization: item model, 32x32 texture, creative-tab entry and zh/en/ja tooltip plus guide text on three lines. 26.1.2 now declares a custom model for the hidden vacuum_piece item, fixing the runClientData Missing item model definitions failure.
- Validation: :neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build -> BUILD SUCCESSFUL in 13s, exit 0. SHA-256: 1.21.1 3f3e2781a316b1bcffbadd40f071f5a86683e7a14489a325e2dceff5f7de1ebe; 1.20.1 a9dd78593fc5a3cce88bcf6f29bb607d4806e2ab3eab4a6aa4b559d9e9d6dd09; 26.1.2 305c19dc45e5850cc5563147cca682575254e50cf14bf353800011180095cff6.
- Live (on .31 artifacts): 1.21.1 and 1.20.1 passed (9-block pull + 5 skill damage, 17-block rejection / 16.00-block acceptance, drag kill +1 counter, once-per-minute -33% cooldown, no second reduction in the same minute, attack stacks and +12 cap, low-health kills excluded; 1.21.1 cap/low-health readings were not persisted). 26.1.2 crashed during startup at .31 with `Components not bound yet` and passed the full suite after the .32 fix. Report: `docs/reports/2026-11-14-z3000-acceptance.md`. No commit/push/tag/CF.

## 26.4-SNAPSHOT.30

### This line

- Change: version bumps to `26.4-SNAPSHOT.30` on all five lines. Only `neoforge-1.21.1` has product-code/resource changes; the other four lines only receive the version bump.
- Cleanup (neoforge-1.21.1 prototype only): removed every remaining third-party-derived piece of the grappling-hook prototype — the six `grappling_hook_{attach,shoot}_*.ogg` sounds, `textures/entity/hook/grappling_hook.png`, the sound registrations and subtitles, the third-party notices/license files, and the SPDX/license headers in `GrapplingHookEntity`/`GrapplingHookRenderer`.
- Rewritten: `GrapplingHookEntity` and `GrapplingHookRenderer` are now project-owned implementations with the same drag behavior and the same `vacuum_piece` pipe / `vacuum_head` visuals. No item, no block hooking, no player pull, no damage; the OP-2 `/astralhook <target>` command remains the temporary entry point.
- Validation: five-line `:build` passed (`BUILD SUCCESSFUL in 12s`, exit 0); `astral_dice-26.4-SNAPSHOT.30+neoforge_1.21.1.jar` SHA-256 `fdea2efe2e62c5588e1f443654d61ef00180ced33980fa19804ab9f63dee6dcf`. No live rerun in this entry. No commit/push/tag/CF.

## 26.4-SNAPSHOT.29

### This line

- Change: version bumps to `26.4-SNAPSHOT.29` on all five lines. Only `neoforge-1.21.1` has product-code changes; the other four lines only receive the version bump.
- Fix (neoforge-1.21.1 prototype only): `EntityRenderDispatcher` already translates the PoseStack to the entity position; the renderer added world coordinates on top, drawing the pipe/head at twice the offset and out of view. The from/to/head points now use coordinates relative to the entity origin.
- Validation: `:neoforge-1.21.1:build` passed; 1.21.1 live rerun on the flat test world shows the white pipe from the player to the target, the target pulled to 1.5 blocks in front, and the pipe shortening with distance. Key frames: `vac29-700/1100/1500/3000.png`; log ends at `AP_GRAPPLE_END reason=arrived age=53`. The head is visible but still reads as a flat orange-red plate from the side because the source model is only 1.8 px tall; whether to thicken it is pending user visual review.

## 26.4-SNAPSHOT.28

### This line

- Change: version bumps to `26.4-SNAPSHOT.28` on all five lines. Only `neoforge-1.21.1` has product-code changes; the other four lines only receive the version bump.
- Fix (neoforge-1.21.1 prototype only): the hook entity now syncs its owner entity id. On the client, `Projectile#getOwner()` does not resolve `ownerUUID`, so the renderer had no player anchor and drew no pipe. The renderer now uses `getRenderOwner()`.
- Validation: owner sync was confirmed by a client probe (`getRenderOwner()` returned `LocalPlayer Dev`); the live rerun still showed no pipe/head because of the renderer offset, fixed in `.29`.

## 26.4-SNAPSHOT.27

### This line

- Change: version bumps to `26.4-SNAPSHOT.27` on all five lines. Only `neoforge-1.21.1` has product-code changes; the other four lines only receive the version bump.
- Changed (neoforge-1.21.1 prototype only): the grappling hook keeps the `.26` fire/attach/pull animation and sounds, but the hook head now uses our `vacuum_head` model and the iron chain is replaced by white `vacuum_piece` pipe segments. The old `GrapplingHookModel` and chain block rendering are removed.
- Validation: build passed; the 1.21.1 live rerun showed no pipe/head because the client owner was null and the renderer also double-applied the entity offset. Both causes were fixed in `.28`/`.29`.

## 26.4-SNAPSHOT.26

### This line

- Change: version bumps to `26.4-SNAPSHOT.26` on all five lines. Only `neoforge-1.21.1` has product-code changes; the other four lines only receive the version bump.
- Fix (neoforge-1.21.1 prototype only): when the pulled mob reaches the stop threshold, it is snapped to the exact front point 1.5 blocks ahead of the player instead of stopping 2–3 blocks away because of the 0.175-block pull step.
- Validation: `:neoforge-1.21.1:build` passed; live test on 2026-11-13 at 19:06/19:08 pulled the mob from 9 blocks to exactly 1.5 blocks in front of the player (`z=-1.00`, log `AP_GRAPPLE_END age=49`); screenshots are listed in `docs/reports/2026-11-13-grappling-hook-live.md`; user visual confirmation pending.

## 26.4-SNAPSHOT.25

### This line

- Change: version bumps to `26.4-SNAPSHOT.25` on all five lines. Only `neoforge-1.21.1` has product-code/resource changes; the other four lines only receive the version bump.
- Changed (neoforge-1.21.1 prototype only): the grappling hook is no longer an item and no longer hooks blocks or pulls the player. It now flies to a living mob, attaches, and pulls that mob to a point 1.5 blocks in front of the player; the chain shortens as the mob approaches. Manual trigger is the temporary OP-2 command `/astralhook <target>`; the hook entity only accepts `Mob` targets and deals no damage.
- Scope: still a 1.21.1-only visual/mechanic prototype. The hook model, chain renderer and sounds remain temporary validation assets.
- Validation: `:neoforge-1.21.1:build` passed; live test on 2026-11-13 at 18:43 showed the chain extending from the player, the mob being dragged and the chain shortening; the mob stopped about 2.7 blocks away, which `.26` fixes by snapping to the front point.

## 26.4-SNAPSHOT.24

### This line

- Change: version bumps to `26.4-SNAPSHOT.24` on all five lines. Only `neoforge-1.21.1` has product-code/resource changes; the other four lines only receive the version bump.
- New prototype (neoforge-1.21.1 only): first grappling-hook prototype. It was item-based (right-click to fire/reel); later entries replaced the item with an OP-2 command and removed the item path.
- Validation: `:neoforge-1.21.1:build` passed at `.24`; no live test yet.
- Scope: a 1.21.1-only effect prototype, not the finished Trash Can sign, and not ported to the other four lines.

## 26.4-SNAPSHOT.23

### This line

- Change: version bumps to `26.4-SNAPSHOT.23` on all five lines. Only `neoforge-1.21.1` has product-code/resource changes; the other four lines only receive the version bump.
- Fix (neoforge-1.21.1 prototype only): the vacuum head model's UVs were still in the bbmodel's 64-unit space, while `FaceBakery` always divides UVs by 16; the head therefore sampled outside the sprite and appeared as a white slab. UVs are now converted to 16-unit space (`uv / 4`) when the model is generated.
- Scope: still the Trash Can sign prototype (hidden `vacuum_piece` + OP-2 `/astralvacuum`), not the finished sign.
- Validation: build and live visual check pending.

## 26.4-SNAPSHOT.22

### This line

- Change: version bumps to `26.4-SNAPSHOT.22` on all five lines. Only `neoforge-1.21.1` has product-code changes; the other four lines only receive the version bump.
- Fix (neoforge-1.21.1 prototype only): the vacuum pipe now really shortens while pulling. `DisplayRenderer` never reads `Entity.isInvisible()`, so the previous `setInvisible(true)` left every retired segment rendered as a static pipe. Hidden segments are now also moved to `level.getMinBuildHeight() - 8` through `hideSegment(...)`.
- Fix (neoforge-1.21.1 prototype only): the vacuum head is explicitly made visible on every geometry update and is scaled non-uniformly to `HEAD_SCALE_XZ=3`, `HEAD_SCALE_Y=4` (the source model is only 1.8 pixels tall) with `HEAD_HOVER=0.02` to avoid z-fighting.
- Fix (neoforge-1.21.1 prototype only): all vacuum displays are tagged `astral_vacuum`; `ServerStartedEvent` removes orphaned tagged displays left by an interrupted test, and `ServerStoppingEvent` cleans active pipes.
- Diagnostics (neoforge-1.21.1 prototype only): every 5 ticks `AP_VACUUM_GEOM age=... len=... visible=... head=... target=...` reports the current pipe length and visible segment count.
- Scope: still the Trash Can sign prototype (hidden `vacuum_piece` + OP-2 `/astralvacuum`), not the finished sign.
- Validation: `./gradlew.bat :neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build :fabric-1.20.1:build :fabric-1.21.1:build --console=plain` finished with `BUILD SUCCESSFUL in 10s` (exit 0); root `build/libs` has five `.22` jars and `run/neoforge-1.21.1/mods` has the `.22` neoforge jar. Live test (neoforge-1.21.1 only, flat world 新的世界): pipe shortening and straight-line pull confirmed (AP_VACUUM_GEOM len 7.18 -> 1.01, visible 10 -> 1); the head entity selected astral_dice:item/vacuum_head but still sampled outside the sprite and appeared as a white slab, so head visuals remained unfixed.

## 26.4-SNAPSHOT.21

### This line

- Change: version bumps to `26.4-SNAPSHOT.21` on all five lines. Only `neoforge-1.21.1` has product-code changes; the other four lines only receive the version bump.
- Fix (neoforge-1.21.1 prototype only): the vacuum head no longer floats or looks flattened. `ItemRenderer` applies its fixed `translate(-0.5)` after the display transformation, so a scale-2 model was offset +0.5 blocks on every axis; `baseDisplayTag()` now writes `translation = -0.5*(scale-1)` and the head's bottom sits on the ground.
- Change (neoforge-1.21.1 prototype only): the pipe is now a straight, ground-hugging line from the start point to the head along a fixed `pullDir`; the quadratic Bezier lateral `bow` and the per-segment ground re-sampling curvature are gone. Segments are placed every 0.75 blocks and hidden until the pipe reaches them; the head starts at the caster instead of the target, and the target is pulled back along the same line.
- Change (neoforge-1.21.1 prototype only): speed reduced by 50%: `EXTEND_TICKS` 8 -> 16, `PULL_STEP` 0.35 -> 0.175; `MAX_LIFE_TICKS` 80 -> 160 to leave room at half speed. `HEAD_FRONT` corrected from `4.072/16*2` to the actual model front `3.986/16*2`.
- Scope: still the Trash Can sign prototype (hidden `vacuum_piece` + OP-2 `/astralvacuum`), not the finished sign.
- Validation: `./gradlew.bat :neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build :fabric-1.20.1:build :fabric-1.21.1:build --console=plain` finished with `BUILD SUCCESSFUL` (final rerun: 3s); the `.21` jar contains the updated `VacuumPipeManager$Pipe` (verified with `javap`: `pullDir` field and `pipeStart(ServerLevel, ServerPlayer, Vec3)`). No live run this round: head ground contact, straight-line pull and half speed remain visually unverified.

## 26.4-SNAPSHOT.20

### This line

- Change: version bumps to `26.4-SNAPSHOT.20` on all five lines. Only `neoforge-1.21.1` has product-code changes; the other four lines only receive the version bump.
- Fix (neoforge-1.21.1 prototype only): the vacuum pipe's arrival threshold `ARRIVE_DISTANCE` is raised from `1.35` to `1.60` blocks. The target is pulled to `FRONT_OFFSET=1.5` blocks in front of the caster, so the old `1.35` threshold could never be satisfied and `AP_VACUUM_DAMAGE` never fired; the target is now considered arrived at 1.5 blocks and takes 5 skill damage.
- Scope: still the Trash Can sign prototype (hidden `vacuum_piece` item plus OP-2 `/astralvacuum`), not the finished sign.
- Live test (neoforge-1.21.1 only): in the flat world `新的世界`, a 1000-HP zombie was pulled from 8 blocks in front of the player. 13 `Display.ItemDisplay` entities (12 segments + 1 head) were spawned; target distance went 8.00 → 7.65 → 4.15 → 1.50; the log shows `AP_VACUUM_DAMAGE ... damage=5.0` and `AP_VACUUM_END reason=arrived age=27`, and every display was removed. The logged base damage is 5.0; the zombie lost 28 HP (1000→972), likely because a damage-folding effect card added damage, but that contribution has not been isolated yet.

## 26.4-SNAPSHOT.19

### This line

- Change: version bumps to `26.4-SNAPSHOT.19` on all five lines. This round adds a `neoforge-1.21.1`-only prototype for the Trash Can sign's dynamic vacuum pipe; it is not yet the finished sign.
- Prototype (neoforge-1.21.1 only): a hidden `astral_dice:vacuum_piece` item and an OP-2 command `/astralvacuum <target>`. The pipe is a chain of `Display.ItemDisplay` entities: up to 24 straight segments (0.75 block each) plus one vacuum head. Segments follow a quadratic Bezier with a small lateral bow, are snapped to the local ground height, and are repositioned each tick without rewriting transformation NBT.
- Prototype model: `vacuum_head.json` is converted from `models/vacuumhead.bbmodel` (18 elements, 128x128 texture decoded from its data URI). Blockbench rotations 16.38954 and -26.56505 degrees are not legal vanilla element rotations, so they are clamped to 22.5 / -22.5 degrees. The head model is translated so its +Z front is 0.509 blocks from the display center and its bottom rests on the ground. `vacuum_piece.json` is a 1-block gray-white tube along +Z, scaled to 0.75 per segment.
- Prototype mechanism: target must be an `Enemy` within 16 blocks. The pipe extends for 8 ticks, then pulls the target 0.35 blocks per tick toward 1.5 blocks in front of the caster, and deals 5 skill damage when the target is within 1.35 blocks. Hard lifetime is 80 ticks. Log anchors: `AP_VACUUM_START`, `AP_VACUUM_PULL`, `AP_VACUUM_DAMAGE`, `AP_VACUUM_END`.
- Validation: both generated item models parse through `BlockModel.fromStream` (1 and 18 elements); `./gradlew.bat :neoforge-1.21.1:build` passed; the hidden item is not added to the creative tab. No live run in this round: rendering, head orientation, ground contact and pulling remain unverified.
- Not included: the actual Trash Can sign item, its active/passive behaviour, recipes, tooltips, guide entries, or ports to the other four lines.

## 26.4-SNAPSHOT.18

### This line

- Change: version bumps to `26.4-SNAPSHOT.18` on all five lines; this round reworks counterattacks into a 10-second melee-only state (P0 three lines; the two Fabric lines keep the previous semantics until P1).
- Counter state (26.1.2 / neo21 / forge): added `CounterStateManager`. A qualifying melee hit activates the `ren_counter` effect for exactly 200 ticks; while active, every qualifying melee hit counterattacks for free. Later hits do not refresh the duration, and the effect no longer mirrors charge counts.
- Restriction: only melee hits activate or trigger the state. Projectiles, explosions, magic and skill/card damage are excluded; friendly targets (players and Touhou Little Maid entities) neither activate nor get counterattacked. Every other target, including neutral/passive mobs, is countered.
- Consistency (26.1.2 / neo21 / forge): 26.1.2 now uses the same `DeathTriggerGuard.claimPair` guard as the other two lines, so one swing cannot counter twice. `CounterStateManager.isMeleeDamage` also rejects every Astral Dice custom damage type (skill, card spell, true, extra, card cost, unreducible and dice damage), so skill or card damage can never activate or retrigger the state.
- Resource rules: one charge is consumed only on a successful activation, and Gold Scale is granted only on that activation. Game Master's shield now caps charges at 4 while the Souri Sign is equipped instead of crushing an existing 4 down to 1; losing the shield no longer removes an active 10-second state.
- Airbag: a lethal melee hit still negates the damage and now also activates the 10-second state before countering the attacker; lethal ranged/magic damage is still negated but does not activate or counter.
- Asset (all five lines): the `ren_counter` HUD icon was replaced with `images/反击.png` (392 B, SHA-256 `4e1131d856ab07ed3e68593d9fa11761b5eb505479e173d9a3368bde94fdfe3d`).
- Build: five-line `:build` passed. Live acceptance (P0 three lines, superflat worlds): `neoforge-1.21.1` passed the full P0 counter suite including the Touhou Little Maid friendly path; `forge-1.20.1` and `neoforge-26.1.2` passed all core P0 cases, but their test environments do not have Touhou Little Maid, so the maid-friendly path remains unverified and is not claimed as passing. Details: `docs/reports/2026-11-12-counter-p0-acceptance.md`.

## 26.4-SNAPSHOT.17

### This line

- Change: version bumps to `26.4-SNAPSHOT.17` on all five lines; this round extends the Adrenaline chips' dodge.
- Adrenaline (all five lines): both the common and high-efficiency chips now grant a 20%% dodge chance while the low-health bonus is active. Equipping both stacks the chance to 40%%. Dodge is rolled once per incoming hit.
- Restriction (all five lines): only melee attacks from hostile mobs can be dodged; player attacks, projectiles/ranged attacks and environmental damage are excluded.
- Text (all five lines, zh / en / ja): both chip tooltips and the guide entries now state the 20%% dodge, the stacking rule and the monster-melee restriction.
- Build: five-line `:build` (compile / build verification only; no live run in this round).

## 26.4-SNAPSHOT.16

### This line

- Change: version bumps to `26.4-SNAPSHOT.16` on all five lines; this round adds the Mamushi-Souri link, reworks Souri's active skill, updates two detective recipes, fixes several sign tooltips and cleans up the guide text.
- Asset (all five lines): the Immortal Brew (`仙酿`) effect icon was replaced with `images/仙酿.png`.
- Souri (all five lines): the active skill now only places the drink and grants 1 stack of Counter; it no longer grants Golden Scale. Golden Scale now comes only from counterattacks or the Mamushi link. Tooltip and guide text were rewritten to match.
- Mamushi (all five lines): when its active skill gives cards to a player wearing the Souri Sign, that player gains 1 stack of Golden Scale (once per target per active). A new note is shown in the tooltip note area.
- Recipes (all five lines): Fanny Sign is now `RRR / GCG / BTB` (redstone / gold ingot / blank sign / star coin / golden dice); Bonnie Sign replaces its two spyglasses with Mark Paint.
- Tooltips (all five lines): removed the two parentheticals from the Al Sign; Inkshadow's placement line now begins with "During placement: cannot attack"; Fen Sign's "true damage" is now "skill damage".
- Guide (all five lines, zh / en / ja): all `§` colour codes removed; LF line breaks replaced with tabs; Teru Sign's active description shortened to avoid the font anomaly.
- Build: five-line `:build` (compile / build verification only; no live run in this round).

## 26.4-SNAPSHOT.15

### This line

- Change: version bumps to `26.4-SNAPSHOT.15` on all five lines; this round centralises random card dealing in `RandomCardHandler` and fixes Bonnie's passive pool.
- Fix / feature (all five lines): `RandomCardHandler.CardCategory.BATTLE` is now exactly 8 public battle cards — attack-medium / large / epic, defense-medium / large / epic, Meito and Charge. `ALL` keeps the other public cards (including Shadow Strike), but every pool removes exclusive cards and `ATTACK_CARD_FULL_POWER`. Added `HEALING` (burger / chocolate cake / luxury feast) and `giveFixedCardTo` public entry points.
- Fix (Bonnie, all five lines): the passive "kill a marked hostile" reward no longer uses the private 3-card attack pool; it calls `RandomCardHandler.giveCardTo(killer, BATTLE)`, so defence / Meito / Charge can now drop.
- Refactor (all five lines): Pandaman's private 3-choice healing roll now uses `HEALING`; Satellite's fixed Orbital Strike and EventEffects' fixed attack-epic now use `giveFixedCardTo`. No private random card pool remains for public cards (exclusive-card grants excluded).
- Build: five-line `:build` (compile / build verification only; no live run in this round).

## 26.4-SNAPSHOT.14

### This line

- Change: version bumps to `26.4-SNAPSHOT.14` on all five lines; this round fixes the `ChipShopService.grantRefresh` ceiling check.
- Fix (all three shop lines — 26.1.2 / neo21 / forge): `grantRefresh` compared pre/post records by reference (`next == state`), but `withRefreshGranted()` always allocates a new record even when `refreshesLeft` is clamped at `REFRESH_MAX`; the guard now compares the `refreshesLeft` values, so a capped grant returns `false` and does not rewrite the store. Affected: `neoforge-26.1.2/.../ChipShopService.java:105`, `neoforge-1.21.1/.../ChipShopService.java:103`, `forge-1.20.1/.../ChipShopService.java:71`.
- Build: `:neoforge-26.1.2:build` / `:neoforge-1.21.1:build` / `:forge-1.20.1:build` (compile/build verification only; no live run in this round).

## 26.4-SNAPSHOT.13

### This line

- Change: the mod version moves to `26.4-SNAPSHOT.13` on all five lines (`neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1` / `fabric-1.21.1`); this round fixes two 26.1.2 P0 behavioural gaps found by the release audit and widens the three special gates to all three P0 lines.
- Fix (26.1.2 Secret Detective Sign): the active `apply` path now restores the server-side early return "target already has `UNDERCOVER_INVESTIGATION` => log `AP_UNDERCOVER_REJECT` and return", matching 1.21.1 / 1.20.1 and preventing a second application and a second coin payout.
- Fix (26.1.2 Member Recommendation Letter): `countHandCards` used to walk `getNonEquipmentItems()` twice (double-counting the main inventory and never counting the offhand); it now counts the main inventory once plus `Inventory.SLOT_OFFHAND` once, restoring the correct "fewer than 5 cards" gate.
- Gates (P0 three lines): `verify_misaki_balance.py` / `verify_bonnie_active_order.py` / `verify_member_recommendation_hand_gate.py` now include `neoforge-26.1.2` in `LINES`; misaki accepts the 26.1.2 generated-recipe string `key` form and the datagen `items` first argument; member accepts `getNonEquipmentItems()` / `SLOT_OFFHAND`. 26.1.2 has no Bountiful, so misaki's B1 bounty-pool check is skipped. All three gates exit 0 (35 / 18 / 21 checks).
- Build: one `:build` invocation over all five `.13` lines passed (2026-11-12 01:10, 21 executed / 23 up-to-date, source `a248f13e`); the five root `build/libs` artefacts and their `.sha256` sidecars were refreshed. Compile/static-gate verification only, no live run in this round.

## 26.4-SNAPSHOT.12

### This line

- Change: the mod version moves to `26.4-SNAPSHOT.12` on all five lines (`neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1` / `fabric-1.21.1`); this round closes the P1 live-test debts and fills the P0 release-audit gaps.
- Fix (InkShadow portal bounce, working tree): added a 2.0-block "exit threshold" landing lock - the destination portal no longer accumulates stand time until the player actually walks away from the portal centre, preventing a bounce-back after the 5 s cooldown expires; cross-dimension portal pairs no longer ping-pong. Implemented on all five lines; live-tested on P0 1.21.1 in both same-dimension and cross-dimension, including re-use after walking away.

- Live test (all three P1 lines, 2026-11-11): `fabric-1.20.1`, `fabric-1.21.1` and `neoforge-26.1.2` now cover same-dimension portal travel, cross-dimension placement/travel, the 6.5 s no-bounce arrival lock and the >2-block leave-and-return unlock; all PASS.

- Docs / rules (2026-11-11 user ruling, re-tiering): P0 is now three lines — `forge-1.20.1`, `neoforge-1.21.1`, `neoforge-26.1.2`; P1 is now two lines — `fabric-1.20.1`, `fabric-1.21.1`; the rationale is that forge/neoforge implementations are closer to each other while fabric differs more. Updated `docs/agent/AGENTS-full.md`, `AGENTS-dsh.md`, `AGENTS-dsh-linux.md`, `PROJECT-REFERENCE.md`, the P0 allow-list in `tools/curseforge_upload.py`, the current sign / card / damage-chain / player-like-target specs and the affected Java comments; historical batch records keep their original labels with a dated note. Documentation/rules/comments only, no product-code change, so no extra SNAPSHOT bump.

- Completed (26.1.2 player-like shop, P0 release audit): added `compat/playerlike/PlayerLikeWallet.java`, `PlayerLikeWallets.java` and `shop/ChipShopService.java`; `ChipShopState` / `ChipShopRoller` / `ChipShopOpener` now take `LivingEntity` instead of `Player` for state access, rolling and opening, with non-player delivery through `PlayerLikeTargets.giveItem` and a wallet `deposit` refund on failure. The player menu path is unchanged; `:neoforge-26.1.2:build` passes (compile/build verification only, no live test).
- Completed (bounty pools, neo21/forge): `data/bountiful/bounty_pools/bountiful/astral_rews.json` now includes `al_sign` (EPIC), `inkshadow_sign` (RARE), `souri_sign` (LEGENDARY) and `sykes_sign` (LEGENDARY), matching the actual rarities in `ModItems`; 26.1.2 has no Bountiful and is out of scope.
- Gates (2026-11-11 release audit): `verify_chip_shop_ui.py` accepts both `Player` and `LivingEntity` signatures and the generalized neo21 opener shape; `verify_bountiful_pools.py` drops 26.1.2 from the Bountiful version set; `verify_forge_loader_gate.py` matches the committed `forge_version=1.20.1-47.1.47` and `[47.1.47,48)`; `verify_content_library.py` no longer reports the removed `moses_ready` effect as missing. The first three exit 0; content-library still reports 9 frozen 1.2.0-snapshot drifts, which the script itself calls a one-time acceptance tool outside the regular gate set.

## 26.4-SNAPSHOT.11

### This line

- Change: the mod version moves to `26.4-SNAPSHOT.11` on all five lines (`neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1` / `fabric-1.21.1`). The StarEngine pins and all behaviour are unchanged (`26.4-SNAPSHOT.2` / `.2` / `.2` / `.11` / `.9`); this entry records the version advance only and carries no gameplay change.
- Docs: new `docs/features/souri-sign-spec.md` — the **Golden Koi Sign** implementation record (15 frozen constants with file:line, six semantics sections covering active / passive / Golden Scale & Ascension / drinks / Mamushi link / unequip & death, per-line coverage, the 2026-11-10 P0 live readings and a re-run checklist). The sign previously had no landing page under `docs/` at all; commit titles were the only source.
- Docs: the README dependency table now lists the real dev-tree pins per line (NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2 = `26.4-SNAPSHOT.2`, fabric-1.20.1 = `.11`, fabric-1.21.1 = `.9`), and the range note now says the range is template-expanded from that single pin. The Fabric (1.20.1) prerequisites row follows `.11`. The published `1.5.0` artefacts still pin `26.4-SNAPSHOT.1`.
- New: the **Golden Koi Sign** (`souri`) is ported to the three P1 lines — `fabric-1.20.1` / `fabric-1.21.1` / `neoforge-26.1.2`, so all five lines now carry it. Each line gets 9 Java files (sign item / manager / drink entity / 3 effects / model + renderer), main resources and generated artefacts (model / recipe / advancement), plus 23 souri keys in each of the three languages (27 functional keys, byte-identical to the P0 lines). `:compileJava` succeeds on all three; datagen and the three-line serial live smoke were re-run and passed the same day (readings in `docs/features/souri-sign-spec.md` §7). Semantic deltas: the two fabric lines and 26.1.2 have no `activateForEntity` (only "non-player sign holder casts the active skill" is missing; the player path is equivalent); on 26.1.2 `MamushiSignItem.addAwakening` was widened from `private` to `public static`, and the renderer falls back to raw types because of the GeckoLib 5 generic boundary (one unchecked warning).
- Fix: `forge-1.20.1` was missing `assets/astral_dice/animations/souridrink.animation.json` — its `SouriDrinkModel` references it but the file was never committed, so the drink animation silently went missing on that P0 line; restored from `neoforge-1.21.1` (identical md5).
- New: the **Young Master Sign** (`al`) is ported to the three P1 lines — `fabric-1.20.1` / `fabric-1.21.1` / `neoforge-26.1.2`, so all five lines now carry it. Each line gets 4 new Java files (sign item / card-given hook / chip discount / player-like targets) plus texture, guide book entries, 13 keys in each of the three languages, and generated artefacts (model / recipe / advancement); it also **adds the card-choice infrastructure the P1 lines never had**: the `minSlots` variable-lower-bound overload on `CardChoiceManager`, `CardChoiceType.titleKey(slotCount, minSlots)` producing the `title_variable_*` keys, and `CardChoiceMenu` accepting a selection when `filledSlots() >= minSlots` (all existing four-argument call sites behave exactly as before). Datagen runs on all three lines (10 new `al` artefacts, no deletions, no drift) and the three-line serial live smoke **passes** (world ready in 16.220 / 18.137 / 12.184 s, `LINUX_STOP: OK`, no new crash report). Semantic deltas: none of the three lines overrides `activateForEntity` (P1 has no `SignEntitySkills`; the P0 one always denies anyway); the refresh grant only reaches `ServerPlayer`; fabric-1.20.1 gains the two-argument `CardChoiceType.titleKey`.
- Docs: new `docs/features/al-sign-spec.md` — the **Young Master Sign** implementation record (12 frozen constants with file:line, four semantics groups covering the "Benevolence of the Strong" active / the "Win-Win" give-a-card face / Starlight attributes / timed chip discount, the P1 card-choice infrastructure, the 13 text keys, five-line coverage with 5 semantic deltas, live readings in §7, and a re-run checklist); the `al` row of `docs/features/sign-roadmap.md` now reads "landed on all five lines"; `tools/sign_display_names.json` gains the two fabric lines in the `al` `lines` list (naming gate: **110,663** checks PASS).
- Docs: new `docs/features/sign-roadmap.md` (the six-entry sign plan status, specs for the three unimplemented signs, and the pre-start checklist); `docs/features/souri-sign-spec.md` coverage table now lists all five lines; `tools/sign_display_names.json` gains the two fabric lines in the Golden Koi `lines` list (naming gate now **110,663** checks PASS).
- Rebuild: all five lines are rebuilt at `26.4-SNAPSHOT.11` (2026-11-10 15:21, source commit `011a6891`, one run over the five `:build` tasks, 28 executed / 16 up-to-date). The README build-provenance table now carries the real `.11` values (the two P0 rows include the in-jar `build-info.json` commit/builtAt/classCount; the other three lines have no descriptor and are identified by size + hash). Both P0 `<jar>.sha256` sidecars were regenerated from the final bytes (one next to each jar under `<line>/build/libs/` and one in the root `build/libs/`). `run/*/mods` was synced to `.11` by each line's `pushToDevRun`; `pushToGame` skipped because `multi-dev-next` is not on the modpack allow-list. Rebuilt again: on 2026-11-11 00:21 the two P0 lines were rebuilt from `60deccc7` (the `al_sign` creative-tab fix plus the forge Huntsman-Sign sync) - `neoforge-1.21.1` is 2,827,020 B / `3d4d5534…42e8` / classCount 588 and `forge-1.20.1` is 2,876,962 B / `6dd1d043…2f36` / classCount 613, with both `.sha256` sidecars recomputed. The `forge-1.20.1` copy under `run/1.20.1/mods/` is re-packed by `pushToDevRun` (2,846,569 B / `db656ab5…3bd0`), so its bytes differ from `build/libs`; `build/libs` is the release artefact. Rebuilt once more: after the recipe ingredient change (`273dc47a`) both P0 lines were rebuilt at 2026-11-11 00:35 - `neoforge-1.21.1` is 2,827,030 B / `ed22288b…380e` and `forge-1.20.1` is 2,876,972 B / `8629e296…aecd`, sidecars recomputed (the forge dev-run copy is 2,846,578 B / `1a9bd4ea…2752`).
- New: the **Huntsman Sign** (`inkshadow`, id `astral_dice:inkshadow_sign`, epic/purple) lands its first version on both P0 lines `neoforge-1.21.1` + `forge-1.20.1` (user m02258: ship a first version for acceptance, visuals to be decided by the user). Active "Shadow Gate": pressing the skill key places a **start [Portal]** within 8 blocks of the crosshair, then a **end [Portal]** anywhere else within 30 seconds completes the pair; while placing you get +10% movement speed but cannot attack, cannot switch weapons and cannot interact with block entities (the locked hotbar slot is restored every tick server-side), and all of that is lifted once the end portal lands. The start portal is **inert** until the end portal exists (translucent, not traversable). Window timeout, death, logout or unequipping the sign during placement voids the attempt and removes the start portal, with the cooldown still spent. Passive "Twin Shadows": each player's first traversal of a portal grants the wearer +2 attack damage (2:00, stacking, deduplicated per portal per player); hostile mobs near a live portal take 2 skill damage every 20 ticks. A pair lives 5 minutes, works **across dimensions**, vanishes on expiry and can be neither broken nor attacked (it is not a block: `noPhysics`, `isInvulnerableTo` always true, `hurt` always false).
- Change (implementation): the second key press for the Huntsman Sign does **not** go through `performSkillForCurio` - the network entry hook (neo21 `SignActivatePayload.handle` / forge `ModNetwork`) asks `InkShadowSignManager.tryPlaceEndFromKey` first and returns when it handles the call. Reason: one active skill must settle exactly once, otherwise fan-chip card dealing, the current-core chip, the skill sound and `SignActiveTriggeredEvent` would all fire a second time. The active cooldown was changed on 2026-11-10 to **follow the global sign rule** (`GameplayConstants.SIGN_ACTIVE_COOLDOWN_SECONDS`, 180 seconds by default, including the 180-to-160 s charge cap and the extra-battery-chip x0.5 reduction) instead of a hard-coded 2400; both the traversal sound and the recipe were changed again by later user rulings (see the sound / rarity / recipe entry below). This batch **only touches `neoforge-1.21.1`** (the user asked to accept that line first); forge keeps the 2400 value until acceptance.
- New (assets): `models/inkshadoweffect.bbmodel` converted by `tools/bbmodel_to_geo.py` into `geo/inkshadoweffect.geo.json` (9 bones, 59 cubes), plus a hand-written `animations/inkshadoweffect.animation.json` (2.0 s idle, four bones spinning on Y); the active portal gets its own black vortex layer (`textures/entity/inkshadow_vortex.png`, an independently rotating quad - the portal model itself has none); the item icon, portal texture and vortex texture are all first-version placeholders.
- Fix (Huntsman portal flicker, reported by the user in m03439 / m03505 / m03548 / m03624): the model and its yellow eyes flicker with or without shaders, so this was never a shader problem. Three root causes fixed together: (1) **downscaling** - the first version shrank the bbmodel's 64x64 texture to 32x32 to match the geo's `texture_width: 32`; the texture is back to 64x64 and every geo uv is doubled into the 64-space; (2) **mipmap + cutout** - a new `inkshadoweffect.png.mcmeta` (`blur:false`) disables mipmaps so the cutout alpha threshold can no longer pop pixels in and out while minifying; (3) **z-fighting** - the model is made of zero-thickness plates: the render type moved from `entityTranslucent` to `entityCutoutNoCull` (opaque pass, depth writes), `GROUND_LIFT` went 0.10 to 0.12 so the two ground decal layers clear the grass, and the two `InkShadow` wings moved from z=-6.6153 to -6.75 so the centre plate that carries the yellow eyes always wins. The portal-surface pass also lost its `endBatch() + disableDepthTest` state hack (it scrambled channel order under the Iris deferred pipeline).
- Fix (Huntsman tooltip showed missing text, reported by the user in m03775): on `neoforge-1.21.1` the active and passive bodies were written as **numbered keys** `tooltip.astral_dice.sign.inkshadow_active.{1..5}` / `_passive.{1,2}`, but `ModTooltipHandler.addSignLines` reads only the **base key** and splits it on `\n` - it never walks numbered keys, so not a single sentence was read and the tooltip displayed the raw key name (`§7tooltip.astral_dice.sign.inkshadow_active`). All three languages (zh_cn / en_us / ja_jp) now merge the numbered keys back into one multi-line value (sub-items still start with two spaces so `addSignLines` prefixes them with `- `). Live recheck: the tooltip now renders the full eight-line active body (including "stand in a gate for 1.5 s / once per gate every 5 s / the placer must first move 4 blocks away") plus the two-line passive body. `forge-1.20.1` already used the single-key form and is unaffected.
- Fix (P0 datagen debt): the `sykes_sign` recipe was **not** a provider product on either P0 line (the neoforge file was hand-written into `src/generated` and forge had no json at all; only the three P1 lines had a provider entry), so both `ModRecipeProvider`s now emit `MYM/YCY/GDG`; `forge-1.20.1`'s `al_sign` was likewise a hand-written json with no provider entry (a datagen rerun deletes it as stale), so `basicItem` + the `BXB/KCK/XDX` recipe were added. After the real P0 datagen run, the `inkshadow` and `sykes` advancements appear for the first time and 25 existing JSONs show pure formatting drift (key order / no trailing newline), accepted as datagen truth. Two P0-only datagen traps are recorded in `docs/agent/AGENTS-dsh-linux.md` section 5.1: **park the `astral_dice-*.jar` in `run/<line>/mods` before running** (otherwise the launch classpath picks up the old jar, datagen runs old code and no new provider takes effect), and **`runData` does not exit** (the `HashCache` line means the output is already on disk, then the JVM hangs in the Collective update checker).
- Docs: new `docs/features/inkshadow-sign-spec.md` (the Huntsman Sign record: constant table, active / passive / portal entity / rendering semantics, file layout and datagen registration, 11 lang keys, boundaries and trade-offs, cross-line coverage, rerun checklist); the Huntsman row in `docs/features/sign-roadmap.md` now reads "first version landed on both P0 lines, pending acceptance" and its id is corrected to `inkshadow_sign` (the earlier `ink_shadow` suggestion is void); `tools/sign_display_names.json` gains the Huntsman entry (naming gate **111,290** checks PASS); `docs/agent/AGENTS-dsh-linux.md` now records the user ruling on egress (Linux has TUN direct connections only and the Windows proxy-server approach does not apply; the five `~/.gradle/gradle.properties` proxy lines were removed).
- Change (message policy, user m03850 ruled: one action bar line only, prefer the shared channel and override it where it exists): the Huntsman active skill now emits a **single** bar line. The start-portal line is carried by the shared `SignActiveTriggeredEvent`: `InkShadowSignEvents.onSignActiveTriggered` calls `setHandled()` first to suppress the base-class generic `"<sign> active skill triggered!"` and then sends `msg.astral_dice.inkshadow_place_start` itself; `InkShadowSignManager.placeStartPortal` no longer sends anything of its own (the two used to overlap). The end portal goes through the network pre-hook and never reaches that event, so `placeEndPortal` still owns its single `msg.astral_dice.inkshadow_place_end`. Also per the user's "the animation is too fast, halve the speed", the portal idle animation grew from 2.0 s to 4.0 s (`animation_length` and all four bone keyframes scaled by 2; at runtime `getAnimation('animation.inkshadoweffect.idle').length()` returns 80 ticks). Live check on 1.21.1: the start placement shows one line (`Shadow Gate: start portal placed, choose the end portal location within 30 s`) and the end placement shows one line (`Shadow Gate: end portal placed, the pair lasts 3:00`), with no overlap (screenshots `temp/shots/actionbar/{start-single,end-single}.png`).
- Change (stand test and on-portal feedback, user m03996): only standing **directly on top of the portal** counts now. A new `STAND_RADIUS = 0.55D` tests the horizontal distance to the portal centre (the old code used the entity bounding box inflated by 0.6, an effective radius of about 1.2 blocks, so merely brushing past the edge teleported you), and the player's feet must be on the same layer as the portal (`dy` in `[-0.5, 1.0]`). Standing on it also **emits `PORTAL` particles every 2 ticks** from the moment you step on, including while the 5 s cooldown runs or the owner interlock is still armed, instead of only flashing at the teleport moment. Live on 1.21.1: standing 1.3 blocks from the centre for 3 s leaves the player in place (the old test would have fired); standing on the centre teleports to the paired portal; the on-portal particles are visible.
- Change (the passive now lasts as long as one of your own gates exists, user m04094): Huntsman passive stacks **no longer expire on a timer** - they stay active for as long as the wearer still owns a live gate pair (a pair of ACTIVE gates that live 3:00), and the stacks are cleared with their attack modifier on the next tick after every pair is gone. `STACK_DURATION_TICKS = 2400` and the expiry-tick reads/writes are gone; a new player attachment `INKSHADOW_PAIR_EXPIRIES` (comma-separated expiry ticks of live pairs) is appended in `placeEndPortal` and pruned by `livePairDeadline` on every read (no callback from the portal entities, so logout, restart and cross-dimension cases stay consistent), and `refreshStacks` now gates on `deadline > 0 && stacks > 0`. The `inkshadow_stack` HUD effect duration is the remaining lifetime of the longest-lived pair. Live on 1.21.1: `stacks=2 / atk=5 / HUD dur=3600` right after placing; `stacks=2 / atk=5 / dur=540` at 153 s (past the old 2:00 timer); after the pair expired `stacks=0 / atk=1 / expiries empty / HUD none`. This batch **only touches `neoforge-1.21.1`**; forge-1.20.1 still uses the 2:00 timer.
- Change (text, edited by the user): the Chinese `tooltip.astral_dice.sign.inkshadow_active` / `_passive` for 1.21.1 were rewritten by hand and landed exactly as the user wrote them (the active body trimmed to four sections, the passive reworded to "while a gate you placed exists, each player crossing your gates grants +2 ATK once, including yourself, stackable"); English and Japanese were retranslated to match, and `effect.astral_dice.inkshadow_stack.description` moved from "for 2:00" to "active while your own gate pair exists". After a live resource reload the client tooltip renders 14 lines with no numbered-key leftovers and no "2:00" wording.
- Change (sound / rarity / recipe, user m04202): the Huntsman portals now use the **nether-portal sound set** and the old ender-pearl sound is gone - (1) the gate itself plays `SoundEvents.PORTAL_AMBIENT` every 90 ticks (4.5 s, `SoundSource.BLOCKS`, volume 0.5; both the start gate and paired gates), (2) the first tick a player is considered standing on it plays `PORTAL_TRIGGER` (the vanilla "stepping into a nether portal" sound, 0.6), and (3) a completed teleport plays `PORTAL_TRAVEL` at the destination (0.8), with the source side playing the same sound once more on **cross-dimension** trips (the destination dimension's audio never reaches the origin). Particles are unchanged (40 `PORTAL` at each end, 6 every 2 ticks while standing). The **rarity drops from epic to rare** (`AstralRarities.epic()` to `rare()`, read back in game as `ASTRAL_DICE_RARE`) and the recipe is simplified accordingly: in `BXB/KCK/XDX` the `X` slot moves from star coin dust to **star coin** and the `D` slot from diamond dice to **plain dice** (B ink sac / K gold block / C blank chip unchanged). The datagen provider was edited, so `:neoforge-1.21.1:runData` refreshed `src/generated/resources/data/astral_dice/recipe/inkshadow_sign.json` and the runtime recipe manager together. Live recheck on 1.21.1: the item reads `rarity=ASTRAL_DICE_RARE`, `getRecipeManager().byKey(astral_dice:inkshadow_sign).isPresent()=true`, and a directly spawned ACTIVE pair still teleports a player after 1.5 s of standing, with no `Unable to play unknown soundEvent` and no new exception in the log. This batch again **only touches `neoforge-1.21.1`**; forge-1.20.1 follows after acceptance.
- Fix: the **Young Master Sign `al_sign` was missing from the creative tab and JEI** (user m04349) - both P0 lines' `init/ModCreativeTabs.java` never called `output.accept(ModItems.AL_SIGN.get())` inside the `dice_tab` `displayItems` (all three P1 lines had it; item registration, lang, generated model and texture were all in place). One line added per P0 line; live recheck: on 1.21.1 the creative tab's `getDisplayItems()` contains `astral_dice:al_sign` and the JEI 19.70 runtime lists 1,923 item stacks including both al_sign and inkshadow_sign; on 1.20.1 the 161-entry tab contains `al_sign` (bare name - forge KubeJS drops the namespace when stringifying).
- New: the Huntsman Sign is **synced to `forge-1.20.1`** (user m04349), which now matches the 1.21.1 final state: rare rarity (`ASTRAL_DICE_RARE`), simplified recipe (`star_coin` / `dice`), a 3:00 pair lifetime, gates strictly on the ground (no +0.25 float), teleport after 1.5 s of standing, a silent 5 s per-gate cooldown, the placer must first move 4 blocks away, bidirectional **cross-dimension** travel, the nether-portal sound set, passive stacks tied to live pairs plus the `inkshadow_stack` HUD, and the flat surface that only renders while the pair is ACTIVE. Every asset is byte-identical to 1.21.1 (geo / animation / entity texture / item icon share their md5). After `:forge-1.20.1:runData` only `recipes/inkshadow_sign.json` changed (X=`astral_dice:star_coin`, D=`astral_dice:dice`; 1.20.1 uses the plural path). Forge live run (log `scripts/test/linux/logs/1.20.1-20261110-235422.log`, 11,972 lines): item rarity and name, runtime recipe, two ACTIVE gates on the ground, standing 3.5 s at (315.5,-60,302.5) teleported to (321.5,-60,306.5), overworld (340.5,-60,320.5) to nether (0.5,128,3.5), and with the sign equipped a traversal of a fresh pair read `INKSHADOW_STACK amp=0 dur=3474` with `ATTACK_DAMAGE=3.0` (re-crossing the same pair does not stack); no unknown soundEvent and no new crash. Rhino on 1.20.1 cannot reach `TooltipFlag$Default` and has no `Java.type`, so the tooltip text is verified statically there (handler block plus the three language keys).
- Change (recipe ingredients, user m04704): in the Huntsman Sign's `BXB/KCK/XDX` recipe the `B` slot moves from **ink sac** to **ender pearl** and the `K` slot from **gold block** to **gold dye**. Vanilla has no "gold dye" item, so the closest hue, `minecraft:yellow_dye`, is used; if a different item (gold nugget, gold ingot, a modded dye) was meant, only the single `.define('K', …)` line changes. `X=star coin`, `C=blank chip` and `D=dice` are unchanged. Both `ModRecipeProvider`s and the datagen output were updated (`neoforge-1.21.1` uses the singular `recipe/`, `forge-1.20.1` the plural `recipes/`); with the two lines' jars parked, `:neoforge-1.21.1:runData :forge-1.20.1:runData` wrote exactly one file each, with no deletions and no drift.
- Note: the Huntsman Sign **has been verified in game on both P0 lines** (1.21.1 across several runs on 2026-11-10 covering second-round acceptance, the flicker fix, message policy and animation length, and the sound / rarity / recipe round; forge-1.20.1 got its final-state sync and live run on 2026-11-11 00:0x); it is not ported to the three P1 lines (red line: never follow up on P1 automatically).

- Feat: the **InkShadow Sign** (`inkshadow`) is ported to all three P1 lines — `fabric-1.20.1`, `fabric-1.21.1`, `neoforge-26.1.2` — completing **five-line coverage**. Eight Java files per line (sign item / manager / portal entity / model / renderer / effect / events / stack effect) plus integration points (`ModItems` rare rarity, creative tab, entity registration, `ModEffects`, `ModAttachments`, renderer registration, tooltip, a network-entry pre-hook, two datagen providers), main resources (ink128 low-resolution geo/png, idle animation, portal-surface texture, item icon, status icon, Patchouli zh/en, `signs`/`stand` tags, 14 keys in each of three languages) and generated outputs (model / recipe / advancement; recipe `BXB/KCK/XDX` = ender pearl / star coin / yellow dye / blank chip / dice). All three lines compile; P1 datagen ran clean (only 10 new inkshadow outputs, no deletions, no drift); all three passed a serial live smoke (item, creative tab, portal pair, 1.5 s stand-up, 5 s silent per-pair cooldown, bidirectional teleport; `LINUX_STOP: OK`). Platform deltas: the fabric `platform.event` shim fires twice per tick, so `TickEvent.PlayerTickEvent` must check `Phase.END` (otherwise the 30-tick stand-up halves to 15); `curioTick`→`onCurioTick`, `onUnequip`→`clearSignData`; fabric-1.21.1 uses Trinkets slots; 26.1.2 required rewriting against the new API (`Identifier.parse`, `Optional<Holder>`, `getSelectedSlot` + `createInventoryUpdatePacket`, `sendOverlayMessage`, `ResourceKey.identifier()`, `ValueInput`/`ValueOutput`, `hurtServer`, 8-arg `teleportTo`, GeckoLib 5 `adjustRenderPose`/`postRenderPass`).
- Fix (cross-dimension / cross-chunk portal placement; user ruling of 2026-11-11: "fix the chunk-unload problem first, use option 1, it needs a live test"): the symptom was that placing the start portal in dimension A and then the end portal in dimension B showed the red text "the start gate is gone" (reproduced live on fabric-1.20.1). Two root causes: (1) `InkShadowSignManager.resolvePendingPortal` resolves the start portal through the pending dimension's level, so an unloaded chunk returns nothing; (2) more importantly the portal entity in a chunk **with no player ticket never ticks at all**, so it is never written into the chunk save and cannot be found again even after the chunk is pulled back (measured: `hasChunk=true` but `getEntity=null`, while a `/summon`-created entity of the same type does persist on disk). Fix = option 1 (the `INKSHADOW_PENDING_POS` attachment stores the start coordinates; when resolution fails, force `level.getChunk(...)` at those coordinates and retry) **plus** the portal entity pinning its own chunk (force on placement, `forceOwnChunk()` every tick as a backstop, released in `remove(RemovalReason)`). All five lines share the design; the cost is two loaded chunks per live pair for up to 3:00.
- Live test (`forge-1.20.1`, 2026-11-11 13:0x, log `scripts/test/linux/logs/1.20.1-20261111-130421.log`): cross-chunk placement (start portal at (150002,-60,150002), player teleported 5,000 blocks away before placing the end portal) gave `start=true end=true`, both portals `isActive()=true`, and standing on the far end for 4 s teleported back to (171002.5,-60,171002.5); cross-dimension placement (overworld ↔ nether roof) also gave `start=true end=true`, with the nether portal still present while the player was elsewhere and `forcedChunks=1`; bidirectional traversal overworld→nether (300.5,128,300.5) then back to the overworld (210002.5,-59.95,210002.5) after the 5 s arrival cooldown. The `neoforge-1.21.1` round could not run live because NeoForge early display failed to hand off the window; the other four lines are compile-verified only (follow-up proof in the next bullet).
- Live test (follow-up, 2026-11-11 13:29–13:56, four sequential rounds, ports cleared after each `stop.sh`): `neoforge-1.21.1` (log `scripts/test/linux/logs/1.21.1-20261111-132958.log`) passes both cross-dimension placement and travel - start portal in the overworld at (5002,-60,5002), end portal in the nether at (302,128,302) ⇒ `end=true pending=false` and both portals ACTIVE, then 4 s of standing sends the player from the nether to (5002.5,-60.0,5002.5) in the overworld; `neoforge-26.1.2` (log `scripts/test/linux/logs/26.1.2-20261111-135118.log`) overworld→nether placement gives `start=true end=true` with a per-dimension entity scan of overworld 3 / nether 1, all ACTIVE. **P1 visual proof is now complete** (the earlier round produced black screenshots because the monitor was asleep): the ink128 ring, yellow eyes and ground-flat purple star surface render correctly and sit flush with the ground on fabric-1.20.1 / fabric-1.21.1 / 26.1.2 (windows 8156118636023553 / 1415715373759046 / 6287081372416062); probe differences are recorded in spec §7.1i (26.1.2 uses the `p.level` property, `getForcedChunks()` is renamed, and `getEntities()` is directly iterable). Still not live-tested: cross-dimension placement on the two fabric lines (visual proven, logic shared).
- Docs / rules: `docs/features/inkshadow-sign-spec.md` now records the chunk pinning (§2.3), the cross-dimension/cross-chunk fix (§5), this round's live readings (§7.1h) and the two common reasons a portal "disappears" plus the three-step diagnosis (§8); `docs/agent/AGENTS-dsh-linux.md` gains "block KDE screen lock and sleep during live tests" (user ruling m05435: `systemd-inhibit` + `ScreenSaver.Inhibit` on, `kill` + `UnInhibit` off; forgetting to release is an environment leftover).
- Fix (tooltip colour audit, commit 2754d905): the repo-wide `scripts/audit/tooltip_color_audit.py` had reported 302 violations across five lines x three languages (41 key groups, 15 lang files; R3 120 / R1 106 / R2 72 / R1b 4). All 302 are cleared with line-level rewrites that preserve each file's byte layout (no `json.dump`), and the audit now passes.
- Fix (sign naming gate, commits 545978e6 + b0bc56ed): all five lines now follow the wiki character names in `tools/sign_display_names.json` (36 entries, updated 2026-11-11). The gate now covers `neoforge-26.1.2` too and structurally checks unknown `<name> Sign` / `<name>のスタンド` forms instead of relying only on a legacy-title blacklist; 46 stale job-title occurrences in 26.1.2 and the remaining five-line prose references were rewritten. `python tools/verify_sign_display_names.py` => GATE: PASS, 164,786 checks. This supersedes the P1 `activateForEntity` deltas recorded in the earlier `souri` / `al` port entries above.
- Feat (P1 sign active hooks, commit 6498dfa6): `fabric-1.20.1`, `fabric-1.21.1` and `neoforge-26.1.2` gain the `SignEntitySkills` / `BaseSignItem.activateForEntity(LivingEntity)` infrastructure and 35 sign overrides, matching the P0 contract. Jasmine and Misaki keep real entity-level behaviour; the rest return the machine-readable `AP_SIGN_ACTIVE_ENTITY_DENIED: sign=...:reason=...` deny reason.
- Fix (P0 InkShadow, commit d8eb37d6): both P0 lines now override `activateForEntity` for `inkshadow` and deny with `needs_player_session` (the shadow gate depends on a `ServerPlayer` session); P0 coverage is now 36/36 definitions.
- Fix (P1 entity kill/hurt + Misaki, working tree): the three P1 `BaseSignItem`s expose `onKillEntity` / `onHurtEntity` and `invokeKillHooks(LivingEntity, LivingEntity)` / `invokeHurtHooks(LivingEntity, DamageSource, float)`; the hurt path keeps the P0 hostile gate (player via `isHostileAttack`, non-player requires a living, non-self attacker). The three `MisakiSignItem`s now deliver the meito card through `PlayerLikeTargets.giveItem(owner, ...)` instead of dropping an item entity, matching P0. The five-line `:build` passes.
- Build (2026-11-11): all five `.11` jars rebuilt from the current tree; `pushToRootBuild` updated `build/libs` and `pushToDevRun` updated `run/<line>/mods`. `pushToGame` remains skipped because `multi-dev-next` is not in the `[multi-main]` allow-list; no modpack files were written.

## 26.4-SNAPSHOT.10

### This line

- Change: the pinned StarEngine moves to `26.4-SNAPSHOT.2` (Forge / NeoForge 1.21.1 / 26.1.2), `26.4-SNAPSHOT.9` (fabric-1.21.1) and `26.4-SNAPSHOT.11` (fabric-1.20.1); the fabric range lower bounds follow. That library release drops the legacy `starengine_lib` modId wallet compatibility, so the wallet is read only from the `starengine` key.
- Add: the **Golden Koi Sign** (`souri`, legendary) lands on `neoforge-1.21.1` and `forge-1.20.1`. Active "Raise a Toast" places a Gourd Drink (an Immortal Brew once Golden Koi Ascension is active) and grants 1 Golden Scale plus 1 Counter. Passive "Never Sober" grants 1 Golden Scale on every counter, and 1 Counter whenever any character picks up a Gourd Drink or Immortal Brew. Golden Scale (+1 defense each, max 4) upgrades into Golden Koi Ascension at 4 stacks — turning every unclaimed Gourd Drink on the field into an Immortal Brew — and grants +1 attack per Golden Scale. Gourd Drink: +3 attack (1:00); Immortal Brew: +4 attack, Speed (2:00) and +6 health on pickup; only one can be held at a time. Mamushi Sign wearers gain 1/2 Awakening from a Gourd Drink / Immortal Brew. Drinks are floating, non-colliding GeckoLib entities built from the new `winegourd` / `winegourdbetter` models, fully self-lit, spinning and bobbing like dropped items, with white pickup particles. Once ascended the Golden Scale icon is hidden in favour of Golden Koi Ascension, and both scales and ascension survive death.

## 26.4-SNAPSHOT.9

### This line

- Change: Magic Coins and SG-Economy are now **permanently incompatible** on all five lines (`neoforge-1.21.1`, `forge-1.20.1`, `neoforge-26.1.2`, `fabric-1.20.1`, `fabric-1.21.1`). The blacklist no longer carries a "only while the star-coin wallet is enabled" flag: turning `enable_star_coin_wallet` off no longer restores compatibility. The startup notice drops the "disable the wallet to coexist" way out and keeps a single remedy — remove the listed mods.

## 26.4-SNAPSHOT.8

### This line

- Add: every sign (34 classes on both `neoforge-1.21.1` and `forge-1.20.1`) now overrides `activateForEntity(LivingEntity)`. Jasmine's sweep and Misaki's burst are real non-player implementations (same effect, duration and card refund as the player path); the rest refuse explicitly with a machine-readable reason (`AP_SIGN_ACTIVE_ENTITY_DENIED: sign=…:reason=…`). The full support matrix lives in `docs/features/player-like-entities-api.md`.
- Add: wallet/shop failure semantics are now distinguishable — `PlayerLikeWallet#isAvailable(LivingEntity)` plus a new `WALLET_UNAVAILABLE` result separate "owner offline / wallet frozen" from "no wallet" (`NO_WALLET`) and "not enough coins"; `PlayerLikeAbilities#deliverLikePlayer` is the single delivery entry (inventory → ground fallback).
- Fix: the card-given hook accepts a neutral giver — `CardGivenHooks#fire(LivingEntity, LivingEntity)` (null giver allowed, `AP_CARD_GIVEN` anchor) so non-player card handouts reach the passive chain; the legacy `ServerPlayer` overload remains. The neoforge line gains the same hook class the forge line already had.
- Add: player-like entities now seed their chip-shop offers automatically on the first `curioTick` when their state has no offers (`AP_CHIP_SHOP_AUTOSEED`), so downstream integrations no longer have to call `prepareOffers` themselves. Seeding happens once; paid-out / cooling-down / fully-owned states are not re-rolled.
- Build: version `26.4-SNAPSHOT.8`; each jar embeds `META-INF/astral_dice/build-info.json` (version / commit / builtAt / classCount) and ships a sibling `.sha256`; the README build-provenance table records commit, build time and jar hash, and lists the commands to purge stale `26.4-SNAPSHOT.7` m2 coordinates.

## 26.4-SNAPSHOT.7

### This line

- Fix: the Meito card cost calculation passed a null player when the Misaki sign was not equipped, which crashed with a null pointer inside the curios inventory lookup; the charge-refund path now also uses `effectiveCost`, so an equipped sign settles at 3 points.
- Add: the forge 1.20.1 line gains the A.L. sign (`al_sign`, epic) — active Mercy of the Strong gives 1-3 cards to a chosen player for 2 Star Coins per card; passive Win-Win grants both sides 1 Starlight whenever cards are handed over, and after using the active skill both sides pay 5 fewer Star Coins for chips (floor 5) plus one refresh; every 4 Starlight grants +1 ATK and +1 DEF. The card picker now accepts 1-3 cards on this line too.
- Add: dice-battle participants (mobs registered through `DiceCombatParticipants`, e.g. Touhou Little Maid) now receive chip and combat-card bonuses on the same footing as players — the attacker side runs the dice-battle attack modifiers plus attack-card points and spends attack-card durability once per hit, while the defender side rolls defense cards. Player-only account/inventory bonuses (star-coin hammer, seven curses, Teru snapshot, healing points) are skipped for registered mobs, and the unregistered path is unchanged value for value. Both neoforge 1.21.1 and forge 1.20.1 land together.
- Add: the dice-battle participant pipeline (G6) now also covers the three P1 lines — `neoforge-26.1.2`, `fabric-1.20.1` and `fabric-1.21.1`. Registered participants use the same attack-modifier and combat-card path on the attacker side and roll defense cards on the defender side; player-only bonuses are skipped and the unregistered path is unchanged value for value.
- Fix: registered participants (maids etc.) could not obtain chip slots under Curios 5.x — the first combat hit now provisions the slots in place so the chip channel is reachable in real play; the unregistered path is unchanged.
- Fix: three upstream gaps for player-like entities (registered via `PlayerLikeTargets`) in the shop and sign actives — (1) shop offers were never seeded for them, so they always got `NO_OFFER` (`ChipShopOpener#openFor` and `ChipShopService#prepareOffers` added; the roller now accepts any `LivingEntity`); (2) sign actives always failed for non-players (`AlanaSignItem` now implements `activateForEntity` with the Iron Maiden immunity only; other signs remain player-only); (3) unequipping a die did not shrink the chip bar, and a failed purchase still charged the wallet and advanced the purchase counter (the bar now shrinks defensively to the remaining slots; refunds go through `PlayerLikeWallet#deposit` and the counter is not advanced). Same batch for neoforge 1.21.1 and forge 1.20.1.

- **Fabric prerequisite consolidation**: both `fabric-1.21.1` and `fabric-1.20.1` dropped the Puzzles Lib and Forge Config API Port dependencies. The 13 (1.21.1) / 12 (1.20.1) event bridges are now provided by StarEngine's `api/event` callbacks and registered only by `StarengineBridges`; library pins are `26.4-SNAPSHOT.8` (1.21.1) and `26.4-SNAPSHOT.10` (1.20.1). All 13/12 chains were verified in-game (1.21.1 13/13; 1.20.1 12/12; the inherited `removeAllEffects` behaviour was kept as-is by decision). `MODLIST` no longer requires the removed mods.

## 26.4-SNAPSHOT.6

> The dev line absorbs mainline `1.5.0` + `1.5.0-hotfix` (40 commits) and bumps its own version so the merged build is distinguishable. The dev pin set is unchanged: all four lines stay on `26.4-SNAPSHOT.6+<line>`, StarEngine stays pinned to `26.4-SNAPSHOT.1`.

### Merged from mainline

- **Reverse sync (40 commits)**: everything up to tag `1.5.0` (`6fe38138`) plus the 4 follow-up commits up to `9adfd9f3` (`1.5.0-hotfix`), merged with `--no-ff`. The four-tree check reports `extra = 0` / `suspicious = 0`; the 91 files the merge no longer carries are all legitimate upstream deletions under each line's `src/generated` tree. Two release-note files (`release/1.5.0-hotfix/`) that the first merge pass dropped were restored byte-identically.
- **Fabric 1.20.1 chip recipe gating**: the 67 chip recipes and their 67 advancements are now gated by `fabric:load_conditions` through `ChipRecipesEnabledCondition`, registered in `onInitialize` (before any datapack load), so the `enable_chip_recipes` switch actually takes effect after a restart.
- **Entity sets on the two P1 lines**: this line's animated entity `astral_dice:sykestentacle` now coexists with upstream `astral_dice:barricade` / `astral_dice:repulsion`. Entity types, attribute registration, renderers and the mod entry point were resolved by hand on NeoForge 26.1.2 and Fabric 1.20.1; a duplicated `registerEntityRenderers` method on 26.1.2 (a real merge defect) was folded into one.
- **Docs and rules**: upstream rule updates carried over (`docs/agent/AGENTS-dsh.md` gains the release-timing red lines), together with the `release/1.5.0-hotfix/` player changelogs and the 1.5.0 release documentation set.

### This line

- `mod_version` bumped `26.4-SNAPSHOT.5` to `26.4-SNAPSHOT.6` on all four lines, so a merged dev build is distinguishable from earlier dev builds.
- Version discipline held through the merge: no line accepts the upstream `1.5.0` / `1.5.0-hotfix` numbers, and StarEngine remains pinned to `26.4-SNAPSHOT.1` with declaration range `[26.4-SNAPSHOT.1,27.0.0)` (Fabric: `>=26.4-SNAPSHOT.1 <27.0.0`).
- StarEngine stays an **external prerequisite** on every line: no `jarJar(...)` and no `include` embed directive remains in the four `build.gradle` files, and no built jar carries a `starengine` entry or a `META-INF/jarjar` directory.
- Gates after the merge: `tools/check_lang_sync.py` reports `[OK]` on all four lines, `tools/check_changelog_parity.py` reports `CHANGELOG_PARITY: OK`, and all four lines build `BUILD SUCCESSFUL` with jars `astral_dice-26.4-SNAPSHOT.6+<line>.jar`.
- **Fabric 1.21.1 reaches P0 parity (10 fixes)**: an audit against `neoforge-1.21.1` found seven real gaps on the P1 Fabric line, all fixed here. (1) Star-plate chest coverage was 43 of the 56 tables the P0 line injects — the 13 missing ones are all `chests/trial_chambers/*` — and the golden star plate no longer dropped from ominous vaults; both are now injected the same way P0 does, by nesting `astral_dice:chests/golden_star_plate` into `chests/trial_chambers/reward_ominous` (the sub-table carries its own 1:19 roll, so the Java side does not roll twice). (2) Spell-damage bonus used to be settled as a second, nested `true_damage` hit, which produced two damage instances, two death dispatches and two sound tiers per hit; the bonus is now folded into the same event with pre-armor compensation, exactly as P0 does. (3) The Bonnie sign could mint star coins: it lacked the "already undercover" gate, paid out on the pre-application mark level, bypassed the wallet funnel, and had no sign-cooling record or death dedupe. (4) `MobEffectEvent.Applicable` was never dispatched on this line, so HARMFUL immunity and the barricade / repulsion dosing block were silent no-ops; they are now bridged from Puzzles `MobEffectEvents.AFFECTS` (the `canBeAffected` head) with no extra mixin. (5) The Lulu sign's hurt cooldown was 20 ticks instead of 300. (6) The magic quiver recorded the first card of a cycle instead of the card actually used. (7) The repulsion field claimed "this line has no sign system" and never followed sign removal. (8) The fold used to happen straight inside `LivingDamageEvent`, while the victim-side multiplier is applied earlier, in `LivingHurtEvent` (HIGH), so the bonus missed that multiplier; the target now matches P0's real order - P0 multiplies inside `LivingDamageEvent.Pre` (after armor and magic, before absorption), so the fold solves "(post-armor base + bonus) x multiplier" and inverts the armor step, falling back to a (victim, source) snapshot when a nested hurt overwrites the single slot. (9) The Ren Shield clamp ran before the fold, so a raised amount could leak past it and cost red hearts; the fold is now re-clamped against the remaining shield (the other clamp stays at the dice-battle settlement exit). (10) Spell damage from third-party mods whose `directEntity` is the player fell into dice-battle settlement, whose overwrite wiped the folded bonus; the entry point and `isDiceBattleSettledDamage` now restore the P0 spell-damage exclusion. Gate: `:fabric-1.21.1:compileJava --rerun-tasks` reports `BUILD SUCCESSFUL`; in-game smoke testing passed (BOOT-READY plus 7 regression cases all PASS, with extra targeted assertions for effect immunity, the 56 chest tables, ominous-vault sub-table output, and sign-bound repulsion teardown).
- The Extra Battery chip (`astral_dice:extra_battery_chip`) had no tooltip description line on either Fabric line: neither `ExtraBatteryChipItem` nor `BaseChipItem` overrides `appendHoverText`, so the description can only come from `event/ModTooltipHandler`, and that branch existed only on the three neo/forge lines (the `tooltip.astral_dice.chip.extra_battery` key was always present). This batch adds the branch to both `fabric-1.21.1` and `fabric-1.20.1` in the P0 shape and confirms in-game that the cooldown -50% line renders on each line.
- The Ren Shield was entirely inert on `fabric-1.21.1`: 1.21.1 clamps `setAbsorptionAmount` to `generic.max_absorption` (base value 0), but this line's `RenShieldEffect` copied the 1.20.1 implementation and carried no `+10.0` `MAX_ABSORPTION` modifier (the P0 line has it), so absorption was always clamped to 0 and the effect was wiped on the next tick for reading "absorption <= baseline". The modifier is now restored in the P0 shape (the vanilla 1.21.1 signature is `(Holder<Attribute>, ResourceLocation, double, Operation)`); in-game readings: `max_absorption=10` and absorption 10 right after granting; a marked spell hit of `5+3` consumes 6.4 (8 x resistance 0.8), while `18+3` is re-clamped onto the remaining 10 shield (8.0 after resistance, zero red hearts lost).

- **Fabric 1.21.1 leftover parity items**: an audit of the P1 Fabric line against `neoforge-1.21.1` closed six residual drifts. (1) The target selector never showed the `undercover` tag that P0 returns for a target already carrying `UNDERCOVER_INVESTIGATION`; the branch is now present (early return, no ActionBar). (2) `fabric.mod.json` recommended `jei >=19.70.0` while the line compiles and tests against `19.56.0.441`; the declaration is lowered to `>=19.56.0`, matching the 1.20.1 line's shape. (3) Three entry-point javadocs still called this line "Fabric 1.20.1" (the same copy-paste that produced the Ren Shield defect); all three are corrected. (4) Three `curios.modifiers.*` keys per language were dead on this line (it uses Trinkets, and the library jar never reads them); they are removed, keeping the three language files key-identical. (5) Party judgement was split between a 572-line local `astral_dice.combat.PartyRelations` (30 call sites) and the StarEngine copy (4 call sites) while every neo/forge line uses the library; all call sites now use the library and the local copy is deleted, so the boot diagnostic line becomes `AP_PARTY:` exactly like P0. (6) The Enigmatic Legacy+ half-link was cleaned up: the capture handler wrote `curse_original_amount` that nothing reads, and `dice_curse_ratio` had no writer at all; the dead attachment and its handler are gone and the card javadoc no longer advertises a feature this line does not port (that mod has no Fabric build). Gate: `:fabric-1.21.1:compileJava --rerun-tasks` reports `BUILD SUCCESSFUL`, and `tools/check_lang_sync.py --line fabric-1.21.1` reports `[OK]` with 1156 keys per language.

- **New epic sign: `al` (少主立牌)**: active "Mercy of the Strong" picks a player-like target, then opens the card chooser for **1–3 cards** (the chooser now accepts a variable lower bound; picking one card is enough) and hands them straight into the target's inventory, deducting them from the wearer, with cards that cannot fit dropped at the target; the wearer is paid 2 star coins per card. Passive "Win-Win" has two deliberately separate trigger faces: (A) *giving a card* - any path that goes through the single card funnel (`VitaminPillChipItem#giveCard`, so the active gift, "You Have I Have", and addon-registered creatures all count) grants 1 starlight to both sides, deduped per receiver within 20 ticks; (B) *using the active on a target* - both sides get 5 star coins off chip prices (floor 5, 6000 ticks) and one shop refresh. Every 4 starlight also grants +1 attack and +1 defence. Addon creatures can be registered as player-like targets through `target/PlayerLikeTargets` (players stay hard-true; unregistered creatures are still rejected by the selector); starlight, the discount and the pending target are hosted on `LivingEntity`, while star coins remain player-account only. Wired end to end: `ModItems.AL_SIGN`, datagen recipe `B/X/B`,`K/C/K`,`X/D/X` plus its model and advancement, texture copied byte-for-byte from `images/少主立牌.png`, `signs` and curios `stand` tags, three-language strings, Patchouli entry, and a `lines` field in the naming table so the gate only checks the lines that actually ship this sign. Gates: `:neoforge-1.21.1:compileJava` and `:neoforge-1.21.1:runData` report `BUILD SUCCESSFUL`, `check_lang_sync.py --line neoforge-1.21.1` reports `[OK]` with 1169 keys per language, `verify_sign_display_names.py` reports `GATE: PASS` (34 entries).

## 26.4-SNAPSHOT.4

> The dev line adds a hard GeckoLib prerequisite and the animated entity `astral_dice:sykestentacle`, and re-exports the geometry from the bbmodel; the version number follows the bump-per-commit rule. The P1 lines are **shelved** for this batch (see below).

### Engineering notes

- Prerequisite: GeckoLib becomes a **hard** prerequisite (per-line `build.gradle` plus metadata range; the Modrinth **version id** must be used, a plain version number resolves to the wrong platform variant): neo 1.21.1 `Grwn5rUB` (4.9.3) / `[4.9,5)`, forge 1.20.1 `aC5KMoNg` (4.8.4) / `[4.8,5)`, fabric 1.20.1 `SD2lOScS` (4.8.4) / `>=4.8.4`, 26.1.2 `xfVfPcoC` (5.5.2) / `[5,6)`. It is not embedded via JarJar; players supply it.
- Entity: `astral_dice:sykestentacle` (no spawn egg, no natural spawning). The `idle` controller loops `animation.tentacleidle` (4.11 s); the `action` controller uses `triggerableAnim("attack", …thenPlay("animation.tentacleattack"))` (2.46 s), fired **once when a hit lands** (`super.hurt` returns true) and falling back to `idle` when it ends.
- Geometry re-export (2026-10-29 user decision A): `models/sykestentacle/models/main.geo.json` was re-exported from `models/sykestentacle/sykestentacle.bbmodel` via Blockbench MCP. The **only** difference from the old file is a new empty parent bone `bone` (`parent: root`, `pivot [0,0,0]`, no cubes; `bone2` now hangs under it); the 21 shared bones are value-for-value identical. The old geometry lacked that bone, so the `bone` track in the new `animation.tentacleattack` was **silently dropped** by GeckoLib (no error, just a missing motion segment).
- Animations are not rewritten: the recompiled output differs from the 21:02 export by 0 for `tentacleidle` and at most |delta| = 1e-5 for `tentacleattack` (the export keeps six significant digits), so the animation source stays at the 21:02 version.
- Assets: all four lines carry `geo/sykestentacle.geo.json` (51417 B) and `animations/sykestentacle.animation.json` (93726 B), CRLF with zero bare LF and no BOM; the CRLF-normalized sha256 matches the `models/` source (geo `9c7ceed1b811d089…`, anim `e26c5ec3c5a30811…`), and the texture is byte-identical (5647 B). New invariant: `animated bone names are a subset of geometry bone names` (idle 21 / attack 22 against 22 geometry bones, empty difference).
- Verification (P0 lines only): `:neoforge-1.21.1:jar :forge-1.20.1:jar` BUILD SUCCESSFUL (11 tasks); both jars contain `SykeTentacleEntity` / `SykeTentacleModel` / `SykeTentacleRenderer` plus the three assets, and `mods.toml` declares `modId="geckolib"`; `scripts/verify/verify_resource_integrity.py` is **PASS** for 1.21.1 and 1.20.1; `tools/check_lang_sync.py` exits **0** (1067 keys per language on both P0 lines).
- **P1 lines shelved (2026-10-29 user decision)**: only the P0 lines (`neoforge-1.21.1` + `forge-1.20.1`) are completed in this batch. `neoforge-26.1.2` and `fabric-1.20.1` have the code and assets on disk but are **not built and not verified**; they will be picked up after upstream fully ports 1.5.0 into those lines and merges dev (porting map: `docs/compat-1.5.0-porting.md`). **Until that port lands, missing features on those two lines are known differences, not bugs.**
- Outstanding: no in-game verification (red line: never launch by default); the geo/anim X-mirror orientation still has a static-only verdict (the re-export proves it is not export staleness - see `docs/features/sykestentacle-animation-spec.md` sections 4 and 6.4); the root `build/libs` was not refreshed (only `:jar` ran, not `pushToRootBuild`).
- Version numbers: all four lines use `mod_version=26.4-SNAPSHOT.4+<platform>`; `starengine_version` stays `26.4-SNAPSHOT.1` (no library change, so the CI library ref is untouched).
## 26.4-SNAPSHOT.3

> The dev line adds the mob-side dice battle participant API and the special-dice ability registry (2026-10-28); the version number follows the bump-per-commit rule.

### Engineering notes

- Mob-side dice battles accept explicit registrations only: `DiceCombatParticipants.registerExtraAttacker(String owner, Predicate<LivingEntity>)` is the single entry point, and with nothing registered `isParticipant` is always false, so mob-vs-player and mob-vs-mob hits resolve exactly as before (no config file, data pack, tag, command or auto-discovery path exists).
- `resolveMobMeleeAttack` is generalized from `Player` to `LivingEntity` targets: a registered participant that attacks any living entity enters the dice battle (attack = `TargetBattleStats.baseAttack` + enchantment bonus + its own die; defense = the original player formula for players, `TargetBattleStats.baseDefense` + its own die otherwise), and `opposed` holds when either side carries a die.
- Special dice can be registered for non-player holders: `DiceCombatAbilities.register(Predicate<ItemStack>, DiceRollAbility)` hands the ability a `RollContext` (holder, die, opponent, attackerSide, sides, defaultRoll); the `weird_dice` / `crimson_dice` weighting is built in, and an ability that throws or returns a value outside `1..sides` falls back to a plain d6.
- Dice lookup on both sides is unified on `CurioSlotUtil.findFirstCurioMatching(LivingEntity, Predicate<ItemStack>)`; a participant that triggers the battle also receives the dice blessing on itself (2026-10-28 user decision), with the player-side conditions and parameters unchanged.
- Verification: dev test bench on `1.21.1` - `TLMDICE-PARTICIPANT-1.21.1` 58/58 PASS and `TLMDICE-ABILITY-1.21.1` 26/26 PASS; `compileJava` is green on all four lines.
- Version numbers: all four lines use `mod_version=26.4-SNAPSHOT.3+<platform>`; `starengine_version` stays `26.4-SNAPSHOT.1` (no library change in this batch).

## 26.4-SNAPSHOT.2

> The dev line picks up the `1.5.0-rc.5` content of the release line `multi-main` (reverse sync on 2026-10-28, 38 commits); the version number follows the bump-per-commit rule.

### Engineering notes

- Content sync: all 38 commits on `multi-main` since `cce71efb` (the rc.4 baseline) are merged - handbook chip entries switched to how-to-obtain notes (replacing dangling recipe pages that are not loaded by default), the chip-acquisition gate now treats `stale_page` / `no_note` as fatal and runs in CI, the historical melee / spell-damage / dice fixes, plus handover docs and release notes.
- Version numbers: all four lines use `mod_version=26.4-SNAPSHOT.2+<platform>`; `starengine_version` stays `26.4-SNAPSHOT.1` (the library `next` branch is unchanged at `b78fe10`), and fabric keeps `starengine_version_range=>=26.4-SNAPSHOT.1`.
- Five conflicts: the four `gradle.properties` keep the dev version numbers; `docs/agent/AGENTS-dsh.md` takes the release-line 62nd-batch row, corrected to `L3047–L4244` (`AGENTS-full.md` is 4,244 lines after the merge).
- Nothing deleted: `multi-main` deleted 0 files since `cce71efb`; the tree-set check gives `extra` = 0 and `lost` = 1 (the release line renamed `handover-1.5.0-rc.1-main.md` to `handover-1.5.0-main.md`, as expected).
## 26.4-SNAPSHOT.1

> From this version the dev line uses `<year>.<quarter>-SNAPSHOT.<n>` (2026-10-26 user decision; this build `26.4-SNAPSHOT.1`).
> The content is the release line `multi-main` (`1.5.0-rc.4`) moved forward wholesale - the feature set equals that version.

### Engineering notes

- Code baseline: this worktree (`multi-dev-next`) is fast-forwarded to `multi-main` `cce71efb`; all four subproject sources, resources and test assets match the release line. Before the migration `multi-main...multi-dev-next` = 150 / 0 (the dev line had zero unique commits, nothing lost).
- Version numbers: all four lines use `mod_version=26.4-SNAPSHOT.1+<platform>` and `starengine_version=26.4-SNAPSHOT.1` (fabric also `starengine_version_range=>=26.4-SNAPSHOT.1`); the `starengine` `next` branch ships `lib_version=26.4-SNAPSHOT.1` in the same batch (library Java sources identical to `1.1.0`).
- Loader gate: the starengine `versionRange` upper bound in both P0 `mods.toml` files moves `2.0.0` -> `27.0.0` (under the new scheme the leading digit is the year, so only a breaking change bumps it).
- CI: the library checkout `ref` in `.github/workflows/build.yml` is pinned to library `next` commit `b78fe10` (the `next` branch must be pushed first, otherwise that step fails).

## 1.5.0-hotfix (2026-11-02)

### Bug Fixes

- **Fixed: the `enable_chip_recipes` switch on Fabric 1.20.1 had no effect** — the switch was read by the code,
  but the chip recipes carried no condition block at all, so all 67 chip recipes were always registered no
  matter how the option was set; the chip recipes are now gated by Fabric official resource condition
  (`fabric:load_conditions`), with their 67 matching advancements gated the same way, and the option takes
  effect after a restart.

### Player-facing changes

- **The Fabric 1.20.1 build is now versioned `1.5.0-hotfix`** — only this line moves to a hotfix number; the
  other three lines (NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2) stay at `1.5.0`. The interop version is
  still `1.5`, so it can still play together with the three 1.5.0 lines.

## 1.5.0 (2026-11-02)

### New Content

- **Two new Bizarre-quality signs: "KAngel Sign" and "Ame Sign"** (both crafted at the Amethyst Dice + Golden Star Plate x2 tier):
  - **KAngel Sign**: active "Network Angel" instantly grants (1 + fans) Star Coins (up to 10; at 3+ fans also fully heals you, at 9+ fans every friendly player gains 3 Star Coins — your whole team when teamed, or players within 64 blocks otherwise); passive "Little Angel's Greeting" marks targets you attack or that attack you as "Fans" (permanent), and Fans deal -1 damage when attacking you; note "One Body, One Soul": while a teammate wears the Ame Sign, this passive also applies to her (her fan-making feeds your count). Fan count caps at 10, persists through death, and resets when the sign is unequipped.
  - **Ame Sign**: active "Emotional Overdose" instantly heals Love stacks x2 HP and grants +20% movement speed for 1:00; when it expires, lose 4 Love stacks and the Love cap increases by 1 (up to 32); passive "Unbearable Love": base 6 Defense, +1 Love stack per hostile hit taken (at most 1 per 30s, starting at 2 stacks when equipped, initial cap 4); each Love stack grants +1 attack and -1 defense (floored at 0), and each stack beyond 4 grants +1 max health; note "One Body, One Soul": while a teammate wears the KAngel Sign, she gains 6 base Defense, and whenever she takes damage every Ame wearer on the team gains +1 Love. Love persists through death and resets when the sign is unequipped.
- **New "Chip Trader" villager profession**: the Chip Shop is now a **job site** that villagers can claim to become Chip Traders, selling chips (quality tied to level: L1 rare / L2 rare+epic / L3 epic / L4 epic+legendary / L5 legendary, weights 6/3/2), with an "1 Emerald → 1 Star Coin" exchange unlocked at Journeyman (auto-hidden when the Emerald Dice is equipped) — same mechanics as the Card Trader.
- **New effect card "Barricade"** (Rare; icon reuses the same-named image): right-click the face of a block you are looking at to place a barricade (follows vanilla placement rules, up to 4.5 blocks (vanilla block reach); when the spot is invalid the use fails and **nothing is consumed**). A barricade is a **visible entity plus an invisible collision block**: it has 30 durability and loses exactly 1 point per creature hit (the damage value is ignored, and players can also break it); its 1.5-block-tall collision box blocks players and mobs like a fence (mobs walk up to it, are stopped at the face, and attack it; arrows and bolts are caught at the block and cost the same 1 point, and explosions cannot push it away); every 4 ticks the server moves the aggro of non-elite, non-boss hostile mobs within a 6-block sphere onto the barricade so they attack it (the elite / boss test reuses the mod-wide definition). When its durability runs out, when players finish it off, when it is killed with `/kill`, or when it is cleared by `/astralparty killbarricade`, nearby aggro is released, the collision block is removed, a wood-break sound and a few crit particles play, and the entity is removed within the same tick (**no mob-style death animation**, matching boats and armor stands), and it **drops no items and grants no experience**. The visible part is built from the "Barricade - Converted.bbmodel" geometry and texture. It is registered in the random effect-card pool, the `effect_cards` tag, the creative tab and the bounty reward pool (RARE), and has a new entry at the end of the Patchouli "Effect Cards" chapter. (P0 lines: neoforge-1.21.1 + forge-1.20.1)
- **New exclusive effect card "Reinforced Repulsion"** (Bizarre; exclusive: usable only by its owner; icon reuses the same-named image; belongs to the Brute Force and Supernatural sign that will be added later): right-click the face of a block you are looking at to place it (follows vanilla placement rules, up to 4.5 blocks (vanilla block reach); when the spot is invalid the use fails and **nothing is consumed**). A Reinforced Repulsion is an **entity with no collision block** (50 durability; it still has a hitbox, but mob and environmental damage do nothing to it, and **player attacks no longer damage it** — instead **5 melee hits from its placer send it back as an item** (see the item entry below; hits from anyone else are rejected outright and only show a "this does not belong to you" hint, projectile hits do not count, and its durability is only spent by attached targets); no block collision, not pushed by explosions / pistons / water): every second the server pulls the hostile mobs that currently have an aggro target and the enraged neutral mobs within a 12-block sphere into its attached set (hostiles with no aggro target — such as an unprovoked Enderman — and player pets are never attached) and keeps applying Slowness (0:10) and Weakness (0:10); every tick it clamps attached targets along the 3D direction (anything beyond 12 blocks is snapped back to 11.5 blocks with its velocity cleared, falling back to a horizontal clamp when the landing spot is blocked, so **they cannot escape the aura**), while once per second targets inside are gently pulled toward it; it **never draws aggro** (no target is ever rewritten). Every 10 seconds it loses durability equal to the number of currently attached targets (at most 5 at a time), when its durability runs out, or when it is cleared by `/kill` (the entity overrides `kill()` and routes it straight to the shatter path) or `/astralparty killrepulsion`, it plays shatter particles (crit + poof) and a glass break sound and disappears **within the same tick** — no mob-style fall-over / red-flash death animation, matching boats and armor stands. The visible part is built from the "Reinforced Repulsion - Converted.bbmodel" geometry and texture. Exclusive-card rules: **not in the random pool, no recipe, not in the bounty pool** (registered in the `is_exclusive` tag, `RandomCardHandler` and `ExclusiveCardUtil`; shops and villager trades exclude it automatically); it is in the creative tab, the `effect_cards` tag and a new Patchouli entry at the end of the Effect Cards chapter (sortnum 18). Attachment rules updated: only hostiles that currently have an aggro target and enraged neutral mobs are attached (hostiles with no target and player pets are excluded); enraged neutral mobs are released as soon as they calm down, and hostiles that lose their aggro target are released at once (they are no longer pulled or charged durability); attached Creepers cannot detonate (fuse suppressed, explosion cancelled). (P0 lines: neoforge-1.21.1 + forge-1.20.1)
- **New item form "Reinforced Repulsion"** (Bizarre; exclusive: only its owner can place it; max stack 1; the durability bar shows its linked health, and like vanilla tools it only appears once damaged): when its placer lands the 5th melee hit on a placed field, the field is **recovered as an item instead of a card** — the drop carries its **durability (= linked health, 50 max), the ticks it has already been alive (remaining lifetime, 20:00 max) and the charge it has already granted (0–5)**. Placing it again restores exactly that state (health, remaining lifetime, granted charge) through the same rules the effect card uses — right-click the face of a block you are looking at, up to 4.5 blocks (vanilla block reach), one field per block position; card and item share **one** placement resolver, so they can never disagree. Placement messages / sounds / ownership binding match the card (the owner is preserved across recovery: someone who is not the owner can neither place it nor hit it back into an item — their hits are rejected and only get the "this does not belong to you" hint; creative mode does not consume it). While placed, the item-form body behaves exactly like the card-placed one (same 12-block aura, same 50 durability, same 20:00 lifetime, same "no aggro" rule); hovering the item shows its three stored values. **Not** listed in the creative tab or in JEI (the item model is still generated; see the “Reinforced Repulsion item hidden from the creative tab and JEI” entry below), and the effect card's tooltip / Patchouli entry were updated to state that players can recover it instead of destroying it. (P0 lines: neoforge-1.21.1 + forge-1.20.1)

- **Two new `/astralparty` cleanup subcommands**: `/astralparty killbarricade [<radius>|all]` and `/astralparty killrepulsion [<radius>|all]` (permission level 2; radius defaults to 64 blocks, `all` clears the whole current dimension). They exist for leftovers that cannot be reached by entity id or by `/kill`: a barricade goes through the normal teardown path (aggro released + invisible collision block removed), and a repulsion field also releases the control / gravity state of everything it was holding. Every run writes one `AFTERM|type=…|killed=…|mode=…|radius=…|dim=…|x=…|y=…|z=…` machine line to `latest.log`.

- **The Slime Sign's passive "Cell Division" now triggers at most once every 15 seconds** (previously once per 20 ticks / 1 s after a hit): a hostile hit still grants +1 Healing layer and reduces the active skill cooldown by 10 seconds; only the interval changes from 20 to 300 ticks. The tooltip and the Patchouli entry now state "once every 15 seconds". (P0 lines: neoforge-1.21.1 + forge-1.20.1)

- **The Nardis Sign's temporary cards now carry the recipient's UUID** (2026-10-27 ruling): every temporary card records its recipient when it is handed out and becomes an "owned" card — (1) only that recipient may **hold or use** it: a temporary card obtained by anyone else through a third-party storage (AE2, etc.) or any other route is **destroyed the moment it is picked up** (1.21.1 clears it right after the pickup event; 1.20.1 truncates the item entity before it can enter the inventory), even if that player is under Nardis Privilege themselves, Nardis included; (2) once the recipient **loses Nardis Privilege** (effect expiring, death, or unequipping the Nardis Sign), even their own temporary cards are purged (the pre-existing "no privilege ⇒ purge everything" rule is unchanged); (3) temporary cards already installed into the dice card slots keep their owner as well: the applied-stone record carries the UUID (installing destroys the item stack, so the UUID on the item would otherwise be lost), which closes the "trade the dice away, then unequip" laundering path, and any card in the dice that is not owned by the player is swept every 20 ticks; (4) temporary cards in old saves that have no recorded owner are treated as unowned and purged (a temporary card only lives 3:00, so clearing it beats leaving a laundering window). (P0 both lines: neoforge-1.21.1 + forge-1.20.1)

- **Reinforced Repulsion now depends on the LingLing Sign** (2026-10-27 ruling): the card and the item are bound to the sign — only a player who has the LingLing Sign sitting in its curio slot can hold and use them. ① A player without the sign who obtains the **card** sees it turn into a **Barricade** immediately; ② unequipping the sign while holding the card turns the card back into a Barricade right away and **destroys the Reinforced Repulsion item** carried in the inventory; ③ an already **placed** field shatters the moment the sign leaves its owner (fields also re-check every 10 ticks, so an offline owner or a sign removed by a command still destroys it); ④ cards and items stored in the inventory, in a chest or in another mod's storage (e.g. AE2) are **never destroyed**, but the item records its **owner UUID and name** — anyone else who obtains it can neither place nor use it (the card likewise becomes a Barricade for a player without the sign); ⑤ the item tooltip gains an "Owner: <name>" line naming the only player who can place it. Losing the sign on death does not count as a deliberate unequip and triggers nothing. (P0 lines: neoforge-1.21.1 + forge-1.20.1)

#### Platform & Compatibility

- **New Fabric 1.20.1 build**: the mod now ships for **four platform lines with full feature parity** —
  **NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2 / Fabric 1.20.1**. The Fabric build requires
  **Fabric API** and **Puzzles Lib** (which brings **Forge Config API Port** as its own dependency);
  accessories use **Trinkets** (with optional **Accessories** support — used when present, ignored otherwise);
  combat stat bars, damage numbers, signs / chips / cards / dice all behave exactly as on the other three lines.

- **Jade armor readout added to the Fabric build**: with Jade installed, the **armor icon and value** in the
  player info overlay now show this mod's **Defense** as well (using this mod's **full / half / empty** shield
  icons, same shapes as vanilla), matching the other three lines; mobs still show their vanilla armor value.
  **Without Jade nothing changes** (no extra dependency is required of players).

- **StarEngine is no longer bundled (all four lines)**: the `jarJar` embedding was removed from every release
  line, so none of the shipped jars contains `META-INF/jarjar/` any more; the NeoForge 26.1.2 `jarJar` block and
  the Fabric 1.20.1 Loom `include` were dropped as well. StarEngine (`starengine`, **1.1.0**) is now a
  **standalone prerequisite** that must be installed in `mods` at the same version this build was compiled
  against (`starengine-neoforge-1.21.1-1.1.0.jar` / `starengine-forge-1.20.1-1.1.0.jar` /
  `starengine-neoforge-26.1.2-1.1.0.jar` / `starengine-fabric-1.20.1-1.1.0.jar`, CurseForge project 1755415);
  a missing or out-of-range library fails startup with "Missing or unsupported mandatory dependencies".
  The compile-time and dev-run dependencies are unchanged (`implementation` / `modImplementation`), and
  `mods.toml` / `fabric.mod.json` still declare `starengine` as a required dependency
  (`versionRange="[1.1.0,2.0.0)"` on the two NeoForge lines, `>=1.1.0 <2.0.0` on the Fabric line).

- **1.5.0 ships all four platform lines as a stable release at once**: the `neoforge_1.21.1` / `forge_1.20.1` / `neoforge_26.1.2` / `fabric_1.20.1` jars share one GitHub Release, tagged with the bare version `1.5.0` and published as a stable release (not a pre-release).

- **StarEngine is a plain external dependency on all four lines (build side)**: `jarJar` was removed from the
  NeoForge 26.1.2 build and the Loom `include` from the Fabric 1.20.1 build; both now only warn when the
  produced jar still contains `META-INF/jarjar/` (NeoForge) or `META-INF/jars/` (Fabric).
  `neoforge-26.1.2/build.gradle` gained `starengine_version` in its `generateModMetadata` `replaceProperties`,
  so `neoforge.mods.toml` renders `versionRange="[1.1.0,2.0.0)"`; the Fabric line tightened
  `starengine_version_range` in `gradle.properties` from `>=1.1.0` to `>=1.1.0 <2.0.0`. The Fabric build also
  warns when the target modpack has no standalone `starengine` jar. Verified jars:
  `astral_dice-1.5.0+neoforge_26.1.2.jar` (2,793,318 B, no `META-INF/jarjar/`) and
  `astral_dice-1.5.0+fabric_1.20.1.jar` (2,938,085 B, no `META-INF/jars/`).

#### Input & UI

- **Chip status-effect icons switched to borderless chip art**: the HUD icons of 11 chip effects used to reuse the chip item textures (which carry the inventory-slot border); they now use the borderless 32×32 art from `images/shop/unbord_chips/` (Cutter Lv1 / Cutter Sharp / Electric Sword / Railgun / Adrenaline Normal / Adrenaline High / Flashlight / Whetstone / Cursed Sword / Magic Tome / Revenge Halberd; both P0 lines). The mapping lives in `tools/chip_effect_icon_map.json`; the gate is `python tools/gen_chip_effect_icons.py --check`.
- **Chip shop three-color quality frames restored** (user ruling 2026-10-22): the 28x28 quality outline rings under each chip cell (`chipshop_quality_1/2/3` = rare blue / epic purple / legendary gold) had been removed together with the "borderless status icons" pass and are drawn again — the screen reads the server-synced quality code first, falls back to computing it from the item's rarity when the code has not arrived (0), and skips drawing when the tier is "none"; the 24x24 borderless icon is still inset by 2 px inside the ring (both P0 lines). Gate `scripts/verify/verify_chip_shop_ui.py` G2b flipped from a reverse ("must not draw") to a forward ("must draw") assertion, with mutations M38/M39 inverted accordingly.
- **Railgun "ready" effect indicator removed** (user ruling 2026-10-22): the Railgun chip no longer shows a "ready" icon in the effect row at charge ≥ 6 (Attack +5 active); the effect itself is gone (registration, all three `lang` keys, `railgun_ready.png`, and the `tools/chip_effect_icon_map.json` entry), so the chip "active" indicators drop from 6 to 5 (both P0 lines).
- **Whetstone / Airbag now show a "cooling down" countdown indicator** (user ruling 2026-10-22): once a Whetstone (a single hit may take you down to at most 1 HP) or Airbag (fatal damage negated) life-saver actually fires it enters a 1:00 cooldown, and the effect row then shows an indicator with the **same name** (Whetstone / Airbag) whose **duration equals the remaining cooldown** — no clock-watching; the number reaching zero means it can trigger again. New effects = `whetstone_guard_cd` / `airbag_guard_cd` (`ChipReadyEffect`, tints 0xCFD8DC / 0xFFB74D, reusing each chip's borderless art); `event/PlayerTickEvents#updateChipCooldownIndicators` syncs it every tick against the cooldown end tick stored on the player (re-applied only when the drift exceeds 40 ticks, so no per-tick packets) and cleans itself up when the chip is unequipped, the cooldown ends, or after death/relog. It coexists with the existing ∞ "bonus active" indicators; the ticking number is what tells them apart (both P0 lines).

- **New combat stat bars: Defense and Attack Power** (user request 2026-09-26): the vanilla **armor bar row** now
  shows this mod's **Defense** bar instead (the vanilla armor bar is no longer drawn, and Overloaded Armor Bar's
  armor bar is hidden as well so the two never stack on one row), while the **Attack Power** bar is pinned directly
  **above the hunger bar** so extra info rows added by other mods cannot push it away. Both read Defense / Attack
  Power straight from the damage-resolution path and **no longer show the vanilla armor value**. A row holds up to
  10 icons of 2 points each (10 icons = 20 points) using a **full** and a **half** icon: every full 2 points draws
  one full icon, and a remaining single point draws one **half** icon (a half icon takes the left half of the full
  icon and the right half of the empty one, matching vanilla's "half armor" shape); slots beyond the current value
  stay **transparent** (no hollow icons); values **above 20 points**
  fall back to **one full icon plus a number**. Both bars are **always shown** whenever the value exists (Defense
  bottoms out at 2, Attack Power at 1) and hide together with the rest of the HUD on **F1**. The Attack Power bar
  yields the right-hand row while riding so it never covers the vehicle health bar. **The Attack Power bar does not
  include the player's held weapons** (neither main hand nor off hand; combat resolution keeps the original
  weapon-inclusive value, so the two never interfere) - user instruction 2026-09-26.

- **Jade's armor readout now shows this mod's Defense** (user request 2026-09-26): with Jade installed, the **armor
  icon and value** in the entity info overlay show this mod's **Defense** instead (full / half / empty icons
  matching the vanilla shapes; mobs keep their vanilla armor value - only players use this mod's numbers).

- **Shop blocks now show a Jade cooldown countdown** (user request 2026-10-17): with Jade installed, looking at the
  **Card Shop** appends a "Restock in M:SS" line to the overlay, while the **Chip Shop / Lottery Box** append
  "Available in M:SS". The line is shown **only while cooling down** (remaining > 0) and disappears once the
  cooldown ends; seconds are rounded up and the time value is blue. **Without Jade nothing changes** (no extra
  dependency is required).

- **New shared "card choice screen" component** (2026-10-17): a server-side menu plus a client screen where the
  caller picks the slot count (1 or 3) and the allowed card type (combat / effect / any). Players double-click or
  drag cards from their inventory into the card slots, and the **confirm button appears only once every slot is
  filled**. On confirm the server authoritatively validates and consumes the chosen cards (one per slot) and hands
  the result back to the caller; pressing **Esc** or closing the screen **consumes nothing and applies nothing**.
  **This batch ships the component and its integration API only - no skill is wired to it yet.**

#### Sound Effects

- **Five new custom sound effects, one rewritten** (2026-10-04): the four damage effect cards now use
  **dedicated cast / hit sounds** — cast sound `damage_effect_card_cast` (shared by all four, source
  `effect_card_use1.wav`), hit sounds `monster_laser_hit` (Monster Laser, `laser.wav`),
  `monster_brick_hit` (Monster Brick, `brick_hit.wav`), `orbital_strike_hit` (Orbital Strike, `laser_big.wav`)
  and `directional_blast_hit` (Directional Blast, `blast.wav`); plus a **rewritten** `damage_effect_card_hit`
  (shared by Living Page hits below **&lt; 8** damage and Suit Card - Misfortune hits).

- **Iron Elden Ring pixel particle library imported** (2026-10-08): **179 hand-drawn 32x32 particle sprites** by
  **shuimo0413** ([Iron-Elden-Ring-Particle-library](https://github.com/shuimo0413/Iron-Elden-Ring-Particle-library),
  MIT license) now ship with **all four platform lines** and are exposed as the new particle type
  **`astral_dice:particle_library`** (options `variant` / `scale` / `rgb`), so commands, datapacks and this mod's own
  effects can use them (1.21.1 / 26.1.2: `/particle astral_dice:particle_library{variant:12,scale:1.5,rgb:16755200}`;
  1.20.1 positional: `/particle astral_dice:particle_library 12 1.5 16755200`). The attribution lives in the README and
  the full MIT text in `docs/third-party/`.

- **Electric Glove hits now spawn electric sparks and play a shock sound** (user ruling 2026-10-22;
  **landed on both P0 lines**): every target that *actually* takes the shock damage gets a burst of
  **electric sparks** at its **torso** (midpoint of its bounding-box height) — all sprites are reused from the
  bundled pixel particle library (`astral_dice:particle_library`), no new textures: `comet_azur_filament`
  (jagged blue current, the arcs) ×2, `glintstone_spark` (bright cyan spark core, the main sparks) ×7 and
  `frost_spark` (tiny cross flares, the crackle) ×4, all tinted electric cyan-white (`rgb=0x9BE8FF` /
  `0xE8FBFF`) so they share one colour scheme without washing out. The shock also plays **one** sound at the
  centre: vanilla `lightning_bolt_impact` (the crack of a strike, **without** the thunder tail) at
  **volume 0.5 / pitch 1.5**, which reads as an electric zap rather than a lightning bolt. The sound plays
  **once per shock**, not once per victim, so a 3-block radius hitting several targets does not stack into a
  roar; targets that take no damage get no sparks.

- **Card shop purchase now plays the wallet sound** (user ruling 2026-10-22): a **successful** card purchase in `CardShopMenu#handleBuy` plays `wallet_deposit` (the same sound already used by the lottery-box purchase and by successful star-coin transfers), once, at the tail of the success path only — no rejection branch (insufficient balance / already owned / inventory full) makes any sound (both P0 lines).

<!-- 新内容在此登记 -->

#### Items, Chips & Trading

- **New block: Card Shop** (2026-10-08; recipe and stocking updated in later versions): craft it in a 3×3 grid from
  **3 smooth stone slabs / 3 Star Coins / 3 logs** (top row slabs, middle row Star Coins, bottom row any logs); place it and
  **right-click to open the shop** (nothing consumed, no cooldown). **3 cards** are stocked (**never two copies of the same card
  on one shelf**), at a **base price of 3 Star Coins**; a bought slot shows "Sold out", and **the batch stays until the 60-second
  cycle reaches zero** (see the "60-second cycle" entry in this version).
  this, there is no permanent purchase limit). If **a teammate wears the "Merchant" sign**, one extra **combat card** is
  stocked and every card has a **10%** chance to be discounted to **1 Star Coin**; the **"Charge" card only appears when
  your dice star level is 2 or higher**.
- **New block: Chip Shop — a complete draw-and-sell system for the 66 chips** (2026-10-12; lands on the two P0 lines `neoforge-1.21.1` and `forge-1.20.1`; `neoforge-26.1.2` and `fabric-1.20.1` follow in a later batch):
  craft it in a 3×3 grid from **3 smooth stone slabs / Star Coin–Blank Chip–Star Coin / 3 logs** (top row slabs, middle row a Star Coin with a Blank Chip between, bottom row any logs — a **different pattern from the Card Shop**); place it and
  **right-click to open the shop** (nothing consumed, no cooldown). The shop offers **3 chip slots** drawn by weight from
  **the chips you do not own yet** (**never a duplicate in one batch**), each slot showing **that chip's own icon**, and all three slots share **one price**.
  The price starts at **10 Star Coins** and goes **+5 for every chip that player has bought**, capped at **100**
  (refreshing or reopening the shop never resets it). Rarity is weighted by your **dice star level**:
  **0–1★ = rare 60% / epic 37% / legendary 3%**, **2★ = 40% / 45% / 15%**, **3★ = 25% / 50% / 25%**;
  **chips of the same school you already wear** make that school more likely (**+60% each**), and the
  **category of the chip you bought last** is weighted **×2 in the first slot** (decaying to **×1.25** in the second and third).
  A purchase goes **straight into your inventory** (a free slot is required) and **closes the shop screen**; an insufficient
  balance, no refreshes left and a full inventory all **flash red in the UI** (the balance case flashes the **cost text**,
  the refresh case the **N/N text**).
  **Refreshes**: **3** at first, up to **5**; the timer starts **after you use your first refresh** and then refills
  **1 every 30 minutes** (**it keeps ticking while you are not in the shop**); at zero the refresh button
  **only flashes red and sends nothing**.
  You **cannot open the shop** when you **already own every chip** or have **no free inventory slot** (a message explains which).
- **Five new chips: Flashlight - Burst / Fortune Stick / Abyss Reagent / Wireless Transmission Pole / Sensor Device** (2026-10-15; this batch lands on the two P0 lines `neoforge-1.21.1` and `forge-1.20.1` — `neoforge-26.1.2` and `fabric-1.20.1` follow in a later batch, so both P0 lines' chip pools grow **61 → 66** (Rare 19 / Epic 28 / Legendary 19)):
  **The crafting recipes for all five are not implemented yet** (`ModRecipeProvider` and the recipe resources are untouched in this batch, so `verify_chip_recipes` / `verify_chip_acquisition` reporting a missing recipe for them is expected; suggested recipes are in the last five rows of `docs/chip-recipe-plan.md`):
  - **Flashlight - Burst** (Legendary / Starlight) - attacking a **hostile** target this player has never attacked grants +1 Starlight (deduplication is **per player × target**, so different wearers each earn their own credit; capped at 256 tracked targets, after which nothing more is granted); every 2 layers of Starlight grant +1 Attack Damage.
  - **Fortune Stick** (Epic / Starlight) - during Dice Blessing, the first **monster** kill makes the wearer and friendly players within 16 blocks gain 1-7 Starlight each (once per Blessing cycle).
  - **Abyss Reagent** (Epic / Healing) - on equip, +2 healing layers (-2 on unequip); triggering healing grants damage absorption (yellow hearts) equal to effective healing × 2; triggering a Dice Blessing and each 1:00 healing settlement now each grant **+2** healing layers (same arrangement as the Medkits).
  - **Wireless Transmission Pole** (Epic / Charge) - effect card play count +1; each time charge is gained, other friendly players within 8 blocks each gain +1 charge.
  - **Sensor Device** (Epic / Mark) - every 3 Mark layers on an attacked target lower that target's combat dice by 1 (up to -4); a successful dodge applies 1 Mark layer to the attacker.
  ⚠️ **The Chip Shop has no discount path at all** (the Membership Recommendation chip only cheapens the Card Shop), and its screen **draws no title text**.
- **Chip Shop screen adjustments** (2026-10-13, both P0 lines): the cost readout is now a **small star-coin icon followed by the amount** (the text prefix is gone); the refresh counter shows only the **remaining** refreshes (the total is no longer drawn); offer chip icons are enlarged to **24x24**, exactly filling the quality frame's inner area without covering its border.
- **Chip Shop screen, follow-up tweaks** (2026-10-13, both P0 lines): over-long chip names now **scroll horizontally** (one-second pauses at both ends, no shrinking or truncation); the gap between the star-coin icon and the amount is **1px wider**; the **selected** offer's name is drawn in **black** (the selection highlight now sits **underneath** the text) for better readability.
- **Hover tooltip for the Chip Shop candidates** (2026-10-13, both P0 lines): pointing at any candidate chip (**either the chip cell or the label box below it** counts as a hit) shows the chip's name and description in a vanilla-style tooltip that disappears on move-away; it neither selects the chip nor affects the purchase flow.

- **"Starlight Exchange" inside the shop**: exchange **2 Starlight for 1 Star Coin** with **no cooldown** (a message tells
  you when you are short on Starlight) — this is where the Merchant sign's old "cash out" active moved to.
- **"Transfer" inside the shop**: send Star Coins to **another online player on the same server**, **5–20 coins** per
  transfer (fine-tune with the mouse wheel or pick one of four preset amounts), with a **60-second** cooldown after each
  transfer (the button shows an **hourglass** countdown). If the target goes offline before you confirm, the list is
  **refreshed automatically** and you are asked to pick again. **A Merchant-sign wearer who completes a transfer** has the
  **first unsold card** on their own shelf **forced down to 1 Star Coin**.
- **ATM chip rewritten** (2026-10-08): while equipped, **every Star Coin transfer to another player grants both sides an
  extra 1 Starlight and 2 Star Coins** (triggered when the transfer initiator has it equipped). ⚠️ The old "+1 Starlight on
  equip" and "+40% Starlight exchange" abilities have been removed.
- **Membership Recommendation chip gained a new ability** (2026-10-08): while equipped, **all cards in your own shop cost
  a permanent 1 Star Coin less** (not random; lost when unequipped) — it **stacks with the Merchant sign's 10% discount down
  to 0 Star Coins**, so shop cards can be priced at **0 Star Coins** (taken for free, no coins deducted).
- **Card Shop screen rebuilt from the final design; buying is now drag-and-drop** (2026-10-08): the layout follows the art
  mock exactly — the title band shows **"Card Shop" centered in the magenta area**, the six card frames are tight and evenly
  spaced, the **card icon fills the square frame** and the **full card name is shown in the box below** (the font shrinks when
  needed — **names are never truncated**), and discounted cards are marked in the **bottom-right corner of the icon**. The left
  button is **Starlight Exchange**, the middle one **opens the transfer view** (**greyed out and unclickable while you have fewer
  than 5 Star Coins or while the transfer is cooling down**), the hourglass beside it fills **from low to high** with the cooldown
  and turns into "ready" when it ends; the bottom-left is a **Star Coin balance bar** styled like the one above the player
  inventory, and the player inventory sits at the bottom-right. During a **"Shop Sale"** window the title band plays an 8-tick
  light animation (the event itself ships later; the display and syncing are already wired).
- **Buying is now drag-and-drop** (user ruling, 2026-10-08): **hold a card on the shelf and drag it onto the inventory** at the
  bottom-right to buy it — the card follows the cursor while dragging and the vacated slot shows the **sold-out** backdrop;
  **if you do not drop it onto the inventory the card simply returns** (no Star Coins are charged); **you cannot start dragging
  while short on Star Coins** (a red hint shows the price); dropping onto an occupied slot asks you to pick another; **only a
  correct drop charges you**. Starlight exchange is still **2:1 with no cooldown**.
- **The Card Shop block now uses a new Blockbench model** (2026-10-08): the placeholder cube is replaced by a **wooden counter with a
  glass display window** — dark wood body, light counter top, brass corner fittings and card display slots — standing slightly under
  one block tall (14.5/16). Its **collision and selection boxes now follow the visible shape** (no longer a full solid cube), the
  transparent parts render as **cutout**, and the inventory icon uses the same new 3D model.
- **The Card Shop's transfer screen has been rebuilt** (2026-10-08): it now has a **player name search box** (filters as you type),
  a **scrolling list** with the vanilla scrollbar feel, and each row shows the **player's head, name and current Star Coin balance**
  (with a small Star Coin icon). **Click a player** to make them the transfer target (the selected row gets a pink arrow marker and the
  hovered row a grey highlight); below are the **5/10/15/20 amount buttons** (the manual input field was removed in a later version);
  invalid) plus **5/10/15/20 quick amounts**; the **Confirm** button is only enabled with a valid target, an amount you can afford, and
  no cooldown. **A successful transfer returns you to the shop and blocks further transfers for that cycle**, and the
  **60-second cooldown is a fixed cycle** shared with the shop restocking (it still applies if you disconnect, so nobody gets a free transfer).
- **New villager profession: Card Trader** (2026-10-09): the **Card Shop block is now a job site** — claiming it turns a villager into a
  **Card Trader** (white shirt, red tie, dark belt with a silver buckle, black suit trousers, leather shoes, a Star Coin badge on the
  left chest and a leather pouch on the right hip). Trades unlock by villager level: Novice/Apprentice sell **rare** cards (2–6 emeralds),
  Journeyman/Expert sell **epic**, Expert/Master sell **legendary** cards (up to 20 emeralds), priced by the card's own strength;
  from **Journeyman** on you can also **exchange 1 emerald for 1 Star Coin**. ⚠️ While wearing the **Emerald Dice** that exchange entry is hidden.
- **Cards can no longer be crafted — they are traded for** (2026-10-09): **all 22 card crafting recipes were removed**; cards now come from the
  Card Shop, the Card Trader, dice and signs. **Buying from the shop counts as obtaining** a card (it triggers the Vitamin Pill's healing and the
  Teru sign's Foxfire stacks). JEI gained a **"Card Shop"** category: every **sellable card** shows the **block thumbnail, a Star Coin and an
  acquisition note** ("Obtained by trading at the Card Shop"), so looking up a card tells you how to get it.
- **Wording fixes** (2026-10-09): the Vitamin Pill, Teru sign and Mimi sign descriptions no longer say cards are "crafted"; they now say "obtained".
- **Strict exclusions**: **exclusive cards** (Living Page, Fate Guidance, Fu/Huo cards, Bite, Dragon Roar) and **Pinnacle/Bizarre-rarity** cards
  (e.g. Full Power) **never** appear on the Card Shop shelves or in the Card Trader's offers.
- **Card Shop UI detail fixes** (2026-10-09): **empty card slots now always show the sold-out style** (no more empty gold frames);
  the **Star Coin balance frame uses a new asset** (the coin icon is built into its left cell, with the number centred against it); and
  **overlong card names now scroll left and right** instead of shrinking, so the full name stays readable.
- **Card Shop UI overhaul** (2026-10-10): buttons are icon-only (**no text drawn on them**; explanations moved to hover tooltips); the **transfer page is fully independent** (the shop page is no longer rendered underneath); the transfer amount is chosen with **4 preset buttons** (the manual input box was removed) and shown in white; the search placeholder is left-aligned, the empty-list notice centred, the back button aligned with the search box, and avatars aligned with their two text lines.
- **The shop now runs on a 60-second cycle**: **a new batch of cards is drawn only at the exact moment the countdown hits zero**; the hourglass shows **4 stages** (**no digits**); one transfer and one starlight exchange per cycle, unlimited purchases; reopening the shop **no longer rerolls** the cards.
- **Equipping the Merchant sign or triggering the Shop Bonanza no longer rerolls the whole shelf**: only the **missing bonus slots are filled in** (sign +1 combat card, bonanza +2); existing cards, prices, sold flags and the countdown stay untouched; unequipping the sign does **not** shrink the shelf — changes apply at the next countdown reset.
- **Fixed: repeatedly reopening the shop kept paying out Star Coins** (now once per batch; the next payout requires a new batch).
- **Card Shop recipe updated**: 3 smooth stone slabs / 3 Star Coins / 3 logs.
- Added a **"Blocks"** guide category (the Card Shop entry includes its recipe page) and switched the guide cover to **pink**.
- **Event system rewritten** (2026-10-10): events now carry a unified name, icon, type (positive / neutral / negative — **text colour only**), tier, scope and registrable trigger sources, plus **per-event timers** (re-triggering resets the timer).
- **12 new events added** (framework and icons first; their effects come later): Red-Heat Warning, Swift Stride, Storm Approaching, Learn from Others, Shop Bonanza, Hand Erasure, World Collapse, Gift from the Sky, Angel Descent, Problem Delivery, Crowded Passage, Battle Frenzy.
- **The secret detective's "Investigation Stage" now has all four icons** (Stage I / II / III / Revelation, switched by tier); triggering and tier-up rules are unchanged: **only killing a "Concealed Investigation" target advances the tier**; any other trigger uses the current tier.
- **The great detective's active skill is temporarily disabled**: its former 11 random events (and their messages) were removed pending a rewrite; the sign itself and its passive (3 Star Coins when you trigger an event) are unchanged, and the stale hover list was cleaned up.
- **Two new ways to draw events**: the **"Event Ticket"** item (draws one random event, consumes one in survival) and the **"Event Drawer"** block (right-click to draw, reusable).
- **The "Investigation Stage" event now fires at the *current* tier and only advances afterwards** (2026-10-10): killing an "Under Investigation" target shows the current tier (the first kill shows Stage I) and the tier-up happens after the event.
- **Fixed handling for multiple secret detectives on a team**: each detective's tier and their own "Under Investigation" mark are fully independent; a target that is **already under investigation can no longer be marked by anyone else** (the target selector shows a hint); when such a target is killed, **unless the tier is "Revelation"** the event affects only **the detective who applied the mark and the killer** (Revelation restores the usual range). When the event is triggered by any other means (no killer), the **highest-tier detective on the team** is used — **ties are broken by random pick**, and that detective becomes the event's triggerer, with the event affecting **the original triggerer and that detective**.
- **"Investigation Stage" can only be drawn from the event pool while your team actually has a secret detective** (hard-coded condition).
- **All 12 events are now functional** (2026-10-10): **Red Heat Warning** (attack +5, 3:00) | **Swift Stride** (Speed II, 2:00) | **Storm Approaching** (1 random card; hostile mobs in range gain +2 attack / +2 defense for 2:00) | **Learn From Others** (lowest-HP affected player +8, highest −8) | **Shop Bonanza** (card shop offers +2, 5:00) | **Hand Erasure** (randomly discards a random card from the inventory) | **World Collapse** (4 damage immediately) | **Gift From Sky** (1 random card + 3 star coins) | **Angel Descent** (4 healing) | **Problem Delivery** (2 damage + Poison/Hunger 0:15 each + **no healing for 15 s**) | **Crowded Passage** (all players teleported to the triggerer) | **Battle Frenzy** (2 × Attack-XL cards). Scope remains "64 blocks ∪ whole team".
- **Event status indicators** (2026-10-10): Red Heat Warning / Storm Approaching / Problem Delivery now show an effect-bar indicator with the same-named icon (consistent with existing effects, synced on both sides); while Problem Delivery is active the vanilla Poison/Hunger icons are replaced by the dedicated indicator.
- **Storm Approaching**: at night, with an affected player nearby, hostile mobs spawn at double the usual count (implemented with the platform spawn hook).
- Red Heat Warning attack bonus and Storm Approaching attack/defense bonus now go through the mod combat model (counted in the mod attack/defense values) and stay transient: lost on death or relog.
- **Event effect card** (2026-10-10): triggering an event now pops a card at the **centre of the screen** - 0.2s fade in (with scale up) -> 1.0s hold -> 0.2s **shrink fade out**; the card shows the event artwork (centred by its visible content) with two centred text rows below: the event name (coloured by type: positive green / neutral yellow / negative red) and the timer (hidden when the event has none). `event_fade_in` plays as the card appears, and the event only actually resolves about **1.9 seconds (38 ticks)** later, together with its own trigger sound.
- **Event trigger sounds**: Learn From Others (healed side) / Angel Descent -> `event_heal`; Learn From Others (damaged side) / World Collapse -> `event_damage`; Problem Delivery -> `event_poisoning`; Crowded Passage -> `event_transport`; Gift From Sky -> `event_bonus`.
- **Learn From Others** now heals first and deals the damage **1 second later** (regardless of how many players are affected); **Hand Erasure** now makes the card **vanish outright** (no longer dropped on the ground); **Gift From Sky** deposits its 3 star coins straight into the star coin wallet when that feature is enabled.
- **Event types corrected**: Red Heat Warning and Gift From Sky are positive, Crowded Passage is neutral, Problem Delivery is negative (card text and indicators now follow); status indicator icons now use the same-named icons under `images/`.
- **"Investigation Stage" now uses its four tier icons**: the event triggers exactly like any other event (item / block / custom + killing a unit carrying Hidden Investigation), only the **icon follows the current tier** - tiers 1/2/3/4 map to `investigation_stage_1 / _2 / _3 / _revelation` (previously those four textures were never used and the card always showed the old base icon).
- **"Investigation Stage" card now shows a 1:00 timer**: every tier of the event lasts 1:00 (1200 ticks), so the card renders `1:00` on its second row (previously the duration was 0 and the timer row was omitted).
- **Timed events now register their timer at the same moment the effect resolves**: the timer used to be registered *before* the event card appeared, so it counted down during the card animation (~1.9 s, 38 ticks) and started earlier than the event itself; it now sits inside the delayed resolution block, together with the effect and sounds.
- **Card trader texture updated**: exported from the Blockbench source `models/cardshop_villager.bbmodel` (modded_entity, 64x64) via Blockbench MCP, replacing `textures/entity/villager/profession/card_trader.png` (577 B profession overlay -> 1743 B full skin; note the new skin has an opaque head, so vanilla villager type skins no longer show through).
- **Chip shop assets staged (not wired)**: added `models/block/chip_shop.json` + `textures/block/chip_shop.png` + `textures/entity/villager/profession/chip_trader.png` on both lines, exported from `models/chipshop*.bbmodel`; the matching block/entity/recipe/lang wiring is future work and intentionally absent.
- **Detective signpost active skill reworked into an "event choice" screen**: using the signpost opens a centred panel (layout taken from the reference art) that draws **two random events from the current event pool** (duplicates allowed, any positive/negative/neutral mix; includes "Investigation Stage", which can only be drawn when a **secret detective is on the team**). Hovering a card shows its highlighted base art, clicking selects it and keeps that art; the confirm button has normal / hover / pressed states. The event is only triggered after selecting a card and confirming, and then follows the exact existing flow (event card → 1.4 s animation + 0.5 s → resolution and sound).
- The screen has a **15 second** limit: on timeout, death or leaving the game/server the **first option is force-triggered** (an already confirmed choice is never overridden). The skill sound plays **immediately** when the skill key is pressed; confirming plays **no** sound and **closes the screen at once**, entering the event trigger flow straight away (no 1 second wait).
- **Gift From Sky coins now really reach the wallet**: both the event and the signpost passive used to bypass this mod's central "coin income" funnel (`ResourceConversion#giveItem -> StarCoinCurrency#tryAbsorbIntoWallet -> deposit + balance sync`) by calling the ledger directly, so no balance change was ever visible. Everything now goes through the funnel: the event's +3 and the signpost passive's +3 are added **straight to the wallet balance** (measured: 0 -> 6, and 6 -> 9 with the signpost slot cleared; inventory stays empty).
- **Event card animation and resolution now share a single time source**: `38 ticks to resolve = 28 ticks visible animation (1.4 s) + 10 ticks buffer (0.5 s)`, defined once on the server and derived on the client, with new `AP_EVENT_CARD_CLIENT` machine lines; this also fixes the out-phase progress overshoot that left **text lingering on screen after the card had faded** (per-tick measurement during the card: damage, effects and heal-blocking all stay zero until tick 38, where they apply at once).
- **The event choice screen header now shows a 15 second countdown** instead of the "Choose Event" text, driven authoritatively by the server (`0:15` -> `0:00`).
- **The detective signpost skill sound is back to "plays immediately when the skill key is pressed"** (like every other signpost); confirming no longer plays it again.
- **Every star coin payout in the mod now prefers the wallet**: paths that used to stuff coins straight into the inventory (dropping them on the ground when full) - Haiqing (weak-mark kill reward), Bonnie (mark reward), Hanna, Mimi, Gift From Sky and the detective signpost passive - all go through the central funnel (`ResourceConversion.giveItem` -> wallet credit + balance sync; items only when the wallet is disabled), matching the card shop and bank card behaviour.
- **Detective signpost: confirming no longer waits 1 second** - the screen closes and the event trigger flow (card -> 1.4 s animation + 0.5 s -> resolution) starts in the very same tick; confirming also plays **no** sound at all, leaving only the single skill sound played when the skill key is pressed.
- **Detective signpost tooltip ordering fixed**: the "passive skill" title used to be inserted between the active-skill title and its body, so the active description appeared under the passive heading (looking as if it were missing). Now it follows the same layout as every other signpost: active title -> active text -> passive title -> passive text.

- **The “Reinforced Repulsion” item is no longer listed in the creative tab or in JEI** (2026-10-25): the item itself stays registered and unchanged (its placer still recovers a placed field as this item, and a broken field still drops it); it is only **removed from the creative-tab item list**. JEI builds its item list straight from the creative tabs (`CreativeModeTabs.allTabs()` → `CreativeModeTab.getDisplayItems()`), so that single removal hides it in JEI too — **no JEI-side code was added**. It only reappears in JEI if a player explicitly turns on JEI's debug option “show hidden ingredients”. The effect card “Reinforced Repulsion” is unaffected and stays in the creative tab. (P0 lines: neoforge-1.21.1 + forge-1.20.1)

- **Chips inside the creative tab / JEI are now sorted by rarity** (2026-10-25): the five existing groups and their order are unchanged (**Starlight → Healing → Mark → Charge → No school**); only the order **inside each group** changed — now **ascending rarity (Rare → Epic → Legendary)**, and chips of the same rarity keep their previous relative order. Chip pools themselves are untouched (still 67 chips; nothing added, removed or re-tiered). (P0 lines: neoforge-1.21.1 + forge-1.20.1)















### Content & Balance

- **Player starting defense is now 2 (1 shield) instead of 4.** Combat attack power still starts at 1, derived from the vanilla attack damage attribute.

- **The weird die no longer shortens sign cooldowns.** It keeps its low-roll weighting (1-3 at 75% instead of 50%) and the 5 HP restored when an active skill ends. (2026-10-28: the leftover code that still halved those cooldowns is now deleted on both P0 lines, and a live check with the Weird die equipped reads 3600 ticks / 180 s — unchanged.)

- **Card slot counts are decided by the die's quality again, not by its star level** (user ruling 2026-10-28, both P0 lines): the earlier "slots come from star level only" rule is reversed — the basic die has **4** slots, Golden / Glass **8**, Diamond **10**, Netherite **12**, Emerald **10**, Obsidian **10**, Netherrack **8**, Weird **10**, Crimson **12**, Amethyst **10**, Ender **12** and the Nether Star die **12**. Upgrading stars now **only** raises the card cost cap (the Nether Star die already sits at the highest cap), so upgrading a die never removes and never opens a card slot. The Chinese / English / Japanese tooltips and the Patchouli dice pages were updated to say so.

- **Chip economy adjustments**: ① new `enable_chip_recipes` master toggle (default **off**, config option); when off, the four chip-crafting materials (Regeneration Reagent / Conductive Wire / Star Coin Dust / Mark Paint) are hidden from the creative tab (Blank Chip stays visible). [Corrected 2026-10-18: those four materials are decoupled from the switch — they always show in the creative tab and JEI, and so does every chip.] ② Blank Chip loot chance 3% → 1% (buried treasure stays 100%). ③ the Chip Shop enters a 5:00 cooldown after a purchase; right-clicking it with a Blank Chip during cooldown inserts the chip — instantly clearing the cooldown and granting +1 re-roll, limited to once per 2:00. ④ card stack size 64 → 16 (combat cards included — the hardcoded 64 left in `CardItem`'s full-durability stack override was caught by in-game verification and fixed). ⑤ Kanban-girl sign passive "card swap" threshold 25 → 100.
- **The Event Drawer is now a vending machine**: right-click the Event Lottery Box to buy one Event Lottery Card for 5 Star Coins (once per 5:00; an insufficient balance or an active cooldown is refused with red ActionBar text). The Event Drawer / Event Ticket were renamed to Event Lottery Box / Event Lottery Card, and the Card Shop, Chip Shop and Event Lottery Box blocks can no longer be stacked.

- **Chip Shop crafting recipe updated**: now `Gold Ingot · Star Plate · Gold Ingot / Polished Blackstone Bricks · Blank Chip · Polished Blackstone Bricks / Polished Blackstone Bricks ×3` (shaped 3×3).

- **Card Shop and Chip Shop break particles now use their main materials**: fragments released when breaking these blocks no longer mix in the register, screen and other colors — the Card Shop shows only wood and white marble, and the Chip Shop only black stone and gold.
- **Chip Shop full-inventory purchases now go through instead of being refused** (2026-10-13, both P0 lines): with **no free slot** in the 36 inventory slots the purchase is no longer rejected - the charge, the +1 purchase count, the candidate re-roll and the shop closing all proceed as usual, the chip that does not fit is **dropped at the player's feet**, and an extra "inventory full, chip dropped on the ground" message is shown. ⚠️ **Creative mode follows the vanilla default**: with a full inventory the new chip is **swallowed** by vanilla `add` (no drop, no message); only **non-Creative players (incl. Spectator)** see the drop.
- **"Event Lottery Box" renamed to "Lottery Box" with a new texture** (2026-10-13, both P0 lines): the block is now called **Lottery Box** and uses the new `event_drawer.png` texture (source: `models/eventblock.bbmodel`); the vending-machine mechanics (5 Star Coins, once per 5:00) are unchanged.
- **The Lottery Box gains a crafting recipe** (2026-10-15, both P0 lines): `Star Plate · Star Coin · Star Plate / Star Coin · Diamond Dice · Star Coin / Star Plate · Star Coin · Star Plate` (shaped 3×3, yields 1 Lottery Box); the handbook entry now shows the crafting page and the three language files describe the recipe materials instead of "no crafting recipe".
- **"Event Lottery Card" renamed to "Strange Question Mark" with a new icon** (2026-10-13, both P0 lines): the item is now called **Strange Question Mark** and uses a new icon; using it still draws one random event from the pool (consumes 1 in Survival).
- **Card Shop: buying cards / exchanging starlight no longer locks transfers** (user ruling 2026-10-26, both P0 lines): previously the 60-second shelf cycle and the transfer lock shared one timer, and that cycle can be started by **buying a card** (unlimited per cycle) - so one purchase locked the transfer button until the cycle ended, which is not the intended behaviour. The two states are now independent: the cycle only drives the hourglass and the starlight exchange, while the **transfer lock is set only when a transfer actually succeeds this cycle** (new per-player flag `shop_transfer_used`, synced through the menu 10th DataSlot and cleared when the shelf rerolls or the cycle restarts). So you can still transfer right after buying a card; only a successful transfer locks the rest of the cycle.

#### Damage & Resolution

- **Damage numbers now show the final value and are colour-coded by damage type** (user request 2026-09-26):
  whether the damage is melee, spell or skill damage, the number shown is now the **health actually lost**
  (the final value from the damage pipeline, after armour, resistances, absorption and every other modifier)
  instead of a pre-resolution intermediate value. Colours split into **red / green**: **Attack Power and bonus
  damage** (including splash, area-of-effect and counter-attacks) are always **red**, while **spell damage and
  skill damage** are always **green** (sources that used to get their own colour, such as the Shock Gloves, now
  use green as well). Multiple hits on the same target within the same colour group in one tick are **merged
  into a single total** instead of overwriting each other. Damage numbers are now **sent only to the player who caused that damage** (user decision 2026-10-08): the server no longer broadcasts them to every client tracking the victim, so other players cannot see the numbers you deal. The recipient is the player attributed by the damage source; when the source carries no player (for example a mob hitting a player) the number goes to the victim if that victim is a player.
- **Suit Card - Misfortune now deals spell damage** (user decision 2026-10-04): damage to the target changed from
  "true damage" to `astral_dice:card_spell` (the same chain as Living Page) so it runs the full spell modifier chain
  (Ninja Star / Piercing Gun / Mark Spray / Magic Quiver, etc.). ⚠️ The "Misfortune" holding cost — its periodic
  damage every 2:00 — **stays true damage** (it is a harmful cost on the holder, not this card's damage to a target).

- **The Seven Curses damage multiplier is compared against the right baseline again** (Forge 1.20.1; found during the Enigmatic Legacy re-test, 2026-10-28): the multiplier Enigmatic Legacy applies to a cursed bearer was measured against a value captured **before** vanilla scales incoming damage by difficulty (Easy `amount / 2 + 1`, Hard `x1.5`), so on Easy a raw 10 landed as 6 and the 2.0x curse showed up as 1.2x - and on Hard the same bug would have inflated it to 3.0x. The baseline is now taken from `LivingHurtEvent` (after difficulty scaling, before the mod multiplier), so the ratio is the mod's real multiplier again: on Easy the mechanism log reads `original=6.0 / current=12.0 / ratio=2.0`, and the landed hits are exactly twice the dice-battle result (12.0 / 14.0 / 8.0 for pre-values 6.0 / 7.0 / 4.0). NeoForge 1.21.1 needs no change - its `LivingIncomingDamageEvent` already fires after the scaling.
- **Seven Curses multiplier now has a machine-readable evidence trail**: two log lines (`AP_CURSE_RATIO` at the capture point, `AP_CURSE_APPLY:channel=player|mob` where the multiplier is applied) are emitted **only when the ratio exceeds 1.0**, so they are silent during normal play and can be used to verify the whole chain in `latest.log`.
#### Combat Statistics & Resolution

- **Defense formula split between players and mobs, and the 20-point armor cap removed** (user request 2026-09-26;
  coefficient curve re-calibrated by user ruling 2026-09-26):
  - Players: `Defense = 2 + armor x 0.30 + 0.85 x armor toughness` (base lowered 4 → 2 by user ruling 2026-10-21);
  - Mobs: `Defense = base defense + armor x 0.40 + 1.0 x armor toughness`, **floored to a whole number**;
  - Base defense: **hostile mobs 0**, neutral / passive / friendly mobs **0**;
  - The coefficients were re-calibrated in the same round as the vanilla-modifier fix below: the base was raised and the
    slope flattened (the old shared `armor / 2` divisor is gone) so that early-game difficulty and late-game output are
    both less extreme.
  - The `min(armor, 20)` cap that previously applied to every target is **removed on both sides**;
  - Armor is always read as the **final attribute value** (`getArmorValue()`), so modifiers applied by status effects
    and by other mods (such as the Ring of Seven Curses) take effect **first** and this mod **no longer rescales
    them**, keeping other mods' changes always effective (maximum mod compatibility). Vanilla armor-affecting status
    effects are handled by **equivalent substitution**: they change the armor value exactly as they always did, and
    the result then goes through this mod's defense conversion.

- **Defense points are now converted 1:1 into armor (unit parity restored)** (user ruling 2026-10-25; this is a
  balance red-line fix — the old conversion distorted the numbers printed on tooltips and in the guide): every
  "Defense +X" source used to add `X x 2.0` armor, which after the 0.30 / 0.40 coefficients only delivered **0.6X**
  (players) / **0.8X** (mobs) of the Defense it promised. All P0 conversion sites now go through one entry point,
  `DiceCombatModifiers#armorValueForDefensePoints(points, side)` = `points / coefficient` (**players ≈ 3.33 armor per
  point, mobs 2.5**), so **+X Defense is worth exactly +X**: Moto Helmet (+2 / +4 / +8), Obsidian Dice (a flat +10
  armor = +3 Defense), Dorothy's warmth stacks (+1 Defense per stack), Jill (each defense card = +2 Defense to the
  target) and the Thunderstorm event's mob armor (+2 Defense by the mob coefficient). The dice-combat resolver and
  `defensePowerOf` use the same conversion (the floor keeps a 1e-6 float-dust tolerance so 3 points do not read as
  2), and Dorothy's active "turn current Defense into Attack Power" now reads armor back through the reverse of the
  same entry point (`defensePointsForArmor`), so "current Defense" is 1:1 as well. **Practical effect: player-side
  defense bonuses are x1.667 of what this build delivered before** (mob-side x1.25); nothing else about the formula
  changed. Gate: `python tools/verify_defense_unit_parity.py` (D1–D8, non-zero exit on any regression).
- **Defense no longer loses a point to truncation** (fixed after 2026-10-25 in-game evidence on both P0 lines): armor is now read as the double attribute value of `Attributes.ARMOR` through the single entry point `DiceCombatModifiers#effectiveArmorPoints`, instead of `LivingEntity#getArmorValue()` which floors it - previously 26.6667 armor was truncated to 26 so "Defense +8" only granted +7 (exactly integral +3 / +4 were unaffected). Both dice-combat settlement sites and the piercing gun share this accessor, so the displayed value equals the settled value. New gate D9: `getArmorValue()` must appear 0 times under `combat/**` and in the piercing-gun chip.

- **The guide / handbook defense examples now use the real base of 2** (text only, no gameplay change): the
  battle-dice entry in all three languages (`en_us` / `zh_cn` / `ja_jp`) still said `Defense = 4 + ...` and
  "1 Defense = 2 armor", both stale once the base became 2 and the unit became `1 / coefficient`; all 12 files
  (four lines x three languages) now read `2 + armor x 0.30 + 0.85 x armor toughness` and "1 Defense = 1 / armor
  coefficient armor (≈3.33 players / 2.5 mobs)".

- **Mobs gained base attack power and their melee attacks now take part in dice combat** (user request 2026-09-26;
  values re-calibrated by user ruling 2026-09-26): hostile mobs start at **4** attack power, neutral mobs at **3**,
  passive / friendly mobs at **0**; a mob's attack power is **base attack power + its attack-damage attribute + the damage
  bonus of its held weapon's enchantments**. The incoming damage event value is **no longer** added - that value had
  already passed armour, resistance and protection on the vanilla path, so folding it in counted those three twice.

- **Opposed rolls require BOTH sides to have a die; if either side lacks one both roll 0, yet the dice-combat
  formula still applies** (user request 2026-09-26, revised the same day): each side only checks whether *it* has a
  die equipped, and **if either side lacks one, both sides' rolls count as 0** (if one side has no roll, the other may
  not roll either). Specifically:
  - **Player as attacker**: with a die equipped the old rule applies (dice combat still requires Dice Blessing to be
    active); **without a die the attack no longer falls back to vanilla combat** - as long as the target is a
    dice-combat target (hostile / neutral / non-teammate player / boss) the **dice-combat formula still resolves
    normally**, with the attacker's roll at 0 and the defender's roll likewise zeroed;
  - **Player as defender**: a die equipped means a defense roll (**Dice Blessing is no longer required**) and
    battle-card points count towards defense; without a die nothing is rolled and the opponent's roll is zeroed too;
  - **A mob meleeing a player**: the opposed roll triggers as long as **the player has a die equipped** (both sides
    roll 1d6); when the player has no die neither side rolls, but the **dice-combat** formula still resolves (not the
    vanilla armour-reduction formula) - going without a die does **not** mean returning to vanilla difficulty.
  **Dice Blessing is still only triggered by a player's own melee attack** - neither a mob's attack nor a defender's
  roll triggers it. Final damage keeps the original wording "base attack power - base defense + dice roll +
  battle-card bonus", with a damage floor of **`max(1, attack power x 15%)`** whenever the defender's total is
  greater than or equal to the attacker's; a player's flat damage-reduction effects (Whetstone, the Great Detective
  standee and so on) are applied **after** the final damage is computed and are **allowed to reduce it to 0**.
  - **The Patchouli guide entry "Battle Dice Rolls" was rewritten to match (all three languages)**: it now states
    that combat still resolves with the dice-combat formula when no die is equipped, counting both sides' rolls as 0,
    and it corrects the defense formula to be **computed per side** (player `4 + armor x 0.30 + 0.85 x toughness`;
    mob `base defense + armor x 0.40 + 1.0 x toughness`, rounded down), noting that the damage floor is now
    "15% of attack power" instead of a flat 1.
  - **Engineering docs brought in line (no gameplay effect)**: the `AGENTS.md` "Dodge & Defense" section and the
    `DiceCombatEvents` comments in all three lines were rewritten to the new wording (dice-combat entry conditions,
    a mob's defense die is rolled only when the attacker also has a die, per-side defense formulas and the absence of
    any 20 cap); `tools/balance_sim/` (simulator and report renderer) now carries an explicit "stale model
    (pre-recalibration)" notice - **its model constants were intentionally left unchanged** so the committed reports
    stay reproducible.

- **Combat-card rolls are now a single roll with "higher is rarer"; the "max of 2 rolls" rule is gone** (user request
  2026-09-26): random combat cards (Attack M / L / XL, Defense M / L / XL, Meito) now roll **once** and pick the value
  with a **linearly decreasing weight**: for the range `[lo, hi]` the weight is `w = (2n - 1) - offset` (`n` = range
  size, offset is 0-based), i.e. lowest-value weight : highest-value weight is roughly **2 : 1**, and the **median sits
  near the middle of the range** (1~3 -> 2, 1~6 -> 3, 1~10 -> 5, 1~20 -> 9). The **max-value hit rate drops sharply**:
  1~3 from 55.6% to **25%**, 1~6 from 30.6% to **11.8%**, 1~10 from 19% to **6.9%**, 1~20 from 9.8% to **3.4%**; the
  expected value falls by **25%~32%** (1~10: 7.15 -> 4.93; 1~20: 13.82 -> 9.37) - combat cards no longer contribute an
  outsized average.
  - Meito's "misaki burst raises the lower bound" still applies (the raised lower bound uses the same weights).
  - **Glass Dice and Padman's "this roll takes the maximum" are unaffected** - that path still returns the cap.
  - Card tooltips and the three-language Patchouli "Battle Dice Rolls" entries were rewritten (the "max of 2 rolls"
    wording was removed).
  - The `tools/balance_sim/` card model was recalibrated (`rand2of` -> `decline`).

- **Defense card durability 10 -> 150, drained "1 point from every equipped defense card per dice-combat hit"**
  (user request 2026-09-26): the durability cap of the defense battle cards (Medium / Large / Epic Defense Card)
  rises to **150**, and **each dice-combat hit a player takes now removes 1 point from *every* defense card
  equipped in the card slots** (a card is removed and its cost refunded once it reaches 0). This replaces the old
  "every defense card loses 1 point once per blessing period" mechanism — the trigger is **every** dice-combat
  hit, not a blessing cycle. Ranged, spell and skill damage that does **not** trigger dice combat **does not
  consume defense cards**.

- **Vanilla damage modifiers now take effect in dice combat** (user ruling 2026-09-26): dice combat used to overwrite
  the whole damage value and discard everything vanilla had already computed, so **Sharpness, Critical Hits, the attack
  cooldown charge, Protection and Resistance** were all inert under dice combat. All five are now rebuilt explicitly:
  - **Sharpness** (weapon damage enchantments) is added to attack power through the vanilla enchantment hook, exactly as
    vanilla does it;
  - **Critical Hits** use vanilla's own trigger conditions (falling, not on ground, not climbing, not in water, not
    blind, not riding, not sprinting) and apply **x1.5 to the vanilla base segment only**, so the measured gain is
    exactly **+50%**, matching vanilla;
  - **Attack cooldown** scales the base segment with vanilla's `0.2 + charge^2 x 0.8`;
  - **Protection** (enchantment) and **Resistance** (effect) are applied as one multiplicative factor **after** the
    dice-combat resolution, so a full Protection IV set gives **x0.36** and Resistance II gives **x0.6** - both matching
    vanilla. The factor applies on **both** paths (player to target and mob to player), so neither side is favoured;
  - A **mob's held weapon enchantments** are likewise folded into its attack power, so an enchanted mob weapon is no
    longer ignored. This also replaces the incoming damage event value that used to be counted there (see the mob
    attack-power entry above).
  Measured against vanilla (40,000 samples): Sharpness V +42.9% (vanilla +42.9%), Critical +50.1% (vanilla +50.0%),
  Protection IV full set -64.0% (vanilla -64.0%), Resistance II -40.0% (vanilla -40.0%).

#### Signs & Skills

- **The "Merchant" sign was rewritten** (user ruling, 2026-10-08) — the active is now **"Online Shopping"**: it **remotely
  opens the Card Shop** screen (buying cards, Starlight exchange and transfers to other online players all happen there).
  The active applies nothing by itself, so it no longer enters the "in effect" locked state — it **immediately starts a
  120-second player-level cooldown** (while worn; the generic constant applies otherwise; the same cooldown chain as other
  signs: capped by the charge limit and halved by the "Weird Dice"). **The passive "Legendary Merchant" was replaced
  wholesale** with five effects: ① gain **1 Star Coin each time you enter the shop**; ② **you and your team** get
  **+1 purchasable combat card** in your shops; ③ **you and your team** see **each card with a 10% chance to drop to
  1 Star Coin** after entering; ④ after a transfer, the **first undiscounted card in your current shop drops to 1 Star Coin**;
  ⑤ **Starlight exchange grants 50% extra income** (at least +1 after truncation). ⚠️ **The old passive ("+1 Starlight every
  60 seconds" and "first dice roll ×2 Starlight on a dice blessing") has been removed**; ①④⑤ apply to the **wearer only**,
  while ②③ apply to you and your team.

- **Bartender Sign: active "Mix Life" heal now scales with the number of effect cards** (2026-10-25 ruling,
  2026-10-26 correction of the resolution model): previously any number of effect cards healed a flat 2 HP
  (three effect cards still 2 HP), inconsistent with the per-card "+2 ATK / +2 DEF" of the same skill — a
  **calculation error**. It now heals **2 HP per effect card** (1 card = 2, 3 cards = 6), and **every card is its
  own `heal(2)` call** (three cards = three heals = 6 HP) — deliberately **not** merged into one `heal(6)`, so the
  healing event fires once per card: "Warmth" (Dorothy Sign) gains **one stack per heal** (three cards = +3 stacks)
  and downstream hooks (Zhao overflow, heal-cancel events) each resolve three times. zh/en/ja tooltips, the
  Patchouli guide and the player changelogs were corrected (P0 both lines).

- **Dorothy Sign: the attack the active grants to allies is now its own status effect "Socialite"** (2026-10-25 ruling):
  that **+1 ATK** used to be a transient attribute modifier (no icon, absent from the effects bar) that the caster's
  active window **cleaned up on expiry** — so an ally joining late got a shorter buff. It is now the new effect
  `dorothy_socialite` (BENEFICIAL, **fixed 1200t = 1:00**, icon = Dorothy Sign texture): the single source of truth is
  the effect's own `ATTACK_DAMAGE +1` modifier (Neo `ADD_VALUE` / Forge `ADDITION` + UUID
  `d4b20452-7270-5185-ab1e-46ce1b3325ab`), **timed from when it is gained and decoupled from the active window**
  (the window ending no longer removes it); reapplying only refreshes the duration, never stacks. The **10-second
  trigger throttle was also removed** (each ally is already limited to one payout per window; Dorothy herself keeps
  stacking +1 per ally) — `ModAttachments` drops the `DOROTHY_PARTNERS` throttle map and `dorothyPartnerUuids`, and
  `tryTriggerDorothyPartner` narrows to `(player, uuid)`. The passive "2 HP per 10s" is unaffected.
  zh/en/ja tooltips, the Patchouli guide and the player changelogs were corrected (P0 both lines).

- **"Bartender Sign" passive "Change Life": the "all-effect cards" exception is withdrawn** (user ruling, 2026-10-26): sharing one card type always grants Speed II (1:00), *including* three effect cards; mixed types still grant 3 star coins each. The extra rule ("three effect cards grant neither Speed nor coins") was never requested and has been reverted (P0 builds).

#### Cards

- **The four damage effect cards (Monster Laser / Monster Brick / Orbital Strike / Directional Blast) were reworked**
  (user decision 2026-10-04): ① **damage boost removed** — they no longer grant "ranged/magic damage
  +4 / +6 / +8 / +5 for 1:00" nor attach to other ranged/magic damage (the modifier skeletons and effect
  registrations are kept but `isActive` is permanently `false`, ready to be restored);
  ② **now target selectors** — holding the card in the main hand opens the selection session (same target rule as
  Living Page: hostile ∪ neutral (pets excluded) ∪ untamed tamables, **players excluded**), and the confirmed target
  takes **spell damage** equal to the fixed base (4 / 6 / 8 / 5) plus the effect-card damage bonus (Ninja Stand
  "effect card damage boost" + Bookmark); **Directional Blast** additionally deals the **same damage** to other
  targets within 6 blocks; ③ **new FX, and the damage only lands at the FX hit moment** — Monster Laser spawns a
  **red laser line (infinite height)** above the target after a 0.5s delay and strikes it, the beam lasting 1 second;
  Monster Brick hurls a **brick** (the vanilla brick item icon, about the size of a zombie head, hovering briefly above the
  target head before dropping straight down) and shatters on impact; Orbital Strike spawns a **golden beacon beam (infinite height)** above the
  target after a 0.5s delay and strikes it, lasting 1 second with glowing splash particles on hit; Directional Blast
  detonates at the target after a 0.5s delay.

- **Per-card initial lock ranges** (user decision 2026-10-08): each selector action now declares its own
  **initial lock range** instead of falling back to the library's fixed 16-block default (previously every card
  except Living Page used it): Monster Laser **32**, Monster Brick **16**, Orbital Strike **24**,
  Directional Blast **24**, Living Page **32**, Suit Card - Misfortune **32**; **all friendly-targeting
  utility effect cards are unified at 16** (Berserk, Express Delivery, Luxury Feast, You Have I Have,
  Suit Card - Fortune). The declared value drives the client aim ray / radius highlight and the server
  confirmation distance alike, so a card now locks where it looks. The server confirms strictly against the
  session radius instead of `max(16-block fixed default, session radius)`. Every declared radius is at or
  above 16, so this is behaviour-identical for all existing actions today; it removes the latent case where
  the server would have been more permissive than the client, and keeps both ends reading one value.

#### Chips & Resources

- **"Electric Glove" chip reworked** (user ruling, 2026-10-05): the previous rule ("**any** ranged/magic damage during
  this effect-card cycle spreads") is replaced by: **using a damage effect card spends 4 charge so *this card's*
  ranged/magic damage also hits other targets within 3 blocks of the target** — the spread is now bound strictly to
  **that single use**, so unrelated ranged/magic damage (vanilla arrows, other mods' spells) no longer spreads.
  For **"Directional Blast"** the spread is computed **once, from its primary target only**, and resolved
  independently from the blast's own 6-block area damage — the two no longer trigger each other (no recursive damage).
  **A target that has already taken one spread hit will not take it again**: targets inside the overlap with the blast's own 6-block area are resolved once only (the spread lands first and the blast only fills the outer ring), instead of relying on vanilla's hurt-invulnerability window to cancel the second hit by accident.
- **The "Airbag" chip gained a follow-up ability** (user ruling, 2026-10-08): once it negates a lethal hit, it now
  **counters the attacker that dealt that damage** with a single counterattack, on the same damage pipeline as the
  other counter sources (the Pandaman sign's taunt / the Gunsmith sign's "Broken", i.e.
  `DiceCombatEvents.injectCounterDamage`): the base damage of the highest melee weapon in hand (bare-handed 1.0)
  plus the dice-battle attack bonuses and the equipped attack cards' rolls, then the seven-curses reduction, and
  optionally the "all-out attack" x1.5. Self-inflicted damage and sources with no attributable attacker (e.g.
  `/kill`'s `generic_kill`) are never countered; the negation itself, the 6-charge cost, the 1:00 cooldown and every
  other rule are unchanged (both loaders).
  **The same batch adds one more ability (user ruling, 2026-10-15): taking damage grants +1 charge (15-second cooldown)** —
  it hooks the damage event (any source, including environmental damage and self-inflicted hits) and keeps its cooldown in a
  **separate attachment**, so the two cooldowns run **independently and never block each other** (charge still accrues while the
  saving cooldown is running, and a hit the Airbag itself negates still grants the charge).
- **Behaviour / number adjustments to 7 existing chips** (user ruling, 2026-10-15; this batch has landed on **both P0 lines** (`neoforge-1.21.1` and `forge-1.20.1`), while `neoforge-26.1.2` and `fabric-1.20.1` follow in a later batch):
  - **Bank Card - Unlimited** - with no team, the payout after a Dice Blessing is now limited to players **within 32 blocks** of the wearer (the wearer is always included); with a team it is still every online teammate, with no range limit.
  - **Big Bowl Stew** - with no team, the target set is now explicitly **every player within 16 blocks** (the check goes through the shared team-relation entry point and no longer relies on the "no team ⇒ every online player" fallback); with a team it is still teammates only, filtered by the same 16 blocks.
  - **Magic Quiver** - the returned card is now **the one used this time** instead of **the first one used** (every use overwrites the record; nothing is recorded while on cooldown); the 30-second cooldown is unchanged.
  - **Eagle Scope** - the bonus against a marked target moves from **attack power** to **extra attack damage** (2 per Mark layer, resolved as a separate damage instance, same approach as Flashlight - Burst); both the bonus value and "applies 1 Mark layer on hit" are unchanged.
  - **Warp Engine** - the shared cooldown for dimension portals / Waystones goes **5:00 → 3:00**; ender pearls and the Ender Die's warp still have no cooldown.
  - **Perpetual Motion** - the top-up on a Dice Blessing trigger goes **6 → 8** (tops up to 8 when below 8); new: **-50% vanilla melee attack cooldown while equipped** (implemented as ×2 attack speed);
    **a side effect is fixed in the same batch**: the dice battle scales attack power by the vanilla charge coefficient, and
    doubling attack speed makes `cd` larger at the **same real clicking rhythm**, so rapid hits had their dice-battle attack power
    inflated as a side effect; the dice battle now **excludes this chip's attack-speed contribution**, so you only swing faster
    without raising dice-battle attack power (swing speed still doubles; with or without the chip, the same charging rhythm yields
    an identical dice-battle attack-power coefficient).
  - **Bookmark** - damage bonus for damage effect cards **+1 → +2**.
  - (**Abyss Reagent** / **Sensor Device** / **Airbag** adjustments are folded into their own entries in this version.)

- **"Abyss Reagent" name unified** (2026-11-02, all four lines): the display name, tooltip and every guide/handbook reference now read "Abyss Reagent" (zh_cn: `深渊试剂`, ja_jp: `深淵試薬`) instead of the old compound form.

#### Platform & Compatibility

- **The prerequisite library `starengine_lib` is upgraded to `2.0.0-SNAPSHOT.3`**: the new four-way mob
  classification and the attack / defense conversion formulas were pushed down into the library's `combat` package
  (`TargetCategory` for the four-way classification, `TargetBattleStats` for the base attack / defense table,
  `CombatFormula` for the pure conversion functions and `DiceBattleResolver` for opposed rolls and damage synthesis),
  so all three lines (1.21.1 / 1.20.1 / 26.1.2) share a single implementation and the formulas cannot drift apart.
  The library changes live on a separate `next` branch (the release line's main branch is on `1.0.5`), and all three lines of this
  mod move their `starengine_lib_version` to `2.0.0-SNAPSHOT.3` together. The library is still **JarJar-embedded**
  into the artifact as before, so the modpack must **not** carry a standalone library jar. This is a **major version
  bump** (`1.0.4` -> `2.0.0`), matching the library's own rule that changing existing semantics requires a major bump:
  this round removes the 20-point armor cap from the formula, which is exactly such a change.
  `2.0.0-SNAPSHOT.3` folds in the release line's `1.0.5` change (the "hostile target" item above): the
  library's `combat/HostileTargets` gains the private predicate `isAngerableTamedMount` (angerable and not
  tamed => counted as a hostile target), a **purely additive branch that changes no existing semantics**.
  `2.0.0-SNAPSHOT.2` adds the rest of this batch and re-calibrates the numbers: **`VanillaMitigation`** (pure arithmetic
  for the two vanilla magic-reduction channels - the Resistance effect and the Protection enchantment - applied after
  dice resolution), a re-calibrated defense curve (player base `2 -> 4`, armor coefficient `0.5 -> 0.30`, toughness
  coefficient `1.4 -> 0.85`; mob armor coefficient `0.5 -> 0.40`, toughness coefficient `1.125 -> 1.0`, hostile base
  defense `2 -> 0`, hostile base attack `5 -> 4`, neutral base attack `4 -> 3`) and a damage-floor overload
  `DiceBattleResolver.resolve(attack, defense, relativeFloorRatio)` with `RELATIVE_FLOOR_RATIO = 0.15` (the floor is
  "attack power x 15%" instead of a flat 1 point). **Breaking change inside the snapshot line**: the public constant
  `CombatFormula.ARMOR_DIVISOR` has been **removed** - the single shared divisor is replaced by per-side coefficients.

<!-- 内容与平衡性调整在此登记 -->

- **Synced the player-visible changes from the main line's `1.3.7` batch** (merged `multi-main`, 2026-10-04):
  the medkit re-log / dimension-change heal exploit is closed, sign rarities realigned, a Modern UI tooltip-frame
  compat layer added, the 26.1.2 economy-storage gap closed, the Fabric line caught up, and more - see the
  `## 1.3.7` / `## 1.3.6` sections below. Note the "Enigmatic Legacy" integration is removed **only on
  `fabric-1.20.1` and `neoforge-26.1.2`** (the mod does not exist for those lines); the two P0 lines keep it.

- **Villager trade prices raised across the board** (2026-10-29, both P0 lines): chip and card traders now use a new “tier floor + rarity offset” ladder, with separate floors per profession. **Chips**: L1→L5 cost **20 / 24-28 / 36 / 44-48 / 64** emeralds (previously 2-3 / 3-6 / 6-9 / 9-14 / 14-20); **cards**: **5-6 / 6-9 / 9-12 / 12-16 / 16-20** (previously the same 2-3 / 3-6 / 6-9 / 9-14 / 14-20). Within a tier, rare picks the floor, epic the midpoint and legendary the ceiling. Cards are additionally floored by MIN_EMERALD_PRICE = 5; chips are floored at 20. The ceiling of 64 comes from the vanilla emerald stack size (a hard clamp on the trade count in MerchantOffer). ⚠️ Villagers that already exist keep the offers cached in the save file; they only adopt the new table after levelling up or re-claiming a workstation.

- **Emerald Die now converts 1:1 to star coins; the 0.8 discount is gone** (2026-10-29, both P0 lines): with the Emerald Die equipped, emeralds in villager offers are paid with the **same amount** of star coins (9 emeralds → 9 star coins, 1 → 1, 64 → 64) instead of floor(0.8 × count) (9 → 7). The “1 emerald → 1 star coin” exchange entry is still hidden while the die is equipped. Reputation and Hero of the Village discounts are still vanilla behaviour and can still lower the final price; no hard floor was added.

- **“Strange Question Mark” gained a use cooldown** (2026-10-29, both P0 lines): 10 seconds on top of the animation, **238 ticks** in total. The cooldown is only applied and consumed when a draw actually starts; rejected uses (inside the animation window, or an empty event pool) neither apply nor consume it.

### Bug Fixes

- **Fabric 1.20.1: the seven new signs showed no tooltip**: the Fabric tooltip handler only matched 25 signs while the other three lines match 32, so alana / ame / deepseek / dorothy / jill / kangel / lingling rendered the item name alone - no active skill, no passive, no numbers. All seven now render their full tooltip again, including the KAngel fan counter and the Ame love-layer counter.

- **Five chip recipes were missing**: Flashlight - Burst, Fortune Stick, Abyss Reagent, Wireless Transmission Pole and Sensor Device now have shaped recipes on both P0 lines (their school materials follow the existing charge / healing / mark / starlight patterns).

- **Spell damage bonuses are now folded into the same damage instance instead of landing as a second, nested hit** (user ruling 2026-10-27 "must go back to a single settlement"; both P0 lines): the bonus used to be applied by dealing an extra `true_damage` hit inside the Pre phase of damage resolution, so one spell hit walked through "being hit" twice - absorption clamping, flat chip mitigation (Airbag / Whetstone / Detective / ChouTianJiang), the weak-mark multiplier, per-hit passives, damage numbers and hit sounds all resolved twice, and third-party mods captured two separate hits. The bonus now joins the **same damage instance before armour** (1.21.1 hooks `LivingIncomingDamageEvent`, 1.20.1 hooks `LivingHurtEvent`, both at the highest priority), settling exactly once through the identical pipeline (armour / resistance / Protection / absorption / incoming-damage multipliers / chip mitigation). **Numbers**: spell damage that goes through `astral_dice:card_spell` (every P0 damage card and spell) is exactly what it was before (neither that source nor the old `true_damage` respects armour), and Protection IV plus Resistance II / IV still keeps the 0.216 / 0.072 multipliers. The bonus now follows the **source of the incoming hit**, though - if that source is reduced by armour (melee, arrows, some third-party spell types), the bonus is reduced by the same armour pass and lands lower than before (roughly x0.30 with armour 20 / toughness 8); that is the intended consequence of sharing the pipeline. On combo hits the bonus can also be swallowed together with the base hit by the invulnerability window (the old bonus source had `bypasses_cooldown` and always landed); What changes is everything that used to be counted twice. The now-dead re-entry guards were removed, and `docs/features/neo-to-forge-porting-mapping.md（已删除 2026-11-05）` was added as the neo-to-forge porting baseline.
- **Spell damage bonuses now bypass armour while sharing every other stage, and AOE hits count as attack behaviour** (user ruling 2026-10-27; both P0 lines): once the bonus was folded into the same hit, a base source that armour reduces (melee, arrows, some third-party spell types) also dragged the bonus down. The handler now pre-compensates before the armour pass (it solves for the amount whose post-armour value equals "post-armour base + bonus"), so the bonus effectively bypasses armour while resistance / Protection / absorption / incoming-damage multipliers still apply exactly once - matching the numbers of the old stand-alone true-damage hit. When the base source already bypasses armour (every damage card and spell in this mod) the amount is simply added, with no extra work. In the same batch the blessing/descent countdown start and the detective concealment break moved ahead of the AOE gate, so **every target an AOE touches counts as one attack** (counter-chain damage still returns early), while dice-battle settlement still only happens for the primary target. Combo hits keep sharing the base hit's cooldown behaviour (no separate cooldown bypass).

- **The Lingling sign +5 bonus is now limited to dice battles, and every counter-attack outlet de-duplicates within 1 tick** (user ruling 2026-10-27; both P0 lines): the sign used to add +5 to any damage dealt to a target clung to by 「Reinforced Repulsion」, including spell, skill, ranged and environmental damage; it now applies **only inside the dice-battle settlement** (the standalone +5 damage handler in `event/LinglingSignEvents.java` is gone on both lines and the single remaining add site is the dice-battle final value in `combat/DiceCombatEvents.java`), with the tooltip and guide text on all three languages updated to say dice battle. The same batch fixes duplicate counter-attacks: the Pandaman taunt, the craftsman break-dodge, the Rat Shield and the airbag all share one injection point, but that point only blocked recursive counter damage, so a single swing that dispatched several damage events (the extra-damage segment of this mod, third-party multi-hit attacks) counter-attacked more than once — they now share a 1-tick per attacker/victim window (`combat/DeathTriggerGuard.java` gains `claimPair`), so one swing computes exactly one counter hit.

- **Melee dice battles on 1.20.1 no longer ignore the Rat Shield and absorption hearts** (P1, forge-1.20.1): on 1.20.1 the dice battle rewrites the damage amount in `LivingDamageEvent`, while the Rat Shield (which only blocks a single hit no larger than the remaining absorption) hooks the earlier `LivingHurtEvent` — so the shield did nothing, absorption was consumed for free and the red hearts took the full hit anyway. Shield clamping and "absorption is spent once, on the final value" now live in a single exit, `settleDiceDamage`: the shield and absorption balances are snapshotted in `LivingHurtEvent` (HIGHEST) before the platform consumes them, and both the player-attack path and the "mob melee vs player" path must go through it. The same patch fills in the Weak Mark x1.10 that the 1.20.1 mob path was missing entirely, and stops the berserk backlash from firing once per AOE target / once per spell bonus segment. On 1.21.1 the shield and the Weak Mark already applied at the right stage, so only the backlash deduplication was mirrored. ⚠️ Refined on 2026-10-28 (batch F: explicit absorption balance): the shield / absorption balance used to be reconstructed from an implicit timeline threaded through the event chain — a nested hit inside the window (extra damage, sign splash, backlash) was treated as already accounted for and dropped entirely, while a low-priority branch rewriting the amount (chip flat reductions, sign +5, Weak Mark) left the deducted amount disagreeing with the real balance, and a bubble reducing the hit to zero could even inflate yellow health. The balance is now **registered explicitly** (weak key + game tick, auto-expiring across ticks), nested hits settle against the real balance, and the four chip reduction branches (bubble / whetstone / detective / Kangel) reconcile in a single try/finally pass; the sign +5 and the Weak Mark are aligned the same way.

- **Event-card penalties now go through the normal damage pipeline** (both P0 lines): "Learn From Others" used to subtract 8 HP with `setHealth`, bypassing armor, resistance, Protection, shields, damage reduction and every last-stand check — it could even leave a player at 0 HP without dying; "World Collapse" (4) and "Problem Delivery" (2) used a source-less damage type, so kills were never attributed and a 10-tick invulnerability window swallowed the hit entirely. All three now share one exit: the `unreducible_damage` type (ignores armor / Protection / resistance, bypasses the hurt cooldown, still blocked by creative and respawn invulnerability) with the event triggerer as the kill credit. **Side effects to be aware of**: penalties can now actually kill (the old "0 HP but alive" anomaly is gone), and mobs will hold aggro against the triggerer because of it. **Same-day follow-up (P2-5)**: these penalty hits also used to count as "attacked by a hostile target" — the berserk backlash re-ran on `unreducible_damage`, and event-card penalties counted as a hit in PvP — so a single hit could trigger the sign hurt passives / Buffer Shield / Vampire siphon twice. `unreducible_damage` and `card_cost` are now excluded from `isHostileAttack` (both lines, byte-identical).

- **The dice damage type now bypasses the hurt cooldown** (both P0 lines): `astral_dice:dice_damage` was added to the `bypasses_cooldown` tag — before this, "counter injection" and the Crimson Dice self-damage on a roll of 1 were swallowed whenever the victim had been hit within the last 10 ticks (the same reason the King’s Power self-damage was moved to `card_cost`).

- **The Vampire Sign (Papara) heals the same amount on both lines** (both P0 lines): 1.21.1 used to heal from the pre-absorption damage while 1.20.1 healed from the HP actually lost after absorption, so the two lines disagreed whenever the target had absorption hearts; both now use the latter (the 1 HP minimum is unchanged). ⚠️ Refined on 2026-10-27 after the in-game pass: the heal base is now the **settled landed amount** (`applied` / `landing`), so a hit fully absorbed by a shield / yellow health only heals the 1-point minimum instead of the pre-settlement figure.


- **Killing an "Undercover Investigation" target with ranged / magic damage fired the "Investigation Stage" event twice** (2026-10-27 user report): damage cards and spell bonuses deal their extra hit **inside the Pre phase of damage resolution** (`true_damage`, which bypasses invulnerability frames). When that bonus hit is what kills the target, the platform dispatches the kill event in the **first** `LivingEntity#die()` (the `dead` flag is not set yet), and the outer hit then runs `die()` again — two `LivingDeathEvent`s for one corpse, so the stage advanced twice (+2 instead of +1) and the event card / action bar played twice. Melee never takes that nested path, which is why it only showed up on ranged / magic kills. The kill hook now **clears the target's undercover source on the first dispatch** (the same semantics as clearing it when the effect is removed) and bails out on cancelled events, so one death settles exactly once. (P0 lines: neoforge-1.21.1 + forge-1.20.1)
- **The Smart Watch chip handed out two cards for a single kill** (same root cause as "Undercover Investigation", 2026-10-27 user report): spell bonuses land as a nested true-damage hit, so one death dispatches the kill event twice and every kill reward fires twice. Kill rewards are now de-duplicated per entity UUID + channel (only the first dispatch in a game tick counts), so one kill hands out one card; the same batch also excludes the LingLing sign "tracked target +5" from that nested true-damage hit (2026-10-27 correction: that guard already excluded the nested segment, so "+10" never happened - it has always been +5 once). (P0 lines)

- **On 1.20.1 the LingLing sign passive "damage from the sign owner to an attracted target +5" never actually applied**: 1.20.1 resolves the dice battle by **overwriting** the final damage value inside the damage event, so the +5 added at an earlier stage (before armour) was discarded every time — and because the passive requires an equipped dice and sign, the dice battle was always active, so the passive effectively did not exist on 1.20.1. It now hooks the final damage stage (after the dice battle); measured over 16 pairs, a tracked target loses a median of 5 more health than an untracked one. (forge-1.20.1)

- **Seven melee dice-battle correctness fixes landed together (1.20.1 side was the worst)** (2026-10-27, P0 both lines): on 1.20.1 the player victim goes through `Player#actuallyHurt` (overridden, does not call super), which **lacks** the extra absorption deduction the mob path performs after the event — so the dice-battle write-back left a phantom yellow-health balance behind (8 absorption hit by 20 damage ended at 12). Additionally: attacking a legal "Dice Blessing" target **without** a die equipped multiplied the Weak Mark +10% twice (x1.21); the Seven Curses multiplier was dropped entirely on the mob melee path; battles with extra damage made every "on hit taken" passive fire twice; the LingLing sign +5 raced the chip damage reduction and the airbag inside the same priority bucket (still +5 after the airbag zeroed the hit); the "marked target => +1" rule was missing on the mob path; and the Sister passive "clear bonus on a single hit above 10" read the pre-armor value, so it practically never triggered during dice battles. All fixed; both lines compile, in-game verification still pending. ⚠️ **Two more gaps surfaced during the in-game pass** (2026-10-27 22:1x): (1) the Sister passive cleanup ("clear the bonus when a single hit lands for more than 10") was only wired into the player-attack path, so a mob melee dice battle (`resolveMobMeleeAttack`) skipped it — 22 damage from a mob left the bonus untouched; the cleanup now lives in the shared settle exit (`applyAlanaBigHit`) and judges the **landed red-heart amount**. (2) the Vampire Sign drain heal now uses the settled landed amount as well (see the Papara entry above). ⚠️ Review follow-up on 2026-10-28 (N1 / N2 / N6): the Sister passive now judges the **landed amount** (`landing = finalDmg - min(finalDmg, absorption)`); the mob-melee "target is marked ⇒ +1" multiplier moved **before** `finalDmg *= victimFactor` — this one **changes numbers**: against a player that 1 point is now scaled by the same damage instance's multipliers (e.g. the Ender Dice ×1.4 in rain / underwater); and the per-tick reconciliation now requires "the phantom amount was left untouched" before clamping back, so a legitimate absorption gain inside the same tick is no longer reverted. Also removed the now-empty `@EventBusSubscriber` and unused imports on `PaparaSignItem` and corrected two javadocs / comments.

#### UI & Interaction

- **The attack-power bar now shows every attack-power bonus** (2026-10-25): the attack-modifier chain carried 23 (1.21.1) / 24 (1.20.1) copy-pasted client-side guards, so client evaluation bailed out and the HUD only reflected 10 of the 33 / 34 modifiers — chips such as the Electric Sword silently never moved the number even though the server applied them. Client evaluation now runs the whole chain behind an explicit display-snapshot flag (`DiceCombatContext.displaySnapshot`, set only when the client computes a value for display; real combat builds the context on the server with it false), so the "no client evaluation for non-display purposes" rule stays intact. Two things remain excluded, per the ruling: **the held weapon itself** (main + off hand, enchantment bonus included, recomputed from attribute modifiers) and **dice-battle random rolls** (the attack-card modifier does not roll in display mode). Target-conditional bonuses that need a real target (mysterious detective's marked-target +3, the investigation stage vs hostile / boss targets) can only show their target-less value. (P0 lines: neoforge-1.21.1 + forge-1.20.1)

- **Fixed the card choice screen's unclickable card frames, cards lost on death, and leftover sessions** (2026-10-17 review P1/P2/P3):
  ① the virtual card slots live at the hidden coordinate `-10000`, while the screen's press detection and drop target only
  tested vanilla slot coordinates, so **the card frames could never be clicked** and drag-to-place / drop-to-revert /
  double-click-to-retrieve / drag-back-to-inventory were all dead code; hits now check inventory slots first and fall back
  to the screen-drawn frame area, making all four interactions reachable; ② on death the player entity is replaced outright,
  so the old menu was never closed, losing the cards in its slots and leaving an unresolved session behind (further opens
  were always rejected as "already open"); the screen is now closed at the moment of death, **dropping the cards at the death
  spot** and clearing the session, without touching the logout fallback; ③ the 1.20.1 open path used to always report success
  — it now re-reads the open menu after opening and rolls back with a `reject:reason=open_failed` log on failure (matching 1.21.1).

- **Fixed the card-choice screen swapping with an occupied inventory slot and open failures leaving a stuck session** (2026-10-17, third small-fix round):
  ① dragging a card back onto an inventory slot **already holding a different item** made the vanilla click fall through to the
  swap branch, trading the two stacks; the screen now pre-checks the target slot and only sends the placement click for an
  **empty slot** or a **same-item slot with room**, otherwise it sends nothing and the card **returns to where it came from**
  without being lost; ② opening the screen is now wrapped in a failure backstop: if building the menu or encoding the extra data
  throws, the session is cleared and `reject:reason=open_failed` is logged, so the player is no longer permanently treated as
  "already open"; ③ corrected two factually wrong comments (`isAlive()`'s real definition, and 1.20.1 dispatching the death
  event only once) plus the spectator notes in the design document.

- **Fixed the Card Trader and Chip Trader showing the same job site** (reported 2026-10-23): both professions used vanilla's **shared** "acquirable job site" tag, so any third-party overlay that enumerates job sites per profession (Just Enough Professions and the like) listed the very same blocks for both — the block icon on the two cards was identical. Each profession now uses its own **dedicated tag** (`astral_dice:card_trader_job_site` / `astral_dice:chip_trader_job_site`) and only accepts its own block. The vanilla shared tag is **still kept**, so unemployed villagers can still spot and claim a job site and the profession-gaining path is unchanged. (P0 lines: neoforge-1.21.1 + forge-1.20.1)

- **The shop shelf now shows the discounted "Gawu Slash" card face while the Hufa sign is worn** (2026-10-25): the Hufa sign's passive lowers Gawu Slash's in-battle cost from 4 to 3 points, but the 64x64 card art has the cost pips painted into it, so the shelf kept showing 4 points. With the sign equipped the shelf draws `attack_card_meito_discount.png` instead. Pure client-side and read-only: it only reads the synced Curios cache and falls back to the original face when the new asset is missing.

#### Damage & Resolution

- **Fixed two PvP misreads on the KAngel Sign: the "Fan" mark and the wearer's indicator shared one status** (2026-10-17): the wearer's
  fan-count indicator and the "Fan" mark applied to targets used to be **the same status**, so ① when two KAngel Sign wearers fought each
  other, the attacker's own indicator was read as "she is a Fan" - **incorrectly shaving 1 damage** off her hits; ② when a KAngel Sign wearer
  who had been marked as a Fan by someone else had her fan count change, the indicator refresh (remove then re-apply) **wiped the mark**
  the other player had given her. The two are now separate statuses: **"Fan" means the target mark only** (the sole check for "is a Fan" and
  for the -1 damage), while a new **"Fan Count" indicator** only shows the wearer's own fan count (level = fan count, icon = the original
  Fan icon; the gold-outlined variant belongs to the Fan mark - see the icon-attribution swap below); unequipping the sign now clears only
  your own indicator and no longer touches marks given by others.
  Fan counting, persistence through death, the reset on unequip, Two Hearts as One and the -1 value itself are all unchanged.
  Criteria: two KAngel Sign wearers hitting each other no longer have their damage reduced by 1; a marked KAngel wearer keeps her mark
  after her fan count changes.

- **Swapped the icon attribution of the KAngel Sign's two effect icons** (2026-10-17): the gold-outlined variant now belongs to the
  **target mark** `kangel_fan` (applied to Fans), while the wearer's own **"Fan Count" indicator** `kangel_fan_indicator` uses the
  **original** `images/粉丝.png` (a byte-for-byte copy). Effect ids, registration, language keys and all behaviour are unchanged - only the
  icon visuals swapped. Previously the indicator carried the gold outline and the target mark used the plain icon, which read backwards
  against "I have been marked as a Fan" versus "this is my own fan count". Both icons are still produced deterministically by
  `tools/gen_kangel_fan_indicator_texture.py` (`--check` idempotent), byte-identical across the two P0 lines.

- **Fixed the Ame Sign's "Emotional Overdose" settling several times when it expires naturally** (2026-10-17): the expiry should
  remove **4** Love stacks and raise the Love cap by **1** exactly once, but it settled once in each of three consecutive game
  ticks (Love 8 -> 4 -> 0 and cap 20 -> 21 -> 22 -> 23 - 8 extra stacks lost and 2 extra cap points gained). Cause: settling also
  refreshes the Love stack display, and that refresh removes and re-applies the Love effect - right while the player's effect list
  is being iterated for removal, so that tick's removal was skipped and silently ignored by the game, leaving the already-expired
  "Emotional Overdose" to expire again on the next tick until the stack count stopped changing. The settlement is now **queued and
  applied at the end of the same tick, in the server tick's closing phase**, and de-duplicated per expiry - however many times the
  expiry is dispatched, one natural expiry now settles **exactly once**. Milk / command removal / unequipping the sign still do
  **not** settle, and everything else (per-stack attack and defense, max health, the instant heal and speed bonus, persistence
  through death, the 30-second on-hit stack) is unchanged. Criteria: cast it, wait for expiry and read exactly one
  "Love -4, cap +1".
- **Fixed the four damage effect cards occasionally dealing 1 less damage** (2026-10-08): Monster Laser / Monster Brick /
  Orbital Strike / Directional Blast deal **fixed** damage (4 / 6 / 8 / 5), but they used to be shaved by the vanilla
  hurt-invulnerability rule - if the target had been hit by a **smaller** amount within the previous 9 ticks
  (for example 1 point per second of daylight burning), the hit resolved as "this damage minus that smaller damage",
  so the brick showed 5 and the laser 3. These four cards now follow the same rule as true damage / skill damage:
  their damage is **no longer affected by the hurt-invulnerability window** and always lands at its listed value;
  the Living Page and the Huo curse card now also always land their full spell damage. Targets overlapped by both the
  "electric glove 3-block splash" and the "directional blast 6-block area" in one play are still settled only once
  (that protection was already changed to explicit bookkeeping and is unrelated to this fix).
- **Fixed doubled FX duration for the four damage effect cards on Fabric 1.20.1** (2026-10-07, Fabric line only):
  the Fabric event-subscriber list registered `DamageCardFxScheduler` **twice in a row**, and the Fabric event bus
  (`LoaderBus#add`) does not de-duplicate while dispatching that event once per server tick => the scheduler ran
  **twice per tick**, halving every card's FX duration along with the moment its damage lands (delay 0.5 s -> 0.25 s,
  beam lifetime 1 s -> 0.5 s; the damage values themselves are unchanged).
  The duplicate line is removed and all 51 registered class names are now unique (the other three lines register
  their listeners by annotation and never had this duplicate).
  Criteria: the bus reports exactly 1 listener for this class (2 before the fix), and the four cards FX durations
  return to their nominal values on a cold start.
- **Damage number display reworked** (user request 2026-09-26): numbers **no longer follow the target around** -
  the position is fixed at the moment the damage resolves and sent by the server; the existing drift-and-fade
  effect is kept, with an added **±30° random spread** so simultaneous numbers no longer overlap exactly.

- **A mob with no `attack_damage` entry in its attribute map crashed the whole server when it hit a player** (2026-11-02, all four lines, fixed): the attack value was read without checking that the attribute exists, so the hit threw (visible as `Ticking entity`); the check now runs first and a missing attribute counts as 0.

#### Platform & Compatibility

- **Fixed Forge 1.20.1 being completely unable to start because the library dependency declared no version
  range**: 1.20.1's `mods.toml` had **dropped `versionRange`** for the `starengine_lib` dependency, following
  the "library is checked for presence only" decision - but the two loaders do not share that semantics. On
  Forge, FML falls back to `IModInfo.UNBOUNDED`, which decompilation shows is built by
  `MavenVersionAdapter.createFromVersionSpec("")` (the static initialiser is a bare `ldc ""`) => the resulting
  `VersionRange` has **zero restrictions**, and Maven's `VersionRange#containsVersion()` **always returns false
  for a range with no restrictions** => this `mandatory=true` dependency can **never be satisfied**, so startup
  hard-fails during FML dependency sorting with
  `Missing or unsupported mandatory dependencies: Mod ID: 'starengine_lib' ... Expected range: ''`
  (the NeoForge lines fall back to a different default and were verified to start from the same build => the old
  wording **only holds for NeoForge**). 1.20.1 now writes `versionRange="*"` explicitly: measured against Maven,
  `"*"` parses to a **single restriction with no bounds**, so `containsVersion()` returns true for every version -
  exactly "presence only", and it is a constant that cannot drift with the library version.
  Criteria: the shipped `META-INF/mods.toml` carries `versionRange="*"` on the library dependency, and a cold
  1.20.1 client start logs neither `Missing or unsupported mandatory dependencies` nor `Expected range`, with the
  mod loading normally.

- **Fixed the Jade armor row not showing Defense on 1.20.1**: the 1.20.1 Jade compatibility Mixin declared its
  redirect handler as `static`, but that line runs Mixin **0.8.5** (supplied by Mixin Booster) - 0.8.5 ends
  `Injector#checkTargetForNode` with `checkTargetModifiers(target, true)`, which **requires the handler's
  `static` modifier to match the injected method exactly**; the injected `EntityArmorProvider#appendTooltip` is
  an **instance method**, so loading the class threw
  `InvalidInjectionException: 'static' modifier of handler method does not match target` and the whole Mixin was
  dropped (the config is `required:false` => only a WARN, the game starts and the feature silently does nothing).
  It is now **non-static**, with the parameter list unchanged (Redirect derives the expected parameters from the
  redirected call's own bytecode, independently of the handler's static-ness).
  ⚠️ **The NeoForge lines keep their `static` handlers**: they run Mixin **0.8.7**, where that same spot was
  relaxed to `checkTargetModifiers(target, false)` and only rejects a non-static handler on a static method.
  Criteria: a cold 1.20.1 start logs zero `Mixin apply for mod` failures and no `InvalidInjectionException`.
- **Added the missing HUD icon for the "Concealment" effect on Fabric** (2026-10-04): the effect was registered on
  Fabric but its texture (`textures/mob_effect/concealment.png`) never came over with the port, so the icon rendered as
  a missing texture. It is now a **byte-for-byte copy** of the texture used by the other three lines (sha1
  `d099ddc7e9da`, 224 bytes). The `scripts/verify/verify_effect_icons.py` gate therefore goes FAIL → PASS (100% icon coverage
  across 211 effects on four lines).

- **Fixed the target selector HUD hint text being completely invisible on the 26.1.2 line** (2026-10-07,
  26.1.2 line only): with a target selected, the centered hint below the crosshair (target name - distance -
  tag) showed **not a single glyph** on this line, while the log reported nothing at all. The cause is that
  26.1.2 replaced the vanilla text entry point with `GuiGraphicsExtractor#text(...)`, whose very first
  statement is `if (ARGB.alpha(color) != 0)` - **an alpha of 0 returns immediately without submitting any
  text and without any error**; the three highlight colors used by that overlay (friendly green
  `0x55FF55` / hostile red `0xFF5555` / neutral yellow `0xFFFF55`) are **6-digit RGB without alpha**, so
  alpha is always `0x00`. 1.20.1 and 1.21.1 have `Font#adjustColor`
  (`(color & 0xFC000000) == 0 => color | 0xFF000000`, the old alpha-0-means-opaque convention), which this
  version removed, so the **other three lines do not have this defect**. The colors are now explicit ARGB
  (`0xFF55FF55` / `0xFFFF5555` / `0xFFFFFF55`) with identical RGB visuals, and the other three lines are
  **deliberately left unchanged** (a per-version vanilla API semantics difference, registered in
  `docs/compat-26.1.2-neoforge.md` section 6.4). The box outline of the same feature
  (`TargetSelectionHighlighter`) only reads the RGB components and is unaffected.
  Criteria: with a selection session active and the crosshair on a mob, the HUD screenshot shows text
  pixels matching those color values at that position (zero such pixels in the same scene before the fix).
- **Aligned the Forge 1.20.1 `AP_EVENT_FIRE` machine-line key** (2026-10-13, 1.20.1 only): this line's event dispatch log wrote the last field as `targets=`, which did not match the 1.21.1 blueprint / NeoForge lines and the test contract (`targetsFinal=`) - so the 1.20.1 event cases could not match that line. It now reads `targetsFinal=`, making both lines byte-identical (no player-visible change).

- **Fabric 1.20.1 was missing 6 signs’ recipe-book unlocks, and the Misaki Sign recipe had the wrong ingredient** (2026-11-02, fixed): alana / ame / dorothy / jill / kangel / lingling had no `advancements/recipes/misc/*_sign.json` on that line, so their recipes were reachable only through JEI and the handbook and never appeared in the recipe book; the Misaki Sign now uses `star_plate` instead of `golden_star_plate`, matching the other three lines.

#### Text & Handbook

- **Fixed the uncolored damage number on the four damage effect cards, plus a permanently-zero "Ranged and Magic Damage Boost" line**
  (2026-10-04): ① the damage value used to be passed through `Component.translatable(key, value)`, which makes the value a
  **sibling component inheriting the parent style** — the inline `§e` never covered it and the number rendered grey; it now
  goes through `tt(...)` (same pattern as Living Page); ② after the four cards lost their damage boost, the
  "Ranged and Magic Damage Boost" summary is always 0 ⇒ the line is now hidden when there is no bonus.
- **Three damage effect cards' tooltip durations now use the time colour, and the Japanese tooltips no longer
  reset their line colour after a value** (2026-10-06, all four lines): ① on **Directional Blast**, the "0.5s until
  detonation" text was drawn in the **value colour (yellow §e)** — the tooltip colour rules reserve yellow for values
  and **blue §9** for durations — so it is now blue in all three languages (the same line on Monster Laser /
  Orbital Strike was dropped entirely by the 2026-10-15 description trim, see "Three damage effect cards'
  descriptions trimmed" below); ② in **Japanese**, the tooltips of **Crimson Dice (high roll) / Obsidian Dice (explosion) / Weird
  Dice (low roll)** and the **"Fight Poison with Poison"** effect description ended their value with a **reset
  code §r**, which resets to white: Japanese puts the verb after the value, so that trailing text was drawn
  **white** on the tooltip's own colour — gold / red for the three dice, gray for the effect description. Those
  values now carry that colour, so the text after them keeps it; for ② only `ja_jp` was affected.

- **"Monster Brick" card rework**: it no longer hurls a trailing oversized brick block on a parabolic arc; it now throws a
  **brick** (the vanilla brick **item** icon, 0.5 blocks across ≈ an adult zombie head) above the target's **head**, hovers for
  ~3 ticks, then drops **straight down** under gravity and resolves on contact (damage unchanged); the guide book and item
  tooltip text were updated to match (both languages).

- **Fixed doubled impact sound on damage effect cards**: the impact no longer plays two generic hit sounds at once; hit
  sounds from other sources (living page, fire card, etc.) are unaffected.
- **Removed texts that exposed internal mechanics** (2026-10-10): the bracketed notes in attack/defence card tooltips, the same notes in the guide, and the "sold out" hover hint; button tooltips now keep only the button name (e.g. "Transfer", "Starlight Exchange").
- **Three damage effect cards' descriptions trimmed to "how to use it + spell damage"** (user ruling, 2026-10-15, all three
  languages): the item tooltips of Monster Laser / Monster Brick / Orbital Strike no longer mention the delay in seconds, the
  laser colour, the beam duration or the thrown prop - they keep only "aim at a hostile target: deals X spell damage". Those
  details remain fully documented in the guide book (the guide is the detailed reference). Directional Blast keeps its
  "6 blocks" radius information and is unchanged.
- **"Abyss Reagent" description loses its bracketed notes** (2026-10-15, all three languages): the item tooltip and guide
  entry drop the "(lose 2 on unequip)", "(yellow hearts)" and "at least 2 points when effective healing is below 1" notes and
  keep only the main body - +2 healing layers on equip, and damage absorption equal to effective healing x2 when healing
  triggers (mechanics and numbers are unchanged; only the extra notes are gone).
- **New "Combat System Changes" guide entry** (2026-10-15): the guide's first chapter (Getting Started) gains a page that
  summarises this dev line's combat changes for players - the dice-battle damage chain (critical hits apply to the base segment
  only; weapon enchantments, dice rolls and cards are never multiplied by it; the defender's Protection and Resistance reduce
  the final damage proportionally), attack speed no longer affecting dice-battle attack power, the extra damage channel, the
  four systems (Starlight / Healing / Marks / Charge), the dodge and counterattack rules, and the damage number colours
  (red = attack power and extra damage, green = spell and skill damage). All three languages.
- **Sign English / Japanese names now use the official wiki character names instead of machine-translated Chinese titles** (2026-10-26, both P0 lines): sign ids were always Astral Party character names, but the English names were machine-translated job titles (Secret Detective Sign / Cult Leader Sign / Bartender Sign / Sister Sign) and the Japanese names mixed in Chinese titles (超天酱 / 地雷女 / 怪力乱神 / シスター / バーテンダー) ⇒ they now use the official names (`Bonnie Sign` / `Jill Sign` / … and `ボニーのスタンド` / `ジルのスタンド` / …; 58 English and 23 Japanese occurrences per line, including prose references in tooltips, the guide and chat messages). The Chinese side (job-title style such as 秘密侦探立牌) is unchanged. Authoritative table `tools/sign_display_names.json`, puller `tools/sign_names_from_wiki.py`, gate `tools/verify_sign_display_names.py` (rule: `docs/agent/AGENTS-full.md`〈立牌 / 物品英日命名规则〉).
- **Sign handbook entries no longer repeat the recipe list** (2026-10-26, both P0 lines x three languages): the guide text of seven signs (lingling / nardis / kangel / ame / sherry / hanna / megas) duplicated a "Recipe: ... (tier)" line even though every entry already has its own crafting page, so all of them were removed (zero recipe mentions remain in `guide.entry.*` across the P0 languages). Three entries (nardis / sherry / hanna) contained *only* that recipe sentence, so their whole text page was dropped (one page fewer per entry, and the matching lang key removed, 1,062 -> 1,059 keys per P0 line); the other four keep their skill and effect descriptions with only the recipe sentence excised.



- **Tooltips now say *what* a thing does, not *how* it is computed** (user ruling, 2026-10-26): tooltips no longer explain resolution order, stacking rules, timers/icons, stack caps or arithmetic, and stay within 4 lines. First cleanup: the effect-card line of the Bartender Sign active, shortened from "each card instantly heals 2 HP (stacks per card, each card is its own heal…; three effect cards grant no timer or icon)" to **"Effect card: target heals 2 HP"** (all three languages).

- **Handbooks no longer repeat recipe lists** (user ruling, 2026-10-26; P0 builds, all three languages): the "Recipe: …" sentence is gone from sign handbook entries (each entry already has its own recipe page); 7 signs were affected and their skill/effect text is untouched.
- **Fixed the slot header of chip / dice / sign tooltips showing a raw translation key** (2026-10-26, both P0 lines, three languages): Curios uses `curios.modifiers.<slot>` as the header key of the attribute block, and the mod's three custom slots had no translation, so an attribute-granting chip displayed `curios.modifiers.chip` verbatim. Added `curios.modifiers.chip` / `.dice` / `.stand` in all three languages ("When worn as chip:" / "When worn as dice:" / "When worn as sign:"), 1,059 -> 1,062 keys per P0 line.
- **Fixed the Dorothy Sign active tooltip reverting to older Chinese text** (2026-10-26, both P0 lines): the batch that reverted the Bartender exception also touched `tooltip.astral_dice.sign.dorothy_active` in the same file, restoring the pre-change wording instead of the "Comedienne" effect description. It is back to the intended text and both P0 lines are now byte-identical.
- **Fixed the Bartender Sign active tooltip rendering a literal `\n`** (2026-10-26): the tooltip-slimming change double-escaped the line breaks, so the game showed the characters `\n`; affected Chinese / English / Japanese on 1.20.1 and English / Japanese on 1.21.1 (this is the state of the already-published 1.5.0-rc.3 builds). All three languages on both lines are fixed now.

- **Chip handbook entries now say how to obtain chips** (2026-10-28, P0 two lines x three languages): every chip entry's recipe page pointed at a crafting recipe that is disabled by default, so the guidebook showed a broken recipe page for **62 chips**. Those pages are replaced by a "where to get it" note (trade with the Chip Trader at the Chip Shop; craftable only when the server turns on `enable_chip_recipes`), and the five chip entries that had no recipe page got the same note. As part of the same batch (2026-10-28) the gate `scripts/verify/verify_chip_acquisition.py` turned **stale_page** (a crafting page still shown) and **no_note** (no acquisition note) from warnings into **fatal checks** — only `no_page` stays a warning, which is expected after this ruling — and the gate is now wired into CI as the `Check chip acquisition gate (P0)` step, covering the two P0 lines with the cross-line parity check.

#### Input & UI

- **Chip shop UI interaction fixes (2026-10-13)**: the Confirm / Refresh buttons' pressed ("push") texture now only appears briefly **after a click**, and no longer switches on mouse hover; hovering a chip icon now overlays a **grey translucent highlight** on the icon (matching the hover indication in the card shop and player transfer screens).
- **Fixed event card text lingering after fade-out**: once the event card finished its shrink-and-fade animation, its name and timer text stayed on screen for about half a second longer; the text now fades out together with the card.

#### Items, Chips & Trading

- **Fixed the chip shop block rendering as a purple-black missing model**: its Blockbench-exported model used a 30° rotation, which vanilla rejects, so the whole model failed to load; the two elements now use a legal 22.5° tilt and the block renders correctly in the world and in inventory (the card shop was unaffected).
- **Fixed the chip shop block facing away from the player when placed**: its screen side was modeled on the opposite face compared to the card shop, so placed blocks always showed the back; the orientation mapping is corrected and the screen now faces the placing player in all four directions.
- **Fixed the Card Shop block not facing the player when placed**: it always faced north regardless of where the player looked; it now faces the player who placed it.
- **Fixed the Card Shop block's break particles showing the purple-black missing texture**: they now use the block's own texture.
- **The Chip Shop is now in the axe-mineable tag**: it is a wooden block like the Card Shop, but only the Card Shop was listed under `mineable/axe`, so an axe was no faster than bare hands on it; it is now listed as well (each line uses its own tag directory), matching the Card Shop. (P0 lines)
- **Fixed the Starlight exchange "base value floor" defect: Starlight from the Bank Cards and the Star Coin Hammer is now fully convertible** (user ruling 2026-10-24; P0 lines: neoforge-1.21.1 + forge-1.20.1): the Bank Card - Low / High Balance used to treat their +4 / +7 as a **permanent base value (floor) while equipped**, and spendable Starlight was computed as "current Starlight - base value" - so Starlight could never be spent below the floor and the cards' own 4 / 7 points **could never be turned into Star Coins**; the unequip ledger revoke also had to dodge `set()`'s floor lift. They are now **ordinary equip grants**: Bank Card - Low Balance / High Balance / Unlimited and the Star Coin Hammer grant **4 / 7 / 3 / 5** Starlight once on equip (still through the equip-session latch, with the actual gain booked, and still revoked from the ledger on unequip). **All ordinary Starlight is convertible**: an exchange computes the coins from the current Starlight and deducts an **even amount** (`coins x 2`, keeping an odd remainder of 1), then, **on a successful exchange**, replenishes Starlight by the sum of the four worn items (a plain add - **no equip ledger entry**, no latch, capped at 32). Criteria: wearing only the Bank Card - High Balance (7 Starlight) and exchanging everything yields 3 Star Coins and **7 -> 8** Starlight; wearing all four (19) gives **19 -> 20** after an exchange; with fewer than 2 Starlight nothing is exchanged and nothing is replenished.

- **The Great Detective’s skill picker froze during global events** (reported 2026-10-29, both P0 lines): the event-choice screen is now fully decoupled from the global-event timer — it opens normally while an event animation or another event is running, confirming applies immediately, and the countdown is no longer locked by the event gate. In the same pass the event gate was narrowed to item use only, so active skills no longer claim it. ESC now means **cancel the skill**: the screen closes, nothing triggers and no cooldown starts (a new C2S cancel packet removes the session after checking its token); previously ESC did nothing.

- **Selectors are blocked while an event animation plays** (2026-10-29, both P0 lines): during the 38-tick animation window, active skills and effect cards that need a target selector or a screen are rejected with “An event animation is playing — please wait.” (direct-target sign skills are unaffected). Starting an animation also force-closes any open target-selection or event-choice screen without triggering or resolving anything (a new S2C close packet makes the client drop the screen and release the mouse), so nothing pops up and grabs the cursor once the animation ends.

- **NeoForge 26.1.2’s creative tab was missing 2 Mamushi Sign exclusive combat cards** (2026-11-02, fixed): `attack_card_bite` (Bite) and `attack_card_dragon_roar` (Dragon’s Roar) could only be granted by the Mamushi Sign’s skills and had no creative-tab entry; they are now listed.

### Platform differences and known issues

- **The Waystones integration on NeoForge 26.1.2 now registers through Balm’s event channel and is verified live** (2026-11-02; corrects the earlier conclusion in this batch): the cross-dimension teleport mark that the Warp Engine chip and Waystone teleports share is installed there, so a teleport-stone teleport is settled as a “Waystone teleport” - a same-dimension teleport charges the Warp Engine and grants Speed, and a cross-dimension one runs the Waystone path, matching NeoForge 1.21.1 / Forge 1.20.1 / Fabric 1.20.1 (1.21.1 and 26.1.2 both log `[Astral Dice] Waystone teleport integration enabled for 跃迁引擎.` at INFO).
  Why the NeoForge event bus cannot be used (an implementation note, not a defect): Waystones 26.1.2 raises its teleport events as Balm bound custom events (`net.blay09.mods.waystones.api.event.WaystoneTeleportEvent$Before/$Prepare/$After/$Complete` and `WaystoneTeleportEntityEvent$Post`, generated by `Balmstrap.createBoundCustomEvent`), whose abstract superclass chain has `java.lang.Object` as its direct parent, and NeoForge `bus-8.0.5` `EventBus.validateAbstractChain(EventBus.java:301)` rejects exactly that shape with `IllegalArgumentException: Abstract event class ... has a non-abstract superclass class java.lang.Object.`; no `NeoForge.EVENT_BUS` listener for those events can register.
  The correct channel is the `public static final BidirectionalEventMapper<Consumer<X>> EVENT` field these event classes carry: `BidirectionalEventMapper` implements `net.blay09.mods.balm.platform.event.EventMapper`, and its `register(TCallback)` is Balm’s registration entry point.
  Implementation here: `neoforge-26.1.2/src/main/java/com/merlinkitsune/astral_dice/event/WaystoneWarpCompat.java` `registerWaystoneTeleportEvent` (:161) first resolves the mapper through `findBalmEventMapper` (:180, reflecting the static `EVENT` field and checking the interface name), calls `EventMapper.register(...)` when found (:205 / :223), and only falls back to `NeoForge.EVENT_BUS.addListener(...)` (:169-172) otherwise; `isPlatformUnregistrable` (:127) only demotes the failure to DEBUG when the platform really cannot register it. The candidate chain `TELEPORT_PRE_EVENT_CANDIDATES` (:49) probes `$Pre` -> `$Before` -> `$Prepare`; 1.21.1’s `$Pre` has no such `EVENT` field and keeps using `NeoForge.EVENT_BUS` (`WaystoneWarpCompat.java:92-94`), so one file serves both generations.
  Live evidence: `run/26.1.2/prodgame/logs/latest.log:525` (NeoForge 26.1.2.109, build 2,879,891 B / sha256 `0a069d24…a80fcd`) reads `[0211月2026 05:42:39.922] [modloading-worker-0/INFO] [com.merlinkitsune.astral_dice.event.WaystoneWarpCompat/]: [Astral Dice] Waystone teleport integration enabled for 跃迁引擎.`; that run logs no `Failed to register Waystone` and no `not registrable`.

### Engineering

- **The 26.1.2 live acceptance ran on a reduced mod set** (engineering record only, no player-visible change): the tested set was **106 mods** (including `waystones-neoforge-26.1.2-26.1.2.16`, `rhino` and `better-advanced-tooltips`), with `mru` and `sounds` excluded because the test bench runs NeoForge **26.1.2.109** while `mru`’s `neoforge.mods.toml` requires **>= 26.1.2.114**; `sounds` shares `mru`’s origin and was excluded with it. `astral_dice` itself was not affected by the exclusion, but coexistence with those two mods on 26.1.2 stays unverified (see `docs/porting/MAPPING-1.5.0.md` section 6).
  The `RELEASE150-26.1.2` case was **PASS** (25 machine assertions + 2 vision assertions) on build 2,879,891 B / sha256 `0a069d24…a80fcd`; the Waystone linkage logged INFO at line 525 of that run (see the entry above).

### Licensing

> Decided by the user on 2026-10-23: the Java source license changes from MIT to **GPL-3.0**, while **1.3.7 and every earlier release stays under MIT**.

- **Source code is now GPL-3.0-only**: from **1.5.0** onward the Java sources, Gradle scripts, the tools under `tools/` and `scripts/`, and the documents under `docs/` are released under the [GNU General Public License, version 3](LICENSE) (version 3 only); the source for every released jar is the tree at the matching tag of this repository.
- **1.3.7 and earlier remain MIT**: every release up to and including **1.3.7** (all loaders, including the `1.3.7-hotfix` refresh and the `1.3.7-alpha` / `1.3.7-beta` pre-releases) stays under the MIT License; that grant cannot be withdrawn; the MIT text is the `LICENSE` file at the corresponding tag (e.g. `1.3.7`).
- **In-game assets stay CC BY-NC-SA 4.0**: textures, models, animations, particles, GUI sprites, fonts, sounds and handbook text are unaffected by the GPL and keep the CC BY-NC-SA 4.0 terms declared in the previous batch; recipe / loot / tag / worldgen JSON and `lang/*.json` follow the code to GPL-3.0-only.
- The `mod_license` metadata of all four lines now reads `GPL-3.0-only (code) / CC BY-NC-SA 4.0 (assets)` (including the `license` field of `fabric.mod.json`).
- **No separate MIT text file any more**: a same-day follow-up decision removed `LICENSE-MIT`, so the working tree no longer ships a standalone MIT text; the MIT grant for 1.3.7 and earlier is unaffected - read it in the `LICENSE` file at the corresponding release tag.
- **The StarEngine prerequisite library moves to GPL-3.0-only as well**: its sources (a separate project, [StarEngine](https://github.com/merlin-kitsune/StarEngine)) are now GPL-3.0 (version 3 only), while every `1.0.0`-`1.0.12` release and the already distributed `1.1.0-pre.x` builds stay under MIT.

### Carried over from the unreleased 1.3.5-alpha.1 development line

> Decided by the user on 2026-09-29: this line is a **development line**, so version numbers now carry
> an **`-alpha.x` pre-release suffix** (1.3.5-alpha.1 at present), and the prerequisite library moves to
> `1.0.5-alpha.2` (its baseline rolled back to 1.0.5; includes the FTB Teams / OPAC reflection fix).

#### Content & balance changes (1.3.5-alpha.1)

- **Effect-card cooldown reworked: fully decoupled from the effect's own duration — the cooldown now starts the moment you play a card**:
  previously a round only entered cooldown once you had **used up the play limit**; a round that was not maxed out had to wait for
  **every effect played in that round to expire** before its cooldown was applied, so the cooldown was dragged along by effect durations and
  the pacing was unpredictable. Now **playing any card starts the cooldown, and every card played in the same round resets it to 45 seconds**
  (was 30 seconds) — i.e. the round ends 45 seconds after your last card and the play count resets. **Effect duration no longer locks further plays**:
  once the cooldown reaches zero you can start a new round even if effects are still active (the old "effect pending" rule is gone).
  Related: with Charge, the effect-card cooldown cap changes from **20 to 30 seconds**.

- **Healing timer decoupled from Dice Blessing — it now settles automatically every 1:00**: previously healing layers only settled while Dice Blessing was active
  — once it ended they neither decayed nor healed. It is now a **fully independent 1:00 timer**: a Blessing still settles it once, and afterwards it settles
  automatically every 1:00 regardless of Blessing — **halve the healing layers (rounded down) → the medkit chip tops up its fixed amount →
  if layers remain, heal for "layers × 2" and start the next 1:00 timer; at zero the "Healing" effect is removed**.
  The "Healing" icon is decoupled from Blessing too: **it shows whenever layers > 0**, and its indicator always shows the **remaining 1:00 countdown**.
  The medkit chip's description is now simply "**healing layers +1 / +3**".

- **Gunsmith "Weakness Reveal" and Great Detective "Reasoning Time" now decay on their own 1-minute timers**: previously both passives were tied to
  "when Dice Blessing ends" — each Blessing end removed 1 layer, so their decay was bound to the Blessing cycle. They now each run an
  **independent 1-minute timer**: the effect duration changes from "infinite" to **1 minute**, and on natural expiry it **removes 1 layer and restarts the timer**.
  ⚠️ Visible change: these two effects are **no longer "no-countdown" permanent icons — they now show a remaining time**.

- **Gunsmith sign active/passive rewritten + two Enigmatic Legacy "curse corrections"**: the active "Weakness Counter" becomes "mark one target with
  'Opening (2:00)': the target's combat dice are locked to 0, and it can **only be applied to targets that do not already have 'Opening'**";
  the passive becomes "when a target bearing 'Opening' attacks you, **dodge the attack and counter**", and each dodge / counter / attacking an 'Opening'
  target grants 1 layer of "Weakness Reveal" (max 4; each layer gives +1 attack/defence and +1 minimum dice value).
  **New link**: while wearing the Cursed Ring and holding "Weakness Reveal" — corrects the third curse: **removes the armour reduction**;
  corrects the sixth curse: **no soul crystal is dropped on death**. ⚠️ This line links **Enigmatic Legacy 1.20.1** (`enigmaticlegacy`), whose armour-curse
  modifier uses a **fixed UUID** (unlike the other three lines); it **never references third-party internal classes** (soul-crystal counting goes through reflection)
  and stays silent when that mod is absent.

- **Crafting changes + new kill drops for Star Coin / Star Plate**: ① **Golden Star Plate now has two coexisting recipes** — "Star Plate ×1 + Nether Star ×1"
  (shapeless) and "Star Plate ×3 + Star Coin ×6" (shaped); ② **Star Coin now drops from player kills** (1 each): Zombie / Zombified Piglin **1%**,
  Enderman / Piglin **3%**, Piglin Brute **20%** (indirect kills such as arrows count too); ③ **Star Plate expands to tiered kill drops**:
  Wither **5**, Warden **3-5**, Elder Guardian **1-3**, Ghast **1**, Wither Skeleton / Guardian **5%**, other monsters still **0.3%**
  (previously the Wither / Warden dropped exactly 1; quantities now follow this table).

- **16 sign / chip recipes re-ingredientised**: signs (5) — Salaryman sign Wither Skeleton Skull ×2 → **Black Stained Glass ×2**,
  Ninja sign Echo Shard → **Amethyst Shard**, Hacker sign Sculk Block ×2 → **Cyan Concrete ×2**, Secret Detective sign Beacon → **End Crystal**,
  Mechanic sign Beacon ×2 → **Gold Ingot ×2**; chips (11) — Magic Quiver Echo Shard → **Spectral Arrow**, Advanced Peripherals Echo Shard → **Redstone Comparator**,
  Perpetual Motion Nether Star → **Netherite Ingot**, Primordial Core Echo Shard ×2 → **Netherite Ingot ×2** and Dragon Head → **Dragon's Breath**,
  Magic Tome Echo Shard → **Eye of Ender**, Boxing Gloves (low) Sponge ×3 → **White Wool ×3**, Speed Skates (low) Blue Ice ×2 → **Ice ×2**,
  Adrenaline (normal) Nether Star → **Ender Pearl** and Wither Rose ×2 → **Soul Sand ×2**, Member Recommendation Ink Sac → **Book**,
  Cursed Sword Chorus Fruit ×2 → **Soul Campfire ×2**, Piercing Gun Echo Shard ×2 → **Amethyst Shard ×2**.

- **High Priest sign tooltip trimmed**: two redundant notes — "(not counted toward attack power)" and "(melee or ranged, must hit)" — were removed
  from the "Descent" tooltip and the matching handbook entry, leaving only the mechanics themselves.

#### Bug fixes (1.3.5)

- **Party detection was entirely broken: same-team players could still damage each other and the railgun still hit allies**: this mod previously used
  **vanilla scoreboard teams** for every ally check, but modpacks do not necessarily use them (FTB Teams and Open Parties and Claims keep their own data),
  so for such players the scoreboard team is always `null` ⇒ ally detection **failed completely**. A single entry point `combat/PartyRelations`
  (vanilla scoreboard ∪ FTB Teams ∪ OPAC, including OPAC **ally parties**) was added, and roughly 30 hostility checks and 5 ally checks across the mod
  now route through it.
  ⚠️ **The FTB Teams / OPAC backends are reached by reflection** (`Class.forName`, lazily resolved, behind a mod-presence guard — a missing or
  changed third-party mod silently falls back to the vanilla scoreboard rule and never crashes). On 2026-10-01 these reflective contracts were
  **verified method by method and fixed**: the four FTB accessors it used (`isManagerLoaded` / `getManager` / `isClientManagerLoaded` /
  `getClientManager`) are declared on a **nested interface** `FTBTeamsAPI$API`, not on the outer class, and the client entry point
  `ClientTeamManager#getTeamForPlayer(Player)` **does not exist** (the real one is `getKnownPlayer(UUID)`) ⇒ resolution threw at the very first
  lookup and the **whole FTB backend was permanently disabled**, with only a single debug line to show for it. Now: accessors are resolved on the
  nested interface, the client path uses `getKnownPlayer(UUID)`, **same-team is compared by party team id** (`Team#getId()` equals the player's own
  UUID for a player team, so two members of one party differ — `teamId` is the correct value), and `hasTeam` tests **party / server team** (FTB
  creates a personal team for every player, so "a Team object exists" is always true and would have killed the "not in a team ⇒ allies are everyone"
  fallback). **Measured across four states** (nothing installed / FTB Teams / plus OPAC / dedicated server): `back_ftb=off→on→on→on` and
  `back_opac=off→off→on→on`, assertable directly from the new machine line **`AP_FAB_PARTY`**. Also fixed one place that **bypassed the unified
  entry point** with a bare `getTeam()` (Big Bowl Stew treated the owner of a pet as a non-ally when that owner was an FTB / OPAC teammate).
  ⇒ **Modpacks that do install FTB Teams or OPAC now genuinely take effect**; none of this line's three modpacks install either, so the effective
  rule remains **vanilla scoreboard** (same as before the fix), minus the old "no team ⇒ everyone is an ally" fallback.

- **Third-party melee weapons could not trigger Dice Blessing — weapon recognition switched from whitelist to blacklist**: the old rule was a **whitelist**
  (only vanilla `SwordItem` / `AxeItem` / `MaceItem` / `TridentItem` counted), and most modded melee weapons **do not extend** those vanilla classes
  ⇒ attacking with them never triggered Dice Blessing at all. It is now a **blacklist**: only "empty hand / shield / tools (pickaxe / shovel / hoe —
  **axes stay**, they are melee weapons) / ranged weapons (bow / crossbow) / blocks" are excluded, and everything else counts as a triggering melee weapon.
  The rule now uses only vanilla **item tags** (`pickaxes` / `shovels` / `hoes`) and interfaces (`ProjectileWeaponItem` / `BlockItem`),
  never `SwordItem` / `DiggerItem` class names.

- **Mobs repeatedly drinking milk to clear effects caused server lag — mobs may now clear their own effects**: this mod guards its effect namespace
  against all external removal (milk, `/effect clear`). Mobs whose AI relies on "drinking milk to cleanse" (e.g. Goety casters, vanilla witches)
  had that removal blocked ⇒ the effect never went away ⇒ the AI **kept retrying**, lagging the server. An exception was added:
  **when the target is not a player, removal is always allowed**; the player-side rule is unchanged.

- **"Marked" no longer resists cleansing — players can clear it with milk**: the strength of Marked lives in its **layers**, and it is a debuff
  applied to a **target**, so players have good reason to clear it ⇒ external removal of "Marked" is now allowed (milk or `/effect clear`).
  ⚠️ One known cosmetic residue: the glow that accompanies Marked still shares its lifetime, so if a bulk cleanse removes the glow first it lingers
  until natural expiry (≤60 s).

- **The Ninja sign's active skill was nearly unusable — it now requires only "this round's play cap has not reached 9"**: the cooldown rework above made
  **every card play start a cooldown**, while the Ninja active's first precondition ("effect-card cooldown running → refuse") became **almost always true**
  under the new rule ⇒ the active was effectively locked out. That gate is removed: **as long as this round's play cap has not reached the cap of 9,
  the skill can be used and grants +1 play**; the other two preconditions are unchanged. The message `msg.astral_dice.komachi_active_cooldown`
  is retired (removed from all three languages).

#### Critical fixes

- **Production-environment crash on start-up (100% unlaunchable) fixed**: the prerequisite library
  `starengine_lib` looked up vanilla `Rarity` fields **by their string names** (`Rarity.color` / `Rarity.$VALUES`)
  while initialising the rarity tiers. Fabric uses **two different mappings for development and production** —
  in development the fields really are named `color` / `$VALUES`, in production they are renamed to
  `field_8908` / `field_8905` — so the production environment **crashed during start-up**
  (`NoSuchFieldException: color` → entrypoint failure) and the game could not be launched at all.
  The lookup is now **by field type**, which holds under both mappings.
  ⚠️ The defect was **production-only**: the development environment and every existing automated test run under the
  development mapping, so everything was **green yet unusable**.

- **Fixed a crash when entering a world / hovering over a GUI (conflict with Architectury)**: the mixin that
  colours this mod's tooltip frames used to **rewrite the three colour constants inside vanilla
  `TooltipRenderUtil`**, and **Architectury API rewrites exactly the same constants**. Mixin's constant-rewriting
  injection is **exclusive** — only one modifier can win per constant; because this mod applied first,
  Architectury's injection was skipped as a duplicate, its own injection assertion then failed and it threw a
  fatal error, **crashing the game**.
  The symptom is well hidden: the target class is only loaded the **first time a tooltip is rendered**, so the game
  **reaches the main menu and only crashes when entering a world or hovering a GUI**; and the development
  environment does not include Architectury at all, so **the dev side never caught it**.
  It now **wraps the draw calls** instead of rewriting constants — no longer conflicting with constant-rewriting
  injections, so both take effect **simultaneously**.
  A **class preloading** capability was added as well: classes that would otherwise only load on player
  interaction can be loaded at start-up, exposing this class of defect **right away** (fail-loud, never silent).

- **Fixed a manual-recipe parse error when Patchouli is absent**: the guidebook recipe produces an item owned by
  Patchouli, which this modpack does not install, leaving an "unknown item" parse error in the start-up log.
  The recipe now carries a **"load only when Patchouli is installed"** condition.
  ⚠️ Because that recipe only loads **when Patchouli is installed**, the **guidebook cannot be obtained without
  Patchouli** (expected behaviour, not a defect) — install Patchouli if you want it.

- **Fixed the accessory slot icons not showing up (Accessories)**: with Accessories installed, the accessory slot icons
  rendered as **purple-black squares / blank**. The cause was where the icon files lived: **Accessories does not read slot
  icons from a file path — it takes them from the vanilla block texture atlas**, so only images under
  `assets/<mod>/textures/gui/slot/` are picked up, whereas Trinkets reads them by path directly. Our icons only satisfied
  Trinkets' lookup, so the files **existed but Accessories could not find them** and nothing was drawn. The icons now live
  where **both** channels can read them, and the icon names in the slot definitions were updated to match, so the icons show
  correctly **with either Trinkets or Accessories**.
  ⚠️ This defect throws no error and may leave nothing in the log — it only shows as a blank slot — so both a **static check
  and an in-game self-check** were added; the self-check verifies **"does the file exist" and "is it included in the texture
  atlas"** (the defect is precisely "file present, location wrong", which the first check alone cannot catch).

- **Fixed the guidebook being given again on every login**: players received an extra copy of the guidebook **every time they
  restarted the game**, and although it **had been fixed once before**, it **came back** — this time for a **different reason**.
  The real cause has nothing to do with when the book is given: this mod's **persistent player data (attachments) was
  registered too late** — after the game had already read the player's save. When the save was read, all of these entries
  (including the "already received the guidebook" flag, healing points, stand lock/cooldown, the Guardian's Blessing, the Cult
  Leader's descent and the Monster Detective's stacks — **33 entries in total**) were **silently discarded** because the entry
  could not be found (the game treated them as never having existed). So the "already received" flag read as "never received"
  every time ⇒ one extra book per login; the other 32 entries were **combat state lost once per restart**.
  Registration now happens **at the very start of mod loading**, **before the player save is read**.
  ⚠️ This defect **had been fixed once before** (2026-09-15, then on the death path), but the two causes are **completely
  different** — "an old fixed bug reappeared" does not necessarily mean the previous fix was incomplete. This time a newly
  added diagnostic (recording the value **immediately after writing it**) redirected the investigation from "the gating logic
  is wrong" to "the value cannot be read back at all".
  ⚠️ This class of defect **never crashes and never logs an error**, and a single-player test world holds too little player
  data for it to surface.

- **The 8-point cost of "King's Power" is now always applied**: previously the 8 damage you are supposed to take when
  playing the card **frequently did not land at all** (stacks were gained, health bar unchanged). The reason was that this
  self-damage used a channel that is **not registered as "ignores the hurt invulnerability window"** — so whenever you had
  just been hit (or played two King's Power cards in a row), the 8 points were **discarded wholesale** as a "lower damage
  during invulnerability" (and Creative mode ignored it entirely). It now uses a dedicated "**card cost**" damage channel
  registered as ignoring the invulnerability window, so it resolves normally.
  ⚠️ It deliberately does **not** bypass armour: this is a *cost*, not true damage, so armour, resistance and protection
  still reduce it — matching the old rules.

- **The Sweeper sign's attack/defence bonuses are now kept through death**: previously dying **wiped** both bonuses
  (the old rule aligned it with the Guardian sign's "lose stacks on death"). Death no longer clears them — they now follow
  the same rule as the Investigator / Ninja / Flood Dragon / Great Detective signs: **kept through death and respawn**,
  only an explicit unequip resets them.

- **Permanent status effects now uniformly show ∞ (infinite)**: the "Magic Tome plays" counter used to carry an 8:20
  countdown, and most other permanent effects (Blue Curse, Foxlight, True Dragon Form, Misfortune, Reasoning Time,
  Weakness Reveal, Doll Crafting/Complete, Undercover Investigation, and more) never actually expired yet displayed
  **an enormous countdown** (about three and a half years). All of them now use vanilla's **true infinite duration**,
  so the interface shows **∞**.
  ⚠️ This unifies the *display* only; no effect's strength or duration changed (they were never supposed to expire).
  ⚠️ A related timer-correctness defect that made permanent effects "vanish the moment they were applied" (it mistook
  "infinite" for "already expired") was fixed at the same time.

- **Status effects now show their description**: every status effect in this mod has explanatory text (values, duration,
  trigger conditions), but there was previously **no rendering channel that surfaced it in game** — hovering an effect
  icon showed only the name and remaining time. The description is now appended to the hover tooltip in the inventory's
  effect panel (only for effects that actually have one; vanilla and other mods' effects are unaffected).

#### Prerequisite changes

- **Accessory slots are now either-or: Trinkets alone, or Accessories alone, both work — only "neither" is refused**:
  Trinkets used to be a **hard dependency** (declared in `fabric.mod.json` → `depends`), so players who only had
  Accessories **could not launch the game at all** (the loader reported
  `HARD_DEP_NO_CANDIDATE … {depends trinkets @ [>=3.7.2]}`). Trinkets has been moved out of `depends` into
  `recommends`; both accessory mods are now merely **recommended**, and this mod decides at the **very start of
  initialisation**: as long as at least one of them is present it proceeds normally, and when **neither** is present it
  emits a **complete explanation** (which to install, where, how the two differ, and that installing both is fine too).
  ⚠️ Why it has to work this way: Fabric dependency declarations are **AND** semantics — there is **no "either-or"
  syntax** — so the choice can only be resolved at runtime.
  ⚠️ A matching rule was established as well: every call site that touches an accessory mod's API must first check
  whether that mod is installed, otherwise a missing mod surfaces as a class-loading stack trace rather than a
  human-readable message.

#### Engineering (not game content)

- **Added a "production-environment smoke test"**: all previous verification ran under the development mapping and
  could not detect the class of defect above. There is now a check that launches the game once inside the
  **real modpack environment** (verdicts: crash report / entrypoint failure / reached main menu). Both
  "**never reflect on vanilla members by string name — match by type or modifiers**" and
  "**run the production smoke before shipping**" are written into the line's rule boundary in `AGENTS.md`.

- **Added a "fixed player name" test switch (`-PdevUsername=<name>`)**: the client test build hands out a **random** player
  name on every run, and in offline mode the player's identity is derived from that name ⇒ **every run is a brand-new player
  whose data is unrelated to the previous run** — so any **cross-session** defect (duplicate grants, stale cooldowns, memory
  flags that fail to read back) **cannot possibly be reproduced in development**. This is the **structural reason** the
  guidebook defect above stayed hidden. With a fixed name, repeated runs become **the same player logging in again**, which is
  what made these defects testable for the first time.

- **Added three diagnostic readings to the log** (for player reports and automated assertions): the number of registered
  attachment keys (which must precede the player-data read), the guidebook grant decision (including a **read-back
  immediately after writing**, which distinguishes "wrong grant logic" from "value not readable"), and an accessory slot icon
  self-check (checking **both file presence and texture-atlas membership**).

- **The static asset gate gained an 8th item: slot icons must live in the texture-atlas directory** (validated in both the
  normal and the reversed case — a check that passes for any input is no check at all).

## 1.3.7-hotfix

> Patch release on top of 1.3.7 (all four lines). Per the release rules a `-hotfix` version lands on the
> **same `1.3.7` tag** and **refreshes that Release** (no new tag/Release); the 26.1.2 and fabric lines take
> `-beta.2` / `-alpha.2` (independent pre-release lines that never occupy a stable version number).

### Player-facing changes

- **The active-skill key no longer participates in the target selector** (2026-10-05, all four lines):
  while a target-selection session is running (holding a target-selector effect card), pressing the
  active-skill key (default `J`) now **fires the sign's active skill as usual** instead of being treated as
  "collapse the selection" (reverting the 2026-10-03 behaviour). Cancelling/closing a session is now done
  with **right click** (on cards that can only target others = collapse), **sneak + right click**,
  the **ESC menu** or the **timeout**; "hold-to-select" sessions still close by **taking the card off your
  main hand**.
  NOTE: if a sign skill is currently **waiting for you to pick a target**, pressing the key again is
  **silently ignored** - the server-side `BaseSignItem#performSkill` step 2 blocks re-entry. That is
  intentional.
- **Fixed the action bar overlapping the item-name tooltip while you have absorption (yellow) hearts**
  (reported 2026-10-05; **NeoForge lines only**): the action bar used a hard-coded `guiHeight - 68`, which
  only matched `max(left, right status-bar height) <= 59`. Once the left stack grew taller (3+ rows of
  absorption hearts, or armour + absorption), vanilla moved the item name **up** while this mod's line
  stayed put, so they overlapped. It now **mirrors vanilla `Gui#renderOverlayMessage`**
  (`yShift = max(leftHeight, rightHeight) + (68 - 59)`, `y = guiHeight - max(yShift, 68)`) so it moves up
  together with the status bars, keeping a constant 9 px gap.
  NOTE: **`forge-1.20.1` / `fabric-1.20.1` are unchanged** - vanilla 1.20.1 has no such mechanism, so this
  is a **registered platform difference**.

- **Game Master Sign wording cleanup** (2026-10-05, all four lines x three languages): removed the
  **self-contradictory** "(no icon)" from the status-effect description
  `effect.astral_dice.ren_shield.description` (the effect does show an icon in the status bar), dropped the
  "(§e10§7 absorption)" and "(your red hearts are unaffected)" notes from the sign tooltip
  `tooltip.astral_dice.sign.ren_active`, and dropped the trailing "(your red hearts are unaffected)" from the
  guide entry `astral_dice.guide.entry.ren_sign.1` (the "5 yellow hearts = 10 absorption" conversion is kept).
  Text only - numbers and gameplay are unchanged.

- **Fixed the English "Nancy Lu Sign" tooltip missing its "×2"** (2026-10-05, all four lines): this sign's
  active skill consumes one random battle card and grants **twice that card's cost** as attack (minimum +2)
  for 2:00 (`ACTIVE_BONUS_MULTIPLIER = 2`) - the Chinese and Japanese texts both say so, but the English text
  had always read "attack equal to that card's cost", **halving the stated value**. The "×2" is now restored.
  Text only - numbers and gameplay are unchanged.
### Engineering
- **Hardened recursion guards for spread damage (all four lines)**: `DiceCombatEvents`' internal AoE
  window went from the **boolean** `aoeProcessing` to a **depth counter** `aoeDepth` plus
  `beginAoe()/endAoe()` (the gate line `if (isInternalAoe() || counterDepth > 0) return;` is unchanged).
  Root cause: a **nested** window exists in practice (a Living Page hit opens the window -> that hit is
  `astral_dice:card_spell`, which is on the spell-damage whitelist -> it enters the spell chain -> `onHit`
  opens the Directional Blast / Electric Glove window), and with a boolean the inner `endAoe()` **clears the
  outer guard early**; this now mirrors the existing `counterDepth`. The Shooting Star chip
  (`ShootingStarManager`) also got its spread hit wrapped in the window. New gate
  `tools/verify_aoe_spread_invariants.py` (A1 gate early-return / A2 old boolean retired / A3 window pairing /
  A4 spread damage must not reuse a type that re-enters the spell chain or dice combat / A5 `beginAoe()` must
  sit immediately before `try`; all five negative-control tests pass).


- **Prerequisite library `starengine_lib` `1.0.11` -> `1.0.12`** (same number on all four platforms):
  `client/ActionBarManager` now reads `Gui.leftHeight` / `Gui.rightHeight` on `neoforge-1.21.1` /
  `neoforge-26.1.2` (NeoForge patches both to `public`) and keeps the fixed `guiHeight - 68` on
  `forge-1.20.1` / `fabric-1.20.1`. The consumer pins (`starengine_lib_version` / `_version_range`) and the
  CI library `ref` were bumped in the same batch (`4c65323`).
- `client/KeyBindingSetup` (all four lines): the active-skill branch dropped the
  `TargetSelectionClient.isActive()` check and the `logPrompt("j","cancel")` call and now forwards
  unconditionally; related javadoc/comments in `TargetSelectionClient` / `TargetSelectCancelPayload` /
  `BaseSignItem` were rewritten to match.
- lang: `msg.astral_dice.target_select.prompt.hold.{no_target,no_target_self,rejected,valid}` on
  **three lines x three languages** dropped the "press J to collapse" wording and now match the fabric line
  (all four lines and three languages are consistent again).
- **Removed** the DEBUG line `key=j action=cancel` (that path no longer exists).

- **Gate `tools/verify_firearm_detection.py` criterion synced** (found in the pre-release check; **not a
  source defect**): the gate required the melee explicit-include list's two "gluttony pans" on **all four
  lines**, but the 2026-10-04 integration ruling had already removed `enigmaticlegacy:eldritch_pan` from
  `fabric-1.20.1` and `neoforge-26.1.2` (that mod does not exist on those platforms) - so the gate failed
  permanently from 10-04 on: the criterion lagged behind the ruling while the sources stayed correct. It now
  uses a **per-line expectation matrix** `PAN_EXPECT`: **a missing expected entry = FAIL**, **an unexpected
  entry = a note** (harmless redundancy, always false when the mod is absent). Negative controls verified:
  removing the `forge-1.20.1` entry => FAIL; adding it back on `fabric-1.20.1` => note.

## 1.3.7

### Content & Balance Changes

- **"Usable on others" healing / utility cards can now target non-hostile creatures**
  (2026-10-03, user decision): the target selectors of **Berserk**, **Luxury Feast** and
  **Express Delivery** could previously only pick players; they can now pick **any non-hostile
  creature within 16 blocks** - players, tamed pets (wolf / cat / parrot), passive livestock,
  villagers, and **neutral mobs such as untamed wolves / iron golems / polar bears / bees**.
  NOTE: **only vanilla hostile mobs are not selectable** (zombie / skeleton / pillager / enderman /
  piglin ...). NOTE: right-click still uses the card on yourself. NOTE: a creature target now
  **actually receives the effect** - the primary target is no longer taken only from the player list,
  fixing "using the card on a creature did nothing".
- **Luxury Feast now damages undead targets** (2026-10-03, user decision): the healing card
  "Luxury Feast" now matches **vanilla healing potions** - if the healed target is **undead**
  (zombie / skeleton / wither / phantom ...), it takes **the same amount as magic damage** instead of
  being healed. NOTE: this is **faction-independent** - tamed undead pets and undead players on the
  same team take the damage too.

- **Melee-weapon detection reverted to the blacklist** (2026-10-03, user decision): the dice-blessing
  "melee weapon attack" check had been switched to a "weapon/tool item-tag whitelist", but that rule
  dropped whole categories of third-party weapons - namely any mod that keeps its weapons out of the
  vanilla tags and ships its own item system. It is now **reverted to the blacklist**: only
  **empty hand / shields / ranged-only items (bow / crossbow / slingshot) / blocks / guns themselves /
  non-combat tools (shears / fishing rod / flint and steel / brush)** are excluded, and everything else
  counts - **including every mining tool (pickaxe / shovel / hoe / axe) and every mod weapon**. NOTE:
  weapons that are both melee and ranged are **not** excluded (e.g. the trident).
- **Two "Voracious Pans" now trigger the dice blessing** (2026-10-03, user decision): two linked mods
  each ship a pan used as a weapon - one sits in **no item tag at all**, and the other is **also a
  placeable block** (which the "blocks do not count as melee" clause would have excluded) - so both are
  now **named explicitly** and a melee attack with either triggers the dice blessing. NOTE: the check
  matches by **registry name**, so versions without those mods are unaffected.
- **Effect cards can now target "untamed tamable" creatures** (2026-10-03, user decision): the living
  page and the damage effect cards (including the Feng Shui master's own damage card) could previously
  only designate **enemy targets** (hostile mobs plus neutral mobs, pets excluded). They now use an
  **effect-card-only** scope that adds **untamed** tamables - wolf / cat / parrot and unowned
  horse / donkey / mule / camel / llama. NOTE: **tamed pets and owned mounts remain unselectable**;
  **villagers and wandering traders are excluded**; and the **sign selectors (Gunsmith / Great
  Detective / Astrologer ...) plus the spell-damage checks keep exactly their previous scope**.
- **Guns themselves can no longer be used to melee-smack** (2026-10-03, user decision): holding a
  modern firearm / shooter-game style weapon, a steampunk firearm or rotary machine gun, a modern
  battlefield-sim weapon, or a gun from the **built-in submodule** of a large crossover mod, no longer
  counts as a melee weapon attack. NOTE: that crossover mod's **own** namespace is not excluded
  wholesale (it ships both guns and a full set of melee weapons); only its guns are named.

- **Event effects now broadcast over "party + 64 blocks"** (2026-10-03, user decision): the random
  event rolled by the Great Detective sign's active skill, and the "Undercover Investigation" stage
  event (concealment + investigation buff), previously
  affected the triggerer only (allies were included only at the final stage, and only when a boss was
  nearby within 32 blocks). New rule: if the triggerer **is in a party** => all party members + every
  non-party player within **64 blocks** (party members are not re-checked by distance); if the triggerer
  **has no party** => all party-less players + every player within **64 blocks** (no party-less filter
  inside the radius). Sign passives fired by the event (Great Detective +3 star coins / Investigator
  living page) follow the same target set. NOTE: negative rolls (poison / wither / darkness / weakness /
  instant damage...) are broadcast over the same range as well.
- **Charge status icon is hidden while no charge chip is equipped** (2026-10-03, user decision): when a
  player has the charge effect but **no** charge-type chip equipped (Warp Engine / Energy Recycler /
  Electric Sword / Advanced Peripherals / Perpetual Motion / Current Core / Electric Glove / Airbag /
  Railgun / Primordial Core — 10 in total), the HUD no longer shows the "Charge" icon; equipping any one
  of them restores it immediately.
- **Skyward Satellite reworked: "kill refunds a random effect card" -> "effect card target selection distance
  +50%"** (2026-10-03, user decision): the Skyward Satellite chip **no longer** refunds a random effect card for
  killing a hostile with ranged/magic damage while Orbital Strike is active. It now grants an **always-on bonus
  while equipped** - any **effect card** you hold gets its target-selector lock range **+50%** (16 -> 24
  blocks). NOTE: this affects **effect cards only** - sign active-skill selectors are unchanged; NOTE: it
  **adds** to the Investigator sign's "Page Range", with a combined ceiling of **64 blocks**.
- **Investigator sign active skill also grants "Page Range"** (2026-10-03, user decision): the Investigator
  (rin) active "Living Page" now additionally grants a **2:00** status, "Page Range", on top of the existing
  "gain 1-2 Living Pages" - while held, **Living Page's lock range is +50%** (32 -> 48 blocks; **64 blocks**
  when the Skyward Satellite chip is equipped as well). NOTE: the status is **visible** (HUD icon + hover
  text) and simply expires; re-casting only **refreshes the duration**, never stacks the multiplier. NOTE: the
  active's existing cooldown rhythm and lock semantics are unchanged (it does not enter the "in effect" lock
  state, so it can be re-cast to refresh).
- **"Bite" and "Dragon's Roar" exclusive note moved to its own line** (2026-10-04, user decision):
  the tooltips of the two Mamushi-sign exclusive combat cards used to inline
  "Exclusive combat card: usable only by its obtainer" at the **end of the description line**
  (joined with ` | `). They now match the exclusive **effect** cards such as "Fate's Guidance" and
  "Living Page" - the note occupies **its own bottom line**, rendered in **dark purple** (`§5`).
- **"Star Coin Hammer" tooltip simplified** (2026-10-04, user decision): both parenthetical notes are
  removed - the Star Coin Bag breaking rule
  "(when loose coins are short it breaks open 1 Star Coin Bag, 9 coins per bag, takes only the coins
  needed and leaves the rest in your inventory, and consumes nothing if they cannot be stored safely)"
  and the damage cap "(up to 100)" - and the text now ends with ", up to 100 damage".
- **Sign / card tooltip wording and formatting cleanup** (2026-10-04, user decision):
  - **Investigator Sign**: the active tooltip gains the line "If you have no Living Page in your
    inventory, gain one extra"; the passive tooltip drops "(wearers within 32 blocks or in your
    team)" - the passive now follows the **latest event rule** and grants a Living Page whenever you
    are affected by an event, regardless of distance or party.
  - **Guardian Sign**: the bottom line "All Sword Qi stacks are lost on death" is removed.
  - Two formatting inconsistencies fixed along the way: the **Revenge Halberd** chip's current
    attack / defense line no longer uses a leading newline inside the lang value (the blank line is
    now added in code, matching every other chip); the **Megas Sign (Orbital Bombardment)** tooltip
    loses its trailing period (single-line tooltips in this mod do not end with a period).
- **Two tooltip blank lines removed per user decision** (2026-10-04):
  - **Nancy Lu Sign**: the attack / defense counter now sits **flush against** the passive description -
    this sign no longer uses the counter path that prepends a blank line (every other sign is
    **unchanged**).
  - **All cards** (attack / defense / effect cards and the exclusive combat cards - 26 branches in
    total): the **top** blank line is removed, so the cost line or description follows the item name
**directly**. NOTE: signs / chips / materials / dice keep their top blank line.

- **The Fabric 1.20.1 line catches up on three player-visible behaviours** (2026-10-04): that line is an
  independent pre-release port (artifacts carry `-alpha.N` and are never merged into a stable Release).
  This update brings over three decisions already live on the other lines:
  - **Non-weapon tools no longer count as a "melee weapon attack"**: hitting someone with **shears / a
    fishing rod / flint and steel / a brush** no longer triggers the Dice Blessing (dice combat).
  - **Luck-blessing / Divine Descent countdowns are now started by *any* hit**: a **ranged hit**
    (bow / crossbow / thrown projectile) also starts the 2-minute countdown (previously melee only).
  - **Rarity border colours no longer break when "Modern UI" is installed with its modern tooltip
    enabled**: the tier colour is now written into Modern UI own stroke slots and restored right after
    that render pass. Config: **`modernui_tooltip_frame_compat`** (on by default); when Modern UI is
    absent the compat layer is a no-op.

### Bug Fixes

- **The "Monster Brick" card recipe could never be crafted on 1.20.1 Forge - wrong common tag namespace (`c:` should be `forge:`)** (reported 2026-10-04):
  On Forge 1.20.1 the common tag namespace is **`forge:`** (`c:` is the community tag system of NeoForge 1.21+
  and Fabric), but the recipe still used the NeoForge-side `c:bricks` - and **no provider of any `c:` tag exists
  on 1.20.1**, so the ingredient could never be satisfied and the **"Monster Brick" card was impossible to craft**
  (its `has_bricks` unlock criterion likewise never fired). It now uses `forge:bricks`. Note that Forge 47.x ships
  `forge:ingots/brick` and `forge:ingots/nether_brick` but **no combined tag**, so this mod defines the aggregate
  tag itself in `data/forge/tags/items/bricks.json` pointing at those two - semantically **identical** to
  NeoForge's `c:bricks` (= `c:bricks/normal` plus `c:bricks/nether`; either a brick or a nether brick works).
  Only the Forge line changed: the two NeoForge lines keep using their bundled `c:bricks`, and the Fabric line
  keeps its own self-defined `c:bricks`.
- **Permanent effects on Forge still showed a huge countdown instead of infinity - added "legacy permanent-duration normalisation"** (reported 2026-10-04: "the charge effect indicator still shows an absurdly long timer"):
  Since 1.3.4 this mod's permanent effects (Charge / Doll Crafting / Doll Complete / Foxglow / Dragon Form /
  Misfortune / Precision Strike / Blue Curse, plus the "ready" indicators of the cutter, the flashlight and the
  six damage chips) all use vanilla's **true infinite duration** (`INFINITE_DURATION` = `-1`, shown as the
  infinity symbol), but that change only touched the **application sites** - **instances written into player saves
  by earlier versions are still decremented `Integer.MAX_VALUE` values** (an actual save holds
  `astral_dice:charge Duration=2147482289`, displayed as `29826:08:34` in the inventory effect panel instead of
  the infinity symbol). No existing path ever corrects them: the timer guard (`EffectTimerGuard`) treats any
  over-long value as "permanent" and skips it (**never tracking it, hence never correcting it**), and each
  effect's application site is only reached when the player re-acquires, consumes, or toggles equipment. A
  **once-per-second normalisation** has been added: instances of **this mod's** effects whose duration is at or
  above `Integer.MAX_VALUE / 2` are rewritten to `-1` (duration only; amplifier, ambient, visibility and icon
  flag are preserved, so no effect semantics change). The predicate deliberately uses an **over-long threshold
  rather than an effect list**: this mod's legitimate countdowns peak at 24000 ticks (the shield / resistance refresh window in
  `RenShieldManager`; everything else is at most 3600 ticks), roughly 4.6 orders of magnitude
  below the threshold, so none of them are affected - and the two-state effects (Zhao Blessing / Descent in their
  "started" state, 2400 ticks) are equally untouched. This batch lands on the **three production lines**
  (1.21.1 / 1.20.1 / 26.1.2); the Fabric line follows in a later batch.
- **Rarity border colours were discarded entirely when Modern UI is installed with its "modern tooltip" enabled - added a client-side compatibility layer** (reported 2026-10-04: "coloured border not working"):
  Modern UI does **not** mix into vanilla rendering; it subscribes to `RenderTooltipEvent.Pre` - a high-priority
  handler draws the whole tooltip itself, then a low-priority handler cancels vanilla rendering, so the border
  colour we write into `RenderTooltipEvent.Color` is **never dispatched** (`client/RarityTooltipFrame` becomes a
  complete no-op). A new compatibility layer, `client/ModernUITooltipCompat`, therefore rewrites Modern UI's own
  four border-colour slots at a **higher** priority, restores them **immediately** after that single draw, and
  **temporarily steps aside from Modern UI's "adaptive colours"** (that path takes its colours from the item
  name's per-character colours and then runs them through an HSV clamp that caps brightness at 0.85, so our tier
  colours would come out **darkened** and off-colour next to the item name and the native path; and the rainbow
  tier only has one name colour to work with, so no **flowing rainbow** is possible) - **without touching any of
  Modern UI's persistent settings**. The rainbow tier gains a **full flowing rainbow ring** (the native path is a
  two-colour gradient). It only steps in for **our own rarity tiers**; vanilla and other mods' items are left
  untouched, and the rare tier keeps its existing rule (not applied). Switch: the config option
  `modernui_tooltip_frame_compat` (on by default), plus the system property
  `-Dastral_dice.modernUITooltipCompat=false` to disable the layer entirely. It now covers **all four builds**: 1.21.1 / 1.20.1 / fabric use the native frame-colour event, while **26.1.2** - whose platform only exposes a texture hook and no colour event - uses a layer that writes Modern UI's own stroke colours instead, so on that build the tiers show whenever Modern UI is installed.
- **Bullet detection switched from keyword guessing to per-mod evidence - fixing two cases of
  firearm damage misread as ranged/magic damage** (reported 2026-10-03: "bullet detection still fails
  for some mods"): the firearm filter used to look only for the keywords `bullet` / `gun` / `cannon`
  etc. in the damage identifier or the projectile class name. Two misses were measured: (1) one gun
  mod's **entire revolver family** - its projectile extends vanilla's arrow base class (so it falls
  inside the ranged/magic scope) while the damage identifier contains **no keyword at all**; (2) another
  gun mod's **buckshot** - the projectile likewise falls inside the scope and its identifier has no
  keyword either. Both were previously read as **ranged/magic damage** and received full bonuses. The
  check is now driven by a **per-mod evidence table** taken from the real jars: exact damage types
  first, then firearms projectile package names, and keyword matching only as a last-resort fallback
  for mods that have not been analysed.
- **Firearm detection now also covers laser weapons and explosive damage** (2026-10-03, user request):
  the evidence table above originally covered only the bullet/shell channels. It now also includes one
  battlefield-sim mod's **3 laser-weapon damage types** and **5 explosive damage types** (projectile
  explosion / custom explosion / vehicle explosion / mine / lunge mine) - their projectiles and
  explosive devices fall inside the ranged/magic scope too, so leaving them out meant they were read as
  ranged/magic damage and received bonuses.

- **Living page (`effect_card_living_page`) NBT fully unified** (reported 2026-10-03: "living pages
  obtained via the Investigator's active skill or a teammate-triggered event cannot stack"): the 6
  creation paths each built their own stack, and the **Magic Quiver refund** failed to bind the
  exclusive-card "owner" component => a player could hold both "owned" and "owner-less" forms, and since
  stacking compares components one by one, the same item **would not stack**. Two **single entry points**
  are introduced — living pages go through `LivingPageItem#createFor`, copy/refund paths go through
  `BaseEffectCardItem#createCopyFor` (which binds owners for exclusive cards), and all five paths now use
  them, so missing a binding is no longer possible.
- **ActionBar text no longer overlaps the item-name toast + shorter fade** (reported 2026-10-03): the
  actionbar baseline was `guiHeight-58` while the vanilla hotbar item-name toast sits at `guiHeight-59`
  (and moves up with armour/health rows) — only **1px apart**, so they overlapped on the same line. It is
  now `guiHeight-68` (the vanilla actionbar height), leaving at least 9px; the fade was also shortened
  from 1s to **0.5s**.
- **Both actionbar options moved out of the config file** (paired with the fix above):
  `actionbar_duration_ticks` / `actionbar_fade_ticks` are no longer written to the config file — **all
  players are forced onto the new fixed values** (the old `[actionbar]` section is removed automatically),
  avoiding the "changing the default does nothing for existing installs" trap.
- **The config version number is now actually updated** (reported 2026-10-03: "the version number does
  not update when the config changes"): previously an outdated version was only backed up to `.bak` and
  the `config_version` value in the file was **never rewritten**; since the framework keeps an existing
  valid key as-is, the number stayed at the old value and a **content-identical `.bak` was written on
  every launch**. The version is now written back after backing up, making "one version = one migration"
  actually hold.
- **The linked "no soul crystal is torn off a dying player" correction was in fact a no-op - a
  permanently unpickable crystal was left at the death site** (reported 2026-10-03): the correction is
  supposed to reclaim the soul crystal torn off by the linked mod (with max health already restored as
  designed) when a player wearing that mod's cursed trinket and holding Weakness Insight stacks dies.
  But the reclaim filtered on the **vanilla dropped-item type**, while that mod's crystal is carried by
  **its own entity** (whose base class is not a vanilla dropped item) - so the filter never matched and
  the reclaim **silently did nothing**. Because max health had already been restored, the crystal's own
  "reclaim your soul" logic then found nothing to reclaim, so **not even its owner could pick it up**,
  leaving a dead prop at the death site forever. It now queries that mod's carrier entity class directly
  and reclaims **from the death tick onward, every tick** (no longer waiting for a respawn), restricted
  by "owner + held item + freshly created" so that a legitimate older crystal of the same player is
  never touched, and so that the storage crystal dropped by that mod's other branch is left alone.
- **Effect-card sessions swallowed/hijacked too many inputs - selection input scope narrowed** (reported
  2026-10-03: "effect cards lock up the active skill key"): while holding a selector-type effect card (the
  target selector opens automatically while the card sits in the main hand), the mod turned off or captured
  far more input than it needed - (1) the active-skill key J was forwarded straight to the sign's active
  skill, and because such skills "open a session first and only apply on confirm", the **card's own selector
  got displaced by the sign's session**, making the key's ownership unpredictable; (2) the **middle/side
  mouse buttons** were cancelled together with the left button (even pick-block stopped working); (3) the
  card-inventory key H was swallowed, even though this kind of session **deliberately survives opening a
  GUI** (backpack / ESC do not end it) - a straight contradiction. Per the user's ruling the session's input
  is now **narrowed to "release key + collapse key"**: **left click = release (confirm target)**; **right
  click = use on yourself / collapse** - for active skills that can only be released on a target (the
  Astrologer / Detective / Gunsmith / Merchant / Cultist sign actions, plus "You Have I Have" / "Living
  Page" / "Talisman - Misfortune") right click now **cancels the selection outright** (it used to only print
  "this skill cannot be used on yourself" and keep the session); **sneak + right click = collapse**; **the
  active-skill key J = collapse** (it no longer falls through to the sign's active skill). Everything else
  is **left alone**: **middle/side mouse buttons** and the **card-inventory key H** (the card panel can now
  be opened while holding an effect card). NOTE: collapsing is **not** disabling - the server remembers
  "this card is still in the main hand", so the selector does **not** pop back on the next tick; put the
  card away and hold it again to re-open it, and J returns to casting the sign's active skill.

- **Medkit chips no longer re-settle healing on "re-login / dimension change"** (2026-10-04, user decision):
  besides "on equip" and "after respawn", the chip also treated **every re-login** and **every dimension change**
  as a full trigger (add points -> heal for the current stacks x2 -> restart the 1:00 timer), so repeatedly
  re-logging or walking through a portal let you **farm healing without limit** (with 32 stacks a single pass
  healed 64 HP). Per that decision those two moments are now **removed**: the chip triggers in exactly **two**
  places - "**when the chip is actually equipped**" and "**after respawning from death**".
  NOTE: this does not depend on the chip still being in a slot - wearing it through a re-login or a dimension
  change no longer triggers anything either.
- **In-game manual tier wording for the Hanna Sign / Sherry Sign did not match the items' actual tier**
  (2026-10-04, user decision): both signs have **always** been the "Bizarre" tier as items, but the manual
  text called them "Rare" and "Epic". Following the "items are the source of truth" rule, the manual wording
  is now unified to "**Bizarre tier**" (Chinese / English / Japanese in sync).
  NOTE: manual text only - item rarities, drops and recipes are unchanged.

## 1.3.6

> One batch across all four lines (three production lines `1.3.6`, migration line `1.3.6-beta.1`, port line `1.3.6-alpha.1`).

### Content & Balance Changes

- **The "Thousand-Curse Mark" enchantment is renamed to "Blue Curse" and hidden from JEI and the creative menu**
  (Chinese 「青之诅咒」 / English `Blue Curse` / Japanese 「青の呪い」): it is an internal marker (its only purpose is to
  make the Thousand-Curse Scroll count it as one curse), yet vanilla auto-generates an enchanted-book entry for
  **every** enchantment and puts it into both the Ingredients and the Search creative tabs, and JEI indexes creative
  items - so it kept showing up as an enchanted book. Those two entries are now stripped
  (`event/HiddenCurseEnchantment`) and the enchantment line vanilla appends to the chip's tooltip is removed as well.
  On 1.20.1 `isDiscoverable` / `isAllowedOnBooks` / `canApplyAtEnchantingTable` are additionally disabled
  (`isAllowedOnBooks` alone already makes vanilla 1.20.1 filter that book entry out, so the code-side strip is
  belt-and-braces there; vanilla 1.21 does **not** consult that flag, so the strip is mandatory); on 1.21 the
  data tags already block it (it is not listed in `#minecraft:in_enchanting_table`, and its `supported_items` do not
  include books). Hiding only affects "visible / obtainable" and **not functionality** - both curse-counting criteria
  (the `#minecraft:curse` tag on 1.21, `isCurse()` on 1.20.1) are kept unchanged.

- **Blue Curse armour-toughness penalty changed from -100% to -50%**: the armour-toughness modifier of
  `BlueCurseEffect` goes from `-1.0` to `-0.5` (the -20% armour value is unchanged); the effect description, the item
  tooltip and the guide text are updated to match.

- **The Cursed Sword's stacking attack-power cap is raised from 16 to 32** (user ruling, 2026-10-02): the cap comes
  from the prerequisite library's constant `GameplayConstants#CURSED_SWORD_BONUS_MAX` (a `public static int`, not a
  config entry), so **the library was bumped in the same batch** - the three release/migration lines `1.0.6` -> `1.0.7`,
  the port line `1.0.6-alpha.1` -> `1.0.6-alpha.2`, and all four consumer lines tightened their pin and runtime range
  lower bound (`[1.0.6,2.0)` -> `[1.0.7,2.0)`; fabric line `>=1.0.6-alpha.1 <2.0` -> `>=1.0.6-alpha.2 <2.0`).
  The field's name / type / visibility are unchanged, so this is a non-breaking fix allowed by the 1.x compatibility
  contract and consumers need no code change; the chip tooltip uses a `%s` placeholder and follows the constant
  automatically, while the **hard-coded `+16` in this mod's own guide was updated to `+32`** (four lines x three languages).
  Classification: this cap is a **player-visible balance value** (not merely a bug fix) and ships in a patch position
  under the library 1.x contract's "**behaviour fixes that do not change the contract**" - the field's contract semantics
  ("the cap on the Cursed Sword's stacking bonus"), type, name, visibility and signature are all unchanged and consumers
  need zero code changes. **This follows the library's `1.0.3` "gameplay-criteria special case" precedent** (user ruling
  2026-09-24); both library CHANGELOGs carry an explicit note on this classification.

- **The Kanban-musume sign (mimi)'s random-chip passive is now capped at one chip per active use** (reported by the user on 2026-10-01 as a balance problem): the passive used to be "every 25 battle cards returned by the active skill grants 1 random chip", and the active skill first **recycles the entire inventory of cards** and then returns "recycled + 1" random cards ⇒ **the more cards the player carries, the more battle cards come back in one use**, and the old per-card settlement ⇒ **several chips fired at once** (returning 100 cards granted 4 chips at 25/50/75/100), which is far too strong. **Fix**: the accounting is now **settled as a single batch** — the tally becomes old count + battle cards returned this use; below 25 it only accumulates and grants nothing; at or above the threshold it grants **exactly one chip** and subtracts **one** threshold from the tally (the **remainder is carried over** instead of being discarded — the old code reset the tally to zero on every grant). The old per-card entry point `onBattleCardReturned(Player)` was **removed** so callers cannot bypass the cap. ⚠️ **How the totals shift (disclosed as-is)**: the tally changes by `−25 + cards returned this use`, so a use that returns **≥ 25** cards *increases* the carry-over (five consecutive uses returning 100 cards each: old **20** chips vs new **5** — large-inventory bursts are cut hard); conversely, long runs of *small* returns now yield **more** than before, because the remainder is no longer thrown away (starting tally 100, then six uses returning 1 card each: old 1 chip vs new 4). **"At most one per active use" holds in every case.** The 25-card threshold, the "1 Star Coin per battle card" passive and the three tier odds (blue 60% / purple 35% / gold 5%) are **unchanged**.

### Bug Fixes

- **Fixed: signs and chips kept working with no dice equipped (every sign and chip bonus was free)** (reported by the
  user on 2026-10-01): previously, removing the dice neither refreshed the chip slots nor pushed the installed chips back,
  so the bonuses kept applying - a defect, **not a balance change**. Three things are fixed in the same pass:
  (1) **without dice equipped, every sign and chip feature is disabled** - continuous passives, active skills,
  target-selector effects, combat modifiers, player-level tick state machines and each item's own `isEquipped` check are all
  gated - while **already accumulated values are kept** (not cleared, they stay on the attachments / item data);
  (2) **switching to dice with fewer chip slots shrinks immediately**, returning the surplus chips to the inventory (the target is
  derived from the dice that was just equipped, instead of waiting for the next reconcile); (3) **respawning or rejoining while
  still not wearing dice** forces the "no chip slots" initial state and returns the chips to the inventory.
  Chip-slot sizing still uses the mod's own absolute `chip_slots` modifier plus `update()` - the only approach valid across
  Curios 9.5.1 / 5.14.1 / 15.0.0 (15.0.0 removed `grow/shrink/getSizeShift` from the interface). The gate itself is
  `CurioSlotUtil#hasDiceEquipped`.
  NOTE: the three production lines compile, but **in-game verification has not been done**; the Fabric line reuses the existing
  `compat/curios` shim (backed by Trinkets / Accessories) and **needs its own in-game verification**.

- **An Epic item's tooltip frame showed the colour of the previously hovered item (observed as gold, i.e. the Legendary tier colour); Epic now writes its tier colour explicitly** (reported by the user on 2026-10-01, with screenshots): two symptoms with the same root cause appeared in the modpack — ① one of this mod's **Epic** items ("Game Master Sign"; the item name was already the correct light purple) had a **gold** frame; ② an item belonging to an entirely different mod (`oritech:adamant_block`) also had a **flat gold `#FFC24B`** frame. **Root-cause evidence** (three independent facts): a recursive scan of all **491 jars in the pack (including JarJar-embedded ones)** for the colour value `0xFFC24B` matched **exactly one class — this mod's own embedded `Rarity.class`** ⇒ the colour can only have come from us; and because this mod used to leave **Rare/Epic** frames untouched, **any tooltip that does not write its own colour inherits whatever a third party cached from the previous tooltip** ⇒ every tier we do not paint becomes a victim of that residue. **Fix**: the Epic tier changes from "leave it to vanilla" to **explicitly writing its tier colour** (= the vanilla EPIC colour `#FF55FF`) — as soon as we write the colour ourselves, that tooltip is guaranteed to use our value and is no longer affected by any third-party cache. ⚠️ **The Rare tier is deliberately left untouched this time** (the user asked for Epic only); by the same mechanism it can still be polluted by residue — if you want it painted as well (vanilla RARE colour `#55FFFF`), that needs a separate decision. ⚠️ **Not applicable to the 26.1.2 line**: its tooltip frame is a nine-slice texture and the platform exposes no colour event (`ClientHooks#onRenderTooltipTexture` hands out a texture ID) ⇒ the vanilla texture is kept; this is a registered platform difference.

- **The Epic frame used with Tooltip Overhaul now matches the vanilla EPIC colour too**: in `assets/astral_dice/tooltipoverhaul/custom_frames.json` the Epic frame changed from "that mod's EPIC three-stop gradient" to a **flat `#FF55FF`** (byte-identical across all four lines), keeping it consistent with this mod's own painting path. ⚠️ That file is only consumed where **Tooltip Overhaul** is installed (it is inert data otherwise); in the current modpack ("狐の航空学 Voxy Edition") Tooltip Overhaul is `.disabled` and the mod actually taking over tooltip frames is **Iceberg** — see below.

- **The root cause of "frames show the previous item's colour" (Iceberg) is eliminated in this release — a dedicated mitigation was added that adapts to both generations of Iceberg** (appended 2026-10-01): at the moment the bug was reported, the mod actually painting the frame was **not** Tooltip Overhaul (that pack's TO was `.jar.disabled`; ⚠️ that state can be reverted at any time — the log at 15:02 the same day shows TO loaded again — and this mitigation is harmless either way), but **Iceberg** (`[冰山] Iceberg-1.21.1-neoforge-1.3.2`, pulled in by AdvancementPlaques). Iceberg keeps one process-wide static colour cache, `Tooltips.currentColors`: **in the 1.3.2 generation** that field is only written **while drawing** (a colour other than the vanilla default is **cached**; the vanilla default makes Iceberg **draw with the cached colour and cancel the vanilla draw**), with **no per-tooltip reset** ⇒ **any tooltip that keeps the vanilla border colour (this mod's Rare tier, other mods' items, vanilla items) inherits the last custom colour** (the gold `oritech:adamant_block` frame in the user's screenshot is exactly this). **Mitigation**: a new client class `client/IcebergTooltipCacheGuard` (one copy per line) reflectively writes `Tooltips.currentColors` back to **Iceberg's own** `DEFAULT_COLORS` at the very start of every tooltip render, and **skips when Iceberg is already managing that tooltip's colours** (the newer Iceberg generation — 1.4.1.1, the one in the 26.1.2 test pack — already writes this cache itself at the start of each tooltip, and its `DEFAULT_COLORS` is **pure white**; a hard reset there would wipe the colours that mods such as LegendaryTooltips set through `ColorExt`, so it must be skipped) ⇒ the carry-over is fixed while **no third-party mod's behaviour is changed**. Hook points: the three NeoForge / Forge lines use `RenderTooltipEvent.Pre` (fired by the **first statement** of `GuiGraphics#renderTooltipInternal`, before the colour event and the actual draw); the Fabric line has no dispatcher for that event ⇒ its `ClientTooltipBridgeMixin` resets first and dispatches the colour second inside `renderTooltipInternal`. Safety: no hard dependency on Iceberg (the target class is looked up by string name and absent mods are silent), **exactly one field is written** (all other Iceberg flags are read-only for us), and any failure **permanently disables** the mitigation with a single log line (**never throws** — tooltip rendering runs on the render thread). Opt-out: `-Dastral_dice.icebergTooltipGuard=false`. ⚠️ Consequently **this mod's Rare tier still follows vanilla and paints nothing**, no longer needing to paint its own colour for self-defence.

- **The "1 random chip per 25 returned battle cards" pool of the Kanban-musume sign (mimi) is now derived at runtime — previously 20 later-added chips could never drop** (reported by the user on 2026-10-01): the pool used to be three **hand-written lists** (13 blue / 16 purple / 12 gold = 41 entries), while **61** chips are actually registered ⇒ **20 were missing** (6 Rare / 8 Epic / 6 Legendary; by archetype: 10 charge / 7 no-archetype / 2 shooting-star / 1 healing), including exactly the ones the player named — the **charge** chips (energy recycler, electric sword, warp engine, current core, advanced peripherals, electric glove, airbag, perpetual motion, railgun, primordial core) and the **shooting stars** (purple / golden). **Fix**: the hand-written tables are gone; the pool is now **derived at runtime by walking the item registry** — every item that extends `BaseChipItem` is bucketed by this mod's rarity tier (blue = Rare 60% / purple = Epic 35% / gold = Legendary 5%) ⇒ **future chips join the pool automatically, with no code change needed here** (the old tables were deleted on all four lines). The semantics are unchanged: `blank_chip` (a plain item, not a `BaseChipItem`) stays out, **upgraded chips stay in** (as before), and Pinnacle / Bizarre chips are excluded per the existing "not in pools" ruling (none exist today; if one is ever added a log line is emitted instead of silently dropping it); the three probabilities and the 25-card threshold are untouched. The first pool build logs an assertable reading, `AP_MIMI_CHIP_POOL: blue=… purple=… gold=… total=…`, so it can be checked in a smoke run.

- **Medkit chips now fire a full healing trigger immediately on equip and again after respawn / relog / dimension change** (reported by the user on 2026-10-01: "equipping doesn't trigger healing, and respawning doesn't either"): the two medkit chips (Emergency / Complete) previously had **only** two paths that added healing layers — "on Dice Blessing trigger" and "on every 1:00 settlement". The 1.2.0-rc1 balance pass removed their equip entry point (which at the time healed instantly), and no equip-side entry was ever put back, so **putting the chip into a chip slot did nothing at all**; respawn was the same story — Curios replays the equip callback after respawn / relog / dimension change, but the chip did not implement that callback, so the replay was a no-op. **Fix**: the equip entry point is restored, and all four moments now go through one **full trigger** — add the chip's layers (Emergency +1 / Complete +3), then heal for the current layer count ×2, then start/reset the 1:00 timer, exactly the same semantics as "on Dice Blessing trigger". **Anti-farming (user's ruling)**: layers granted by the equip trigger are **tracked per chip** (`medkit_equip_grant_amounts`, **by the amount actually gained** — if layers are already at the cap of 32, nothing was gained and 0 is recorded, never the nominal value), and **unequipping revokes them from that ledger and releases the gate**; a per-equip-session gate additionally makes "Curios' replay" and "our explicit lifecycle trigger" **mutually exclusive**, so the same moment cannot fire twice. ⚠️ Layers granted by the blessing trigger and the 1:00 settlement are performance rewards and are **not revoked on unequip**; heal that has already been settled is never clawed back. ⚠️ The Fabric line's dimension-change dispatcher is new in this release (`ServerPlayerDimensionTravelBridgeMixin`'s `@At("RETURN")`).⚠️ **Known residue (disclosed as-is)**: the relog and dimension-change paths both **release the gate before triggering**, so **every relog and every dimension change fires one more full trigger** (adding +1/+3 layers when below the cap, and **still healing for 32×2 when layers are already capped at 32**). This is a **mathematical consequence** of the ruling that these two moments must trigger, not an implementation defect — it is logged as `KNOWN-ISSUES` **KI-G2**, and whether to throttle it (cooldown / only fire after death / drop these two moments) is pending a decision.

- **Chip status icons completed + all damage-boost chip indicators switched to infinite duration**
  (ruled by the user on 2026-10-01): (1) **five chips that previously had no HUD icon at all now have one** -
  Whetstone, Adrenaline (one icon each for Common / High-Grade), Cursed Sword, Electric Sword and Railgun;
  (2) **every damage-boost chip indicator now follows "shown permanently while it can take effect"**, i.e. infinite
  duration instead of a short countdown - Flashlight (- Strong Light) and Revenge Halberd go from a 5-second countdown
  to infinite (the Cutter chips were already infinite);
  (3) the six new indicators share the exact predicate of their attack modifier and go dark together with the global
  gate when no dice is equipped (the accumulated values are still kept): Whetstone = below 50%% health (attack +4 /
  damage taken -2); Adrenaline = below 50%% health (attack & defence +3 Common / +8 High-Grade); Cursed Sword =
  accumulated attack bonus > 0; Electric Sword = charge ≥ 4 (one point of attack per 4 charge); **Railgun = charge ≥ 6
  (attack +5 active, i.e. "ready")**. Implementation: a new marker effect class `effect/ChipReadyEffect`, six
  registrations in `ModEffects`, and per-tick maintenance in `PlayerTickEvents#updateChipBonusIndicators` (all via
  `refreshIndicatorInfinite`); the icons are byte-for-byte copies of `images/<chip>.png`, the same spec as the existing
  status icons. As the only remaining caller of the finite-duration `refreshIndicator` disappeared with this change, it
  has been removed. A new gate `scripts/verify/verify_effect_icons.py` (every `MOB_EFFECT` registration must have a matching
  `mob_effect/*.png`) now covers all four lines at 100%%, so "registered an effect but forgot the texture" can no longer
  slip through.

  (4) **a related hazard was fixed along the way**: the per-tick maintenance of these indicators used to be
  short-circuited by `if (!diceGated)`, so **after removing the dice nothing would remove the icons** and they
  stayed as a stale "feature off, icon still on" state. The three maintainers now run every tick regardless of that
  short-circuit, with the gate pushed down into their own conditions (chip conditions go through `isEquipped`,
  which already carries the gate; the Cutter's `hasCutter` / `hasBlade` now apply it explicitly) - so the icons are
  removed without dice while the accumulated values are still kept.

  (5) **follow-up fix for a pre-existing leak found by the independent second-pass verification**:
  **Adrenaline was the only chip in `item/chip` missing the "is dice equipped" gate** - it has no `isEquipped`
  and both its checks and its defence conversion query Curios directly, so **without dice the High-Grade
  Adrenaline 20% dodge still resolved on the event bus**, contradicting the 1.3.6 rule that without dice every
  feature is disabled. The same omission meant the two new Adrenaline icons **would not go dark after removing
  the dice** and that the icon predicate diverged from the gated predicate in `DiceCombatModifiers` (producing an
  "icon lit but no bonus" state). Fixed by adding the gate to that class curio lookup, the same way every other
  chip `isEquipped` starts.

- **Railgun lightning is now gated to "the player's own melee weapon attack (dice combat)"** (ruled by the user on 2026-10-01):
  previously any damage whose **direct entity** was the player registered a strike, so three kinds of attacks misfired:
  (1) any non-melee attack whose direct entity is recorded as the player (ranged / spell / skill damage);
  (2) **Thorns and other damage reflection** - `damageSources().thorns(owner)` sets *both* the causing entity and the direct
  entity to the attacked player themselves, which under the old check is indistinguishable from a player swing;
  (3) **pet attacks** - both vanilla wolves and the Touhou Little Maid `EntityMaid` use `mob_attack` (the source entity is the
  pet itself), but the old check never verified the causing entity.
  The single entry point is now `DiceCombatEvents#isPlayerMeleeAttack(player, source)`, whose three conditions are all required:
  the causing entity and the direct entity are both that player; the damage type is a **player-attack type**
  (1.21.1 / 26.1.2 use `DamageTypeTags.IS_PLAYER_ATTACK`; 1.20.1 has neither that constant nor an `is_player_attack` tag file in
  its vanilla data pack, so it matches `DamageTypes.PLAYER_ATTACK` directly); and the main hand holds a melee weapon
  (reusing `#isMeleeWeaponAttack` - **the same threshold as dice-combat resolution**).
  Item tooltip and guide text changed from "On attacking a hostile target" to "On a **melee** attack against a hostile target".
  (Known boundary, logged honestly: if a third-party mod uses `damageSources().playerAttack(owner)` to strike on a pet's behalf,
  that damage is identical to a real player attack at the damage-source level and cannot be told apart (a bytecode scan of the `[车万女仆] touhoulittlemaid-1.5.3` jar shipped in this pack found zero `playerAttack` references and `EntityMaid` using `mob_attack`, so no pet attack in the current pack slips through) - the project's own
  "skill damage" type exists precisely to avoid that shape.)

- **Gunsmith sign (moses): three logic fixes + unified damage-increase / damage-reduction settlement** (user ruling, 2026-10-02):
  (1) **Weakness Insight now grants a stack on every attack**: it used to be limited to one stack per Broken segment
  (attachments `moses_broken_attack_rewarded` / `moses_dodge_counter_rewarded`), so only the first hit on a target granted
  a stack. It now grants **1 stack per attack and per incoming attack from a Broken target**, up to 4; **once capped, further
  attacks still refresh the 1-minute timer** (same-amplifier refresh in `WeaknessRevealEffect#addStacks` - vanilla
  `MobEffectInstance#update` refreshes duration when the amplifier is equal and the new duration is longer). Both
  bookkeeping attachments are no longer read or written (kept for save compatibility only).
  (2) **King Power's self-damage now really costs 8**: `astral_dice:card_cost` used to be registered only in
  `bypasses_cooldown`, so armour / protection / resistance shaved it away and the cost was effectively nil. It is now
  registered in `bypasses_armor` + `bypasses_enchantments` + `bypasses_resistance`, skipping all three conventional
  reductions, and is covered by the new "unreducible" check (see 3) so this mod's flat reductions no longer apply either.
  **Life-saving paths still work** (airbag, totem, ender dice, whetstone's "cannot be one-shot"); `bypasses_invulnerability`
  is still **not** registered (creative mode / respawn invulnerability still immune).
  (3) **"Damage increase" moved to an independent true-damage segment**: Berserk's "take +1 damage per stack" used to be
  merged into the incoming damage at `LivingDamageEvent` (priority LOW) => it was shaved by armour / protection / resistance
  and eaten by flat reductions such as the whetstone, the two cancelling each other out. It is now a **separate segment of the
  new `astral_dice:unreducible_damage` type** (`bypasses_armor` + `bypasses_enchantments` + `bypasses_resistance` +
  `bypasses_cooldown`), following the same pattern as the spell-damage bonus in `DamageEffectCardHandler` (ThreadLocal
  re-entry guard `BERSERK_BACKLASH_APPLYING` + independent `hurt`).
  Note on timing: the segment settles **before** the original hit lands (the existing pre-nested pattern used by the
  spell-damage true-damage segment), so it **does** affect the lethal check of the original hit (the airbag reads a
  `getHealth()` already reduced by this segment). That is not in conflict with "settled independently and unaffected by
  reductions", but it is **not** "does not affect the lethal check" - the earlier wording is retracted.
  (4) **"Damage reduction" verified across the codebase (2026-10-02)**: the whetstone `-2` and the Muscle Detective sign
  `-N` already run in the **final damage stage** (`LivingDamageEvent` at `LOWEST`, after armour and absorption) on the
  **heart damage the player would actually take** (1.21.1 / 26.1.2 additionally back-fill the saved part so absorption
  consumption stays unchanged) => consistent with "deduct from the damage actually taken"; their settlement stage was
  **not** changed. Those are the only two flat reductions in the repo (the obsidian dice explosion reduction and Fate
  Guidance are **percentage** reductions, out of scope and untouched).
  Implementation: new `ModDamageTypes#UNREDUCIBLE_DAMAGE` plus an "unreducible" check in `ChipDamageHandler`; a
  `flatReductionEnabled` parameter added to `WhetstoneChipItem#modifyIncomingDamage` (the **life-saving part is unaffected**).

- **The Cursed Sword chip's attack bonus no longer resets on death - only a genuine unequip clears it** (ruled by the
  user on 2026-10-01): the bonus lives on a player attachment, and on death the chip leaves the curio slot with the
  drops, so Curios immediately fires `onChipUnequip` and zeroes it. That callback runs **before** the attachment copy
  performed on player clone, so even a `copyOnDeath` flag cannot save it - one death wipes everything. It now uses the
  **same two-layer scheme** as the Investigator `rin_pages` / Ninja `komachi_damage_bonus` / Mamushi `mamushi_awakening`
  bonuses: a `copyOnDeath` attachment flag (plus the clone whitelist on 1.20.1), and a dedicated
  `DeathPreservedBonuses` slot that snapshots the value on death and writes it back after respawn/clone.
  Whether the bonus **applies** is still decided by "is the chip equipped", so an unequipped player gains nothing.

## 1.3.5-hotfix

> A **patch release** on top of 1.3.5 (the same fix shared by the three production lines). Per the release rules a
> `-hotfix` version lands on the **same `1.3.5` tag** and **refreshes that Release** (no new tag is created). The
> bundled prerequisite library is updated to `1.0.6` (`1.0.6-alpha.1` on the port line).

### Bug Fixes

- **The party-detection fix had only landed on the port line; this hotfix applies the same defect fix to all three
  production lines (1.21.1 / 1.20.1 / 26.1.2)** (found in a self-review on 2026-10-01): 1.3.5 already fixed party
  detection for parties that do not live on the scoreboard, but on the **three production lines** the reflection
  code that hooks up to party mods **never worked at all** - the four manager accessors it looked up are declared on
  a **nested interface** (the outer class does not have them, and `Class#getMethod` does not cross into a nested
  interface), and the client-side entry point **does not exist**; the failure was swallowed by the same `catch`, so
  the backend **was silently never enabled** and always fell back to the vanilla scoreboard - with exactly the
  consequences described in 1.3.5: **players in the same party could still damage each other, the railgun still hit
  allies, and friendly effects still leaked to the whole server**. Every signature is now corrected against the
  **real published artifacts**: the accessors are resolved from the nested interface; the client side goes through
  `getKnownPlayer(UUID)` (its accessor has **no `get` prefix**); "same party" is compared by **party id** (not the
  per-player personal party id, which differs for every player).
- **`hasTeam` now tests "party / team organisation" instead of "a team object exists"**: these mods **create a
  personal party for every player**, so the old test was always true and completely blocked the
  "no party means friendly effects hit the whole server" fallback. It now tests party / server team.
- **A startup log line now reports each party backend's status** (three production lines `AP_PARTY:`, port line
  `AP_FAB_PARTY:`): per backend it prints `back_ftb=on|off` / `back_opac=on|off` plus the failure reason, so
  "installed but not working" is no longer a guessing game.
- **The bundled prerequisite library is updated to `1.0.6` (`1.0.6-alpha.1` on the port line)**: the library's
  "friendly target collection" depended on the **same** wrong third-party signatures and has been fixed on the
  library side as well - honouring the note in 1.3.5 that "this defect is on the library side and will be fixed in
  its next release".

> NOTE **Verified in game (this retracts the caveat from 1.3.5)**: 1.3.5 said the third-party party-mod support was
> "wired up and will activate once installed, but not verified in game". This time the party mods were **actually
> installed** in the test environment and a real launch was performed; the startup log shows **both backends
> connected successfully** (`back_ftb=on back_opac=on`, with no runtime disable) - so that caveat is retracted.
> NOTE The **behavioural** check ("do two players in the same party really stop hurting each other?") is still not
> done (a single process cannot cover it), so the evidence here is at the **backend-connection** level, not at the
> gameplay level.

## 1.3.5

### Content & Balance

- **The decay of the Gunsmith's "Weakness Insight" and the Great Detective's "Reasoning Time" is now an independent 1-minute timer** (user ruling 2026-09-30): both passives used to hang off "when a Dice Blessing ends" - one stack per blessing, so their decay was entirely bound to the blessing's start/end. They now run on **their own 1-minute timer**: the effect duration changes from infinite to **1 minute**, and when it expires naturally the stack count drops by 1 and the timer restarts (at zero stacks the effect is simply gone). For the Gunsmith the stack count lives in the effect itself (each stack: attack/defense +1 and minimum dice roll +1, up to 4); for the Great Detective it lives in player data (**not lost on death**), and both now decay identically. NOTE the UI follows: these two effects are no longer "permanent icons without a countdown" and now show their remaining time. Gaining a new stack **resets** the timer.

- **Crafting recipe material changes for signs / chips (2026-09-30, per user's list)**: 16 recipes were re-materialised (identical across all three lines). Five signs - Padman Sign: wither skeleton skull x2 -> **black stained glass x2**; Ninja Sign: echo shard -> **amethyst shard**; Nancy Lu Sign: sculk x2 -> **cyan concrete x2**; Secret Detective Sign: beacon -> **end crystal**; Megas Sign: beacon x2 -> **gold ingot x2**. Eleven chips - Magic Quiver: echo shard -> **spectral arrow**; Advanced Peripherals: echo shard -> **redstone comparator**; Perpetual Motion: nether star -> **netherite ingot**; Primordial Core: echo shard x2 -> **netherite ingot x2** and dragon head -> **dragon's breath**; Magic Tome: echo shard -> **ender eye**; Boxing Gloves (Basic): sponge x3 -> **white wool x3**; Speed Skates (Basic): blue ice x2 -> **ice x2**; Adrenaline (Regular): nether star -> **ender pearl** and wither rose x2 -> **soul sand x2**; Member Recommendation: ink sac -> **book**; Cursed Sword: popped chorus fruit x2 -> **soul campfire x2**; Piercing Gun: echo shard x2 -> **amethyst shard x2**. Every grid and material multiset stays globally unique (uniqueness gate green); the handbook entry for the Megas Sign was updated in step (beacon x2 -> gold ingot x2).

- **Effect-card cooldown rework: fully decoupled from effect duration, cooldown starts on every play** (user ruling 2026-09-30): previously a cooldown only began once the **play count was exhausted**; a round that was not fully used waited until **every effect from the cards played had expired** before a cooldown was added - the cooldown was dragged along by effect duration and the pacing was uncontrollable. Now: **a cooldown starts on every play, and every play within the same round resets it to 45 seconds** (was 30) - i.e. the round ends (and the play count resets) 45 seconds after the last play; reaching the play-count cap is no longer checked separately and simply resets the cooldown like any other play. **Effect duration no longer blocks play**: once the cooldown has run out you can immediately start a new round even if the effect is still active (the old "effect pending" mechanic is gone and its handbook entry has been removed). Also: while you have **Charge**, the effect-card cooldown cap changed from **20 to 30 seconds**. NOTE all other rules for a not-fully-used round are unchanged - you may still spend the round's remaining plays while the cooldown runs, and the play-count cap and its sources (Big Backpack / Ninja Star / Living Page / Fu Card / sign actives +1) are untouched. NOTE a knock-on effect: since a cooldown now starts on every play, the **window in which the Ninja Sign's active skill (which refuses while an effect-card cooldown is running) can be used is noticeably narrower** - a direct consequence of the new rule.

- **The Healing timer is decoupled from the Dice Blessing and now settles every 1:00** (user ruling 2026-09-30): the healing timer (30 s) used to run only while the Dice Blessing was active - once it ended the healing layers neither decayed nor healed and the stacks simply waited for the next blessing. It is now a **fully independent 1:00 timer**: triggering the Dice Blessing still settles once (Medkit top-up -> heal for layers x2 -> start the timer), and **every 1:00 thereafter it settles on its own**, independent of the blessing: **halve the healing layers (round down) -> top up by the Medkit's fixed amount -> if the layers are still above 0, heal for layers x2 and start the next 1:00 cycle; at 0 the "Healing" effect is removed**. **Worked example (from the user)**: 4 layers + Medkit-Complete (3 layers) => halve to 2 -> +3 = **5 layers** => heal **10 HP** => start this 1:00 cycle. The Medkit chip keeps its role (a fixed bonus on gain/refresh) and now tops up **after each settlement (halving)**. The Medkit chips' item descriptions are shortened to "**Healing layers +1 / +3**" (the trigger timing is no longer described). The "Healing" icon is decoupled from the blessing: it shows **whenever the healing layers are above 0**, and **as long as any layers exist the timer is always flowing** (if the layers are above 0 while no timer is running, a full cycle starts immediately) - the indicator's duration is always the **remaining 1:00 countdown** and **never vanilla "infinite duration"** (that is reserved for "self-condition" indicators such as the Cutter chips); after a settlement, remaining layers (or a Medkit top-up) start the next cycle, and it disappears at 0.

- **The Cult Leader Sign's tooltip has been trimmed** (user request 2026-09-30): both the Descent tooltip and its handbook entry no longer carry two redundant notes - "(not counted as attack power)" and "(melee or ranged, must hit)" - leaving only the mechanics themselves.

- **The Moses (Gunsmith) Sign's active/passive rework + two "curse corrections" linked with Enigmatic Legacy(+) (user ruling 2026-09-30)**: the active "Weakness Counter" now reads "designate a target and apply Broken (2:00) to it: the target's combat dice are locked to 0, and **Broken can only be applied to a target that does not already have it**"; the passive now starts with "when a target affected by Broken attacks you, **dodge the attack and counterattack**", and grants 1 Weakness Insight (max 4) each time you dodge, counterattack, or attack a target affected by Broken; each layer gives +1 attack/defense and +1 minimum dice roll, losing one layer per minute. **New link (item tooltip note block)**: while wearing the Cursed Ring and having Weakness Insight - corrects Curse 3: **removes the armor reduction**; corrects Curse 6: **soul crystals are no longer dropped on death** (no longer reducing max health). NOTE the two lines are adapted separately: 1.21.1 links Enigmatic Legacy+ (`enigmaticlegacyplus`, where the armor-curse modifier id is the ring's own item id) and 1.20.1 links Enigmatic Legacy (`enigmaticlegacy`, whose armor-curse modifiers are fixed UUIDs - the two versions differ). Neither line references third-party internals (the soul-crystal counter goes through reflection), and the whole block is silently skipped when the corresponding mod is absent.

- **Fixed a chain-wide silent failure of the Enigmatic Legacy(+) links** (self-found 2026-09-30): the two lines target **two different mods** - 1.21.1/26.1.2 = Enigmatic Legacy+ (`enigmaticlegacyplus`), 1.20.1 = Enigmatic Legacy 2.30.1 (`enigmaticlegacy`) - while **the item-id paths are identical and only the namespace differs**. The 1.20.1 side had copied the `enigmaticlegacyplus:` prefix, so the Cursed Ring was never recognised: **the -40%% dice curse penalty, the -20%% with the Acknowledgment, the Twist's immunity and the Fate Guidance card's Curse 1 correction were all inactive** (silently, with no error), and the three tooltip note blocks never showed because their ModList gate named the wrong mod. Namespaces are now per-line. A second, same-root error was fixed alongside: **the Bless's full immunity** was keyed to `enigmaticaddons:the_bless` on 1.21.1, while that item actually ships inside `enigmaticlegacyplus` itself - so that immunity had never worked either. NOTE 1.20.1 **has no Bless item** (it belongs to the ported version), so that one branch remains inactive there (noted in code).

- **Recipe change + new kill drops for Star Coins / Star Plates** (user request 2026-09-30): (1) **Golden Star Plate now has two recipes** - the shapeless "Star Plate + 2 Nether Stars" recipe was removed earlier the same day, then a shapeless **"1 Star Plate + 1 Nether Star"** recipe was added per the user's list (a different amount, so not the same recipe as the removed x2 version): both "Star Plate + Nether Star" and the shaped "3 Star Plates + 6 Star Coins" now exist; (2) Star Coins gain a new source - they drop with a chance when a **player kills** the following mobs (1 coin per drop): **Zombie / Zombified Piglin 1%**, **Enderman / Piglin 3%**, **Piglin Brute 20%**. (3) **Star Plates** now use tiered kill drops: **Wither 100% x5**, **Warden 100% x3-5**, **Elder Guardian 100% x1-3**, **Ghast 100% x1**, **Wither Skeleton / Guardian 5% x1** (the Wither and the Warden used to always drop 1; their amounts have been updated accordingly), with all other monsters still at 0.3%. NOTE every roll only happens when the killer is a player (indirect kills such as arrows or thrown items count too), and the Star Coin and Star Plate channels roll independently. NOTE the chances and tiers live in `event/LootInjectionHandler` - that is the single place to change them.

### Bug Fixes
- **After the effect-card cooldown rework the Ninja Sign's active skill could barely be used; it now only requires "this round's play-count cap has not reached 9"** (user report 2026-09-30): the cooldown rework above makes **every play start a cooldown**, while the first of the Ninja Sign active skill's three old release preconditions was "an effect-card cooldown is running -> refuse". That gate made sense under the old rule (a cooldown only began at the play-count cap, so a running cooldown meant the round had no room left), but under the new rule it is **almost always true**, effectively locking the active skill out. The gate is removed: **as long as this round's play-count cap has not yet reached the 9-card ceiling, the skill can be used and grants one extra play**. The other two preconditions are unchanged (cap already at 9 -> refuse; already granted this round -> refuse). The now-unused message `msg.astral_dice.komachi_active_cooldown` was removed from all three lines and all three languages.


- **On 1.20.1, opening the inventory crashed the client: the effect-tooltip Mixin had a wrong injection parameter** (self-found 2026-09-30): the 1.20.1 channel for "status effect descriptions" rewrites vanilla `EffectRenderingInventoryScreen#renderEffects` with a Mixin, and both `@Redirect`s were declared with `require = 2` - but **Mixin's `require` is the *minimum* number of matching injection points, not a tolerance for failure**. That method contains only **one** call each to `MobEffectUtil.formatDuration` and `List.of`, so the point count can never reach 2 and the class throws an `InjectionError` the first time it loads (opening the inventory) - **the inventory would not open and the client crashed outright**. Both are now `require = 1` (each call occurs exactly once in that method), and the class javadoc now states explicitly that `require` is not a tolerance, so it will not be reverted by mistake. NOTE this defect also blocked 1.20.1 data generation (datagen loads client classes and applies that Mixin) - data generation returned to normal immediately after the fix.

- **Party detection was completely broken: players in the same FTB party could still damage each other, and the railgun still hit allies** (user report 2026-09-30): every party check in this mod used the **vanilla scoreboard team** (`player.getTeam()`) - but a modpack's party is **not necessarily** a scoreboard team: FTB Teams and Open Parties and Claims (OPAC) each keep their own party data, and for such players the scoreboard team is always `null`, so party detection **failed entirely**. There is now a single entry point, `combat/PartyRelations` (vanilla scoreboard union **FTB Teams** union **OPAC**, including OPAC **ally parties**), and roughly **30** "who is hostile to whom" checks plus 5 party checks across the mod now route through it (including the railgun lightning target filter, missile/shooting-star/fan splash targeting, and every chip and sign that only works "when attacked by a hostile").

  Also fixed a **defect with the same root cause**: the library's "friendly target collection" relies on FTB reflection with the **wrong signatures** (it looks for `getTeamForPlayer(Player)`, while FTB Teams' real server-side signatures are `getTeamForPlayer(ServerPlayer)` / `getTeamForPlayerID(UUID)`); both lookups fail and are silently swallowed, always returning empty - so FTB players counted as "in no party" and fell into the "no party means every player is friendly" fallback, which meant friendly effects (Big Bowl of Stew, Bank Card "Unlimited", Luxury Feast, the Great Detective's "Friend's Guard", the Hanna Sign's "Friend's Blessing") **leaked to the whole server** (the OPAC branch looked for `dev.darkhax.opac.*`, which does not exist either; the real package is `xaero.pac.*`). Both now route through `PartyRelations` (honouring the same per-system enable switches as the library). This defect lives in the **library** and should be fixed there in its next release; this change works around it on the mod side.

  **How far this was actually verified (stated plainly)**: **none** of the three modpacks has OPAC installed, so the OPAC branch is "wired up and will activate once installed" and is **not verified in game** (its API was checked against the source of `thexaero/open-parties-and-claims` branches `1.21` / `1.20`). The three lines also differ in what is installed (1.21.1 ships FTB Teams + Library; **1.20.1 has no FTB at all**; 26.1.2 has Library but **no Teams**), so both third-party backends use **reflection plus a mod-presence guard** (`Class.forName`, resolved lazily): if either fails to resolve or throws, that backend is permanently disabled and detection falls back to the vanilla scoreboard, so a third-party update can never crash this mod. The FTB branch is wired to its real source API (`TeamManager#arePlayersInSameTeam(UUID,UUID)` server side / `ClientTeamManager#getTeamForPlayer(Player)` client side).

- **Third-party melee weapons on 1.20.1 (Tinkers' Construct, Cataclysm, ...) could not trigger the Dice God's Blessing - the check is now a blacklist** (user report 2026-09-30): the old check was a **whitelist** - only vanilla `SwordItem` / `AxeItem` / `MaceItem` / `TridentItem` counted as melee weapons, while most modded melee weapons **do not extend** those vanilla classes (Tinkers' Construct and Cataclysm especially) - so attacking with them never triggered the blessing at all. It is now inverted into a **blacklist**: only "empty hand / shield / tools (pickaxe / shovel / hoe, **axes kept** - an axe is a melee weapon) / ranged weapons (bow / crossbow) / blocks" are excluded; everything else counts as a melee weapon that can trigger. The check now uses only vanilla **item tags** (`pickaxes` / `shovels` / `hoes`) and interfaces (`ProjectileWeaponItem` / `BlockItem`) and **no longer references class names such as `SwordItem` / `DiggerItem`** - 26.1.2 has refactored all three away; the method body is byte-identical across the three lines (tag availability verified from the sources jars).

- **Goety's sorcerers (and similar mobs) kept drinking milk to clear effects, causing server lag - mobs may now clear their own effects** (user report 2026-09-30): this mod has a namespace guard that cancels every external removal of `astral_dice:*` effects (milk / `/effect clear`). Goety's sorcerer AI clears its abnormal effects by drinking milk - with the removal cancelled the effect is never actually cleared, so the AI **retries forever** and the server lags (vanilla witches and similar units from other mods behave the same way). An exception is added: **when the target is not a player the removal is always allowed** (the effects this mod applies to mobs are mostly debuffs - Mark / Weak Mark / Broken / Misfortune / Undercover Investigation - so letting them clear those is harmless); the player-side rule is unchanged.

- **"Mark" is no longer protected from clearing - players can now remove it with milk** (user ruling 2026-09-30): Mark used to be protected by the same namespace guard as every other effect of this mod, so players could not clear it themselves. Mark's strength lives in its **stack count**, and it is a debuff applied to a **target**, so players have a legitimate reason to want it gone - external removal of `MARKED` is now allowed (milk or `/effect clear`). NOTE a known minor visual residue: the glow that accompanies Mark still shares its lifetime (it cannot be cleared separately while Mark is present), so if a bulk clear processes the glow before the mark, the glow lingers until it expires naturally (at most 60 seconds).

- **Two handbook pages displayed a raw translation key** (2026-10-01; one reported by the fabric branch, the second found by a full local audit): page 6 of the handbook's "Special Effects" entry and page 3 of the "Cult Leader Sign" entry referenced **language keys that no longer exist** - the former's "effect pending" note was removed together with that mechanic (the effect-card cooldown rework in this release), the latter's "anti-farming" note was removed by the handbook redundant-note cleanup, but **the handbook pages were not removed along with them** - so in game those two pages displayed the raw key `astral_dice.guide.entry.*`. Both pages have now been removed, matching the intent of those two cleanups. NOTE this class of defect was **undetectable by any existing gate** (`check_lang_sync` only compares the key sets of the three languages against each other, not "handbook references are a subset of lang") - a new gate, **`tools/audit_patchouli_keys.py`**, was added in the same batch (it walks every translation-key reference in the three lines' handbook JSON and checks it against that line's three languages, including item-name keys such as `item.astral_dice.*`; currently 1161 references / 0 dangling).

## 1.3.4

### Bug Fixes

- **King's Power's 8-point self-damage often did nothing at all in combat** (user report 2026-09-30): the cost went through the dice damage type `astral_dice:dice_damage`, which is **not** listed in `minecraft:tags/damage_type/bypasses_cooldown`, so it obeyed the vanilla invulnerability window - vanilla `LivingEntity#hurt` **returns false outright** when `invulnerableTime > 10` and the incoming amount is `<= lastHurt`. Right after being hit by a mob (or on a second King's Power in a row) the 8 points were swallowed whole: the stacks went up while the health bar did not move, making the cost purely cosmetic (creative mode's `abilities.invulnerable` negates it entirely as well). A dedicated `astral_dice:card_cost` damage type is added and registered in `bypasses_cooldown`, and King's Power now uses it, so the cost settles even inside the invulnerability window and **always lands**. It is deliberately **not** in `bypasses_armor`: armor / resistance / protection still apply, exactly as before (a cost is not true damage).

- **The Sweeper Sign lost part of its attack/defense passive on death** (user report 2026-09-30): the death cleanup carried a block that **actively zeroed** `jasmine_atk_bonus` / `jasmine_def_bonus` (added 2026-09-15 to mirror the Guardian Sign's "lose stacks on death"). Both values live on the sign's own data components, so dropping or keeping the item wiped them along the way. Per the user's ruling this is now **kept on death** (same stance as the Ninja Sign's `komachi_damage_bonus`, the Investigator Sign's `rin_pages` and the Mamushi Sign's `mamushi_awakening`): the bonuses ride on the item itself and survive both the death drop and the respawn pickup. The **only** path that clears them is genuinely unequipping the sign (`JasmineSignItem#clearSignData`). The equivalent reset on the Padman Sign is unchanged.

- **The Magic Tome's play-count effect showed an 8:20 countdown although it has no timer by design** (user report 2026-09-30): the effect (`magic_tome_count`, amplifier = number of effect cards used so far) is refreshed every tick by the chip and removed when the count returns to zero - it never had countdown semantics - yet it was applied with a hard-coded `10000` ticks, so the HUD and the inventory panel always displayed a huge remaining time. It now uses the vanilla "truly infinite" duration (`MobEffectInstance.INFINITE_DURATION`) and renders as **∞**.

- **Every "permanent" effect in the mod now uses the vanilla infinite duration (the ∞ symbol)** (user report 2026-09-30): only Precision Strike used it before; the other 8 permanent effects (**Charge, Doll Crafting, Doll Complete, Fox Light, True Dragon Form, Misfortune, Reasoning Time, Weakness Insight**) plus two application sites (Blue Curse, Undercover Investigation) wrote `Integer.MAX_VALUE`, so they rendered as a countdown of several hundred thousand hours rather than ∞. All of them now use `MobEffectInstance.INFINITE_DURATION`. Note the timer guard (`EffectTimerGuard`) had to be widened in the same change: it treats a duration as permanent by comparing it against a high threshold and used to accept only the `Integer.MAX_VALUE` form, so **without that edit `-1` would have been read as "already expired but still present" and the effect would have been cleared immediately** - the most hidden knock-on of this batch. Criteria: the ten effects above show ∞ in the inventory effect panel.

- **Status effect "notes" (the description text) were never visible in game** (user report 2026-09-30): the language files already carry 21 `effect.astral_dice.<id>.description` entries (Berserk, Concealment, Empower, Reasoning Time, Baize's Blessing, ...), but there was **no rendering path at all** - only the three effect-card **items** (Berserk, Unwavering, Fight Poison with Poison) read those keys for their item tooltips (`event/ModTooltipHandler`), so hovering the **status effect itself** showed nothing but "name + remaining time". Each platform now wires its own channel: the two NeoForge lines use the official `GatherEffectScreenTooltipsEvent`, while 1.20.1 (Forge has no such event) injects the tooltip list built inside vanilla `EffectRenderingInventoryScreen#renderEffects` through a Mixin. All three lines share one rule: a grey description line is appended **only when the matching language key actually exists**, so effects without a description get no blank line.

## 1.3.3

### Content & Balance

- **Fengshui Master's "Perfect Helper" now fills Recharged Energy to the maximum** (user request 2026-09-28): applying Baize's Blessing to a player wearing the Boss Sign no longer grants just **+1 stack** - it now **tops that player's Recharged Energy straight up to the cap of 5 stacks** (new `FenSignItem#fillRecharge` is the "fill" entry point, sharing the same counter). Tooltip and handbook entry updated.
- **Cult Leader's Fox Light bonus becomes a "Pursuit" extra damage instance** (user request 2026-09-28): when the player carrying Divine Descent attacks a hostile target it triggers "Pursuit", and that attack **additionally deals** (the caster's own attack-power snapshot + the current Fox Light stacks) as damage. This bonus **no longer counts towards Attack Power** - it is settled separately through its own damage type (`astral_dice:extra_damage`) after the hit lands, so it is **no longer reduced by the target's defense and no longer participates in Full Power and similar multipliers** (it used to be added to Attack Power; this also removes the chance that merely opening the card screen spent a Fox Light stack). **Consumption is unchanged**: 1 Fox Light stack is still spent only when attacking a **new** target, later attacks on the same target keep triggering Pursuit without spending another stack, and attacking a new target with 0 stacks adds nothing (2026-09-25 rule kept).
- **Detective's Investigation Phase: the old "Invisibility" is replaced by a new "Concealment" effect** (user request 2026-09-28): while it is active **mobs cannot select the player as their target** (the check now looks only at this effect, no longer at vanilla invisibility); the moment the player deals effective damage to a **mob** (melee / ranged / magic - any kind of attack counts) Concealment is **removed immediately** and the player's **dice battles then add damage equal to the target's Mark layers** (again a separate damage type, not counted as Attack Power), **until the Investigation bonus ends**. All four stage durations are **unified at 1:00** (previously 0:15 / 0:20 / 0:30 for stages I / II / III). The new effect reuses the vanilla invisibility icon; handbook and tooltip entries updated.
- **Gunsmith's "Broken" wording de-duplicated** (user request 2026-09-28): the duplicated "and it is dodged by the Gunsmith; dodging triggers an automatic counterattack that includes Weakness Insight layers" in the active and passive descriptions now reads **"it is dodged and triggers a counterattack"** (mechanics unchanged).
- **Destiny's Guidance: your combat dice roll is always 6** (user request 2026-09-28): a new ability, "your combat dice roll is always 6" (same convention as the Salaryman Sign's "next roll is 6": **with no dice equipped it is still 0**). The tooltip ability list was revised: the `1./2./3./4.` numbering becomes dashes `-`, and the new entry is inserted after the second one.
- **Unwavering text simplified** (user request 2026-09-28): the first half of the description changed from "armor +8 per stack (equal to +4 defense in dice battles)" to simply **"defense +4"** (text only - the underlying attribute modifier is unchanged).
- **Charge card wording trimmed** (user request 2026-09-28): the redundant "must be placed in the card slot before the blessing" parenthetical was removed.
- **Slime Sign: area healing removed from the active skill** (user request 2026-09-28): the whole "centred on them, apply Instant Health to players/pets/rideables within 16 blocks" clause was deleted (**description and code both removed**). The area part now only applies **Slowness (1:00)** to hostiles; the main effect (the target gains +3 Healing + Instant Health) is unchanged.
- **Big Bowl of Stew: friendly-creature healing removed, healing points raised to 2** (user request 2026-09-28): it **no longer heals friendly creatures** when the blessing ends; healing points go from **1 to 2**, and the wording now explicitly says **"you and all friendly players within 16 blocks"**.

- **Fengshui Master's "Baize's Blessing" / Cult Leader's "Divine Descent" timer now starts on any landed attack** (user request 2026-09-28): the 2:00 countdown used to require a **melee** weapon attack (see 1.3.2); it now starts on **any attack** - melee or ranged (arrows / projectiles / spells, i.e. any damage caused by the player) - as long as it **actually lands** (the damage really is applied), and the target must still be a legal Dice Blessing target. The timer still **starts only once and never resets** (later hits do not extend it).

### Bug Fixes

- **Fixed the action bar's text colouring and missing text (player report, 2026-09-29)**:
  1. **Missing text** - the two success messages of the Secret Detective Sign's "Undercover Operation" and the Astrologer Sign's
  "Weak Mark" referenced language keys (`msg.astral_dice.bonnie_undercover_applied` / `msg.astral_dice.haiqing_weak_mark_applied`)
  that were **missing on all three version lines**, so confirming a target showed a raw key instead of a sentence. Both keys are now
  supplied in Chinese, English and Japanese, worded like their sibling messages.
  2. **Broken colouring** - 11 action bar messages carried their own `§e…§7` colour codes while the sender coloured the whole line
  with `withStyle(YELLOW)`, so `§e` was a no-op on a yellow base and the trailing `§7` reset the second half back to grey - a visible
  **"yellow front half, grey back half"** seam (Hanna / Zhao / Sherry / Teru / Mamushi / Mouse Rescue and others). All embedded colour
  codes were removed, following the established rule that **a message carries no `§` codes and the whole line takes its colour from
  the outer style**.
  3. **Inconsistent palette** - following the standing ruling that **refusal / blocking messages must be red**, 11 such messages that
  were still yellow are now **red** (the three Komachi "not cast" notices, Nardis temporary-card cap / not enough free slots, Parunan
  nothing to exchange, Sherry blocked ground / no target, Hanna ender pearl blocked, Teru descent already in effect, Mamushi forced
  cooldown). "Current Core" changed from **AQUA** to red when charging is insufficient and yellow when the cooldown is finished; the
  Mamushi forced-cooldown colour also differed per line (cyan on 1.21.1 / 26.1.2, white on 1.20.1) and is now red everywhere.
  4. **Two parallel channels merged** - airbag trigger, wallet deposit/withdraw feedback, the card inventory's "you need a die equipped"
  and the client-side "out of plays this round" were drawn through the **vanilla overlay** (white, at `guiHeight-68`, vanilla timing)
  while roughly 60 other messages went through this mod's own action bar (styled, `guiHeight-58`, configurable duration) - the same piece
  of UI rendered by two different systems with different colours and positions. All four are now routed through the mod's action bar
  channel and coloured (yellow for the airbag / wallet, red for "need a die equipped" / "out of plays").

- **Four "on being hit" effects used to trigger on environmental damage and self-inflicted damage; they now require a hostile attack** (player report, 2026-09-29 - full audit, fixed together):
  All four keyed off "the player took **any** damage", so fall / cactus / fire / drowning / starvation and other
  **environmental damage**, plus this mod's own "Misfortune Card" self-inflicted true damage (its damage source has **no entity**
  and counts as nobody's attack) and any self-damage, all triggered them - the player could farm rewards without ever meeting an enemy
  (Star Coins have no cap, so it was farmable):
  1. **Buffer Shield** (healing-school chip): +2 healing / +3 Star Coins on being hit;
  2. the **Mouse Shield** counter: *any* creature's attack consumed its single counter charge - including a teammate player's,
   a tamed pet's or an unangered neutral mob's - and the counter was then dealt back to the ally;
  3. the **Slime Sign**'s "Cell Division": +1 healing layer and -10s active-skill cooldown on being hit;
  4. the **Vampire Sign**'s "Drain" (the taking-damage clause): heals half of the damage taken.
  All four now require **a hostile attack**, on three conditions that must all hold: there is an **actual attacker**
  (ruling out environmental damage and entity-less true damage), the attacker is not the player, and the attacker is a
  **hostile target** for that player (hostile mobs, neutral mobs except tamed pets, angerable tameable animals, and
  "non-teammate players who have actively attacked you"). The descriptions of 2/3/4 and their handbook entries were updated to match
  (2: "consumed when the wearer is attacked"; 3: from "on taking damage" to "when attacked by a hostile target";
  4: from "on taking damage" to "when attacked by a hostile target").
  NOTE: the **Hanna Sign**'s "Witch Float" is **not** part of this - its text already says "*any* melee attack against you is dodged",
  and it was confirmed to be an intended **feature**, left unchanged.

### Project

- **Pack deploy targets corrected on this machine (2026-09-29)**: the `pushToGame` task of the 1.20.1 and 26.1.2 lines pointed at pack directories that **no longer exist on disk** (`1.20.1 模组测试` / `26.1.2 模组测试` - the packs had been renamed to carry a platform suffix), so both tasks had been printing `pushToGame: pack dir not found, skipped` and **silently deploying nothing** - the jars sitting in the packs were frozen at the last moment the paths still existed. They now point at the real directories `1.20.1-Forge 模组测试` / `26.1.2-NeoForge 模组测试`. This is a **build-script-only** change: no version bump, no artifact change, nothing player-visible. The lesson is recorded in `AGENTS.md`: `packModsDir` must **never** be inferred from a naming convention - after a machine swap or a pack rename, list `D:/.minecraft/versions/` and confirm a `pushToGame: pushed … -> <target>` line in the build log **for every line**, because `BUILD SUCCESSFUL` on its own hides a silent skip.

## 1.3.2+fabric_1.20.1

> **First release of the Fabric 1.20.1 port line** (2026-09-29). Content is **feature-equivalent** to the
> contemporary releases of the three production lines (NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2);
> only the mod loader differs (the version number carries the `+fabric_1.20.1` suffix).
> ⚠️ This is a **port / test line**: on GitHub it ships as a **pre-release** and never enters Latest.

### Content & Balance

#### Items, Chips & Trading

- **(platform difference) The bounty reward-pool integration is no longer offered**: Bountiful has no Fabric build
  for 1.20.1, so this line ships neither bounty decrees nor reward-pool data, and the matching handbook entry is gone.
- **(platform difference) The Iron's Spells 'n Spellbooks integration is no longer offered**: that mod has no Fabric
  build for 1.20.1, so the corresponding Fate's Guide note no longer appears; ranged / magic damage detection still
  covers vanilla and the remaining supported spell mods.

#### State, Persistence & Sync

- **(platform difference) Trinkets replaces the accessory slots**: how accessories are equipped, their slot icons and
  their screen position differ from the Forge build; the datapack slot definitions change with the platform.
- **(platform difference) Player save data uses a different format**: this line stores its persistent data through
  Fabric API's data attachment mechanism, so **saves are not interchangeable with the Forge / NeoForge builds**
  (cross-loader save migration is unsupported).

### Bug Fixes

- **A batch of mechanisms that had not been wired up during the port is now fully connected**: the first-loot-chest gift,
  the immunity window on ender pearl impact, the warp engine's charge gain when crossing dimensions, temporary cards
  refusing to be dropped, the Overflow accumulation of the Guardian's Blessing, the doubled saturation from Fate's Guide
  while eating, and the item models and crafting recipes of every item.
- **The two "specific potion" recipes match exactly again**: Adrenaline (Low) requires a Potion of Regeneration and the
  Friendship Badge requires a Potion of Healing; both previously accepted *any* potion (plain water bottles, Awkward
  Potions and so on). They now match the intended potion exactly, in line with all three production lines.
- **Fixed the "Monster Brick" card recipe being impossible to craft**: it required an ingredient from the `#c:bricks` tag,
  which nothing provided on 1.20.1, so the condition could never be satisfied (no error in-game — it simply never worked).
  The mod now supplies that tag itself; both Brick and Nether Brick work.

### Requirements

- Fabric Loader 0.19.x + Fabric API (1.20.1 line, 0.92.12)
- Trinkets 3.7.2 — accessory slots, required
- Puzzles Lib 8.1.33 + Forge Config API Port 8.0.3 — event bridge, required
- Optional: Accessories 1.0.0-beta.48 (used first when installed; both channels work when it coexists with Trinkets)
## 1.3.2-hotfix

> **1.20.1 line only** hotfix (`1.3.2-hotfix+forge_1.20.1`); the 1.21.1 and 26.1.2 lines keep their version numbers and artifacts **unchanged**.
> It ships under tag `1.3.2` (CI refreshes the same Release) and does not affect the rest of the published 1.3.2 content.

### Bug Fixes

- **Fixed 1.20.1 modpacks refusing to start with "mixinbooster is missing" even though Mixin Booster is installed correctly** (player report, 2026-09-29 → reproduced and root-caused on a real instance):
  The fault was not on the player's side. When a pack ships **Sinytra Connector** (common in Better MC / BMC4), Connector's own bundled Mixin runtime takes over and
  **Mixin Booster deliberately steps aside** (live log: `[mixin-booster/]: Disabling Mixin Booster in favor of Connector` — the decision lives inside Booster's own
  `MixinTransformationService`), so the `mixinbooster` mod entry is **never registered at all**. The 1.20.1 build previously declared it as a hard FML dependency, so FML
  hard-refused during dependency sorting with "Missing or unsupported mandatory dependencies: `mixinbooster` … Actual version '[MISSING]'" — **the player could not launch even with the prerequisite installed.**
  It is now a "**pick either Mixin runtime**" gate: `mixinbooster` is **no longer mandatory** (the `[0.1.3,)` lower bound is kept, so an outdated Booster still errors),
  and a new runtime gate decides in common setup — **Mixin Booster when present, otherwise Sinytra Connector's Mixin runtime, and only when neither exists does the mod refuse to start**
  with an on-screen explanation (keeping the "never fail silently" promise: a missing runtime means 18 mixins silently go dead, which is worse than refusing to launch).
  ⚠️ Consequence: **1.20.1 no longer requires Mixin Booster to be installed** — players on packs that already bundle Sinytra Connector need no extra prerequisite at all.

## 1.3.2

### New Content

#### Loot & World

- **New "first adventure gift": the first loot chest a player opens in a save is guaranteed to contain 1 die**
  (user request 2026-09-27): when a player enters a new world and opens **their first loot chest**, that chest is
  **guaranteed** to hold **1 die (`astral_dice:dice`)** - placed into a **random empty slot** or, if the chest is already
  full of loot (common on heavily modded packs), it **forcibly replaces a random slot** so the die always lands in your
  hands. Each player gets this **once per save**: the flag lives in the player's saved data, so **a new save counts
  again** while **respawning or changing dimension does not re-grant it**. Only "loot chests" qualify (containers whose
  loot table sits under `chests/` - chests, trapped chests, barrels, shulker boxes, hoppers and minecart chests; the
  jungle temple dispenser is excluded), and chests you place yourself never trigger it.

- **Custom sound effects**: added `skill_use` (active skills taking effect, including entering the target selector), `glass_dice_broken` (dying while wearing the glass dice) and `megas_blast` (Orbital Bombardment impact, played at the hit position); the effect-card use sound is now a single `effect_card_use` for every effect card except Berserk / King's Power / Immovable, and the Living Page / Misfortune Card hit sounds were replaced with the new `hit_normal` / `hit_bighit` samples (split at 8 damage, played at the hit position).

- **Megas Sign (Legendary)**: active **"Orbital Bombardment"** — designate one hostile target, then **take cards in the order "hotbar → offhand → inventory"** (**stopping as soon as the estimated base total damage reaches the per-cast cap; leftover cards are kept**) and call down an orbital bombardment on that target and a 12-block area around it. Every 2 cards taken adds 1 bombardment (up to 10); each bombardment hits 1 random monster in the area for 2 base damage, plus extra damage equal to the total cost of the battle cards taken. Passive **"Resupply"**: whenever there are fewer than 6 cards in the inventory, gain 1 random card every 1:00. Taking 6 or more cards in a single cast triggers **"Precision Strike"**, which permanently raises the orbital bombardment damage that target takes by +1 per stack, until it dies (**this bonus damage is independent of the 80-per-hit / 800-per-cast caps**).


### Content & Balance

#### Cards

- **Combat / effect card tiers retuned** (user decision 2026-09-28): **Attack - Medium / Large / Extra Large** and **Defense - Medium / Large / Extra Large** are now all **blue (Rare)** (previously white / blue / purple on both sides); **Berserk**, **Fight Poison with Poison** and **You Have, I Have** drop from **purple (Epic) to blue (Rare)**; **King's Power** drops from **gold (Legendary) to purple (Epic)**. The `rarity` fields of these 10 entries in the bounty reward pool `astral_rews` were updated to match (`RARE` / `EPIC`), and `scripts/verify/verify_bountiful_pools.py` reports **ALL OK** on all three lines (set equality, cross-line md5 and the value-balance formula all pass). ⚠️ Their `unitWorth` (bounty payout) was **left unchanged** this round: under the AGENTS "same-tier value band" convention those 9 down-tiered cards now fall outside their band - a **convention-level deviation, not a gate failure** (the gate does not check tier vs. worth); whether to re-map them is pending a decision.

#### Chips & Resources

- **Blank Chip now has a slightly higher loot chance** (user request 2026-09-27): the Blank Chip is still a
  **guaranteed 100%** drop from **buried treasure**, and it now additionally has a **3%** chance in every other loot
  chest (those whose loot table sits under `chests/`) - previously **no chest** other than buried treasure could drop
  one at all.

- **Glass Dice added to loot chests** (user request 2026-09-27): the Glass Dice (`astral_dice:glass_dice`,
  the T1 golden tier) can now be found in loot chests - **2%** in ordinary chests and **5%** in **end city**
  treasure, 1 per roll. Previously loot chests dropped **no dice at all** (dice came only from crafting and
  from the bounty reward pool). It does not interact with the "first adventure gift": the first chest still grants
  1 extra base die on top, and the Glass Dice is rolled independently, so both can appear in the same chest.

- **Megas Sign "Orbital Bombardment"**: the battle-card cost bonus is now **1 damage per 1 cost** (was 2 damage per 1 cost), and the target-selector radius is **32** blocks (was 16); a single bombardment now deals at most **80** damage and a single cast deals at most **800** damage in total.

- **Megas Sign "Orbital Bombardment" now takes cards only up to the damage cap** (user request 2026-09-28): casting the active skill no longer **burns every card in the inventory**. Cards are taken one by one in the order **hotbar → offhand → inventory**, and as soon as the **base** total damage reaches the **800**-per-cast cap the skill **stops taking cards and leaves the rest untouched** (previously they were burned just to reach the cap); if every card is taken and the cap is still not reached (e.g. nothing but 0-cost cards), all of them are consumed as before. Bombardment count and damage are computed only from the cards **actually taken**, and so is the "Precision Strike" trigger (actually taken ≥ 6). The tooltip and handbook entry were rewritten to the shorter player-facing wording ("consume cards from your inventory ... no further cards are consumed once the cap is reached").

- **"Precision Strike" is now truly infinite and its bonus damage is computed separately** (user request 2026-09-28): its duration changed from `Integer.MAX_VALUE` to the vanilla infinite duration (`INFINITE_DURATION`), so it really lasts **until the target dies**; and its **+1 per stack bonus no longer consumes** the 80-per-hit / 800-per-cast budget — those two caps now **only constrain the base part** (and the budget is only charged for the base part), while the Precision Strike bonus is **added on top**. Deliberate side effect: once the base budget is exhausted, further bombardments still deal the pure Precision Strike bonus (a single-digit amount, so the magnitude is small). The effect's standalone description line (`effect.astral_dice.precision_strike.description`) was removed to avoid duplicating the tooltip.

- **Flashlight Chip: Starlight now comes from kills** (user request 2026-09-28): the Starlight trigger changed from "attacking a single hostile target (once per target)" to "**killing** a hostile target with at least **20** max health", granting **+1** Starlight each time; the check is the same as the Cursed Sword's (comparing the target's **max health**). Because a kill is inherently one-off, the old UUID bookkeeping and its hidden "no grants after 256 tracked targets" cutoff are gone. The **"every 4 Starlight grants +1 Attack Damage"** bonus is **unchanged**.

- **Star Coin Hammer (Starlight chip)**: the trigger threshold is now **holding at least 32 Star Coins** (was "more than 20"), each Dice Blessing consumes **18** Star Coins (was 6), and the Attack Damage bonus is **capped at 100** (still 30% of the Star Coins held; nothing accrues beyond the cap).

- **Oasis Queen's Sign (Rare) "Queen's Privilege" slot requirement reverted to 3**: casting the active skill now requires **3** free main-inventory slots (was 2), matching the fixed 2 battle + 1 effect cards granted per cast; with fewer slots the cast is refused at no cost (no cooldown, no effect). The message now reads "3 free slots needed".

- **Fengshui Master's "Baize's Blessing" and Cult Leader's "Divine Descent" timers are no longer tied to Dice Blessing** (user request 2026-09-27): both effects used to run "until the recipient's next Dice Blessing ends", which made their duration drift with the Dice Blessing cycle and could end the effect the instant a Dice Blessing fired. Both now use a **fixed 2:00** duration, and the timer **starts only once the affected player first lands a qualifying melee attack** - the effect itself is applied **immediately** (it takes effect at once), but the 2:00 countdown does **not** begin until that first melee hit. The qualifying attack is a **melee weapon attack** (sword / axe / mace / trident) against a target that is a player, a hostile mob or a boss - the same gate Dice Blessing uses, so ranged kills do not start the clock. The timer **starts once and never resets** (later hits do not refresh it). When the countdown reaches 0 the effect is removed, together with everything it granted, exactly as before (Baize's Blessing removes the converted attack power; Divine Descent removes the caster's attack / defense bonus). The effect and its timer are separate states, and the "granted immediately, clock not yet running" intermediate state is shown as a **permanent-looking icon** by design.

- **The "hostile target" rule gains one more class: tameable-but-untamed mobs that can be angered** (user request 2026-09-27): the rule was "hostile mobs ∪ neutral mobs (pets excluded)", excluding only **tamed** pets via `TamableAnimal` - but **untamed** llamas / trader llamas are tameable yet are neutral mobs that retaliate once provoked, so **neither tamed nor angered, the target selector could not pick them**, which contradicts the intuition that "anything that can be angered should count as hostile". A class is now added by **capability**: **any mob that can be angered** (`getTarget() != null || getLastHurtByMob() != null`) **and is not already tamed** counts as a hostile target. ⚠️ Measured impact: the newly covered mobs are **llamas / trader llamas** (the only vanilla non-pet mobs that are both tameable and angerable). The criterion is implemented once in the **prerequisite library StarEngine Lib** (`1.0.5`) - its single entry point - so every effect that depends on it (Dice Blessing, spell-damage bonuses, the target selector's selectability checks, railgun lightning target selection, …) follows suit.

- **The Cutter / Flashlight chips' HUD icons now follow the Dice Blessing** (user request 2026-09-27): these three chips' bonuses **already only resolve during a Dice Blessing**, but their HUD status icons did not follow it - **Cutter Chip / Cutter Blade Chip** kept the icon shown for as long as they were equipped with health >= 60% (even when no bonus could possibly apply), and **Flashlight Chip** had **no icon at all**. All three are now uniform: **hidden whenever there is no Dice Blessing**:
  - **Cutter Chip (`cutter_ready`) / Cutter Blade Chip (`cutter_blade_ready`)**: shown only when the corresponding chip is equipped **and** health >= 60% (or the player is under the Sip `papara_bite`) **and** a Dice Blessing is active; hidden otherwise.
  - **Flashlight Chip (`flashlight_ready`, new icon this round)**: shown only when the chip is equipped **and** a Dice Blessing is active **and** Starlight has reached 4 (every 4 Starlight gives +1 extra damage; below 4 there is **no bonus and no icon**).
  - The icons reuse each chip's own texture, so no new art assets were added.


### Bug Fixes

- **The Cutter chips' base +2 / +4 was mistakenly counted as Attack Damage and is now back to Attack Power**: when the "Starlight / Star Coin / healing point" bonuses were moved to the separate extra-damage channel on 2026-09-25, the Cutter's **base +2 / +4** was moved along with them - so those 2 / 4 points no longer counted as attack power, making "attack power snapshot" skills (the Teru Sign's Fox Light attack base) under-count them. The two parts are now strictly separated: **base +2 / +4 = Attack Power** (attack-power modifier) and **only the current healing points = Attack Damage** (extra-damage channel) - they are **different damage types** that affect different skills, so they must be resolved separately (wearing both cutter chips stacks the attack power and the healing points independently). Chip tooltips, handbook entries and all three languages have been updated.

- **The Mechanic sign's "Precision Strike" now shows a visible effect FX**: the effect was previously applied to monsters without **particle display** enabled, making it **entirely invisible** in the world - you could not tell whether an orbital bombardment had triggered Precision Strike or how many stacks a target had already accumulated, so it looked as if the effect did not exist (or vanished once the bombardment ended). Hit targets now continuously emit that effect's particles, making higher stacks easier to identify. The effect's duration and its "permanently retained until the target dies" behaviour are unchanged (the effect was in fact always retained correctly; it simply had no visual indicator at all).

- **Unequipping the Oasis Queen sign now clears "Queen's Privilege" and the temporary cards along with it**: previously unequipping the sign only removed the armor granted by its passive, so the **"Queen's Privilege" effect (the HUD timer) and every temporary card stayed on you** for up to the effect's full 3:00 duration - inconsistent with the "clean up on unequip" convention every other sign follows. Unequipping the sign now **removes the "Queen's Privilege" effect** and **purges all temporary cards** (inventory, offhand, those equipped into the dice, and any on an open card-panel or the cursor) at the same instant, matching exactly how natural expiry, external removal and player death already clean up.

- **Loot chests were rolling this mod's items twice; the rates are back to their stated values**: every vanilla loot chest rolls both the vanilla table and this mod's added "star plate" table, and the four pools (star coin / blank chip / star plate / glass dice) had been injected into **both** of them, pushing them up across the board (star coin 5% → 9.75%, blank chip 3% → 5.91%, glass dice 2% → 3.96% - about double their stated values - and star plate 5.95% → 6.89%). The added table is no longer injected a second time, so every pool is back to its stated chance: **star coin 5%, blank chip 3%, glass dice 2%, star plate 5.95%** (star plate = 5% from the added table + 1% from the main table); **End City** is star coin 9% / star plate 9.75% / glass dice 5%, and **Buried Treasure** still guarantees the blank chip at 100%).


### Installation Requirements

- ✅ **The StarEngine Lib prerequisite is still bundled with this mod - no separate install needed**: the artifact
  ships a copy of `starengine_lib` (embedded under `META-INF/jarjar/`) that the loader loads automatically at startup.
- ⚠️ **As of this version the bundled library moves from `1.0.4` to `1.0.5`**: the compatible range is now
  **`[1.0.5,2.0)`** (the same range declared in `mods.toml`). This version's looser "hostile target" rule lives in
  that library, so **the library and the mod must be updated together**.
- ⚠️ **Do not keep a standalone `starengine_lib-*.jar` next to it**: when the loader de-duplicates by modId it
  **prefers the copy in `mods` and discards the embedded one** ⇒ if that copy is **older** (`1.0.4` or earlier) it
  shadows the library bundled with this mod (visible as a prerequisite version mismatch, or a hostile-target rule
  that is still the old one). **Since 1.3.1 there is no need to install it separately**; only 1.3.0 and earlier did.
- Library source repository: <https://github.com/merlin-kitsune/starengine_lib>.

## 1.3.1

### New Content

#### Sound Effects

- **8 custom sound effects added** (assets supplied by the user, 2026-09-24): depositing into the Star Coin wallet,
  withdrawing **Star Coins**, withdrawing **Star Coin Bags**, the **Living Page** hitting a target (damage
  **below 8**), the Living Page hitting a target (damage **8 or more**), using **Berserk / King Power / Unwavering**,
  using an effect card on **another player or target**, and using an effect card on **yourself**. All assets ship as
  mono Ogg Vorbis (`assets/astral_dice/sounds/`: 8 ogg files, plus a same-named `sounds.json` declaration and a
  `SoundEvent` registration whose id matches the file name). Deposit / withdraw are private UI feedback and are sent
  **only to the player who clicked**; the rest play in the world and are **audible to nearby players**. The Living
  Page entry is split by **the full damage of the hit** (the same value as the damage number shown).
  Per a 2026-09-25 user ruling the **Star Coin Bag** withdraw sound was too loud, so its volume is
  **reduced by 40%** - tuned via the vanilla `sounds.json` `volume` field (`coin_bag_withdraw` = `0.6`;
  defaults to 1.0 and must be > 0), which `AbstractSoundInstance#getVolume()` multiplies straight into the
  playback gain that `SoundEngine#play` reads.

### Content & Balance

#### Text & Display

- **Temporary cards now have a tooltip hint line** (user ruling 2026-09-24: "temporary cards lack a tooltip hint"): both card root classes (battle and effect) now show a yellow line at the very top of the tooltip - "Temporary card: cannot be dropped or transferred; destroyed if put into another container; disappears when Queen's Privilege ends" (new lang key `tooltip.astral_dice.temporary_card`, three lines x zh/en/ja, key count 811 -> **812**). The line deliberately shows **no remaining time**: the client only syncs its own effect instances (other entities' effects are not synced), so showing a time would be wrong when looking at a card inside someone else's container.

- **The card cost line now uses a new symbol and a localised label** (user ruling 2026-09-24): the cost line at
  the top of a battle card's tooltip used to be hard-coded `Cost: ⨀⨀⨀` ("Cost" was never localised, and the
  symbol was the mathematical N-ary operator `⨀` U+2A00, whose glyph is questionable in some fonts). It is now
  a **localised label plus repeated "◆"** (one per point of cost): "费用：◆◆◆" in Chinese, "Cost: ◆◆◆" in
  English and "コスト：◆◆◆" in Japanese, through the new lang key `tooltip.astral_dice.card_cost` (three lines
  x zh/en/ja). The whole line is still yellow and its position is unchanged.

- **Five signs' active-skill tooltips now share one opening phrasing** (user ruling 2026-09-25: "the
  descriptions are far too long and convoluted"): the Astrologer / Secret Detective / Gunsmith used to open
  with "Activating enters target-selection mode (hostile mobs or non-teammate players within 16 blocks,
  30 s to choose). Confirming applies X"; this is now compressed to "**Choose a hostile target and apply X to
  it**" (same shape as the Cult Leader sign's "Choose a player and apply Descent to them"). The Slime and
  Puppeteer signs used to open with "Pick any player (or press Right Click to use it on yourself): ..." and now
  use the same scheme, "**Choose a friendly player or yourself and apply / grant X to them**", with the
  right-click hint dropped (once the selection session starts, the action bar already says "or press Right
  Click to use it on yourself", so nothing is lost in game). The effect description that follows is kept
  verbatim in all five. The Secret Detective's trailing "cancelling or timing out spends no cooldown" was
  dropped because the selection session it referred to is no longer mentioned; the Gunsmith's "cancelling,
  timing out, or ..." lost its referent the same way and was trimmed to "a target that already has Broken
  consumes no cooldown"; and the Puppeteer's "gains 1 random card and the Mouse Shield" duplicated the new
  opening's "grant them the Mouse Shield", so it was de-duplicated to "gains 1 random card". The five Patchouli
  handbook "Active" entries were brought in line too (the "selection session lasts 30 s; cancelling or timing
  out spends no cooldown" sentence is gone), and the leftover Markdown bold `**normal hostile**` in the
  Gunsmith handbook entry was removed (lang values are plain text, so the asterisks were shown to players).
  Covers three lines x zh/en/ja (10 keys x 9 lang files = 90 lines); the key set and the
  placeholder/newline/colour-code structure are unchanged.

#### Damage & Resolution

- **The Obsidian Die's damage reduction changed from "-70% fire damage" to "-50% explosion damage"**
  (user ruling 2026-09-25): it previously reduced fire damage (vanilla `is_fire` tag) by 70%; it now reduces
  **explosion damage** (vanilla `is_explosion` tag - TNT / creepers / end crystals / fireball explosions etc.) by
  **50%**, checked in `ObsidianDiceItem.isExplosionDamage` (all three lines). The tooltip and handbook wording changed
  from "fire" to "explosion" (`tooltip.astral_dice.obsidian_dice_fire` -> `obsidian_dice_explosion`, three lines x three languages).

- **The Whetstone's "keep 1 HP" guard now has a 1:00 cooldown, and the saving priority "Airbag > Whetstone"
  is now explicit** (user ruling 2026-09-24): the Whetstone's "while health is above 1, a single hit can at
  most reduce your health to 1" had **no cooldown**, while its trigger condition (the hit would kill you)
  completely overlaps the Airbag's "fatal damage" - so wearing the Whetstone made you nearly unkillable by
  any single hit, flattening the Airbag's advantage (6 charge plus a 1:00 cooldown). It now **consumes one
  cooldown (1:00) per save**: the cooldown is only written when the cap **actually reduced the damage**, and
  while it is running the guard does not apply (the low-health -2 reduction and the +4 Attack Power are
  unaffected). Both the check and the write are server-side, using the new player attachment
  `whetstone_guard_cooldown_end` (not `.sync()`ed). The saving priority is now an explicit contract:
  **Airbag > Whetstone** - a fatal hit goes to the Airbag first (consuming charge, fully negating it), and
  only when the Airbag is **unavailable** (not equipped / on cooldown / not enough charge) does the Whetstone
  step in; once the Airbag takes over this resolution returns immediately, so the Whetstone does not even
  contribute its -2 reduction. With both equipped the Airbag is always first.
  Text updated accordingly: the Airbag tooltip and handbook entry now list the Whetstone in their
  "takes priority over ..." line, and the Whetstone tooltip and handbook entry state the cooldown
  (all three lines x zh/en/ja).

- **The "Starlight / Star Coin / healing point" bonuses are now a separate damage instance (new type `astral_dice:extra_damage`)**: the
  Flashlight (every 4 Starlight +1), the Star Coin Hammer (30% of held coins) and the Cutter (**healing points only**) used to be
  folded into **Attack Power** - so they were scaled by "attack power snapshot" effects (the Teru Sign's Fox Light attack base).
  They are now resolved as **a separate damage instance on hit** and no longer count as attack power.
  Like true damage / skill damage, the type **ignores armour and bypasses the hurt-invulnerability window**.
  ⚠️ **Cutter exception (corrected 2026-09-28)**: for the Cutter, **only the "healing points" part** belongs to this move; its
  **base +2 / +4 has been moved back to Attack Power** - the two parts are different damage types and must be kept strictly
  separate (the base part is read by "attack power snapshot" skills); folding the base +2 / +4 into extra damage was an over-migration. 


- **The "hostile target" criterion is rewritten to "hostile mobs ∪ neutral mobs (pets excluded)"** (user ruling 2026-09-24): previously a neutral mob had to be **angered** (`NeutralMob#isAngry()`) to count as a hostile target — so an unangered wolf, iron golem, polar bear or bee simply "was not hostile" until you let it hit you first. It now reads **every neutral mob counts, only tamed pets are excluded** (`TamableAnimal`, i.e. wolf / cat / parrot). ⚠️ Measured impact: the only vanilla mob that is both a neutral mob and tameable is the **wolf**, so this entry is effectively "**an untamed wolf now counts as a hostile target, a tamed one does not**". The criterion is implemented once in the **prerequisite library** `starengine_lib` `1.0.3` (the single entry point `combat/HostileTargets`), so every effect that depends on it (Dice Blessing, spell-damage bonuses, the target selector's selectability checks, railgun lightning target selection, …) follows suit.
- **The Piercing Gun drops its "a damage effect card has been used" prerequisite** (user ruling 2026-09-24, "make it consistent with the Ninja Star"): it used to additionally require an active damage effect card (one of Monster Laser / Monster Brick / Orbital Strike / Directional Blast, or the hit itself being the Living Page's spell damage), which meant **plain arrows, thrown projectiles and linked-mod spells** never received the bonus. Now simply wearing the Piercing Gun and dealing ranged/magic damage to a target is enough. ⚠️ It is now **fully identical to the Ninja Star** — it performs **no target-scope test at all** (user ruling 2026-09-24, "its target criterion should match the Ninja Star, including neutral targets"): the old implementation additionally required "the target must be a hostile target", a criterion **narrower** than the spell-damage chain's `isBlessingTarget` gate, so **non-teammate players who had never attacked you** and **neutral mobs that are not `NeutralMob` (goats / llamas / foxes etc.)** received the Ninja Star bonus but not the Piercing Gun one. The target scope is now governed solely by that gate. The tooltip and handbook entry had the "hostile" qualifier removed to match.

- **The four damage effect cards and the Electric Glove now start their text with "ranged/magic damage"** (user ruling 2026-09-24): they used to read "**all ranged/magic damage to hostiles** +N", while the implementation only requires the effect to be active and performs **no target test at all** - the text was narrower than the code. They now read "Ranged/magic damage ..." (and the area descriptions of Directional Blast / Electric Glove changed "other hostiles" to "other targets"). Tooltip and handbook entries updated to match.
- **Star Coin Hammer consumes 3 -> 6 Star Coins per Dice Blessing** (user ruling 2026-09-24).
- **The Target chip no longer marks "the very target you are attacking"** (user ruling 2026-09-24): it now picks the nearest hostile target **other than the one being attacked** - otherwise the mark always landed on whatever you were already hitting, defeating the point of setting up a second target. Tooltip and handbook updated.
- **Magic Quiver: tracking now counts damage effect cards only, and its text was rewritten** (user ruling 2026-09-24, second revision): (1) tracking counts **only damage effect cards** (Monster Laser / Monster Brick / Orbital Strike / Directional Blast / Living Page, see `BaseEffectCardItem.isDamageEffectCard`) - non-damage cards no longer count; (2) the first revision's "hitting with a Living Page always triggers" exception is **removed** - the Living Page itself is part of that set, but you still need to have used one damage effect card first; (3) triggering requires dealing **ranged or spell damage to an already-marked target**; (4) the text was rewritten from the player's own wording (tooltip and guide synced).
- **Smart Watch: the card top-up threshold drops from 10 to 6** (user ruling 2026-09-24).

#### Signs & State

- **Temporary cards now self-destruct when a third-party container (AE2 storage, Create item hatches, ...) takes them - they can no longer be "banked" for later** (reported 2026-09-24: "temporary cards cannot be kept out of mod containers, so they never disappear"):
  The short version: this kind of insertion **cannot be blocked generically** - measured: NeoForge's own `ItemStackHandler#insertItem` **only** asks `isItemValid` (true by default) and **not** the stack-level item hook `ItemStack#canFitInsideContainerItems` (only `ComponentItemHandler` asks it), while AE2's storage bus writes its own storage implementation and Create's vaults / hatches go through `IItemHandler#insertItem`. So both slot guards and the stack-level hook are blind to them. The answer is therefore **self-destruct when we cannot block**:
  - New data component `temporary_card_expires` (long, absolute `gameTime`, **persistent only, never synced**): written as "now + 3:00" when the cards are granted, so a card carries its own deadline - the only information that can be judged without knowing its owner;
  - New self-destruct sweep (every 20 ticks, `TemporaryCardUtil#purgeOutOfPlace`): (1) inside **whatever container menu is open**, a temporary card sitting in a slot that is not "the player's own inventory / offhand / hand / this mod's card panel" is **destroyed at once**, while cards in legal slots are judged by their deadline; (2) **dropped items** within 16 blocks of the player are `discard`ed outright;
  - **Three alignment points** (`realignExpiry`, rewriting the deadline from the effect instance's remaining time as the single source of truth): granting, **re-casting** (the ruling "each cast resets the validity to 3:00" applies to already-existing cards too) and **player login** (cancelling the wall-clock drift caused by "effect duration freezes while offline, but absolute time keeps running").
  Note the explicit boundary: the **inside** of third-party storage (storage cells inside an AE2 network, vaults nobody opened) is not actively purged - we can neither see it nor should we dig through another mod's storage. It may therefore occupy one of their slots, but **any retrieval** (into the inventory, a foreign slot, or the ground) is destroyed by the next sweep, so "never disappears" no longer holds. Cards from older saves without a deadline are treated as "unlimited" (we do not invent a past timestamp for them, which would wipe them on login) and still obey the three existing rules: death / effect end / illegal location.

- **Game Master Sign's Mouse Shield: a single hit bigger than its yellow hearts no longer reaches your red hearts** (user ruling
  2026-09-24): the shield still gives **5 yellow hearts (10 absorption)** and still vanishes once they are used up, but a hit larger than
  the yellow hearts previously only lost the part the shield could cover - **the excess went straight to your red hearts** (5 yellow
  hearts could not stop 190 of a 200-damage hit). Now, **as long as any yellow hearts remain the whole hit is absorbed**: the excess is
  discarded, only the remaining yellow hearts are consumed, and the shield vanishes as before once they run out.
  As a knock-on guarantee, **survival chips** (Airbag / Whetstone / Detective damage reduction) no longer waste a charge on such a
  fully-absorbed hit.

- **Detective / Puppeteer sign recipe changes** (ruled 2026-09-25): the Detective Sign's dice changed from **diamond dice**
  to **amethyst dice** (grid `PBP/AEA/IDI` unchanged), and the Puppeteer Sign's two **string** positions became
  **golden star plates** while its dice changed from **golden dice** to **amethyst dice** (grid `SQS/LEL/TDT` -> `GQG/LEL/TDT`).
  The two recipes used to sit in the "diamond dice + golden star plate" and "golden dice (no star plate)" tiers and now have
  **no tier-mates** (they are the first recipes in this repo to use amethyst dice). Sign rarity was later adjusted again - both
  the Sherry Sign and the Hanna Sign became **Bizarre** (see the "Bizarre" entry above; the Game Master was mistakenly made
  Bizarre and is **Epic again**; the "Detective / Puppeteer" wording here was also a naming slip), and the Patchouli handbook
  recipe lines were updated to match.

#### Chips & Resources

- **The bounty reward pool now accepts the Legendary tier and excludes Pinnacle and Bizarre** (ruled 2026-09-25:
  "add legendary items, exclude pinnacle and bizarre"): `astral_objs` gains three legendary dice
  (`netherite_dice` / `crimson_dice` / `ender_dice`, worth 24000) and `astral_rews` gains three legendary dice (12000)
  plus 7 legendary signs and 18 legendary chips (10000 each), i.e. **`objs` 13->16, `rews` 95->123**. The
  "excluded tiers" set narrows from three tiers (Legendary + Pinnacle + Bizarre) to **two (Pinnacle + Bizarre)** -
  neither of those has a data-layer rarity value, so an entry in a pool would simply fail. The legendary value band is new
  in this batch (dice 24000/12000, chips and signs 10000) and the balance formula becomes
  `legendary dice (objs) 24000 >= legendary dice (rews) 24000 x 0.9 = 21600` (OK).
  A three-line inconsistency was fixed along the way: 26.1.2's `astral_rews.json` still contained two **exclusive cards**
  (which must never be obtainable outside their banner, per an earlier ruling) and was missing four non-exclusive entries the
  other two lines already had - all three pool files plus the decree are now **byte-identical across lines**. Exclusive cards
  (`is_exclusive.json`, currently 6) still never enter any pool.


- **The rarity system is now "five own tiers + vanilla Common"** (ruled 2026-09-25): the old "borrowing" of vanilla
  `COMMON`/`UNCOMMON`/`RARE`/`EPIC` is gone - five own tiers are now **extended into the vanilla `Rarity` enum**:
  **Rare (aqua) / Epic (pink-purple) / Legendary (gold) / Pinnacle (bright red) / Bizarre (rainbow)**, with plain items still on
  (second correction the same day: **Rare / Epic now use the vanilla RARE / EPIC colours** - aqua `#55FFFF` =
  `ChatFormatting.AQUA` and pink-purple `#FF55FF` = `ChatFormatting.LIGHT_PURPLE`, replacing the first draft's paler
  `#8FD3FF` / `#E3A6FF`)
  vanilla `COMMON`. **Player-visible changes**: (1) Legendary moves from "yellow" (borrowed `UNCOMMON`) to **gold**;
  (2) a new top tier **Pinnacle (bright red)** exists, with the **Nether Star Dice** as its first (and currently only)
  member; (3) **enchanting no longer bumps an item up one tier** (own tiers are not in vanilla's switch);
  (4) **Rare / Epic adopt the vanilla colours** (the more saturated aqua and pink-purple).
  Mechanics: the single source of truth for tiers, constant names, serialized names and **colour codes** lives in the
  prerequisite library `starengine_lib` (`item/Rarity` plus a per-platform `item/AstralRarities`); this mod only declares
  `META-INF/enumextensions.json` (both NeoForge lines, via the `enumExtensions=` key in `mods.toml`) and calls
  `AstralRarities.rare()/epic()/legendary()/pinnacle()` from `ModItems`; Forge 1.20.1 uses `Rarity.create` +
  `IExtensibleEnum` (registered from the library's static initialiser). The tooltip name colour is applied by
  **vanilla's own path** (this mod has no colouring code - changing a colour means editing one constant in the library).
  => The prerequisite library goes **1.0.3 -> 1.0.4** (range tightened to `[1.0.4,2.0)`; still embedded, no separate install).

- **New fifth tier "Bizarre" - a rainbow (flowing) tooltip frame** (ruled 2026-09-25: "test whether a rainbow border can be
  created; if it works, that tier is named Bizarre"): this tier has **no single colour** - the tooltip's own **frame** sweeps
  around the colour wheel (3 s per revolution). Why it needs its own hook: vanilla's tooltip **frame colour is unrelated to
  rarity** (`TooltipRenderUtil` hard-codes the border colours) and `Rarity#getStyleModifier()` only touches the item-name
  line.   On 1.21.1 and 1.20.1 `client/RarityTooltipFrame` listens to `RenderTooltipEvent.Color#setBorderStart/setBorderEnd`;
  because the tooltip is **redrawn every frame** (`AbstractContainerScreen#renderTooltip` runs per frame) the event fires
  every frame, so computing the colour from the current time gives a **flowing rainbow with zero Mixins**. The name line is
  **bright red** (same as Pinnacle, `#FF4D4D`, from the library's `item/Rarity`; ruled 2026-09-25 "Bizarre text = bright red, frame unchanged").
  **Eight items now use this tier** (ruled 2026-09-25: "make all exclusive cards, plus the Detective and the Puppeteer,
  Bizarre"): the six **exclusive cards** (`is_exclusive.json`) plus the **Sherry Sign** (`sherry_sign`) and the
  **Hanna Sign** (`hanna_sign`).
  ⚠️ **Corrected 2026-09-25**: an earlier batch mistook the "Puppeteer" for `ren_sign` (which is actually the **Game Master**),
  so the Game Master was wrongly made Bizarre and the Hanna Sign was missed; this batch fixes it - the **Game Master is Epic
  again** (put back into the bounty pool at EPIC/1800) and the **Hanna Sign is Bizarre** (removed from `astral_rews` on all three
  lines; Bizarre is an excluded tier and the gate fails loud if it stays). To turn any item into it by hand:
  `/give @s <item>[minecraft:rarity="astral_dice:bizarre"]`.

- **Tooltip frame policy revised: the "same colour" rule is withdrawn; Rare/Epic return to vanilla, Legendary/Pinnacle/Bizarre
  stay custom (two-colour gradient restored, Mixin-drawn clockwise dropped)** (user ruling 2026-09-25, second + third round):
  the user pinned it with a screenshot of a vanilla rare item - **in vanilla the frame and the text are not the same colour**
  (aqua name, purple frame) => the earlier "text and border strictly share one colour" rule is **withdrawn**. New policy:
  **Rare / Epic leave the frame completely alone** (vanilla purple gradient kept; only the name line is tinted - matching how
  vanilla RARE/EPIC items look); **Legendary / Pinnacle** keep a custom solid frame in their tier colour (gold `#FFC24B` /
  bright red `#FF4D4D`, matching the name); **Bizarre = a two-colour flowing gradient** - `RenderTooltipEvent.Color` only gives
  a top/bottom pair (vanilla draws "top line = start, bottom line = end, side lines = a vertical gradient"), so Bizarre writes
  `rainbowBorderStart/End` into start/end and the colour flows around the wheel over time.
  Implementation: `client/RarityTooltipFrame` (1.21.1 / 1.20.1, `@EventBusSubscriber(Dist.CLIENT)` + `RenderTooltipEvent.Color`) -
  it reverse-looks-up the tier via `AstralRarities.tierOf`, **returns untouched** for Rare/Epic/vanilla/other mods, sets
  `frameColor(now)` (solid) for Legendary/Pinnacle and `rainbowBorderStart/End` for Bizarre. **26.1.2 is not wired** (its frame is a
  nine-slice texture with no colour hook => it keeps the vanilla texture).
  ⚠️ before the third ruling there was a "Mixin-drawn clockwise rainbow" round (`TooltipBorderMixin` + `RarityBorderRenderer`); it was
  **deleted wholesale** - all three lines hit lambda-wrapping / signature traps (production bytecode only has the 6-arg
  `renderTooltipBackground`) and the animated gradient still did not show in-game.
  Defect two stays (**caused by a third-party mod, not by this mod**): the user's pack ships **Tooltip Overhaul 2.0.4, which draws the
  whole tooltip itself** and never calls `TooltipRenderUtil`, so this mod's event is ignored - and for **any non-vanilla rarity** it
  falls back to one palette (`Palette.CUSTOM_RARITY`, default gold `0xFFE8B84A`) => **all own tiers got a gold frame**, which looks
  exactly like "the recolouring turned every border gold".
  Fix = ship the mod's **official resource-pack extension point** `assets/astral_dice/tooltipoverhaul/custom_frames.json`
  (matched by `Rarity#name()`, `gradientType:"custom"` + explicit three-colour override of the fallback palette): **Rare / Epic copy
  the exact palettes Tooltip Overhaul itself uses for vanilla RARE/EPIC** (RARE = blue `#4D9BE8` / `#2B66B5` / `#123A6B`, EPIC = purple
  `#B14BE0` / `#7A28A8` / `#431463`, read from the TO jar's `TooltipsConfig` defaults; an earlier round "deleted the entries to return
  to vanilla" - that was wrong: TO compares rarities with `==` against the vanilla enum, so own tiers always fall to the gold fallback
  and deleting the entries just turned Rare/Epic gold), **Legendary / Pinnacle keep their tier
  colour**, and Bizarre gets a **static three-stop rainbow gradient** (`#FF2626` / `#26FF26` / `#2626FF`, taken from the library's
  `hsvToRgb` at phases 0 / 1/3 / 2/3) - that mod has **no per-frame animation** (its effect catalogue and palettes were checked;
  there is no rainbow), so the *flowing* gradient only exists where it is absent. The file is byte-identical on all three lines and
  inert where the mod is not installed.
  Incidentally established (and recorded in AGENTS): the extended tiers **do reach** vanilla `Rarity.CODEC` and `BY_ID`, so the
  data component can carry own tiers and sync them to the client (case `RARITY-SYNC-1.21.1`); ⚠️ vanilla tier serialized names
  are **not** namespaced (`rare`), own tiers **are** (`astral_dice:rare`).

- **Shooting Star (purple / golden): fall parameters, self-luminous particles and target scope** (2026-09-24 / 09-25 rulings: "height x3, fall speed x6, dual-star gap x2; shooting stars should only affect hostile targets", "the shooting star particles do not glow but the Living Page ones do - add the glow", "the phrase 'without attacking it' is actually ineffective, so delete both the wording and the code"):
  - **Height x3**: fall distance is now the legacy reference x **3.6** (the historical 1.2 speed-up x this batch's 3.0) - for a 1.95-tall zombie the origin sits **7.29 blocks** above its head (was 2.43);
  - **Fall speed x6**: the distance triples while the **duration halves** (`FALL_TICKS` 20 -> **10 ticks**, i.e. 0.5 s to land) - the per-tick speed is exactly 6x the original (0.1215 -> 0.729 blocks/tick);
  - **Dual-star gap x2**: `VOLLEY_GAP_TICKS` 20 -> **10 ticks** (0.5 s) - with both equipped the purple star lands at `t=0->10` and the golden one at `t=20->30`;
  - **Hostile targets only**: the target check reverts to the criterion used **before** the 2026-09-24 rewrite that counted every neutral mob - a neutral mob now only counts when it is **actually angered** (`NeutralMob#isAngry()`), so an unprovoked wolf / iron golem / polar bear / bee no longer triggers a star, while true monsters (including **calm** endermen / zombified piglins, which implement both `Enemy` and `NeutralMob`, hence `Enemy` is checked first) and consumer-declared entities (the training dummy) still count.
    This is a **deliberate narrowing** of the canonical `HostileTargets#isHostile` entry (not a bypass): the widened scope exists for **active skill** release targeting (Detective / Gunsmith), whereas the shooting star is a **passive auto-trigger** that should not drop on peaceful neutral mobs. The criterion lives in `ShootingStarManager#isStarTarget`.
  - **The trail particles are now self-luminous**: they used to be vanilla `DustParticleOptions` - colour-tintable, but the particle **does not override lighting** (so it follows world light) and renders with opaque blending, which makes it a "dim, hard-edged coloured dot" in the dark. The Living Page trail glows because its `END_ROD` comes from `SimpleAnimatedParticle#getLightColor`, which always returns full brightness `15728880`. **No vanilla particle is both colour-tintable and full-bright** (tintable dust / spell particles follow world light, while the full-bright `END_ROD` / `FLASH` / `SCULK_CHARGE` / `GUST` take no colour), so the mod now registers its own **`astral_dice:glowing_dust`**: options `GlowingDustOptions` (extends vanilla `DustParticleOptions` with codecs that wrap decoded instances into the mod's own `ParticleType`), a client `GlowingDustParticle` (**always full bright** + **translucent blending**; friction / size / lifetime / colour randomisation all inherited) and the sprite list `assets/astral_dice/particles/glowing_dust.json` (the vanilla dust `generic_0..generic_7`). The purple / gold split and the trail shape are unchanged, and the trail now glows like `END_ROD`.
  - **The "without attacking it" condition and its wording are gone** (2026-09-25 ruling: "it is actually ineffective"): it read `target.getLastHurtByMob()`, which in vanilla is a **single slot** - any entity (another mob, environmental damage) overwrites it, and `LivingEntity#tick` clears it after 100 ticks - so a target the player is fighting was mis-read as "never attacked" as soon as a third party hit it, making the check useless in practice. `ShootingStarManager#attackedByPlayerRecently` and `ATTACK_GRACE_TICKS` were removed, and the phrase was dropped from the tooltips and handbook entries (three lines x zh/en/ja, 4 keys x 9 lang files). A star now triggers on the nearest valid hostile target inside the passing window.

### Bug Fixes

#### Damage & Resolution
- **On 1.21.1 / 26.1.2 the Whetstone computed from the pre-absorption damage, over-cutting hits while yellow
  hearts were up** (reported 2026-09-24: "1.21.1 is not what I expect, 1.20.1 is correct"): the 1.20.1
  `LivingDamageEvent` is dispatched **after** absorption, so the Whetstone sees how much red health would
  actually be lost; the 1.21.1 / 26.1.2 `LivingDamageEvent.Pre` is dispatched **before** absorption, so the
  Whetstone received the raw damage **including the yellow hearts** - comparing that against `getHealth()`
  treated the part the yellow hearts could have eaten as lethal, so even the yellow hearts were under-consumed.
  Typical symptom: 5 health, 10 absorption, taking 8 - it should be "absorption eats 8, red health untouched",
  but the hit was cut to 4 (absorption only lost 4). It now converts to the post-absorption net loss first, then
  subtracts only **what it saved** from the event damage (`newDamage = damage - netAfterAbsorption +
  netAfterModification`) => the **absorption consumed is unchanged**, only the red-health loss is modified by
  the Whetstone, matching 1.20.1 point for point (both lines call the same `modifyIncomingDamage`, so aligning
  the input convention makes them fully equivalent). The Airbag's lethal test already used the post-absorption
  value and is unaffected; void damage is still ignored by both.


- **The training dummy (`dummmmmmy`) is now always treated as a hostile target** (reported on 2026-09-24 as "the training dummy is not declared as a hittable target"): it is neither an `Enemy` nor an angered neutral mob, so every "requires a hostile target" effect excluded it - most visibly, the Living Page could neither select nor hit it. This is now solved by an **"extra hostile" injection seam added to the prerequisite library** (`starengine_lib` `1.0.3`): on startup this mod installs its "the dummy counts as hostile" predicate into the library's `combat/HostileTargets` (the single entry point for "hostile target"), so the dummy counts as hostile in **all** such checks - Dice Blessing triggering, the spell-damage modifier chain, and the target selector's selectability checks (client raycast / radius highlight / server-side confirmation).

- **The Gunsmith sign's passive no longer demands a "normal hostile mob"** (user ruling 2026-09-24, "the release target test should include neutral mobs"): the 1.21.1 / 1.20.1 lines still tested `target instanceof Enemy` while 26.1.2 had already dropped it - so **neutral mobs** (wolves / iron golems / polar bears / bees, goats / llamas etc.) carrying Broken **never granted Weakness Insight**, even though the Dice Blessing triggered right there. Both lines are now back-ported to the 26.1.2 behaviour, with exactly the same trigger condition as the Dice Blessing (melee weapon + `isBlessingTarget`).
  Note: its **release** target test always went through `SelectorTargets`' `ENEMY` criterion (= hostile mobs + neutral mobs (pets excluded) + the training dummy), so neutral mobs were **already** selectable; the class javadoc claim "vanilla Enemy only" (stale since the 2026-09-22 harmonisation) was corrected as well.
- **Four narrower "splash / bonus" target tests fixed** (user ruling 2026-09-24, "fix everything the audit found"): the area splash of Directional Blast and the Electric Glove, the Big Boss sign's splash, and the dice-battle "Investigation Stage bonus" all used the narrower `HostileTargets` - so against **a non-teammate player who never attacked you**, a **Boss**, or a mob that fights back but has no vanilla "neutral" marker, the main target got the bonus while the splash missed identical nearby targets. They now all use the **same gate as the spell-damage chain**, `isBlessingTarget`. Also fixed in the same batch: the Electric Glove's and Directional Blast's splash **did not exclude the caster** (that gate treats a team-less player as hostile - true relative to others, not to yourself), so close-range attacks splashed onto the caster; they now exclude the attacker explicitly (`e != ctx.attacker`).
- **Damage-hook priorities are now explicit**: most "modify the incoming damage" handlers did not declare an `EventPriority` (same-tier execution order was undefined). All are now explicitly labelled (amplification HIGH / main chain NORMAL / late amplification LOW / life-saving LOWEST); behaviour is unchanged and ordering no longer depends on registration order.
- **The `%` in the Speed Skates (basic / medium / advanced) tooltip no longer loses its colour**: the implementation emitted the `%%` text through `Component.translatable`, and vanilla splits `%%` into a **separate unstyled fragment**, so the `%` inside the highlight fell back to the line colour. It now goes through the project's `tt(...)` helper (the R4 audit item); all three tiers fixed.
- Removed **unused** `import ... Enemy` / `import ... Monster` from 27 files (hygiene only, no behaviour change).
- **A dedicated damage type for "skill damage", fixing the Sherry Sign wrongly running the spell-damage chain** (user ruling 2026-09-24, "create a separate damage tag for skill damage so it is not mixed with spell damage"): added `astral_dice:skill_damage` (registered in `bypasses_armor`, so it still ignores armour and armour toughness; **not** in the spell-damage whitelist) and switched the "Strength Throw" landing damage from `astral_dice:card_spell` to it. That flat 2 (+5) damage used to resolve as **spell damage**, so it was amplified by the Ninja Star, the Piercing Gun, the Amethyst Dice, the Marker Sprayer, the Magic Quiver and the damage effect card bonuses, and could trigger the Electric Glove's splash. It now deals only its own amount; death messages were added for the new type. It is also registered in `bypasses_cooldown` (same as true damage), so skill damage **bypasses the hurt-invulnerability window** and is never swallowed by a target's brief invulnerability 

#### Signs & State

- **The Sherry Sign's "Detective's Strike" passive granted a stack per *hit* instead of per *new target*** (reported
  2026-09-25): the counter hook only checked "hit a hostile target with >= 20 health" and never recorded **which** target
  it was, so hitting the same mob four times maxed out Reasoning Time - contradicting the passive's own text ("attacking
  a **new** target grants 1 stack; each target can only grant one"). A player-level **reasoned-target** record was added
  (attachment `sherry_reasoning_targets`, comma-separated target UUIDs, following the `flashlight_granted_targets`
  string-set convention): the first hit registers the target and **an already-registered target grants nothing further**.
  The record is capped at **256** and evicts the **oldest** entry (unlike the flashlight chip's "stop granting once full":
  this record is keyed by **entity instance** UUID so 256 is easy to reach in a long session, and stopping would silently
  kill the whole passive; Reasoning Time itself is capped and decays by 1 per blessing, so a repeat grant is no exploit).
  The record is **cleared when the sign is unequipped** (same lifetime as the stacks) and deliberately **not** kept
  through death, matching the flashlight chip.
- **Reasoning Time's cap was lowered from 5 to 4 stacks** (user ruling 2026-09-25): constant
  `SherrySignItem.MAX_REASONING = 4` (the tooltip counter and the "maxed" bonus-damage check both read it, so they follow
  automatically); the tooltip and handbook wording ("up to 5 stacks" / "has reached 5 stacks") was updated to 4
  across all three branches x zh/en/ja.

- **"Dice Blessing ends -> a sign loses 1 stack" was replayed once per tick, wiping every stack at once** (reported
  2026-09-25: "the Sherry sign's Reasoning Time goes straight to 0 when the Dice Blessing ends"): both the Sherry
  sign's Reasoning Time and the Gunsmith's Weakness Insight **subtract their stack directly inside the
  `MobEffectEvent.Expired` callback** - but vanilla `LivingEntity#tickEffects` **posts `Expired` first and calls
  `iterator.remove()` afterwards**. If the handler adds or removes any effect at that moment, it structurally
  modifies the `activeEffects` map that the for-each loop is walking, so `iterator.remove()` throws
  `ConcurrentModificationException` - which vanilla **silently swallows** via
  `catch (ConcurrentModificationException) {}`. The blessing is therefore **not removed that tick** while its
  duration already reads 0, so the next tick `tick()` returns false immediately and `Expired` **fires again**:
  the stack subtraction is replayed tick after tick until nothing mutates the map any more. Both subtractions
  inevitably hit this trap, because lowering a stack requires `removeEffect` followed by `addEffect` (vanilla
  `MobEffectInstance#update` only accepts a higher amplifier). **Two per-tick sampling runs measured** that the
  number of subtractions in one blessing end **equals the current stack count** (4 stacks -> 4 consecutive
  subtractions straight to 0; 3 stacks -> 3). Both subtractions are now **queued and executed at the end of the
  next server tick** (new `DiceCombatEvents#BLESSING_END_PENDING` + `onBlessingEndPending`, the same pattern as
  `MarkManager#PENDING_DECAY` for Mark stacks) so one blessing end subtracts **exactly 1 stack** (re-run of
  `SHERRY-BLESS-1.21.1`: 3 stacks -> 2, and stable afterwards).
  ⚠️ This also removes the **knock-on multiplication** of the storm: the other blessing-end side effects ("Unlimited"
  bank card star coins, the Hacker sign's passive refresh plus card grant, the Big Bowl Stew heal, the Mamushi /
  Star Coin Hammer latch clears) were being re-executed once per storm tick and are back to once per blessing.

- **Temporary cards were "undroppable" on the server only - pressing Q on the client ate the card, with nothing on the ground** (reported 2026-09-24: "a battle card can be dropped with Q and no item drops"): the server's `ServerPlayer#drop(boolean)` asks the item first (`ItemStack#onDroppedByPlayer`; false returns immediately), so temporary battle cards (`CardItem` override) are **never** dropped server-side. The **client**'s `LocalPlayer#drop(boolean)` (bytecode-identical on 1.21.1 / 1.20.1 / 26.1.2) removes the stack from the selected slot locally and *then* sends the packet, and never asks that question - the client also never spawns a drop entity (entities only exist once the server creates them in `CommonHooks#onPlayerTossEvent`). So the client slot is emptied, the server silently refuses, and because the server slot never changed `broadcastChanges` never resends it: the card looks gone with nothing on the ground until a full resync (relog / reopening a container). Added `mixin/client/LocalPlayerDropGuardMixin`: at the HEAD of `LocalPlayer#drop(Z)Z` it refuses with the same predicate (`TemporaryCardUtil#isTemporary`) - nothing is removed, no packet is sent, no side effects (temporary cards only; third-party `onDroppedByPlayer` is not invoked on the client).
- **Temporary *effect* cards never overrode "undroppable"**: the effect-card root class `BaseEffectCardItem` only overrode the glint and the container hooks, so the server ran the whole drop path and was only stopped afterwards by `ItemTossEvent` (cancel the entity + best-effort refund into the inventory) - the card did not land, but it **jumped to another inventory slot**, and when the refund failed (full inventory) it was **destroyed** (that handler states "never lands, so destroy when it does not fit"). It now overrides `onDroppedByPlayer` **symmetrically** with the battle-card root class `CardItem`, both delegating to the same predicate.
- **Pressing Q on a temporary card inside a container GUI pulled it out of its slot first (destroyed when the inventory was full)** (reported 2026-09-24: "a temporary battle card equipped in the dice simply disappears"): Q in a GUI is `ClickType.THROW`, and vanilla takes the stack out of the slot first (`slot.safeTake`) and only then calls `player.drop` - so the card left its slot and only afterwards met the cancelled `ItemTossEvent` and its best-effort refund (full inventory = destroyed); even on success it was silently unequipped from the dice (closing the menu immediately rewrites the dice through `saveToDice()`). Added `mixin/container/ContainerClickGuardMixin` on the HEAD of `AbstractContainerMenu#clicked` (the single entry point for **all** container-GUI clicks): a `THROW` hitting a temporary card, or dragging a temporary card out of the GUI (`PICKUP` + pseudo-slot `-999`), is cancelled outright - nothing is taken out and nothing is dropped.
- **Two more paths let temporary cards survive the cleanup, death included**: `purgeAll` cleared the main inventory, the offhand and the cards equipped in the dice, but not **the currently open card panel's contents** nor **the stack on the mouse cursor**. The former is even written **back into the dice** when the menu closes (`saveToDice()`), and death loot is handled after the purge while container contents are not part of the loot at all; the latter is returned to the inventory when the container closes. So dying with the card panel open - or with a temporary card on the cursor - let those cards survive death. `purgeAll` now also clears the open card panel through its own `purgeTemporaryCards()` and empties a temporary stack on the cursor (temporary cards only; nothing else is touched).

- **The Sherry Sign's "Strength Throw" no longer stacks multiple targets on the same spot** (reported
  2026-09-24: "mobs that were gathered get flung apart again after a few seconds"): the old implementation
  spread every hostile target in range along **a single line of +/-0.9 blocks** — with 4 or more targets the
  spacing between landing spots fell below 0.6 blocks, so the entities overlapped heavily. Vanilla
  `LivingEntity#aiStep` calls `pushEntities()` **unconditionally** at its end (`noAi` only disables AI
  decisions, it does **not** stop pushing) and performs one `doPush` per pushable entity inside the bounding
  box, so the stacked mobs shoved each other apart (worst on a line, where both ends are pushed the same
  way); the AI then drove them back to the player, making it recur periodically. Landing spots are now picked
  from a **centre-first grid ordered by distance from the centre**, spaced at least 1.1 blocks apart (enlarged
  by the widest hitbox among the targets, so broad mobs such as iron golems and spiders do not overlap
  either), and **each candidate resolves its own ground** (skipping to the next one where the terrain does
  not allow it) => targets land **without overlapping**, and the shoving is gone.


- **Mamushi Sign (True Dragon Form) and Hanna Sign (Doll Complete): both counters are now voided as soon as the
  latched state is reached** - Awakening and Doll Crafting used to keep counting after the state was obtained: on the
  Hanna side the counter would **climb back to 7 and re-trigger the conversion**, and the Doll Crafting icon would
  reappear; on the Mamushi side "Awakening: 8 / 8" stayed pinned in the item description forever. Now the counter is
  invalidated the moment the state is reached - Awakening stops accumulating in True Dragon Form (pinned at 8) and its
  counter row is no longer shown (only the True Dragon Form label remains); Doll Crafting accepts no further layer
  writes once Doll Complete is reached.

- **The Teru Sign's Descent bonus now persists on the current target**: it used to return 0 for an **already-attacked** target, so the
  bonus only applied to the **first hit** on each target (measured: second hit on the same dummy `208 -> 8`). Now attacking a **new**
  target spends 1 Fox Light stack and grants the bonus, and **further hits on the same target keep that bonus** (no extra spend);
  with 0 stacks, attacking a new target adds nothing.
- **The Fox Light effect can now be cleared**: (1) unequipping the Teru Sign clears its stacks and icon; (2) at 0 stacks the icon is
  always removed (removal now loops until no instance remains); (3) the icon's number saturates at the **vanilla display ceiling** -
  vanilla only draws numerals for `amplifier` 1..9 (stacks 2..10), so stacks >= 11 now show **X** ("10 or more");
  the exact count stays in the item description ("Fox Light: x / 20").

#### Text & Handbook

- **Friendship Badge / Big Bowl Stew**: dropped the parenthesised notes ("deduplicated per healer-target pair...", "only pets/mounts tamed by you or a teammate...") - implementation details the player does not need.
- **Scope / Eagle Scope**: (1) per the user ruling that "Scope-type attacks are gated by the Dice Blessing, and must not trigger unless you attack in Dice Blessing mode (melee)", the gate has been **added to the code** (the attack modifier in `DiceCombatModifiers` requires `DICE_BLESSING`; the Scope's flat +2 stays unconditional); (2) on the same day a second ruling followed: **the "During a Dice Blessing" wording was removed from the tooltip and the guide (text only, the code gate stays)** - so the text no longer reflects the gate.
- **Sky-Searching Satellite**: the parentheses around "(once per 1:00)" became a comma, for consistent phrasing.
- **Revenge Halberd**: dropped the "each type triggers once" and "does not stack" clauses (tooltip and guide synced).

#### Input & UI

- **Holding an effect card no longer swallows the sign active-skill key (J)** (reported 2026-09-24: "while holding the
  Living Page, the active skill cannot be triggered"): selector-type effect cards (**Living Page**, Express Delivery,
  Luxury Feast, You Have I Have, Berserk, Fortune/Misfortune Talisman Card, ...) open the target selector **as soon as
  they sit in your main hand**; while a selection session was active the active-skill key was read as "cancel
  selection" and the server bailed out at step 2 of `performSkill` ⇒ **the sign active skill could not be triggered at
  all while such a card was held** (the client even printed a misleading "selection cancelled" prompt).
  Key-initiated sessions and hold-to-select sessions are now separated: only the former treat J as cancel; a held-card
  session no longer intercepts the key, the sign active skill fires normally and **the held card stays in aiming mode**
  (its cancel gestures remain sneak+right-click / move it out of the main hand).
- ⚠️ A knock-on defect was fixed in the same pass: step 6 of `performSkill` ("should the cooldown be deferred?") also
  switched to key-initiated sessions - otherwise a skill fired while holding a card was misjudged as "this activation
  opened a selector session ⇒ cooldown waits for confirmation", leaving the skill **without cooldown / lock and
  without a Current Core charge**.

#### Chips & Resources

- **Bank cards (and ATM / Unlimited Bank Card / Star Coin Hammer) added Starlight on equip but never took it back** (reported
  2026-09-25: "bank cards can farm Starlight"): after the previous fix restored the grant, unequipping only released the
  grant gate and **never deducted the Starlight** ⇒ cycling equip/unequip accumulated Starlight without bound. Bank cards
  were worse: unequipping also removed their base floor, so the 4/7 points that used to be **non-convertible** instantly
  became convertible ⇒ a steady Star Coin production line. Per the user's ruling, the **"deduct on unequip" bottom line
  for every chip** is now enforced in `StarLightManager`:
  - **Grant**: all paths go through `grantStarlightOnEquip` (one-shot +N) / `grantStarlightFloorOnEquip` (floor type, for
    bank cards) - they claim the equip-session gate and record the **actual** gain into the new attachment
    `starlight_equip_grant_amounts` (Int, 4 bits per slot; not `.sync()`ed);
  - **Revoke**: all paths go through `revokeStarlightOnUnequip` - it deducts exactly the **actual** amount recorded at equip
    and releases the gate; all four chips now call it from `onChipUnequip` (bank cards gained such a hook).
  - Note: the ledger amount must be used, **never the nominal value** - when Starlight is already at the cap (32) equipping
    grants nothing, so deducting the nominal value would eat Starlight the player earned themselves.
  - Note: the deduction **does not go through `set()`** - inside the unequip callback the slot may not be updated yet, and
    `set()`'s base floor would be re-applied by the not-yet-removed bank card, making the deduction a no-op (this was the
    root cause of "bank cards never lose Starlight on unequip"); it writes `ModAttachments#setStarlight` directly.

- **The four chips that grant Starlight on equip never granted anything (Curios callback parameter mix-up)** (reported
  2026-09-24: "none of the bank cards provide starlight"): the official Curios signature is
  `onEquip(slotContext, prevStack, stack)` - the 2nd parameter is the **slot's previous content** (`ItemStack.EMPTY`
  when equipping into an empty slot) and the **3rd is the item just equipped** (passed as `this.getStack()` by
  `ItemizedCurioCapability#onEquip`, hence never empty). All four chips had the empty-slot guard
  `if (!prevStack.isEmpty()) return;` written against that 3rd parameter ⇒ **always true, always returned early**, so
  the grant never ran:
  - Bank Card (Low / High balance): equipping should raise Starlight to the base value **4 / 7** (the
    "base starlight is not convertible" rule of `StarLightManager#getBasePoints`) - it stayed at 0;
  - Bank Card (Unlimited): +3 Starlight on equip - never granted;
  - ATM: +1 Starlight on equip - never granted;
  - Star Coin Hammer: +5 Starlight on equip - never granted.
  The parameters now follow the official signature, and the three one-shot grants (Unlimited / ATM / Hammer) are
  gated by a new player-level "equip session" latch (new player attachment `starlight_equip_grant_flags`, a bitmask).
  **Why the latch is required**: Curios persists `stacks` but **not `previousStacks`**, so after **login / respawn /
  dimension change** the first tick reads "slot occupied, previous value empty" as an equip change and **replays
  `onEquip`** - with `prevStack` being exactly the empty stack, so **the empty-slot guard cannot block that path** (a
  plain parameter fix would hand out starlight on every login). The latch is set on equip and released on unequip, so
  the equip/unequip loop still grants once per equip by design without being farmable by relogging. The two Bank Card
  balance variants are an **idempotent base-value floor** (`set` only raises values below the base), so they carry no
  guard at all.
- **Two more sites shared the same parameter mix-up and are fixed as well**: ① the Cursed Sword chip wrote its
  "Thousand Curses Mark" into the 2nd parameter - which on an empty-slot equip is the `ItemStack.EMPTY` **global
  singleton**, so the mark was written and immediately discarded (it only ever worked because `curioTick` re-applies it
  every tick) ⇒ now uses the 3rd parameter; ② the Big Boss sign's "reset the 1-minute timer on equip" never took
  effect either ⇒ now uses the same latch (also preventing a login replay from wiping progress the player had
  accumulated).

### Installation Requirements


- ✅ **From this version on, the StarEngine Lib dependency is bundled inside the mod — you no longer install
  it separately**: a copy of `starengine_lib` ships inside the artefact (embedded under `META-INF/jarjar/`)
  and is loaded automatically by the loader at startup.
- ⚠️ **Do not keep a standalone `starengine_lib-*.jar` next to it**: when the loader de-duplicates by modId it
  **prefers the copy in `mods` and discards the embedded one** ⇒ if that copy is **older**, it shadows the
  library bundled with this mod (visible as a prerequisite version mismatch).
- **Bundled version = `1.0.4`**: the library is still a **required** prerequisite (a large part of this mod's
  shared implementation lives in it since 1.3.0); it is merely distributed together with this mod now.
  ⚠️ **No version range is declared any more** (2026-09-25 decision): `mods.toml` no longer writes
  `versionRange` and `gradle.properties` no longer defines `starengine_lib_version_range` ⇒ the loader only
  checks that the library is **present**, and the required version is expressed by `starengine_lib_version`
  alone. The old range (e.g. `[1.0.3,2.0)`) used to reject outdated library jars at startup; that gate is gone
  as well — hence **never** drop a standalone library jar into `mods` (see the bullet above).
- Library source repository: <https://github.com/merlin-kitsune/starengine_lib>.

## 1.3.0

### New Content

#### Signs & Skills
- **Target selection now uses click-to-pick controls: left click confirms, right click reports that a skill cannot be self-cast, right click + sneak cancels**: with a target selected - **left click = confirm** (if the crosshair is not on a legal target you only get a "no valid target" message and nothing is submitted); **right click = use on yourself**: by default no skill in this mod can be self-cast, so you only get a one-line "this skill cannot be used on yourself" message - the selection is **not** submitted and the session stays open so you can keep aiming at something else (**exception: the Game Master sign's (ren) active allows self-casting - right click uses it on yourself, and the guidance line adds that option**); **right click + sneak = cancel**; **Esc** still opens the vanilla pause menu, which cancels the selection as soon as it opens; **J** (the active skill key) still cancels at any time. At the same time the **Enter confirm key** and the old behaviour of "swallowing keyboard input while selecting" are gone - movement, F3, the inventory, chat and other mods' keys all work normally while selecting; only the left/right mouse buttons and the scroll wheel are taken over (⚠️ the **"hold to select" sessions of effect cards do not take over the scroll wheel** - scrolling keeps switching slots, see this version's "Bug Fixes / Signs & Skills"), and the command chat window still works (the automated tests rely on that channel too).
- **The target selection box is redrawn as a translucent prism that hugs the creature's actual visible shape**: previously the border was drawn from the collision box alone, so a zombie's outstretched arms, a spider's eight legs or a horse's head and neck stuck out of it; it is now **collision box ∪ the model shape measured every frame**, plus half the line width of margin ⇒ on the sides and on top the border **can only be slightly larger than the creature, never smaller** (model animation and baby scaling follow along); the **bottom face is additionally lifted by 0.02 block** so the lower edge does not sit flush with the ground and flicker (it used to sink into the top face of the ground block). Colours and widths are unchanged: green for friendly / red for hostile / yellow for neutral, with the thickest line (1/16 block) on the target under the crosshair, a thinner one (1/24) when the crosshair is on something you cannot select, and the thinnest (**1/128** - halved again on 2026-09-19 to set it further apart from "aimed at") for other selectable targets in range; **the crosshair only has to land inside a target's outline to count as aiming at it**: the hit test and the outline use the **very same box** (collision box ∪ the model shape measured every frame, grown by half the line width), so a zombie's outstretched arms, a spider's legs or a horse's head and neck - visible but outside the collision box - can be aimed at too, and the crosshair no longer has to sit precisely on the collision box; it is still **rendered locally only** - other players cannot see your selection box in multiplayer.

- **New epic sign "Game Master" (ren)**: Passive "Mouse Rescue" — if the wearer has gone 5:00 without a Mouse Shield, they gain 1 random card plus the Mouse Shield (it always applies to the wearer). Active "Brat's Privilege" — use the target selector to pick any player (or press right mouse to use it on yourself) and grant the target player 1 random card plus the Mouse Shield (**the target selector shows this skill as "Mouse Shield"; the sign tooltip and the handbook still call the active "Brat's Privilege"**). The Mouse Shield = 5 yellow hearts (10 absorption) + Resistance + 1 Counterattack charge: the moment the yellow hearts are used up the shield vanishes immediately (together with the Resistance and any unused counterattack charge), while the shield itself has no time limit (the countdown in the effect bar is only a refresh window); an attacked shield wearer spends 1 charge to inject one counterattack hit into the attacker (the same counterattack formula as the Gunsmith's flaw and Pandaman's taunt). **The effect bar shows only two icons, "Mouse Shield" and "Counterattack"** — the Resistance that comes with the shield hides its icon (it still applies as a plain number), and the counterattack charge gained an icon of its own. The recipe is the basic-dice tier (4 paper + 3 star coins), and the sign is included in the creative tab, the `astral_dice:signs` summary tag, the accessory slot tag, the bounty reward pool and the handbook.
- **New third-person visible look for the Mouse Shield**: a shielded player is wrapped in a **complete pale-blue semi-transparent energy sphere** (centred on the body, 1.2 blocks in radius, so the player is fully enclosed) that **other players can see as well** (visibility is broadcast by a dedicated shield-state sync packet - vanilla does not sync mob effects to anyone but the entity itself and its passengers; see Bug Fixes); the surface pattern keeps flowing, with an added glow shell and an upward energy band, so it reads as flowing energy rather than a still glass dome; in first person your own sphere is not drawn, so the shell cannot fill the screen.

- **New legendary sign "Fengshui Master" (zhao)**: passive "**Fortune and Misfortune Intertwined**" — the **final dice result** of a dice battle: **1** grants 1 Misfortune Talisman and **6** grants 1 Blessing Talisman (both cards bind to their obtainer the moment they are granted, so nobody else can use them; one resolution judges only once, so a single swing that hits several targets still hands out just one card); passive "**Perfect Helper**" — applying "Baize's Blessing" to a player **wearing the Boss Sign** grants that player **1 Recharged Energy stack** (it uses the Boss Sign's existing Recharged Energy stacks; no new effect is added). Active "**Baize's Blessing**" — a target-selector skill: choose a player **within 16 blocks** or **use it on yourself**; the target gains "Baize's Blessing", and while it lasts every heal that would go beyond full health is **converted into attack power in equal amount** (a heal that merely reaches full health produces no overflow, and the bonus never stays behind); the effect lasts until **the next Dice Blessing ends** — if the target had **no** Dice Blessing when it was applied ⇒ it vanishes as soon as that Dice Blessing ends; if the target **already had** one ⇒ **the current one is skipped** and it vanishes after the **next** Dice Blessing ends. The caster also gains **1 Blessing Talisman** and converts **every Misfortune Talisman they hold** into the same number of Blessing Talismans. The recipe is diamond dice + golden star plate (legendary tier), and the sign is included in the creative tab, the sign summary tag, the accessory slot tag and the handbook (with a page of its own).
- **The Boss Sign gains the passive "Hearts Linked"**: when the Boss Sign **uses its active skill**, every teammate **wearing the Fengshui Master Sign** gains **1 Blessing Talisman** (the card binds to its obtainer); **no effect when not in a team**, and the user never receives one themselves.
- **New legendary sign "Cult Leader" (teru)**: active "**Divine Descent**" — a target-selector skill that can **only target another player** (mobs and yourself cannot be selected): lock **50%** of that player's attack and defense power onto yourself (locked at cast, so the target's later growth does not count) and leave "Divine Descent" on them; each time the target **attacks a new target** (one it has not hit during this Descent) it spends **1** Fox Light stack and gains one extra batch of attack power equal to "Fox Light base + remaining stacks"; the effect lasts until **that target's own next Dice Blessing ends** (if the target was already blessed, the current one is skipped), and **Descent cannot be recast while it is active** (pressing the key only shows a message and starts no cooldown). Passive "**Fox Light**" — a stack resource (cap **20**, **kept through death**): you (and your Descent target) gain **+1** stack per **attack card crafted, obtained or equipped**, and casting Descent immediately grants **+3** stacks; Fox Light base = your attack power before casting + 50% of the target's attack power (locked at cast). **Anti-farming**: attack cards **picked up from the ground grant no stacks** (drop one and pick it back up and you gain nothing), and inserting the same combat card into the dice card slots over and over **grants no stacks either** (deduplicated by the highest number of attack cards ever equipped at once — only genuinely holding or crafting more cards keeps raising stacks). The caster's death or logout **does not affect** the Descent on its target, and the caster's bonus only goes away when the Descent ends; it is removed immediately when the target dies or logs out. The recipe is diamond dice + golden star plate (legendary tier), and the sign is included in the creative tab, the sign summary tag, the accessory slot tag and the handbook.
- **New rare sign "Oasis Queen" (nardis)**: Passive "**Intimidation**" — every **attack card equipped** in the dice grants **+2 attack power** and every **defense card equipped** grants **+2 defense power** (computed on the fly, so unequipping the sign or the cards removes the bonus at once; temporary cards count as well). Active "**Queen's Privilege**" — immediately gain **2 random combat cards and 1 random effect card** (**exclusive cards are never given**) plus the **3:00** "Queen's Privilege" effect (the HUD shows a timer using the sign's icon); **temporary cards can only be equipped or used**: they carry an enchantment glint, **cannot be dropped** and **cannot be put into chests, ender chests, shulker boxes or any other container** (they may only stay in your inventory, your hands and the dice card slots); when the timer runs out (or the effect is removed, the player dies, or it expires while offline and the player logs back in) **every temporary card is removed at once, including the ones already equipped in the dice**. **The skill can be cast again while the effect is running** (limited only by its cooldown, which starts the moment you cast): the new temporary cards **stack** on top of the existing ones (**nothing is cleared**) and the timer is **reset to 3:00**; **you can hold at most 9 temporary cards** (cards already equipped in the dice count too), and casting is blocked once you are at the limit. **Casting is blocked while your inventory has fewer than 2 free slots** (the cooldown is not consumed and a "not enough inventory space" message is shown). The effect only ends when the **3:00 timer runs out**, the effect is removed or the player dies - **using up every card no longer ends it early**. Cards are granted through the mod's shared card-granting funnel, so "card gained" interactions (Vitamin Pill healing points, the Cult Leader sign's Fox Light stacks) still trigger. The recipe is a golden dice (no star plate, rare tier), and the sign is included in the creative tab, the sign summary tag, the accessory slot tag, the handbook and the **bounty reward pool**.
- **New legendary sign "Mamushi" (mamushi)**: Passive "**King of the Marsh**" - whenever the wearer **makes other characters gain cards**, the wearer gains "**Awakening**" stacks counted **per beneficiary** (one stack per other character, **at most 3 per single handout**; cards handed to yourself do not count). At **8 stacks** the wearer enters "**True Dragon Form**": **+5 attack power**, the active skill **loses its range limit** (everyone in the same dimension), and every "**Bite**" in the hands, inventory and dice card slots **turns into a "Dragon's Roar"** (the active skill hands out a Dragon's Roar from then on); **Awakening and True Dragon Form survive death and only reset when the sign is unequipped** (the effect bar shows True Dragon Form with the sign's icon). Active "**Chain Reaction**" - you immediately gain **1 "Bite"**, and **every friendly teammate within 12 blocks** gains **1 random card** (**a target that currently holds no cards at all gets 1 extra card**; **with no team the skill instead targets every other player in the dimension**, still limited by range and by the player cap; **at most 32 players**, handed out **nearest first**; True Dragon Form removes the 12-block limit). **The passive also triggers on "You Have I Have" and on any future card that hands cards out - not only on this active skill.** Its cooldown is a **forced 1:00 that charge, the Current Core or anything else cannot shorten**. Recipe: **diamond dice + golden star plate** (legendary tier; materials = 4× sea lantern, gold block, blank sign, 2× golden star plate, diamond dice); it is included in the creative tab, the sign summary tag, the accessory slot tag and the handbook (with its crafting page).
- **New epic sign "Sherry" (sherry)**: Passive "**Detective's Strike**" - each attack on a **hostile target with at least 20 max health** grants **1 Reasoning Time stack** (max **5**); each stack grants **+1 attack power** and **-1 damage taken**; **1 stack is lost after every Dice Blessing ends**. Passive "**Friend's Guard**" - while a **teammate wears the Puppeteer Sign**, that teammate takes **1 less damage**. Active "**Strong-arm Throw**" - hurl **every hostile target within 12 blocks** to the front, then deal **2 damage** to the thrown targets and apply **1 Mark stack**; at **5 Reasoning Time stacks** the thrown targets take **5 extra damage**. **Reasoning Time survives death and only resets when the sign is unequipped** (the effect bar shows it with the sign's icon and stack count). Recipe: **diamond dice + golden star plate** (epic tier); it is included in the creative tab, the sign summary tag, the accessory slot tag, the **bounty reward pool** and the handbook (with its crafting page).
- **New rare sign "Hanna" (hanna)**: Passive "**Fantasy Heiress**" - rolling a **6** in a dice battle grants **1 star coin**; **passing a friendly player** grants **1 star coin** and **1 Doll Crafting stack** (**while you are under Witch's Float** that player instead gains **3 star coins**); **this ability triggers only once per 1:00**; at **7 Doll Crafting stacks** it **turns into "Doll Complete"** (the stacks reset), after which passing a friendly player additionally grants them **Swiftness II (1:00)** and **3 star coins**. Passive "**Friend's Blessing**" - **passing a player wearing the Sherry Sign** grants them **Strength II (1:00)** + **Resistance (1:00)** and **1 Reasoning Time stack**; **this ability triggers only once per 1:00**. Active "**Float Magic**" - grants you **Witch's Float (1:00)**: during it your **movement speed is +20%**, **fall damage is -100%**, **every melee attack on you is dodged**, and **you cannot use an ender pearl to teleport**. Recipe: **golden dice (no star plate)** (rare tier); it is included in the creative tab, the sign summary tag, the accessory slot tag, the **bounty reward pool** and the handbook (with its crafting page).

- **Fixed the Mouse Shield's third-person look not rendering at all from other players' view** (reported in-game on 2026-09-23): the render condition used `entity.hasEffect(REN_SHIELD)`, but **vanilla never syncs mob effects to anyone but the entity itself and its own passengers** - the whole jar only constructs `ClientboundUpdateMobEffectPacket` in 4 places (`ServerPlayer`'s effect add/update, `PlayerList.sendActiveEffects`, `LivingEntity.sendEffectToPassengers`), all of them addressed at the entity itself or its passengers, and `ServerEntity` contains no effect-sync code at all. Vanilla's two dedicated "visible to others" channels (the glow outline via `setSharedFlag(6)` and the effect particles via `DATA_EFFECT_PARTICLES`) both go through `SynchedEntityData`, which carries **only the appearance, never the effect instance**. So on every other client that check was always false and the sphere was visible only to its own wearer (in third person). It is now driven by a **dedicated shield-state sync packet**: whenever a shield is granted, cleared or removed by an outside path, the server broadcasts the **full list** of currently shielded players to everyone, and sends one more full list to each player on login (`entityId` is only unique within a single server session, so the full-list replace doubles as the cross-server stale-id cleanup).

#### Items, Chips & Trading
- Fixed the **effect-card tooltip cooldown line never ticking down** (reported as "the cooldown countdown does not refresh in real time while holding an effect card" - a **global** issue): the line always showed the **total length of the current cooldown** (a static value after Charge's reduction), so although the tooltip is rebuilt every frame the number never changed. It now shows the **live remaining seconds while a cooldown is running** (decrementing every tick), and the total length when idle.
- **New exclusive effect card "Blessing Talisman"** (exclusive to the Fengshui Master Sign): holding the card in your **main hand** opens the target selector automatically (**no countdown** — the selector closes as soon as the card leaves your main hand, and nothing is consumed before you confirm); you may choose **any player within 16 blocks (any team)** or **use it on yourself**; once confirmed the target recovers **2** health and the **current card round's play count goes up by 1** (**+1 per card**, stacking with the Ninja Sign's one-off +1 and still bound by the global cap of **9 plays per round** — using it right at the cap exactly cancels its own cost, so no cooldown starts). The card is **exclusive**: it binds to its obtainer when granted, **only the obtainer can use it**, and in anybody else's hand it neither opens the selector nor gets consumed.
- **New rare exclusive effect card "Misfortune Talisman"** (exclusive to the Fengshui Master Sign): holding the card in your **main hand** opens the target selector, and it can **only be used on hostile targets** (hostile mobs, angered neutral mobs, and **players who are not on your team**; **teammate players, passive mobs and yourself cannot be selected**); once confirmed the target takes **1** damage. Holding cost, "**Misfortune**": the **Misfortune stacks in the effect bar equal the Misfortune Talismans you currently hold** (when the count reaches 0 both the effect and its periodic damage disappear), and **every 2:00** you take damage equal to the cards held **at that settlement moment** — that 2:00 timer starts **once**, when you first hold a card, and afterwards **only settlement advances it**: the count moving between 1 and 5 **never restarts it**, so picking cards up or putting them away neither lengthens nor shortens the cycle. You may drop it freely and store it in any container, including shulker boxes and bundles (**stored in a container** it no longer counts toward Misfortune or its periodic damage). This card is **exclusive** as well: only the obtainer can use it.
- **New exclusive combat card "Bite"** (Mamushi Sign only): cost **2**, durability **1**, attack power **+3**. Once equipped, **triggering the Dice Blessing** grants **1 "Awakening" stack** and **+current Awakening stacks (up to 4) attack power** until that Dice Blessing ends (stack changes during the blessing apply **live**; each equipped copy triggers separately), so equipping it at **7 stacks** and triggering the blessing **immediately enters True Dragon Form**. Like exclusive effect cards it **can only be used by the player it was granted to**, has no recipe and never appears in any random or bounty pool.
- **New exclusive combat card "Dragon's Roar"** (Mamushi Sign only): cost **3**, durability **5**, attack power **+3**; a hit target gets **Slowness III (1:00)** and **loses 4 defence (1:00)** (repeated hits only refresh the timer, they do not stack). It can only be obtained by a Mamushi Sign wearer in **True Dragon Form**: on entering that form, every "Bite" in your hands, inventory and **already equipped in the dice** **immediately turns into a "Dragon's Roar"** (inside the dice card slots, the copies whose higher cost no longer fits are **discarded**); it is likewise an **exclusive card** usable only by the player it was granted to.

- **New "Shooting Star" chips: "Purple Shooting Star" (epic) and "Golden Shooting Star" (legendary)**: **passing by a hostile target without attacking it** deals **1** damage (**2** for the golden one) to it and grants you **1 Starlight**; the golden chip additionally deals damage equal to **your current Starlight** when the target is an **elite or a boss**. It triggers **once every 10 seconds**, and the two chips **share one timer**. The damage is true damage (ignores armour and armour toughness) and the kill is credited to the player. The particle falls from **high above the target's head** and **counts as a hit the moment it touches the top of that head**, where the damage is applied; it falls **1.2× faster than before** (the distance grows by that same 1.2× while the **total fall time stays 1 second**, so it starts from higher up); when both chips are equipped the **purple particle falls first**, and the golden one follows **1 second after the hit**. The timer **creates no effect** — its remaining time is shown in the item tooltip only. Recipes follow the **Starlight school** (purple: 3 amethyst shards + 2 star coin dust + blank chip + 3 star plates; golden: 3 glowstone dust + 2 star coin dust + blank chip + 3 golden star plates), and they are available in the creative tab, the chip summary tag, the accessory slot tag, the **bounty reward pool** (purple only; the golden chip is legendary and stays out of every pool) and the handbook (with crafting pages).
- **New "Star Coin Wallet"**: star coins and star coin bags can now be **deposited into a wallet** whose balance lives on the player and is **unaffected by death drops**. A **wallet button** appears at the **top-left** of the inventory screen — one click converts **every** star coin and star coin bag in the 36 inventory slots and the offhand into balance (**1 star coin = 1, 1 star coin bag = 9**). Two **withdraw** buttons (star coin / star coin bag) sit next to it: **left click withdraws 1**, **Shift + left click withdraws as many as possible** (limited by both the balance and the free inventory space; nothing is deducted when nothing can be withdrawn). **Newly obtained star coins go straight into the wallet by default** (both the grant path and the ground-pickup path; star coins exchanged by the merchant sign also land in the wallet), while **anything that spends star coins from the inventory is unchanged** (the star coin hammer and the like still only see physical star coins and bags in the inventory and offhand). The interface consists of **one balance bar plus three buttons**: the bar is a **96x24 dark rounded panel** that shows the current balance **right-aligned at its far end** (the server reconciles the value once per second and syncs it **only when it actually changed**, so the bar keeps up within a second no matter whether the change came from a button, a picked-up coin, the merchant sign's exchange, or a third-party mod writing to the ledger); each button has its **own hover highlight texture** (the wallet button lights up with a warm golden glow, the two withdraw buttons turn blue-framed) and the withdraw buttons carry a **vanilla-style item-slot border**; the interface artwork (the balance bar and all three button textures) is supplied by the player and is **byte-identical across both loaders**. Control positions and sizes are pixel-aligned and **differ between the survival and creative screens** (in creative they appear only on the Inventory tab). The balance ledger lives in the front-end library `starengine_lib` (a new `economy` package with a public API for other mods); debug command `/starcoin add|set|remove|get|rank`. Seven new config options: `enable_star_coin_wallet` (default `true`), `deposit_star_coin_on_obtain` (default `true`, **only effective while the wallet is enabled**) plus x/y offsets for the wallet button and the two withdraw buttons. An **incompatibility list** was added as well: when a third-party currency mod that fully duplicates this wallet is present the game treats it as incompatible and **refuses to start** (halting on the mod-loading error screen), telling the player to remove it, since running two systems that book the same star coins is unsafe. **Amended 2026-09-22 - the check is now conditional on the wallet**: it only refuses to start while the **Star Coin Wallet** is enabled (`enable_star_coin_wallet = true`, the default). Setting it to `false` means this mod no longer keeps a player-level currency ledger, so coexistence is safe and the game **starts normally** (no check runs, no error is shown); the error message was rewritten accordingly to offer both ways out - (1) turn `[star_coin_wallet] enable_star_coin_wallet` off to coexist, or (2) keep the wallet and remove that mod. Because the decision now requires the config, the check moved from the **mod construction stage** to **common setup** (configs are only loaded after construction, so they cannot be read from the constructor); the path that gets the message onto the screen is unchanged. **Fixed 2026-09-22**: (1) **the wallet bar no longer vanishes when you switch to creative mode** - the "show only on the Inventory tab" rule used to be applied to *every* control, but the creative screen always reopens on the default "Building Blocks" tab, so the whole bar was judged hidden; now **the balance bar and the wallet button show on every creative tab**, and only the two withdraw buttons stay limited to the Inventory tab (they sit on top of the vanilla item grid and would block slots on other tabs). (2) A **widget visibility self-lock** was fixed at the same time: the old code marked a widget invisible while hiding it, so it **never came back even after switching to the Inventory tab - the screen had to be closed and reopened** (which is exactly why reopening the creative inventory was the only way to see it). (3) **The balance bar now keeps up within the same tick**: balance changes caused by *this mod itself* (deposit/withdraw buttons, picked-up star coins) are pushed to the client **immediately** instead of waiting for the next once-per-second reconciliation, which remains as a fallback covering third-party mods and the `/starcoin` command.
#### Text & Handbook
- **The target selector's centred prompt is back and now complete**: the single line in the middle of the screen again shows the target's **name and distance**, coloured by friend or foe (green friendly / red hostile / yellow neutral), and now adds a **target type label** as well - Hostile / Teammate / Pet / Neutral / Player (a player on your team, or a pet you own, counts as teammate / pet; a hostile mob as Hostile; anything else as Neutral; a player not on your team as Player). With nothing valid under the crosshair the centre stays **empty** (unchanged).
- **The action bar key guidance shown while selecting a target now has four states and ends with the remaining time**: with nothing selected it reads in **white** "Aim at a target to release <active skill>. Press sneak + right click to exit selection"; if that skill may be used on yourself it instead reads "Aim at a target to release <active skill>, or press right click to use it on yourself. Press sneak + right click to exit selection". With the crosshair on a **valid** target it turns **green**: "Press left click to use the skill on it. Press sneak + right click to exit selection"; on an **invalid** target (wrong type or out of range) it turns **red**: "You can only select <valid target>. Press sneak + right click to exit selection". All four append " (N s left)" in **yellow**, where N is the seconds left in this selection session. Skill names appear as their own names (Undercover Operation / Weak Mark / Weakness Counter), and an unregistered action simply shows its internal id.
- **Sign renamed: Board Sign → Kanban Musume**: the Board sign (`mimi`) is now shown as the **Kanban Musume Sign** - the item name (tooltip title line), the active-skill notice (action bar) and the "Starlight" handbook page all use the new name. Following the project's rule of preferring Japanese-romaji, ACG-style English names, all three English strings are now unified as **Kanban Musume Sign** (they previously disagreed: Board Sign / Noticeboard sign / Bulletin Board signs; future names will use this style instead of literal translations). **Display text only**: the sign's id, registration name `mimi_sign`, class, attachment keys, item tags and recipe are all unchanged, so existing items and saves are unaffected.
- **Swept useless annotations out of every sign and chip tooltip and handbook entry**: all **143 tooltips** (69 chips + 74 signs) and their handbook entries were re-reviewed against one question - *does the player need to know this?* - and four kinds of dead weight were removed: (1) **global rules** already stated elsewhere (e.g. `(counts as full health while Drain is active)`, `(armor rounds down)`); (2) **implementation details / equipment lifecycle** (`(cleared when the chip is unequipped)`, `(reset when the sign is removed)`, recording caps, anti-farm gates, key-press timing); (3) **invented terminology** (`resets the passive counter` ⇒ now "this attack/defense roll takes the maximum value"); (4) **self-justifying asides** (e.g. `(the target's dice roll and defense card bonuses still apply)`, which no reader can act on). **Kept**: anything that changes expected value or safety (`takes priority over the Totem of Undying and the Ender Dice`, `lethal damage that ignores invulnerability also works`, `each type triggers once and does not stack`, `unequipping the sign does not clear an existing shield`) and **exclusions** (`(including exclusive cards)` / `(excluding exclusive cards)`, `(requires Farmer's Delight)`). Chips touched: `railgun` (damage-formula aside and the standalone true-damage line dropped), `warp_engine` ("not affected by that cooldown" ⇒ "no cooldown"), `energy_recycler`, `whetstone`, `electric_sword`, `friendship_badge`, `revenge_halberd`, `candy`, `cursed_sword`, `cursed_sword_blue_curse`, `eight_sided_dice`, `electric_glove`, `hand_fan_big`, `magic_quiver`, `magic_tome`, `primordial_core`, `current_core`, `flashlight`, `cutter`, `cutter_blade`. Signs touched: `teru_passive` (whole anti-farm line dropped), `padman_active`, `padman_passive`, `pandaman_active`, `pandaman_passive`, `bonnie_active`, `bonnie_passive`, `nardis_active`, `rin_active`, `rin_passive`, `haiqing_active`, `komachi_active`, `parunan_active`. The handbook entry `teru_sign.3` (anti-farm mechanic) was removed outright.
- **The Golden Shooting Star recipe is now a purple → gold upgrade**: it no longer reuses the purple chip's basic pattern but follows the shared upgrade template (redstone / diamond / previous tier = Purple Shooting Star / golden star plate), matching every other advanced chip in the mod.
- **The duplicate debug alias `resetcardcolddown` was removed**: the correctly spelled `resetcardcooldown` is kept (the two pointed at the same implementation, so one was redundant).

#### Commands & Debugging

- **New `/astralparty` subcommand `finishsigncooldown [targets]` (finish the active-skill cooldown immediately)**: writes the player-level cooldown attachment `sign_active_cooldown_end` to the **current game time**, i.e. "the cooldown just finished this instant" (the same technique the Current Core chip uses), so an admin can retry a sign's active skill right away. It **only ends the cooldown timer**: it leaves the locked ("in effect") state `sign_active_lock_*`, the cooldown baseline `sign_active_max_cooldown` and the Mamushi sign's forced-cooldown hard gate untouched - so neither "the skill is still in effect" nor "we are inside the forced-cooldown window" is affected (in the former case there is no running cooldown to end anyway: the cooldown starts only after the in-effect window ends). Permission level (OP level 2), target argument (optional `@a`/player name, executor by default) and everything else match the other subcommands, and it takes **no numeric argument**; use `/astralparty dump` afterwards to check the `SIGN` group's `sign_active_cooldown_end` and `sign_active_lock_*`.

### Content & Balance
- **The Ninja Star's bonus condition is relaxed to "any ranged/magic damage dealt to a target"**: it used to additionally require "a damage effect card has been used" (one of Monster Laser / Monster Brick / Orbital Strike / Directional Blast active on you, or the hit itself being the Living Page's spell damage), which meant **plain arrows, thrown projectiles and linked-mod spells** never received the "target's Mark layers" bonus. Now simply wearing the Ninja Star and dealing ranged/magic damage to a target grants a bonus equal to the target's Mark layers (the modifier is only ever evaluated inside the spell-damage chain, so "reaching the check" already means "this hit is spell damage"). The tooltip and handbook entry had that prerequisite removed to match. ⚠️ Piercing Gun (`PIERCING_GUN`) has the same condition structure — both its bonus prerequisite and its **target criterion** have since been aligned under the same ruling (see the Piercing Gun entry above).

#### Damage & Resolution
- Fixed the **Living Page's impact damage number being overwritten so spell bonuses were invisible** (reported in play on 2026-09-24 as "the Living Page does not benefit from Mark bonus damage"): the bonus **was always applied** (health loss was correct) - but client damage numbers use **one slot per entity** (`Map<entityId, value>`, where a later packet simply overwrites the earlier one). The spell-modifier chain fires first inside `hurt` with **the full damage including the bonus**, and the Living Page then sent a second number carrying the **base value** after `hurt`, overwriting the correct one. That second send now happens **before `hurt`**, so it is the final number when there is no bonus and gets overwritten by the chain when there is one - both cases now display correctly. ⚠️ Display only; no damage value changed.
- **The Living Page is now a "hostile-target selector + high-speed flying strike" card instead of a passive spell-damage buffer**: it can only be used on **hostile targets** (hostile mobs ∪ angered neutral mobs; never players, never yourself) - holding the card in your **main hand** opens the target selector automatically (no countdown; putting the card away closes it and nothing is consumed before you confirm), with a **32-block lock-on range that includes vertical distance** (a target straight above you, or down in a pit, is selectable just the same - the range is no longer horizontal-only). Once confirmed, the page **flies at the target at 4/5 of an arrow's speed (2.4 blocks per tick; the distance decides the flight time)**, keeps correcting its course every tick, **always hits and passes through blocks** (no block-collision check at all); its trail is a **continuous glowing particle band** - particles are stamped along every tick's displacement segment instead of once per tick at the sample point, which removes the visible gaps, and the **unexpected dark-green particles were removed**; on impact it deals **2 + the number of Living Pages the Investigator (rin) has already used** and applies **1 Mark layer**. That damage is **registered as spell damage** (new damage type `astral_dice:card_spell`, listed under `minecraft:bypasses_armor` ⇒ the base value **ignores armor and armor toughness**, while protection enchantments and Resistance still mitigate it), so every spell-damage bonus applies - Ninja Star / Piercing Gun / Amethyst Dice / Marker Sprayer / Magic Quiver / the Ninja sign's effect-card damage bonus / Bookmark **all work as before**. The old passive "+2 + used pages to all of your ranged and magic damage for 1:00" behaviour has been **removed**; the impact itself does not enter dice-battle resolution (the same rule as Directional Blast and the Electric Glove's area damage). The impact damage number is now drawn in **spell-damage green** (the same colour as spell-bonus numbers) instead of the plain damage red, and the card is now **pure instant damage that leaves no effect on the player at all**: the old 1:00 "Living Page" effect was removed entirely (no HUD icon, no potion particles - and the Ninja Star / Piercing Gun bonuses now recognise this card by its damage type instead, so they still apply to its hits). While the card round is cooling down, **left-clicking** with the card in hand now shows the same "play count used up! N s of cooldown left" hint as every other effect card instead of staying silent.
- **Damage number display tweaks**: (1) the **spell damage number (grass green) now shows the full damage of that hit** - the original damage plus the spell bonus, rounded to the nearest integer; e.g. an arrow itself dealing 6 with a spell bonus of 4 now floats **10** (it used to float only the bonus, 4, which did not match the health actually lost); (2) **attack damage and spell damage numbers no longer carry a "+" sign** - the value is shown on its own.
- **The Living Page's flight effect no longer blocks the first-person view**: its launch origin moved from the eye position to **1 block forward along the aim direction** (for closer targets it moves forward at most half the distance to the target), and **any particle that would land within 1.25 blocks of any player's eyes is no longer spawned at all** (trail, impact burst and flash alike) - in first person the page now starts flying about 1 block in front of the camera and the white glare no longer covers the screen. The trade-off: against a target **right in your face** (within 1.25 blocks of your eyes) no impact effect is shown, while damage and Mark application still apply as usual.
- **New common config option `allow_firearm_damage` (default `false`) - whether gun/artillery projectiles count as spell damage is now configurable**: the spell-damage module used to **hard-code** the exclusion of military-grade projectiles (gun/cannon/artillery mods and the like) - if the damage type id or the projectile class name contained `bullet`/`gun`/`firearm`/`cannon`/`shell`/`missile`, that hit never counted as spell damage and could not receive any spell-damage bonus. That exclusion is now controlled by the common config `allow_firearm_damage`, and **by default it still excludes them exactly as before** (nothing to set up); setting it to `true` means such projectiles are **no longer rejected by that keyword check** and instead go through the normal scope whitelist like arrows and spells (for example, a projectile that extends the vanilla arrow class will then count as spell damage and can receive spell-damage bonuses). ⚠️ The config is read **at startup**, so a restart is required for a change to take effect.

#### Signs & Skills
- **Charge's fixed playstyle effect re-tuned: with any Charge, sign active cooldowns are capped at 160 seconds and effect-card cooldowns at 20 seconds** (previously a flat "-20% cooldown" multiplier): the **base value** is now capped - sign actives 180 s ⇒ 160 s, effect cards 30 s ⇒ 20 s - and other reductions still stack on top (Weird Dice -50% ⇒ 160÷2 = 80 s with Charge; the Gunsmith's 120 s "Precision" base is below the cap, so it is unaffected). **Countdowns already running are untouched**; only newly started cooldowns use the new numbers. The old percentage constant and its entry point were removed (the shared library dropped the constant and bumped its version).

- **The Living Page's "chained play" now has a hit requirement**: its play-count +1 is no longer granted unconditionally when the card is used - it is granted **only when the target already had 3 or more Mark layers before the hit**, so starting from 0 layers the **fourth** hit is the first to trigger it (the layer applied by the hit itself does not count towards the threshold). The accumulated value still obeys the global rule: **a single round is capped at 9 plays**.

- **The Slime Sign's active skill "Healing Slime" is now a target-selector skill**: pressing the active key opens target selection - aim at any player (**right click = use it on yourself**); once confirmed: (1) the target gains **3 healing layers + instant healing** (it used to be "yourself" - it now follows the selected target); (2) centred on **the target**, players/pets/rideables within 16 blocks receive instant healing; (3) hostiles in the same range receive Slowness (1:00) (these two used to be centred on **you**); cancelling or letting the 30 s window expire consumes **no cooldown and hands out no Fan chip card**. The passive "Cell Division" (+1 healing layer when damaged, active cooldown -10 s) is unchanged.

#### Items, Chips & Trading
- **The four "usable on others" effect cards are now "hold the card to pick a target"**: **Express Delivery**, **Luxury Feast**, **You Have I Have** and **Berserk**. Holding the card in your **main hand** opens the target selector automatically (with **no key press**), and **the selector closes the moment the card leaves your main hand** (moved to the off hand or the inventory, dropped, or swapped for another item); on top of that this mode has **no countdown at all** (unlike signs, whose selection session still keeps its 30-second window). The card **only takes effect and is consumed on confirm - closing the selector consumes nothing**; the controls are the same as for signs: left click confirms, right mouse uses it on yourself, sneak + right click or J cancels, and **after a cancel the card will not reopen the selector while it stays in your main hand** (a suppression latch - put the card away and hold it again to re-arm). The range is unified from the old "within 5 blocks under the crosshair" to the card's selector radius (16 blocks by default); **Berserk can now only target players or yourself** (no longer other mobs); You Have I Have still cannot target yourself (right click only reports that the skill cannot be used on yourself and keeps the selector open). The old "sneak + right-click another player" path has been removed.The card tooltips are now **two lines**: the first line is the short usage line ("Left click to use on another player, right click to use on yourself" - You Have I Have cannot be used on yourself, so it only carries the left-click half) and the second line describes only that card's own effect, with no more mixing in of gestures or consumption rules.
- **The bounty reward pool no longer offers the Living Page or the Fate Guidance card, nor the new Blessing Talisman and Misfortune Talisman**: all four are **exclusive effect cards**, and **exclusive effect cards never enter any bounty pool** — they may only be handed out by their own sign ("Blessing Talisman" and "Misfortune Talisman" come only from the Fengshui Master Sign: the dice-1 / dice-6 passives and the active "Baize's Blessing"), so the random card pool and the bounty pool never provides them. Both release lines' bounty reward pools had the **two cards that were already in the pool** removed outright (the two new ones were never in it) — the bounty pool no longer rolls or redeems them, and every other non-exclusive reward and card is unaffected.
- **The exclusive talismans "Blessing Talisman" and "Misfortune Talisman" now sit right after "Fate's Guidance" in the creative tab and the handbook**: both orderings are updated together (the creative tab lists the two cards immediately after "Fate's Guidance", and the handbook entry numbers follow right behind), with the damage effect cards that used to follow them (Monster Laser / Monster Brick / Orbital Strike / Directional Blast / Living Page) shifted back accordingly.

#### Text & Handbook
- **The Living Page's description is now a single sentence, its damage number is coloured properly, and its handbook entry was rewritten**: the card tooltip now reads "Aim at a hostile target: deals §e<live value>§7 spell damage and applies one Mark layer. When it hits a target that already had §e3§7 or more Mark layers, play count §e+1§7 for this card round". The separate first line ("Use on a hostile target: Living Page") is merged into that sentence, and the flight wording (flies at the target, always hits, blocks do not stop it) was dropped from the tooltip (the handbook still documents it in full). The damage value **updates live** with the Investigator's used pages and no longer renders uncoloured (grey). The handbook entry was rewritten for the new usage (hold to select, hostile targets only, no countdown) and the new threshold rule. The target selector shows this card's skill name as "Living Page". The death messages for the new damage type were added as well ("torn apart by a flying page" / "torn apart by <player>'s Living Page").
- **The 26.1.2 language files are now fully aligned with 1.21.1 / 1.20.1, dropping 3 implementation-detail notes that existed only on the 26.1.2 line**: none of the three is part of the active/passive wording the player gave when the content was created - they are implementation notes: the Energy Recycler chip's "(oversized per-tick movement counts as a teleport and is ignored)" (one in the handbook entry, one in the item description), and an extra first line in the Gunsmith sign's passive, "Active cooldown reduced to 120s" (the passive still works exactly as before, it is simply no longer written into the item description). The cause: the 26.1.2 language file had been synced by "add any missing key" only, and **values of keys that already existed were never rewritten**, so these three stayed on that line. All 805 keys are now **key-for-key identical** across all three lines (1.20.1 / 1.21.1 / 26.1.2) and all three languages (Chinese / English / Japanese); only two **platform** differences remain: (1) the key-category key on 26.1.2 is `key.category.astral_dice.main` (the translation-key format dictated by 26.1.2's `KeyMapping.Category`), while 1.20.1 / 1.21.1 use `key.categories.astral_dice`; (2) the 1.20.1 **Revenge Halberd** list omits the vanilla effects that only exist from 1.21 onward (Wind Charged / Weaving / Oozing / Infested / Raid Omen / Trial Omen). Also fixed the indentation of the `msg.astral_dice.komachi_active_cooldown` line in the 26.1.2 language file (8 spaces -> 2 spaces, matching every other line).

### Bug Fixes

#### Damage & Resolution
- **Fixed the Living Page's first hit dealing too much damage (3 instead of 2)**: the "pages the Investigator has used" counter was incremented **when the card was used**, so the first page's impact counted that page as well (2 + 1 = 3) while the tooltip showed 2 (excluding it) ⇒ display and reality disagreed. Resolution now strictly follows "**deal damage → apply the Mark → then add the page**": the page from the current use only raises **later** hits by +1 - the first one is always **2**, then 3 / 4 / … (while the Investigator sign is worn), and the tooltip matches the actual hit. Consequently: **pages that never land no longer count** (target dies mid-flight, is removed, changes dimension or the projectile ages out).

#### Signs & Skills
- **Fixed angered neutral mobs being unselectable by the target selector** (reported in-game on 2026-09-18): this mod's global rule is "hostile targets = hostile mobs ∪ angered neutral mobs" (single entry point `HostileTargets`), but the selector's selectability test only accepted vanilla's "hostile mob" marker ⇒ an **angered iron golem / wolf / polar bear / bee** was judged an "invalid target" and could not be confirmed (out of step with the mainline rule). The test now goes through that same entry point - the Gunsmith's Weakness Counter (`ENEMY`) = hostile mobs ∪ angered neutral mobs, and the Undercover Detective's Undercover Operation and the Astrologer's Weak Mark (`ENEMY_OR_RIVAL`) = that set plus non-teammate players. The client's crosshair test, the client-side highlight of other selectable targets in range and the server-side confirmation all use exactly the same test (the server stays authoritative). **No** skill's range or effect changes - only the set of mobs that can be selected. **Note**: angered neutral mobs keep their neutral colouring (yellow box / "Neutral" label), consistent with the existing "label matches box colour" rule; damage-dealing effects already counted them as hostile, and the two are now consistent.
- **Fixed each target-selector sign's own confirmation message being overwritten by the generic one**: on confirming a target the server sent the sign's own message and then the generic "Effect applied to X" line right after it, and since the action bar holds a single message with the newest one winning, players **only ever saw the generic text** (the Undercover Detective's, Astrologer's and Game Master's own wording was effectively dead). The generic notice is now sent **before** the effect is applied, so the sign-specific message shows as intended (Game Master: "Brat's Privilege: 1 card and Mouse Shield granted to X").
- **Fixed some signs' active skills losing their "in effect" state early after being offline on a multiplayer server**: the lock deadline was stored as an **absolute time**, while the skill effect's remaining duration **does not tick while you are offline**, so after being away longer than the remaining lock time the lock was judged over and the active skill could be used again too early (most visible on the **Business Sign**, whose Hero of the Village buff lasts up to 15 minutes; the Guardian, Sweeper, Vampire, Boss, Nancy Lu and Great Detective signs share the same mechanism with much shorter durations). The lock timer now **pauses while you are offline too** (in sync with the effect: if the effect's remaining time does not tick, neither does the lock's), and the **ninja's grace window** follows the same rule. Also fixed three checks on the **Nancy Lu Sign** after reconnecting: mobs would target you again while still invisible, the attack-from-hiding bonus and its effect expired early, and your own client stopped hiding your model early.
- **Fixed no button in the ESC (pause) menu being clickable while holding an effect card**: effect cards use "hold to select", and when a screen opens **only sign actives' sessions are cancelled** - effect-card sessions are deliberately kept alive (so pressing ESC merely hides the prompt temporarily and you can keep selecting after closing it), but the old code **cancelled every mouse press** while such a session was alive, so the vanilla pause menu received no clicks at all (the inventory, card screen and chat were affected too). Mouse input is now **always handed back to the screen while a screen is open**: menu buttons work normally and no target is confirmed by accident, and the selection session still continues after you close the screen (the existing "leaving the main hand closes it" rule and "ESC cancels a sign active" behaviour are unchanged).
- **Fixed the scroll wheel being locked while holding an effect card, making it impossible to switch hotbar slots**: effect cards use "hold to select" (holding the card in your main hand opens the target selector by itself), but the old code cancelled scrolling for **every** selection session ⇒ while holding Express Delivery / Luxury Feast / You Have I Have / Berserk / Living Page the wheel did nothing at all and the card felt glued to your hand (you could neither switch slots nor items). Scrolling is now cancelled **only for sign actives (key-opened sessions)**; effect-card sessions **let the wheel through** - one notch switches slots, the card leaves your main hand and the selection ends (consistent with the existing "leaving the main hand closes it" rule; it still will not reopen by itself after a cancel until you put the card away and take it out again).
- **Fixed three pairs of signs that shared one crafting grid, which made one sign of each pair uncraftable**: a sign's result is uniquely decided by its "shape + materials", and the **Fengshui Master / Cult Leader**, **Oasis Queen / Padman** and **Mamushi / Boss** pairs previously shared the **exact same** grid - the game returns only **one** result for a given layout, so **one sign in each pair could never be crafted** (clicking it in a recipe viewer still gave you the other one). Each pair now uses its own material: the **Cult Leader** uses **glowstone**, the **Oasis Queen** uses **cactus** and the **Mamushi** uses **sea lantern** (the Fengshui Master / Padman / Boss recipes are unchanged) ⇒ all six signs craft normally, and recipe viewers match the actual output.
- **Fixed the game crashing the moment you pointed at the Cult Leader Sign** (reported in-game on 2026-09-21): a percent sign (**50%**) in two of that sign's skill descriptions was written in a form the game could not parse while drawing the item tooltip, so it **crashed on the spot** - triggered in the creative inventory, your own inventory, recipe viewers, and **anywhere else that shows that tooltip** (the Fengshui Master Sign and every other sign, chip, card and effect card in the mod were checked line by line and have no such problem). All related text for this sign has been corrected (Chinese and English in sync), and tooltip drawing now has a fallback: **if a percent sign is ever written incorrectly again, the character is simply shown as typed instead of crashing the game**.
- **Fixed four signs' passive descriptions repeating the ability name** (Boss / Fengshui Master / Muscle Detective / Puppeteer): the passive title is drawn separately by the UI, and the body's first line repeated it — so the same name appeared twice in a row. The duplicated prefix is now removed (Boss's condition line reads "While having stacks", same meaning).
- **Three crafting recipes were adjusted (2026-09-23)**: (1) the **Fight Poison with Poison** effect card's shapeless recipe was simplified from "suspicious stew + red mushroom + rabbit's foot + star plate" to "**red mushroom + star plate**" (the stew and the rabbit's foot are gone); (2) the **Cult Leader** sign's filler material changed from **glowstone dust** to **glowstone**; (3) the **Mamushi** sign's filler material changed from **prismarine shard** to **sea lantern**. The last two only swap a filler material, so the shape, tier and output stay the same (the crafting table and recipe viewers show the same thing).
- **Reworked four behaviours of the Sherry sign's "Strong-arm Throw" active**: (1) the landing damage is now **spell damage** - it used to settle as a **player melee attack**, which dragged it into the dice battle (eating dice damage) and triggered melee-damage related chips; it now goes through this mod's spell damage type `astral_dice:card_spell` and shows a **spell-coloured** damage number. (2) **Targets behind walls are no longer pulled out** - a candidate must be **line-of-sight reachable**; anything occluded by blocks is not thrown. (3) **The landing spot is "crosshair first, automatic fallback"** - the ground or water hit by the crosshair ray within **1-6 blocks** is used as is; aiming **further away or at the sky** throws the target onto the ground **6 blocks in front** instead; if that spot is **blocked by cover or tall blocks** (the path from your eyes is occluded, or there is less than 3 blocks of headroom above its surface), it **steps one block closer at a time** and retries; only when **every spot from 1 to 6 blocks ahead is unusable** is the cast refused with an action-bar hint, which **costs nothing** (no cooldown, no charge, The tooltip now reads "hurl every hostile target within 12 blocks to a spot 1-6 blocks in front of you" (no longer "the ground your crosshair points at"). (4) **The thrown target's AI stays frozen for 2 seconds after landing** - the landing spot is right in front of you, and restoring AI immediately lets it strike back and even kill you; its current target is cleared when it unfreezes.
- **Tightened the "passing by" range check for the Shooting Star chips and the Hanna sign**: the old check treated a single three-axis inflated box (`getBoundingBox().inflate(radius)`) as a hit, whose vertical tolerance reached "feet -3 … +4.8" - **wider than the horizontal one** - so **standing on a 4-block platform still hit mobs and players on the ground** (measured in-game: +4 accepted, +6 rejected). It is now a two-stage check of a **horizontal cylinder** (horizontal distance <= 3 blocks) plus a **same-height window** (feet height difference <= 2 blocks), and "nearest" is picked by horizontal distance so the threshold and the ordering share one measure: steps and jumps (about 1.25 blocks) still trigger it, while platforms or pits more than 2 blocks apart no longer do.

#### Items, Chips & Trading
- **Fixed chip slots occasionally not increasing when a dice is equipped** (it only appeared about a second later, if at all): the "equip a dice → immediately gain the matching number of chip slots" step never actually took effect - the chip bar was only filled in by a once-per-second fallback check, so at the moment you equipped the dice (or the instant you opened the accessory screen) it still showed 0 slots and only appeared a second later, which read as "sometimes it doesn't increase"; quitting within that second even saved 0 as this character's chip-slot count. Equipping a dice now grants the chip slots **immediately**, according to the dice's tier and star level, and the count is reconciled again on **entering the world / reloading data packs / respawning after death**; the chip-slot count is now declared outright by this mod instead of being adjusted by relative increments, so **leftovers in old saves, an accessory inventory reset by an admin or a lost sync** all recover to the correct size within a second - no more "it should be 2 but stays 0" or "the count keeps growing". Swapping dice **never** ejects chips you already placed because of a momentary empty reading (an occupied bar keeps the slots it needs until you take the chips out yourself).
- **Fixed a box glyph appearing in the middle of multi-line card descriptions (talismans included)**: vanilla only splits a line when the tooltip has to wrap; when it fits, the whole string is drawn as **one line** — so a newline used for line breaking was rendered as a **missing-glyph box** (and whether it showed up depended on screen width and mouse position, making it look random). Values are now split per line before being added, so multi-line descriptions never show a box.

### Installation Requirements

- ✅ **This version bundles the StarEngine Lib dependency inside the mod — you no longer install it separately**: the mod jar carries its own copy of `starengine_lib` (embedded under `META-INF/jarjar/`) which the loader picks up at startup, so all you have to do is drop the mod jar into your `mods` folder.
- ⚠️ **Do not keep a standalone `starengine_lib-*.jar` next to it**: when the loader de-duplicates by modId it **prefers the copy in the `mods` folder and discards the embedded one** ⇒ if yours is an **older** version it shadows the bundled library (showing up as `NoSuchMethodError` / `NoClassDefFoundError`). If you installed the library manually before, please delete it.
- **Bundled version = `1.0.3`, compatible range `[1.0.3,2.0)`** (the same range declared in `mods.toml`): the library is still a **required** dependency (a large part of this mod's shared implementation has lived there since 1.3.0) — it is simply shipped together with the mod now.
- Library source repository: <https://github.com/merlin-kitsune/starengine_lib>.

## 2.0.0-SNAPSHOT.5

### Content & Balance

#### Signs & Skills
- **The Astrologer / Undercover Detective / Gunsmith signs' target selection is now a "pre-gate": pressing the active key only opens the selection session, and every other feedback is deferred until the target is confirmed**: previously the key press **immediately** ran the rest of the original flow - dealing the Hand Fan (Large/Small) effect card and firing the sign-active response event (the Astrologer and Undercover Detective showed the default "<sign>: Active skill started!" message, the Gunsmith showed "select a hostile target to apply Broken") - and cancelling the selection or failing to confirm within **30 seconds** did not take any of that back (a free effect card plus an "activated" message with nothing actually happening). Now the key press **only** opens the target-selection session (the window still comes from `GameplayConstants.SKILL_WAIT_SECONDS` and is not hard-coded), and the card, the active-skill response message, the player-level cooldown/lock, the Current Core Charge and the skill effect are **all** deferred until **a legal target is confirmed** - the release writes the cooldown and Charge at that moment, and the recovery point then deals the cards and posts the sign-active response event; cancelling / timing out (window unchanged) / the session being replaced by a new one / logging out / dying clears the pending record, so that active counts as "not used": no card, no message, no cooldown, no Current Core Charge. The Gunsmith's "select a hostile target to apply Broken" prompt now fires when the **session starts** (on the key press) instead of on the post-confirm response event (which would otherwise ask you to pick a target after Broken was already applied). Every sign outside these three and the effect cards are unchanged (both loaders).

### Bug Fixes

#### Signs & Skills
- **Fixed the 1.21.1 build crashing while loading the mod (never reaching the game)** (diagnosed in-game on 2026-09-17): after the "pre-gate" rework of the Gunsmith sign's target selection, `MosesSignItem` no longer registers any event-subscriber method, yet the class still carried the loader's automatic-subscriber annotation — on 1.21.1 NeoForge a class annotated as a subscriber with **no** subscriber method throws during **mod construction** (`class … has no @SubscribeEvent methods, but register was called anyway`), which escalates to `Failed to register automatic subscribers` → `Failed to wait for future Mod Construction` and makes the whole mod refuse to load (the symptom is a startup that stops at a failed `Mod Construction`, unrelated to gameplay). The stale annotation is removed, with a comment recording that this class **must not** carry a subscriber annotation again (regression guard); the equivalent dead annotation on the 1.20.1 side was cleaned up as well (Forge does not throw in this case, so it never surfaced there, but it was just as dead). Verified after the fix: a cold 1.21.1 launch enters the world normally.

## 1.2.1-hotfix


## 1.2.1

### New Content

- **Added the `/astralparty` admin debug command (4 subcommands + 2 aliases, OP permission level 2 only)**: `cleareffect` clears **all 33** effects of this mod; `clearcardeffect` clears only **the effects applied by effect cards** (= `EffectCardPeriod`'s "effect pending" registry `EFFECT_PENDING_SOURCES`, 9 of them - the sources of the play lock's condition ③); `resetcardlock` resets the play lock's **play count** (including every "once per round" flag) and **play cooldown**, and its aliases `resetcardcolddown` (the original wording) and `resetcardcooldown` (the correctly spelled one) **share the very same implementation** as the main literal; `dump` is a **read-only** subcommand: one command dumps the key state as `APDUMP|<group>|<key>=<value>` lines (groups are fixed: `HEAD` / `LOCKRAW` / `LOCKDERIVED` / `SIGN` / `EFFECTS` / `PENDING`), through both channels - the player's chat and `latest.log` (the latter is what automation reads), with no colour codes in any line (a § would break the regexes), decimal numbers, `long` ticks and `true`/`false` booleans, one block per player in selector order with a fixed line order inside each block (never relying on any `HashMap` iteration order); **raw values take precedence over derived ones**, and the `LOCKDERIVED` group plus `is_sign_active_locked` are **decision-entry fields** (each such line carries a trailing `assert=forbidden` marker) that **must never be used as assertion anchors**; its whole purpose is to replace the "read-only probe" scripts so the 原生 shell side can regex the log directly. `dump` **changes no state whatsoever** (only getters and `is*` checks; it never emits vanilla or other mods' state). All four subcommands are gated by `requires(src -> src.hasPermission(2))`, are registered and executed **server-side only**, **ship inside the jar**, and have no dev/test-only switch. Their capability is strictly limited to "reset / clear this mod's own state": no resource is ever granted (items, cards, chips, star coins, starlight, healing, max health), no generic "write an arbitrary value" setter exists (there is no `seteffect` / `setcooldown` / `setplaycount` style entry point), the executor is the only default target and a player selector is required to affect anyone else (never implicit), and vanilla or other mods' player state is never touched (such as the glowing applied by a spectral arrow). The target argument is optional (`@a` / player name); a non-player executor with no argument, or a selector that resolves to nobody, gets a readable failure message instead of an exception. Implementation notes: effect removal always goes through the internal channel `ModEffectRemoval` (the external-clear interceptor cancels the removal of every `astral_dice:` effect, so a plain `removeEffect` would make the command a no-op; the internal channel also makes the timer guard forget its `effect_timer_ends` record - without that the guard re-applies the effect verbatim - and clears `undercover_source`), and afterwards the coupled state that is **born and dies with the removed effect** is cleaned up as well (`fate_active_until`, `weak_mark_source`, `sign_ready_type` / `sign_ready_expire`); resource and progress counters such as `healing_points` / `healing_timer_end`, `investigation_stage`, `cursed_sword_*` and `empower_decay_at`, plus the sign lock state `sign_active_lock_*`, are deliberately **left alone** (the lock migrates to a cooldown automatically via the player-level tick). Two read-only entry points were added and kept in sync across both versions: `ModEffects.ALL` (derived from the live view of `DeferredRegister#getEntries`, so new effects are picked up automatically), `EffectCardPeriod.effectPendingEffects()` (deduplicated from the effect-pending registry) and `EffectCardPeriod.effectPendingSources()` / `effectPendingSourceIds()` (a per-entry read-only view of the same registry plus stable source ids, used by `dump` to report each source's own `isActive`); the feedback text uses 8 new lang keys (zh/en × both versions).

### Content & Balance

#### Damage & Resolution
- **Railgun**: lightning damage is now **5 + 50% of the triggering hit's damage (dice-combat final)** (minimum 5; previously it was 50% of the hit with a floor of 5), expressed by the `STRIKE_DAMAGE_BASE` / `STRIKE_DAMAGE_RATIO` / `STRIKE_DAMAGE_MIN` constants and applied through vanilla `LightningBolt#setDamage` (identical in both versions). The lightning's **damage type is now true damage** (`astral_dice:true_damage`, registered in `minecraft:bypasses_armor` → **ignores armor and armor toughness**; Protection and Resistance still apply): vanilla `minecraft:lightning_bolt` is not in that tag (verified against the game's own resources), so a new `EntityThunderHitMixin` swaps the damage source **only for lightning spawned by this chip** (marker set `RailgunBolts`, registered in `RailgunChipItem#strike`), the **hit scope is now restricted to hostile mobs and angered neutral mobs (e.g. an enderman after being attacked)** - the attacker, friendly pets, neutral animals, armour stands and the like are dropped entirely (no damage, no ignition, whereas vanilla lightning hits them all); every other vanilla lightning behaviour (ignition, charged creepers, zombified-piglin/witch conversion, the `onEntityStruckByLightning` event) is untouched; death-message text for the new type was added for both languages and both versions. **Where the scope is enforced (added 2026-09-14 after independent verification)**: the whitelist was moved **from `Entity#thunderHit` up to `LightningBolt#tick`'s target selection** (new `mixin/LightningBoltStrikeScopeMixin`, an `@ModifyArg` that ANDs the whitelist into the original `Entity::isAlive` predicate; the injection point was verified instruction-by-instruction with `javap -c` against both merged jars). The reason: turtles / villagers / pigs / mushroom cows **override `thunderHit` without calling `super`**, so the old implementation - which only cancelled inside `Entity#thunderHit` - never affected them (turtles were still one-shot by `Float.MAX_VALUE`, villagers still turned into witches, pigs into zombified piglins, mushroom cows still changed skin), and neither the `onEntityStruckByLightning` event nor the `CHANNELED_LIGHTNING` ("Very Very Frightening") advancement were bound by the entity whitelist (the advancement receives the same entity list). With the check moved up, non-hostile targets are **removed before the loop is even entered**: no damage, no conversion, no event, no advancement; block ignition, lightning rods and the other world behaviour stay vanilla. Mobs **owned by the lightning's caster** are excluded as well (`OwnableEntity#getOwnerUUID()` == `bolt.getCause().getUUID()`), so an angered tamed pet (e.g. your own wolf) is no longer struck by your own lightning. **The scope's hostility test was aligned with the global two-argument rule (2026-09-15)**: it now uses the context overload `HostileTargets.isHostile(viewer, target)` with `viewer` = the player who called the lightning down (`bolt.getCause()`, written by `RailgunChipItem#strike`), so **players you treat as hostile** (not on your team and having actively attacked the caster) are struck by the railgun lightning as well, exactly like every other area/splash effect (under the old single-argument test players never counted); the degraded overload without a lightning instance has no source player and still leaves players out.
- **Damage effect cards (spell damage) now deal true damage**: the card bonus on a ranged/magic hit is no longer merged into the same damage event (where it was reduced together with the weapon damage by armour, armour toughness and Protection) but is settled separately through `ModDamageTypes.trueDamage(level, player)` - **only the card part ignores armour**, the base weapon damage is unchanged. The area damage of Directional Blast and the Electric Glove was switched to true damage as well.
- **Unified the "hostile target" rule**: a single entry point `combat/HostileTargets.isHostile(Entity)` was added, defined as **hostile mobs (`net.minecraft.world.entity.monster.Enemy`) ∪ angered neutral mobs (`NeutralMob#isAngry()`, i.e. `getRemainingPersistentAngerTime() > 0`)**; all **24 gameplay checks per version** now go through it (the Piercing Gun gate, the area filters of Directional Blast / Electric Glove / the Boss sign splash / Target Chip / Hand Fans, the Investigation Stage bonus, the taunt counterattack, the trigger and kill counters of Cursed Sword / Electric Sword / Smart Watch / Satellite / Flashlight / Adrenaline / Railgun, Lulu's slow, the Hacker's stealth break and passive type, and Bonnie's Key Clue). Previously only the railgun lightning performed the anger check, so **angered wolves / iron golems / polar bears / bees** (vanilla has exactly 6 direct `NeutralMob` implementers and only these 4 are not `Enemy`) were missed everywhere else, while endermen / zombified piglins / piglins are `Enemy` themselves and therefore always did count - and still do **even when calm** (this ruling keeps that behaviour). Five historical checks that bypassed the entry point with the **fully-qualified** `net.minecraft.world.entity.monster.Enemy` were corrected as well (Directional Blast AOE, Target Chip nearest target, the Boss splash, the Hacker's stealth break, Bonnie's Key Clue). The **loot injection pool** (`instanceof Monster` in `LootInjectionHandler`, 0.3% star plate from monster-class mobs) is a drop-pool rule rather than a hostile-target rule and was deliberately left alone.
- **Mark stack cap raised from 16 to 32**: the maximum number of marks (`marked`) is now the **fixed constant** `GameplayConstants.MAX_MARKER = 32` (it used to be the `max_marker` config option, now removed - see the next entry); the single entry point that applies a mark, `MarkManager.apply`, still clamps the effect level to `MAX_MARKER - 1`, so the cap is **32 layers** (the number comes from the vanilla label `enchantment.level.N` and is shown on the **inventory effects-panel label and its hover tooltip only for 2-10 layers (amplifier 1..9)** - at 11 layers and above no number is displayed; the vanilla HUD draws icons only) (identical on both versions).
- **True damage is no longer reduced or swallowed by invulnerability frames**: a new data-pack tag `data/minecraft/tags/damage_type/bypasses_cooldown.json` lists `astral_dice:true_damage` (**neither the 1.21.1 nor the 1.20.1 client-extra resource jar ships this tag file, so this mod's file is its definition**; every entry of both jars' `data/minecraft/tags/damage_type/` directories was checked), so the `invulnerableTime > 10` early-out in `LivingEntity#hurt` no longer applies to true damage (the same check in both versions: 1.21.1 `LivingEntity.java:1190` / 1.20.1 `:1131`). Beneficiaries: the effect-card spell-damage bonus, the Directional Blast / Electric Glove area damage and the Boss sign splash - all of them settle as nested `hurt(true_damage)` and fell exactly inside the 20-tick window vanilla had just written, so the whole amount was dropped whenever `bonus <= lastHurt` (measured: an arrow for 1 plus a laser for +4 landed only 3). **Side effect stated plainly**: the railgun lightning uses the **same** `astral_dice:true_damage` type and therefore pierces invulnerability frames too; `astral_dice:dice_damage` (counterattack injection and the Crimson Die / King Power self-damage) is **not** on the tag and is unchanged.
- **Hostile-player rule (global, user ruling 2026-09-15)**: a player who is **not on your team and has actively attacked you** is always treated as a hostile target (the record lives in the new `combat/PlayerHostilityTracker`, a server-side in-memory static table), so **the Boss sign splash and the railgun lightning (aligned 2026-09-15 with `viewer` = the lightning's source player `bolt.getCause()`; see the Railgun entry) now hit such players with the same effect**; `HostileTargets` gained a context overload `isHostile(Entity viewer, Entity target)` (the single-argument overload keeps its old semantics - players never count), and the Boss splash, the Investigation Stage bonus and the Piercing Gun gate now use it. The record **excludes** this mod's internal area/splash settlement (`DiceCombatEvents.isInternalAoe()`) and counterattack injection (`isInCounterChain()`), and never records self-damage or a non-player on either side; the stance is cleared when a player **dies** (LOWEST, after the saving effects have decided whether to cancel the death), on the death clone and on **logging out** (the records where the player is the attacker and where they are the victim are both dropped; nothing is persisted, so a server restart clears the table).

#### Signs & Skills
- **Boss sign splash moved to the passive and made single-shot**: when a Dice Blessing is triggered while Recharged Energy is at 5 layers, **consume 2** (replacing the usual -1, and those 2 layers are only spent when the splash **actually lands**) and, **immediately after this attack's damage is finalized**, deal **88%** of that damage (**minimum 5**) to hostiles **within 6 blocks of the target (the target included)**. The damage type is now **true damage** (`astral_dice:true_damage` → **ignores armor and armor toughness**; Protection and Resistance still apply) and it still comes with explosion particles and sound (**visuals only**), **breaks no blocks** and hits **no friendlies** (hostile targets only). The **splash never reached the main target** and that is fixed: vanilla `LivingEntity#hurt` writes `lastHurt`/invulnerability from the **pre-dice-combat weapon damage** before the mod's damage event fires, so the splash fell into the "lower damage inside the invulnerability window is dropped" branch and vanished (measured: the main target lost only the 3 melee damage while 5 splash damage disappeared); the main target's invulnerability is now cleared for that one hit, and it takes melee + splash in full again. The old implementation ("active consumes 2 → keeps cleaving every attack, 6 blocks, other targets, for the next Blessing") is gone, and the active skill no longer spends layers.
- **Play-round wind-down rule (user ruling, 2026-09-15)**: a round that did not reach the cap **also enters one 30-second cooldown once all of its effect timers have finished** - the test is "play count below the cap and `EffectCardPeriod.getRemainingBlockTicks(player) <= 0`" (the remaining lock time is derived automatically from the registered "effect pending" sources, with no hard-coded effect list), and the duration reuses the same `ChargeManager.cooldownTicks` basis as hitting the cap. It does **not** void the remaining plays: this branch does not top the count up to the cap, so `isBurstFull` stays false and cards remain playable during the cooldown, with the count cleared when the cooldown expires. The "hit the cap -> enter the cooldown" invariant is unchanged; a cooldown **already running** must not be restarted or extended by cards played during it (otherwise playing later would stretch the cooldown and a continuously playing cycle would never end). The **death path no longer calls `EffectCardPeriod.clearRoundBonuses`** either (none of those keys is `copyOnDeath`, so a fresh entity starts at the defaults), leaving `registerPlay`'s round boundary, `tick`'s round end and the Ninja's grace-period force reset `forceResetRound` as the **only three** call sites - from 2026-09-15 all three share one and the same cleanup list: besides the one-shot play bonus / Candy chip / Satellite chip / living-page cycle accumulator, **the Electric Glove's spell-damage spread armed for the current round (attachment `electric_glove_aoe`) is disarmed inside `clearRoundBonuses` as well** (`ElectricGloveChipItem.disarmAoe`, re-armable in the next round; the call used to live only in `tick` case 1, so the Ninja's grace-period force reset did not disarm it and the two "round fully reset" paths had inconsistent cleanup).
- **Sign active skills are now a three-state machine: ready → locked (in effect) → cooldown → ready**: previously an active skill had only "ready / cooldown", so any active that applies a timed effect started its cooldown the moment it was pressed, the cooldown finished while the effect was still running, and it could be triggered again immediately. It is now split into three states - when a trigger actually **applies a timed effect / its own timer**, the skill enters the **locked (in effect)** state: it may only enter the active-skill cooldown after **every timer this skill applied has finished** (all expiry ticks computed at trigger time taken as `max`, which is the gate's hard upper bound), and while locked **key presses do nothing** and show "%s: active skill is still in effect!" (new key `msg.astral_dice.sign_active_in_effect`); leaving the lock **always starts the cooldown, with no gap**. The test is `BaseSignItem.isSignActiveLocked` (hard upper bound not reached **and** this sign's gate effect instance still present) and the transition out is `endLockAndStartCooldown`. Actives that apply no timed effect and the three targeting standby skills (Haiqing / Bonnie / Moses) behave exactly as before (they still start the cooldown on trigger/release).
- **The 7 signs that lock, and the 9 that do not**: **locking (7)** - Parunan, Jasmine, Misaki, Fanny (**only on the branches that actually apply a timed effect**; a branch that only hands out items does not lock and starts the cooldown directly), Papara, Nancy Lu and Fen; their actives apply a self-side timed effect (or write a self-side expiry tick), so they enter the locked state on trigger. **Not locking (9)**, with reasons: Mimi / Rin / Padman **only hand out cards** (they produce no timer at all); Lulu / Pandaman apply **target-side effects only** (a slow or taunt on a hostile mob does not mean the caster's own skill is still in effect); Haiqing / Bonnie / Moses have **only the 30-second standby window**, which is ruled **not** to count as this skill's timer (the standby is a "waiting for you to pick a target" window, not a skill-effect duration, and the existing design where a miss on timeout costs no cooldown must be preserved, so they never enter the locked state); and Komachi has **no timer whatsoever**, so the dedicated rule in the entry below takes over.
- **Reductions used while locked now accumulate into a pool instead of changing the current cooldown**: a locked active **does not write** `sign_active_cooldown_end`, so "Fate Guidance", "Express Delivery" (Jasmine's passive) and Lulu's -10 s had nothing to modify while it lasted. They now **accumulate into a pool** (attachment `sign_active_reduction_pool`) during the lock and are **deducted in one go when the cooldown really starts** afterwards - **actual cooldown = the actual baseline at cooldown start - the pool** (`effective = max(0, base - pool)`); the pool is then zeroed and `sign_active_max_cooldown` is rewritten to `effective`. The baseline is still written into `sign_active_max_cooldown` **when the lock begins**, so the key every reducer reads and its arithmetic are unchanged (minimal diff). Reductions used outside the locked state behave exactly as before (they still modify the cooldown end directly).
- **Ninja-only rule: the lock follows the effect-card cycle, plus a 1:00 grace backstop**: the Ninja's active "Ninjutsu Combo" applies no timer at all (it only adds +1 to the current play round's allowance), so it **does not enter the cooldown immediately** - instead the **lock follows the effect-card cycle**, and **the cooldown starts at the moment that round's play state fully resets** (`EffectCardPeriod.onRoundFullyReset` → `BaseSignItem.onEffectCardRoundReset`; the reset points are only the two boundaries, `tick` case 1 and `registerPlay`'s boundary block). A **1:00 grace window** (counted from the trigger) additionally applies: if **no effect card at all was played** during it, the play state is **force-reset and the active skill enters its cooldown** (`EffectCardPeriod.forceResetRound` plus the cooldown); once any card has been played, the grace backstop is void and the play cycle is followed instead (the evidence is written to attachment `sign_active_lock_played` in `registerPlay` and **survives the cycle boundary** - `effect_card_play_count` / `effect_card_bonus_plays` cannot be read because both are zeroed at that boundary).
- **Current Core chip: strictly disabled while locked**: while the active skill is locked (in effect), the chip's "spend charge to finish the cooldown instantly" **cannot be triggered and spends no charge**, and it throws the **same** message as the three-state change, "%s: active skill is still in effect!" - the key press is already intercepted by the locked branch of `BaseSignItem.performSkill` (that branch is tested before the cooldown branch), and `CurrentCoreChipItem.tryFinishCooldown` repeats the same test as defence in depth; the chip can finish the cooldown instantly for charge **only in the real cooldown state**, and the skill still has to be pressed again afterwards (existing behaviour unchanged).

#### Items, Chips & Trading
- **Airbag: protection redefined for "ignores invulnerability" lethal damage (void damage excepted)**: the damage stage of `ChipDamageHandler` no longer excludes sources tagged `DamageTypeTags.BYPASSES_INVULNERABILITY` (the old wording was "lethal damage that bypasses invulnerability does not participate"), so `/kill` (generic_kill) and other mods' true damage **are still negated by the airbag**; **void damage (`DamageTypes.FELL_OUT_OF_WORLD`) is the exception** - a void kill has the highest priority and neither the airbag nor the Whetstone's "cannot be felled by a single hit" protection stops it (deliberately filtered by damage type only: the same `bypasses_invulnerability` tag also contains `generic_kill`, so filtering by the tag would make `/kill` unsavable too). The fatal test is now uniformly taken **after absorption (yellow hearts)**: 1.21.1 fires `LivingDamageEvent.Pre` before absorption (decompiled `LivingEntity.java:1789` precedes `:1790-1792`), so the damage is converted with `damage - getAbsorptionAmount()` (floored at 0) before being compared with health; 1.20.1 fires `LivingDamageEvent` after absorption (`:1669-1670` precedes `:1680`) and needs no conversion. The **death-event fallback** is kept (`EventPriority.HIGHEST`, ahead of the Ender Die's death handling): if a kill bypasses the damage pipeline entirely (e.g. something zeroes the health bar directly), the airbag cancels the death and raises health to 1. Everything else is unchanged - it still judges on the final damage, still costs 6 charge and still triggers the 1:00 cooldown, and does nothing when charge is short or on cooldown; the tooltip and Patchouli guide keep the generic "damage that bypasses invulnerability is also negated (e.g. the /kill command)" wording (the void exception is not spelled out there; no text changes in this batch).

#### State, Persistence & Sync
- **Config options trimmed: 5 entries reverted to fixed constants** (the common config now holds 7 entries): `max_starlight`, `max_marker`, `effect_card_cooldown_seconds`, `max_effect_stacks` and `hand_fan_big_range` are removed and now come from **`static final` constants** in `GameplayConstants` (32 / 32 / 30 s / 3 stacks / 16 blocks respectively); the consumers (`StarLightManager`, `MarkManager`, `EffectCardPeriod`, `BerserkCardItem`, `EffectCardItem`, `UnwaveringCardItem`, `FanBigChipItem`, `ModTooltipHandler`) already read those constants, so **values and behaviour are unchanged**. The common config keeps only `config_version`, `give_guide_book_on_first_join`, the three `[event_system]` team switches and the two `[actionbar]` durations. Stale keys left in an existing config file are dropped by the loader (a file older than `CONFIG_VERSION` is backed up to `.bak` at startup); **the config version is deliberately not incremented** - the rule is "bump only when config entries change", so the current version stays 2 (identical on both versions).

#### Text & Handbook
- **Advanced Peripherals**: wording changed from "charge §e-1§7" to "**consume 1 charge**" (tooltip and Patchouli guide alike). The implementation already deducted through `ChargeManager.consume`, so Primordial Core's Empower refund always worked; this removes the misleading wording and records the dependency in code comments.
- **Full sweep of sign and chip descriptions (user ruling: clean everything up)**: covers the tooltips and Patchouli handbook text of all 16 signs and every chip (222 language keys) plus the "sign skills" and "chip list" tables in `AGENTS.md` (76 rows); **only explanatory wording was removed - every value, duration, condition, scope, effect name and crafting ingredient is kept verbatim**. Typical removals - signs: "(the target included)", "(ignoring armor and armor toughness; single-shot, no friendly fire, no block damage)", "(permanent until death or disappearance)", "(Invisibility + Investigation Stage)", "(including yourself)", "(Pandaman, rare)", "(The splash moved to the passive skill - see the next entry.)"; chips/handbook: "(active while equipped, removed on unequip)", ", triggers unconditionally", ", skipping the health check", "(prevents teleport charge farming)", ", including vertical", "(no gain once at or above 6)", "(grants stop once the threshold is reached)", "(you cannot be felled by a single hit)", "(wild mounts and other players pets are excluded)", "(healing points are a player-level resource)", "(no bag breaking, no coin deduction, no bonus)", ":anything below 1 coin after truncation counts as 1", ", not reset", `, so that "only once" holds strictly` and so on (removed in matched zh/en pairs). **Kept**: "(minimum 5)", "(once per cycle)", "(e.g. /kill, void damage)", "(Farmer's Delight only)", "(including armor value; the target's dice and defense-card bonuses still apply)", "(each capped at %s points)" and similar conditions, parameters and examples. The Bonnie/Haiqing trigger wording in both the handbook body and the tooltip was also aligned with the implementation, and the stray unclosed parenthesis `For(§92:00§7):` in the English `tooltip.astral_dice.sign.jasmine_active` was fixed (both versions, both languages). The item name "标记喷罐" (Marker Sprayer) was also unified repo-wide per the user's ruling of 2026-09-15: the AGENTS.md note that had declared "标记喷灌" the correct spelling is void and has been rewritten as the single correct spelling, and the "喷灌" spelling in three source comments (`SpellDamageRegistry` / `ModRecipeProvider` / `MarkerSprayerChipItem`) was corrected (the Chinese display name and lang files already read "喷罐"; the English name `Marker Sprayer` is unaffected).

### Bug Fixes

#### Damage & Resolution
- Fixed the **Ender Die's "damage taken in rain/underwater +40%" being dropped entirely on the dice-combat path**: the old code changed the amount directly in `LivingDamageEvent.Pre` (1.21.1) / `LivingHurtEvent` (1.20.1), but dice combat **overwrites** the event with its own final damage via `setNewDamage`/`setAmount`, so the +40% vanished whenever a blessed player was hit in melee. It is now a **victim-side damage modifier** registered in `DiceCombatModifiers` (a live predicate with no stored state - unequipping the die or leaving the rain/water drops it immediately); the `EnderDiceHandler` HIGH listener is the **single application point**, evaluating it once and recording the multiplier for that damage instance, and the dice-combat path only **carries that same multiplier over** instead of consuming it a second time - so **one damage event applies it exactly once (x1.4)**. The pre-existing cross-version difference in *when* it lands (after armor on 1.21.1, before armor on 1.20.1) is **unchanged**. The **1.20.1 double consumption (x1.96) is fixed**: on that version the curse ratio is captured in `LivingHurtEvent@LOWEST`, i.e. **after** the victim-modifier application point (HIGH), so the captured ratio already includes this x1.4 and is applied once more by the dice-combat built-in factor - carrying the multiplier over as well would make x1.96, so it is skipped when `dice_curse_ratio > 1`; 1.21.1 captures in `LivingIncomingDamageEvent` (before the application point), where the ratio carries no such term, so no guard is needed there.
- Fixed the **Electric Glove's 3-block AOE splash using a different damage baseline per version (1.20.1 was higher)**: both versions take "the value of the current damage event" as the AOE baseline inside `SpellDamageRegistry`'s `onHit`, but the **event timing differs** - 1.21.1's `DamageEffectCardHandler` hooks `LivingDamageEvent.Pre` (**after armour and enchantment reduction**), while 1.20.1 hooked `LivingHurtEvent` (**before armour**, `LivingEntity.java:1665`), so 1.20.1 splashed the **pre-armour raw value** and hit harder around armoured targets. Following the damage-event mapping already recorded in `AGENTS.md` (`LivingDamageEvent.Pre` <-> 1.20.1 `LivingDamageEvent`, i.e. after armour), 1.20.1's spell-damage main chain now hooks `LivingDamageEvent` and the type of `combat/SpellDamageContext.event` was synchronised (the reader in `SpellDamageRegistry` now takes the post-armour value from `ctx.event.getAmount()`, matching 1.21.1's `getNewDamage()`); `AGENTS.md` now states explicitly that this chain must **not** be hooked back onto `LivingHurtEvent`. Residual (inherent to the platforms, also recorded in `AGENTS.md`): the baselines still differ when the target has **absorption** hearts (1.20.1 dispatches after absorption, 1.21.1 before), which ordinary mobs never have, so the practical impact is negligible.
- Fixed **1.20.1's damage numbers being practically invisible (a third of 1.21.1's lifetime)**: a floating number's lifetime is advanced once per client tick, but on 1.20.1 it was advanced **three times** within the same client tick - `client/ClientTickHandler` had no phase guard (Forge's `TickEvent.ClientTickEvent` fires START *and* END every tick) and advanced it twice, while the END callback in `client/KeyBindingSetup` advanced it once more; the same `DURATION = 40` therefore lasted only about **13 ticks (0.67 s)**, with the alpha fading to zero across that same window, which players see as "the damage number flashes once and is gone / is never visible at all". That leaves only a ~0.67 s window - an **independent** defect that would be too short even with correct drawing; the **direct cause** of 1.20.1's "damage numbers never appear at all" is the projection defect in the next entry. 1.21.1's counterpart is `ClientTickEvent.Post` (exactly once per tick, i.e. 2 s), so **only 1.20.1 was affected**. The advance now has a **single call site** (`ClientTickHandler`, `TickEvent.Phase.END` only) and the duplicate call in `KeyBindingSetup` is gone. **Measured in game (1.20.1: sword in hand, die equipped, melee attack on a surviving zombie)**: server `send id=... type=minecraft:zombie` -> client `add ... hasEntity=true` -> overlay `draw ... x=432 y=169 alpha=242` (the draw path really runs, and the geometry cull reports `reason=behind_camera` exactly as expected) -> the entry lives **1963-1970 ms over 40 tick calls** (= exactly one per client tick), matching 1.21.1's 40 ticks (2 s).
- Fixed **1.20.1's damage numbers never being displayed (targets straight ahead were discarded as "behind the camera")**: a floating number's screen position is computed client-side with a **hand-rolled world-to-screen projection**, and the 1.20.1 port had **copied 1.21.1's view-matrix formula** `new Matrix4f().rotation(camera.rotation().conjugate())`. The two loaders' vanilla view rotations are **not equivalent**: 1.21.1's `GameRenderer#renderLevel` really does use exactly that expression (`neoforge` source lines 1272-1273), while 1.20.1 builds it as `mulPose(Axis.XP.rotationDegrees(camera.getXRot()))` + `mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180F))` (`forge` source lines 1127-1128), which differs by a **180-degree Y rotation** and a **flipped pitch sign** (1.20.1's `camera.rotation()` is `rotationYXZ(-yRot, xRot, 0)`, whose inverse is not that expression). The copied formula therefore produced a **negative `w`** for a target straight ahead, so the `w <= 0` "behind the camera" branch dropped it on every single frame and the numbers were **never** drawn (1.21.1 is unaffected because its formula matches its own vanilla renderer). The 1.20.1 view matrix is now built exactly like its own vanilla renderer, while the 1.21.1 code is **left unchanged** and annotated so nobody "syncs" it into a regression. **Measured in the user's production pack (auto-spawned zombie 3 blocks straight ahead + a real melee hit with a diamond sword, 5 rounds)**: server `send` 5 -> client `recv` 5 -> `add` 5 -> survives **40 ticks (2 s, matching 1.21.1)** -> the overlay logged `skip reason=behind_camera w=-3.0` **1064 times and `draw` 0 times** (a target 3 blocks ahead always measured `w=-3.0`), matching the derivation exactly. **Re-verified in game after the fix (dev 1.20.1, same auto-trigger: a zombie spawned 3 blocks straight ahead plus real melee hits with a diamond sword over 5 rounds)**: `send` 5 / `recv` 5 / `add` 5, and the overlay logged **`draw` 1042 times with `behind_camera` 0 times** (previously 0 draws / 1064 behind-camera skips), drawing at `x=240` (exactly `guiW/2`, i.e. the target dead ahead) with `y` floating from 159 up to 144, alpha fading 248 -> 121 and a lifetime of **40 ticks (2 s)**, exactly matching 1.21.1. Residuals (inherent to the platform): the view matrix omits the `ComputeCameraAngles` roll (that value only exists on the event object and is not stored on the camera; normally 0), and the FOV uses the raw `options.fov()` value instead of the effective value computed by vanilla's private `getFov(..., true)` (a small offset while sprinting).
- Fixed **the missing Dice Blessing HUD icon (it was only visible in the inventory)**: the blessing used to be applied with the **five-argument `MobEffectInstance` constructor** `(effect, duration, amplifier, ambient, visible)`, which is equivalent to `showIcon = visible` at the bytecode level (both loaders' merged jars disassemble to `iload 5; iload 5` into the six-argument `(...ZZZ)V` constructor) - so passing `visible=false` (only meant to suppress the potion particles) also **hid the HUD icon**, and since the inventory effect panel does not read `showIcon`, the blessing remained visible there alone and players got no on-HUD hint of how long it had left. It now uses the **six-argument constructor** `(..., false, false, true)`, the same "particles off, icon kept" convention as this mod's other status effects (Charge, Empower, Weakness Reveal, Healing, Investigation stage), so the blessing icon and its countdown appear again in the HUD effect bar. Both application points (the attacker, and - when the target also wears a die - that target) are fixed, consistently in both loaders. **Confirmed in game**: after the blessing triggers on the 1.20.1 dev client, the Dice Blessing icon appears in the HUD effect bar in the top-right corner (a white die with red pips, matching `textures/mob_effect/dice_blessing.png`); in both shipped jars that call is preceded by `iconst_0, iconst_0, iconst_0, iconst_1`, i.e. `showIcon=true`.

#### Signs & Skills
- Fixed the **effect-card play state machine locking up permanently** (severe bug reported from play): once the play count reaches the burst cap, if the **cap drops mid-period** - unequipping the Big Backpack / Ninja Star (fixed +1), unequipping the Candy / Satellite chip, or Fate Guidance expiring all lower the cap **in real time** - `EffectCardPeriod`'s "burst is full" test (`isBurstFull`) stays true forever while `tick` returns early because "no cooldown is running" and therefore never clears the play count. The result is that **effect cards become permanently unusable** and the HUD sits on "this round's plays are used up! 0 seconds of cooldown left", and removing any chip or sign cannot fix it (the play count is a player attachment, unrelated to items - which is exactly the "cannot be cleared" part of the report). The invariant is now restored: (1) when `tick` sees "count at the cap but no cooldown running" it **starts that cooldown** as the existing rule dictates ("hitting the cap enters the cooldown"), so the state clears normally after one cooldown; (2) `registerPlay`'s period boundary recognises the same state, so no caller can leave a dead state behind; (3) `getMaxAllowed` gained a defensive floor (an attachment corrupted to a negative value must not collapse the cap to 0/negative, which would make `count >= max` always true). Also, **holding right-click no longer chains card plays**: the client's `MultiPlayerGameMode#useItem` sends `ServerboundUseItemPacket` **no matter what** `Item#use` returns (even the item-cooldown branch returns the packet), so returning fail from `Item#use` cannot stop the server; the fix cancels at the HEAD of `Minecraft#startUseItem` instead (`client/EffectCardUseGuard` + `mixin/client/AstralUseItemGuardMixin`) - one card per press, **the button must be released and pressed again** for a new play, and it only applies while an effect card is held, leaving block placing, eating, bows and other right-click behaviour untouched. The Living Page's "cumulative +1 play per use this period" is now capped as well (it only needs to reach the cap of 9), preventing unbounded growth.
- Fixed **the Ninja sign's active skill "Ninjutsu Combo" still carrying the old play bank and an active-skill source**: it is fully rewritten as a **one-shot** effect - it only calls `EffectCardPeriod.grantBonusPlay(player)` to add +1 to the **current play round's** allowance (attachment `effect_card_bonus_plays`, 0/1, cleared when the round resets), with no accumulation, no carry-over and no persistent state; the old `komachi_extra_plays` attachment, the `GameplayConstants.KOMACHI_EXTRA_PLAYS_CAP` constant and the `ExtraPlaySource` registered for the active skill in `EffectCardPeriod` are **all deleted** (round cleanup is now the single entry point `EffectCardPeriod.clearRoundBonuses`, and listing cleanup items in several places is forbidden). Release now requires three gates: (1) **effect cards are on cooldown** -> not used (new rule); (2) the play cap of 9 is already reached -> not used; (3) this round already received the +1 -> not used; none of them consumes the active skill's cooldown, and each has its own ActionBar message; unequipping the sign **no longer revokes** a granted +1 (which would violate the "cap dropping mid-round" invariant). **This batch adds the three-state rule (see "Content & Balance" entry 4)**: the Ninja **does not enter the cooldown immediately** after triggering - the lock **follows the play cycle** (the cooldown starts at the moment that round's play state fully resets) and a **1:00 grace window** backstops it (if no effect card at all was played during it, the play state is force-reset and the cooldown starts; once a card has been played the backstop is void), so "released successfully" here no longer means "cooldown started immediately". A new `komachicooldown` probe case covers gate (1) on both versions. The ninja's **leftover counter effect holder** `komachi_count` was removed as well (its effect registration, `textures/mob_effect/komachi_count.png`, both language keys and the removal calls on death and on unequipping the sign): the passive counter now lives only in the `komachi_use_count` attachment and is no longer carried or displayed by any effect - the HUD no longer shows the "Ninja Sign Play Count" effect icon (33 effect ids instead of 34); the Magic Tome's `magic_tome_count` is untouched. Both passive counters are now displayed in tooltips: the Ninja sign tooltip gained an "Effect Cards Played: N/3" counter (`tooltip.astral_dice.sign.komachi_effect_count`, reading `komachi_use_count`) and the Magic Tome chip tooltip gained the **same** counter (`tooltip.astral_dice.chip.magic_tome_count`, reading `magic_tome_use_count`) — **two separate code paths reading their own attachments**, with no data shared between them (both languages, both versions). Tooltips are rendered **client-side**, so both attachments are now synced as well (1.21.1 via `.sync(ByteBufCodecs.INT)`; 1.20.1 via `.sync()` plus a `SYNCED_KEYS` entry, 23 → 25 keys) - neither was synced before, so the client always read the default `0` and the tooltip would have **always shown 0/3** (found and fixed by this round's independent verification).
- Fixed the **inconsistent baseline for sign active-skill cooldown reductions (the Gunsmith was over-reduced and Express Delivery could finish a cooldown for free)**: a new player-level record `sign_active_max_cooldown` is written at all **four** places that start a cooldown (`BaseSignItem` and the Haiqing/Bonnie/Moses release paths in `DiceCombatEvents`), holding the maximum cooldown actually used (written **together with** `sign_active_cooldown_end`; after the three-state change the baseline is written **when the lock begins** and rewritten as `max(0, baseline - reduction pool)` when the cooldown really starts - see "Content & Balance" entry 3), and every reducer now reads it - Fate Guidance and Jasmine's Express Delivery passive no longer reduce against a 180-second baseline, and Current Core's "finish the cooldown instantly" pricing reads the real baseline too (falling back to the old behaviour when the record is missing). **Numbers (Gunsmith `ACTIVE_COOLDOWN_SECONDS = 120`; the Weird Die halves it; any Charge gives -20%)**: (1) Gunsmith alone (actual max 120 s): remaining cooldown after Express Delivery **30 s -> 60 s**, after Fate Guidance **30 s -> 60 s**; (2) Gunsmith + Weird Die (actual max 60 s): Express Delivery **0 s (finished for free) -> 30 s**, Fate Guidance **15 s -> 30 s**; (3) Gunsmith + Weird Die + Charge (actual max 48 s): Express Delivery **0 s (finished for free) -> 24 s**, Fate Guidance **12 s -> 24 s**. Two sentinel defects were fixed as well: Lulu's -10 s no longer writes the "no cooldown" sentinel `0` as the end time (it clamps to the current tick instead), and Fate Guidance/Express Delivery no longer treat an **expired** cooldown as active and write a new value (the test changed from `cdEnd > 0` to `cdEnd > now`). **This batch layers the three-state change on top**: while the skill is **locked (in effect)** those three kinds of reduction now accumulate into `sign_active_reduction_pool` instead of modifying the current cooldown (see "Content & Balance" entry 3), and their arithmetic and tests outside the locked state are unchanged word for word.
- Fixed the **stale "standby" timer on signs making active skills never go on cooldown (spammable)**: the cooldown gate previously looked only at the raw timer value (`sign_ready_expire <= 0`), while the timeout clear lived in each sign's own `onCurioTick` - once the sign left the slot (death drops go through Curios `handleDrops`, which never calls `onUnequip`) that tick stopped running, the leftover positive timer kept the gate **permanently true**, and **every** sign active skill for that player stopped entering the cooldown. State and timer are now **separated**: the gate looks only at the state (`sign_ready_type <= 0`), and the standby timeout is zeroed by the new `BaseSignItem.tickSignReadyTimeout(player)` on the **player-level tick** (`event/PlayerTickEvents`, independent of whether the sign is still equipped), which also removes the matching standby prompt effect; the duplicated timeout clear in the three `onCurioTick` implementations (Haiqing/Bonnie/Moses) is gone (`isSkillWaiting` keeps its semantics: standby **and** not yet expired).

#### Items, Chips & Trading
- **Railgun wasted charge when nothing could be hit**: the old flow deducted 6 charge and started the 1:00 cooldown on the attack itself, only checking targets 1 second later - if the attacked target died within that second and nothing else was within 3 blocks, the charge and cooldown were spent for nothing. Charge and cooldown are now **settled only when the lightning actually lands**, and the whole trigger is **void** when no hittable hostile can be found (or the charge was already spent by another chip): no charge consumed, no cooldown started, no lightning spawned. The strike scheduler was hardened as well: due entries are pulled out of the queue before being processed one by one (avoiding a `ConcurrentModificationException` if processing adds new entries), and a single failed strike only logs a WARN instead of breaking the server tick loop.
- Fixed **every 1.20.1 star-plate loot modifier failing** (star-plate injection into chest and mob loot effectively did not exist): Forge 1.20.1-47.4.10 ships **no** built-in `add_table` in `net.minecraftforge.common.loot` (the registry name appears nowhere in the jar, and neither `GlobalLootModifierSerializers` nor `AddTableLootModifier` exists), yet all 13 `data/astral_dice/loot_modifiers/*.json` reused 1.21.1's `"type": "forge:add_table"`, so `LootModifierManager` rejected every one of them (`Could not decode GlobalLootModifier ... Unknown registry key ... forge:add_table`) and `getAllLootMods()` was empty. An equivalent implementation is now provided on Forge's `LootModifier` base and registered as `astral_dice:add_table` (own namespace, no clash with other mods), with all 13 json `type` values updated; the sub-table is deliberately rolled with `getRandomItemsRaw` so the added table does not run the global loot modifiers again (avoiding double modification by downstream modifiers, matching NeoForge's built-in choice). Verified in game: `getAllLootMods().size() = 13`, and 400 rolls of `minecraft:chests/simple_dungeon` yield about 20 star plates (5% each; 0 before the fix), with no decode failures left in the log (the 1.21.1 side is unchanged).
- Fixed **star-light conversion being exploitable for free coins**: `ResourceConversion.starlightToStarCoins` now converts only the part **above the base value** (the floor granted by the Bank Card and friends cannot be cashed out) and pays coins for the amount **actually deducted** (the balance difference across the deduction) - previously `spend`'s deduction was pushed back up by `set()`'s floor, so "0 net cost but coins paid for the full request" happened and a Bank Card holder running Parunan's Cash Out pocketed free coins every 3 minutes. With no real deduction the method returns 0, and Parunan's active skill then **fails as a whole** (returns fail: no active-skill cooldown, no random buff, no skill event) with an ActionBar message.

#### State, Persistence & Sync
- Fixed the **missing Forge version gate on 1.20.1** (environments below Forge 47.4.10 could still load the mod and then hit a mixin error): `mods.toml`'s loader gate previously read `loader_version_range=[47,)` — a floor of only **47.0.0**. Two ranges are now **derived from `gradle.properties`'s `forge_version`**: `loaderVersion` uses the **javafml major-series range** `[<major>,<major+1>)` (currently `[47,48)`), while the mandatory `modId="forge"` dependency uses the **exact range** `[<forge_version>,<major+1>)` (currently `[47.4.10,48)`). **Why the exact range must not go into `loaderVersion` (verified in game on 2026-09-14)**: the javafml language provider's version is the Forge major series (47), not the full version; writing `[47.4.10,48)` there makes FML reject the mod outright with `Missing language javafml version [47.4.10,48) wanted by astral_dice-1.2.1+forge_1.20.1.jar, found 47` (Forge's own `mods.toml` only declares `loaderVersion="[24,]"`). With the exact floor moved to the dependency, environments below 47.4.10 are still rejected during FML dependency sorting (`Missing or unsupported mandatory dependencies: forge`) while valid ones load normally. Verified: the built `META-INF/mods.toml` carries `loaderVersion="[47,48)"` and forge dependency `versionRange="[47.4.10,48)"`; offline, using the exact implementation FML uses for dependency sorting (`org.apache.maven.artifact.versioning.VersionRange`), the old `[47,)` accepted 47.0.0 / 47.3.0 / 47.4.9 (bug reproduced) while the new range rejects all three and accepts 47.4.10 / 47.4.23 / 47.5.0 / 47.9.9, rejecting 48.0.0; **and the 1.20.1 client was launched to confirm the mod loads** (the previous wording failed to load in game — an offline range unit test alone could not catch it). The forge subproject no longer keeps a conflicting `loader_version_range` property.
- Fixed **the 1.20.1 reobf production jar dying with a FATAL at startup (missing Mixin annotation-selector mapping)** and made **Mixin Booster a hard prerequisite**: 1.20.1 production runs the **reobf (SRG-named) jar**, while mixin's `@Inject(method = "...")` / `@Shadow` are **string selectors inside annotations** (Mojmap names) that reobf **cannot rewrite** - so a **refmap** must translate them at runtime, and all three pieces are required: (1) the annotation processor (`annotationProcessor` org.spongepowered:mixin 0.8.5 plus gson/guava/asm); (2) `mixin { add sourceSets.main, 'astral_dice.refmap.json' }`; (3) `"refmap": "astral_dice.refmap.json"` inside `astral_dice.mixins.json` (**without that field Mixin never even loads the refmap**). 1.2.0 had removed the refmap and the annotation processor on the premise that "Mixin Booster remaps Mojmap to SRG automatically", but Booster only supplies `MixinModlauncherRemapper` to remap **bytecode references** and does **not** translate annotation selectors, so the production client died at startup with `InvalidInjectionException ... could not find any targets matching 'startUseItem()V' ... No refMap loaded` (**dev can never show this**: dev classes carry Mojmap names, selectors match directly and the refmap is not involved), i.e. production was guaranteed to crash. All three pieces are restored, and **Mixin Booster is now a hard prerequisite instead of an optional dependency** (`mods.toml`: `modId="mixinbooster"` + `mandatory=true` + `versionRange="[0.1.3,)"` + `ordering="AFTER"` + `side="BOTH"`): Forge 1.20.1's FML has **no Mixin integration**, so without Booster this mod throws **no error at all and every mixin silently stops working** - it must therefore be refused during FML's **dependency sorting**, with FML's native message `Missing or unsupported mandatory dependencies:` (Mod ID / Requested by / Expected range / Actual version). **Load order was ruled out**: ModLauncher loads the booster first and the Mixin subsystem uses it as a Source before our own config is registered, and all 22 mixin errors belonged to this mod while other refmap-carrying mods reported none. **Post-build regression criteria**: the jar contains `astral_dice.refmap.json`, `mixins.json` declares it, and every mixin class in the config has an entry in the refmap (currently 11/11 for 1.20.1); the guard case `scripts/test/mt_loadergate（旧脚本名） reads `AP_LG_MB`/`AP_LG_MB_RANGE`.
- Fixed **three attachment-sync defects that made tooltip numbers read the client-side default 0** (the same root cause as the entry above; found by independent verification comparing every `ModTooltipHandler` read site and its read chain): (1) `rin_pages` (the Investigator sign's "living page damage bonus +N"); (2) `pandaman_max_health_bonus` (the Pandaman sign's "max health gained +N"); (3) `nancy_lu_passive_type` (the Hacker sign's bottom "attack / defense bonus" line - it is read **indirectly** through `NancyLuSignItem.getAttackBonus/getDefenseBonus` rather than by a direct call in `ModTooltipHandler`, which is why it was easy to miss). All three were **unsynced** while every one of those numbers is rendered client-side, so they always showed `0` (the Hacker's passive +3 likewise). All three are now synced the same way: 1.21.1 gains `.sync(ByteBufCodecs.INT)` on each; 1.20.1 gains `.sync()` plus a `SYNCED_KEYS` entry (25 → 28). After the fix, every attachment involved in a tooltip on either version - direct reads and indirect read chains alike - is a synced key, with none missed.
- Fixed the **Investigator / Ninja signs' "effect-card damage bonus" never actually surviving death**, despite both the changelog since 1.2.0 and the code comments in both versions claiming it did: no attachment in the repository was marked as copied on death (`copyOnDeath`) - NeoForge's default is **not to copy on death** (only dimension changes and returning from the End copy) - and 1.20.1's `AstralData.onPlayerClone` returned early in its death branch, so dying reset the accumulated living-page count and the Ninja damage bonus to zero (the tooltip numbers and the spell-damage bonus silently dropped back to their initial values, contradicting the docs and the player-facing changelog). Both versions now match the recorded intent: 1.21.1 marks `rin_pages` / `komachi_damage_bonus` with `.copyOnDeath()`, and 1.20.1 copies **exactly those two keys** in the death branch of `AstralData.onPlayerClone` while every other key keeps the "not copied on death" default (the two keep-sets must stay identical across versions). Note that the death cleanup (`LivingDeathEvent`, which runs on the **old** entity) deliberately does not clear these two keys - the keep logic reads them from the old data - so that convention must be preserved when touching that cleanup (identical in both versions). **The clone copy alone is not enough, however (a high-severity defect found by independent verification)**: under the default gamerule (`keepInventory=false`) death drops the sign out of its Curios slot, and Curios' tick polling then calls `onUnequip` -> the sign's `clearSignData` zeroes those two keys **before** the clone copy runs - so "kept on death" only held when `keepInventory=true` (the test world) or when no sign was equipped at death, while a real survival world still reset them. A second layer was added: `component/DeathPreservedBonuses` snapshots the two values during death cleanup and writes them back on clone (`priority=LOWEST`, i.e. after the copy) and on respawn, the same pattern `ChargeManager` already uses for charge stacks, identical in both versions. One rule was also made explicit (2026-09-15 ruling): **these two bonuses only apply while the matching sign is equipped** - the single entry points are `SpellDamageRegistry#effectCardDamageBonus` (Ninja) and `#livingPageBonusPages` (Investigator), and both damage settlement and tooltip display go through them, so after the sign is dropped on death the accumulated value is kept but grants no bonus until it is equipped again.
- Fixed the **1.20.1 client-side attachment cache leaking across sessions and making tooltips show the previous session's values**: the client cache `ClientAstralData` is a **static field** (it is not rebuilt with the client player entity) while the full sync snapshot only sent keys **present in the server store**, so a leftover value stayed in effect until that key was written again. Measured path: use 5 living pages in world A, then switch to a new world (where the server's `rin_pages` is 0) and the client tooltip still shows +5 (a different failure class from the "unsynced, always 0" bug fixed above: the value is right, but it belongs to the old world). Two changes: (1) `ModNetwork.syncSnapshot` now sends **all 28 synced keys**, falling back to an **explicit default** for keys missing on the server (new `AttachedDataKey#defaultRawTag()`), which covers all three entry points (login, respawn, dimension change) - respawn is exactly the case that used to be skipped because a fresh player store is empty; (2) a new client session hook `client/ClientSessionEvents` clears the cache on disconnect (`ClientPlayerNetworkEvent.LoggingOut`), covering the offline leftover case where the key is never written again. 1.20.1 only (1.21.1 uses native attachments whose client data is rebuilt on world join).
- Fixed **the Ender Die's rescue clearing effects it should not clear (both versions now remove harmful effects only)**: 1.21.1 used `removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM)`, while `EffectCures.DEFAULT_CURES` defaults to **all effects**, so beneficial ones were removed too; 1.20.1's `removeAllEffects()` had the same effect. Both now iterate the active effects and remove only those whose category is `MobEffectCategory.HARMFUL` (identical on both loaders), keeping the existing order of `setHealth(1.0F)` before the removal. The removal goes through `ModEffectRemoval`'s internal channel, so `astral_dice:`-namespaced effects are removed as well, while **this mod's own effects stay protected by the `MobEffectEvent.Remove` guard** - that guard (HIGH) cancels any non-internal, non-forced, non-dying external removal (milk, honey, `/effect clear`). **Added 2026-09-15: the removal whitelist now explicitly adds `GLOWING` on top of HARMFUL** (it stays an explicit "HARMFUL plus the extra `GLOWING`" whitelist and never degenerates to `removeAllEffects()`) - a mark is applied by `MarkManager.apply` **together with `GLOWING` and on the same lifetime**, while `GLOWING` is NEUTRAL rather than HARMFUL, so removing HARMFUL alone left a lingering glow outline, out of step with the guard's same-lifetime rule that the glow must not be cleared on its own while the mark is present. To avoid touching sources outside this mod (vanilla spectral arrows, `/effect`, other mods) the addition **only applies when the player actually carries this mod's mark** (the collection pass runs before any removal, so the test still holds while the mark is uncleared): with a mark present that effect instance is the one travelling with the mark and it goes away together with it.
- Fixed the **priority and the contents of the death cleanup**: the death cleanup in `PlayerLifecycleHandler` dropped from the default priority to `@SubscribeEvent(priority = EventPriority.LOWEST)`, so after a saving effect (Ender Die, Airbag) cancels the death at NORMAL/HIGHEST the player is no longer cleaned up as dead (with the old same-priority race a rescued player could still lose the Glass Die and all counters). The list also lost **23 no-op entries that merely wrote default values (0/false/empty string) to attachments** (the itemised list is in `docs/scan2/P4-state-machines-pools.md（已删除 2026-11-05）`; plus `EffectCardPeriod.clearRoundBonuses`, which likewise only writes four attachment defaults), keeping only calls with a real side effect beyond attachments (static snapshot tables, item data components, effect removal, blocking an effect from being reapplied). Accumulated values stored on **sign item components** are now zeroed on death as well: mirroring the Misaki sword-aura case, Jasmine (`jasmine_atk_bonus`/`jasmine_def_bonus`) and Padman (`padman_atk_bonus`/`padman_def_bonus`/`padman_last_refresh`) are cleared - death drops go through Curios `handleDrops`, which never calls `onUnequip`, so nothing used to reset them.
- Fixed the **wrong Curios parameter binding in curio equip/unequip cleanup**: the official signature is `onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack)` - the 2nd parameter `newStack` is **the stack about to occupy the slot** (`EMPTY` when the player really removes the curio), while the 3rd `stack` is **the curio being removed** (verified instruction-by-instruction with `javap` against both loaders' cached jars: the three-argument bridge in `ICurioItem.onUnequip` passes `aload_3` to `ICurio.onUnequip`, `ItemizedCurioCapability.onUnequip(ctx, X)` forwards to `ICurioItem.onUnequip(ctx, X, getStack())`, and `CurioStacksHandler.loseStacks` passes `ItemStack.EMPTY`). The old code treated the 2nd parameter as the removed item, so (1) on a **swap (A -> B) the slot happened to hold the new stack and the whole cleanup was skipped as "still in the slot"**, and (2) on a real removal `clearSignData` wrote its component resets to the wrong stack (on some paths to the global `ItemStack.EMPTY` singleton). The decision now uses only the two arguments Curios passes (`CurioSlotUtil.isIntentionalUnequip`: empty 3rd argument -> nothing to clean; empty 2nd argument, or one holding a different item than the removed one -> a real removal -> clean; the same item -> a callback caused by a component change inside the slot -> do not clean), and the cleanup target is always **the removed stack** (3rd argument), synchronised across sign `clearSignData`, chip `onChipUnequip` and die `tryRemoveChipBonus`. Known remaining gap (unchanged from before): the player-initiated "destroy curio" path (`CPacketDestroy`) passes the same stack as both arguments and is treated as "do not clean".
- Fixed **Ren's Rulebook being handed out again after the player dies and logs back in**: the handout guard is the `guide_book_given` attachment and it was **not in the "copied on death" set** (1.21.1 had no `.copyOnDeath()` on it; on 1.20.1 the death branch of `AstralData#onPlayerClone` copied only `rin_pages`/`komachi_damage_bonus`), so after death the key fell back to its default `false` on the new entity while the handout is wired to `PlayerLoggedInEvent` - hence **a second copy on the next login** (very visible with the test world's `keepInventory=true`, where the first copy is still in the inventory). That contradicted the rule "handed out once on the player's first entry into the world; never handed out automatically again under any circumstances". Per the user's ruling the key is now kept across death: 1.21.1 gains `.copyOnDeath()` on `GUIDE_BOOK_GIVEN`, and 1.20.1 adds `ModAttachments.GUIDE_BOOK_GIVEN` to the death whitelist in `AstralData#onPlayerClone` (the two versions' keep sets stay exactly one-to-one and now hold **three** keys: `rin_pages`/`komachi_damage_bonus`/`guide_book_given`). The timing (`PlayerLoggedInEvent`), the config switch (`give_guide_book_on_first_join`, read once at class initialisation, so changing it needs a restart) and the rule that the handout checks **only the guard and never the inventory** are unchanged. New regression case for both versions: `GUIDE-BOOK-FIRST-JOIN-ONLY` (probe command `/astralprobe guidebook <tag>` reads `given`/`count`; the case must be **run twice** - a full flow = first entry into the world, a standalone `--phase launch` = logging back in after death - and both runs must read `given=1:count=1`; before the fix the second run read `given=0` and then handed out a second copy). Note the handbook item itself is `patchouli:guide_book`; `astral_dice:astral_guide` is only the book id stored in a data component.

#### Text & Handbook
- Fixed **two pieces of missing information in the English text (out of step with the Chinese and the implementation)**: (1) `tooltip.astral_dice.sign.haiqing_active` read "the first target you hit", dropping the "meets the Dice Blessing trigger condition" requirement that both the Chinese text and the implementation have - the outer `isBlessingTarget` check in `DiceCombatEvents` requires the hit target to satisfy it; (2) the handbook key `astral_dice.guide.entry.fanny_sign.1` said "gain Nourishment (2:00)" while the Chinese adds the "(Farmer's Delight only)" prerequisite (the English tooltip for the same entry already carried "(Farmer's Delight only)", so the handbook now matches it).

## 1.2.0

### New Content

- Added the Charge playstyle infrastructure: icon copied from `images/充能.png` (effect texture `mob_effect/charge.png`); max stacks stored in `GameplayConstants.CHARGE_MAX_STACKS = 20`; with at least 1 Charge stack, sign-active/effect-card cooldowns are reduced by 20%% (via `ChargeManager`, wired into sign cooldown and effect-card cooldown entries; **no defense/armor bonus**); Charge stacks are kept on death (`ChargeManager.preserveOnDeath` before death, restored on respawn); all gain/spend sources go through `ChargeManager.addStacks/consumeOne/removeAll` (both loaders). All 5 charge chips (Warp Engine / Energy Recycler / Electric Sword / Advanced Peripherals / Perpetual Motion) now append a unified "Current Charge" counter to their tooltips (`current stacks / CHARGE_MAX_STACKS`, via `ModTooltipHandler.addChargeCounter` → lang key `tooltip.astral_dice.chip.charge`) (both loaders).
- Sign-active ActionBar feedback refactored: a dedicated response event `SignActiveTriggeredEvent` was added, and signs register their own prompts in their sign classes — Komachi (play count +1 and remaining), Mimi (new cards and Star Coins) and Nancy Lu (invisibility duration) now have custom texts; Haiqing/Bonnie prompt texts were updated; unregistered signs (Fen, Jasmine, Lulu, Misaki, Padman, Papara, Parunan, Rin) show the default "<Sign>: Active skill started!".
- Target-selection framework + sign-active migration: a generic target-selection framework was added (`TargetSelectionManager` is server-authoritative, with `TargetSelectionAction` / `TargetSelectionRegistry` / `TargetType`), and the sign actives that need a target no longer designate it through the attack action — activating the skill now enters a target-selection mode: aim at a valid target within **16 blocks** and confirm to apply. Cancelling, or letting the **30-second** window lapse, counts as a miss and consumes neither the active cooldown nor Current Core Charge. All three migrated signs go through this path: Astrologer (Weak Mark), Undercover Detective (Undercover Investigation) and Gunsmith (Broken). The radius and the window are fixed constants (`GameplayConstants.TARGET_SELECT_RADIUS = 16`, `GameplayConstants.SKILL_WAIT_SECONDS = 30`); on a successful apply the player-level sign cooldown starts through the unified `WeirdDiceHandler.signCooldownTicks` entry (Weird Die -50%% and Charge ramp included) and the Current Core chip is credited via `CurrentCoreChipItem.onActiveSkillUsed` (both loaders).
- Card inventory screen: the red locked warning during a Dice Blessing moved from the top to the bottom of the screen, outside the selection area.
- Card inventory screen: background texture now switches by die star level (0-3), with `getStarLevel()` exposed on the menu (synced to 1.20.1, feature parity across loaders).
- New "Nether Star Die": a brand-new exotic T4 tier (`astral_dice:dice_t4`), upgradeable from any T3 die (Netherite/Crimson/Ender via the `dice_t3` tag) — 4 Nether Stars in a cross around it (`" N " / "NDN" / " N "`, N=Nether Star, D=T3 die); chip slots = 4+s (0★4/1★5/2★6/3★7, one more than T3); card slots and cost points are always configured as the top 3★ tier (12 card slots / cost cap 6 per side, via `DiceCurioItem.configStarLevel`, while the menu persists the actual star); each star level grants +2 attack and +2 defense (+4 armor via transient attribute modifiers refreshed by `NetherStarDiceItem`); the item has a permanent enchanted glint (`isFoil` always true) (both loaders).
- New "Ender Die": same tier as the Netherite Die (`astral_dice:dice_t3`), upgradeable from it (ZYZ/YDY/ZYZ, Z=Ender Pearl, Y=Eye of Ender, D=Netherite Die); lethal damage triggers one totem-of-undying effect (revive to 1 HP, clear all effects, Regeneration II 0:45, Absorption II 0:05, Fire Resistance 0:40 — matching the vanilla totem, with the totem particles/sound/held-up animation using the Ender Die icon), followed by a 5:00 cooldown (via `EnderDiceHandler`, cancelling `LivingDeathEvent` and attached to the player); after the Ender Die's own totem effect or a vanilla Totem of Undying triggers, it attempts to teleport to safe ground within 16 blocks (no air/water-surface/boat destinations, and no teleport while the player is in water), with ender particles and a teleport sound; the vanilla-totem path does not start the Ender Die cooldown; while equipped, damage taken in rain/underwater (`isInWaterRainOrBubble`) is increased by 40%% (applied after final reductions in `LivingDamageEvent.Pre`) (both loaders).
- New "Amethyst Die": same tier as the Diamond Die (`astral_dice:dice_t2`), upgradeable from it (AAA/ADA/AAA, A=Block of Amethyst, D=Diamond Die); ranged/magic attacks also roll the combat die (1-6) and add its roll as damage (settled through the `SpellDamageRegistry` spell-damage modifier chain, sharing the whitelisted scope — arrows/throwables/vanilla and linked mod magic — with the spell-damage effect cards), without triggering a Dice Blessing or consuming card durability (both loaders).
- New "Crimson Die": same tier as the Netherite Die (`astral_dice:dice_t3`), upgradeable from it (YJY/JDJ/YJY, Y=Nether Wart Block, J=Crimson Fungus, D=Netherite Die); high combat-die rolls (4-6) are 50%% more likely (weighted: faces 4-6 ×3.0, P(high) 50%%→75%% (a relative +50%%, matching the wording), applies to attack rolls and player defense rolls), but rolling a natural 1 immediately deals 6 damage to you (dice-damage type, the same source as King Power's self-damage) (both loaders).
- New "Weird Die": same tier as the Diamond Die (`astral_dice:dice_t2`), upgradeable from it (CJC/JDJ/CJC, C=Twisting Vines, J=Warped Fungus, D=Diamond Die); sign active-skill cooldowns are halved, but low combat-die rolls (1-3) are 50%% more likely (weighted: faces 1-3 ×3.0, P(low) 50%%→75%% (a relative +50%%, matching the wording), applies to attack rolls and player defense rolls) (both loaders).
- New "Netherrack Die": same tier as the Golden Die (`astral_dice:dice_t1`), upgradeable from it (NNN/NTN/NNN, N=Nether Brick, T=Golden Die); mining Nether ores (quartz/gold/ancient debris) has a 30% chance to drop a Star Coin and 5% to drop a Star Plate (at most one per block, plate checked first), and piglins stay neutral to the wearer (via `PiglinAiMixin`, treated as wearing gold armor) (both loaders).
- New "Obsidian Die": same tier as the Diamond Die (`astral_dice:dice_t2`), upgradeable from it; grants 3 base defense (+6 armor via attribute modifier, 1 defense = 2 armor) and reduces fire damage taken (vanilla `is_fire` tag) by 70%; being in the `dice_t2` tag it can craft the higher-tier Netherite Die (both loaders).
- New "Emerald Die": same tier as the Diamond Die (`astral_dice:dice_t2`); while equipped, villager trades are paid with Star Coins instead of Emeralds at a 20% discount (rounded down, minimum 1); recipe = GPG/PDP/GPG (G=Emerald Block, P=Star Plate, D=Diamond Die) (both loaders).
- New "Glass Die": same tier as the Golden Die (`astral_dice:dice_t1`); combat cards always roll their maximum (random cards only: Medium/Large/Epic/Meito/Defense; fixed cards Shadow Strike/Charge/Full Power keep their side effects), but dying destroys this die and all of its equipped cards; recipe = GGG/GTG/GGG (G=Glass, T=Golden Die) (both loaders).
- New "Gunsmith Sign" (Moses, epic): Weakness Insight — gain 1 layer (max 4) after any source of dodging/counterattacking (at most once per target) or after attacking a Broken target; each layer gives +1 attack/defense and raises the minimum dice roll by +1; one layer is removed when a Dice Blessing ends. Active "Weak Counter" — opens the target selector (pick a normal hostile within 16 blocks, 30-second window) and applies Broken (2:00) on confirmation; cancelling, timing out, or a target that already has Broken consumes no cooldown, and Passive "Precision" reduces the active cooldown to 120s. A Broken target's dice can only be 0 and it is dodged by the Gunsmith; after dodging the Gunsmith automatically counterattacks (including Weakness Insight attack). The tooltip merges the two passive sections (Weakness Insight/Precision), moves the Broken effect description into the active description, and places the counter at the very bottom. Recipe = GPG/TCT/PZP (G=Crossbow, P=Star Plate, Z=Diamond Die, C=Blank Sign, T=Block of Redstone); icon taken from images/枪匠立牌.png (both loaders).
- New "Pandaman Sign" (rare): Passive "Good and Bad" — using Hamburger grants 2 max health (up to 100, cleared on unequip); using Hamburger or Chocolate Cake gives friendly players within 8 blocks 2 healing and 1 Healing Point; while equipped, counterattacks add damage equal to missing health when not at full health. Active "Devour" — gain one random healing card (Hamburger/Chocolate Cake/Luxury Feast) and apply Taunt (1:00) to all hostile targets within 16 blocks; taunted targets trigger a counterattack when they attack the taunter (using the counterattack damage formula, no Counterattack layers consumed). New Taunt effect: the target can only attack the player who taunted it. Recipe = WHW/HCH/BDB (W=White Concrete, H=Black Concrete, C=Blank Sign, B=Star Coin, D=Die); the tooltip shows Health Gained and Healing Point counters at the bottom; icon from images/肉弹战车立牌.png (both loaders).
- Added first-join rulebook option: new config entry `give_guide_book_on_first_join` (default `true`) backed by a GameplayConstants field; when enabled, players receive the Koi's Rulebook (Patchouli guide) on first join, once per player per world (both loaders).
- New Charge chip "Warp Engine" (`warp_engine_chip`, rare): charge +2 and Speed (0:10) after select teleports (ender pearl, the Ender Die's safe blink after its totem, dimension portals and Waystones; portals and Waystones share a 5:00 cooldown, while ender pearl and Ender Die blinks ignore it); recipe = `XXX/WCW/BBB` (X=Ender Pearl, W=Conductive Wire, C=Blank Chip, B=Star Coin) (both loaders).
- New Charge chip "Energy Recycler" (`energy_recycler_chip`, rare): charge +1 per 150 m of **3D travel including vertical** (a single-tick displacement above 10 blocks counts as a teleport/dimension change and is ignored; unequipping clears progress); **movement speed +5%% while you have at least 5 Charge stacks** (a conditional attribute, applied and removed live as Charge rises and falls, and cleared immediately on unequip); recipe = `SHS/LCL/BBB` (S=Flint, H=Piston, L=Conductive Wire, C=Blank Chip, B=Star Coin) (both loaders).
- New Charge chip "Electric Sword" (`electric_sword_chip`, rare): +1 attack per 4 Charge stacks (rounded down); charge +2 after 10 hostile kills (counter cleared on unequip); recipe = `HDH/LCL/BBB` (H=Redstone, D=Diamond Sword, L=Conductive Wire, C=Blank Chip, B=Star Coin) (both loaders).
- New Charge chip "Advanced Peripherals" (`advanced_peripherals_chip`, epic): +4 attack while you have at least 4 Charge stacks; each Dice Blessing removes 1 Charge stack; recipe = `TET/LCL/PPP` (T=Redstone Torch, E=Echo Shard, L=Conductive Wire, C=Blank Chip, P=Star Plate) (both loaders).
- New Charge chip "Perpetual Motion" (`perpetual_motion_chip`, legendary): Charge is topped up to 6 on every Dice Blessing trigger (only when below 6; no gain once at or above) (legendary chip, excluded from the Bountiful reward pool); recipe = `BNB/LCL/GGG` (B=Block of Gold, N=Nether Star, L=Conductive Wire, C=Blank Chip, G=Golden Star Plate) (both loaders).
- New Healing chip "Big Bowl Stew" (`big_bowl_stew_chip`, legendary): after a Dice Blessing ends, all friendly targets within 16 blocks gain the effect — players get +1 Healing Point and restore 2 health; tamed/rideable friendly mobs (pets, horses, pigs, striders, camels) only restore 2 health (Healing Points are a player-level resource); icon from images/大碗炖肉.png (both loaders).
- New Other chip "Member Recommendation" (`member_recommendation_chip`, rare): gain one random card every time a Dice Blessing triggers (the normal random pool, exclusive cards excluded); icon from images/会员推荐信.png (both loaders).
- New Other chip "Bookmark" (`bookmark_chip`, rare): damage effect cards gain +1 damage bonus (uncapped, uncounted; it feeds the same single aggregate exit `SpellDamageRegistry.effectCardDamageBonus` as the Ninja sign's "effect-card damage bonus", applying to Laser/Brick/Orbital Strike/Directional Blast/Living Page spell damage, and tooltips show the boosted values); icon from images/书签.png (both loaders).
- New Other chip "Piggy Bank" (`piggy_bank_chip`, rare): gain 3 Star Coins for every 2 effect cards used (its own counter, independent of the Magic Tome/Ninja sign, cleared on unequip); icon from images/小猪存钱罐.png (both loaders).
- New Other chip "Smart Watch" (`smart_watch_chip`, epic): while you carry fewer than 10 cards, each hostile kill grants one random card (no cooldown and no counter; nothing is granted once you are at or above the threshold); icon from images/智能手表.png (both loaders).
- New Charge chip "Current Core" (`current_core_chip`, epic): (1) gain +1 Charge when you use an active skill (target-waiting signs count it when the wait resolves successfully, not when it times out); (2) while the active skill is on cooldown, pressing the active-skill key consumes Charge based on the remaining cooldown's share of 180 s (one tier per 1/6, rounded up, min 1 and max 6) and **instantly finishes the cooldown** — the skill itself is not cast, press again to use it; if Charge is insufficient nothing happens and a warning is shown. Its tooltip carries the unified "Current Charge" counter; icon from images/电流核心.png; recipe = `UEU/WCW/PPP` (U=Redstone Comparator, E=Lightning Rod, W=Conductive Wire, C=Blank Chip, P=Star Plate) (both loaders).
- New 4 crafting materials (all added to the `astral_dice:materials` item tag and the guidebook "Materials" category, both loaders): "Regeneration Reagent" (`regeneration_reagent`) and "Star Coin Dust" (`star_coin_dust`) use animated textures (Regeneration Reagent 2 frames, Star Coin Dust 7 frames), "Conductive Wire" (`conductive_wire`) is a 10-frame animated texture (the source image's last frame was a loop marker duplicating the first, now trimmed), and all three generate matching `.png.mcmeta` animation files; "Mark Paint" (`mark_paint`) uses a static texture. Icons taken from images/再生试剂.png, images/导电线材.png, images/星币尘.png and images/标记涂料.png respectively. Each has a crafting recipe (both loaders): Regeneration Reagent = Redstone + Slime Ball + Glistering Melon Slice + Honey Bottle (shapeless); Conductive Wire = DLD/DLD/RRR (D=Diamond, L=String, R=Redstone); Star Coin Dust = Star Coin + Nether Quartz + Glowstone Dust (shapeless); Mark Paint = empty/Y/empty, IRI, CGC (Y=Magma Cream, I=Iron Ingot, R=Redstone, C=Copper Ingot, G=Gold Ingot).
- New Charge chip "Electric Glove" (`electric_glove_chip`, epic): using an effect card grants charge +1; while you have at least 4 Charge stacks, using a damage effect card consumes 4 stacks so that the damage also hits other hostile targets within 3 blocks of the target in the same period (at most once per period); the counted damage-card whitelist is Living Page / Laser (hostile) / Brick (hostile) / Orbital Strike / Directional Blast; icon from images/电击手套.png (both loaders).
- New Charge chip "Airbag" (`airbag_chip`, epic): when you take lethal damage, consume 6 Charge to negate it and enter a 1:00 cooldown; it does nothing when Charge is insufficient or the cooldown is running (intercepted by `ChipDamageHandler` at the final-damage stage with the lowest priority so it judges by the **final** damage: Charge is consumed, a sound plays and a warning is shown); **its saving priority is higher than the Totem of Undying and the Ender Die** — as long as you have enough Charge and are not on cooldown, the Airbag always takes over first, so neither a vanilla Totem of Undying nor the Ender Die's pseudo-totem is consumed; like those two, lethal damage that bypasses invulnerability does not participate; icon from images/安全气囊.png (both loaders).
- New Charge chip "Railgun" (`railgun_chip`, legendary): +5 attack while you have at least 6 Charge stacks (a passive bonus that stays active during the cooldown); attacking a hostile target consumes 6 stacks and, **1 second later**, strikes hostile targets within 3 blocks with lightning (lightning damage = 50%% of the damage of the triggering hit with a **floor of 5 points**, applied via `LightningBolt#setDamage` over the default 5.0F, still able to ignite fires and create charged creepers; this lightning is a separate vanilla damage source — it is not added to the damage of the triggering hit and does not trigger Dice Blessing), after which the lightning goes on a **1:00** cooldown (attacking during the cooldown consumes no Charge and strikes nothing; the 1-second delay is driven by a dedicated server-tick queue — vanilla `MinecraftServer#tell(TickTask)` is drained by `managedBlock` within the same tick, collapsing the delay to 0); recipe = `RCR/WBW/GGG` (R = Block of Redstone, C = End Crystal, W = Conductive Wire, B = Blank Chip, G = Golden Star Plate); a legendary chip excluded from the Bountiful reward pool; icon from images/电磁炮.png (both loaders).
- New Charge chip "Primordial Core" (`primordial_core_chip`, legendary): each Charge stack consumed grants 1 Empower stack; each Empower stack gives +1 attack/defense (defense converted to real armor); Empower loses 1 stack every 0:30 and collapses straight to 0 at 1 stack; unequipping the chip clears all Empower stacks; a legendary chip excluded from the Bountiful reward pool; icon from images/原初核心.png (both loaders).
- New Other chip "Whetstone" (`whetstone_chip`, epic): at 50% health or below, +4 attack and -2 damage taken; while your health is above 1, a single hit cannot deal more than your remaining health (so it cannot kill you); icon from images/磨刀石.png (both loaders).
- New effect "Empower" (`empower`, texture `mob_effect/empower.png`, icon from images/赋能.png): a stacking buff, +1 attack/defense per stack (carried by the "Primordial Core" chip, converting consumed Charge into Empower stacks), losing 1 stack every 0:30 and collapsing straight to 0 at 1 stack (via `EmpowerManager`), exposing `addStacks/getStacks/consumeOne/removeAll` (both loaders).

### Content & Balance

- Effect-card play system: the play window is kept (base 1 play + fixed/temporary +1 sources + the Komachi sign's current-cycle +1), and the per-round play cap is restored as a **fixed constant of 9 cards** (`GameplayConstants.MAX_EFFECT_CARD_PLAYS = 9`; `getMaxAllowed` returns `min(1 + bonuses, 9)`) — it is a fixed constant, **not a config option**, so the former `max_effect_card_plays` entry is no longer provided; bonus sources stack but cannot exceed the cap; the effect-card round follows the new definition (a round ends only when all effect progress AND the play cooldown are done).
- Mimi passive rework: +1 Star Coin per battle card gained via crafting or the active skill's returns (rewards/copies no longer trigger); every 25 battle cards returned by the active skill grants a random chip (was: every 25 Star Coins).
- Jasmine passive addition: using an Express Delivery card immediately reduces the active skill's cooldown by 50%% of its maximum.
- Rin active: grants one Living Page, or two if you had none before.
- Bonnie: while hidden during an Investigation stage (Invisibility + Investigation Stage), mobs can no longer target you.
- Nancy Lu active: the consumed battle card is now taken from the main inventory only (ender chest / backpack-like containers no longer count); the attack bonus is at least +2, and a guaranteed +2 applies even when no battle card is available in the main inventory.
- Unwavering: defense +2 → armor +8 (equal to +4 defense in dice battles), moved to an attribute modifier on the effect so both real armor and dice combat apply without double counting; it now **stacks as ruled** (2026-09-13): +8 armor per layer, up to 3 layers, a repeat use adds one layer and refreshes the duration to max(old, 3:00), and a 4th use no longer raises it; the armor modifier scales linearly with the amplifier (1.21.1 uses the `MobEffect#addAttributeModifier` curve overload, 1.20.1 overrides `getAttributeModifierValue`; both are bit-for-bit equivalent to vanilla's default `amount × (amplifier + 1)` and exist to make the scaling explicit), while Resistance stays fixed at II.
- Full Power: durability 2 → 5.
- Cursed Sword recipe: the middle ingredient is now Crying Obsidian instead of the Suspicious Stew item tag; the unused `suspicious_stews` item tag was removed.
- Blue Curse description: armor toughness "0" → "-100%%" (values unchanged).
- Healing: the healing point cap is now fixed at 32 (was max(10, max HP ÷ 2)); Medkit chips no longer restore 2/6 HP on equip (blessing points kept).
- Vitamin Pill: triggers on any crafted/obtained card (was crafting/reward sources only); the Satellite chip's Orbital Strike replenishment now uses the unified card-grant path.
- Satellite third ability: the "play count +1 after using an Orbital Strike" is now once per 1:00 (was once per round).
- Naming unification: Living Page Java identifiers and the effect registry id are unified to `LIVING_PAGE`/`living_page` (item id `effect_card_living_page` unchanged).
- Defense conversion: defense from effect cards/signs/chips is now converted to real armor (1 defense = 2 armor via ARMOR attribute modifiers) and no longer participates in dice-combat defense modifiers — only battle defense cards (range-varying values) remain there. Affected sources: Jasmine (+2 armor per stack, armor cap 40), Padman (-4 to +8 armor), Papara (+6 armor at half HP), Revenge Halberd (+12 armor), Nancy Lu (+6 armor on defensive passive), Fen (+4 armor with Recharged Energy); Resistance no longer adds dice-defense points (its vanilla damage reduction still applies).
- Monster armor-to-defense conversion synced with players: monster defense now uses armor÷2 like players (1 defense = 2 armor); the Piercing Gun chip's target-defense calculation was synced too.
- Piercing Gun recipe: Netherite Scrap → Netherite Ingot (both versions).
- Restored the "Adrenaline - Common" chip (epic) and rolled back the "Adrenaline - High-Grade" (legendary) recipe to an upgrade chain: Common = attack/defense +3 at 50% health or below; High-Grade = +8 with a 20%% dodge chance against a hostile attack while the bonus is active. Recipes: Common = ZXZ/DCD/PPP (Z = Potion of Regeneration, X = Nether Star, D = Wither Rose, C = Blank Chip, P = Star Plate); High-Grade = RZR/ZOZ/PPP (R = Redstone, Z = Diamond, O = Adrenaline - Common, P = Golden Star Plate) (both versions).
- Target chip: after triggering the Dice Blessing, apply 1 Mark layer to the **nearest hostile target** (the old "random hostile within target-chip range" logic and the `target_chip_range` range config were removed; no distance cap).
- Sandwich (Gourmet): max health +12 → +8; removed the "gain 1 Counterattack layer per 1:00 while below half max HP" passive; new: while max HP exceeds 20, gain +1 attack per 4 HP above 20.
- Creative tab dice order adjusted: the Nether Star die now appears immediately after the Netherite die; Glass and Netherrack dice also appear after the Netherite die (both loaders).
- Sign display order adjusted: creative tab and Patchouli handbook now sort by rarity low→high (RARE → EPIC → UNCOMMON in this mod's quality mapping; same-rarity signs keep their existing relative order) (both loaders).
- Text/handbook cleanup merged to both loaders: Moses handbook passive pages merged, integration page 4 (Curse Mark) removed, Pandaman tooltip Taunt recolored blue, the extra blank line between the two Pandaman tooltip counters was removed, and the Gunsmith sign tooltip passive title now shows only “Precision” (removing “Weakness Insight”); this round also unified eight material/chip texts (Regeneration Reagent / Conductive Wire / Star Coin Dust handbook blurbs, Big Bowl of Stew / Bookmark handbook blurbs, Star Coin Dust / Regeneration Reagent / Conductive Wire tooltips) to match the real effects and playstyle terms (“Powder ground from Star Coins” → “An alloy material made from Star Coins”, “conducts current” → “stores and transfers energy”, “(no cap, no counter)” dropped), and all material tooltips are now aligned to the handbook wording as the source of truth (“regenerative power” → “the power of rebirth”), synced to English and 1.20.1. A follow-up full text audit (tooltips and guide entries across signs, chips and cards) then unified terminology and formatting: the Charge / Healing / Star Coin / Mark counters all use “layer” (Charge: Electric Sword / Advanced Peripherals / Primordial Core / Current Core / Electric Glove / Airbag / Railgun; Healing: Medkit / Candy / Friendship Badge / Buffer Shield / Big Bowl of Stew / Vitamin Pill / Lulu sign / Pandaman sign; Star Coin: ATM / Bank Card / Flashlight / Star Coin Hammer / Eight-Sided Dice / Parunan sign), loose phrasings now say HP / max HP / random cards / damage-type effect cards; quotation marks, colons and commas are normalized, stray spaces after `%%` and inside status-effect descriptions are fixed, and the Revenge Halberd multi-line list is re-indented; every colored tooltip/effect description now ends its lines with `§r` (was `§7`, preventing the color from bleeding into the next line); the dead key `tooltip.astral_dice.sign.lulu_healing` (referenced nowhere in code) was removed; the following proper nouns keep their original forms: card names “Attack (XL)/(L)/(M)” and “Defense (XL)/(L)/(M)” and “Attack XL” (the Great Detective’s guide entry and random-event text follow), chip names (Cutter Blade Chip / Cutter Chip / Medkit - Complete / Medkit - Emergency / Sandwich - Gourmet / Delicious / Basic / Adrenaline - High-Grade / Common / Moto Helmet - Basic), “Marker Sprayer” (the original Koi Party proper noun, kept as-is), and the Vampire sign’s “treated as both full HP and half HP” (the original Koi Party wording, kept rather than rewritten as 60%%/50%% thresholds) (zh/en on both loaders).
- Documentation/handbook ruling, continued: handbook legacy phrasings were unified with Chinese as the source of truth, the handbook now notes the single-round play cap of 9 cards, the Berserk entry gained its usage instructions (it must be placed in the card slots before the Dice Blessing, etc.), and the Friendship Badge entry was rewritten to the correct "same healer + target pair, deduplicated within 1 second" wording (both loaders, ZH/EN).
- Fixed the dice tooltips labelling attack-card bonuses as "Dice" and a coloring issue: attack cards (Medium/Large/Epic/Meito) now uniformly read "attack", the range no longer carries a "+" prefix, matching the defense-card and standalone-card tooltip format.
- Dice card-slot balance: the total card slots are now determined by star level only (independent of dice tier) — 0★ = 4 (2 attack + 2 defense), 1★ = 6 (3+3), 2★ = 8 (4+4), 3★ = 12 (6+6); usable slots strictly follow the star level, with no extra hidden usable slots (both versions).
- Dice upgrade recipes now use tier tags for the upgrade base: added four item tags — `astral_dice:dice_t0` (base) / `dice_t1` (golden) / `dice_t2` (diamond) / `dice_t3` (netherite); the golden / diamond / netherite dice upgrade recipe inputs now reference these tags instead of specific items (both versions).
- Removed the Counterattack playstyle/effect: deleted the `counterattack` effect, layers, and the continuous retaliation-target cycle; direct triggers (Gunsmith Broken dodge, Pandaman Taunt attacks) still perform a **single counterattack damage injection** via `DiceCombatEvents.injectCounterDamage`; the Patchouli playstyle page and effect entry were removed (both loaders).
- Effect level badge now uses Arabic numerals and has a raised cap: vanilla rendered Roman numerals (II–X) up to level 10; it now shows an Arabic-numeral badge (e.g., "Healing 3", "Healing 32") up to level 100 (new `EffectRenderingInventoryScreenMixin`; on 1.20.1 `getEffect()` has no Holder wrapper) (both versions).
- Config rewritten and trimmed: common config version reset to 1; the client config was removed; the damage-bonus cap, Living Page cap, sign active cooldown, sign waiting time, all sign numeric tuning, Dice Blessing duration, and Cursed Sword cap entries were removed and are now fixed GameplayConstants values (values unchanged); target-selection signs (Astrologer, Undercover Detective, Gunsmith) use the fixed selection radius and window constants (16 blocks / 30 seconds). Along with the dead event-system chain, the now-inert event-range and maid-targeting options (`event_range` / `event_apply_maid`) were removed (common config version 1 → 2).
- Removed the spell-damage bonus caps: both the Living Page per-use stacking damage and the Ninja sign “Effect Card Damage Bonus” are now uncapped (still reset on unequip); the unused `MAX_DAMAGE_EFFECT_BONUS` and the fixed constants `LIVING_PAGE_BONUS_CAP`/`KOMACHI_DAMAGE_BONUS_MAX` were deleted, and handbook/tooltip text no longer mentions “cap 20/10” (both loaders).
- Friendly/team reward rule: when a player is in a team, rewards/buffs to friendly players still affect only teammates (collected centrally via MC/FTB/OPAC); when the player is not in any team, they affect all online players instead. This is now unified for random event buffs, the Unlimited Bank Card Star Coins, the Investigator sign’s Living Page, and the Truth-Revealed Investigation effect; handbook/tooltip text now notes “all players if not in a team” (both loaders).
- Hostile HP threshold unified: the kill checks of the Undercover Detective sign's "Key Clue" and the Cursed Sword chip changed from "more than 20 HP" to "at least 20 HP" — hostiles with exactly 20 HP (10 hearts) now count (tooltip/handbook text updated to "at least 20 HP" as well) (both loaders).
- Chip rarity standard: a new chip's rarity is now determined by its **icon border colour** (blue = rare / purple = epic / gold = legendary; added as a mandatory rule in AGENTS.md); four chips were corrected accordingly — Member Recommendation and Piggy Bank (epic → rare), Smart Watch (rare → epic), Big Bowl Stew (epic → legendary) (both loaders).
- Charge-chip display order adjusted: Perpetual Motion now sits immediately before the Railgun (the creative tab and the Patchouli "Charge Chips" chapter were reordered together so both views stay in sync; the resulting order is Warp Engine → Energy Recycler → Electric Sword → Advanced Peripherals → Current Core → Electric Glove → Airbag → Perpetual Motion → Railgun → Primordial Core) (both loaders).
- Chip recipe unification (all 59 chips): (1) **the third row always uses the quality material** — rare = Star Coin, epic = Star Plate, legendary = Golden Star Plate; (2) **the second row's centre is always a Blank Chip**; (3) **the second row's two side slots of stream chips follow the stream** — Healing = Regeneration Reagent, Starlight = Star Coin Dust, Mark = Mark Paint, Charge = Conductive Wire; (4) **upgrade chips keep their existing "generic upgrade" recipes** (blue→purple = `LGL/GTG/PPP`, purple→gold = `RDR/DTD/GGG`; L = Lapis Lazuli, G = Gold Ingot, R = Redstone, D = Diamond, T = previous-tier chip, P/G = the matching Star Plate / Golden Star Plate) and are not part of the unification above; (5) base recipes were added for the 10 chips that previously had none (Big Bowl Stew / Member Recommendation / Bookmark / Piggy Bank / Smart Watch / Electric Glove / Airbag / Railgun / Primordial Core / Whetstone), all left-right symmetric and free of Star Coin / Star Plate / Golden Star Plate / Blank Chip / Blank Sign; the Star Coin Hammer's centre slot is the 1.21-only Mace, replaced by an Anvil on 1.20.1 (both loaders).
- No-stream chip display order adjusted: Member Recommendation / Bookmark / Piggy Bank / Smart Watch / Whetstone now sit together immediately after Adrenaline - High-Grade (their relative order is unchanged and every other entry keeps its position; the creative tab and the Patchouli "No-stream Chips" chapter were reordered together so both views stay in sync) (both loaders).
- Primordial Core chip recipe: the centre material of the top row changed from a Nether Star to a Dragon Head (the recipe is now `XHX/WBW/GGG`; X = Echo Shard, H = Dragon Head, W = Conductive Wire, B = Blank Chip, G = Golden Star Plate) (both loaders).
- Whetstone chip recipe: the two side materials of the top row changed from Iron Ingots to Netherite Ingots (the recipe is now `XLX/GBG/PPP`; X = Netherite Ingot, L = Grindstone, G = Flint, B = Blank Chip, P = Star Plate) (both loaders).
- Charge and Empower no longer emit vanilla potion particles: every effect instance is created with `visible=false` (the 5th `MobEffectInstance` argument), so these always-on resource effects no longer plaster the screen with particles; **the icon, stack count and countdown are unaffected** — display is gated by `showIcon`, and only the particle gate is `visible` (verified in both versions' vanilla sources: 1.20.1's `PotionUtils.getColor` skips invisible effects and returns 0 when none are visible, which makes `LivingEntity` spawn no particles; 1.21.1 decides per effect in `LivingEntity#updateSynchronizedMobEffectParticles` via `EffectParticleModificationEvent`, whose default visibility is `MobEffectInstance#isVisible()`) (both loaders).
- Effect rename: the Vampire sign's active status effect is now called 汲取 (was 嘬一口) — a display-name change only: the registered effect id stays `papara_bite`, the texture and all internal identifiers are unchanged, and the active skill name 嘬你一口 is untouched; the English name changed from "Vampire Bite" to "Drain" and the sign tooltip's reference to the effect was updated to match (both loaders, zh/en).
- Event priority cleanup: the Ender Die's rain/water damage amplification was moved to `HIGH` and the Berserk / Weak Mark damage bonuses from `LOWEST` to `LOW`, so all three run before `ChipDamageHandler` (Airbag / Whetstone, `LOWEST`); the Airbag therefore always judges lethality by the final damage, keeping its saving priority reliably above the Totem of Undying and the Ender Die (both loaders).
- Balance: the Empower stack cap is now **10** (was 20, aligned with the Charge cap; it is now decoupled from it). Empower accumulates from the Charge stacks actually spent via the "Primordial Core" chip and stops at 10; each stack still grants +1 attack and +1 defense, losing 1 stack every 0:30 and collapsing straight to 0 at 1 stack (both loaders).
- Balance: the Flashlight chip's "max 1 Starlight per target" is now actually implemented (the description promised it but the code never did, letting players farm Starlight off one target). Granted hostile UUIDs are recorded in the attachment `flashlight_granted_targets` (comma-separated, capped at 256, never evicted) and a target already recorded grants nothing; the record is cleared when the chip is unequipped or the player dies (both loaders).
- The effect-card cooldown now starts only once the play count is **filled up**: `EffectCardPeriod.registerPlay` used to start the 30-second cooldown after every play, but now starts it **only when that play brings the play count up to the cap** (`getMaxAllowed`); below the cap no countdown begins. The window definition is unchanged (a window ends only when **every** effect card's progress and the play cooldown have both finished), and the Candy chip's "once per window" flag is still cleared when the window resets (both loaders).
- The play-count cap now has explicit top priority: every source that adds plays (the Komachi sign's current-cycle +1, the Big Backpack / Ninja Star fixed sources, and the Living Page / Fate's Guidance / Candy / Sky-Searching Satellite temporary sources) can only push `getMaxAllowed` up to `GameplayConstants.MAX_EFFECT_CARD_PLAYS` (9) — **the cap outranks every bonus and can never be bypassed** (both loaders).
- Fate's Guidance: the active-cooldown reduction changed from "halve the remaining cooldown" to **"half of the current maximum cooldown"** (e.g. a 180s cooldown is cut by 90s, computed from the cooldown currently in effect), exactly matching the tooltip wording (both loaders).
- Combat mechanics and conventions: (1) the **Hacker sign**'s active now reveals/unlocks its battle-card bonus on **any attack** (melee / ranged / projectile / magic) that hits a hostile creature or player, instead of melee left-clicks only; (2) the **Floor Cleaner sign** (300 m) and **Energy Recycler chip** (150 m) now accumulate **3D movement including vertical**; (3) **Taunt** is now guarded in code so it can never be applied to players; (4) the **Eight-Sided Dice chip** keeps its accumulated points when Starlight is full instead of clearing them (both loaders).

### Bug Fixes

- Fixed the emerald dice trade list always showing emeralds on the client: the emerald-to-star-coin swap was implemented purely as getter overrides, but the offer packet is encoded on the Netty event loop (`Connection.sendPacket`'s `eventLoop().execute(...)` branch), long after the thread-local swap context had closed - so the client always received the untransformed emerald cost while the server still charged star coins. Offers sent to the client are now transformed at the data level (copy-constructor injection on 1.21.1, rebuilt offers before sending on 1.20.1) without touching the villager's own offers, and offers are re-sent right after a trade so the client's villager XP bar and level refresh immediately (vanilla only re-sends on open/restock/level-up). (Both versions.)
- Fixed the "Empower" effect having no countdown and no visible stack change: the effect instance duration used to be `Integer.MAX_VALUE` (infinite), and the inventory effect panel and its hover tooltip take the displayed duration straight from that value (`MobEffectUtil.formatDuration`) — so the panel always showed an astronomical number that never counted down. It is now "decay interval + 20 ticks of headroom" (`EmpowerEffect.DURATION_TICKS = 620`, `DECAY_INTERVAL_TICKS = 600` shares the same source), so the panel shows a real 0:31 → 0:01 countdown and `EmpowerManager.tick` removes one layer and restarts it just before it would hit zero. The 20-tick headroom is required: the decay must fire **before** the effect naturally expires, otherwise the instance expires first and the stacks drop straight to zero (observed as "stacks vanishing" instead of losing one layer). (both loaders).
- Fixed 1.2.0 charge chips missing from the `curios:chip` accessory slot tag: five chips (Airbag / Electric Glove / Railgun / Primordial Core / Whetstone) had only been added to the `astral_dice:chips` summary tag while the `curios:chip` slot tag was omitted. As the chip slot enables the `curios:tag` validator on 1.21.1, these chips could not be equipped at all (their effects were entirely non-functional), whereas 1.20.1 has no validator and still allowed equipping — an inconsistency between the two versions. The tag is now complete (both loaders).
- Added the missing name keys for the Gunsmith sign's three new effects: `weakness_reveal` (Weakness Insight), `moses_broken` (Broken) and `moses_ready` (Ready: Broken) lacked `effect.astral_dice.*` lang keys, so the raw translation key was shown in the player status bar (comparable `haiqing_ready`/`bonnie_ready` both had keys). Keys are now present in zh/en for both loaders (both loaders).
- Fixed the `PiglinAiMixin` injection signature: vanilla `PiglinAi.isWearingGold` takes a `LivingEntity` in 1.21.1; it was written against `Player`, causing a runtime Mixin apply failure (invalid descriptor) in the modpack — it now accepts `LivingEntity` and applies the Netherrack-die check only to players.
- Fixed missing tooltips on newer dice: Obsidian, Netherrack, Weird, Crimson, Amethyst, Ender, and Nether Star dice were not entering the dice tooltip branch, so their unique descriptions were absent — they are now handled as dice (both loaders).
- Fixed tooltip coloring breaking around translated `%%`/placeholder tokens: any tooltip whose text contains `%%` or `%s` must expand the translation through `translationString` first and then render it as a single `Component.literal` — the vanilla `TranslatableContents.decomposeTemplate` splits the translation into several parts at the format tokens, turning `%%` into a standalone unstyled part (`FormattedText.of("%")`), so a `%` inside a highlighted run falls back to the line's base colour. This round covers the Star Coin Hammer chip tooltip (that line still used `Component.translatable`: measured in-game, the `%` of “30%” rendered gray `(168,168,168)` while `30` was yellow `(252,252,84)`); switching it to `tt()` keeps the whole value run yellow (both loaders).
- Fixed the broken coloring of “Dice Blessing + duration” in every die tooltip: the shared `dice_desc` line no longer places the duration inside a legacy-color range that translation/placeholder handling can split; it is now assembled from independently styled fragments (prefix / blessing+duration / middle / key / suffix), so “Dice Blessing (1:00)” stays fully blue — the duration wording was unified from “60s” to `M:SS` (the constant is formatted to `1:00` on the Java side), matching the blue-time convention (both loaders).
- Fixed in-line “fallback codes” in tooltips being wrong, which discoloured the text after a highlighted value (14 lang keys / 110 spots: Nether Star, Ender, Obsidian, Crimson, Netherrack, Emerald and Weird dice, combat-card star-upgrade hints, sign cooldown lines, …): every tooltip line is rendered through `Tooltip.splitTooltip -> Font.split(component, 170)`, whose defaultStyle is `Style.EMPTY` (`Font.java:328` → `StringSplitter.java:259` → `StringDecomposer.java:114`), so `§r` resets to “no colour = white” and `§7` resets to gray — neither equals the line's own colour, and the previous round's `§7` → `§r` change merely traded a gray bleed for a white bleed. All such spots now follow “fallback code = the line's own base colour code”: `§6` on gold, `§d` on light purple, `§b` on aqua, `§9` on blue, `§c` on red, `§a` on green, `§2` on dark green, `§e` on yellow and `§7` on gray (multi-line values joined with `\n` are handled the same way); the Ender die's “totem cooldown” and “safe teleport” lines are fixed by this (both loaders).
- Removed the potentially misleading “Does not trigger a Dice Blessing” line from the Amethyst die tooltip, keeping only the ranged/magic combat-die description (both loaders).
- Fixed durability numbers on some combat-card tooltips not being colored yellow: medium/large/epic/Shadow Strike/Meito/Charge/defense medium/large/epic still used `Component.translatable`, so the `%s` durability value became an unstyled fragment; they now use `tt()` to expand first and render as one literal, keeping the remaining-uses number yellow (both loaders).
- Added the missing `curios:dice` curios-slot tag for the Emerald Die (previously it could not be equipped into the dice slot), and synced it into the `astral_dice:dices` summary tag (both loaders).
- Death-cleanup adjustments: totem-canceled deaths no longer trigger any cleanup; Misaki loses all Sword Qi stacks on death (tooltip note added); Papara's active effect is cleared on death; Bonnie keeps investigation progress on death (unequip only); Komachi/Rin effect-card damage bonuses survive death; removed the leftover no-reader DamageEffectBonus reset in the death handler.
- Reworked the Komachi sign's active skill into a **current play cycle only** +1 play: the accumulative, cross-cycle "bank" was removed and the same attachment `komachi_extra_plays` now acts as this cycle's flag (0/1), folded into `EffectCardPeriod`'s temporary play sources and cleared when the cycle resets (no longer carried across cycles); it **cannot be triggered while on cooldown** (blocked centrally by `BaseSignItem.performSkill`), and when the play count has already reached the hard cap of 9 or the +1 is already active this cycle the skill is not used and does **not** start the sign cooldown, with dedicated action-bar messages for both cases; the `KOMACHI_EXTRA_PLAYS_CAP` constant changed from "bank capacity 9" to "at most once per cycle" (both loaders).
- 1.20.1 recipe fixes: the "Koi's Rulebook" (patchouli:guide_book) recipe was in the wrong folder (singular "recipe") and thus never loaded — moved to "recipes"; the Cursed Sword chip's generated recipe used the 1.21 result.id format and failed to parse on 1.20.1 — regenerated in the 1.20.1 item format (generation sources fixed in both versions).
- Fixed chip tooltips rendering embedded newlines as box glyphs (Sandwich - Gourmet / Adrenaline - High-Grade / Satellite / Revenge Halberd / Cursed Sword Enigmatic Legacy+ link, etc.): multi-line lang values are now split into separate tooltip lines instead of keeping real `\n` inside a single component.
- Completed item aggregate tags: newly added chips/signs were missing from the `astral_dice:chips` / `astral_dice:signs` aggregate tags — 12 chips (Adrenaline - Regular/High-Grade, Warp Engine / Energy Recycler / Electric Sword / Advanced Peripherals / Perpetual Motion / Current Core, Big Bowl Stew / Member Recommendation / Bookmark / Piggy Bank / Smart Watch) and 2 signs (Gunsmith / Pandaman); both loaders' aggregate tags now contain every chip (55) and sign (17) (both loaders).
- Fixed the `tooltip.astral_dice.chip.smart_watch` color-code count mismatch between zh_cn and en_us (the English string omitted the highlight on "1"); both languages now use aligned coloring (both loaders).
- Fixed the "Investigation Stage" event never triggering on 1.20.1: Bonnie's passive 3 (killing an Undercover Investigation target triggers the Investigation Stage) existed only on 1.21.1 — 1.20.1 lacked the global kill hook `onUndercoverInvestigationKill` (the class also had no event subscription), leaving `triggerByKill` as dead code, so killing an undercover target did not advance the stage. The global kill trigger is now implemented, along with a fallback that clears the `undercover_source` when the effect is removed (1.20.1 only, aligned with 1.21.1).
- Fixed Charge never actually being deducted on a **partial** consumption (only the returned value dropped; the effect's stack count stayed): `ChargeEffect.consume` / `consumeOne` called `addEffect` with a lower-level instance whenever stacks remained, and vanilla `MobEffectInstance#update` **only accepts a higher amplifier** — a lower-level instance merely becomes a `hiddenEffect`, so the visible stack count never decreased. That silently disabled every Charge spend: the Railgun chip (needs 6, while a player usually holds far more), the Current Core (spending Charge to finish an active cooldown immediately) and the Advanced Peripherals (1 stack per blessing). The exact-to-zero path takes the "remove" branch, which is why earlier tests did not catch it. Both methods now **remove the old instance before writing the new stack count** (the same fix already applied to `EmpowerEffect.consumeOne`), and `consume`'s return value matches the real deduction (both loaders).
- Fixed effect icons not using the icon of the item that carries them (convention: an effect texture equals its carrier item's icon, e.g. `misaki_burst` = `misaki_sign`, `cutter_ready` = `cutter_chip`): (1) the Moses sign's `moses_ready` (ready), `moses_broken` (Broken) and `weakness_reveal` (Weakness Reveal) were an exclamation mark, a gray cross and a yellow diamond placeholder; (2) the Astrologer's applied `weak_mark` (Weak Mark) and the Secret Detective's applied `undercover_investigation` (Undercover Investigation) used the generic "mark" image. The five `textures/mob_effect/*.png` files are now the images of `moses_sign` / `moses_sign` / `moses_sign`, `haiqing_sign` and `bonnie_sign` respectively (byte-identical to the matching item textures). The Cursed Sword chip's Blue Curse `blue_curse` **does not use the chip icon** and keeps its dedicated icon (`images/青之诅咒.png`); `pandaman_taunt` was verified to already equal `pandaman_sign` and is unchanged (both loaders).
- Fixed the Gunsmith sign's "Weakness Reveal" passive **never losing a stack** when a Dice Blessing ends: `WeaknessRevealEffect.consumeOne` called `addEffect` with a lower-level instance, and vanilla `MobEffectInstance#update` only accepts a higher amplifier (a lower one merely becomes a `hiddenEffect`), so the stack count never dropped; it now removes the old instance before writing the new stack count (both loaders).
- Fixed "Marked" **disappearing entirely** instead of losing one stack every 60 seconds (leaving a "glowing but unmarked" target): vanilla `LivingEntity.tickEffects` posts `MobEffectEvent.Expired` **before** `iterator.remove()`, so the old higher-level instance is still in `activeEffects` — calling `addEffect` with a lower level there is ignored by `update` and the instance is removed right afterwards anyway, while the companion Glowing effect had already been refreshed for 1200 ticks. The one-stack-lower re-apply is now queued and written at the **end of the next server tick** (the old instance is gone by then, so `addEffect` works normally), refreshing Glowing alongside. The "cancel the removal + `forceAddEffect` in place" alternative was rejected on purpose: 1.21.1's `Expired` implements `ICancellableEvent`, but the same event on 1.20.1 Forge is explicitly not Cancelable, so the two loaders need one common approach (both loaders).
- Fixed the "Healing" effect's panel level not following the healing points down: after the 30-second timer halves them or they are spent, `HealingManager.updateEffect` still called `addEffect` with a lower amplifier, which vanilla ignores, leaving the panel at the old level; a level drop now removes the old instance before writing the new one (both loaders).
- Fixed multi-layer Marks vanishing all at once when they expire on 1.20.1: 1.20.1 had no mark-expiry decrement implementation, so the whole stack was cleared at once; it now decrements by one layer and resets the timer on expiry, and removes the accompanying glow once the stack reaches zero, matching 1.21.1 (1.20.1 only).
- Fixed an unescaped literal percent sign in the Whetstone guide entry (zh/en `50%` → `50%%`): the same class of issue was fixed back in 1.1.3, and this newly added entry missed the escaping again, which showed `Format error` in the guide; corrected now and the language consistency check passes (both loaders).
- Corrected sign/chip texts that contradicted the actual rules or omitted key details: the Vampire sign’s active “Take a Bite” no longer claims to count as “both full and half HP” but as “both ‘HP 60% or higher’ and ‘HP 50% or lower’ (used only for the Cutter and this sign’s passive thresholds)”, and its passive threshold changed from “below half max HP” to “at 50% HP or lower” (the code tests `>= 0.6×max HP` / `<= max HP÷2`; the Chinese wording had dropped the boundary case); the Whetstone’s “damage taken cannot exceed remaining health” is now “a single hit can at most reduce your health to 1 (you cannot be felled by a single hit)”; Big Bowl Stew now distinguishes “friendly players restore 2 HP and gain 1 healing point” from “friendly creatures restore 2 HP only”; the Bonnie / Astrologer / Gunsmith actives now read as entering target-selection mode (pick a target within 16 blocks and confirm within 30 seconds; a cancel or time-out counts as a miss and consumes no cooldown) (the Gunsmith limits it to “normal hostile” targets, the Astrologer notes the Dice Blessing prerequisite); the Astrologer / Undercover Detective guide entries now describe the target selector instead of “the first target of your next attack”; the Current Core tooltip now includes “press again to cast; nothing happens if Charge is insufficient”; the Signboard’s active now reads “(recycled count +1)” instead of the ambiguous `N+1` and marks “incl./excl. exclusive cards”; the Cursed Sword guide now gives the concrete “+16” cap (`CURSED_SWORD_BONUS_MAX`) instead of “up to a cap”, and the attack/defense/Meito guide entries note the “max of 2 rolls”; the Chinese tooltips now carry the qualifiers and prerequisites already present in English and the guide (Electric Glove / Directional Blast / Monster Laser / Monster Brick / Orbital Strike now say “against hostile targets”, Charge / Shadow Strike note their “fixed / during Dice Blessing” conditions) (zh/en on both loaders).
- Added the missing Patchouli recipe pages for 15 items: 11 chips (`airbag_chip`, `big_bowl_stew_chip`, `bookmark_chip`, `current_core_chip`, `electric_glove_chip`, `member_recommendation_chip`, `piggy_bank_chip`, `primordial_core_chip`, `railgun_chip`, `smart_watch_chip`, `whetstone_chip`) and 4 materials (`regeneration_reagent`, `conductive_wire`, `star_coin_dust`, `mark_paint`) had a description page but no `patchouli:crafting` page, so players could not look up how to craft them in the guide (the recipes themselves existed all along and were craftable); each entry now has a `patchouli:crafting` page, taking guide entries with a recipe page from 104 to 119 and closing the gap (both loaders).The 11 chips added in 1.2.0 (6 Charge / 1 Healing / 4 general) were also documented in the guidebook together with a new "Charge chips" chapter (`chips_charge`, parent "Chips", ordered between the Mark and general chapters, with `chips_other` shifted accordingly), so all 55 chips now have a handbook entry (both loaders).
- The guide's "Playstyles" introduction chapter was still the old three-playstyle version (Starlight / Healing / Marks only, with general chips reduced to a single line); it now covers all four: a dedicated **Charge** page was added (a player-level stack resource capped at 20, built up by moving, teleporting, killing and triggering the Dice Blessing; while you have any Charge, sign actives and effect cards cool down 20% faster, stacks convert into attack and movement speed, and the Current Core can spend them to instantly finish a sign's active cooldown). The opening line changed from "Three resources shape your playstyle" to "Four playstyles, each built around its own resource and mechanics", and general chips and teammate combos each got their own page (6 → 7 pages, zh/en and both loaders in sync).
- Fixed the Star Coin Hammer's "whole-bag overcharge": when loose Star Coins were short it used to consume a **whole Star Coin Bag** (counted as 9) without change (1 loose coin plus a few bags lost 7 coins of value), contradicting "consumes 3 Star Coins". It now performs an **affordability and storability pre-check** first: if the spendable coins (loose + bags converted) are insufficient, or the coins from a broken bag cannot be stored, the whole spend is abandoned (no bag broken, no coins taken, no bonus). Once the check passes it **breaks open one Star Coin Bag** (preferring a single-bag slot, whose freed slot directly holds the coins), takes only the coins needed for this spend and leaves the rest in the inventory — **coins are never dropped on the ground because the inventory is full** (both loaders).
- Fixed the Big Bowl Stew chip's over-broad "friendly creature" test: it used to heal **any** pig / strider / camel / horse within 16 blocks (including wild ones and **other players' pets**), contradicting "friendly creatures". Now tamed pets/mounts must be **owned by you or a teammate** (wild mounts and other players' pets are excluded), while unowned passive mobs (pigs, striders) still count as friendly; an offline owner counts as not friendly (both loaders).
- Fixed mismatches between chip tooltips/handbook entries and the implementation (wording corrections only, no value changes; both loaders): (1) the three Moto Helmets' **Defense convention** is fixed the other way round — the wording stays "Defense +2/+4/+6" and the code now converts it to real armour `Attributes.ARMOR` at 1 Defense = 2 Armor (+4/+8/+12, `MotoHelmetChipItem.ARMOR_PER_DEFENSE = 2`), i.e. **the code is aligned to the wording** instead of renaming the value to Armor; (2) the Chinese Boxing Gloves tooltip was missing the "Dice Blessing" qualifier (English and the handbook already had it); (3) the ATM chip's "+40%%" now notes it is **rounded down with a floor of 1** (anything below 1 coin counts as 1, `ResourceConversion.starlightToStarCoins`); (4) the Scope / Eagle Scope mark application now notes "during a Dice Blessing"; (5) the Cutter chips now note "counts as full HP while draining" and the "at or above 60%%" boundary; (6) the Friendship Badge now notes "at most once per second per healer"; (7) the Magic Tome / Magic Quiver / Eight-Sided Dice / Electric Sword / Energy Recycler / Warp Engine / Primordial Core / Airbag chips now document their counter or tracking resets, the shared 5:00 cooldown, the 10-stack Empower cap with unequip clearing, and that lethal damage bypassing invulnerability does not participate; (8) the Hand Fan handbook entries now note "for target-waiting signs this triggers the moment you press the key to enter standby"; (9) the item name "标记喷罐" (Marker Sprayer) — it was earlier misjudged to be the original proper noun "标记喷灌" and kept as-is; it is now corrected to "标记喷罐" per the latest ruling.
- Fixed unreachable entries in the 1.20.1 Revenge Halberd description: it listed 17 trigger effects, but Wind Charged / Weaving / Oozing / Infested / Raid Omen / Trial Omen are 1.21 additions that do not exist in 1.20.1 (permanently unreachable there). The 1.20.1 tooltip and handbook text is now trimmed to 6 attack triggers + 5 defense triggers, while 1.21.1 keeps the full list. **This is the only registered case where the two subprojects' lang files are allowed to differ** (recorded in AGENTS.md, "Lang Sync").
- Fixed the effect-card **copy counter** scope contradicting its wording: the Komachi sign, Magic Tome and Magic Quiver counter descriptions said "damage effect cards only", while `BaseEffectCardItem` registers the counter for **every** effect card (healing / damage / interaction / exclusive). The implementation is authoritative: the wording and handbook now read "the copy counter covers all effect cards", and the removed `countsForCopy()` type filter is not coming back (both loaders).
- Fixed three effect-card damage/healing behaviours that contradicted their description: (1) **Directional Blast**'s area follow-up damage was a flat 5 and ignored the effect-card damage bonus (the Komachi sign's damage bonus / Bookmark chip); it now uses `5 + effectCardDamageBonus(attacker)` like the primary target, and the floating number shown on the victims uses the bonused value too; (2) **Luxury Feast** healed **every** player within 6 blocks with no friendly/team filter and now goes through `EventTargetCollector.collectTeamPlayers` (teammates only when in a party, all online players when not); (3) **Living Page**'s base damage is confirmed as **2** by design (spell damage = 2 + pages used by Rin), correcting the wrong value in the docs (both loaders).
- Fixed five sign descriptions that did not match the implementation: (1) the Astrologer's "Fate's Guidance" card now goes to the **killer** (possibly the Astrologer; no card for non-player kills) while the 3 Star Coins still go to the Astrologer; (2) the Gunsmith's "Broken" is **effective for its whole 2:00 duration** — every attack the afflicted target makes during that window is dodged and answered by one counter (the `moses_dodge_counter_rewarded` / `moses_broken_attack_rewarded` attachments only limit "+1 Weakness Insight stack per Broken window" and no longer gate the dodge/counter itself; re-applying Broken resets both flags), and its release condition now matches the Dice Blessing exactly (melee weapon + blessing target test, with no extra "normal hostile" requirement); (3) while the **Vampire**'s active is up, **every health-threshold condition is treated as satisfied** — the Cutter (HP ≥ 60%), Adrenaline and Whetstone (HP ≤ 50%), the Candy chip (full HP) and the Whetstone's "HP > 1" cannot-be-felled guard are all wired in; (4) the **Padman** passive "a roll of 6 ignores the target's defense" had its **implementation** corrected: it used to wipe the target's **defense die** as well; it now removes the whole defense-power term under this mod's "target defense" formula (the same `2 + armour÷2 + 1.4×toughness` the Piercing Gun uses, whose armour already includes defense-power conversions) while keeping the target's **defense die** and **defense-card** bonuses (PvP), with zh/en wording aligned; (5) the **Investigator** sign's description had lost its `%s` placeholder and rendered wrong; `sign.rin_passive` is back to `§e%s§7` (both loaders).
- Fixed the **Flashlight** chip's "+1 Starlight per target, once per target" not being strict: the old implementation evicted the oldest entry once a fixed-size record was full, so a target could receive Starlight again after being evicted, contradicting the description. It is now **strictly once per target** — granted target UUIDs are stored in the `flashlight_granted_targets` attachment (cap 256), the record is never evicted and no further Starlight is granted once it is full, and it is cleared when the chip is unequipped or the player dies (both loaders).
- Documented **King's Power** and **Berserk** properly: using either card again **stacks a level and refreshes the duration**, with the duration set to `max(old, 3:00)` and the stack cap taken from the `max_effect_stacks` config (default 3); the attack (and, for Berserk, damage-taken) bonuses scale per stack (both loaders).
- Fixed effect-card wording and cooldown display: `tooltip.astral_dice.card.effect_cooldown` now shows the **actual cooldown** (through `ChargeManager.cooldownTicks`, including the -20% Charge reduction, e.g. 30s → 24s) instead of the config baseline; effect-card usage wording was unified — cards usable on others (Luxury Feast / Express Delivery / Berserk) now read "right-click: use on yourself; sneak + right-click: use on another player", while the other-players-only You-Have-I-Have reads "only usable on other players (sneak + right-click)"; **Charge** now notes "the card must sit in your card slots before the blessing"; the **attack/defense card** handbook's durability timing changed from "consumed when each blessing round starts" to the real moments (attack cards on the blessing-triggering attack, defense cards when hit and defending in a PvP dice battle); **Luxury Feast**'s Chinese text now says "the **user**'s max HP" instead of "each target's own max HP", matching the code (`user.getMaxHealth()*0.3`) and English (zh/en aligned on both loaders).
- Fixed three sign texts: (1) the **Secret Detective**'s active and ready message now both say "the first target **matching the Dice Blessing trigger condition**" (same convention as the Astrologer and Gunsmith); (2) the **Merchant**'s active now notes "no effect and no cooldown when Starlight is insufficient"; (3) the **Great Detective**'s Chinese tooltip now carries the "Farmer's Delight required" note already present in English and the handbook (zh/en aligned on both loaders). Also fixed a mistranslation in the **Guardian** sign's English tooltip (`Dice Blessing damage +4` → `Attack +4`).
- Fixed documentation/comment drift and removed dead code: (1) completed the rule that armour is converted in code while player-facing text only says Defense (previously only the Moto Helmet handbook had been cleaned): the **Obsidian die** tooltip ("+3 base defense (+6 armor)" → "+3 base defense") and the **Nether Star die** tooltip ("+2 attack and +2 defense (+4 armor)" → "…+2 defense"), along with the matching handbook entries (obsidian_dice.1 / nether_star_dice.1), lost their armor notes; (2) the item name "标记喷灌" is corrected to "标记喷罐" (the earlier "keep the original spelling" call is void); (3) synced stale comments — Berserk (2:00→3:00), Unwavering (1:00→3:00), Fight-Poison-with-Poison (Regeneration 15s→30s), Magic Quiver ("damage effect cards" → "every effect card counts toward the copy counter"), `EffectCardPeriod`/`BaseEffectCardItem` (the cooldown starts only once the play count is capped), `ModItems` chip comments (Boxing Gloves +2/+4/+8, Speed Skates +5%/+15%/+25%, Moto Helmet Defense +2/+4/+6) and the `InvestigationEventUtil`/`AstralEventSystem` event comments; (4) the **Komachi sign / Magic Tome** "last effect card" record is now actually **read back** from its attachment (it used to be written and never read); (5) deleted the **Hacker sign's invulnerability dead code** (`INVULNERABLE_TICKS` and `nancy_lu_invulnerable_until` never had a grant point), and removed the fully uncalled `damage_effect_bonus` key on 1.21.1 (kept on 1.20.1 because that key is part of the sync protocol); (6) **Well-Rested** (养精蓄锐) is now cleared on death (both loaders); (7) the **Nether Star die** tooltip lost its aqua "Equippable chip count +1 (T4: 0★4/1★5/2★6/3★7)" line entirely — that line merely restated the T4 die's own chip count, so the lang key `nether_star_dice_chip` and its emission point were removed (the four lang files still share an identical key set).
- Completed the anvil star-upgrade whitelist and fixed the T4 tooltip: the whitelist grew from 6 dice to **all 13** (Obsidian / Netherrack / Weird / Amethyst / Crimson / Ender / Nether Star previously showed an upgrade hint but could not be upgraded); the **Nether Star Die** (T4) no longer shows the star-scaled cost rows (its card slots and cost caps are always at maximum regardless of star level, so the old display contradicted itself); the **Living Page** now binds properly to its obtainer — bound on grant, with a first-use fallback for unbound copies (command/creative copies are no longer usable by anyone) (both loaders).
- Fixed a negative-value defect in the Whetstone chip's incoming-damage cap: while Drain (`papara_bite`) is active the "cannot be killed" guard always applies, and the cap is derived from "current health - 1"; at 1 health or below (e.g. 0.5) that value is negative, so `reduced = cap` rewrote incoming damage into a negative number (effectively healing on hit). The cap is now `Math.max(0, health - 1)`, clamped at 0 (both loaders).
- Three Hacker (nancy_lu) sign fixes: (1) **removed the obsolete "immune to all attack damage" leftover** — the `player.setInvulnerable(false)` call in the death cleanup forcibly cleared invulnerability granted by any other source (mods/commands) and has been deleted; (2) the **Network Firewall passive now cancels ender-pearl fall damage at the earliest damage check** (1.21.1 `LivingIncomingDamageEvent`, 1.20.1 `LivingAttackEvent` + `setCanceled(true)`, replacing the previous "set damage to 0" approach): the old code let `LivingEntity.hurt` run to completion, so `ServerPlayer.indicateDamage` still sent `ClientboundHurtAnimationPacket` (red screen / screen shake) and the hurt sound still played, whereas `hurt` now returns false immediately with no hurt feedback at all; (3) the **Remote Intrusion active is now truly full invisibility**: the invisibility instance uses `visible=false` (no more potion particles), and a client-side subscriber (`RenderPlayerEvent.Pre` / `RenderHandEvent`) suppresses the player's own armour, held-item and Curios decoration rendering (vanilla invisibility only hides the body; render layers do not check `isInvisible()`); `nancy_lu_hidden_until` is now synced to the client to drive that suppression (both loaders; hiding from other players' view is out of scope for this batch).
- Removed the "about to expire" flicker of stack-decay effects on the client HUD: vanilla `Gui#renderEffects` computes an icon-alpha pulse for effects whose remaining duration is <= 200 ticks (10 s) via `MobEffectInstance#endsWithin(200)` (the icon background is unaffected, and the inventory effect panel has no such logic), and effects that work by decaying stacks — Healing, Marked and Empower — necessarily enter that window at the end of every cycle, which looked like "still has stacks but keeps blinking". A new client mixin `mixin/client/GuiMixin` (injecting the `endsWithin` call inside `Gui#renderEffects`) now returns false for the four stack-decay effects (Healing / Marked / Weakness Reveal / Empower): the icon never flickers while stacks remain and simply disappears at zero. All other effects (vanilla and other mods) keep the original logic and are unaffected. Effect instance durations, stack caps, decay intervals and panel countdown semantics are unchanged (both loaders).
- Fixed dodges merely zeroing the damage and therefore failing to prevent on-hit effects applied by the attack (e.g. the Hunger a bare-handed Husk applies on hit): the Gunsmith "Broken" dodge and the Adrenaline (High-Grade) 20%% dodge used to run in the damage phase (`LivingDamageEvent.Pre` / `LivingDamageEvent`) and only set the damage to 0, so `LivingEntity.hurt` still returned true and the attacker's `Mob#doHurtTarget` applied its on-hit effects as usual. Both dodges now **cancel at the earliest damage check** (1.21.1 `LivingIncomingDamageEvent`, 1.20.1 `LivingAttackEvent` + `setCanceled(true)`), making `hurt` return false immediately: no on-hit effects are applied and no hurt feedback is produced (no `hurtTime`, no hurt-animation packet, no hurt sound). Dodge chance (20%%), trigger conditions (health at or below 50%% or during Drain, with the matching chip equipped), the Gunsmith checks and all player-facing text are unchanged; the on-hit hooks that the damage phase used to dispatch (Slime sign `onHurt`, Buffer Shield) are now **explicitly re-dispatched once** on the cancel path, preserving the existing "a dodged hit still counts as being hit" semantics; 1.20.1 additionally gained `isImmuneToDamage` replicating `hurt`'s creative-invulnerability / invulnerability / dying short-circuits so both loaders judge identically (both loaders).
- Fixed runaway recursion in the Gunsmith "Broken" counter-attack (with both players carrying Broken they could counter each other without bound until the stack overflowed): the old code used a single static boolean `counterProcessing` as the re-entry guard, but the Broken-dodge entry point (`onMosesBrokenDodge`) and the Adrenaline dodge entry point never read that guard, and `injectCounterDamage` only guarded the injection while leaving the damage computation (`computeCounterDamage`, where a Crimson die rolling 1 deals self-damage) outside the guard; on nesting the inner `finally` also cleared the guard early (and being static-global, a stuck guard made the whole server skip dice-combat resolution). The guard is now a **structural re-entry rejection**: a depth counter `counterDepth` plus `isInCounterChain()`, with `injectCounterDamage` itself returning when already inside the chain (computation and injection both enter the chain), and all four reachable entry points (Broken dodge, Taunt counter, Adrenaline dodge, dice-combat resolution) checking it first; damage dealt inside the counter chain no longer takes part in Broken/dodge/counter resolution (counters cannot be dodged and no longer bite back). The depth counter with `try/finally` makes nesting decrement instead of zeroing, and both exceptions and early `return`s reset it, so the guard can never get stuck (both loaders).
- The Living Page play-count bonus is now **cumulative**: it used to be a mere "effect active = +1" switch, which capped the global play limit at 7 (or 8 with the Komachi sign's own +1), leaving the hard cap of 9 unreachable and the Komachi active's "already capped → do not use" branch dead code. Each use now **accumulates +1 within the current cycle** (attachment `living_page_cycle_bonus`, cleared when the cycle resets and synced to the client to drive the HUD limit display); Fate's Guidance stays a coverage +1 (non-cumulative), Candy and the Sky-Searching Satellite stay trigger-based (once per cycle / once per 1:00), the Big Backpack and Ninja Star stay fixed +1 each, and the Komachi active stays once per cycle. The cap of 9 still applies **globally to every source and every sign — it is not a Komachi-only limit**: "enough cards in hand lets you keep chaining until the cap of 9 stops you" now holds; the Living Page's stacking (spell damage = 2 + pages used by the Investigator, uncapped) and this cycle's play-count bonus remain two independent counters (both loaders).
### Project
- Integrated JEI into the dev test environments for recipe checking (forge-1.20.1 15.56.0.205 / neoforge-1.21.1 19.39.0.372); the 1.20.1 dev pack mods now come from curse maven via modImplementation so production mixin mods load in the dev environment.
- 1.20.1 now depends on Mixin Booster (`mixinbooster` 0.1.3, mandatory): Sponge Mixin takes over mixin execution at runtime with automatic Mojmap→SRG remapping, replacing the MDG LegacyForge `mixin` extension/refmap/annotation-processor setup (the villager-trade mixins no longer need a build-time refmap).
- Ported the newer dice (Obsidian/Netherrack/Weird/Crimson/Amethyst/Ender/Nether Star), creative-tab ordering, tooltip coloring, and the Ender Die teleport changes from 1.21.1 to forge-1.20.1; the 1.20.1 Netherrack-die piglin-neutral `PiglinAiMixin` follows the Mixin Booster / Sponge Mixin convention (consistent with NeoForge/Fabric) and does not use Forge-native or other third-party Mixin APIs (1.20.1 sync).
- Integrated ModernFix into the test environment: 1.21.1 copies `modernfix-neoforge-5.27.24+mc1.21.1.jar` from the modpack to `run/1.21.1/mods` (`install_test_mods`（旧安装脚本）); 1.20.1 injects it into the dev run classpath via `modImplementation "maven.modrinth:modernfix:OvpPdk44"`. Both launch verifications now detect ModernFix's `Total time to load game and open world was` loading-complete log (base wait 30s, re-check every 15s if absent).
- Builds now push to integration packs by default: `gradlew build` deploys to run/mods, the root build/libs, and both pack mods directories automatically (previously required `-PdeployToPack`; the flag remains accepted for compatibility, and missing pack roots are skipped). ⚠️ **Only whitelisted branches may push to the packs (2026-09-12; switched from a blacklist to a whitelist the same day): the mod-pack step (`pushToGame`) is guarded by the current git branch against `packPushBranches = ['multi-1.20.1-1.21.1']` (the release line only)** — only the release line is allowed through; every other branch (including `wt/*` worktree branches created automatically by DSH/WorkBuddy) is skipped with a log line instead of failing, and `-PdeployToPack` / `-PpackPush` forces it back on (manual release). Rationale: a pack is a "matched pair" environment — the prerequisite library jar and this mod's jar must be versions that fit each other (this mod pins the library version at compile time and also declares a version range in `mods.toml`), while on a development branch the two evolve independently, so an automatic push would load an unmatched combination into the test pack and show up as a startup-time `NoClassDefFoundError` or "missing required prerequisite". The branch is read from `.git/HEAD` **at execution time** (not at configuration time, so it is configuration-cache friendly and a branch switch takes effect immediately), which handles both layouts: in a normal repository `.git` is a directory, while in a worktree it is a *file* containing `gitdir: <path>`. A branch that cannot be determined (detached HEAD, no `.git` — i.e. CI) is skipped as well, which is the safe side. When the push is forced, the task also compares the `starengine_lib-*.jar` sitting in the pack against `starengine_lib_version` and warns on a mismatch or a missing library jar (warn only — never fails the build).
- Completed the Patchouli handbook: added all 11 previously undocumented chips (6 Charge / 1 Healing / 4 General) to the Ren's Rulebook and a new "Charge Chips" category (`chips_charge`, parent "Chips", ordered between Mark and General with `chips_other` shifted down); every chip (55) now has a handbook entry (both loaders).
- Fixed the CI branch filter pointing at a retired branch name: `.github/workflows/build.yml` still listened for the old slash form `multi-1.20.1/1.21.1`, so pushes to the working branch `multi-1.20.1-1.21.1` did not trigger CI (the lang-sync check and dual-version build gate were inert); it now uses the new slash-free branch name.
- Event priority cleanup: the Ender Die's rain/water damage amplification was moved to `HIGH` and the Berserk / Weak Mark damage bonuses from `LOWEST` to `LOW`, so all three run before `ChipDamageHandler` (Airbag / Whetstone, `LOWEST`); the Airbag therefore always judges lethality by the final damage, keeping its saving priority reliably above the Totem of Undying and the Ender Die (both loaders).
- Added a unified tooltip coloring rule (authoritative copy: the `ModTooltipHandler` class-header javadoc; readable version in `docs/tooltip-color-rules.md`): (1) every **non-time** numeric value is highlighted yellow `§e` together with its adjacent sign (e.g. `§e+50%%§7`, `§e×2§7`); (2) time values are highlighted blue `§9`, covering both `M:SS` and `N s`/`Ns` forms (including `0:00` and `0 s`); (3) an entry shaped "<effect name> (<duration>)" is colored fully blue (e.g. `§9Darkness(3s)§7`, `§9Burst(2:00)§7`); priority is rule 3 > rule 2 > rule 1, while negative values stay red `§c` and `§r` resets, `§f` key hints and inline semantic colors (attack-card tier colors, etc.) are preserved as before; a read-only audit script `scripts/audit/tooltip_color_audit.py` was also added (position-aware; checks R1 uncolored numbers / R2 uncolored times / R3 effect entries not fully blue / R1b externalized signs); after processing every tooltip across both languages and both hard-coded sites the audit reports 0 violations (both loaders).
- Added the **StarEngine Lib** prerequisite mod (`starengine_lib`, separate repo, now hosted at <https://github.com/merlin-kitsune/starengine_lib>) and moved **34 shared units** that both 1.20.1 and 1.21.1 can reference down into it (18 effect classes; the `AstralEventType`/`EventContext`/`EventEffect`/`EventTargetCollector` event framework; the `TargetSelectionAction`/`TargetSelectionRegistry`/`TargetType` target-selection framework; `SignActiveTriggeredEvent`; `AmethystDiceHandler`; `BossEntityUtil`; `ClientDamageNumbers`; `GameplayConstants`) to pave the way for the upcoming Astral Dice Extra mod. The library **registers no registry entries** (items / effects / attachments / data components / capabilities all stay in this mod), so the move changes no `ResourceLocation` ownership and can neither corrupt saves nor break datapacks (both loaders).
- Library project shape: an independent single-repo Gradle build where `common/src/main/java` is a shared *source directory* (not a Gradle subproject), compiled once by `neoforge-1.21.1` (Java 21, Mojmap, ModDevGradle 2.0.141) and once by `forge-1.20.1` (Java 17, reobf SRG, ModDevGradle Legacy 2.0.144); `common` sources may not use Java 21-only syntax, enforced by the Java 17 side compiling the same sources (both loaders).
- Loader divergence folded into shims: one copy per platform of `platform/LoaderEvent` (abstract, extended from the NeoForge / Forge `Event` type respectively) and `platform/LoaderTags` (the `c:bosses` tag, sourced from each platform's own `Tags` class); the shared `SignActiveTriggeredEvent` / `BossEntityUtil` reference only the shims, removing the former loader-namespace divergence (both loaders).
- Configuration decoupled, and the config **stays out of the library**: the shared `GameplayConstants` no longer reads a loader-specific config (`ModConfigSpec` / `ForgeConfigSpec` are not interchangeable and cannot be shared), and the library provides only the platform-neutral value snapshot `GameplayConfigValues` (a record) plus `GameplayConstants.applyConfig(...)`. **The option definitions, the TOML IO and the config GUI all stay in this mod**, in `config/ModCommonConfig` (`ModConfigSpec` on NeoForge, `ForgeConfigSpec` on Forge), and `AstralDiceMod` pushes `ModCommonConfig.snapshot()` into `applyConfig(...)` from `FMLCommonSetupEvent`. **The config file remains `config/astral_dice-common.toml` (TOML, flat snake_case)** and the `CONFIG_VERSION` backup logic is unchanged. The configurable set narrows to six options (guide book / the three event-team switches / the two actionbar durations) while every other gameplay value (starlight cap, marker cap, effect-card cooldown, effect-stack cap, hand-fan large radius, plus event range and the maid switch) returns to a `GameplayConstants` constant; the library version moves to `1.0.0-SNAPSHOT.3` and both consumers' `gradle.properties` / `mods.toml` follow (both loaders).
- **`starengine_lib`'s Java package was renamed `com.merlinkitsune.starengine` → `com.merlinkitsune.starenginelib`, and the Maven `groupId` with it.** Every reference to the library from this mod was rewritten — **151 Java files, 312 occurrences** (plus the coordinate line in each `gradle.properties`): `import` statements, fully-qualified names used inline (e.g. `com.merlinkitsune.starengine.event.SignActiveTriggeredEvent`) and javadoc `{@link}` targets, across both platform trees (93 files in `forge-1.20.1`, 58 in `neoforge-1.21.1`). Both `gradle.properties` gained the new coordinate (`starengine_lib_group=com.merlinkitsune.starenginelib`) and `starengine_lib_version=1.0.0-SNAPSHOT.2`. The **mod id `starengine_lib`, display name `StarEngine Lib` and all `StarEngine*` class names are unchanged**, so `mods.toml`'s dependency id, the pack's file names and every lang key stay as they were; only class names moved. The rename was applied literally and byte-level (`starengine(?![A-Za-z0-9_])`, case-sensitive, line endings preserved), so `starengine_lib` / `starenginelib` / `StarEngine` never matched and the diff carries no line-ending noise — 151 files changed, exactly one line per occurrence. An old library jar and this build are therefore **binary-incompatible at the same `modId`**, which is exactly why the range lower bound had to move (next entry).
- **The `starengine_lib` version range had to start at `1.0.0-SNAPSHOT`, not `1.0` — and now at `1.0.0-SNAPSHOT.3`.** Under Maven `ComparableVersion` semantics `1.0.0-SNAPSHOT.1 < 1.0` (a pre-release qualifier sorts below the release), so the previous `versionRange="[1.0,2.0)"` matched **no** `1.0.0-SNAPSHOT.x` build and the game would have refused to start with a missing/unsatisfied required dependency. Verified empirically against `maven-artifact` 3.8.5 — both loaders parse dependency ranges through `MavenVersionAdapter.createFromVersionSpec` → `VersionRange.createFromVersionSpec`: `[1.0,2.0)` rejects `1.0.0-SNAPSHOT.1` while `[1.0.0-SNAPSHOT,2.0)` accepts it together with `1.0.0` / `1.1.0`. After the rename the bound was tightened one more step: `[1.0.0-SNAPSHOT,2.0)` also matches the **pre-rename** `.1` jar, which carries the same `modId` but the old package, so a stale `mavenLocal` copy could be resolved silently and then die with `NoClassDefFoundError` at runtime. `[1.0.0-SNAPSHOT.2,2.0)` rejects `.1` while still accepting `.2` / `.3` / `.10` / `1.0.0` / `1.1.0`, and `.10` compares numerically rather than lexicographically. Both `mods.toml` files now declare `versionRange="[1.0.0-SNAPSHOT.3,2.0)"` and both `gradle.properties` pin `starengine_lib_version=1.0.0-SNAPSHOT.3`. The bound was tightened once more for the same reason: a `.2` jar shares this mod's `modId` and differs only in the patch segment, yet carries classes such as `StarEngineConfigs` that no longer exist, so a loose range would resolve it silently and then fail at compile time with "cannot find symbol".
- Wired the prerequisite library into the consumer: both `build.gradle` files gained `mavenLocal()` and the library dependency (NeoForge uses `implementation` — NeoForge compiles and ships Mojmap so no remapping is needed, and `net.neoforged.moddev` provides no `modImplementation`; Forge 1.20.1 uses `modImplementation` so MDG LegacyForge remaps the production SRG jar to dev Mojmap names), and both `mods.toml` files declare `starengine_lib` as a required dependency (`type="required"` / `mandatory=true`, `versionRange="[1.0.0-SNAPSHOT.3,2.0)"`, `ordering="AFTER"`).
- The library's `gradlew build` now auto-deploys its own jar into both modpack `mods` directories (the reobf SRG jar for Forge, the plain jar for NeoForge), consistent with this mod's existing "build means deploy" convention — without it the packs would refuse to start on the missing required dependency. ⚠️ **Since 2026-09-12 that stops on development branches too** — `main` is in the library's own blacklist, in lockstep with this mod's whitelist (nothing but the release line auto-pushes), so the 2.0.0/library line never pushes to the packs automatically and the packs stay frozen on the last matched version pair instead of being overwritten from one side. `-PpackPush` / `-PdeployToPack` still forces a manual push; when you use it, push the library jar and this mod's jar as a pair.
- **CI now builds the prerequisite library before this mod.** The library is published only to `mavenLocal`, so a fresh `ubuntu-latest` checkout could not resolve `com.merlinkitsune.starenginelib:starengine_lib-*` and `./gradlew build` failed at dependency resolution. `.github/workflows/build.yml` now checks out `merlin-kitsune/starengine_lib@main` into `.ci/starengine_lib` (git-ignored) and runs `./gradlew publishToMavenLocal` there before building this mod; the two repositories' versions must stay in lockstep, and the workflow pins `ref: main`. The library itself gained the same CI/Release pipeline as this mod (dual-JDK build, artifact upload, auto-tag on a stable `main` push, GitHub Release on a tag push, assets = both platform jars).
- The tag rule now skips pre-releases/snapshots: the auto-tag step in both repositories' `build.yml` aborts when the version contains `-`. Previously `mod_version=2.0.0-SNAPSHOT.5` would have been truncated to `2.0.0` and silently tagged as a release on a `main` push. The mod version was bumped to `2.0.0-SNAPSHOT.5` and the library to `1.0.0-SNAPSHOT.3` (both loaders).
- Added two regression cases with probe support: a directional-blast AOE guard (`DIRECTIONAL-BLAST-AOE`, asserting "its own 5 points + effect-card damage bonus" is not inflated by other damage cards) and an emerald dice trade case (`EMERALD-DICE-TRADE`, asserting the client payload carries star coins and offers are re-sent after a trade); new probe commands `blastbonus`/`emeraldtrade`/`tradeclose` (cold restart required after probe changes).
- 1.20.1 now depends on Mixin Booster (`mixinbooster` 0.1.3, mandatory): Sponge Mixin takes over mixin execution at runtime with automatic Mojmap→SRG remapping, so no refmap or annotation processor is needed any more (the villager-trade mixins no longer need a build-time refmap); Mixin config discovery was also completed — Forge 1.20.1's FML 47.4.10 has zero Mixin integration (no mixin handling anywhere in fmlloader/fmlcore), so a mods.toml `[[mixins]] config=` is ignored entirely on 1.20.1: the dev environment now injects ModLauncher's `--mixin.config` via `mixin { config 'astral_dice.mixins.json' }`, and production jars get the `MixinConfigs` manifest attribute written by every `Jar` task (verified: the built jar's `META-INF/MANIFEST.MF` contains `MixinConfigs: astral_dice.mixins.json`); missing either channel silently disables every Mixin (inventory effect badges, villager trades, piglin AI).
  > ⚠️ **Two claims in this entry were corrected in 1.2.1**: (1) "automatic Mojmap→SRG remapping, so **no refmap is needed** any more" **does not hold** — Booster only remaps **bytecode references** and does **not** translate annotation method selectors, so the production reobf jar died with a FATAL at startup (`No refMap loaded`); (2) the "strong dependency" wording was not backed by a hard gate at the time, so without Booster this mod threw **no error at all and every mixin silently stopped working**. 1.2.1 restored the refmap and the annotation processor and made Booster a hard prerequisite for 1.20.1 (`mandatory=true` + `versionRange="[0.1.3,)"`); see the 1.2.1 "State, Persistence & Sync" section.
- Added a unified tooltip coloring rule (non-time numbers coloured yellow `§e` including adjacent signs; time values coloured blue `§9`, covering both `M:SS` and `N seconds`/`Ns`; entries shaped "<effect name> (<duration>)" fully blue; **rule 0: an in-line fallback code must equal the line's own base colour code — neither `§r` nor `§7` “restores the line colour”**; **rule 4: text containing `%%` must go through `tt()`**; negative values stay red `§c`, key hints `§f` and inline semantic colours are preserved; precedence: exceptions > rule 3 > rule 2 > rule 1). Both loaders' language files and hard-coded tooltips have been processed in full, and rules 0/4 are now part of the audit script (audit script and usage: `scripts/test/TESTING-SPEC.md` §9).
- Completed the Bountiful bounty-board integration data (the 1.2.0 additions had been left entirely unsynced): `astral_objs` gained 7 requirement entries (Glass / Netherrack / Emerald / Obsidian / Weird / Amethyst Dice, Star Coin Bag) and `astral_rews` gained 24 reward entries (those 7 plus the Moses / Pandaman signs, the Fight-Poison-with-Poison effect card, and 13 new chips), bringing the pools to 13 (objs) / 92 (rews) entries. Pool membership is a closed set by rule (**legendary-rarity dice, chips and signs never enter any pool**, currency and cards excepted), and values follow dice tier and item rarity within the established value bands (verification script: `scripts/test/TESTING-SPEC.md` §9) (both loaders).; **Also fixed the nameless decree**: Bountiful resolves a decree name from the lang key `bountiful.decree.<id>.name` (all 16 built-in decrees do this), but none of our four lang files declared any `bountiful.decree.*` key at all, so our decree (`astral`) resolved to the fallback `bountiful.decree.invalid` ("Invalid Decree"); `bountiful.decree.astral.name` has been added (zh "星愿悬赏" / en "Astral Bounties"), keeping the four lang key sets identical.The decree is deliberately **global (unbound to any profession)** — its JSON omits `linkedProfessions`, matching Bountiful 8.0.0's only unbound built-in decree `inventor.json` (11 of the 12 built-ins bind a profession; only that one does not), i.e. any bounty board may offer it. Do not treat the absent field as an oversight.
- Removed dead content and test leftovers (all statically unreachable, behaviour unchanged, both loaders): (1) the dead event-system chain — the event-type registry and trigger entry points (`AstralEvents` / `AstralEventType` / `EventContext` / `EventEffect` / `AstralEventSystem.trigger`), the armour-penalty handler and its `armor_penalty_end` attachment plus its no-op tick call (**the live post-event hooks are kept**: Detective +3 Star Coins / Investigator Living Page); (2) the unreferenced maid target-collection chain (`EventTargetCollector.collectTargets` / `collectMaids` / `isMaidOwnedBy`); (3) 3 unreferenced lang keys (`event.astral_dice.random_buff` / `reduce_armor`, `msg.astral_dice.event_triggered`); (4) test/debug leftovers — the GameTest class `SignSkillTests` and its structure NBT, the `gameTestServer` run config and GameTest namespace system properties, and the orphan `lib/junit-platform-console-standalone-6.1.2.jar` (zero references in any build file); (5) repository description fixes — README version/count/slot/playstyle figures updated to the actual 1.2.0 values, and the duplicate `curios` dependency declaration removed from `neoforge.mods.toml`.
- Removed chip-related dead code and stale descriptions (no behaviour change, both loaders): (1) `AdvancedPeripheralsChipItem.BLESSING_CONSUME` was a dead constant with zero references; it is now used by `ChargeManager.consume(player, BLESSING_CONSUME)` so the constant is the single source of truth; (2) the Buffer Shield comments said "once per minute" while the constant is 300 ticks = 15 seconds — both comments (in `DiceCombatEvents` and `ModItems`) now read "once every 15 seconds"; (3) `BaseChipItem`'s javadoc referenced a non-existent `CurioSlotUtil#onChipUnequip` and now says subclasses implement their own cleanup in `onChipUnequip`; (4) AGENTS.md chip-table figures were corrected (Boxing Gloves +1/+3/+5 → +2/+4/+8, Speed Skates +5%/+10%/+20% → +5%/+15%/+25%, Moto Helmet armour +2/+4/+8 → +2/+4/+6), the description of the removed `countsForCopy()` filter was deleted, and a general note was added that attack/defense modifiers only apply inside a Dice Blessing dice battle.
- Project: AGENTS.md gained and corrected several global conventions — (1) the "Defense" wording rule (player-facing text always says Defense and keeps the design number; armour is converted in code at 1 Defense = 2 Armor); (2) the percent-based **floor of 1** policy (any proportional yield/damage that truncates below 1 counts as 1); (3) the three target-waiting signs (Astrologer / Bonnie / Gunsmith) release on exactly the same condition as the Dice Blessing; (4) "Broken" stays effective for its full 2:00 and its reward flags must not gate the dodge/counter; (5) the copy counter covers all effect cards; (6) the play count is hard-capped at 9 with top priority and the cooldown only starts once the count is filled; (7) the sign skill tables were resynced with the implementation (Signboard / Astrologer / Gunsmith / Vampire / Investigator / Padman), and the 1.20.1 Revenge Halberd wording difference is documented as the only registered divergence.
- Project: AGENTS.md gained this batch's conventions — (1) "on attack" always means the Dice Blessing trigger, while effect damage is worded "using ranged/magic damage"; (2) a unified usage sentence for effect cards that can target other players; (3) movement-distance sources (Floor Cleaner 300 m / Energy Recycler 150 m) count 3D movement; (4) the effect-card cooldown tooltip must show the real value including Charge reduction; (5) Taunt only applies to hostile creatures; (6) the death-cleanup ruling (Well-Rested cleared, Hacker invulnerability dead code deleted, other cooldowns unchanged); (7) the `damage_effect_bonus` dead key is now a registered allowed implementation difference (removed on 1.21.1, kept on 1.20.1); (8) the item name is "标记喷罐"; "标记喷灌" is a typo.
- Test list trimmed: all BUG1–BUG5 verdict content was removed (Dice Blessing HUD / Empower decay / effect-badge mixin / Oculus lightning rendering / Railgun delay and cooldown) — the ten case files and the runtime verdict leftovers `cases/.mt_run_state.json` and `cases/.mt_active_run` were deleted; TESTING-SPEC dropped those five case rows plus their verdict notes from §8, its §7 template example now uses a surviving case (`KOMACHI-EXTRA-PLAY`) instead of `BUG5-RAILGUN-DELAY-CD`, and the stale "latest full run" verdict sentence was removed; the KubeJS probe lost the 13 commands that served only those five cases (`status`/`setup`/`railtest`/`cdguard`/`charge`/`empower`/`empowerclear`/`blessingclear`/`decayinterval`/`decaydue`/`boltvis`/`watch`/`hud`) together with their cascade helper machinery (−465 lines per loader) — `attack` (melee hit) is kept because the new `NANCY-LU-CLOAK` case reuses it. The historical reports under `scripts/test/reports/2026*` are kept as an evidence archive and are no longer re-run (both loaders).
- Added the long-standing "Version Gate" rule (see AGENTS.md): a client and a server may only interconnect when the **minor (major.minor) part of their `mod_version` matches** — `1.2.x` ↔ `1.2.y` is allowed while `1.1.x` ↔ `1.2.0` is rejected; the criterion is **derived automatically from the project version and never hard-coded**, so raising the minor version (1.2→1.3) needs no code changes. Derivation chain: `gradle.properties`' `mod_version` → (at build time `generateModMetadata` expands the template `src/main/templates/astral_dice_version.properties`) → the resource `astral_dice_version.properties` (shipped inside the jar) → (at runtime `network/VersionGate.majorMinor()`) → the interop number (`1.2.0+neoforge_1.21.1`/`1.2.0+forge_1.20.1` → `1.2`; `1.1.3` → `1.1`). Each loader uses its own native mechanism: (1) `neoforge-1.21.1` passes the interop number as the payload registrar's network version (`RegisterPayloadHandlersEvent#registrar(String)`; NeoForge compares it per channel with `String.equals` during the **configuration phase**, and on mismatch sends `ModdedNetworkSetupFailedPayload` and disconnects); (2) `forge-1.20.1` passes it as the `SimpleChannel` protocol version (both `clientAcceptedVersions`/`serverAcceptedVersions` use `VersionGate::accepts`; FML's **login handshake** exchanges channel versions and both sides validate them, disconnecting on mismatch) and replaces Forge's default `MATCH_VERSION` display test with the same criterion via `IExtensionPoint.DisplayTest` (`ModLoadingContext#registerDisplayTest`) — the default demands the **full version string** to be identical, which is stricter than this rule and would mislabel same-minor pairs such as `1.2.0` ↔ `1.2.1` as incompatible. What the player sees when rejected: on 1.20.1 Forge's "mod versions do not match" screen (mod name plus the two full versions under "You have / Server has" and the instruction to install the same version as the server); on 1.21.1 NeoForge's "Connection Lost" mod-version-mismatch screen (channel name plus the failure reason, which contains both interop numbers). Single-player and dev runs are unaffected (the integrated server and the client come from the same build and therefore share the interop number) (both loaders).
- **Added an optional patch for an upstream NeoForge 21.1.x bug (it cannot cause a startup failure)**: NeoForge 21.1.235's `LivingEntity#hurt` `return false`s on the "damage event cancelled" branch **without popping the `DamageContainer`**, so every cancellation leaves one container on the stack forever (all three of this mod's cancellation points hit that path: the Hacker's pearl-fall immunity, the Gunsmith's weakness dodge and Adrenaline-High's dodge); the upstream fix (popping in the cancel branch) has **not been backported to any 21.x**. A separate mixin config `astral_dice.neoforge_fixes.mixins.json` (**`required: false` + `injectors.defaultRequire: 0` + injectors `require = 0`**) injects HEAD/RETURN into `hurt` and **restores the entry stack depth** instead of blindly popping — after a future upstream backport the patch degrades to 0 pops and therefore **never double-pops, never throws `EmptyStackException` and never fails startup with a `MixinApplyError`** (all three future scenarios verified against the runtime Mixin and FML sources); the first time it acts it writes one `[astral_dice/neoforge_fixes] …` liveness line to `logs/latest.log`, so its absence later tells you the patch silently stopped working (the cost of `required: false`). Semantics are covered by a pure-Java test (`tools/run_mixin_stack_sanitizer_test.py`, 10/10). ⚠️ **Fixed (verified in-game, 2026-09-13)**: the patch's helper classes `NeoForgeFixesLog`/`DamageStackSanitizer` originally sat inside the declared mixin package `...mixin.fixes`, and Mixin **refuses to load non-mixin classes from that package** (`IllegalClassLoadError: ... is in a defined mixin package`), which crashed the server/client on the **very first real `hurt`** (observed path: `Player#attack` → `Zombie#hurt` → `LivingEntity#hurt` → the injected `recordDamageContainerDepth` → class load → crash, `crash-reports/crash-*-server.txt`). Both helpers now live in the ordinary package `com.merlinkitsune.astral_dice.fixes`, leaving only the real `@Mixin` (`LivingEntityDamageContainerMixin`) in the mixin package; the pure-Java test still passes 10/10. **NeoForge 1.21.1 side only**: 1.20.1 has no `DamageContainer` damage pipeline (platform difference).

## 1.1.3

### New Content

- During the Dice Blessing, cards can no longer be inserted into or removed from the dice card interface (server-authoritative guards + client-side blocking), and the screen shows a red warning at the top (both versions).
- Effect-card copy/refund now covers every effect card — the Komachi sign, Magic Tome and Magic Quiver no longer exclude any card (healing/damage/exclusive cards included; exclusive copies are bound to their new owner) (both versions).
- Patchouli handbook: already present on 1.21.1; newly ported to 1.20.1 (109 pages + 175×2 guide keys, new Patchouli 1.20.1-85-forge dependency, Patchouli added to the 1.20.1 modpack; the 4 Enigmatic-Legacy+ link texts rewritten for Enigmatic Legacy).
- Handbook category icons (both versions): Getting Started = No.1 Player Sign, Materials = Star Coin, Cards = Epic Attack Card.

### Bug Fixes

- **1.20.1 handbook registration completed**: the earlier port copied only the book pages (assets) but missed the book definition (book.json), crafting recipe, creative-tab book item and book model, so the book item was missing and no page text (including the integration texts) was reachable; all are now in place (the recipe uses the 1.20.1 NBT format) and republished.
- The effect-removal guard no longer swallows the mod's own removals — a new internal-removal channel (ModEffectRemoval) keeps ready/count/healing indicators from lingering forever (both versions).
- 以毒攻毒 removed effects while iterating the live view, risking a ConcurrentModificationException on the server tick — now iterates a snapshot (both versions).
- Copy/refund mappings missing card ids silently granted King Power — unified into BaseEffectCardItem.cardByTypeId covering every effect card (both versions).
- Random card pools diverged: ALL now includes 以毒攻毒 and BATTLE includes defense cards per its contract (both versions).
- Parunan's in-hand right-click bypassed cooldown/wait checks and could fire the active unexpectedly — right-click now only equips/replaces, actives are triggered via the keybind/equipped path only (both versions).
- The FTB Teams UUID-member branch never added anyone — aligned with the OPAC branch (both versions).
- AoE victims (cleave / directional blast) no longer take a second full dice-combat hit (both versions).
- Nancy Lu unequip wiped invulnerability/invisibility it never granted, and its onCurioTick expiry check was always true at the default value, stripping other sources' invisibility every tick — now only self-granted state is cleared (both versions).
- The mark's glow shares the mark's lifetime (milk/effect clear no longer removes it alone) and no longer shows a HUD effect icon (both versions).
- Patchouli "Format error" entries: literal `%` in guide texts (18 entries, zh+en) escaped to `%%`; the 4 tooltip keys with the same latent issue fixed too (1.21.1; the 1.20.1 handbook was ported already-escaped and the same 4 tooltip keys were fixed).
- Client damage numbers never expired due to a wrong-bus subscription plus a network-thread race (1.21.1; 1.20.1 was already correct).
- Skill renames: Fen's active 运攻 → 运功 and Nancy Lu's active 远程骇入 → 远程侵入 (both versions).

### Project

- Versions: 1.21.1 = `1.1.3-rc1+neoforge_1.21.1`, 1.20.1 = `1.1.3-pre1+forge_1.20.1`; rebuilt and published to each modpack (old artifacts auto-cleaned).
- ModEventHandlers subscribers moved to their feature homes (DiceCombatEvents, ModTooltipHandler, LootInjectionHandler, AnvilUpgradeHandler, PlayerLifecycleHandler, ModEffectEvents, PlayerTickEvents, plus sign/chip/card/manager classes).
- Removed the charge-deferral timing code for Charge cards (the charge_defer attachment and branches) — impossible now that the card slots lock; Full Power is always refunded when the Blessing ends (both versions).
- Removed the write-only PlayerResourceRegistry (PlayerResource/ResourceType and the healing/starlight registration stubs) (both versions).
- Full code audit and cleanup (led by 1.21.1, synced to 1.20.1): removed per-tick effect re-apply sync packets (cutter/revenge-halberd/healing), per-tick enchantment ResourceKey allocation, per-tick full recompute while a menu is open (20-tick throttle) and double isActive evaluation; consolidated duplicated damage-number senders and card-type mappings; removed 8 unused data components, the isChipItem chain, redundant dice ctor args, empty overrides, unused methods/imports and dead branches.
- Repository restructured as a multiloader monorepo (1.21.1-main → neoforge-1.21.1/, 1.20.1-forge → forge-1.20.1/; no shared common source set across MC major versions).
- Formerly git-excluded content (AGENTS.md, docs/, temp/, scripts/, run/, 旧发布脚本（已删除）, etc.) migrated; tools/check_lang_sync.py moved to the repo root tools/.
- CI (build.yml) builds both subprojects with dual JDKs (17/21) and runs the lang sync check for both.

## 1.1.2-rc1

### New Content

- **Revenge Halberd**: tooltip now shows the current attack/defense bonus; a status effect with the halberd's own icon appears while either bonus is active and is removed when the bonus ends.
- Added a timer guard: all timed effects of this mod now strictly tick at 20 t/s, immune to buffs that speed up or slow down effect durations (e.g. the Blazing Core from Enigmatic Legacy+).
- The card selector now displays **3 columns**, showing more cards at once.
- Synced local zh_cn.json text updates (Mimi sign tooltip wording, Fate Guidance description).
- Removed the separate CurseForge and Modrinth changelog files and their references.

### Content & Balance

- Unwavering and Berserk durations adjusted to **3:00**.

### Bug Fixes

- Fixed Charge converting to Full Power immediately when placed during an active Dice Blessing: a Charge placed mid-blessing is inactive for the current blessing and now only takes effect on the next blessing, converting to Full Power when that blessing ends.
- Fixed the glowing effect lingering after the mark disappears: glowing now shares the mark's lifetime (no more infinite duration), is refreshed on layer transitions, and ends together with the mark.

### Project

- Version updated to `1.1.2-rc1`.
## 1.1.1-rc1

### New Content

- Mimi sign reworked: passive now grants +1 Star Coin per battle card gained from crafting, rewards, or card returns, +1 chip slot while equipped, and a random chip every 25 Star Coins (Blue 60% / Purple 35% / Gold 5%); active now recycles all cards in the inventory (including exclusive cards) and returns N+1 random cards (exclusive cards excluded).
- Added a generic Suspicious Stew recipe; Cursed Sword now uses the `astral_dice:suspicious_stews` tag.

### UI & Display

- Added Nancy Lu "Remote Hack" effect icon and description; sign active-skill ActionBar now uses localized names; fixed Fate Guidance note color.

### Bug Fixes

- Fixed the healing icon not being removed when its timer ends without re-triggering.

### Project

- Version updated to `1.1.1-rc1`.

## 1.1.0-rc1

### New Content

- Added Fight Poison with Poison: removes up to 3 vanilla negative effects and grants Regeneration.
- Added Blue Curse: -20% armor and zero armor toughness.
- Added chips: Vitamin Pill, Cursed Sword, Revenge Halberd, Piercing Gun, Candy, Friendship Badge, Satellite.
- Added Nancy Lu (Hacker) sign.
- Added Hand Fan Small and Hand Fan Big chips.

### Content & Balance

- Adjusted Hand Fan Small recipe; Hand Fan Big now uses the generic Blue→Purple upgrade recipe.
- Simplified Berserk recipe to 1 Gunpowder + 1 Star Coin.
- Cursed Sword kill bonus now triggers at most once per Dice Blessing; cap default 16, max 32.
- Astrologer and Ninja signs upgraded to Epic and now require Diamond Dice.
- While fully invisible, mobs cannot target the player.
- Creative chip tab regrouped by Starlight, Healing, Mark, and No-school; Cutter chips moved to Healing.

### UI & Display

- Healing chips and Slime sign now show current healing points.
- Fixed sign key, percent sign, and counter symbol coloring in tooltips.
- Fixed an extra blank line around Blue Curse in the Cursed Sword tooltip.
- Moved sign and material tooltip keys out of the card category.

### Bug Fixes

- Fixed Great Detective passive not triggering from active skill or Undercover Investigation kills.
- Fixed missing Vitamin Pill tooltip; picking up cards no longer triggers it.
- Friendship Badge recipe now requires an Instant Healing potion.
- Fixed tooltip color-code issues causing some text to appear white.

## 1.0.3-rc1

### Content & Balance

- Defense card durability is now only consumed in PvP: when attacking another dice-holding player, both gain Dice Blessing and the defender consumes defense card durability once per blessing; monster attacks no longer consume it.
- Added a defense-to-armor conversion: 1 defense = 2 armor.
- Defense bonuses from effect cards, signs, events, and chips always convert to armor at 1:2 regardless of Dice Blessing; only battle defense cards add directly to defense points.
- Reworked Unwavering: grants +2 defense and Resistance II for 1:00.

### Project

- Version updated to `1.0.3-rc1`.

## 1.0.2-rc1

### Content & Balance

- Adjusted dice chip slot counts (0★~3★): Basic 0/1/2/3, Golden 1/2/3/4, Diamond 2/3/4/5, Netherite 3/4/5/6.
- Adjusted per-side attack/defense card slots: Basic 3, Golden 4, Diamond 5, Netherite 6.
- Actively triggering Dice Blessing no longer consumes defense card durability.
- When a player attacks another player with a dice, both dice-holding players automatically gain Dice Blessing, and the defender's defense card durability is consumed at most once per blessing.
- Bonnie sign kill rewards now grant only attack cards, and attacking players grants no card.
- Defense bonuses from effect cards, signs, events, and chips now count as armor value by default, and become defense points while Dice Blessing is active.
- Defense cards only provide defense points during Dice Blessing.

### UI & Display

- Added active/passive skill names to all sign tooltips and moved the key hint to the top.
- The sign key hint is now white, with the key symbol in yellow.
- The Fen sign active skill icon now uses the Fen sign icon.
- Unified tooltip formatting: blue time, yellow values, seconds for durations under 1:00, and parentheses around potion effect times.

### Bug Fixes

- Removed the generic “Skill activated” ActionBar after sign skills trigger, preventing it from overwriting sign-specific messages.
- Fixed missing damage numbers on affected targets for splash/AOE damage (Fen cleave and Directional Blast AOE).
- Custom effects created by this mod can no longer be removed by milk, honey bottles, or `/effect clear`; only player death can remove them.
- Fixed some effect states not being reset on player death; sign-ready, cleave, play-count, Magic Quiver, Fate Guidance, and investigation states are now reset properly.

## 1.0.1-rc1

### Content & Balance

- Reworked the healing system with an independent timer: healing triggers every 30 seconds by default (only during Dice Blessing).
- Healing Points heal ×2 when Dice Blessing triggers, and halve when the timer ends.
- Cutter chips now trigger above 60% of max HP, preventing them from being unable to trigger in most situations.
- Misaki sign: active skill attack bonus increased to +4 and duration increased to 2:00.
- Papara sign: the second active effect now treats the player as both full HP and below half HP regardless of current health.
- Bonnie sign: passive card reward now only applies when killing hostile targets with at least 20 HP.
- Chocolate Cake and Hamburger now heal 20%/40% of max HP; Luxury Feast heals 30% of the user's max HP and also heals teammates and teamless players.
- Buffer Shield trigger cooldown changed to 15 seconds.
- Adjusted battle card durability values: Medium/Large/Epic=10, Shadow Strike=10, Meito=5, Charge=1, Full Power=2.
- Charge now refunds Full Power after blessing, with fallback check and ActionBar message.

### Bug Fixes

- Fixed Dice Blessing target and weapon checks: it now only triggers with melee weapons and no longer triggers on friendly, passive, or non-angered neutral mobs.
- Fixed sneak-right-click auto-equip for dice/chips/signs.
- Fixed battle card durability bar display issues and missing tooltip, restored remaining uses display.
- Fixed an unexpected recursion crash when Fen sign triggered damage cleave.
- Healing effect no longer shows potion particles.

### Quality Improvements

- Added ActionBar feedback for several actions, and players affected by events also receive ActionBar messages.
- Fanny random event messages now show the triggered event name.
- Fine-tuned card display in the dice card selection GUI.
- Replaced the card selection background texture.
- Fixed gradlew permission in CI and added artifact upload.
- Updated README with mod introduction.
- Version updated to `1.0.1-rc1`.

## 1.0-rc1

### Card Selection GUI Rewrite

- Used the new card container texture.
- Right side now shows attack/defense `<min>-<max>` ranges, updating live as cards are added or removed.
- Added a card selector at the bottom: attack on the left, defense on the right, sorted by inventory order, with scrolling support.
- Added support for returning a held card to the inventory by clicking the storage area or right-clicking.
- Shadow Strike, Meito, Charge, and Full Power icons are scaled and aligned to the bottom-right.

### Durability System

- Battle cards now use vanilla Minecraft durability data (damage/maxDamage), recognized by Durability Tooltip mods.
- Removed the custom "remaining uses" tooltip text from battle cards.
- Defense cards now correctly consume durability when the wearer takes damage.

### Recipe Adjustments

- Komachi sign: Iron Ingot → Echo Shard.
- Haiqing sign: Lapis Block → Prismarine Crystals.
- Magic Tome: center Book and Quill → Echo Shard.
- Magic Quiver: center Spectral Arrow → Echo Shard.
- Ninja Star: Lodestone → Redstone Block.

### Effect Card Feedback

- Shows an ActionBar message when play count is exhausted; cooldown uses the longest remaining time among all effect cards.

### Project Configuration

- Version updated to `1.0-rc1`.

## 1.0-SNAPSHOT.23

### Item IDs & Tags

- Effect cards unified to `effect_card_*`.
- Chips unified to `*_chip`.
- Living Book Page renamed to `effect_card_living_page`.
- Added item tags: `dices`, `combat_cards`, `effect_cards`, `is_exclusive`, `signs`, `chips`, `materials`.

### Recipes

- Basic dice recipe changed to Redstone + Quartz Block.
- Golden/Diamond/Netherite dice now use the `dice_upgrade` shaped upgrade; removed the Netherite dice smithing recipe.
- Adjusted many battle card, effect card, sign, and chip recipes.
- Chip generic upgrade templates:
  - Blue→Purple: `LGL/GTG/PPP`
  - Purple→Gold: `RDR/DTD/GGG`
- Directional Blast changed to a shaped symmetrical recipe.

### Loot

- Star Plates can now be found in all vanilla chests.
- Golden Star Plates can be found in `minecraft:chests/trial_chambers/reward_ominous`.

### Creative Tab

- Materials moved to the front of the creative tab.
- Adjusted the order of effect cards and Living Book Page.

### Values & Tooltip

- Boxing Gloves attack: +2/+4/+8.
- Speed Skates movement speed: +5%/+15%/+25%.
- Moto Helmet defense: +2/+4/+6; High tier additionally grants +2 armor toughness.
- Sandwich max health: +4/+8/+12.
- Buffer Shield cooldown changed to 30 seconds.
- Flashlight: +1 attack per 4 Starlight.
- Added effect card tooltip hints for play count and current-cycle damage bonus.
