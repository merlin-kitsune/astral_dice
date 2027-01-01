# Changelog (English)

> This file contains the English changelog only. Chinese version: [`CHANGELOG_ZH.md`](CHANGELOG_ZH.md).
> The two files correspond one-to-one by version number: each version appears once in both files, and every change must update both together — never only one side.
> Convention: later edits to an entry already recorded for this version are merged into that entry — only the final version is kept, no “updated again” follow-ups.

## 2.0.0-rc.3

- Sword in the Stone - Legendary now strikes enemies within 16 blocks, down from 24. Falling swords now whistle through the air and ring on impact.
- Energy Surge on the LingLing Sign now grants 1 ATK per 2 stacks of Charge without a movement speed bonus. The sign no longer adds 5 damage in dice combat against targets held by an Enhanced Barricade.
- Enhanced Barricade now pulls enemies within 8 blocks instead of 12 and only applies Slowness. Durability drops from 50 to 30. Every 5 seconds it loses 1 durability per trapped target, up to 5. Its lifetime drops from 20 to 10 minutes.
- Standard Sight and Eagle Eye Sight now work only in dice combat. During Dice God's Blessing, their mark cooldowns are 10 and 5 seconds respectively and run independently. Eagle Eye Sight deals 2 extra damage per stack after applying marks, including the new stacks. This damage still applies during the cooldown.
- Bank Card - Unlimited Balance now pays only you when you have no team. Teammates in your dimension still receive Star Coins.
- Raging Wave Charm now deals 2 damage to you per effect card played, up from 1. At 5 HP or less, playing a card triggers neither self-damage nor the charm’s Counterattack charge. Gaining cards still restores HP.
- Healing now caps at 20 stacks, down from 30. Item counters and the guide reflect the new cap.
- Fixed Money Bomb missing nearby targets with Touhou Little Maid Spell installed. The holder and each player or mob within 4 blocks take 8 points of self-damage.
- Single-type hits now clear lingering damage numbers of the other color. Maid attacks now show damage numbers to their owner in the same dimension.
- This build targets TLMDice 1.0.0-pre.7 for testing. Players using 1.0.0-pre.6 can keep it installed.

## 2.0.0-rc.2

- Komachi’s Duplicator now boosts Effect Card damage only. The tooltip and Mimi’s Design Notes no longer list chips.
- Apothic Attributes still applies to Astral Dice melee hits. It no longer modifies other Astral Dice damage, including Effect Cards, skills, chips and counters.
- Riders can no longer dismount early during Luka’s Unstoppable. The ride still ends when time runs out or a hazard interrupts it.
- In Mimi’s Design Notes, add-on chapters now follow Terms and Keys. Add-on dice, chips and other entries appear at the end of their respective categories.
- The loader now checks Curios API and installed Astral Dice add-ons at startup and reports outdated versions.

## 2.0.0-rc.1

Player-facing changes since **1.6.4**. [Player changelog and installation requirements](release/2.0.0-rc.1/PLAYER_CHANGELOG.md)

* **Sign upgrades** — All **42** character signs can now reach **LV6** at the Astral Anvil. Fanny, Lulu and Jasmine are the first to unlock their potential.
* **Chip research** — The Party Community Terminal offers **16 commissions** across 5 Mystery Flash Drives. Complete research to unlock chip schools and Advanced chips.
* **New equipment** — Find **6 new signs, 11 chips, 1 battle card and 3 effect cards**. You can now craft the Big Fat Fish Sign, too.
* **Multiplayer** — Form a party from your inventory. Four AI characters share a party Token wallet. Two new global events join the pool, and Bonnie gets her own Undercover Investigation.
* **Combat and exploration** — Melee weapons, mob defense and Star Plate drops have changed. **109 new advancements** cover everything from collecting equipment to awakening a sign.

### New Content

#### Signs & Skills

**New signs (6 new, 36 → 42 total)**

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

**Astral Anvil and sign levels**

- **Upgrade equipped items** — Click a worn sign or die to fill the material slots and see what you still need. Click again to undo, or double-click the result to upgrade without unequipping it.
- **Sign levels** — Hold Shift to preview upgrades. Levels stay with the sign. All 42 character signs can reach **LV6**. Reaching the cap grants **2** Chip Shop refreshes. While wearing both a die and a max-level sign, gain **1 extra refresh** each time you upgrade a die’s stars or tier.
- **Upgrade costs** — LV1 through LV6 cost **3 / 6 / 9 / 12 / 15 / 18 experience levels** and **15 / 20 / 25 / 30 / 40 / 50 Star Coins**, respectively. The first three upgrades also require **1 / 3 / 6 Star Plates**, followed by **2 and 5 Golden Star Plates**, then **1 Nether Star**.
- **Awakening** — Awaken an eligible LV6 sign for **30 experience levels, 60 Star Coins and 1 Magic Core**. An awakened sign only works at its full potential if the wearer has also unlocked that character’s potential. With Netherite Dice or Nether Star Dice equipped, the Wither drops **1 core** and the Ender Dragon drops **3**.

**The first 3 sign awakenings**

- **Fanny** — Each use of the active skill lets you reroll the **2 event choices** together **once**. The selection timer keeps running.
- **Lulu** — Every **2 Healing stacks** spent spawn 1 little slime within 6 blocks, up to 2 per trigger. Pick one up for **2 Healing stacks** and **4 health**. Uncollected slimes melt after 10 minutes.
- **Jasmine** — With her potential active, walking bonuses take **250 meters instead of 500**. Gain Luck while equipped. Her active skill also grants Resistance and Fire Resistance for **2:00**.

#### Items, Chips & Trading

**Party Community Terminal (5 drives, 16 commissions)**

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

**New chips (11 new, pool 70 → 81)**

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

**New cards (battle cards 12 → 13, effect cards 19 → 22)**

- **Dodge Counter (defense)** — Costs **3**, has **50 durability** and grants **+20% dodge chance**. Regular hits use durability. A dodge grants 1 Counter stack for the next hit.
- **Donut** — Restore **6 health** to yourself or an ally, or **10** if the target is at or below **50%** health.
- **Keep it up!** — The target and allies within **5 blocks** gain **+2 attack** for **2:00**. Reapplying it refreshes the duration.
- **Assault Challenge** — Teleport beside a neutral or hostile target within **16 blocks**. Keep the card if there is no safe landing spot.

#### State, Persistence & Sync

**Party controls and transfers**

- **Forming a party** — Search for players, invite them, transfer leadership or set permanent rivals from your inventory. Leaders can invite an existing team in bulk. Each member decides whether to join. Teammates appear in yellow on nameplates and in the player list.
- **Friend or foe** — Players outside your party start neutral. Fighting makes them temporary enemies until death or logout. Some allied skills now reach teammates in other dimensions.
- **Star Coin transfers** — Send coins to other online players on the server from the Card Shop. Teammates appear first.

**Shared Token wallet**

- **Earning Tokens** — Each player wearing Big Fat Fish, Miss Claude, Dragon Girl or Hachimi adds **30** to the party’s Token capacity. Starlight rewards generate Tokens even at full personal Starlight. Toggle active and passive boosts separately.
- **Joining and leaving** — Balances merge when you join. On leaving, take up to **30 Tokens** from your remaining contribution. If capacity falls, the excess balance freezes.
- **Exchanging Tokens** — Trade **2** available personal Tokens for **1 Star Coin**, up to **3 Star Coins** per exchange with a **1-minute** cooldown.

**Global events (12 → 14 in the public pool)**

- **Money Bomb** — Pass the bomb to another player with a transfer. When the **3-minute** timer runs out, it explodes for **8 damage** within **4 blocks**.
- **Chip Clearance** — Gain **1** Chip Shop refresh and **5 Star Coins** off your next purchase, down to a minimum price of **5 Star Coins**.
- **Bonnie’s Undercover Investigation** — This event runs outside the public pool. Bonnie marks an Investigation Target. Killing that target can trigger the event even across parties. The investigator and the player who triggered it take part in the first **3 stages**. Both parties join for Truth Revealed.

**Companions (requires a compatible add-on)**

- **Equipment** — Companions can use dice, signs and cards, join global events and build their own Healing, Starlight and Charge. Native and accessory slots share capacity and research permits. Inactive equipment stays in place.
- **Pooling Starlight** — When you run short of Starlight, select companions individually in the Card Shop. Preview each deduction and remaining balance, along with the total Star Coins you’ll receive. Owners set the Token budget for companions wearing AI signs. It defaults to **0**.
- **Warp Engine** — Companions can now use Nether Star Dice and Survey Satellite. Following an owner’s teleport within **5 seconds** can trigger Warp Engine. Portal travel has a **3:00** cooldown.

#### Text & Handbook

- **Advancements** — A dedicated Astral Dice tab offers **109 advancements** for collecting equipment, completing research, using skills, working together and awakening signs.
- **Ren’s Rulebook** — Key hints follow your bindings. Click the book icon on the last page to open your copy of Mimi’s Design Notes. If you don’t own one, the recipe viewer can show you how to craft it.
- **Mimi’s Design Notes** — Use the index, search, bookmarks and entry links to find upgrade materials, chip schools, worked examples and altar recipes. Entries identify their add-on, and compatible add-ons can include a companion chapter.

### Content & Balance

#### Damage & Resolution

**Melee, dodging and Counter**

- **Starting dice combat** — Wear a die and attack in melee with a valid main-hand weapon. Swords, axes, spears, maces and some combination weapons qualify. Ordinary tools do not. When a regular mob attacks a player without a die, both sides roll **1**.
- **Weapon points** — With or without a die, subtract **5 points** from the melee contribution of swords and axes and **3** from other qualifying weapons. Vanilla swords, axes and spears below diamond contribute no weapon points. On a player’s regular melee hit with a qualifying weapon, the difference between attack and defense has a floor of **1** before further damage reduction.
- **Enchantments and bonuses** — Enchantment damage depends on the target hit and does not multiply on critical hits. Full Power Attack applies its **1.5×** multiplier after battle cards. Utility Knife’s Healing bonus, Flashlight and Star Coin Hammer then add to the same hit, so defense applies once.
- **Dodge** — A higher defense roll or a defensive **6** gives you a chance to dodge. A forced attack roll of **0** guarantees a dodge.
- **Counter** — Counter stacks from different sources share a pool. An enemy melee hit still spends **1 stack** to start **10 seconds** of counters. Further counters in that window cost no stacks. A counter cannot trigger a Blessing or another counter.

**Mob defense and enhanced enemies**

- **Extra defense** — Each mob keeps its initial roll. Further defense increases depend on the age of the world.
  - **Ordinary vanilla mobs** — Start at **1–4**, gain 1 every **10 in-game days** and cap at **8**.
  - **Enhanced mobs, elites and bosses** — Start at **4–8**, gain 1 every **5 in-game days** and cap at **20**.
- **Enhanced enemies** — Enemies outside the elite and boss lists qualify at **30** maximum health or **10** converted defense, excluding growth over time. They keep their usual drops and count as ordinary kills for culling. They do not count toward Pursuit.

#### Signs & Skills

**Sign skills and recipes**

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

#### Items, Chips & Trading

**Dice tiers and equipped cards**

- **Crafting a higher tier** — Tier upgrades reset the die to **0 stars** and return its cards to your inventory. Same-tier variants keep stars and cards. Anvil upgrades cost **10 experience levels** per star by default. Fully starred Nether Star Dice have **8 chip slots**.
- **Changing cards during a Blessing** — New defense cards work immediately. New attack cards start adding damage and losing durability with the next Blessing. At round end, each active Charge card spends 1 use. Together they grant **1 Full Power Attack**.
- **Card rolls** — ATK UP and DEF UP roll **2–6** for (L) and **3–10** for (G). Both (G) cards are now Epic. Gawu Cut rolls **4–20**. New cards use the configured starting durability. Existing cards keep their remaining uses.
- **Shadow Attack** — No longer applies Darkness. Hitting a hostile mob clears its aggression for **3 seconds**, once per mob. Hitting a player neither triggers Counter nor deals Counter damage back to you.
- **Effect cards** — Fight Fire with Fire now grants **30 seconds** of Regeneration after its delay. Repeated uses of Berserk, King’s Power and Immovable can raise them to **level III**.

**Chip schools and shops**

- **Obtaining chips** — Finished and blank chips lose their crafting recipes. The Card Trader and Chip Merchant retire. Locked chips hide their details and cannot be obtained or equipped.
- **School limit** — Equip up to **2 schools** at once. The shop checks your permits, excludes chips you own and offers at most **2 schools** per page. With both schools equipped, you’ll see only those two and chips without a school.
- **Chip Vouchers** — A voucher pays for the whole purchase before you spend any coins and leaves the next price unchanged. Manual refreshes still spend a refresh.
- **Stack limits** — Healing and Starlight each cap at **30 stacks**. Mark and Charge each cap at **20**. Each Healing stack restores **2 health**. Having Charge cuts the shared effect card cooldown from **45 to 30 seconds**.
- **Utility Knife and Star Coin Hammer** — Both knives require at least **70%** health for their attack and Healing damage bonuses. Start a Blessing with at least **30 Star Coins** and the hammer spends **12** to add **30%** of your original balance as damage, capped at **60**.
- **Friendship Badge and ATM** — Healing someone else, gifting Healing stacks separately or transferring coins gives both players **2 Healing stacks** with Friendship Badge. Sending coins with ATM also grants both players **1 Starlight and 2 Star Coins**.
- **Charge chips** — Electric Core spends **1–6 Charge stacks** based on the remaining cooldown to ready an active skill immediately. Extra Battery shortens active cooldowns by **30%**. Shock Gloves and Electromagnetic Gun lightning no longer starts fires.

**Loot and kill rewards**

- **Mystery Flash Drives** — By default, regular loot chests have an **8%** chance to contain a drive and rare chests have a **15%** chance. Of the drives found in rare chests, **10%** are Neon.
- **Star Coins** — Ordinary enemies have a base **15%** chance to drop 1 Star Coin. Elites drop **1–3** and bosses drop **15–30**. Ender Dragon rewards land beside the exit fountain.
- **Star Plates** — When defeating an elite, Golden Dice give a **3%** chance of a Star Plate. Diamond tier or higher raises it to **7%**.
- **Golden Star Plates** — Loot chests and combat replace crafting. With a diamond-tier die or better, elites have a **3%** chance to drop one and bosses always drop one.
- **Elite armor** — Non-guaranteed armor drops from listed elites fall to **25%** of their former rate. The Looting bonus falls in proportion. Picked-up gear, weapons and loot table drops are unchanged.

#### State, Persistence & Sync

**Global events and party notifications**

- **Participants** — Global events reach online players across dimensions on the same server, excluding spectators.
- **Learn from Others and Problem Delivery** — Learn from Others heals or damages for **6**. Problem Delivery deals damage every **3 seconds**, up to **5 times**.
- **Hand Erasure, Crowded Passage and Battle Frenzy** — Hand Erasure clears equipped cards and removes **1 random card** from the inventory. Crowded Passage gathers affected players around one participant. Battle Frenzy deals out ATK UP (G).
- **Party notifications** — Chat reports invitations, rivalry changes, incoming transfers and card gifts. Recipients can see who sent coins or used an allied skill. Map integrations show teammates without duplicating existing markers.

#### Text & Handbook

**Interface and visuals**

- **Target selection** — A.L., Jill, Ema and Big Fat Fish can search the list, check health and double-click or confirm a choice. Rebind selection, self-targeting and cancel separately. Corner markers, range rings and landing crystals show which targets are valid.
- **Status and inventory** — Icons track sign cooldowns, Full Power Attack and Utility Knives. Dice tooltips show slots. When no plays remain, effect cards show a cooldown overlay in the inventory and hotbar. The combat display includes equipped stat bonuses.
- **Skill and event visuals** — Lasers, bricks, Railgun, Directional Blast, orbital bombardment, Living Page, sword skills and shooting stars have new effects. Long titles scroll on event cards. The first cancel attempt asks for confirmation.
- **Client settings** — Wallet button position and tooltip border compatibility are now saved on the client. Upgrading backs up and migrates old settings, keeping existing client preferences first.

### Bug Fixes

#### Damage & Resolution

- **Critical hits** — Fixed an attribute mod interaction that could give effect cards an extra critical hit roll and raise damage above the listed value. Mark and on-hit chip bonuses still apply.
- **Komachi’s third card** — Anti-Monster Laser, Anti-Monster Brick, Railgun, Directional Blast and Living Page use the flat bonuses you had when playing them. The new bonus earned on the third card applies from the next card onward, even if the third hit is still pending.
- **Switching weapons** — Melee with Living Page, ordinary items or ineligible tools no longer starts dice combat. Swapping weapons mid-swing cannot borrow the new weapon’s points. Weapon penalties leave the player’s base attack intact.
- **Damage bonuses** — Corrected enchanted mob attacks, simultaneous Strength and Weakness, opening hits from stealth and mace strikes. Ranged hits, gunfire and extra damage no longer count as regular melee. Outside spells no longer inherit Astral Dice armor penetration.
- **Blocking and damage numbers** — Fixed incorrect blocks and missing credit for health lost by non-player targets in combat advancements. Damage numbers appear for the attacker only. Taking damage yourself no longer displays them.
- **Contact Made** — The first ranged hit on a marked target counts if it deals the Mark bonus damage. No follow-up hit from a chip is required.

#### Signs & Skills

- **Removing and re-equipping signs** — Fixed cooldowns after re-equipping, logging in after removing a die or upgrading in place. Removing a sign clears only your control over enemies. Other players’ control and bonuses already granted to allies remain.
- **Miss Claude and Nancy Lu** — Miss Claude now cleanses herself and gains Special Permit for **0:30** even outside the target area. Restricted cannot be dispelled. Fixed bonuses counting twice on Nancy Lu. Some signs now correctly display their passive bonuses at full stacks.
- **Landing and costs** — Amakawa Souri checks for a safe landing before teleporting and Sherry checks before throwing. Companion skills recheck the owner, equipment, target and cost before charging for the action.
- **Assignments and allies** — Big Fat Fish assignments end if a participating companion changes owners or its owner logs out. Earned rewards remain and future rewards cannot pass to a new owner. Fixed allied skills treating neutral characters as enemies.

#### Items, Chips & Trading

- **Mimi’s restock** — Restocking now uses the regular random pool, excluding exclusive cards and Full Power Attack. Another player’s exclusive battle cards can no longer be equipped in your die.
- **Double chests and loot** — First-chest gifts and research credit now go to the correct double chest even beside another pair. Fixed duplicate loot and swapped Star Plate and Golden Star Plate chances in some chests.
- **Trading and harvesting** — Fixed missing research credit for some villager trades, custom containers and bulk harvests. Finished chips, signs and unrelated items no longer appear in bounty rewards.
- **Containers and exchanges** — Fixed conflicts when quick-moving items or trading. The Starlight exchange explains how to select individual companions and requires a new preview if the quote expires.

#### State, Persistence & Sync

- **Dual Drills** — When a boss kill doesn’t count, the terminal distinguishes between a missing Blessing, an incomplete pair of schools and a mid-round change of schools. Unfinished progress resets when the Blessing ends.
- **Site Siege** — Towers, bridges and the ship belonging to one End City share a kill count. Switching towers or boarding the ship keeps your progress. Separately generated sites still count individually.
- **Companion equipment** — Rebuilding slots, reloading data or temporarily losing track of the owner could unequip items, remove bonuses twice or crash the server. Changing dice now checks all chips still in their slots.
- **Shared equipment slots** — Fixed crashes on kills and when removing add-on equipment from combined companion slots. Other items now finish unequipping even if one add-on sign fails.
- **Reconnects and reloads** — Fixed incorrect extra plays after reconnecting, new accessory slots remaining unusable after a reload and cosmetic items disappearing when slots changed.

#### Text & Handbook

- **Targeting** — Fixed conflicts between targeting, attacking, using items and other shortcuts. Invalid targets give clearer feedback, and owners and companions no longer interrupt each other’s selection.
- **Item and status tooltips** — Corrected line breaks for Star Coin Hammer, Living Page and Concealment. Fixed the colors for Shadow Attack’s duration, Dodge Counter’s stack count and LingLing’s bonus caps.
- **Equipment details** — Fixed duplicate attributes, missing chip slot counts and inconsistent sign upgrade and cooldown text. Hid extra tentacle nameplates and reduced overlap between status bars and prompts.
- **Guides and terminal** — Filled missing guide glyphs in all four languages. Corrected quotation marks around world names, event icons, guide key hints and recipe displays. Reading positions and bookmarks carry over.

## 2.0.0-pre.12

### Changes

- Updated to StarEngine 2.0.0-pre.6. Add-ons can read defense before rolls and limit a companion to Curios equipment. Saved equipment now survives slot reconstruction before the owner and inventory are ready.

## 2.0.0-pre.11

### Changes

- Updated to StarEngine 2.0.0-pre.5. Add-ons can preview and confirm recycling and random returns, ordered bombardment costs and strikes, explicit throw destinations, and dragon scales and the owner’s Token budget. Orders recheck ownership, equipment, targets and costs before spending anything.

## 2.0.0-pre.10

### Changes

- Updated to StarEngine 2.0.0-pre.4. Add-ons can check individual sign materials, inspect a pending gate and its lifetime, and ask a companion wearing the merchant sign to open the owner's ordinary shop. The companion gets the cooldown and the owner's existing benefits apply. An active selection or event animation prevents opening. Companions cannot equip or spend another holder’s bound combat cards.
- Fixed a server crash when kills or other sign hooks sorted a read-only sign list from a companion's merged equipment.

## 2.0.0-pre.9

### Changes

- Companion add-ons can provide native equipment alongside Curios. Both inventories share dice, sign, chip, school and research limits. Suspended equipment stays in its original slot. Requires StarEngine 2.0.0-pre.3.
- Both Utility Knives now require at least 70% health for their attack and Healing bonuses. The status icon follows the same threshold.
- Eligible main-hand weapons contribute fewer melee points with or without a die. Swords and axes (including paxels) lose 5 points and other weapons lose 3. Vanilla swords, axes and spears below diamond contribute no points. Eligible player melee hits retain at least 1 point before further mitigation.
- Vanilla monsters gain 1–4 defense per individual, or 4–8 for enhanced mobs, elites and bosses. The bonus grows by 1 every 10 days of elapsed world ticks for regular monsters (up to 8) and every 5 days for the other three groups (up to 20).
- Melee attacks and the HUD retain the player’s own base attack. Weapon penalties use the equipment combatant’s main hand at the start of each hit. The Healing bonuses from Utility Knives, both Flashlights and the Star Coin Hammer now join the same hit after critical and Full Power multipliers. Defense applies once. Eagle Eye Sight and other independent damage remain separate.
- Hostile mobs outside the elite and boss lists become enhanced at 30 maximum health or 10 defense, before the individual and world-age bonus. They keep their usual drops and have no Elite label in Jade. Clean Sweep counts them as regular kills of their original type. They give no elite credit and do not count for Pursuit. Twilight Forest’s Death Tomes and Skeleton Druids leave the default elite list.
- Listed elites now drop worn armor at a quarter of the previous rate, including Looting bonuses. Guaranteed drops, picked-up gear, weapons and loot tables are unchanged. Regular mobs, enhanced mobs and bosses are unaffected.
- Clarified how LingLing’s Energy Surge scales with Charge and how Interceptor counts targets. The activation message now shows the actual Attack Power and Movement Speed bonuses.

## 2.0.0-pre.8

### Changes

- Moved Modern UI tooltip border compatibility and wallet button offsets to `astral_dice-client.toml`. Upgrading backs up the old configuration and migrates these options, keeping any existing client values. Gameplay settings remain in `astral_dice-common.toml`.
- Claude’s Access Control now always grants you Special Permit (0:30) and clears your dispellable debuffs except Restricted, even outside the target area.
- Once you run out of plays, all Effect Cards show the shared cooldown in your inventory and hotbar. Forge 1.20.1 now also restores bonus plays from Enhanced Barricade in the client display after reconnecting.
- Chip tooltips show the Curios slot again. Extra attribute lines such as armor and max health stay hidden.

### Bug Fixes

#### Signs & Skills

- Fixed DeepSeek orders paying the wrong player when a maid changed owners. The order now ends if either maid changes owners or their owner goes offline. Rewards already paid are kept.

#### Items, Chips & Trading

- Fixed a server crash that could occur when reloading data removed occupied accessory slots.
- Fixed a delay in updating accessory slots on NeoForge 1.21.1 after `/reload`. Newly added slots can be used immediately.

#### Compatibility & Loading

- Curios now skips maid slot assignments when Touhou Little Maid is absent on Forge 1.20.1 and NeoForge 1.21.1.
- Fixed the Mixin version check reporting a false warning on Forge 1.20.1.

#### Text & Handbook

- Fixed the target selector showing “any target” when a skill or card only accepts specific types of targets.

## 2.0.0-pre.7

- Redesigned the skill target list with an integrated search bar, refresh and confirmation buttons, and a draggable scrollbar. With TLMDice installed, Al, Jill, Ema and DeepSeek can select maids listed under their owners.
- Replaced target cages with open corner brackets and marked area boundaries with fine rings and gold ticks. Smaller red and green ground crystals turn and bob slowly, scaling up at a distance to stay visible.
- Updated Ren's Rulebook in all four languages with player selection instructions for Signs and the new Donut targeting controls.
- Updated Mimi's Design Notes in all four languages to cover targeting controls, card durability, status icons and Problem Delivery. The offline edition now matches all 454 in-game entries and preserves existing bookmarks and reading positions.

## 2.0.0-pre.6

- Reworked Shadow Strike: removed Darkness; hitting a hostile mob now clears its aggro for 3 seconds (once per mob), while hitting a player prevents triggering their counterattack and taking their counterattack damage.
- Reworked Dodge Counter: changed durability to 50 and removed full-card consumption; it now wears down on normal hits like other defense cards, and dodging grants 1 Counter charge (triggers on the next incoming attack, never immediately on the same hit), with matching advancement description update.
- Merged Utility Knife (Basic) and Utility Knife (Sharp) status indicators into a single Utility Knife icon (reusing the Sharp texture, with amplifier showing active count); added a Full Power Attack status indicator (reusing the Full Power Attack icon) shown while equipped during Dice God's Blessing.
- Changed Fight Poison With Poison's delayed effect to Regeneration (duration stays 30 s); changed Problem Delivery damage interval to every 3 seconds, up to 5 hits.
- Added a List Target Selector and server session API for A.L., Jill, Ema and Big Fat Fish. The centered title “Select a target player for the skill” stays clear of the top edge. Search or scroll, check current and maximum health, then confirm or double-click a name. Teammates appear in gold. When available, your name appears first in pink. With A.L. or Jill, you can pick any other player. With Ema or Big Fat Fish, you can pick teammates, or any other player if ungrouped. Only Jill and Big Fat Fish let you pick yourself.
- Added 3 rebindable Target Selector keybindings (`Select Target` default LMB, `Select Self` default Ctrl+LMB, `Cancel` default RMB); opening the pause menu now force-cancels any active selection including held effect cards, the cancel binding is ignored for held effect cards, and ActionBar prompts dynamically show the bound key names; ground-target signs (Sherry, Sykes, Souri) follow the same two-step confirm/cancel/pause-cancel flow (fixing missing invalid-ground prompt arg, frame-0 aim initialization, Souri client range parity, and pre-dispatch mouse swallow); Claude Sign now uses a single 16-block target selection distance rule (matching enemy range while keeping enemy 4 / ally 8 AoE rings).
- Updated sign descriptions, effect card key hints and targeting prompts in all four languages across all three loaders.
- Removed redirects on container clicks, quick moves and merchant trades to resolve a conflict when multiple mods intercept the same quick-move call (#1).
- Removed redundant name tags above the Abyss Tentacles summoned by Sykes.

## 2.0.0-pre.5

- Fixed Mimi Sign's active skill rolling exclusive cards and Full Power Attack by unifying it onto the standard random card pool.
- Improved Party Community Terminal UI and texts: tinted footer progress text with the active flash theme color, added top-right pagination indicators (e.g., `1/2`), removed crafting prerequisites across all 5 flashes in favor of a direct material submission button, and rewrote task texts across all 4 locales for readability.
- Reworked all 5 Mystery Flash Drive quests: Healing (register any 4 crops and harvest 16 each, supporting berries, nether wart, melons/pumpkins, and modded crops; breed 1 newborn from any 3 animal species), Mark (expanded vanilla elites plus HP >= 30 or converted defense >= 10 elite rule, bosses counted alongside elites, Pursuit lowered to 2 distinct types per dimension across 8 total, Jade elite/boss colored tags and kill notices), Starlight (fixed Emerald Dice villager trading to 5 villagers x 5 trades with no emerald amount limit, third-party loot container tracking, Silk Touch allowed for mining), Charge (Reinforced Repulsion now pulls unaggroed hostiles, Energy Surge drops charge-stack and kill-method restrictions), and Neon (removed sequential prerequisites, Dual Drills requires 1 boss kill by any method in a round, Stronghold Showdown supports vanilla/modded/datapack structures without combat-type or 20-HP limits); synced Mimi's Design Draft and the research API documentation.
- Migrated 61 non-transient ActionBar notices to prefixed chat messages and added 28 recipient chat notifications for transfers, card gifts, friendly sign skills, friendly effect cards, and team chips.
- Shortened Gemini Sign's Twin Stars active cooldown from 3:00 to 2:00 and rewrote its skill descriptions; moved all 4 AI signs' Token notes to the Shift upgrade page with matching pink styling and improved all 4 locales of Token and Token Wallet panel texts.
- Removed 45 unreferenced legacy loot tables (13 entity tables and 2 unused chest tables per loader) across all 3 loaders to prevent third-party loot resolver warnings; synced all 4 design spreadsheets and the tier list workbook to `2.0.0-pre.5`.
- Added Jasmine Sign Awakening (permanent hidden Luck I while equipped without overwriting stronger or longer external Luck potions, Movement Charge walking threshold halved to 250 m, and active skill granting 2:00 Resistance I and Fire Resistance I), updated Jasmine LV5 (ATK +3 while active, DEF +3 at full Movement Charge stacks), and synced passive ATK/DEF/speed/max-health bonuses for all 20 passive-stat signs into the top stat bar (including client sync fixes for Sykes and Inkshadow); updated the sign spreadsheet and tier list.
- Added terminal research advancements `First Clearance` and `Full Archive` (with retroactive grant on login) and Jasmine Awakening's dedicated challenge `Full-Power Sweep`, and generalized `One Step Further` to any eligible LV6 sign; fixed NeoForge 1.21.1 and 26.1.2 failing to record actual health loss on non-player targets so combat advancements settle properly; synced all 4 locales of Mimi's Design Draft to 454 entries / 908 pages.

## 2.0.0-pre.4

- Updated Al's default and ending portraits in the Party Community Terminal (`Mystery Flash Drive - Neon`) and synced page 18 of Ren's Rulebook; added a centered prompt asking players to insert a flash drive when the terminal is empty; highlighted the speaker name in bright yellow (`0xffffff55`) when the player speaks in terminal dialogue.
- Added dependency-free pre/post harvest snapshot probes and multi-place planting support for the Healing farming quest, restoring progress tracking under right-click harvest/replant, AOE hoe, and batch-planting mods (such as Quark, FTB Ultimine, and AnvilCraft).
- Reworked Healing flash drive quests: Field Trials now accepts any 4 distinct `CropBlock` crops (supporting vanilla and modded crops such as Farmer's Delight and Kaleidoscope Cookery plus two-block base ownership, keeping 32 unique plots per crop with legacy NBT migration), and New Life is simplified to 3 distinct animal species producing 1 newborn each (removing the two-generation requirement); archived offline manual sources and recompiled page 19 of Ren's Rulebook across all 4 locales.
- Added a yellow ActionBar notification via `ActionBars.notice` whenever any sub-task across all 5 Mystery Flash Drives completes for the first time (scripted batch completions remain silent).
- Reworked Mark flash drive quests: replaced Spectral Arrow × 24 with Ender Pearl × 12 in Field Samples; replaced timed target-lock Pursuit with killing 8 distinct elite mob types across 2 dimensions (4 per dimension) via direct dice combat (sneak right-clicking the terminal now opens it normally); synced all 4 locales of Mimi's Design Draft with zero missing subset-font glyphs.
- Rebalanced Star Plate and Golden Star Plate loot across chests and elite mob kills: Ominous Vault 20%/10%, End City/Bastion Treasure/Buried Treasure 10%/5%, 14 vanilla structure chests and third-party mod chests 5%/3%, vanilla common chests 3%/0%; elite mobs drop Star Plate/Golden Star Plate at 3%/0% with Gold-tier (T1) dice and 7%/3% with Diamond-tier or higher (T2+) dice.

## 2.0.0-pre.3

- Unified chest and mob drop control logic. All vanilla and third-party loot chests now inject Star Coins (5% for 1–2 in standard chests, 15% for 1–3 in End City, Bastion Treasure, and Buried Treasure chests) and Star Plates (1% standard, 5% End City), removing duplicate pools from legacy chest tables.
- Migrated mob Star Coin and Star Plate drops into a unified mutually exclusive tier controller (Boss > Elite > Normal Hostile): player-killed bosses always drop 15–30 Star Coins (Ender Dragon safely drops at the End podium rim), elites always drop 1–3, and normal or unregistered hostile mobs drop 1 at a 15% base chance (retaining max-level sign bonus). Golden Star Plates and Magic Cores keep existing dice-tier requirements. Added 121 optional modpack elite entries and 2 boss entries.
- Added bidirectional chat notifications with an `[Astral Dice]` prefix for party invites (single and bulk import), accepts, declines, fixed hostility marks, and unmarks (temporary PvP hostility stays silent).
- Added reflection-based Xaero's World Map and Xaero's Minimap synced player tracker support so party members stay visible across maps, automatically yielding when both players already share an FTB Teams or OPAC party/ally relationship to prevent duplicate icons.
- Highlighted party teammates' display names in yellow on in-world nameplates and the Tab player list client-side without modifying vanilla scoreboard teams or the party GUI's green legend.

## 2.0.0-pre.2

- Addons can integrate with existing community terminal research or register their own projects, tasks, rewards and permissions.
- Companion skill cooldowns resume after unloading without a die. The legacy untargeted Souri skill checks for a valid spot underfoot if the aimed location is unusable.
- Fixed the first loot chest gift going to a neighboring double chest. Terminal research also checks which halves are connected and whether either lid is blocked.
- Registered companions can use effect cards and supported sign skills through addons, participate in global events and retain separate Healing, Starlight and Charge. Owners can opt into combined Starlight exchanges. Companion Token spending starts disabled.
- All three platforms require a matching StarEngine build from 2.0.0-pre.2 through 2.0.0.

## 2.0.0-pre.1

- Fixed floating damage numbers appearing when you take damage. Players only see numbers for damage they deal to other targets.
- Fixed Living Page and other non-weapons triggering dice battles. The main-hand allowlist supports spears, maces, axes, paxels and other hybrid tools, selected Tinkers' Construct weapons, Farmer's Delight knives and Kaleidoscope Cookery kitchen knives. Thrown javelins and the cooking wok do not trigger dice battles.
- Crafting a higher-tier die resets it to 0 stars and returns its cards to your inventory. Same-tier variants keep stars and cards. Anvil upgrades cost 10 XP levels per star by default.
- Add modpack controls for research, combat, shops, selected item parameters and public events. Expose resource awards and settlement notifications through StarEngine. New battle cards use the configured durability. Cards with saved uses keep their remaining uses. Each active Charge spends one use per blessing and the player receives one Full Power Attack in total.

- The main branch now builds for three platforms. Install StarEngine 2.0.0-pre.1 for the matching game version and loader first.

- Friendship Badge works across teams. Healing another target, giving them Healing stacks or sending them Star Coins grants both of you 2 stacks of Healing. Healing triggers once per target per second. Transfers count separately.
- Gifts from Hanna when passing an ally, advances from Big Fat Fish and Paid Lunch gifts count as transfers. If the sender wears an ATM, both players get 1 Starlight and 2 Star Coins each. Friendship Badge can trigger alongside it. The completed doll bonus counts as part of the same gift. Self-payouts and Outsourcing rolls do not count.
- Fixed the Lulu Sign's first hit being treated as on cooldown during the first 15 seconds of a new world.

## 27.1-SNAPSHOT.38

- Healing now stacks up to 30 and restores 2 HP per stack after settlement.
- Friendship Badge grants both allies 2 stacks of Healing when the wearer heals an ally, grants Healing stacks or transfers Star Coins to them. Picking up a Little Slime counts as self-healing.

## 27.1-SNAPSHOT.37

- Miss Claude's Appeal now affects only you and your teammates across all distances and dimensions. Players with Psychedelic Seafood Soup skip Appeal, its cooldown and its Token effects. Rerolls still yield 4–6.

## 27.1-SNAPSHOT.36

- Breaking change. Players and registered creatures share living entity entry points for sign kills, hits, healing and effect removal. Both client and server require StarEngine `[27.1-SNAPSHOT.9,27.2-alpha)`. Update addon dependencies and recompile.

## 27.1-SNAPSHOT.35

- Addons now use StarEngine `27.1-SNAPSHOT.8` tier views and exact hit categories. Removed the duplicate dice registry, firearm-as-magic flag, obsolete sign readiness fields and compatibility overloads. Breaking change. Both server and client require StarEngine `[27.1-SNAPSHOT.8,27.2-alpha)`. Drop the last boolean argument to `GameplayConfigValues`.

## 27.1-SNAPSHOT.34

- Reworked Secret Detective: renamed the applied target effect to "Investigation Target" (same icon) and renamed the "Investigation Stage" event/effect to "Undercover Investigation" (still 4 stages, final stage "Truth Revealed"). Minimum, default, and reset stage are now `1` (`1..4`). Synced four-locale lang files across all three lines and Mimi's Design Notes across all four locales.
- Split Concealment into tiers `I / II / III` (`1:00`): blocks hostile mob targeting until the player attacks any other target, then restores targeting while keeping the buff and stats for the full duration. Lv I/II grant `+2` Attack Power; Lv III grants `+3`. Lv II adds `1×` Marked stacks as bonus damage; Lv III adds `2×` Marked stacks across melee, ranged, and spell hits (removed the extra bonus against bosses).
- Reworked all four Undercover Investigation stages: Stage I grants applier and triggerer Concealment (`1:00`); Stage II marks hostiles within `6` blocks (`1` stack) and grants Concealment II (`1:00`); Stage III marks hostiles within `12` blocks (`2` stacks) and grants Concealment II (`1:00`); Truth Revealed expands to all online non-spectator members of both sides' parties, marking hostiles within `16` blocks (`3` stacks) and granting Concealment III (`1:00`).
- Updated trigger and attribution rules: killing an Investigation Target is no longer restricted to the same team (any player or maid; online maid owner becomes triggerer, otherwise the online applier triggers alone), triggers the current stage first then advances only the applier's personal stage. Fanny and Strange Question Mark remain restricted to parties with a Secret Detective, do not advance progress, and treat all party detectives as appliers. Self-kills deduplicate strictly to one execution; hostile sides still mark each other by party rules; leave/unequip reset rules remain (minimum stage `1`).
- Vanilla boss mark compatibility: added allowlisted `BossMarkEffectMixin` on all three lines (targeting `WitherBoss` and `EnderDragon` `addEffect`, allowing only `astral_dice:marked` and `astral_dice:abyss_mark` via `super.addEffect` so vanilla/loader events still run while keeping all other vanilla and modded effects blocked); updated `MarkManager.apply` on all three lines to return actual `getLevel(target)`.
- Undercover Investigation snapshots the tier and audience when the card appears. Only successful settlement 38 ticks later advances the applier. Consecutive kills resolve in order. Unequipping, switching parties or disconnecting cancels pending progress. Investigators receive one Living Page per distinct event, including simultaneous events.
- Add-ons should register events and use `AstralEventDispatcher.trigger`. Removed legacy string-based dispatch, separate reward calls and the mark-count kill overload. See [event migration](docs/specs/event-system-rewrite.md).

## 27.1-SNAPSHOT.33

- Healing balance change: periodic player healing and maid healing now restore `1` HP per stack instead of `2` HP per stack (cap remains `20` stacks). Updated Mimi's Design Notes across all four locales with the revised wording and worked example.
- Reduced the Marked stack cap from `32` to `20` (`AstralGameplayConstants.MAX_MARKER`), added the missing "+1 damage from all sources while Marked" effect description to Mimi's Design Notes across all four locales, and fixed damage settlement across all three lines so base Marked `+1` applies to all damage types (Astral Dice, vanilla, and other mods, excluding derivative `extra_damage` sub-hits to avoid double counting).
- Fixed Abyss Mark player bonus attribution: now applies only to the Sykes Sign wearer who originally applied the mark (`AbyssMarkManager.getOwner(target)` matching the attacker UUID), excluding derivative `extra_damage` and `unreducible_damage` hits to prevent double counting on single attacks or Berserk backlash.
- Rewrote Investigation Stage descriptions (four-locale `tooltip.astral_dice.sign.investigation_desc` across all three lines and Mimi's Design Notes Investigation Stage / Stage Rewards entries) to break down Stage I, Stage II, Stage III, and Truth Revealed effects per stage.

## 27.1-SNAPSHOT.32

- Updated Dragon Maid Sign recipe: replaced row 1 slot 2 (Dragon Head / Dragon's Breath) with Mark Paint across all three lines and synced Mimi's Design Notes across all four locales.
- Fixed transparent seams between faces on the `mc/cactus` sprite in Mimi's Design Notes atlas, regenerating a seamless `84×90` isometric block sprite and updating its atlas bounds.
- Strange Question Mark now includes Investigation Stage in its draw pool whenever the player is a Secret Detective or teamed with one, allowing any teammate to roll it.
- Separated personal and party Investigation Stage progress (default and reset stage changed to `0`, clamped `0..4`): party saved data tracks each registered Secret Detective's stage and shares the highest stage in the party; leaving, getting kicked, disbanding, or unequipping resets that player's personal stage to `0` (deferred until next login if removed offline); when the last Secret Detective leaves or unequips, the party stage resets to `0` and teammates' Investigation Bonus effect is cleared.

## 27.1-SNAPSHOT.31

- Added Traditional Chinese (`zh_tw`) mod localization and expanded all language/format audit gates to the four-locale matrix (`zh_cn` / `zh_tw` / `en_us` / `ja_jp`).
- Wired four-locale runtime support into Mimi's Design Notes: loads localized `content_*.json`, `ui_strings.json`, and Fusion Pixel 12px subset fonts (with SIL OFL 1.1 licenses) based on the active client language, replaced hardcoded Chinese lookups/gates with language-independent indices and canonical keys, and added dynamic sizing and wrapping for long headings, tabs, and summaries.
- Compiled localized editions of Ren's Rulebook for `zh_tw`, `en_us`, and `ja_jp`: moved the original Chinese book from `en_us/` to `zh_cn/` and generated 99 localized PNG pages plus Patchouli entries (including the scaled-down `75px` Astral Anvil icon on page 23).
- Installed four new status effect icons (Broken, Full Invisibility, Warmth, Weak Mark) and unified Hacker and Hiro's Full Invisibility effect into `ModEffects.HIRO_STEALTH` (duration-only difference).
- Revised Big Fat Fish Sign active/passive tooltip and manual copy to use consistent "self" / "target" wording without omitting key phrasing.

## 27.1-SNAPSHOT.30

- Click the book icon on page 24 of Ren’s Rulebook to open Mimi’s Design Notes from your inventory or view its crafting recipe in JEI if you don’t have a copy.
- The current key hints in Mimi’s Design Notes now use the same pixel font, sizing and scaling as the page text and show your configured keys.

## 27.1-SNAPSHOT.29

- The last page of Ren’s Rulebook points readers to Mimi’s Design Notes for signs, cards and chips.

## 27.1-SNAPSHOT.28

- Added Mimi's Design Notes. Craft a book with a Star Plate when Patchouli is installed. Browse chapters, search by keyword or page, bookmark spreads and follow status and recipe links. Pages use integer pixel scaling, with 16-pixel captions in the compact layout and matching glyphs for Chinese text throughout the book.
- Ren’s Rulebook uses compact keycaps for short bindings and leaves room for longer bindings and unbound labels.

## 27.1-SNAPSHOT.27

- Ren’s Rulebook now shows the same shifting text as locked chips in the research example. The Charge commission summary fits at full width.

## 27.1-SNAPSHOT.26

- Ren’s Rulebook shows your current card inventory and active skill bindings, including modifiers, mouse buttons and unbound controls.

## 27.1-SNAPSHOT.25

- Ren’s Rulebook now includes 24 illustrated starter pages in Chinese, with a contents spread, chapter tabs and in-page links. Pixel lettering scales with the artwork.

## 27.1-SNAPSHOT.24

- Teru Sign is now Epic. Its recipe uses two Star Plates in place of Golden Star Plates and retains the Diamond Dice, gold ingots, compass and glowstone.

## 27.1-SNAPSHOT.23

- Ren and Moses Signs are now Legendary. Both recipes require Diamond Dice and two Golden Star Plates. Mouse Shield grants 6 absorption points (3 yellow hearts).
- Komachi still copies every third Effect Card and gains stacking damage, but no longer shortens her active cooldown. Pandaman’s group heal restores 1 HP. Each qualifying Z3000 kill cuts the remaining cooldown by 10%, up to once per minute.
- Living Page has a base range of 16 blocks. Rin’s LV5 upgrade raises it to 24 blocks and replaces the previous base damage bonus.
- Whetstone loses its fatal hit protection and keeps its low-health damage reduction and attack bonus. Advanced Moto Helmet and Advanced Boxing Gloves grant 6 Defense and 6 Attack Power respectively. Extra Battery reduces active skill cooldowns by 30%. Perpetual Motion tops Charge up to 6 when Dice God's Blessing starts.
- All built-in dice except Basic Dice gain one chip slot at every star level. Fully upgraded Nether Star Dice provide 8 slots.

## 27.1-SNAPSHOT.22

- Charge no longer shortens sign active skill cooldowns. With at least one stack, the shared effect card cooldown still drops from 45 to 30 seconds. Extra Battery and Current Core keep their existing effects.

## 27.1-SNAPSHOT.21

- Ordered signs in the creative tab by the Astral Party character list, with Souri last in the regular roster, followed by crossover characters and the four AI characters.
- Grouped chips in the creative tab and JEI shop recipes by Starlight, Healing, Mark, Charge, generic and advanced. Each group runs from rare to legendary, preserving the previous order within each tier. Shop rolls are unchanged.
- Fixed a crash on Forge 1.20.1 when generating or loading chunks containing sculk shriekers or sculk sensors.

## 27.1-SNAPSHOT.20

- Rebalanced 13 sign recipes. Every sign now uses a Blank Sign in the center and exactly one die of the required tier in the bottom center. Ren and Papara each require Golden Dice and two Star Plates.
- Megas now uses two netherite ingots. Sherry keeps both anvils and replaces the iron blocks with blue dye. Dragon Girl accepts either a dragon head or dragon's breath. Updated the ingredients for Zhao, Teru, Claude, Sykes, Nancy Lu, A.L., InkShadow and Z3000.

## 27.1-SNAPSHOT.19

- Added an Astral Dice tab to the vanilla advancements screen. It includes 26 progression goals and 71 challenges covering dice battles, shops, signs, chips, team combos and potential awakenings.
- Chips, dice and signs each have four collection milestones. Obtaining a new item type counts once, even after that item leaves the inventory. The server tracks confirmed outcomes and saves progress with each player.

## 27.1-SNAPSHOT.18

- Updated the Chinese name of Perfect Branch to 完美的树枝.
- Redrew both Shooting Stars. Purple trails intertwine and burst into violet rings. Golden streaks break into radial sparks. The client now draws the flight between launch and impact without per-step particle packets.

## 27.1-SNAPSHOT.17

- Added four general chips (Elegant Feather, Tea Cake, Little Snake Plush and Little Carp Plush) and six research-gated advanced chips (Surging Tide Charm, Psychedelic Seafood Soup, Ancient Staff, Sword and Shield Pendant, Fine Sword and Shield, and Dessert Flag).
- Fine Sword and Shield spends extra charges when a counter starts. The pendant grants a charge after the hit resolves. Surging Tide Charm applies self-damage for each card, bypassing hurt cooldown while respecting damage reduction. The soup maps natural combat rolls to 1 or 6 while preserving the Gunsmith's zero lock.

## 27.1-SNAPSHOT.16

- Reworked Gunsmith. Broken locks the marked target's combat roll to zero against the caster. A successful attack or counterattack by the caster removes Broken and grants one counter charge. A zero attack roll guarantees a dodge.
- Precision replaces Weakness Insight. Each dodge or counterattack adds a stack, granting +2 attack and +1 to the minimum combat roll. Gaining a stack resets the one-minute decay timer. The four-stack cap rises to five at LV5, retaining +10% dodge chance.
- Dodge Counter no longer wears down on incoming hits. Exchanging it for one counter charge consumes one card and frees its equipment cost. Updated both workbooks.
- Gunsmith still gains a stack of Precision when the opponent dodges the counterattack.

## 27.1-SNAPSHOT.15

- Pandaman now gains 1 Counterattack charge per Hamburger, Chocolate Cake, Donut or Luxury Feast played. Taunt only redirects attacks. Hamburger and Chocolate Cake still heal nearby allies for 2 health without granting Healing stacks. Hamburger still increases max health.
- Updated the stand and card workbooks, including the four missing cards. Luxury Feast now lists the correct stand level for the effect card damage bonus (LV4).

## 27.1-SNAPSHOT.14

- Sensor Device is now Rare and uses a blue item frame. It remains a Mark chip with the same effects.

## 27.1-SNAPSHOT.13

- Broken and Taunt start the same 10-second counterattack window for free. Other sources grant charges to a shared pool with no gameplay cap. Further hits neither consume charges nor extend the window. Attacking a marked foe locks its roll to zero and opens the window without an extra hit.
- Counterattacks have their own damage category and use Astral Dice party relations. Hostile players and maids can trigger them. Allies cannot. StarEngine 27.1-SNAPSHOT.4 exposes COUNTER.
- Re-equipping any of the 28 signs that grant benefits to others or leave effects behind starts its full base cooldown for the wearer alone. Granted shields, counter charges and benefits for allies remain intact. Removing a sign releases control effects applied by that wearer to enemies.

## 27.1-SNAPSHOT.12

- Tooltips now show benefits in green and penalties in red. Taking less damage, shortening cooldowns and paying less are green. Losing armor and taking more damage are red. The Padman Sign's attack and defense rolls are colored independently.
- Dice, signs and chips hide the slot and attribute lines added by Curios and keep their own descriptions. Moto Helmets still display +2, +4 or +8 Defense.
- Fixed missing Curios 15 attribute bonuses on NeoForge 26.1.2 for Moto Helmet, Speed Skates, Sandwich, Perpetual Motion and Obsidian Dice. Swapping to a die with fewer slots clears the bonuses of returned chips. Removing the die pauses retained chip bonuses until a die is equipped again. Perpetual Motion speeds up attacks without inflating melee damage.

## 27.1-SNAPSHOT.11

- Dragon Girl's active skill now plays a soft Ender Dragon growl at the caster and a breath sound at the target as the plume descends.

## 27.1-SNAPSHOT.10

- Negative values in item tooltips now appear in red, including percentages, sign upgrades and equipment modifiers. Positive values stay green.

## 27.1-SNAPSHOT.9

- Living Pages now flutter in flight and scatter paper scraps around a red seal on impact. The effect stays clear of the camera. Flight time, damage and mark application are unchanged.

## 27.1-SNAPSHOT.8

- Signed values now appear in green throughout item tooltips, including sign attributes and upgrades. Fixed the Cursed Sword bonus color and removed the extra blank line when its optional integration is absent.

## 27.1-SNAPSHOT.7

- Reworked the laser, brick, orbital strike, directed blast, orbital bombardment and legendary Sword in the Stone effects. Misaki’s five sweeping arcs now follow the beats of the original sound, with petals drifting away after the last cut. Her buff keeps its status icon and no longer spawns particles in front of the camera.

## 27.1-SNAPSHOT.6

- Removed the inventory heading below the Party Community Terminal.

## 27.1-SNAPSHOT.5

- The minimize button on the Party Community Terminal now closes the window. Any inserted flash drive stays in the terminal.

## 27.1-SNAPSHOT.4

- The Party Community Terminal now lists chip permits, contacts and research status in the main pane. Select an unlocked row to replay its dialogue or resume an unfinished recording from the advanced row.

## 27.1-SNAPSHOT.3

- All three builds now require StarEngine 27.1-SNAPSHOT.3 or a later 27.1 build. The 27.2 series, including prereleases and snapshots, remains excluded.

## 27.1-SNAPSHOT.2

- Development, testing and release jobs now target Forge 1.20.1 and NeoForge 1.21.1 and 26.1.2 with StarEngine 27.1-SNAPSHOT.2. Both NeoForge versions retain FFAPI support.

## 27.1-SNAPSHOT.1

- Development builds now start at 27.1-SNAPSHOT.1 on all three supported platforms. They require StarEngine 27.1-SNAPSHOT.1 or a later 27.1 build. The 27.2 series is excluded, including snapshots.

## 26.4-SNAPSHOT.198

- Added the Party Community Terminal. Each player receives one on first join by default. The common config can disable this gift. Terminals can also be crafted from iron, a glass pane, redstone, a Star Plate and copper.
- Mystery Flash Drives come exclusively from loot chests. Ordinary chests have an 8% chance to yield a standard drive. Rare chests have a 15% chance to yield a drive, with Neon making up 10% of those drops. Both rates and additional rare table IDs are configurable.
- Insert a drive to start one of five studies with 16 tasks in all. Finish every task and turn in the drive to unlock the matching chips for acquisition, equipment and use. Advanced chips unlock after playing or skipping A.L.'s recording. Personal progress survives drive changes and completed dialogue can be replayed.

## 26.4-SNAPSHOT.197

- The Lulu Sign still places up to 2 Little Slimes per trigger. There is no longer a per-player total limit, so new slimes no longer replace older ones. Each melts after 10 minutes of game time, including time spent in unloaded chunks.

## 26.4-SNAPSHOT.196

- Added potential awakening for the Lulu Sign. For every 2 Healing stacks you spend, a Little Slime appears on a random patch of ground within 6 blocks. Each player can have up to 2 at a time. Any player or maid who picks one up gains 2 Healing stacks and recovers 4 HP. Little Slimes gently wobble and occasionally blink.

## 26.4-SNAPSHOT.195

- Added five per-player chip unlocks for Starlight, Healing, Mark, Charge and the six advanced chips in the exclusive_chips tag. Use /astralparty research to query, grant or revoke access.
- Locked chips are excluded from shop rolls and purchases. Their names and descriptions are obfuscated, and players cannot pick them up or equip them. Existing inventory items are preserved. Repairing a saved shop page keeps other offers in their original slots.

## 26.4-SNAPSHOT.194

- Only Astral Dice parties determine teammates and player hostility. FTB Teams, OPAC and vanilla teams still supply invitations. Each player must accept before joining. Vanilla PvP and friendly-fire protections still apply.
- Use the internal roster for investigation, Witch card copies and Hiro's revival gifts. Requires StarEngine 26.4-SNAPSHOT.28 or later.

## 26.4-SNAPSHOT.193

- Rework Big Fat Fish and Claude and add Dragon Girl and Hachimi. All four signs include active, passive, team and Token effects and six upgrades.
- Count real health or absorption loss for contracts and shadows. Snapshot scales when playing a card and show the dragon seal for Generative Breath.
- Update translations, recipes, status icons and the sign workbook.

## 26.4-SNAPSHOT.192

- Added the AI sign Token wallet. Each wearer provides 30 shared capacity. Starlight rewards also grant Tokens, and departing members retain up to 30 of their contribution. Check frozen balances, set personal boosts and exchange Tokens in the inventory.

## 26.4-SNAPSHOT.191

- Updated the party manager, board and confirmation windows with the new checkered background, three-star emblem and green and pink tabs. Inventory shortcuts and control positions are unchanged.

## 26.4-SNAPSHOT.190

- Integrated companion affiliation from StarEngine 26.4-SNAPSHOT.27. Registered maids follow their owner's party and its declared enemies. Solo owners and their maids count as allies without creating a party or roster entry.
- Target labels, taunts, bans and splash hits respect the caster's relationship to the owner even outside tracking range. Dice requirements, skills and personal effects remain per entity.

## 26.4-SNAPSHOT.189

- Added adjacent Party and Quick Board buttons to the inventory. Party windows use navy title bars, raised borders and white lists. The board shows paged rosters and a directory of all parties on the server.
- New parties receive generated names. Leaders can reroll the name, change colors and invite members from FTB Teams, OPAC or the vanilla scoreboard on a dedicated tab. Vanilla invitations are limited to online players. Each recipient must accept.
- StarEngine 26.4-SNAPSHOT.26 provides the party service and save codec. Addons can query relations, submit commands and subscribe through PartyApi. Existing names survive upgrades. Use matching client and server versions for the party interface.

## 26.4-SNAPSHOT.188

- Updated the dependency to StarEngine 26.4-SNAPSHOT.25. The bundled GeckoLib 4.9.6 for NeoForge 1.21.1 corrects angle conversion for constant rotation expressions in animations.

## 26.4-SNAPSHOT.187

- Added an inventory tab to create, name, color and manage Astral Dice parties. Leaders can invite regular FTB Teams and OPAC members in a batch. Each invitee chooses whether to join.
- The server resolves sign synergies, ally bonuses, transfer ordering and hostile targets. Unrelated players start neutral. Direct combat makes the two participants rivals until either dies or disconnects. Leaders can mark a player or party to make both sides hostile to each other.
- Requires StarEngine 26.4-SNAPSHOT.24. See the [party guide](docs/features/party-system.md) for configuration and migration.

## 26.4-SNAPSHOT.186

- Updated the icon for Claude’s Ban effect and included the new icon for the upcoming Restricted effect.

## 26.4-SNAPSHOT.185

- Preview the Dragon Fang Seal and descending purple breath with `/astralbreath` (4 blocks) or `/astralbreath lv5` (6 blocks). Aim at a living target or the ground within 24 blocks. The dragon head and purple breath remain distinct with shaders enabled. The effect is local to your client and deals no damage.

## 26.4-SNAPSHOT.184

- Awaken the Fanny Sign at LV6 to reroll both event choices once per activation. The button to their right disappears after use. The original 15-second countdown continues.
- Divine Descent now rounds the borrowed Attack Power and Defense up separately. Mixing one Attack, one Defense and one Effect Card earns Jill 2 extra Star Coins.
- If Ame casts with at least 4 Love and a cap below 12, natural expiration raises the cap by 2, up to 12. Otherwise it still increases by 1, up to 32.
- Hanna's rewards for rolling a 6 and passing an ally now have independent one-minute cooldowns.

## 26.4-SNAPSHOT.183

- Mouse Shield now has its own 10 HP (5 yellow hearts). It takes damage first and cannot be refilled by other absorption sources. The breaking hit is fully blocked and leaves other absorption intact.

## 26.4-SNAPSHOT.182

- Alana, HaiQing and Nardis Signs are now Epic. Each recipe uses two Star Plates in the bottom corners. Alana now requires Diamond Dice.
- Iron Maiden lasts 20 seconds, increasing to 30 seconds at LV5. Pandaman adds up to 10 damage from missing health on each counterattack.
- Big Fat Fish and Claude Signs now use Amethyst Dice instead of Ender Dice.

## 26.4-SNAPSHOT.181

- Misaki's active skill now plays a blade strike at the target's position on a successful hit.

## 26.4-SNAPSHOT.180

### Claude Sign

- Ban now selects a hostile target within 16 blocks and affects it and other hostiles within 4 blocks of it. Bosses remain immune. Removed ground targeting and the white sphere preview.

## 26.4-SNAPSHOT.179

### Claude Sign

- Added the Bizarre Claude Sign. Ban targets a 5×5 square with a translucent white sphere as an aiming guide. It immobilizes non-boss hostiles and suspends ordinary mob AI. Players and registered mobs can still attack in place. Banned targets drop 2–4 extra Star Coins when killed within 30 seconds, or 45 seconds at LV5.
- Artificial Saint grants Resistance II to other non-hostile players within 16 blocks during Dice God's Blessing. Special Treatment always protects Big Fat Fish teammates at any distance and activates Claude's aura during Big Feast.
- Big Fat Fish's idle status now uses the vanilla tropical fish icon.
- NeoForge 26.1.2 synchronizes the paused creeper fuse through a temporary data attachment to avoid a startup crash.
- Fixed the missing Ban preview when Iris shaders are enabled on NeoForge 26.1.2.

## 26.4-SNAPSHOT.178

### Luka Sign

- Unstoppable now launches hostile and neutral targets forward and upward in the motorcycle's direction of travel. Knockback resistance reduces the effect.

## 26.4-SNAPSHOT.177

### Big Fat Fish Sign

- Big Feast spends 1–6 Star Coins at random and grants +5 Attack Power and +5 Defense Power for 2 minutes. Spending exactly 6 Star Coins also grants 2 random battle cards.
- The new “Who's the Strongest Maid?” synergy grants +15% Movement Speed for the duration of Big Feast if a teammate has a die and the Jasmine Sign equipped when the skill activates.
- The Big Fat Fish Sign is now craftable with 2 Tropical Fish, 3 Golden Star Plates, 2 Lapis Lazuli Blocks, 1 Blank Sign and 1 Ender Dice.

## 26.4-SNAPSHOT.176

### Sign changes

- Fen, Nancy Lu, Nardis, LingLing, Amakawa Souri, Alana and Big Fat Fish now grant +3 Attack Power, +4 Defense Power and Respiration II at LV4. These signs lose the former LV4 health and Fire Protection bonuses and regain their individual LV5 skill upgrades.
- The Fen Sign recipe now uses a regular Star Plate in each bottom corner and keeps the Golden Dice in the bottom center.

## 26.4-SNAPSHOT.175

### Sign changes

- The Fen, Nancy Lu, Nardis, LingLing, Amakawa Souri, Alana and Big Fat Fish Signs now grant +3 Attack Power, +4 Defense Power and Respiration II at LV5 in place of their previous skill upgrades. The higher of the sign and equipment Respiration levels applies.
- The Fen Sign is now Epic. Its recipe uses a Golden Dice in the bottom center slot. All other ingredients are unchanged.

## 26.4-SNAPSHOT.174

### New content

- Added the Epic Luka Sign. Unstoppable mounts a motorcycle on land. The timer starts when the bike moves and lasts 10 seconds plus one second per point of equipped battle card cost at activation. At LV5 the minimum increases to 12 seconds and impacts deal 2 extra damage.
- Ram hostile or neutral targets for 1.2 times your attack power. Separate before hitting the same target again. Raring to Go cuts the cooldown after dismounting by 10% per distinct hostile target, up to 100%.

## 26.4-SNAPSHOT.173

### Gameplay changes

- Motorcycles climb one-block steps, stairs and consecutive slopes. Two-block walls stop the bike. The frame and rider tilt together on slopes.

## 26.4-SNAPSHOT.172

### Mod compatibility

- Added Yes Steve Model 2.6.5 support for motorcycles. Standard humanoid rigs follow the riding pose and suspension. Uniform mode keeps the racing suit.

## 26.4-SNAPSHOT.171

### Gameplay changes

- Added a summonable motorcycle for riding tests. The rider uses the player’s skin by default or the racing suit with `{Uniform:1b}`. Wheel rotation and the riding pose follow actual travel.

## 26.4-SNAPSHOT.170

### Gameplay changes

- Learn from Others now heals for 6 and deals 6 damage.
- Hand Erasure destroys every card equipped on the player's die and one random card in their inventory.
- Crowded Passage picks one affected player at random and teleports the group to that player's location.
- Battle Frenzy gives each affected player one Attack – Extra Large card.
- Cards can now be equipped and removed during Dice God's Blessing. Newly equipped attack cards take effect and start spending durability with the next blessing. Defense cards take effect immediately and spend durability as usual.

## 26.4-SNAPSHOT.169

### Gameplay changes

- Reworked Misaki's active skill. It deals 3 damage to one hostile target within 16 blocks and grants +4 Attack Power for 2:00. Gain one Sword Aura stack, or spend two stacks for a Meito: Gawu Cut if you already had three.
- Misaki's LV5 upgrade raises the active skill's damage to 5 and reduces the Meito exchange cost to one Sword Aura stack.
- Blue Curse now reduces Defense Power by 4.

## 26.4-SNAPSHOT.168

### Gameplay changes

- Added Chip Vouchers. A voucher covers one Chip Shop purchase without spending Star Coins or increasing the price of later purchases. Rerolling the shop still uses one refresh.
- Mimi now earns one Chip Voucher for every 50 battle cards returned by her active skill. LV5 lowers the requirement to 40.
- Added Recurrence, a rare chip bound to its buyer. Equip it for the first time to gain three shop refreshes. After five minutes, it grants one Chip Voucher, disappears, and becomes permanently unavailable to that player.

## 26.4-SNAPSHOT.167

### Gameplay changes

- Added Money Bomb. The player who triggers it receives a three-minute fuse and can pass it on through a Star Coin transfer. It deals 8 explosion damage to its holder and living targets within four blocks.
- Added Chip Clearance. Affected players gain one chip shop refresh and save 5 Star Coins on their next purchase, with a minimum price of 5.

## 26.4-SNAPSHOT.166

### Gameplay changes

- The Card Shop lists all online transfer recipients. Teammates appear first in yellow, followed by other players in white.

## 26.4-SNAPSHOT.165

### Gameplay changes

- Renamed the twelve server-wide events to Global Events.
- Investigation Stage is a team-only event. It can appear in Fanny’s skill choices when the team has a Secret Detective and is excluded from public draws. The card, stage effects and sign rewards apply only to eligible team members.

## 26.4-SNAPSHOT.164

### Gameplay changes

- The twelve ordinary events are now Global Events. Their effects reach all online non-spectating players on the server, including players in other dimensions.
- LV5 Detective rewards now apply when another player’s Global Event affects you. Ema copies cards granted to allies.

## 26.4-SNAPSHOT.163

### Gameplay changes

- Added the Hiro Sign. Justice Judgment strikes three times, Start Over returns Hiro to the site of her death, and Not Right binds marked enemies to the Hiro who applied it. Hiro and Ema gain new teammate bonuses.
- Assault Challenge, Hacker and Hiro skill teleports trigger Warp Engine with no cooldown.

## 26.4-SNAPSHOT.162

### Gameplay changes

- Added Ema Sign. Share a card from three shop offers, gain copies from allied grants, and start with extra Reasoning Time or Doll Making stacks when Ema is on the team.

## 26.4-SNAPSHOT.161

### Gameplay changes

- Swapped the LV3 and LV4 rewards of all existing signs. Basic attribute combinations unlock at LV3 and combat, loot, or enchantment bonuses unlock at LV4.

## 26.4-SNAPSHOT.160

### Gameplay changes

- Added a three-card selector for rewards. Choose one of three distinct cards drawn from the player's eligible card shop pool.

## 26.4-SNAPSHOT.159

### Gameplay changes

- Added four standard cards: Donut restores health, Rally grants nearby allies +2 Attack Power, Assault Challenge teleports to a safe spot beside the selected target, and Dodge Counter raises dice-battle dodge chance and grants one counter charge on a successful dodge.
- Extra Large Attack and Extra Large Defense are now Epic.

## 26.4-SNAPSHOT.158

### Gameplay changes

- Rebalanced Bountiful pools for basic and gold-tier dice, standard cards, and materials. Blank signs appear more often, with a low chance for blank chips and Strange Question Marks.
- Merge vanilla, Astral Dice, and participating addon pools for every decree after Bountiful's reload. Third-party overrides, including Supplementaries pools, are excluded.

## 26.4-SNAPSHOT.157

### Gameplay changes

- Exposed Chip Shop quality weights and school and category coefficients through the Astral Dice API, retaining the existing defaults. Equipped chips are excluded from both new and saved offers.
- Requires StarEngine 26.4-SNAPSHOT.23.

## 26.4-SNAPSHOT.156

### Gameplay changes

- Removed the Card Trader and Chip Trader professions, job sites, offers and dedicated assets. Existing traders become unemployed villagers when loaded.

## 26.4-SNAPSHOT.155

### User interface

- The Chip Shop shows an icon for each equipped chip school, right-aligned in the upper-right corner.

## 26.4-SNAPSHOT.154

### Gameplay changes

- Equip chips from up to two distinct schools among Healing, Starlight, Mark and Charge. Generic chips do not count toward this limit.
- Chip Shop pages feature up to two schools. With both equipment schools in use, only those schools and generic chips are eligible.

## 26.4-SNAPSHOT.153

### Gameplay changes

- Reordered upgrades for every stand. The old LV6 stat, loot, enchantment and damage bonuses now unlock at LV3, skill upgrades move from LV3 to LV5, and both Chip Shop refresh rewards move from LV5 to LV6.
- Previously granted refreshes carry over. Upgrading a legacy LV5 stand to LV6 only unlocks the extra refresh for die upgrades.

## 26.4-SNAPSHOT.152

### Gameplay changes

- Revised the LV3 rewards for Moses, Nancy Lu, Jasmine, Misaki, Komachi, Fanny, Zhao, Teru, Sherry, KAngel, Megas, Lingling, Souri and Sykes.
- Stand skill descriptions, upgrade tooltips and the workbook now show the revised values and trigger conditions.

### Bug Fixes

- Stand skills and equipped upgrades now require a worn die. Removing the die stops ongoing skill bonuses and prevents pending selections, follow-up effects, and team rewards from bypassing the requirement.
- A stand activated in the same tick as equipping and removing its die now loses its ongoing effects on removal.
- Descent and Baize Blessing statuses are removed when an unloaded creature returns after the cast ended.
- Fixed a NeoForge issue where combat settlement could still deal damage after a shield blocked the entire hit.
- Standardized tooltip wording, additive percentages, and blue named-effect durations across stands, cards, chips and dice. Corrected outdated trigger conditions and values, preserved the color of percentage signs in status tooltips, and updated the card and chip reference text.

## 26.4-SNAPSHOT.151

### Gameplay changes

- Dice battles use a Dodge Chance attribute with a default of 0%. A higher defense roll or a defense roll of 6 allows a dodge. Attacks locked to a roll of 0 are always dodged. Each Adrenaline chip grants 20% Dodge Chance while its bonus is active.
- The Gunsmith's Opening locks the marked target's roll to 0 in their first dice battle with the Gunsmith and activates Counter. Dodging and counterattacking grant Weakness Insight, which loses one stack per minute.
- Stand tooltips reflect the hovered item's upgraded skill values and additional effects.

## 26.4-SNAPSHOT.150

### Gameplay changes

- Stands grant two Chip Shop refreshes when upgraded to LV5. While wearing a stand at LV5 or LV6, each die star or tier upgrade grants one extra refresh. The eight stands with an LV1 Star Coin refund now return 10 coins.
- The Trash Can stand's LV6 reward grants +3 attack, +4 maximum health, and Fire Protection I. The Shift tooltip displays LV6 on a single line.

## 26.4-SNAPSHOT.149

### Gameplay changes

- Aligned the stand attribute icons with their values. The Shift tooltip sets the current level or awakened status above the rewards, clarifies the two extra LV5 Chip Shop refreshes, and shows the die upgrade reward and stand bonuses on separate LV6 lines.

## 26.4-SNAPSHOT.148

### Gameplay changes

- The Shift tooltip for stands shows their current level and one row per PvE upgrade. Earned upgrades are highlighted. Stands with a potential show its effects below the upgrades, and awakened stands show a pink title.

## 26.4-SNAPSHOT.147

### Gameplay changes

- Stand tooltips show four upgrade bonuses on one line with icons, followed by the active skill status and current key binding. Hold Shift to see the level rewards and upgrade materials.

## 26.4-SNAPSHOT.146

### Gameplay changes

- The Astral Anvil offers potential awakening only for LV6 stands that have a potential ability. Other stands show the normal maximum-level message. The Magic Core and its JEI entry indicate when awakening is unavailable.

## 26.4-SNAPSHOT.145

### Gameplay changes

- Attack and Defense Cards (L) now roll 2–6, Attack and Defense Cards (XL) roll 3–10, and Meito: Gawu Cut rolls 4–20 before the Misaki Sign bonus.

## 26.4-SNAPSHOT.144

### Gameplay changes

- Added LV6 stand rewards for all 36 stands. Depending on the stand, the upgrade grants defense, Star Coin drop chance and Looting II, attack, maximum health and Fire Protection I, or ranged, bullet and Effect Card damage. Trash Can gains both its attack and damage groups. All stands still grant an extra Chip Shop refresh for each completed dice upgrade while equipped.
- Looting II and Fire Protection I apply while the matching LV6 stand is worn, even without an equipped die.

## 26.4-SNAPSHOT.143

### Gameplay changes

- Moses’s LV3 upgrade raises the Weakness Insight cap from 4 to 5 and removes the chance for bullet hits to apply Broken.

## 26.4-SNAPSHOT.142

### Gameplay changes

- Reduced the Golden Star Plate drop chance from eligible elite kills to 3%.

### Fixes

- Fixed 12 dice upgrade recipes failing to load on NeoForge 26.1.2, restoring the Level 6 stand refresh reward when crafting an upgraded die.

## 26.4-SNAPSHOT.141

### Gameplay changes

- Added Golden Star Plates to End City and End ship chests on all three active loaders. Bastions, Nether fortresses, strongholds, shipwrecks, buried treasure, desert and jungle temples, ocean ruins, and third-party structure chests can also yield them.
- With a Diamond-tier die or higher equipped, player kills have a 10% chance to drop one Golden Star Plate from elites and a guaranteed drop from bosses. Elder Guardians are elites.
- Added the sources to JEI. See [Golden Star Plate loot](docs/golden-star-plate-loot.md) for the full rates and data pack integration.

## 26.4-SNAPSHOT.140

### Gameplay changes

- Removed the Golden Star Plate recipes. Find Golden Star Plates in End City chests on Forge 1.20.1 and ominous vaults on NeoForge.
- Removed chip crafting, including Blank Chip duplication, recipe unlocks, and the related config setting.
- Retired the old handbook pages. Ren's Rulebook opens to a placeholder while the handbook is rewritten.
- Rearranged Chip Shop recipes in JEI to fit the default 116-pixel crafting width, with the trade on top and compact pricing below.

## 26.4-SNAPSHOT.139

### Gameplay changes

- Upgrading any stand to LV5 now grants 2 Chip Shop refreshes.
- With an LV6 stand equipped, completing a die's star upgrade or upgrade recipe grants 1 extra Chip Shop refresh.

## 26.4-SNAPSHOT.138

### Gameplay changes

- Magic Core rewards also accept dice in the Nether Star tier. JEI lists both eligible tiers.

## 26.4-SNAPSHOT.137

### Gameplay changes

- Added the Magic Core. Defeating a Wither awards 1 core and defeating an Ender Dragon awards 3 cores while wearing a die in the netherite-tier tag. JEI shows the source and use.
- Spend 1 core at the Astral Anvil to awaken an LV6 stand. Awakening is saved on the stand, and the player unlock is saved by stand type.

## 26.4-SNAPSHOT.136

### Gameplay changes

- All 36 stands now gain a set of passive attributes at LV4. The bonuses stack with earlier level rewards while the stand and a die are equipped.
- The upgrade tooltip shows the LV4 bonuses for the selected stand.

## 26.4-SNAPSHOT.135

### Gameplay changes

- All 36 stands now unlock a skill upgrade at LV3. The Astral Anvil and stand tooltips show the upgrade.
- Simplified damage wording and removed repeated cooldown instructions from stand tooltips and guide entries.

## 26.4-SNAPSHOT.134

### Gameplay changes

- Upgrading any stand to LV5 grants its upgrader three Chip Shop refreshes. The reward adds to the player's saved balance even above the usual cap of five. The shop displays the full balance and spends one refresh at a time.
- Inserting a Blank Chip at five or more refreshes confirms the purchase cooldown reset.

## 26.4-SNAPSHOT.133

### Gameplay changes

- Stand upgrades unlock their first two rewards. At LV1, 18 stands grant +2 Attack Power, 10 grant +2 Defense Power, and eight refund six Star Coins when the upgrade completes. LV2 grants +2 Max Health to every stand.
- Passive level bonuses apply while the player equips the stand and a die. The Astral Anvil pays the LV1 refund through the usual Star Coin delivery rules. Sign tooltips show both level rewards.

## 26.4-SNAPSHOT.132

### Gameplay changes

- Capped Healing at 20 and Starlight at 30. Star Coin Hammer requires 30 Star Coins in the wallet and spends 12 per blessing, granting up to 60 extra damage. Cursed Sword and the highest-tier Sandwich grant up to 20 and 10 Attack Power respectively.
- Actual effect card hits drive Magic Quiver, Marker Sprayer, Ninja Star, Piercing Gun, and Electric Glove. Magic Quiver returns the card responsible for the hit. Electric Glove and Railgun use particles and sound for their three-block lightning strikes, which deal skill damage.
- Purple Shooting Star, Golden Shooting Star, and Legendary Sword in the Stone now deal skill damage. Sword in the Stone adds the number and total levels of active effects, with a four-damage minimum. Current Core uses six tiers based on the equipped stand's maximum cooldown and cannot skip an active effect.
- Energy Recycler grants Charge every 200 meters and the highest-tier Speed Skates grant 20% movement speed. Updated the chip tooltips and guide entries.
- Gameplay radii use three-dimensional distance. One block is one meter. The Abyss Zone extends 2.5 blocks from its tentacle.

## 26.4-SNAPSHOT.131

### Gameplay

- Moses loses one Weakness Insight stack every two minutes. Each stack gain restarts the countdown, even at four stacks.

## 26.4-SNAPSHOT.130

### Gameplay

- Moses now applies Broken until it is cleared or the target dies. When a marked foe attacks the wearer, the wearer dodges and counterattacks once, consuming Broken. Dodging, counterattacking, and applying Broken each grant a Weakness Insight stack. Existing stacks decay by one each minute.
- Updated the Astral Anvil SIGN and DICE switch textures and click areas.

## 26.4-SNAPSHOT.129

### Gameplay

- Stand active skills have individual base cooldowns. Parunan, Jasmine, Moses, Sherry and Dorothy use 2:00. All other stands use 3:00. Souri and Mamushi start cooling down immediately after a successful cast.
- Sustained skills from Jasmine, Misaki, Papara, Fen, Nancy Lu, Zhao, Teru, Hanna, Ame, Lingling, Jill, Alana and Deepseek start cooling down when their effects end. For Zhao, Teru and Jill, this follows the effect on the chosen target. Jill starts cooling down immediately if the mix grants no Mixed effect.

## 26.4-SNAPSHOT.128

### Gameplay

- Cleaner alternates Attack Power and Defense gains every 500 meters walked, up to 10 each. Overload keeps its movement and armor modifiers and drops the random potion effects.
- Shop Mascot awards a chip for every 50 registered battle cards returned. Defense, Full Power Attack and registered exclusive battle cards are included.
- Detective earns coins for events she triggers. The Astrologer's Weakness Mark reward requires another player to land the kill.
- Vampire's active skill lasts two minutes. A lethal hit against a target with at least 20 max health restores half the finishing damage, and damage taken from hostile attacks heals at most once every five seconds. Whetstone and Adrenaline ignore their health thresholds during the skill.
- Undercover Detective deals three extra damage to marked targets. Hacker teleports beside a hostile target and gains Full Invisibility for 30 seconds. Attacking breaks it and grants six Attack Power for two minutes. A Blessing ending checks Full Invisibility and hostile mobs within six blocks before granting a card and an attack and defense bonus.
- Feng Shui Master and Cult Leader can target registered creatures such as maids. Bai Ze's Blessing and Descent start their timers on the recipient's first valid attack.
- Puppeteer's float lasts 30 seconds. KAngel gains fans from attacking and taking attacks. Ame gains four Defense and gets 10% movement speed from her active skill. Mighty Yokai converts half of her Charge for two minutes. Bartender grants Speed I.
- Abyssal Larva gains Attack Power for two minutes when marking a new target. Abyss Marks retain their original owner across zones and tentacle attacks. The stand reduces Warden damage and protects against sculk sensors and shriekers. Trash Can's Attack Power bonus caps at 10. Ninja and Mechanic tooltips describe magic and skill damage, respectively.

## 26.4-SNAPSHOT.127

### Gameplay

- NeoForge 26.1.2: Parunan can open the Card Shop remotely and uses the shop's Legendary Merchant passive. Fanny chooses one of two public events through the Event Choice screen.

### Fixes

- NeoForge 26.1.2: align Lulu's 15-second hit interval, Megas's three-minute cooldown, and Teru's attack-card triggers with the other loaders.
- Restore sign cooldown settlement, Nancy Lu's stealth timing after reconnecting, and ownership when temporary battle cards lose durability.
- Restore Lingling's tracked-target bonus, Papara's health-damage healing, Alana's heavy-hit check, enemy-hit filtering, sign wallet rewards, and public combat-stat hooks.
- Investigation Stage now sends Fanny's Star Coins and Rin's Living Page to the normal event audience, including the triggerer's team. Clarified Bonnie's Concealment in the tooltips and guide.

## 26.4-SNAPSHOT.126

### Gameplay

- Signs store their own level and can be upgraded from 0 to 6 in the Astral Anvil, either equipped through CHIP or placed into the input slot.
- Sign upgrades use fixed costs of 3, 6, 9, 12, 15, and 18 experience levels. They cost 15, 20, 25, 30, 40, and 50 physical Star Coins respectively, plus 1, 3, or 6 Star Plates, 2 or 5 Golden Star Plates, or 1 Nether Star.
- Sign tooltips show the level and next upgrade. Level 6 meets the level requirement for potential awakening. The Java API exposes the same progress and cost through StarEngine 26.4-SNAPSHOT.21.

## 26.4-SNAPSHOT.125

### Gameplay

- The Astral Anvil can bind the equipped sign or die using its CHIP and DICE buttons. Binding a die collects upgrade materials from the inventory and shows the upgraded die. Double-click the result to upgrade the equipped die in place. Click the active button again to return the reserved materials.
- Manually inserted dice still support moving the result by hand. Double-clicking a manual result puts it in the inventory. Signs can be placed in the anvil and are awaiting their own upgrade recipes.

## 26.4-SNAPSHOT.124

### Gameplay

- Ported the mainline 1.6.4 balance and feedback updates to Forge 1.20.1 and both NeoForge builds. Abyss Reagent grants one point of absorption per point of actual periodic Healing, up to 20 absorption.
- Successful Airbag and Whetstone saves play the Totem of Undying sound, with white and brown particles respectively. Ender Dice, Airbag, and Whetstone display their remaining protection cooldowns with barrier badges.
- Reused the mainline unframed chip and effect-card status icons.

### Bug Fixes

- Card Shop, Chip Shop, and Event Drawer cooldowns survive death. The Card Shop keeps its current shelf, transfer limit, and Shop Bonanza promotion. Shop Bonanza displays the promotion countdown.
- Sign active skill cooldowns survive death. Interrupted skills settle their cooldowns or retain the original lock deadline. Weird Dice awards completion Healing when the skill completes normally.
- Problem Delivery deals 2 damage on application and at 5 and 10 seconds, with the effect ending at 15 seconds. Disconnects and login protection can defer a hit within the original 15-second window. Deferred hits stay five seconds apart. Replacing the effect cancels the previous cycle. Strange Question Mark shows its event wait rounded up to whole seconds.

## 26.4-SNAPSHOT.123

### Combat

- An ordinary mob and an unequipped player both count a roll of 1 when the mob attacks. Players equipped with a die and ordinary mobs roll against each other in eligible melee.
- Players and registered combatants using an eligible melee weapon oppose each other. Each side rolls its equipped die or counts as 1 without one.
- On Forge, apply the Ender Die wet damage multiplier once after armor and magic mitigation, before absorption.
- The fourth curse reduces attack rolls and attack card points by 50% on Forge and 40% on NeoForge. Fate Guidance halves only the first curse increase for the ring wearer receiving the hit.
- While the Gunsmith wears the Cursed Ring, any active Weakness Reveal suppresses the ring’s armor and toughness penalty. The penalty resumes as soon as the effect ends or the sign is removed.

## 26.4-SNAPSHOT.122

### Combat

- Add flat Attack and Defense from signs, chips, and effect cards before equipment and hit-dependent adjustments. Fixed Defense remains effective at the armor cap. Base Defense in the Apothic panel reports the equipment portion.
- Apply native attribute modifiers, Resistance, and protection through their respective calculations. Use the same opposed defense calculation for players, creatures, and counters.
- Apply battle card points after stat modifiers. Full Power multiplies the completed Attack by 1.5 and rounds up.

## 26.4-SNAPSHOT.121

### Effect Cards

- Berserk, King Power, and Unwavering raise the status by one level per successful use and block use at level III. Berserk lasts 2:00 and grants +3 bonus dice battle damage and +1 damage taken per level. King Power lasts 3:00, grants +5 bonus dice battle damage per level, and deals 4 self-damage on use. Unwavering grants +6 defense per level for 2:00.
- Use the frame-free card art for the three status icons.

## 26.4-SNAPSHOT.120

### Combat

- Positive attack bonuses from status effects now join the existing extra damage hit in dice battles. Strength uses its vanilla +3 per level once. Weakness still reduces base attack.

## 26.4-SNAPSHOT.119

### Combat

- Dice battles evaluate enchantment damage and Apotheosis affix and gem bonuses against the hit target. Vanilla critical hits multiply base attack only. Dice battles also carry forward the critical damage rolled by Apothic Attributes.

## 26.4-SNAPSHOT.118

### Combat

- Dice battles and counterattacks deal at least 1 point of damage before reductions. Damage reduction can still lower the amount to zero.

## 26.4-SNAPSHOT.117

### Chips

- Airbag no longer counterattacks. When it negates lethal damage, it restores health below 20 up to 20 or the maximum health, whichever is lower.

## 26.4-SNAPSHOT.116

### Combat

- Removed the generic true damage type. Rolling a 1 with the Crimson Die and holding a Misfortune Talisman use the self-damage source. Self-damage bypasses armor, can be reduced to zero, and follows the normal hurt cooldown.

## 26.4-SNAPSHOT.115

### Combat

- Stand abilities now deal skill damage. Damage effect cards and damage-dealing chips use separate Astral Dice magic sources.
- Vanilla and other mods' spell damage uses the `external_magic` category. Magic bonuses and related hit effects apply only to Astral Dice magic.
- Removed the firearm spell-bonus setting and the retired ranged-bonus code. Updated the Chinese, English, and Japanese tooltips and death messages.

## 26.4-SNAPSHOT.114

### Combat

- Astral Dice spell and skill hits bypass armor, shields, Resistance, Protection enchantments, and built-in flat damage reduction by default. They follow the ordinary hurt cooldown.
- Ranged and firearm bonuses add to the same hit before defense. Ranged and firearm hits use native armor, Resistance, and Protection by default. The firearm compatibility setting enables bonuses for hits classified as gun damage.

## 26.4-SNAPSHOT.113

### Combat

- Each hit shares one classification and dice battle eligibility decision across damage settlement, registered mitigation, and damage hooks.
- Forge now reports player health loss to `POST` damage hooks. Nested damage reports the health loss from each hit.

## 26.4-SNAPSHOT.112

### Combat

- Counterattacks use a dedicated damage type. They add the active-attack card rolls and a d6 to current attack power, then subtract the target's defense and defense roll. Counterattack damage is at least 1 before damage reductions. Counterattacks never grant Dice Blessing.

## 26.4-SNAPSHOT.111

### Combat

- Magic damage and its Astral Dice bonuses follow the original damage source’s armor rules. Astral Dice’s damaging effect cards bypass armor by default.

## 26.4-SNAPSHOT.110

### Compatibility

- Apothic Attributes now shows base counterattack damage, melee dodge chance, flat damage reduction, and general damage reduction from data packs.

## 26.4-SNAPSHOT.109

### Compatibility

- The Apothic Attributes panel on Forge and NeoForge shows base attack power, base defense power, the magic damage bonus shared by damaging effect cards, sign skill and effect card cooldown durations, and the effect card limit per round.

## 26.4-SNAPSHOT.108

### Combat

- Damage sources can be assigned to eight categories through server data packs. Armor and hurt cooldown bypasses can be overridden independently.
- Register damage reduction and immunity by source, category, and target type. Data packs can also control the source restrictions on built-in fixed reductions and emergency protection.

## 26.4-SNAPSHOT.107

### Combat

- Players and registered creatures start dice combat when they attack with both an equipped die and an eligible weapon. Ordinary creatures always start dice combat against players and registered creatures. A player or registered creature defending without a die contributes a fixed roll of 1.  Touhou Little Maid entities count as registered combatants even with the dice slot empty.
- Melee damage uses attack minus defense with a minimum of 0. In dice combat, each roll adds to its side's attack or defense. Non-dice melee uses those stats without rolling.
- Data packs can add direct melee damage types to the `astral_dice:melee` damage-type tag.

## 26.4-SNAPSHOT.106

### Combat

- Players start with 0 attack and 0 defense in dice combat. Weapon damage and armor bonuses still contribute to the final values.
- Standard tools such as axes, pickaxes, shovels and hoes no longer qualify as dice combat weapons. The Voracious Pan and the Kaleidoscope Cookery Wok still qualify.
- Requires StarEngine `26.4-SNAPSHOT.20`.

- Piercing Gun uses the HUD's rounding for player defense, including values at a whole-point boundary.

### Bug Fixes

- Restored Astral Dice reward pools for loot chests, trial vaults, and mob drops when Forgified Fabric API is installed on NeoForge 1.21.1 or 26.1.2.
- On NeoForge 26.1.2, chest and mob loot now applies the star plate rewards once. Ominous vaults award at most one Golden Star Plate per roll.

## 26.4-SNAPSHOT.105

### Bug Fixes

- Spawn the single-slot chest gift at normal toss height and record it as delivered after the world accepts the dice item.

## 26.4-SNAPSHOT.104

### Bug Fixes

- If a one-slot buried treasure container holds a Blank Chip, the first-chest gift dice drops beside the player and the chip stays in the container.
- Full CurseForge uploads include the platforms present on the selected ref. A targeted upload reports an error if its platform is missing.

## 26.4-SNAPSHOT.103

### Bug Fixes

- Place battle cards in empty slots that accept their type and cost. Each copy keeps its own durability, and equipped cards stay in their slots.
- Use the same attack and defense calculations for the card menu and combat HUD. The HUD updates on equip changes and shows the lower value of each range. Fixed-value cards contribute their listed value, and Meito’s displayed minimum is 1.
- Include Shadow Strike in the random battle-card pool used by Bonnie and other battle-card rewards.
- Reserve one Blank Chip in buried treasure even when the loot exceeds the available slots. Common and End City loot chests raise the chance from 3% to 6%.

### Release Integration

- Imported the final Astral Dice 1.6.0 changes, the release notes, and the three-platform CI artifact checks. See [the 1.6.0 player changelog](release/1.6.0/PLAYER_CHANGELOG.md).
- From 1.6.0 onward, `multi-main` and `multi-dev-next` update independently. The development snapshot continues to require StarEngine `26.4-SNAPSHOT.19` or later, below `27.0.0`.

## 26.4-SNAPSHOT.102

### Bug Fixes

- Restored the Astral Anvil sound when taking the result and reduced End portal sound volumes by 30%.
- Updated the Abyss Larva Sign tooltip to describe the current tentacle aggro and Abyss Mark behavior.
- Restored Forge 1.20.1 loot injection and corrected the blank chip and star plate rates on all three loaders. Common chests use 3% for blank chips and 1% for star plates. End City chests use 3% for blank chips.
- Fixed the Mimi Sign’s active-skill rewards. Attack and defense cards that reach the inventory or offhand award one Star Coin each. Automatic deposits fill the available wallet capacity, with any remainder given as physical coins. The action bar counts coins received in the wallet, inventory, or offhand.
- Restored the original proportions of the combat HUD defense icons while retaining the entity tooltip’s full, half, and empty icons.

### Requirements

- Requires StarEngine `26.4-SNAPSHOT.19` or later, below `27.0.0`.

## 26.4-SNAPSHOT.101

### This line

- Abyss Tentacle second pass (ported from mainline pre.5): on all three lines, `SykeTentacleEntity` no longer deals the 1-point retaliation damage when the tentacle is attacked. Normal hostile mobs keep their aggro on the tentacle; elites/bosses that attack it first receive/stack an Abyss Mark, then their aggro is redirected to the mark's actual owner (only if that player is online, alive, and in the same dimension). If the owner is offline, dead, or in another dimension, the target is left unchanged.
- Fixed the tentacle attack animation never stopping: on all three lines, `animation.tentacleattack` in `sykestentacle.animation.json` changes from `loop: true` to `false`, so the attack plays once.
- Fixed missing item tooltips in the NeoForge 1.21.1 Astral Anvil screen: `AstralAnvilScreen.render` now calls `this.renderTooltip(guiGraphics, mouseX, mouseY)` after `super.render`, restoring vanilla item tooltips for the input slot and the player inventory. The 26.1.2 line is unaffected.
- Fixed the attack-power readout briefly counting the old weapon after moving a tool out of the hotbar: all three `DiceCombatModifiers.attackDamageExcludingHeldWeapon` copies always recompute from the `AttributeInstance` and exclude both the current and previous tick's held-weapon modifiers (`LAST_HELD_WEAPON_MODIFIERS`, a `WeakHashMap`).
- Fixed the NeoForge 26.1.2 tentacle being unselectable by hostile mobs: `setInvulnerable(true)` in the constructor made `canBeSeenAsEnemy` return false. Added `canBeSeenAsEnemy()` returning `isAlive() && !isRemoved()`, keeping damage immunity while restoring targetability.
- Version: all three `mod_version` values bump from `26.4-SNAPSHOT.100+<loader>` to `26.4-SNAPSHOT.101+<loader>`; `starengine_version` stays `26.4-SNAPSHOT.18`.
- All three builds produced `astral_dice-26.4-SNAPSHOT.101+<loader>.jar`. No live testing, push, tag or release.

## 26.4-SNAPSHOT.100

### This line

- Fixed the lingling_sign (Lingling) sign recipe: center R changed from `minecraft:redstone_block` to `astral_dice:blank_sign`; the `PDP/DRD/PTP` pattern and the other ingredients are unchanged. The 2026-11-22 user ruling supersedes the frozen redstone-center exception recorded in `.99`; this recipe now follows the general sign rule.
- Regenerated the three lines' datagen source (`ModRecipeProvider.java`) and their generated recipe/advancement JSON: 5 recipes + 5 advancements, 10 files total. Every `lingling_sign.json` has `key.R = astral_dice:blank_sign`, and the advancement criterion is `has_blank_sign`.
- Data generation on `:neoforge-1.21.1:runData` BUILD SUCCESSFUL (16.8 s), and `:neoforge-26.1.2:runServerData` BUILD SUCCESSFUL (13.9 s). `:forge-1.20.1:runData` wrote its two changed files (recipe + advancement) but the Gradle process did not exit after HashCache and was terminated at 420 s; the generated JSON was checked item by item.
- Gate/build: `python scripts/verify/verify_crafting_recipe_uniqueness.py` -> `RECIPE_UNIQ: OK`, P0 shaped=115 / shapeless=6 / collisions=0; `./gradlew build --offline` BUILD SUCCESSFUL (11 s, 44 actionable tasks, 29 executed), producing three `astral_dice-26.4-SNAPSHOT.100+<loader>.jar` artifacts.
- Bumped all three lines to `mod_version=26.4-SNAPSHOT.100+<loader>`; `starengine_version` remains `26.4-SNAPSHOT.18`. Honest boundary: no live-game run; not pushed, tagged, or released.

## 26.4-SNAPSHOT.99

### This line

- Fixed the three sign recipes whose center C slot used astral_dice:blank_chip: souri_sign, al_sign and inkshadow_sign now use astral_dice:blank_sign in all three lines. The datagen sources (ModRecipeProvider.java) and the generated recipe/advancement JSON were regenerated; the unlock criterion is now has_blank_sign. The audit of all 36 sign recipes per line found no other blank_chip; lingling_sign keeps its frozen redstone-centered recipe.
- Bumped all three lines to mod_version=26.4-SNAPSHOT.99+<loader>; starengine_version remains 26.4-SNAPSHOT.18.
- Data generation on :neoforge-1.21.1:runData exit 0; :neoforge-26.1.2:runServerData BUILD SUCCESSFUL in 16s and wrote 6 files. :forge-1.20.1:runData wrote the 6 changed files (HashCache ... written: 6) but the harness cut the Gradle summary at 120s, so its final Gradle line was not captured; the generated JSON was verified.
- Gate/verification: python scripts/verify/verify_crafting_recipe_uniqueness.py -> RECIPE_UNIQ: OK, P0 shaped=115 / shapeless=6 / collisions=0; all three lines' generated *_sign.json contain no astral_dice:blank_chip; ./gradlew build --offline BUILD SUCCESSFUL in 12s (44 actionable tasks, 30 executed) and produced three astral_dice-26.4-SNAPSHOT.99+<loader>.jar artifacts.
- Honest boundary: no live-game run; this change is verified at datagen JSON, recipe-uniqueness-gate and build level. Not pushed, tagged, or released.

## 26.4-SNAPSHOT.98

### This line

- Fixed the NeoForge 26.1.2 `astral_dice:astral_anvil` shapeless recipe: the `ingredients` entries in `neoforge-26.1.2/src/main/resources/data/astral_dice/recipe/astral_anvil.json` were still the 1.21.1 object form (`{"item":"..."}`); 26.1.2 expects ingredient strings, so the file failed with `No key neoforge:ingredient_type` / `List is too short` and the recipe was dropped. They are now `"minecraft:anvil"`, `"astral_dice:star_coin_bag"` (twice).
- Bumped all three lines to `mod_version=26.4-SNAPSHOT.98+<loader>`; `starengine_version` remains `26.4-SNAPSHOT.18`.
- Verification: `:neoforge-26.1.2:classes --offline` BUILD SUCCESSFUL (8 s, EXIT=0); the built resource JSON contains the string array. Dedicated server (`:neoforge-26.1.2:runServer`) started `testworld`: `Loaded 1578 recipes` (the old `mt_server_gen.log` was 1577), `RecipeManager.byKey(Identifier.parse("astral_dice:astral_anvil"))` is present, and `latest.log` no longer contains `Couldn't parse data file 'astral_dice:astral_anvil'`, `No key neoforge:ingredient_type`, or `List is too short`; `AstralDiceApi.isContentFrozen()` is true and the service is installed. The server was stopped after the check; nothing was pushed or released.
- Honest boundary: in 26.1.2 the `ShapelessRecipe#getIngredients()` accessor is not exposed through the AutoJS Rhino bridge, so the ingredient list is evidenced by the built JSON plus the disappearance of the parser errors, not by reading the runtime ingredient list.

## 26.4-SNAPSHOT.97

### This line

- P2 ownership batch C (user ruling 2026-11-19: `constants拆分，下一批做`). The 25 Astral Dice content constants and `cardCostForStar(int)` moved out of the library `com.merlinkitsune.starengine.component.GameplayConstants` into the new common `com.merlinkitsune.astral_dice.component.AstralGameplayConstants`, all `public static final`. The library keeps only the generic seam (actionbar, team routing, target radius, firearm damage, guide-book flag); `GameplayConfigValues` is unchanged at seven fields.
- 179 Java files rewritten (143 content-only + 36 mixed): content-only files now import the new class; mixed files keep the library import and use the new class only for content symbols. 615 insertions / 579 deletions. The two derived tick fields (`SIGN_ACTIVE_COOLDOWN_TICKS`, `DICE_BLESSING_DURATION_TICKS`) are constant expressions in the new class, so the three `applyConfig` call sites did not change.
- All three builds depend on StarEngine `26.4-SNAPSHOT.18` with version range `[${starengine_version},27.0.0)`.
- Verification: library `.18` clean-published; `javap` on all three library jars shows no content fields or `cardCostForStar`. This repo three-line `clean assemble --offline` BUILD SUCCESSFUL in 26 s (EXIT=0); all three `astral_dice-26.4-SNAPSHOT.97+<loader>.jar` artifacts carry `AstralGameplayConstants.class` with 25 `public static final int` fields, bundle no library `GameplayConstants`, and declare the `.18` range. `work/verify_c.sh` returns 0.
- Honest boundary: no live-game run. The move is value-preserving and compile-checked; config reload reads the unchanged seven-field record, but actual in-game config push and the rewritten references are not re-proven here. TLMDice does not reference these classes and was not changed.

## 26.4-SNAPSHOT.96

### This line

- P2 ownership batch A+B (user ruling 2026-11-19: "先做AB"; Wallet stays in the library, GameplayConstants split deferred). The 18 Astral Dice `MobEffect` subclasses moved from `starengine.effect` into `com.merlinkitsune.astral_dice.effect`; `Rarity` moved from `starengine.item` into the common `com.merlinkitsune.astral_dice.item`; and the three platform `AstralRarities` helpers moved into each line's `com.merlinkitsune.astral_dice.item`.
- 45 Java files were rewritten to the new package names, and 95 same-package imports were removed (18 effect imports + 1 `ChipReadyEffect` import per line). The two NeoForge `META-INF/enumextensions.json` files now point the 5 entries each at `com/merlinkitsune/astral_dice/item/AstralRarities`; a stale path would fail at `Rarity` class load.
- All three builds depend on StarEngine `26.4-SNAPSHOT.17` with version range `[${starengine_version},27.0.0)`.
- Verification: library `.17` was clean-published; its three jars contain none of the moved classes. This repo's three-line `clean assemble --offline` BUILD SUCCESSFUL in 26 s (EXIT=0); all three `astral_dice-26.4-SNAPSHOT.96+<loader>.jar` artifacts were checked with `work/verify_ab.sh` — new effect/Rarity/AstralRarities classes present, old `starengine` paths absent, `AB_VERIFY_OK` for every jar. Residual old-FQN grep over all six source roots is empty.
- Honest boundary: no live-game run. `Rarity` / `AstralRarities` behavior is unchanged apart from the package; the NeoForge enum extension is only proven at the jar/resource level here, so a real startup is still the final check. `GameplayConstants` (batch C) and `StarCoinWalletState` were deliberately left out.

## 26.4-SNAPSHOT.95

### This line

- P0 ownership fix: the platform abstraction that only the mod uses is back in the mod. `com.merlinkitsune.starengine.api.astral.platform.AstralDicePlatform` (207 lines, 29 default methods) moved to `com.merlinkitsune.astral_dice.platform.AstralDicePlatform`; the library no longer carries any `api/astral/platform` type or the two unused imports that pointed at it. This was never a facade contract: addons keep calling `AstralDiceApi`, not the platform type.
- NeoForge 26.1.2 now uses `PartyRelations`, `EliteTargets`, `HoldToSelect` and `SelfTargetable` from StarEngine.
- All three builds depend on StarEngine `26.4-SNAPSHOT.16` with version range `[${starengine_version},27.0.0)`.
- Verification: three-line `assemble --offline` BUILD SUCCESSFUL (37 s, EXIT=0); each jar was checked and contains none of `astral_dice/combat/PartyRelations.class`, `event/EffectTimerGuard.class`, `combat/EliteTargets.class`, `target/HoldToSelect.class` or `target/SelfTargetable.class` (no stale incremental output); the residual-FQN grep over the three edited source roots is empty; the NeoForge jar lists 636 class entries, the Forge jar 660.
- No live tests were run for this batch.

## 26.4-SNAPSHOT.94

### This line

- API ownership flip (user rule 2026-11-19: main line follows the main library, dev-next follows the next library, no cross-region calls; APIs live in StarEngine, the mod only implements them). Every addon-facing contract left the mod jar: 36 interfaces/enums moved from `com.merlinkitsune.astral_dice.api.*` to `com.merlinkitsune.starengine.api.astral.{client,combat,data,event,choice,platform,playerlike}`, `AstralDiceApi` became a library-side facade over a new `AstralDiceService` SPI (100 methods; `platform()` and the deprecated item-bound `registerDiceTier(String,Supplier,int,IntUnaryOperator)` dropped), and the mod now ships `apiimpl.AstralDiceServiceImpl`, installed from all three `AstralDiceMod` constructors right after the platform install. The mod jar keeps no `api/` package at all.
- Two code couplings removed from the shared contracts: `CardChoiceType.matches(ItemStack)` now delegates to the new facade method `matchesCardChoice(type, stack)` (implemented over `ModItems`), and the `AstralEvent` javadoc no longer links the mod's `AstralEventSystem`.
- `AstralEvent` carries `ResourceLocation` on two lines but `Identifier` on 26.1.2, so the library keeps it in `common/src/main/java-rl` for the ResourceLocation lines and ships one 26.1.2-only copy (identical except those two field types) from that platform's source set.
- All three builds depend on StarEngine `26.4-SNAPSHOT.15` with version range `[${starengine_version},27.0.0)`.
- All three offline builds passed. The packaged StarEngine ranges were verified. The library compiled `api/astral` with Identifier on 26.1.2 and ResourceLocation on the other two versions.
- Also fixed a real build-metadata defect found while re-verifying: `generateBuildInfo` did not depend on `compileJava`, so a `clean` build ran it in parallel with `jar` and recorded `classCount: 0` (incremental builds looked fine only because they counted stale classes). It now declares `dependsOn tasks.named("compileJava")` in `neoforge-1.21.1/build.gradle` and `forge-1.20.1/build.gradle`; the two builds reported 635 and 659, matching their jars. Local toolchain paths in `gradle.properties` were also corrected to installed JDKs (Zulu 21 had lost its `bin/`).
- Honest boundary: source- and binary-breaking for addons (imports change, `AstralDiceApi.platform()` is gone); every facade call throws `IllegalStateException` if the service was not installed, and install happens in mod construction, so addons must not call the facade earlier. This change was not tested in game in that batch.

## 26.4-SNAPSHOT.93

### This line

- API surface consolidation, no aliases kept: every addon-facing type now sits under `com.merlinkitsune.astral_dice.api.*`. Moved on all three lines — `event.api.*` → `api.event.*` (5 types), `choice.CardChoiceType` → `api.choice.CardChoiceType`, `platform.AstralDicePlatform` → `api.platform.AstralDicePlatform`. StarEngine made the same move for `target.TargetType` → `api.target.TargetType` and `combat.HostileTargets` → `api.combat.HostileTargets`; 231 astral sources were rewritten, plus every call site inside the library itself. Addons and KubeJS `Java.type` strings must update their imports.
- All three builds depend on StarEngine `26.4-SNAPSHOT.14` with version range `[${starengine_version},27.0.0)`.
- Fixed a real inconsistency: `AstralDiceApi.diceTierIds()` read the library-side `DiceTiers` table while `diceTierViews()` read the project-side `DiceTierRegistry`, so the id list could miss registered playable tiers and include deprecated library-only entries. It now reads `DiceTierRegistry`, the same source as the views.
- `AstralDiceApi` class javadoc now states the two-jar requirement (addons must depend on both `astral_dice` and `starengine`) and the new package paths.
- Verification: three-line `assemble --offline` with JDK 21 — BUILD SUCCESSFUL, no `error:` lines; artifacts `astral_dice-26.4-SNAPSHOT.93+<loader>.jar` in all three `build/libs`; `jar tf` shows `astral_dice/api/{event,choice,platform}/` and no leftover `astral_dice/event/api/`, `astral_dice/choice/CardChoiceType.class` or `astral_dice/platform/AstralDicePlatform.class`; the packaged `neoforge.mods.toml` carries `versionRange="[26.4-SNAPSHOT.14,27.0.0)"` for `starengine`.
- Honest boundary: this is a source- and binary-breaking move for addons (class names changed, no deprecated stubs). Only the moved types are affected — `combat.TargetCategory`, `api.playerlike.*` and the facade keep their signatures, so a consumer that only uses `AstralDiceApi` recompiles unchanged.

## 26.4-SNAPSHOT.92

### This line

- Fixed a silent no-op in the B2 combat facade: `AstralDiceApi.registerSpellDamageModifier(...)` forwarded to `AstralDicePlatform.registerSpellDamageModifier`, whose default body is empty, and none of the three platform implementations overrode it. The call still logged `AP_COMBAT_API: registered=spell_damage_modifier`, but `SpellDamageRegistry.registerModifier` was never reached, so any addon modifier was dropped without a word. All three lines now override the method and forward to `CombatApiAdapters.registerSpellDamageModifier`, matching the shape `registerSpellDamageMatcher` already had.
- Found by the LT-4 live assertion: registering a +40 modifier through the facade left `SpellDamageRegistry.modifiers()` at 10 and added no bonus to any spell damage; the direct internal registration path was unaffected, which is why the B2 batch looked healthy from the source side.
- Verification (live, dev client on neoforge-1.21.1, flat superflat save `testworld`, husk with armor 0 and MAX_HEALTH 1000, damage injected with `/damage ... by @s`): baseline `player_attack` 10 → 990; +40 modifier registered through the facade but no matcher → still 990; after registering a matcher for `msgId == player` → 950; `mob_attack` (matcher does not match) → 990. `SpellDamageRegistry.modifiers()` went 10 → 11; before the fix it stayed at 10.
- Real-spell leg, same husk, same cast (`irons_spellbooks:firebolt` level 1): 1000 → 992 with no modifier (8 damage); after registering +40 through the facade a fresh cast went 1000 → 952 (48 = 8 + 40). The built-in `fire_magic` matcher already classifies this damage, so no custom matcher was needed.
- Honest boundary: `SpellDamageModifier.onHit` could not be exercised from the probe — Rhino's `JavaAdapter` does not override interface default methods (a direct `m.onHit(view, 1)` returns `undefined` and runs the empty default). `isActive` / `apply`, both abstract, are overridden normally and were asserted; `onHit` needs a Java-side implementer.

## 26.4-SNAPSHOT.91

### This line

- Type cleanup (B6 of the API-coverage plan, S2/S3): new `api/data/DiceTierView` (id, card slots, star → chip slots with `chipSlotsAt(int)`), and the facade gains `registerDiceTierView(...)`, `diceTierView(String)` and `diceTierViews()`. The old `registerDiceTier` (both arities), `diceTier` and `diceTiers` stay and are marked `@Deprecated` — source compatible, removal deferred to the next major version.
- NeoForge 26.1.2 now implements `item/chip/ChipEquip` using `getCuriosInventory` and `getStacksHandler` to find `BaseChipItem` in the `chip` slot.
- Honest boundaries: `DiceTierView` is read-only and carries no item stack or persistence semantics, and cannot rename or unregister a tier; `diceTierViews()` covers only playable dice (the item-bound table), not entries registered as bare StarEngine descriptors; `@Deprecated` is a compile-time hint only and changes no runtime behaviour.
- Verification: three-line `assemble --offline` BUILD SUCCESSFUL; `javap` confirmed every artifact carries both the new methods (`registerDiceTierView` / `diceTierView` / `diceTierViews`) and the old signatures (5-arg `registerDiceTier`, `diceTier`, `diceTiers`); `ChipEquip` exists in all three lines.

## 26.4-SNAPSHOT.90

### This line

- Client-side facade (B5 of the API-coverage plan): `AstralDiceApi.openCardInventory(ServerPlayer)` opens the card screen on the server, after the same "dice equipped?" check the keybind path uses, and returns whether the screen opened. New `api/client` package: `AstralHudLayer` (`render(Object graphics, float partialTick)`), `AstralHudLayers` (string ids, duplicate rejection, `pathOf`, ordered snapshot) and `AstralKeyBindings` (id plus default GLFW key code, `translationKey()`).
- All three clients now consume those registries during startup: the HUD loop runs inside the existing GUI-layer/overlay registration and anchors addon layers above the crosshair; the key loop runs inside the existing key-mapping registration and creates one `KeyMapping` per request.
- Server-side policy (P0-10): the facade class javadoc now marks which calls are server-only, and a private `requireServer` guard throws `IllegalStateException` when a client-side entity calls `giveCardTo`, `giveItemTo`, `refreshDiceChipSlots`, `walletDeposit`, `walletWithdraw`, `walletTransfer`, `playerLikeWalletWithdraw`, `playerLikeWalletDeposit` or `openCardInventory`.
- Honest boundaries: the HUD render signature takes `Object` because 1.20.1/1.21.1 use `GuiGraphics` while 26.1.2 uses `GuiGraphicsExtractor` — addons must cast to their line's type; HUD and key registration must happen during mod construction, before client setup, and late registrations are recorded but never shown; 1.20.1 overlay ids accept a path only (the namespace is fixed to this mod), so all lines register by path; addon keys need their own `key.astral_dice.<path>` lang entry; the card shop stays unexposed by decision.
- Verification: three-line `assemble --offline` BUILD SUCCESSFUL; `javap` confirmed `openCardInventory` on the facade and the three `api/client` classes in every built artifact. Dev client: `openCardInventory` returned `true` and opened `CardInventoryMenu` with a dice equipped, `false` after clearing the dice slot; HUD and key registries rejected duplicates and blank ids; client-side calls to `walletDeposit` / `giveItemTo` threw the server-only `IllegalStateException`.

## 26.4-SNAPSHOT.89

### This line

- Economy and config facade (B4 of the API-coverage plan): `AstralDiceApi` gains `isStarCoin`, `starCoinValue` (1 star coin = 1, 1 bag = 9, anything else = 0), `countCarriedStarCoins` (36 inventory slots + offhand, folded into **face value**, not item count), `depositCarriedStarCoins` (same scope, deposits and removes, returns the credited amount) and `giveItemToPlayer` (the mod's central funnel: star coins enter the wallet when both wallet and auto-deposit are enabled, otherwise the inventory, and drop on the ground when full). Config reads: `walletFeatureEnabled`, `autoDepositOnObtain`, `firearmDamageAllowed`, `actionBarDurationTicks` and `actionBarFadeTicks`.
- The three lines already share identical `StarCoinCurrency` / `ResourceConversion` signatures, so B4 is common plus per-line forwarding: eight new `AstralDicePlatform` defaults (`starCoinValue`, `depositCarriedStarCoins`, `giveItemToPlayer`, the three config reads and the two actionbar durations), one `@Override` each on all three lines. `countCarriedStarCoins` stays in `common` because it only needs `starCoinValue` plus the vanilla inventory.
- Honest boundaries: those platform defaults return `0` / `false` when a line is not wired, so a future loader line must implement them or the facade silently degrades; the wallet and deposit calls are server-side (client calls return `0` / `false`); `starCoinValue` only knows star coins and bags, no other currency items; the config reads cannot change values at runtime; the anvil costs, loot rules and actionbar display helper from the same audit item (P2) are not part of this batch.
- Verification: three-line `assemble --offline` BUILD SUCCESSFUL; `javap` confirmed the ten B4 facade methods and the eight platform defaults in every built artifact.

## 26.4-SNAPSHOT.88

### This line

- Selection / card-choice / event / effect facade (B3 of the API-coverage plan): `AstralDiceApi` gains `startTargetSelection`, `isSelectingTarget`, `targetSelectionToken`, `confirmTargetSelection`, `cancelTargetSelection`; `startCardChoice` (slot-count overload and min-slot overload, both returning a session token, `-1` when refused); `registerAstralEvent`, `astralEvent`, `triggerAstralEvent` (with and without a tier owner); `registerCombatResolutionListener`; `effectLevel`, `effectRemainingTicks`, `applyAstralEffect` and `astralEffectIds`. Effect-id resolution, event lookup and event triggering go through six new `AstralDicePlatform` default methods implemented on all three lines, so addons no longer walk `ModEffects.ALL` or call `AstralEventDispatcher` directly.
- New read-only `api/combat/CombatResolutionView` (attacker, target, final damage, landing damage, settled extra damage, dice stack, star level) and `CombatResolutionListener`; both dice-battle paths — player attack and creature attack — fire it after the extra-damage settlement and attack-card durability step, behind a re-entrancy guard so a listener cannot nest-fire itself.
- Honest boundaries: the resolution view is a post-settlement snapshot and cannot rewrite damage; `registerCombatResolutionListener` fires only for dice battles, not arbitrary vanilla damage; the selection/choice API requires a `ServerPlayer` and only exposes session tokens (the UI stays client-side); `triggerAstralEvent` follows the internal dispatcher, so cooldown and eligibility rules remain internal.
- Verification: three-line `assemble --offline` BUILD SUCCESSFUL; `javap` confirmed all 16 B3 facade methods in every built artifact, and each line's `DiceCombatEvents` now has both resolution fire sites.

## 26.4-SNAPSHOT.87

### This line

- Combat registration facade (B2 of the API-coverage plan): new `api/combat` types — the `DiceBattleView` and `SpellDamageView` read-only records plus `AttackPowerModifier`, `DefensePowerModifier`, `ExtraDamageModifier`, `VictimDamageModifier`, `DiceCombatFactor`, `SpellDamageMatcher` and `SpellDamageModifier`. `AstralDiceApi` gains seven registration methods (`registerAttackModifier`, `registerDefenseModifier`, `registerExtraDamageModifier`, `registerVictimDamageModifier`, `registerDiceCombatFactor`, `registerSpellDamageMatcher`, `registerSpellDamageModifier`), each routed through a new `AstralDicePlatform` default method, so addons can tune dice-battle attack/defense power, flat extra damage, any-source victim multipliers, final dice-battle damage, spell-damage scope and spell bonuses without touching internal classes or the loader event objects those classes carry.
- The audit had planned B2 as "common only"; that was wrong. `DiceCombatContext`, `SpellDamageContext`, `DiceCombatModifiers`, `SpellDamageRegistry` and `DiceCombatEvents` exist once **per loader line** (each carries its own `LivingDamageEvent.Pre` / `LivingIncomingDamageEvent`), so `common` can only ship the read-only facade views. Every line therefore gets an identical `combat/CombatApiAdapters` translating those views into its own context types; the platform implementation forwards to it. Registration is init-time only — the internal lists are plain `ArrayList`s walked during combat.
- Honest boundaries: the views are read-only, so addons cannot write the internal context's result fields; `DiceCombatFactor` and the two spell interfaces take a `Player` attacker, so player-like hosts stay outside that channel (same as the internal state today); no entry point that makes a creature *start* a ranged or magic attack exists yet (P0-5 only covers detection and bonuses).
- Verification: three-line `assemble --offline` BUILD SUCCESSFUL; `javap` confirmed the seven facade methods, the seven platform defaults, `CombatApiAdapters` and the nine `api/combat` classes in the built artifacts.

## 26.4-SNAPSHOT.86

### This line

- Card-loadout facade (B1 of the API-coverage plan): new `api/data/InstalledCard` and `api/data/DiceLoadout` read-only records plus a loader-independent `item/card/DiceCardLoadout` service that reproduces the private `CardInventoryMenu#saveToDice` / `#loadFromDice` semantics line by line (half the slots per side, per-side cost accounting, `cardCostForStar(configStarLevel(dice))` cap, persisted star level stays the dice's **actual** star). New facade methods: `diceLoadout`, `canEquipCard`, `equipCard`, `unequipAllCards`. Equipping still **destroys** the card stack (the loadout lives in the dice component) — the facade never deducts it, the caller does; unequipping rebuilds stacks through the original return path (player inventory → drop; player-like hosts go through `giveItemTo` → drop), and temporary-card flags cannot be restored for non-player hosts because the marking API needs a `Player`.
- `useCardOn(LivingEntity, ItemStack)` exposes `CardUseService.useCardFor`: players run the vanilla `ItemStack#use` pipeline; for non-player entities it still reaches the default `useCardForEntity` that returns `false` and logs a WARN — effect cards on player-like hosts remain the upstream gap, so callers must handle `false`. NeoForge 26.1.2 now also includes `CardUseService`.
- `diceChipSlots(ItemStack)` (backed by a new public `DiceCurioItem#chipSlots` on all three lines) exposes the dice-derived chip-slot count, and `hasDiceTier(ItemStack)` answers "is this a dice registered in the tier registry". The dice tooltip judge switched from a hard-coded list of the mod's own 13 dice items to `hasDiceTier`, so addon-registered dice finally get the cost/star/card tooltip lines.
- Verification: three-line `assemble --offline`; facade methods and the loadout service compiled in all three artifacts.

## 26.4-SNAPSHOT.85

### This line

- `PlayerLikeTargets.giveItem` now really delivers to players instead of returning `false`: the player branch routes through the central `ResourceConversion.giveItem` funnel (star-coin auto-deposit → inventory → drop), so player→player, player→maid, maid→player and maid→maid all share one delivery contract. The old early return made `AstralDiceApi.giveItemTo(player, stack)` permanently `false` and forced addons to duplicate inventory/drop logic that silently skipped star-coin absorption.
- Added `AstralDiceApi.isCardItem(ItemStack)` — true for both combat cards (`CardItem`) and effect cards (`BaseEffectCardItem`), which share no common superclass, so addons previously had to reference internal item classes to tell a card from an ordinary item.
- Verification: three-line `assemble --offline` BUILD SUCCESSFUL; compiled bytecode of `AstralDiceApi` / `PlayerLikeTargets` contains the new members.

## 26.4-SNAPSHOT.80

### This line

- Fixed the `giver != null` guard in `AstralDiceApi.giveCardTo`: player-like entities (maids, summons) can never be a `ServerPlayer`, so "maid hands a card to a player" always returned `false`. The giver may now be `null`, treated as an unknown giver — the card is still delivered, only giver-identity passives are skipped (matching the existing `VitaminPillChipItem.giveCard` convention). Found during the TLMDice facade-only rewrite's in-game acceptance (the maid-to-player transfer intent always failed).
- Verification: three-line `assemble --offline` exited 0; the in-game re-check is recorded in the commit message.

## 26.4-SNAPSHOT.79

### This line

- Filled the `AstralDiceApi` facade gaps (2026-11-18 ruling: this branch starts closing the facade). Six new public groups: player-like registration and capability queries, dice/sign read-only queries and sign activation, dice blessing checks, dice-combat participant registration, the player-like wallet registry, and a composite hostile-target probe. Addons no longer need to import the mod's internal implementation classes.
- The `AstralDicePlatform` seam gains three default methods (`registerPlayerLike` / `activateSign` / `hasDiceBlessing`) overridden per loader line, absorbing three three-line differences: the registry type of `ModEffects.DICE_BLESSING`, `BaseSignItem.activateFor` being static on forge-1.20.1, and neoforge-26.1.2 renaming `ResourceLocation` to `Identifier`.
- The three `DiceCombatEvents` static blocks now register their training-dummy hostile probe through the facade; `PlayerLikeWallets.resolve` falls back to the facade wallet table when no internal binding matches.
- Freeze semantics unchanged: `freezeContent()` still freezes only the four dice-tier/sign/chip tables; the new registries are not frozen.

- Verification: three-line `assemble --offline` exited 0 (`BUILD SUCCESSFUL in 18s`, 28 tasks: 17 executed / 11 up-to-date; the facade was compiled green on the old version first, then re-verified after the bump to `.79`). No in-game check in this batch.

## 26.4-SNAPSHOT.78

### This line

- Updated the StarEngine dependency to `1.2.0-pre.1` and incorporated the language corrections, checks, AutoJS cases and documentation from `1.6.0-pre.1`.
- Adopted the release line's final transfer-panel geometry: player-name column 42 -> 52 px (x=24..76) and the selected-target arrow 66 -> 78 (right edge 91, 2 px clear of the scrollbar thumb at 93), replacing the 50/77 values built in `26.4-SNAPSHOT.77`.

- Validation: three-line `assemble` exit 0 (`BUILD SUCCESSFUL in 11s` with `--offline`; 28 tasks: 18 executed / 5 from cache / 5 up-to-date; three `.78` jars, neo `classCount` 643 / forge 668, no `META-INF/jarjar/`). The first online run could not resolve `maven.neoforged.net` from this Windows host, so the check ran against the local Gradle cache and `mavenLocal()`; no live-client check in this batch.

## 26.4-SNAPSHOT.77

### This line

- Widened the card-shop transfer player-name column from 42px to 50px (x=24..74) and moved the pink selected-target arrow from x=66 to x=77. The arrow's right edge is x=90, leaving a 3px gap to the scrollbar control at x=93; the row-hover fill doc now matches the actual (2,+0)-(93,+18) range.
- Validation: three-line `assemble` exit 0 (`BUILD SUCCESSFUL in 28s`, 28 tasks: 23 executed / 5 up-to-date; three `.77` jars). No live-client visual check in this batch.

## 1.6.0-pre.1 (2026-11-16)

### This release

- The first 1.6.0 pre-release included the changes from `26.4-SNAPSHOT.1` through `.76` for Forge 1.20.1, NeoForge 1.21.1 and NeoForge 26.1.2.
- All three builds use StarEngine 1.2.0-pre.1 for content registries, wallet APIs, four-stage damage hooks, damage classification, attack and defense hooks, and integrated GeckoLib.
- `AstralDiceApi` exposes content queries, wallet read/write/transfer, category-filtered damage hooks and `BASE`/`ADDITIVE`/`MULTIPLICATIVE`/`FINAL` attack/defense hooks. NeoForge 1.21.1 and Forge 1.20.1 install the damage classifiers and stat support; the other three lines compile without installing them.
- Companion KubeJS addon `0.0.2` (separate repository): server-script bindings for content, wallet, damage and stat hooks, with the repository-root logo and a required `astral_dice` dependency `[1.6.0-pre.1,)`. Hooks are cleared on script reload and client scripts are rejected.
- Brought the latest development assets and docs into `multi-main`: `images/`, six new `.bbmodel` sources, refreshed AGENTS/DSH rules, and the 1.5.1 release fixes (meito discount NPE, Forge 47.1.47 compatibility, three-line CurseForge upload).
- Validation: three-line release build and the addon's two-line build passed; the NeoForge 1.21.1 and Forge 1.20.1 live KubeJS probes from `26.4-SNAPSHOT.76` cover content counts, freeze state, damage categories, wallet and damage/stat hook registration. That code path is unchanged in this release except for the version pins and the companion addon metadata.
- Sign display names now follow the official wiki: the Z3000 sign reads `Z3000 Sign` / `ゼット3000のスタンド` (English wiki page name and `CharPlayable.nameJapanese`), while the Chinese name stays the community's `垃圾桶立牌` rather than the wiki character title, and the `mamushi_note` tooltips now name the Souri sign by its item names (`Amakawa Souri Sign` / `天川蒼鯉のスタンド`). `tools/sign_display_names.json` now lists 37 signs and `verify_sign_display_names` passes.

- Transfer panel layout: the selected-row arrow moved right (TP_SELECT_X 66 -> 78, keeping 2px clear of the scrollbar thumb) and the player-name column widened from 42px to 52px; synchronized across all three lines.

## 26.4-SNAPSHOT.76

### This line

- Added the public combat API under `com.merlinkitsune.astral_dice.api.combat`: `DamageCategory` (`DICE_MELEE`, `RANGED`, `MAGIC`, `GUN`, `SKILL`, `OTHER`), `DamageCategoryResolver`, `CombatStat` (`ATTACK`, `DEFENSE`), `CombatStatStage` (`BASE`, `ADDITIVE`, `MULTIPLICATIVE`, `FINAL`), `CombatStatContext`, `CombatStatHook`, `CombatStatHandle` and `CombatStatHooks`. Hooks run in descending priority order, exceptions are isolated and logged, display-only contexts bypass hooks, and registration is rejected until the line installs support.
- Extended `AstralDiceApi` with `signs()`, `chips()`, `signIds()`, `chipIds()`, `diceTierIds()`, `isContentFrozen()`; wallet `walletAvailable`/`walletBalance`/`walletHasBalance`/`walletDeposit`/`walletWithdraw`/`walletTransfer` (best-effort transfer with refund); damage-category `installDamageCategoryResolver`/`damageCategory`/`isDamageCategorySupported`; category-filtered `registerDamageHook`; and `installCombatStatSupport`/`isCombatStatSupported`/`registerCombatStatHook`. The existing phase-only `registerDamageHook` and `freezeContent` remain.
- NeoForge 1.21.1 and Forge 1.20.1 install `SpellDamageRegistry::damageCategory` and combat-stat support in common setup; the other three lines compile without installing them. The served lines classify damage as `SKILL` → `GUN` → `MAGIC` → `RANGED` → `DICE_MELEE` → `OTHER`, reusing the existing firearm/spell evidence tables. The gun classification is independent of `GameplayConstants.ALLOW_FIREARM_DAMAGE`, which only affects the spell whitelist.
- Wired combat-stat hooks into `DiceCombatEvents` on both served lines: attack `BASE` after the base attack power and before built-in attack modifiers; attack `ADDITIVE`/`MULTIPLICATIVE` after the built-in loop; attack `FINAL` immediately before `DiceBattleResolver.resolve`; defense `BASE` after the formula and before `defenseBaseDice`/`defenseCardSum`; defense `ADDITIVE`/`MULTIPLICATIVE`/`FINAL` after the padman bypass and before resolution. The combat context uses `display=false`; HUD and tooltip values do not include script hooks.
- Added the standalone KubeJS addon `0.0.1` (separate repository) with a shared two-line reflection binding: content registration/query, wallet read/write, category-filtered damage hooks, attack/defense hooks, the repository-root `logo.png`, and metadata requiring `[26.4-SNAPSHOT.76,)`. The addon is server-script-only; hooks are cleared on reload.
- Validation: three-line `.76` build exit 0 (`BUILD SUCCESSFUL in 8s`, 44 tasks: 32 executed / 12 up-to-date; three `.76` jars), plus the addon's two-line build. NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-202859.log`): `Astral Dice KubeJS 0.0.1 loaded (KubeJS 7, NeoForge 1.21.1)`; probe `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true;magicCategory=magic;diceCategory=dice_melee;walletBalance=166`; behavior probe `cancelHealth=20->20`, `plainHealth=20->16`, attack `BASE` hook `runs=1`, defense `BASE` hook `runs=1`. Forge 1.20.1 live (`scripts/test/win/logs/1.20.1-20261115-203634.log`, with the unrelated Carpet test dependency temporarily excluded via a test-only Gradle init script): `Astral Dice KubeJS 0.0.1 loaded (KubeJS 6, Forge 1.20.1)`; probe `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true`; behavior `cancelSeen=magic/incoming/4/4;cancelHealth=20->20;plainHealth=20->16;statSeen=attack/base/0.20800000056624413;statTargetHealth=0;defenseSeen=defense/base/0;defenseTargetHealth=19`.

## 26.4-SNAPSHOT.75

### This line

- Wired the main mod's built-in signs and chips into the StarEngine content registries. `BuiltinContent` registers 36 signs and 70 chips in common setup on all three lines, before the server-start freeze; `blank_sign` and `blank_chip` are excluded. Sign descriptors use school `generic` and `GameplayConstants.SIGN_ACTIVE_COOLDOWN_TICKS`; chip descriptors use the shop data's school/category, base price 10 and tier weight 6/3/2 (rare/epic/legendary). The tables are static and must be kept in sync with the item/shop data.
- Validation: three-line `.75` `build` exit 0 (`BUILD SUCCESSFUL in 12s`, 44 tasks: 32 executed / 12 up-to-date; three `.75` jars in `build/libs`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-191546.log`): `Signs.size()=36`, `Chips.size()=70`, both frozen after server start; sample descriptors `parunan_sign/generic/3600` and `atm_chip/STARLIGHT/ECONOMY/10/6`; `blank_sign` and `blank_chip` resolve to null; all 70 chip descriptors are non-null. The freeze log is at `:6421`, mod-loaded at `:4795`. The game was stopped after the probe.

## 26.4-SNAPSHOT.74

### This line

- Content registries (`DiceTierRegistry`, `DiceTiers`, `Signs`, `Chips`) now freeze after server start (`ServerStartedEvent` on NeoForge/Forge) instead of during common setup. KubeJS server scripts load after common setup; freezing there would reject `AstralDice.registerSign/registerChip` from scripts. Late registration after freeze still throws `IllegalStateException`.
- Documented DEATH-phase cancellation semantics in `DamageBridge`: cancelling only suppresses platform death processing (drops, death message); it does not restore health or keep the entity alive. Use POST to restore health or rewrite the damage in INCOMING/AFTER_ARMOR if survival is intended.
- Validation: three-line `.74` build exit 0 (`BUILD SUCCESSFUL in 24s`, 44 tasks: 37 executed / 7 up-to-date; three `.74` jars in `build/libs`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-185541.log`): the KubeJS pre-freeze script registered `kubejs_prefreeze_sign` at :5964, the freeze log appeared at :6422, and the probe returned `sign=true;signCount=1;frozenSign=true;frozenChip=true;frozenTiers=true;frozenRegistry=true;lateSign=...IllegalStateException: content registry sign is frozen`. No client visual check in this batch.

## 26.4-SNAPSHOT.73

### This line

- Fixed nine shared shop card entries whose item IDs did not match the registered items (`monster_laser_card` → `effect_card_monster_laser`, `chocolate_cake` → `effect_card_chocolate_cake`, `you_have_i_have` → `effect_card_you_have_i_have`, `monster_brick_card` → `effect_card_monster_brick`, `hamburger` → `effect_card_hamburger`, `luxury_feast` → `effect_card_luxury_feast`, `express_delivery` → `effect_card_express_delivery`, `orbital_strike_card` → `effect_card_orbital_strike`, `directional_blast_card` → `effect_card_directional_blast`). All nine resolved to `minecraft:air`, so the card-trade validator logged nine “excluded item: <air>” errors and the shop pool contained empty entries.
- `CardShopCatalog.applyData` now skips unparsable or unregistered card item IDs and logs an error instead of adding an air `PoolEntry`; a bad shop data pack can no longer put empty cards on a shelf.
- Validation: three-line `.73` build exit 0 (`BUILD SUCCESSFUL in 14s`, 44 tasks: 32 executed / 12 up-to-date; three `.73` jars in `build/libs`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-184222.log`): all 23 shop cards resolve to registered items, `CardShopCatalog.entries()` has 23 entries and `CardTradeFilter.validatePool` reports 0 bad; log lines `:6137` (shop pool 23, abnormal 0) and `:7731` (smoke_reload 23, abnormal 0). The three Curios `scroll/feet/spellbook is not a registered slot type!` errors are unrelated to this change.

## 26.4-SNAPSHOT.72

### This line

- Forge 1.20.1 now exposes all four StarEngine damage phases. Forge still has no native post-health event, so POST is derived from the health delta around `LivingEntity#actuallyHurt`: HEAD records the entry health, RETURN fires POST only when health actually dropped.
- Forge registers `bridge.LivingDamagePostBridgeMixin`. A ThreadLocal stack preserves the source of each nested hit.
- All three builds passed and the Forge refmap points to `m_6475_`. No live-client testing was performed.

## 26.4-SNAPSHOT.71

### This line

- Wired the StarEngine damage-hook chain into the main damage events. NeoForge 1.21.1 and 26.1.2 dispatch all four phases (INCOMING, AFTER_ARMOR, POST, DEATH); Forge 1.20.1 dispatches INCOMING, AFTER_ARMOR and DEATH (no native post event).
- No hooks are registered by default, so the event wiring is behavior-neutral until a mod registers a hook.
- Validation: three-line `build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks: 32 executed / 12 up-to-date; `.71` jars in `build/libs`). No live-client testing in this batch.

## 26.4-SNAPSHOT.70

### This line

- The card shop and chip shop pools are now data-pack driven on all three lines. `data/<namespace>/astral_dice/shop/*.json` declares the 23-card pool and the 70-chip pool (id, tier, school, category, weight, combat flag and star gate); the built-in pools remain the fallback when no valid file is present.
- Added `ShopData` and a shop snapshot in `AstralDiceDataStore`. Each line registers a shop reload listener; `ChipShopCatalog` and `CardShopCatalog` swap their active pool/index after a reload without restarting the server.
- Validation: three-line `build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks: 32 executed / 12 up-to-date; `.70` jars in `build/libs`). No live-client testing in this batch.

## 26.4-SNAPSHOT.69

### This line

- The Astral Anvil and loot injection are now data-pack driven on all three lines. `data/<namespace>/astral_dice/anvil/*.json` controls star-coin costs, XP costs, max star, the material tag and per-item denominations; `data/<namespace>/astral_dice/loot/*.json` controls chest and entity injection through native loot tables.
- Removed the old hardcoded anvil values and the NeoForge GLM / `onLivingDrops` / four-pool paths. The default data lives in `common/src/main/resources`; NeoForge and Forge use deferred reload queues..
- Native tables now cover the common/end-city/buried-treasure chests, star coins and the special star-plate tiers (wither, warden, elder guardian, ghast, wither skeleton, guardian, generic monster). Ordinary mob star-plate odds are unified at 1%; wither 5; ender dragon 100%.
- Validation: three-line `build` exit 0 (`BUILD SUCCESSFUL in 14s`, 44 tasks: 32 executed / 12 up-to-date; `.69` jars in `build/libs`). No live-client testing in this batch.

## 26.4-SNAPSHOT.68

### This line

- The Astral Anvil GUI no longer draws the gray `playerInventoryTitle` (“Inventory”) above the player inventory on all three lines. The NeoForge 1.21.1 screen no longer calls `super.renderLabels`; the other two lines drop their explicit inventory-label draw.
- The anvil title is now rendered from a fixed `container.astral_dice.astral_anvil` component with a Chinese fallback, so the screen no longer depends on the menu-provided title (which could be blank or a raw ID on some loaders).
- Validation: three-line `:build` exit 0 (`BUILD SUCCESSFUL in 18s`, 44 tasks: 37 executed / 7 up-to-date; log `temp/build-68.log`). Live clients on NeoForge 1.21.1, Forge 1.20.1, NeoForge 26.1.2 all opened the Astral Anvil GUI with the title “星愿铁砧” and no gray inventory label: `run/neoforge-1.21.1/screenshots/2026-11-15_14.26.40.png`, `run/forge-1.20.1/screenshots/2026-11-15_14.28.57.png`, `run/neoforge-26.1.2/screenshots/2026-11-15_14.29.25.png`.

## 26.4-SNAPSHOT.67

### This line

- The Astral Anvil no longer resets star level or returns cards under `experimental_star_upgrade`; both the Astral Anvil and the vanilla anvil now always add exactly one star and keep the input dice's applied cards.
- Moved that reset to dice-tier crafting (plain → golden → diamond). With `experimental_star_upgrade` on, the crafted dice is reset to 0★ with no applied cards and zero used attack/defense cost; its card capacity is reset to the 0★ value. The parent dice's applied cards are returned to the player. Crafting inputs and card costs are not refunded (option B).
- Added `DiceUpgradeCraftHandler` on all three lines (server-side, experimental only). Removed the anvil menu/handler reset branch and the `ANVIL_STAR_RESET_CARDS_RETURNED` log.
- The JEI `astral_dice:astral_anvil` page no longer shows `Reset X★ → 0★`; the `star_reset` key was removed from all nine language files, and the config comments now describe the crafting reset instead of an anvil reset.
- Validation: three-line `compileJava` exit 0 (`BUILD SUCCESSFUL in 17s`, 8 tasks; log `temp/compile-b-all-2.log`). Three-line `.67` `:build` exit 0 (`BUILD SUCCESSFUL in 21s`, 44 tasks; 37 executed, 7 up-to-date; log `temp/build-67.log`); all three `.67` jars contain `DiceUpgradeCraftHandler` and were deployed to `run/<line>/mods`. NeoForge 1.21.1 live with `experimental_star_upgrade=true` (`scripts/test/win/logs/1.21.1-20261115-134430.log`): crafted a `golden_dice` in a crafting table from a carded 2★ `astral_dice:dice` (medium card) + 4 gold ingots + 4 star coins; the result was 0★ with empty `appliedStones`, used attack/defense cost 0/0 and capacity 3/3. Taking it returned one `astral_dice:attack_card_medium` (log `:9453`: `CRAFT_STAR_RESET_CARDS_RETURNED player=Dev source=astral_dice:dice star=2->0 cards=1`), and neither the gold ingots nor the star coins were refunded. A second carded 2★ dice in the Astral Anvil upgraded to 3★ with its medium card retained and 25 star coins consumed (64→39), confirming the anvil no longer resets. Clicking the anvil arrow opened the JEI `astral_dice:astral_anvil` page; it reads `星阶 0→1 · 15 星币 / 升级花费：5` with no `重置` text; screenshot `temp/astral-anvil-evidence/neoforge-1.21.1/jei-67-no-reset.png` (sha256 `1f58b4ca2bb801358fd1539dc6873b79661d2d89bdb23d2172d89a0d9c639a92`). The other two lines were built but not live-tested in this batch.

## 26.4-SNAPSHOT.66

### This line

- Fixed the Astral Anvil JEI entry with empty slots: left-clicking the arrow with no items now opens the `astral_dice:astral_anvil` category and lists all 39 upgrade recipes (13 dice × 0/1/2 stars) instead of requiring the input or result slot to contain an item; the 'Show Recipes' tooltip also appears when the GUI is empty. `AstralAnvilJeiBridge` now accepts an empty stack, and the plugin passes the complete recipe list to `RecipesGui` for that case.
- Validation: three-line `.66` `:build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks; 32 executed, 12 up-to-date; log `temp/build-66.log`). NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-132255.log`, loading `astral_dice-26.4-SNAPSHOT.66+neoforge_1.21.1.jar`, `experimental_star_upgrade=false`): cleared the inventory, placed an Astral Anvil at `(8,-60,5)`, opened the empty GUI, then left-clicked the arrow; `mc.screen` changed from `AstralAnvilScreen` to JEI `RecipesGui`, the category contained 39 recipes on page `1/14`, all upgrade entries (star 0→1 / 1→2 / 2→3, Upgrade Cost 10); screenshot `run/neoforge-1.21.1/screenshots/2026-11-15_13.23.52.png`. The other two lines were built but not live-tested in this batch.

## 26.4-SNAPSHOT.65

### This line

- Fixed the Astral Anvil JEI page layout on all three lines: the category is now 128 px wide instead of 180 px, so JEI centers the recipe panel instead of leaving a wide empty margin on the right.
- Clicking the anvil arrow now sends all 39 upgrade pages (13 dice × 0/1/2 stars) to JEI, with the page matching the input dice and current star level moved to the front. Previously only that single recipe was sent, so the GUI always showed page `1/1` and only the plain dice cost.
- Each page now reads its own dice and star level: with `experimental_star_upgrade` off every die shows the 10-level cost; with it on, dice in `dice_t0`…`dice_t4` show 5/10/15/20/30 and untiered dice show 5, while star-coin costs remain 15/20/25 by star level.
- Renamed the JEI cost line from `Enchant Cost` to `Upgrade Cost` (zh: 升级花费, ja: アップグレード費用) in all nine language files.
- Validation: three-line `.65` `:build` exit 0 (`BUILD SUCCESSFUL in 15s`, 44 tasks; 32 executed, 12 up-to-date; log `temp/build-65.log`); all three `.65` jars contain `AstralAnvilJeiCategory.recipesStartingWith` and the renamed `Upgrade Cost` strings. NeoForge 1.21.1 live normal mode (`scripts/test/win/logs/1.21.1-20261115-123420.log`, `experimental_star_upgrade=false`): a `diamond_dice` + 64 star coins showed `cost=10`; clicking the arrow opened `astral_dice:astral_anvil` with the panel centered, page `1/14`, and all 39 entries (13 dice × 0/1/2 stars) read `Upgrade Cost: 10`; screenshot `temp/astral-anvil-evidence/neoforge-1.21.1/jei-65-normal.png`. Experimental mode (`scripts/test/win/logs/1.21.1-20261115-123622.log`, option on): a `nether_star_dice` (t4) + 64 star coins showed `cost=30`; the JEI page starts with `Reset 0★ → 0★` and `Upgrade Cost: 30`, and the 39-entry list splits 3/9/15/9/3 across XP 5/10/15/20/30; screenshot `.../jei-65-experimental.png`. The other two lines were built but not live-tested in this batch.

## 26.4-SNAPSHOT.64

### This line

- Added a JEI recipe shortcut to the Astral Anvil screen on all three lines. Left-clicking the gold arrow now opens the dedicated `astral_dice:astral_anvil` JEI category, which lists the 13 dice × 0/1/2 stars (39 upgrade rules) with the astral anvil as catalyst, star coin cost, and XP cost. The exact page is chosen from the input dice's item and current star level, so it shows the anvil star-upgrade rule rather than the dice's crafting recipe. Hovering the arrow shows a 'Show Recipes' tooltip while JEI is available; the screen talks only to the JEI-free `AstralAnvilJeiBridge`, so the mod still loads without JEI. `AstralAnvilJeiPlugin` is discovered by `@JeiPlugin` on NeoForge/Forge. All nine language files carry the new category and tooltip keys.
- Added `DiceStarUpgrade.starLevel(ItemStack)` (non-dice → -1) so the JEI category and arrow match the exact upgrade page without duplicating component-reading logic.
- Made that JEI page mode-aware. With `experimental_star_upgrade` on, every page now reads `Reset X★ → 0★` and keeps the same 15/20/25 star-coin and tiered XP costs as the in-game anvil; with the option off it still reads `Star X→Y · N Star Coins`. All nine language files carry the new reset key.
- Hid the leftover `astral_dice:vacuum_piece` 'Pipe Prototype' item from gameplay: removed it from all three creative tabs and removed its three NeoForge 1.21.1 language names. The item registration and item model stay because `GrapplingHookRenderer` uses `vacuum_piece` as the internal model carrier for the Z3000 grappling hook; deleting it would break that renderer.
- Validation: three-line `.64` `:build` exit 0 (`BUILD SUCCESSFUL in 3s`, 44 tasks; 21 executed, 23 up-to-date; log `temp/build-64.log`). All three jars contain `AstralAnvilJeiCategory.class`, and every `zh_cn.json` carries `重置 %s★ → 0★`. NeoForge 1.21.1 live (`scripts/test/win/logs/1.21.1-20261115-114726.log`): opened the Astral Anvil GUI, put one `astral_dice:dice` and 64 `astral_dice:star_coin` into the input slots, then left-clicked the arrow. JEI opened `astral_dice:astral_anvil` with page `1/1`: anvil + dice + 15 Star Coins → dice, `重置 0★ → 0★`, `附魔花费: 5` (the test instance has `experimental_star_upgrade=true`; the recipe's own `coinCost` is 15 and `xpCost` is 5). JEI's runtime ingredient inventory returned 1928 item stacks with zero `vacuum_piece` hits, and the creative tab has no Pipe Prototype entry. The other two lines were built but not live-tested in this batch. Screenshot evidence: `temp/astral-anvil-evidence/neoforge-1.21.1/jei-astral-anvil.png` and `...-crop.png` (not committed).


## 26.4-SNAPSHOT.59

### This line

- Fixed the Astral Anvil inventory icon on all three lines. The block model had no `minecraft:block/block` parent, so its item inherited no GUI display transform and rendered as a flat, oversized face instead of a normal block icon. It now inherits the vanilla block GUI transform (30°/225° rotation, 0.625 scale), matching the vanilla anvil item icon. The in-world model, UVs, textures, recipe, and item model are unchanged.
- Validation: three-line `:build` exit 0 (BUILD SUCCESSFUL in 10s, 44 tasks; 32 executed, 12 up-to-date); all three `.59` jars carry the parented block model, and `check_changelog_parity.py` reports `CHANGELOG_PARITY: OK sections=81 entries=1080/1080`. No live run in this batch; this is the standard block GUI display transform, not new rendering code.

## 26.4-SNAPSHOT.58

### This line

- Added the **Astral Anvil** (`astral_dice:astral_anvil`) on all three loader lines: a new anvil-family block that keeps vanilla falling, landing/break sounds, horizontal facing, and never takes durability damage. Its 176×166 anvil-like UI has three input slots (one dice plus two materials) and one result; the material slots are gated by the `astral_dice:astral_anvil_materials` item tag, which starts with only `astral_dice:star_coin`. The block is crafted shapeless from `minecraft:anvil` plus two `astral_dice:star_coin_bag`. It is deliberately not added to the `minecraft:anvil` block tag and its menu never calls `AnvilBlock.damage`, so vanilla anvil damage/removal behavior cannot touch it.
- Vanilla anvil star upgrades remain available. A new common config option, `experimental_star_upgrade` (default `false`, config version 8), controls an experimental path on **both** anvils: when enabled, a successful star upgrade produces a 0★ dice, returns the equipped cards to the player's inventory (survival drops any overflow; creative discards it), and uses tiered XP costs based on the input dice's `astral_dice:dice_t0`…`dice_t4` tags (5/10/15/20/30, fallback 5). With the option off, both anvils keep the existing 10-level cap, star +1, card retention, and 15/20/25 star-coin material costs unchanged.
- Added the three-line assets and wiring: 176×166 GUI texture, 32×32 block texture, block model/blockstate/item model, shapeless recipe, loot table, three-language names/tooltips, pickaxe/needs-iron-tool tags, creative-tab entry, menu type, screen registration, and the 26.1.2 generated blockstate/item-model datagen registrations.

- Validation: three-line `:build` exit 0; incremental rerun BUILD SUCCESSFUL in 2s. All three `.58` jars contain the Astral Anvil classes, GUI/block textures, model, recipe, loot table, and material tag. Follow-up: the menu's XP-cost `DataSlot` now writes only on the logical server, so a dedicated server/client config mismatch can no longer be overwritten by a local client value. All three lines were live-tested (NeoForge 1.21.1, Forge 1.20.1, NeoForge 26.1.2): with the option off, a 2★ dice with cards upgrades to 3★ with cards retained and no quick-move duplication; the Astral Anvil UI/falling block/sounds work, and the vanilla anvil block is not removed. With the option on, both anvils produce a 0★ dice, return cards to the player, and apply t0..t4 XP costs of 5/10/15/20/30; when the inventory is full, survival drops the returned cards and creative discards them. Each line has screenshots of the block model, both GUIs, the post-take inventory, and t4 XP.
- Fixed the Astral Anvil block model on all three lines: the original UVs were written in the 32×32 texture pixel space, outside Minecraft's 0–16 model UV range, so the upper structure sampled adjacent atlas textures and appeared as a transparent colored frame. All UVs are now normalized to 0–16; the block texture and model shape are unchanged.
- Fixed card duplication in the Astral Anvil menu under quick move (Shift-click): `quickMoveStack` empties the result slot before invoking `onTake`, so the passed stack is empty; the 0★/empty-card check then returned the input dice's cards even though the result still carried them. The expected result is now recomputed from the input stack before clearing it, on NeoForge 1.21.1, Forge 1.20.1, NeoForge 26.1.2. Also moved `cost.set(0)` to the logical server only (review P3-A).
- Fixed the same empty-stack issue in the vanilla anvil's `onAnvilRepair` on all three lines: the repair event's `output` is the stack passed by `onTake`, which is empty after quick move, so the old logic skipped both card return and chip-shop refresh. It now uses `DiceStarUpgrade.resultFor(...)` to recompute the expected result from the left input, uses that for the 0★/star +1 check, then returns cards and grants the refresh as before; with the experimental option off, the refresh that quick move used to lose silently is restored too.

## 26.4-SNAPSHOT.53

### This line

- The four chip-school tags cover 41 chips across all three builds, with 11 starlight, 10 healing, 9 mark and 11 charge chips. They follow `ChipShopCatalog.POOL` order and exclude generic chips and `blank_chip`.
- `tools/verify_chip_school_tags.py` now requires all three lines: a missing file, partial coverage, a file in the wrong `item`/`items` directory, an extra school file or constant, a wrong or duplicate value order, a GENERIC / `blank_chip` leak, or a non-`chips.json` member fails the corresponding line.
- The tag check passed on all three platforms with `total=41 chips=71`. All three `.53` builds contain the four school JSON files. No live run was performed because the tags had no in-game consumers at the time.

## 26.4-SNAPSHOT.52

### This line

- Added four flat chip-school item tags to NeoForge 1.21.1, Forge 1.20.1, and NeoForge 26.1.2: `astral_dice:school_starlight` (11), `school_healing` (10), `school_mark` (9), and `school_charge` (11), 41 chips total. Values are filtered in `ChipShopCatalog.POOL` order; the 29 generic chips are untagged and `blank_chip` is excluded.
- The three lines expose `SCHOOL_STARLIGHT` / `SCHOOL_HEALING` / `SCHOOL_MARK` / `SCHOOL_CHARGE` as four `TagKey<Item>` constants in `ModTags.Items`; they are data-only for now and reserved for a future research system.
