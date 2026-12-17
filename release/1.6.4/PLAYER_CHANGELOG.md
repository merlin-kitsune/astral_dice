# Astral Dice 1.6.4 Release Notes

This update fixes a **Forge 1.20.1 crash when generating or loading chunks containing sculk shriekers or sculk sensors**. It also fixes cooldowns after death, Sign abilities and card interactions. These changes are relative to **1.6.3**.

## Balance & Quality of Life

- **Abyss Reagent** — Each point of health restored by a Healing pulse now grants 1 point of absorption, down from 2. The cap remains 20. Pulses at full health grant none.
- **Death protection** — Airbag and Whetstone now play the Totem of Undying sound, with white particles for Airbag and brown particles for Whetstone. Both chips and Ender Dice show a barrier icon and a countdown during their cooldowns.
- **Status icons** — Chip and effect card icons on the HUD no longer include their item frames.

## Bug Fixes

### Cooldowns & Events

- **Shops and active skills** — Dying no longer resets the card shop, chip shop, lottery box or active Sign cooldowns. The card shop also keeps its stock and transfer limits for the current round.
- **Shop Bonanza** — The event now has its own status icon. Extra shop slots and remaining time survive death.
- **Problem Delivery** — You lose 2 health immediately, then 2 more after 5 and 10 seconds. The effect expires at 15 seconds without another hit.
- **Strange Question Mark** — If another event is blocking it, the action bar shows the wait in whole seconds.

### Signs & Combat

- **Nancy Lu** — Reconnecting preserves the time left on your cloak. Breaking cloak, removing the Sign or reaching the end of the skill leaves potion invisibility intact. Attacking to break cloak still grants +6 ATK for 120 seconds.
- **Bonnie** — Each successful Hidden Investigation kill advances the player who applied it by one stage, even on consecutive kills. Each event uses the stage at the time of the kill. The handbook clarifies concealment, breaking it and bonus damage from marks.
- **Fanny and Rin** — Event rewards reach the triggerer's whole team in the same dimension and eligible players within 64 blocks. Fanny gains 3 Star Coins and Rin gains 1 Living Page. Rejected events grant no rewards.
- **Papara and Alana** — Drain uses actual health lost. Alana only loses her passive bonus when a single melee hit costs more than 10 health. Absorption and damage blocked by Airbag do not count.
- **LingLing** — Targets being pulled by Reinforced Repulsion take 5 extra dice combat damage.
- **Lulu and Megas** — Lulu's on-hit effect has a 15-second interval. Megas has a base active skill cooldown of 180 seconds.
- **Teru and Nardis** — Teru gains Foxlight only for attack cards that reach the inventory. Nardis's temporary combat cards retain their owner and temporary status as they lose durability.

### Cards & Chips

- **Fight Poison with Poison** — Fixed effect detection on Forge 1.20.1 and both Fabric versions. After 8 seconds of Poison, the card removes up to 3 harmful vanilla effects and grants 30 seconds of Regeneration II. Harmful effects from mods remain.
- **Fate's Guide** — Eating grants one extra serving of the food's normal saturation, capped at your hunger level after eating. This also works on the last item in a stack.
- **Wireless Transmission Pole** — With a die equipped, you can play one more effect card per round. When your Charge increases, other allies within 8 blocks gain 1 stack each, even if you gain several. This does not trigger at full Charge or without a die.

### NeoForge 26.1.2

- **Parunan and Fanny** — Parunan can open the shop at zero Starlight and receives the Star Coin reward once. Fanny triggers a single event on confirmation or after the 15-second timeout.
- **HaiQing, Hanna and A.L.** — HaiQing's and Hanna's Star Coin rewards follow your wallet settings. A.L. counts cards in the main inventory only.
- **Flashlight - Burst and Eagle Scope** — The first hit on each hostile target grants 1 Starlight. Every 2 Starlight add 1 damage. Eagle Scope adds 2 damage per mark already on the target before a melee hit. Counterattacks do not trigger the bonus.
- **Fortune Stick and Airbag** — The first qualifying kill in each Dice God's Blessing can earn a reward. Airbag gains 1 Charge on taking damage, with its own 15-second cooldown.
- **Sensor Device and Adrenaline** — Dodging outside a counterattack adds 1 mark to the attacker. When you attack, every 3 marks on your target reduce its combat roll by 1, up to 4. Adrenaline dodges and counters now trigger Moses's Weakness Insight.
- **Big Bowl of Stew** — When Dice God's Blessing ends, you and teammates within 16 blocks regain 2 health and gain 2 Healing stacks. If you have no team, other nearby players also benefit.
- **Copying and gifting cards** — Magic Tome and Komachi now copy Barricade, Reinforced Repulsion and both Talismans correctly on every third effect card. LingLing converts Barricades into the same number of Reinforced Repulsion cards. Exclusive cards bind to the recipient. With You Have, I Have, a successful gift grants Mamushi 1 Awakening stack or lets A.L. give both players 1 Starlight.
- **Reinforced Repulsion** — Only ghasts, phantoms and vexes lose gravity while being pulled. Each mob returns to its original gravity setting when the field ends.
- **Chip crafting** — When enabled, Adrenaline - Common accepts a regular Potion of Regeneration and Friendship Badge accepts a regular Potion of Healing.
- **Villager trades** — Level 3 Card Traders and Chip Traders offer a random product and a fixed exchange of 1 emerald for 1 Star Coin. Existing saves regain missing exchanges while keeping stock, uses and demand. Fixed higher-level stock and 19 card prices.

## Requirements

- All five builds require **StarEngine 1.2.1 or later**, below 2.0.0. Install it separately for your Minecraft version and loader. [Download StarEngine](https://www.curseforge.com/minecraft/mc-mods/starengine/files)
- **Forge 1.20.1** requires Forge 47.1.47 or later, Curios 5.x, and either Mixin Booster 0.1.3 or later or Sinytra Connector.
- **NeoForge 1.21.1** requires Curios 9 or later. **NeoForge 26.1.2** requires Curios 15 or later.
- **Fabric 1.20.1 and 1.21.1** require Fabric API. The CurseForge files list Trinkets as a required dependency.
