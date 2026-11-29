# Astral Dice 1.6.0 — Player Changelog

Upgrading from **1.5.1** to **1.6.0** brings five new signs, three new chips, and the Astral Anvil, along with improvements to card equipment, the combat HUD, and team play.

## ✨ New Content

### Signs

- **Sykes Sign** summons an Abyss Tentacle that turns a 5×5 area into an Abyss Zone. The tentacle lasts 10 minutes and strikes hostiles in the zone every 6 seconds for 4 skill damage and Slowness II (0:30). It draws ordinary hostiles. Elites and bosses that strike it gain or stack Abyss Mark and turn toward the mark owner when eligible.
- A hostile gains 1 Abyss Mark stack on entering the zone and another on each tentacle hit, up to 20. Each stack adds 1 damage from Sykes or its tentacle. Each living hostile carrying your mark grants you +1 attack. Marks decay by 1 stack every 2 minutes, and the target remains bound to its original applier until death.
- **A.L. Sign** lets you give 1–3 cards at once and awards 2 Star Coins per card. Giving a card grants both parties 1 Starlight. The active also gives each party 1 chip shop refresh and a 5-Star-Coin discount, with a price floor of 5. The wearer gains +1 attack and defense per 4 Starlight.
- **InkShadow Sign** lets you place two Shadowgates within 30 seconds. A completed pair lasts 3 minutes and can link dimensions. Each player’s first trip through your gates grants you +2 attack while the pair lasts. Nearby hostiles take magic damage.
- **Amakawa Souri Sign** places a Gourd Drink and grants 1 Counter stack. Counter and the Mamushi synergy build Golden Scales, each worth +1 defense, up to 4. At full stacks, Golden Koi Ascension adds +1 attack per Scale and upgrades the drink to Immortal Brew. Gourd Drink grants +3 attack (1:00). Immortal Brew grants +4 attack and Speed (2:00) and restores 6 health on pickup.
- **Z3000 Sign** pulls a hostile within 16 blocks to you and deals 5 skill damage. Killing a target you previously pulled grants 1 Counter stack. Hostile kills shorten the active’s remaining cooldown by 33%, at most once per minute. Every 2 hostile kills against targets with at least 20 max health grant +1 attack, up to +12.

### Chips and star upgrades

- **Sword in the Stone - Refined** grants Holy Sword Guard (1:00) to you and eligible teammates when Dice Blessing starts. It adds +2 attack and reduces damage taken by 2.
- **Sword in the Stone - Legendary** rains green and gold particles onto hostiles within 24 blocks when Dice Blessing ends. On impact, each deals magic damage equal to twice your total active effect stacks, with a minimum of 4.
- **Perfect Branch** grants 1 Super Energy stack when Dice Blessing starts, up to 10. Each stack gives +2 attack and +1 defense. Dying removes 1 stack.
- The **Astral Anvil** uses Star Coins and experience to upgrade dice without wearing out. Vanilla anvils can still upgrade dice. Both add 1 star per upgrade and keep equipped cards. Click the arrow in the Astral Anvil screen to view all 39 upgrade recipes, even with the slots empty.

## ⚖️ Balance & Quality-of-Life

### Combat and synergies

- On Forge 1.20.1 and both NeoForge builds, spending 1 Counter stack opens a 10-second melee counter window. Each qualifying melee hit triggers a counter during that window. Both Fabric builds use individual counters. Souri and Z3000 can use their own Counter stacks without Rat Shield.
- Both Adrenaline chips grant 20% dodge while their low-health bonus is active, or 40% together, against hostile mob melee attacks.
- Mamushi’s active can grant a Souri wearer 1 Golden Scale when it gives them a card, up to once per recipient per activation. Mamushi wearers gain 1 Awakening from Gourd Drink or 2 from Immortal Brew. Both drinks remain in the world for 10 minutes if unclaimed.

### Interface, recipes and modpacks

- Target selection prompts now show the target category. Card, chip and shop screens use consistent background dimming, and rarity borders and handbook formatting have been cleaned up. The Star Coin transfer screen gives player names more room.
- The creative inventory and recipe viewer list signs in character order and group the six exclusive chips together. Sign translations in English and Japanese and missing tooltips have been updated. A.L., InkShadow, Souri and Lingling now use a Blank Sign in the center of their recipes. Both detective signs also have updated recipes.
- Experimental dice tier upgrades are off by default. When enabled, crafting a Basic die into Gold or Gold into Diamond resets the result to 0 stars and returns equipped cards. Anvil upgrades still keep equipped cards. Anvil upgrades normally cost 10 experience levels. With the option on, they cost 5 / 10 / 15 / 20 / 30 levels depending on the die tier.
- Modpacks can use data packs to adjust Astral Anvil costs and materials, injected loot, and card and chip shop pools. The four chip schools and exclusive chips have their own item tags.

## 🐛 Bug Fixes

### Cards, HUD and economy

- New cards fit into empty slots within the cost limit. Each copy keeps its own durability, and cards already equipped stay in place when you add a new one.
- The card screen and combat HUD now agree on attack and defense. The HUD uses the minimum bonus from usable battle cards, uses listed values for fixed-value cards, and shows Meito at a +1 minimum. Equipping or removing cards updates the HUD, and held weapon attack bonuses stay out of the preview.
- The defense HUD restores the original full- and half-shield proportions. Entity tooltips use full-, half- and empty-shield icons sized for that layout.
- Mimi’s active grants 1 Star Coin for each attack or defense card actually returned. With automatic deposits enabled, coins go to the wallet and any overflow is paid as items. The action bar reports the actual amount received. Coin payouts correctly handle partial delivery and the offhand.
- When the Bonnie Sign wearer kills a marked hostile, the reward is drawn from the public battle card pool, which includes defense cards, Meito and Charge. Shops skip invalid card entries, and chip shop refresh grants stop at the cap.

### Combat, loot and crafting

- Skill damage now uses its listed amount consistently regardless of armor, toughness, Protection, Resistance or flat damage reduction. Several loader-specific gaps in defense cards, chip effects and related statuses were also fixed.
- Fixed looping tentacle attacks, tentacles failing to attract hostiles on NeoForge 26.1.2, and Shadowgates failing to place across chunks or dimensions. Shadowgate audio is quieter, and portal and drink model rendering has been corrected.
- Restored chest loot injection on Forge 1.20.1. The common chest pool has a 3% Blank Chip chance and a 1% Star Plate chance, and the End City Blank Chip chance is 3%. Fabric also received its missing Trial Chamber chest and ominous vault injections.
- Fixed anvil shift-clicking that could duplicate cards or skip a shop refresh. Taking the Astral Anvil result now plays the anvil sound, and item tooltips are restored on NeoForge 1.21.1.
- Both Fabric builds restore the Extra Battery tooltip and fix Magic Quiver, Undercover Investigation, repulsion fields, barricades and spell damage handling. Rat Shield supplies absorption on Fabric 1.21.1, and Member Recommendation counts offhand cards correctly on NeoForge 26.1.2.

## 📌 Requirements and integrations

### Installation and multiplayer

- **Install StarEngine separately, version 1.2.1 or newer and below 2.0.0.** Choose the build that matches your Minecraft version and loader. StarEngine includes the GeckoLib components used by Astral Dice.
- Forge 1.20.1 requires Forge 47.1.47 or newer, plus Mixin Booster ≥0.1.3 or Sinytra Connector. Forge and NeoForge use Curios, starting at major version 5 on Forge 1.20.1, 9 on NeoForge 1.21.1, and 15 on NeoForge 26.1.2. Fabric requires Fabric API. The Fabric Loader minimum is 0.19.5 on Minecraft 1.20.1 and 0.20.1 on Minecraft 1.21.1.
- A Fabric 1.21.1 build has been added. Choose the file for your loader. Multiplayer now uses protocol version 1.6, so clients and servers on 1.5.x need to upgrade together.
- Magic Coins and SG-Economy are incompatible with this version. Remove them from the pack before launching.

### Optional integrations

- Integrated creatures, such as Touhou Little Maid entities registered by an add-on, can enter dice battles, equip dice and chips, and use battle cards. They can also give cards or use wallets and shops when the integration provides those abilities. Dice unlock chip slots, and battle card durability updates on the equipped item.
- The optional Astral Dice KubeJS 0.0.2 add-on supports Forge 1.20.1 and NeoForge 1.21.1. Server scripts can discover or register content, operate wallets, handle damage by category, and adjust attack and defense in combat.
