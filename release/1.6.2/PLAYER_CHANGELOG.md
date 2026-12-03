# Astral Dice 1.6.2 Release Notes

This update fixes Sign counters and Healing since **1.6.1**.

## Bug Fixes

### Signs

- Unequipping the Jasmine, Misaki, or Padman Sign clears its accumulated bonuses and counters, including when you Shift-click it into your inventory. Re-equipping the Sign starts its count from scratch.

### Healing & Chips

- **Healing timer** — Healing runs once a minute. Dice Blessing no longer triggers it early. The status icon shows the actual time remaining, including after reconnecting.
- **Healing layers** — Each cycle halves the current layers, rounds down, then adds 1, 3, and 2 layers from equipped Medkit - Emergency, Medkit - Complete, and Abyss Reagent chips, respectively. Death clears all Healing layers. When you respawn, chips that are still equipped restore their base layers once.
- **Abyss Reagent** — A Healing pulse grants absorption only when it restores health. The absorption gained is twice the health restored, up to a total of 20 absorption points (10 yellow hearts). Lost absorption can refill on the next pulse that restores health.

## Requirements

- All five builds require **StarEngine 1.2.1 or later**, below 2.0.0. Install it separately for your Minecraft version and loader. [Download StarEngine](https://www.curseforge.com/minecraft/mc-mods/starengine/files)
- **Forge 1.20.1** requires Forge 47.1.47 or later, Curios 5.x, and either Mixin Booster 0.1.3 or later or Sinytra Connector.
- **NeoForge 1.21.1** requires Curios 9 or later. **NeoForge 26.1.2** requires Curios 15 or later.
- **Fabric 1.20.1 and 1.21.1** require Fabric API. The CurseForge files list Trinkets as a required dependency.
