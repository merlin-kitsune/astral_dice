# Astral Dice 1.6.0 — Player Changelog

These notes cover the player-facing changes since **1.5.1**.

- **New block** — the Astral Anvil upgrades dice with Star Coins and experience.
- **New equipment** — 5 new signs and 3 new chips bring the totals from 31 to 36 signs and from 67 to 70 chips.
- **Combat and interface** — Counter and damage resolution have changed, and the card screen and combat HUD agree on attack and defense.
- **Compatibility and integrations** — adds a Fabric 1.21.1 build and expands support for creatures in dice battles, wallets, and modpack scripts.

## Installation and requirements (read first)

- **Install StarEngine separately.** When upgrading from 1.5.1, replace the old library with **StarEngine 1.2.1** for your loader. This release accepts 1.2.1 and later versions below 2.0.0. StarEngine includes the GeckoLib components Astral Dice uses.
- **Forge 1.20.1** requires Forge 47.1.47 or later, Curios 5.x, and either **Mixin Booster ≥0.1.3 or Sinytra Connector**. **NeoForge** requires Curios 9 or later on 1.21.1 and Curios 15 or later on 26.1.2.
- **Fabric** requires Fabric API. The minimum Fabric Loader version is 0.19.5 on Minecraft 1.20.1 and 0.20.1 on Minecraft 1.21.1. CurseForge carries both Fabric builds. The GitHub Release includes Fabric 1.20.1 alongside the three Forge and NeoForge builds.
- **Multiplayer** now uses protocol **1.6**. Clients and servers running 1.5.x need to upgrade together.
- **Modpack compatibility** — Magic Coins and SG-Economy are incompatible even when the Star Coin wallet is disabled. Remove them from the pack before launching.

## New Block

### Astral Anvil

- **Crafting and placement** — shapelessly craft 1 vanilla anvil with 2 Star Coin Bags. The Astral Anvil falls like a vanilla anvil and does not wear out from use.
- **Use** — right-click to open the interface, put the die in its slot and Star Coins in the material slots, then take the result. Each upgrade adds 1 star, up to **3 stars**, and preserves equipped cards with their remaining durability. Vanilla anvils can still upgrade dice.
- **Default costs** — upgrading from 0→1, 1→2, or 2→3 stars costs **15 / 20 / 25 Star Coins**, respectively, plus **10 experience levels** per upgrade.
- **Recipes** — click the arrow to browse **39** default upgrade recipes in the recipe viewer (13 dice × 3 star levels). The viewer also opens when the slots are empty.

## New Signs and Chips

### New signs (5, total 31 → 36)

- **Sykes Sign (Legendary)**
  - **Active — Abyssal Conversion** — summon an Abyss Tentacle to turn the surrounding **5×5 area** into an Abyss Zone. The tentacle lasts **10 minutes** and strikes hostiles in the zone every **6 seconds** for **4 skill damage** and **30 seconds of Slowness II**.
  - **Tentacle aggro** — the tentacle occupies one block and draws ordinary hostiles nearby. Elites and bosses that strike it gain or stack Abyss Mark and turn toward the mark owner when the owner is online, alive, and in the same dimension.
  - **Passive — Tentacle Abyss** — entering the zone or taking a tentacle hit adds **1 Abyss Mark stack**, up to **20**. Each stack adds 1 damage from Sykes or the tentacle. Each living enemy carrying your mark grants you +1 attack. The mark loses **1 stack** every **2 minutes**, and the target remains bound to the original applier until death.
  - **Sculk protection** — while wearing the sign, sculk sensors and shriekers do not trigger on you, and shriekers cannot inflict Darkness on you. Warden damage taken is halved.
- **A.L. Sign (Epic)**
  - **Active — Mercy of the Strong** — select a player or eligible integrated character and send **1–3 cards**, earning **2 Star Coins** per card. Cards that do not fit in the recipient’s inventory drop to the ground.
  - **Passive — Win-Win** — giving cards grants both parties **1 Starlight**. The active also gives both parties a **5-minute** discount of **5 Star Coins** on chips, with a minimum price of **5**. Players involved each get **1 shop refresh**. The wearer gains +1 attack and +1 defense per **4 Starlight**.
- **InkShadow Sign (Rare)**
  - **Active — Shadowgate** — place two gates within **30 seconds**. The completed pair lasts **3 minutes** and can link dimensions. While placing the gates, gain +10% movement speed. Attacking, switching weapons, and block interactions are disabled during placement.
  - **Passive — Twin Shadows** — each player’s first trip through your gates grants you **+2 attack** while the pair lasts, including your own first trip. Nearby hostiles take **2 magic damage**.
- **Amakawa Souri Sign (Legendary)**
  - **Active — Raise a Toast** — place a Gourd Drink at the target position and gain **1 Counter stack**. Golden Koi Ascension lets you place Immortal Brew instead.
  - **Passive — Never Sober** — gain **1 Counter stack** when anyone picks up a drink. Counter and the Mamushi synergy build Golden Scales, each worth **+1 defense**, up to **4 stacks**. At full stacks, Golden Koi Ascension adds **+1 attack** per scale and turns unclaimed Gourd Drinks into Immortal Brews.
  - **Drinks and Mamushi synergy** — Gourd Drink grants **+3 attack (1:00)**. Immortal Brew grants **+4 attack and Speed (2:00)** and restores **6 health** on pickup. Unclaimed drinks stay in the world for **10 minutes**. Mamushi wearers gain **1 / 2 Awakening stacks** from the two drinks, respectively, and Mamushi’s card-giving active can add **1 Golden Scale** to a Souri recipient per activation.
- **Z3000 Sign (Rare)**
  - **Active — Come Here** — pull a hostile within **16 blocks** in front of you and deal **5 skill damage**. Killing an enemy you previously pulled grants **1 Counter stack**.
  - **Passive — Recycle** — a hostile kill cuts the active’s remaining cooldown by **33%**, at most once per minute. Every **2** hostile kills against targets with at least **20** max health grant +1 attack, up to **+12**.

### New chips (3, pool 67 → 70)

- **Sword in the Stone - Refined** — triggering Dice Blessing grants you and eligible teammates **Holy Sword Guard (1:00)**. It grants **+2 attack** and reduces damage taken by **2**.
- **Sword in the Stone - Legendary** — when Dice Blessing ends, green and gold particles rain onto hostiles within **24 blocks**. On impact they deal magic damage equal to **2 times** your total effect stacks, with a minimum of **4**. The Dice Blessing that just ended is excluded.
- **Perfect Branch** — gain **1 Super Energy stack** each time Dice Blessing starts, up to **10**. Each grants **+2 attack** and **+1 defense**. Dying removes **1 stack**.

## Combat and Integrations

### Counter and dodge

- **Counter** — Forge 1.20.1 and both NeoForge builds spend 1 stack to open a **10-second** Counter window. Each qualifying melee hit triggers a counter during that window without refreshing its duration. Both Fabric builds spend stacks per counter.
- **Forge and NeoForge Counter eligibility** — projectiles, explosions, magic, skill damage, and card damage do not trigger counters. Friendly characters do not trigger them either. Souri and Z3000 can use their own Counter stacks, and Souri can gain Golden Scale when Counter activates.
- **Adrenaline chips** — each grants **20%** dodge while its low-health bonus is active, or **40%** together. This applies to hostile mob melee attacks.

### Damage resolution and participating creatures

- **Skill damage** now follows the listed amount regardless of armor, toughness, Protection, Resistance, or flat damage reduction.
- **Participating creatures** registered by an integration can equip dice and chips. Their attacks use chip effects and attack cards, their defense rolls defense cards, and durability is deducted from the equipped card.
- **Teams and shopping** — integrated characters can be selected, give or receive cards, use wallets, and shop when the integration provides those abilities. Failed deliveries are refunded, and only a completed delivery counts as a purchase.

## Balance and Quality-of-Life

### Dice tiers and recipes

- **Experimental tier upgrades are off by default.** With the setting on, crafting a basic die into a Golden Dice or a Golden Dice into a Diamond Dice resets the result to 0 stars. The parent die’s equipped cards are returned and its used attack and defense costs reset.
- **Anvil costs in experimental mode** — each anvil upgrade still adds 1 star and keeps equipped cards. The experience cost is **5 / 10 / 15 / 20 / 30 levels**, depending on the die tier.
- **Sign recipes** — A.L., InkShadow, Souri, and Lingling now use a Blank Sign in the center. The Fanny Sign recipe uses Golden Dice and Star Coins, and the Bonnie Sign recipe uses Mark Paint in place of spyglasses.
- **Data packs** can override Astral Anvil costs and materials, injected loot, and card and chip shop pools. Starlight, Healing, Mark, and Charge chips have separate item tags, as do exclusive chips.

### Interface and presentation

- **Target selection** displays the target category in the action bar. Card selection screens dim the background across loaders, and the card inventory and shops use dimming where it was missing.
- **Lists** — signs appear in character order in the creative inventory and recipe viewer. The six exclusive chips are grouped together, and the Star Coin transfer screen gives player names more room.
- **Audio and visuals** — Shadowgates are quieter, rarity tooltip colors and backgrounds are more consistent, and Gourd Drink and Immortal Brew have distinct models.

## Bug Fixes

### Card equipment and combat HUD

- **Equipping duplicate cards** — a fresh card fits in an empty slot within the cost limit even if a worn copy of the same card is equipped. Each copy retains its durability, and equipped cards stay in their slots.
- **Attack and defense preview** — the card screen shows a range, and the HUD shows its lower bound. Standard attack and defense cards add at least +1, fixed-value cards use the listed value, and Meito previews at +1. Equipment changes update the HUD, and server-calculated buffs remain visible after the menu closes. Held weapon attack stays out of the preview.
- **Shield icons** — the full and half shields regain their original proportions in the combat HUD. Entity tooltips use full, half, and empty icons sized for their layout.

### Star Coins, shops and loot

- **Mimi** — her active grants 1 Star Coin for each attack or defense card actually returned. Automatic deposits fill the wallet first, with any overflow paid as items. The action bar shows the amount actually received.
- **Coin payouts** account for the amount actually delivered, including partial delivery and coins received in the offhand.
- **Bonnie** draws from the public battle-card pool when killing a qualifying marked hostile. Rewards can include defense cards, Meito, Charge, and Shadow Strike.
- **Shops** skip invalid cards instead of stocking them, and chip shop refresh grants stop at the cap.
- **Chests and vaults** — restored chest loot injection on Forge 1.20.1. Buried treasure chests reserve space for **1 Blank Chip** even when the loot overflows. The Blank Chip chance rises from **3%** to **6%** in common and End City chests. The common Star Plate chance is **1%**. Fabric also gains the missing Trial Chamber chest and ominous vault injections.

### Skills, crafting, and platform fixes

- **Abyss Tentacles and Shadowgates** — the tentacle attack animation plays once. Hostiles can now target tentacles on NeoForge 26.1.2. Cross-chunk and cross-dimension Shadowgate placement works again, with rendering fixes for gates and drink models.
- **Anvil shift-clicking** — fixed equipped cards being returned a second time or shop refreshes being skipped when taking the result. Taking the Astral Anvil output plays the anvil sound, and item tooltips are restored on NeoForge 1.21.1.
- **Fabric** — restored the Extra Battery tooltip and fixed Magic Quiver, Undercover Investigation, repulsion fields, barricades, and spell damage handling. Rat Shield absorption works on Fabric 1.21.1, and the chip recipe toggle works on 1.20.1.
- **NeoForge 26.1.2** — Member Recommendation counts offhand cards correctly, and Undercover Investigation rejects a target that is already under investigation.

## Optional Integrations

- **Touhou Little Maid integration** — with a dice-combat add-on, maids can use the corresponding die and chip slots, battle cards, and team abilities exposed by the add-on.
- **Astral Dice KubeJS 0.0.2** is an optional add-on for modpack authors on Forge 1.20.1 and NeoForge 1.21.1. Server scripts can discover or register content, operate wallets, and use damage categories and combat stat hooks.

## Text and Handbook

- **Translations and handbook** — English and Japanese sign names match the character names, while Chinese keeps the familiar name for Z3000. Handbook line breaks, punctuation, and missing tips have been cleaned up.

## Known Issues

- **Unwavering** lists +4 defense per stack, but currently applies +8 armor per stack. With no armor or other bonuses, the HUD shows **4 / 6 / 9** total defense at 1–3 stacks, from a baseline of 2.
- **Abyss Tentacle handbook** — some handbook translations still mention the old retaliation. The sign tooltip describes the current aggro and mark rules.

## Feedback

- When reporting a problem, include your Minecraft version, loader, Astral Dice and StarEngine versions, and what you were doing before the issue. Attach the corresponding crash report if the game crashed.
