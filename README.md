# DuraDisplay

[![CurseForge downloads](https://cf.way2muchnoise.eu/1891198.svg)](https://www.curseforge.com/minecraft/mc-mods/duradisplay-modern)

A client-side port of [GTNewHorizons/DuraDisplay](https://github.com/GTNewHorizons/DuraDisplay) (tag `1.5.1`,
commit `a7b165d`) for Minecraft 1.20.1 (Forge, Fabric) and 1.21.1, 26.1.2, 26.2, 26.3, and 26.4 (NeoForge, Fabric).
Not affiliated with the GTNH team.

## What it does
Replaces vanilla item durability bars with configurable numerical overlays, horizontal bars, or vertical bars on hotbar,
inventory, container, armor, and recipe-viewer slots:

- Durability (`durability`): damaged tools and armor shown as bottom-center percentages (`RYGDurability` green-yellow-red
  gradient) with a 1-pixel black outline. Hidden when undamaged (`ShowWhenFull=false`).
- Charge (`charge`): stored item energy shown at top-center (`Smooth` gradient, shown when full). Reads Forge/NeoForge
  energy capabilities (`ForgeCapabilities.ENERGY` on 1.20.1, `Capabilities.EnergyStorage.ITEM` on 1.21.1,
  `Capabilities.Energy.ITEM` on 26.x), optional Fabric Team Reborn Energy API, and optional AE2 `IAEItemPowerStorage`. On Forge 1.20.1,
  GregTech CEu items show their stored EU and GregTech's own bars are hidden while the matching overlay is on.
- Gadgets (`gadgets`): remaining use count in white for allowlisted low-durability utility items (`minecraft:flint_and_steel`,
  `ae2:certus_quartz_cutting_knife`, `ae2:nether_quartz_cutting_knife`), shown even when full.
- Container (`container`): remaining (or used, via `container.ShowFullness`) capacity on vanilla bundles (`48/64`), hidden
  when empty by default.

Change settings in game from the Mods list on Forge and NeoForge, or from [Mod Menu](https://modrinth.com/mod/modmenu)
on Fabric. The screen is laid out like the original's. Settings are saved in `config/duradisplay.properties` and follow the original's module names, defaults, styles (`Text`, `Bar`, `VerticalBar`),
formats (`PERCENT`, `REMAINING`, `USED`, `MAX`, `FRACTION`, `CONTAINER`), numpad positions (`1` to `9`), and color modes
(`RYGDurability`, `Threshold`, `Vanilla`, `Single`, `Smooth`). The original's handlers for 1.7.10-only mods do
not apply on modern versions.

## Building
- `tools/build.sh all` builds every version and copies dev jars to `dist/dev/`.
- `tools/build.sh 26.2` builds a single version.

License: MIT.
