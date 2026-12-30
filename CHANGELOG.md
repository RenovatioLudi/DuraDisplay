# Changelog

## 0.1.3
- Added the settings screen the original has, laid out the same way. Open it from the Mods list on Forge and NeoForge, or
  from Mod Menu on Fabric. Done applies your changes without a restart.
- Damaged items that are unbreakable now show their durability, as in the original.
- An item damaged past its maximum now shows 0 instead of a negative number.
- Creative inventory tab icons no longer get numbers (1.20.1 and 1.21.1).
- Long text that spills into the next slot is now covered by that slot's item, as in the original.
- When two modules draw on one item, every bar is now drawn before any text (the original's 1.5.1).

## 0.1.2
- Fixed a crash at startup with older mod loaders: Fabric Loader before 0.19.5 (Minecraft 1.20.1 and 26.1.2 to 26.3)
  and NeoForge before 26.1.2.114.

## 0.1.1
- The jars now include the license file.

## 0.1.0
- Ported GTNewHorizons/DuraDisplay (tag 1.5.0 / 1.4.7) across Minecraft 1.20.1 (Forge, Fabric) and 1.21.1, 26.1.2, 26.2, 26.3, and 26.4 (NeoForge, Fabric).
- Added Text (0.5x scale, 1px black outline, numpad 1 to 9), horizontal Bar, and bottom-anchored VerticalBar renderers with smooth sub-pixel bars.
- Added all five GTNH color modes (`RYGDurability`, `Threshold`, `Vanilla`, `Single`, `Smooth`) and six text formats (`PERCENT`, `REMAINING`, `USED`, `MAX`, `FRACTION`, `CONTAINER`).
- Added durability, charge (Forge/NeoForge/Fabric energy + optional AE2 power), gadgets (Flint & Steel, AE2 cutting knives), and container (vanilla bundles) overlays with `config/duradisplay.properties`.
- GregTech CEu items show their stored EU on Forge 1.20.1, and GregTech's own bars are hidden while the matching overlay is on, as GTNH does.
- The config file now has GTNH's comments above each module and setting.
- A true/false setting with any other value now keeps its default, as in GTNH.
- Overlay text is smoothed the way GTNH smooths it, which shows at odd GUI scales such as 1, 3 and 5.
