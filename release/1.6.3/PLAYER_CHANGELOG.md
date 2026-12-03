# Astral Dice 1.6.3 Release Notes

This update changes Airbag and fixes Counterattack on Fabric since **1.6.2**.

## Balance & Quality of Life

- **Airbag** — Spends 6 Charge to negate lethal damage, with a one-minute cooldown. If you had less than 20 health before it triggered, it restores you to 20 health or your maximum health, whichever is lower. At 20 health or more, it preserves your health. Airbag no longer retaliates or starts a Counterattack window.

## Bug Fixes

### Counterattack

- **Fabric 1.20.1 and 1.21.1** — Counterattack now follows the Forge and NeoForge rules. A qualifying melee hit spends one Counterattack charge to start a ten-second window. Further counters during that window are free, and duplicate counters in the same game tick resolve once.
- **Amakawa Souri Sign and Guardians** — Souri gains a Golden Scale when the Counterattack window starts. Guardian beams count as ranged damage.

## Requirements

- All five builds require **StarEngine 1.2.1 or later**, below 2.0.0. Install it separately for your Minecraft version and loader. [Download StarEngine](https://www.curseforge.com/minecraft/mc-mods/starengine/files)
- **Forge 1.20.1** requires Forge 47.1.47 or later, Curios 5.x, and either Mixin Booster 0.1.3 or later or Sinytra Connector.
- **NeoForge 1.21.1** requires Curios 9 or later. **NeoForge 26.1.2** requires Curios 15 or later.
- **Fabric 1.20.1 and 1.21.1** require Fabric API. The CurseForge files list Trinkets as a required dependency.
