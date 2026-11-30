# Astral Dice 1.6.1 Release Notes

This update covers dice combat changes and compatibility fixes since **1.6.0**.

## Balance & Quality of Life

- **Dice combat weapons** — Axes and the Voracious Pan still trigger dice combat. Pickaxes, shovels, hoes, fishing rods, shears, and other tools no longer trigger it. Multi-tools that count as pickaxes, shovels, or hoes follow the tool rule.

## Bug Fixes

### Loot

- **NeoForge 1.21.1 and 26.1.2** — Restored Astral Dice rewards in loot chests, Trial Chamber vaults, and mob drops when a cross-loader compatibility layer is installed.
- **Forge 1.20.1 and NeoForge 26.1.2** — Fixed duplicate Star Plate rolls from chests and mobs. On 26.1.2, each ominous vault opening rolls its Golden Star Plate reward once.

### Target Selection

- **NeoForge 1.21.1** — Fixed target selection around moving or rotating ships. Hits and outlines follow the target, and ship walls properly obstruct targeting.
- **NeoForge 26.1.2** — Fixed unresponsive pause menu buttons while targeting with a held effect card. Target selection can continue after returning to the game.

## Requirements

- All five builds require a separate installation of **StarEngine 1.2.1 or later**, below 2.0.0, for the matching loader and Minecraft version.
- **Forge 1.20.1** requires Forge 47.1.47 or later, Curios 5.x, and either Mixin Booster 0.1.3 or later or Sinytra Connector.
- **NeoForge 1.21.1** requires Curios 9 or later. **NeoForge 26.1.2** requires Curios 15 or later.
- **Fabric 1.20.1 and 1.21.1** require Fabric API. The CurseForge files list Trinkets as a required dependency.
- The loot compatibility fixes apply to Forgified Fabric API. The ship targeting fix applies to NeoForge 1.21.1 setups with Create Aeronautics and Sable 2.0.6.
