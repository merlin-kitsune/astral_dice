# Astral Dice 2.0.0-rc.1 — Player Changelog

These notes cover the player-facing changes since **1.6.4**.

* **Sign upgrades** — All **42** character signs can now reach **LV6** at the Astral Anvil. Fanny, Lulu and Jasmine are the first to unlock their potential.
* **Chip research** — The Party Community Terminal offers **16 commissions** across 5 Mystery Flash Drives. Complete research to unlock chip schools and Advanced chips.
* **New equipment** — Find **6 new signs, 11 chips, 1 battle card and 3 effect cards**. You can now craft the Big Fat Fish Sign, too.
* **Multiplayer** — Form a party from your inventory. Four AI characters share a party Token wallet. Two new global events join the pool, and Bonnie gets her own Undercover Investigation.
* **Combat and exploration** — Melee weapons, mob defense and Star Plate drops have changed. **109 new advancements** cover everything from collecting equipment to awakening a sign.

## Installation and requirements (read first)

* **Install StarEngine separately.** Both clients and servers require **Astral Dice 2.0.0-rc.1** and **StarEngine 2.0.0-rc.1**. Choose both files for your Minecraft version and loader.
* **Upgrading from 1.6.4** — Back up your world and player data, then remove both old files. Update clients and servers together. This release candidate supports only the three versions below.
* **Forge 1.20.1** requires Java 17, Forge 47.1.47 through 47.x, Curios API 5.x and either **Mixin Booster ≥0.1.3 or Sinytra Connector**.
* **NeoForge 1.21.1** requires Java 21, NeoForge 21.1.x and Curios API 9 or later.
* **NeoForge 26.1.2** requires Java 25, NeoForge 26.1.2.x and Curios API 15 or later.
* **Modpack compatibility** — Remove Magic Coins and SG-Economy before launching. Both are incompatible even with the Star Coin wallet disabled.
* **Optional integrations** — Where available, install Patchouli for in-game guides and JEI for recipes. Apothic Attributes (AttributesLib on 1.20.1) no longer rolls critical hits for direct effect card damage. Normal attacks and chip damage are unchanged.

## New signs and upgrades

### New signs (6 new, 36 → 42 total)

- **Luka Sign (Epic)**
  - **Active — Unstoppable** — Ride a motorcycle and launch hostile or neutral targets into the air for **1.2× attack power** in damage. The ride lasts **10 seconds** from your first movement, plus 1 second per point of equipped battle card cost at activation.
  - **Passive — Raring to Go** — Each distinct enemy you launch shortens the cooldown after dismounting by **10%**.
- **Ema Sign (Quirky)**
  - **Active — Possibility** — Draw 3 different cards from the shop pool and give 1 to an ally. A battle card grants +3 attack and +1 damage for **2 minutes**. An effect card restores **4 health** immediately and grants +10% movement speed for **2 minutes**.
  - **Passive — Growth** — When you give an ally a card, you get a copy. Play an effect card with more than **5 effect cards** in your inventory to gain 1 extra play this round.
- **Hiro Sign (Quirky)**
  - **Active — Justice Judgment** — Strike an enemy within **12 blocks** **3 times** for 1 damage each and gain 1 stack of Start Over. If the target has Not Right, teleport to a safe spot beside it.
  - **Enforcer of Justice** — Enemies that hurt you receive Not Right. Deal **+3 damage** to enemies you marked.
  - **Passive — Start Over** — Spend 1 stack on death to return to the death site when you respawn, gaining **+1** each to attack and maximum health.
- **Miss Claude Sign (Quirky)**
  - **Active — Access Control** — Choose yourself or a target within **16 blocks**. You always gain Special Permit for **30 seconds** and lose dispellable debuffs. Allies within **8 blocks** of the target receive both effects too. Within **4 blocks** of the target, ordinary enemies receive Ban and bosses and hostile players receive Restricted.
  - **Passive — Appeal** — When you or a teammate rolls a natural **1** in dice combat, reroll it as a **4–6**. Each player gets up to 1 reroll every 30 seconds. Players wearing Psychedelic Seafood Soup are exempt.
- **Dragon Girl Sign (Quirky)**
  - **Active — Generative Breath** — Spend all Dragon Scales. A circle follows the target for **1 second**, then dragon breath deals **8 + 6 × scales** damage to the target and **8 + 3 × scales** to each other enemy within 4 blocks. Casting at full stacks grants 1 extra play.
  - **Passive — In-Context Learning** — Each effect card you play manually grants 1 Dragon Scale. From the 2nd card onward, gain 1 more if the name differs from the previous card. Store up to **3 scales**, each worth **+1** effect card damage.
- **Hachimi Sign (Quirky)**
  - **Active — Twin Stars** — For **30 seconds**, your dice attacks gain attack power equal to your Starshadow roll. The first hit always pairs. The skill has a **2:00** cooldown.
  - **Passive — Perfect Sync** — When your dice attack hits, its roll becomes your Starshadow. If your next dice attack roll matches it or the two add up to **7**, that attack gains **+3** attack power.

### Astral Anvil and sign levels

- **Upgrade equipped items** — Click a worn sign or die to fill the material slots and see what you still need. Click again to undo, or double-click the result to upgrade without unequipping it.
- **Sign levels** — Hold Shift to preview upgrades. Levels stay with the sign. All 42 character signs can reach **LV6**. Reaching the cap grants **2** Chip Shop refreshes. While wearing both a die and a max-level sign, gain **1 extra refresh** each time you upgrade a die’s stars or tier.
- **Upgrade costs** — LV1 through LV6 cost **3 / 6 / 9 / 12 / 15 / 18 experience levels** and **15 / 20 / 25 / 30 / 40 / 50 Star Coins**, respectively. The first three upgrades also require **1 / 3 / 6 Star Plates**, followed by **2 and 5 Golden Star Plates**, then **1 Nether Star**.
- **Awakening** — Awaken an eligible LV6 sign for **30 experience levels, 60 Star Coins and 1 Magic Core**. An awakened sign only works at its full potential if the wearer has also unlocked that character’s potential. With Netherite Dice or Nether Star Dice equipped, the Wither drops **1 core** and the Ender Dragon drops **3**.

### The first 3 sign awakenings

- **Fanny** — Each use of the active skill lets you reroll the **2 event choices** together **once**. The selection timer keeps running.
- **Lulu** — Every **2 Healing stacks** spent spawn 1 little slime within 6 blocks, up to 2 per trigger. Pick one up for **2 Healing stacks** and **4 health**. Uncollected slimes melt after 10 minutes.
- **Jasmine** — With her potential active, walking bonuses take **250 meters instead of 500**. Gain Luck while equipped. Her active skill also grants Resistance and Fire Resistance for **2:00**.

## Chip research and new equipment

### Party Community Terminal (5 drives, 16 commissions)

- **Getting a terminal** — By default, each player receives 1 on first login, including in existing worlds after upgrading. You can also craft one with iron and copper ingots, a glass pane, redstone dust and a Star Plate.
- **Research permits** — Only ordinary chips are unlocked at first. Insert a Mystery Flash Drive from a loot chest to accept commissions. Research several paths at once, even with the drives removed. Reinsert a drive to submit materials, replay dialogue or finish the project. Each player earns their own permits.
- **Gilded · Starlight** — Trade **5 times each** with **5 different villagers**, clear all Astral Dice loot from **3 containers** and close them, and mine **128** gold, diamond or redstone ores in total.
- **Bouncy · Healing** — Plant **4 kinds** of crops yourself and harvest **16 mature plants** of each kind. Berries, nether wart, pumpkins, melons, right-click harvesting and bulk planting count. Breed 1 baby of each of **3** animal species.
- **Flashy · Mark** — Score **24** direct kills with ranged attacks, gunfire or damaging effect cards. Include at least 3 types of enemies and 3 elites or bosses.
  - **Pursuit** — Personally defeat **8 distinct types** of elites or bosses with direct dice combat hits. At least **2 dimensions** must contribute 2 or more types each. The same type counts only once across dimensions.
- **Sparking · Charge** — Wear a die and the LingLing Sign. Pull in **10 distinct enemies** with your own Enhanced Barricade. Defeat **4** trapped enemies in a single Energy Surge (**2:00**). A teammate’s barricade counts for the kills.
- **Neon · Advanced** — Complete 4 commissions in any order. Submit the materials, earn Two Permits and finish Dual Drills and Site Siege. Listen to or skip the recording to finish. Advanced chips do not take up a school slot.
  - **Two Permits** — Earn personal permits for any **2 different schools**. Permits earned before accepting the commission count.
  - **Dual Drills** — Equip a die and chips from **2 different** unlocked schools. During **one Dice God’s Blessing**, use 1 active sign skill, play 1 effect card and kill 1 boss in any order. Once you have credit for any of the three, changing schools means you must wait for the next Blessing and try again.
  - **Site Siege** — Clear **2 different** hostile structures. At each site, defeat at least **6 enemies** during a single Blessing, including **1 or more** elites or bosses. Either you or your target must be inside. Only 1 site counts per Blessing.

### New chips (11 new, pool 70 → 81)

- **Graceful Feather** — Each successful dodge grants **+1 attack**, up to **+6**.
- **Tea Cake** — Deal **+2** Counter damage.
- **Snake Plushie** — Each time you take damage during a Blessing, gain **−1 damage taken** and **+1 attack**. Both stack until the Blessing ends.
- **Carp Plushie** — Deal **+2** Counter damage and gain **1 Counter stack** after using an active sign skill.
- **Raging Wave Charm** — Each effect card you play deals **1 damage** to you and grants **1 Counter stack**. Each card you receive restores **2 health**.
- **Psychedelic Seafood Soup** — Natural rolls of 1–3 become **1** and 4–6 become **6** in dice combat. A roll locked at 0 by Moses stays at 0.
- **Ancient Staff** — Gain **1 extra play** and **4 blocks** of effect card range.
- **Sword and Shield Pendant** — Getting hit during a Blessing grants **1 Counter stack**, available from the next hit.
- **Premium Sword and Shield** — Gain **+4 attack**. Starting a Counter spends all stored stacks. Each extra stack adds **2 seconds** and **2 damage** to that Counter.
- **Dessert Flag** — Each Blessing grants **1 Chocolate Cake**. Each cake you play grants **1 extra play** this round and **1 Counter stack**.
- **Endless Cycle** — Exclusive to the Chip Shop and bound to the buyer. Gain **3 refreshes** on first equip. Wear it continuously for **5 minutes** to receive **1 Chip Voucher**. The chip then disappears and permanently leaves your shop pool.

### New cards (battle cards 12 → 13, effect cards 19 → 22)

- **Dodge Counter (defense)** — Costs **3**, has **50 durability** and grants **+20% dodge chance**. Regular hits use durability. A dodge grants 1 Counter stack for the next hit.
- **Donut** — Restore **6 health** to yourself or an ally, or **10** if the target is at or below **50%** health.
- **Keep it up!** — The target and allies within **5 blocks** gain **+2 attack** for **2:00**. Reapplying it refreshes the duration.
- **Assault Challenge** — Teleport beside a neutral or hostile target within **16 blocks**. Keep the card if there is no safe landing spot.

## Parties, global events and companions

### Party controls and transfers

- **Forming a party** — Search for players, invite them, transfer leadership or set permanent rivals from your inventory. Leaders can invite an existing team in bulk. Each member decides whether to join. Teammates appear in yellow on nameplates and in the player list.
- **Friend or foe** — Players outside your party start neutral. Fighting makes them temporary enemies until death or logout. Some allied skills now reach teammates in other dimensions.
- **Star Coin transfers** — Send coins to other online players on the server from the Card Shop. Teammates appear first.

### Shared Token wallet

- **Earning Tokens** — Each player wearing Big Fat Fish, Miss Claude, Dragon Girl or Hachimi adds **30** to the party’s Token capacity. Starlight rewards generate Tokens even at full personal Starlight. Toggle active and passive boosts separately.
- **Joining and leaving** — Balances merge when you join. On leaving, take up to **30 Tokens** from your remaining contribution. If capacity falls, the excess balance freezes.
- **Exchanging Tokens** — Trade **2** available personal Tokens for **1 Star Coin**, up to **3 Star Coins** per exchange with a **1-minute** cooldown.

### Global events (12 → 14 in the public pool)

- **Money Bomb** — Pass the bomb to another player with a transfer. When the **3-minute** timer runs out, it explodes for **8 damage** within **4 blocks**.
- **Chip Clearance** — Gain **1** Chip Shop refresh and **5 Star Coins** off your next purchase, down to a minimum price of **5 Star Coins**.
- **Bonnie’s Undercover Investigation** — This event runs outside the public pool. Bonnie marks an Investigation Target. Killing that target can trigger the event even across parties. The investigator and the player who triggered it take part in the first **3 stages**. Both parties join for Truth Revealed.

### Companions (requires a compatible add-on)

- **Equipment** — Companions can use dice, signs and cards, join global events and build their own Healing, Starlight and Charge. Native and accessory slots share capacity and research permits. Inactive equipment stays in place.
- **Pooling Starlight** — When you run short of Starlight, select companions individually in the Card Shop. Preview each deduction and remaining balance, along with the total Star Coins you’ll receive. Owners set the Token budget for companions wearing AI signs. It defaults to **0**.
- **Warp Engine** — Companions can now use Nether Star Dice and Survey Satellite. Following an owner’s teleport within **5 seconds** can trigger Warp Engine. Portal travel has a **3:00** cooldown.

## Advancements and guides

- **Advancements** — A dedicated Astral Dice tab offers **109 advancements** for collecting equipment, completing research, using skills, working together and awakening signs.
- **Ren’s Rulebook** — Key hints follow your bindings. Click the book icon on the last page to open your copy of Mimi’s Design Notes. If you don’t own one, the recipe viewer can show you how to craft it.
- **Mimi’s Design Notes** — Use the index, search, bookmarks and entry links to find upgrade materials, chip schools, worked examples and altar recipes. Entries identify their add-on, and compatible add-ons can include a companion chapter.

## Combat and balance changes

### Melee, dodging and Counter

- **Starting dice combat** — Wear a die and attack in melee with a valid main-hand weapon. Swords, axes, spears, maces and some combination weapons qualify. Ordinary tools do not. When a regular mob attacks a player without a die, both sides roll **1**.
- **Weapon points** — With or without a die, subtract **5 points** from the melee contribution of swords and axes and **3** from other qualifying weapons. Vanilla swords, axes and spears below diamond contribute no weapon points. On a player’s regular melee hit with a qualifying weapon, the difference between attack and defense has a floor of **1** before further damage reduction.
- **Enchantments and bonuses** — Enchantment damage depends on the target hit and does not multiply on critical hits. Full Power Attack applies its **1.5×** multiplier after battle cards. Utility Knife’s Healing bonus, Flashlight and Star Coin Hammer then add to the same hit, so defense applies once.
- **Dodge** — A higher defense roll or a defensive **6** gives you a chance to dodge. A forced attack roll of **0** guarantees a dodge.
- **Counter** — Counter stacks from different sources share a pool. An enemy melee hit still spends **1 stack** to start **10 seconds** of counters. Further counters in that window cost no stacks. A counter cannot trigger a Blessing or another counter.

### Mob defense and enhanced enemies

- **Extra defense** — Each mob keeps its initial roll. Further defense increases depend on the age of the world.
  - **Ordinary vanilla mobs** — Start at **1–4**, gain 1 every **10 in-game days** and cap at **8**.
  - **Enhanced mobs, elites and bosses** — Start at **4–8**, gain 1 every **5 in-game days** and cap at **20**.
- **Enhanced enemies** — Enemies outside the elite and boss lists qualify at **30** maximum health or **10** converted defense, excluding growth over time. They keep their usual drops and count as ordinary kills for culling. They do not count toward Pursuit.

### Sign skills and recipes

- **Active cooldowns** — Each sign has its own timer. Some begin when the effect ends. Manually removing and re-equipping a restricted sign restarts its base cooldown for the wearer. Teammates and companions keep their buffs, shields and Counter stacks.
- **Big Fat Fish** — Now craftable. Pay Star Coins up front for an assignment. Once the recipient meets the card or combat goal, a roll determines the coin and healing rewards. Eating also helps players low on coins.
- **Mimi** — Earn 1 Chip Voucher after returning **50 battle cards**, reduced to **40** at LV5.
- **Jasmine** — Gain 1 point every **500 meters** walked, or every **250 meters** with her potential active. Bonuses alternate between attack and defense, up to **+10** each. At LV5 gain **+3 attack** during the active skill and **+3 defense** at full passive stacks.
- **Misaki** — Target an enemy with a slash, build sword energy and spend it on a legendary blade.
- **Moses** — Lock a marked opponent’s roll in combat. Dodging and countering build precision.
- **Ren** — The mouse shield provides a separate **6 points** of absorption.
- **Pandaman** — Taunt controls enemies without dealing damage. Hamburger, Chocolate Cake, Donut and Luxurious Feast build Counter stacks.
- **Komachi** — After every **3 effect cards**, copy the last one and gain another **+1 damage** on subsequent effect cards and chips.
- **Z3000** — A hostile kill now cuts the remaining active cooldown by **10% instead of 33%**, at most once per minute. The passive attack cap drops from **+12 to +10**.
- **HaiQing** — Marking and killing a target now pay separate rewards.
- **Rin** — Living Page reaches **16 blocks**, increasing to **24** at LV5.
- **Lulu** — The passive can trigger on the first hit and then at most once every **15 seconds**.
- **Papara and Nancy Lu** — Papara heals based on health actually lost by the target. Nancy Lu becomes fully invisible after teleporting and breaks stealth by attacking.
- **Zhao and Teru** — Both can target allied companions. Teru’s summoning skill rounds the attack and defense bonuses up separately.
- **Hanna** — Teaming up with Ema can grant extra doll-making stacks.
- **KAngel and Ame** — KAngel gains fans through combat interactions. Ame builds Love when hurt and can use her active skill to heal herself.
- **Jill** — Mix 1 card of each of the three categories for **2 extra Star Coins**.
- **Alana** — Iron Maiden lasts **20 seconds**, increasing to **30** at LV5.
- **LingLing** — Energy Surge costs no Charge. Every **2 Charge stacks** grant **+1 attack and +1% movement speed** during the skill, up to **+10 attack and +10% movement speed**.
- **Megas and Sykes** — Precision strikes deal skill damage. Each caster builds Abyss Mark stacks separately.
- **Rarity and crafting** — Several recipes use different ingredients or layouts. **7 signs** change rarity.
  - **Epic → Legendary** — Moses and Ren.
  - **Rare → Epic** — HaiQing, Nardis and Alana.
  - **Legendary → Epic** — Fen and Teru.

### Dice tiers and equipped cards

- **Crafting a higher tier** — Tier upgrades reset the die to **0 stars** and return its cards to your inventory. Same-tier variants keep stars and cards. Anvil upgrades cost **10 experience levels** per star by default. Fully starred Nether Star Dice have **8 chip slots**.
- **Changing cards during a Blessing** — New defense cards work immediately. New attack cards start adding damage and losing durability with the next Blessing. At round end, each active Charge card spends 1 use. Together they grant **1 Full Power Attack**.
- **Card rolls** — ATK UP and DEF UP roll **2–6** for (L) and **3–10** for (G). Both (G) cards are now Epic. Gawu Cut rolls **4–20**. New cards use the configured starting durability. Existing cards keep their remaining uses.
- **Shadow Attack** — No longer applies Darkness. Hitting a hostile mob clears its aggression for **3 seconds**, once per mob. Hitting a player neither triggers Counter nor deals Counter damage back to you.
- **Effect cards** — Fight Fire with Fire now grants **30 seconds** of Regeneration after its delay. Repeated uses of Berserk, King’s Power and Immovable can raise them to **level III**.

### Chip schools and shops

- **Obtaining chips** — Finished and blank chips lose their crafting recipes. The Card Trader and Chip Merchant retire. Locked chips hide their details and cannot be obtained or equipped.
- **School limit** — Equip up to **2 schools** at once. The shop checks your permits, excludes chips you own and offers at most **2 schools** per page. With both schools equipped, you’ll see only those two and chips without a school.
- **Chip Vouchers** — A voucher pays for the whole purchase before you spend any coins and leaves the next price unchanged. Manual refreshes still spend a refresh.
- **Stack limits** — Healing and Starlight each cap at **30 stacks**. Mark and Charge each cap at **20**. Each Healing stack restores **2 health**. Having Charge cuts the shared effect card cooldown from **45 to 30 seconds**.
- **Utility Knife and Star Coin Hammer** — Both knives require at least **70%** health for their attack and Healing damage bonuses. Start a Blessing with at least **30 Star Coins** and the hammer spends **12** to add **30%** of your original balance as damage, capped at **60**.
- **Friendship Badge and ATM** — Healing someone else, gifting Healing stacks separately or transferring coins gives both players **2 Healing stacks** with Friendship Badge. Sending coins with ATM also grants both players **1 Starlight and 2 Star Coins**.
- **Charge chips** — Electric Core spends **1–6 Charge stacks** based on the remaining cooldown to ready an active skill immediately. Extra Battery shortens active cooldowns by **30%**. Shock Gloves and Electromagnetic Gun lightning no longer starts fires.

### Loot and kill rewards

- **Mystery Flash Drives** — By default, regular loot chests have an **8%** chance to contain a drive and rare chests have a **15%** chance. Of the drives found in rare chests, **10%** are Neon.
- **Star Coins** — Ordinary enemies have a base **15%** chance to drop 1 Star Coin. Elites drop **1–3** and bosses drop **15–30**. Ender Dragon rewards land beside the exit fountain.
- **Star Plates** — When defeating an elite, Golden Dice give a **3%** chance of a Star Plate. Diamond tier or higher raises it to **7%**.
- **Golden Star Plates** — Loot chests and combat replace crafting. With a diamond-tier die or better, elites have a **3%** chance to drop one and bosses always drop one.
- **Elite armor** — Non-guaranteed armor drops from listed elites fall to **25%** of their former rate. The Looting bonus falls in proportion. Picked-up gear, weapons and loot table drops are unchanged.

### Global events and party notifications

- **Participants** — Global events reach online players across dimensions on the same server, excluding spectators.
- **Learn from Others and Problem Delivery** — Learn from Others heals or damages for **6**. Problem Delivery deals damage every **3 seconds**, up to **5 times**.
- **Hand Erasure, Crowded Passage and Battle Frenzy** — Hand Erasure clears equipped cards and removes **1 random card** from the inventory. Crowded Passage gathers affected players around one participant. Battle Frenzy deals out ATK UP (G).
- **Party notifications** — Chat reports invitations, rivalry changes, incoming transfers and card gifts. Recipients can see who sent coins or used an allied skill. Map integrations show teammates without duplicating existing markers.

### Interface and visuals

- **Target selection** — A.L., Jill, Ema and Big Fat Fish can search the list, check health and double-click or confirm a choice. Rebind selection, self-targeting and cancel separately. Corner markers, range rings and landing crystals show which targets are valid.
- **Status and inventory** — Icons track sign cooldowns, Full Power Attack and Utility Knives. Dice tooltips show slots. When no plays remain, effect cards show a cooldown overlay in the inventory and hotbar. The combat display includes equipped stat bonuses.
- **Skill and event visuals** — Lasers, bricks, Railgun, Directional Blast, orbital bombardment, Living Page, sword skills and shooting stars have new effects. Long titles scroll on event cards. The first cancel attempt asks for confirmation.
- **Client settings** — Wallet button position and tooltip border compatibility are now saved on the client. Upgrading backs up and migrates old settings, keeping existing client preferences first.

## Bug fixes

### Effect cards and damage

- **Critical hits** — Fixed an attribute mod interaction that could give effect cards an extra critical hit roll and raise damage above the listed value. Mark and on-hit chip bonuses still apply.
- **Komachi’s third card** — Anti-Monster Laser, Anti-Monster Brick, Railgun, Directional Blast and Living Page use the flat bonuses you had when playing them. The new bonus earned on the third card applies from the next card onward, even if the third hit is still pending.
- **Switching weapons** — Melee with Living Page, ordinary items or ineligible tools no longer starts dice combat. Swapping weapons mid-swing cannot borrow the new weapon’s points. Weapon penalties leave the player’s base attack intact.
- **Damage bonuses** — Corrected enchanted mob attacks, simultaneous Strength and Weakness, opening hits from stealth and mace strikes. Ranged hits, gunfire and extra damage no longer count as regular melee. Outside spells no longer inherit Astral Dice armor penetration.
- **Blocking and damage numbers** — Fixed incorrect blocks and missing credit for health lost by non-player targets in combat advancements. Damage numbers appear for the attacker only. Taking damage yourself no longer displays them.
- **Contact Made** — The first ranged hit on a marked target counts if it deals the Mark bonus damage. No follow-up hit from a chip is required.

### Signs and companion skills

- **Removing and re-equipping signs** — Fixed cooldowns after re-equipping, logging in after removing a die or upgrading in place. Removing a sign clears only your control over enemies. Other players’ control and bonuses already granted to allies remain.
- **Miss Claude and Nancy Lu** — Miss Claude now cleanses herself and gains Special Permit for **0:30** even outside the target area. Restricted cannot be dispelled. Fixed bonuses counting twice on Nancy Lu. Some signs now correctly display their passive bonuses at full stacks.
- **Landing and costs** — Amakawa Souri checks for a safe landing before teleporting and Sherry checks before throwing. Companion skills recheck the owner, equipment, target and cost before charging for the action.
- **Assignments and allies** — Big Fat Fish assignments end if a participating companion changes owners or its owner logs out. Earned rewards remain and future rewards cannot pass to a new owner. Fixed allied skills treating neutral characters as enemies.

### Shops, trades and loot

- **Mimi’s restock** — Restocking now uses the regular random pool, excluding exclusive cards and Full Power Attack. Another player’s exclusive battle cards can no longer be equipped in your die.
- **Double chests and loot** — First-chest gifts and research credit now go to the correct double chest even beside another pair. Fixed duplicate loot and swapped Star Plate and Golden Star Plate chances in some chests.
- **Trading and harvesting** — Fixed missing research credit for some villager trades, custom containers and bulk harvests. Finished chips, signs and unrelated items no longer appear in bounty rewards.
- **Containers and exchanges** — Fixed conflicts when quick-moving items or trading. The Starlight exchange explains how to select individual companions and requires a new preview if the quote expires.

### Advanced commissions and saved progress

- **Dual Drills** — When a boss kill doesn’t count, the terminal distinguishes between a missing Blessing, an incomplete pair of schools and a mid-round change of schools. Unfinished progress resets when the Blessing ends.
- **Site Siege** — Towers, bridges and the ship belonging to one End City share a kill count. Switching towers or boarding the ship keeps your progress. Separately generated sites still count individually.
- **Companion equipment** — Rebuilding slots, reloading data or temporarily losing track of the owner could unequip items, remove bonuses twice or crash the server. Changing dice now checks all chips still in their slots.
- **Shared equipment slots** — Fixed crashes on kills and when removing add-on equipment from combined companion slots. Other items now finish unequipping even if one add-on sign fails.
- **Reconnects and reloads** — Fixed incorrect extra plays after reconnecting, new accessory slots remaining unusable after a reload and cosmetic items disappearing when slots changed.

### Controls, tooltips and guides

- **Targeting** — Fixed conflicts between targeting, attacking, using items and other shortcuts. Invalid targets give clearer feedback, and owners and companions no longer interrupt each other’s selection.
- **Item and status tooltips** — Corrected line breaks for Star Coin Hammer, Living Page and Concealment. Fixed the colors for Shadow Attack’s duration, Dodge Counter’s stack count and LingLing’s bonus caps.
- **Equipment details** — Fixed duplicate attributes, missing chip slot counts and inconsistent sign upgrade and cooldown text. Hid extra tentacle nameplates and reduced overlap between status bars and prompts.
- **Guides and terminal** — Filled missing guide glyphs in all four languages. Corrected quotation marks around world names, event icons, guide key hints and recipe displays. Reading positions and bookmarks carry over.

## Feedback

When [reporting an issue](https://github.com/merlin-kitsune/astral_dice/issues), include your Minecraft version, loader, Astral Dice and StarEngine versions, and the steps that led to the problem. For crashes, attach the crash report.
