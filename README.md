# Greek Gods: Hephaestus Prototype

A Fabric mod for Minecraft 1.21.4 that adds Hephaestus's divine progression, metallurgy (bronze, steel, silver, fine silver, electrum, refined diamond), the Alloy Forge, the God Altar, metal arrows and a Monster Book reference guide.

## Download

Get the latest **`greekgods-<version>.jar`** from the [Releases](../../releases/latest) page.

## Requirements

| Needed | Version |
|---|---|
| Minecraft | **1.21.4** exactly (not 1.21.5+) |
| Fabric Loader | 0.16.10 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=1.21.4) | any build for 1.21.4 |

## Install

1. Create a Minecraft **1.21.4** profile with the **Fabric** loader (CurseForge, Modrinth App, Prism, or the Fabric installer).
2. Put the mod jar and Fabric API into that profile's `mods` folder.
3. Remove any older `greekgods` jar from the folder.

## Building from source

Requires JDK 21 (the path is set in `gradle.properties`; change `org.gradle.java.home` if yours differs).

```
./gradlew build
```

The jar is written to `build/libs/`. `./gradlew runClient` starts a development client with the mod loaded.

The source in `src/` was recovered by decompiling the v8 prototype jar (no original source was available) and then fixed up so it compiles against the real Minecraft 1.21.4 + Fabric API.

## Changelog

### 0.2.0

**Alloy Forge**
- Recipes were never loaded: Minecraft 1.21 reads `data/<ns>/recipe/`, not `recipes/`, and needs the 1.21.2+ ingredient format. All recipes moved and converted; Bronze and Steel now work.
- The 3x3 grid is fully shapeless: ingredients can go in any slot, in any arrangement, or stacked in one slot. Extra items stay for the next batch; any unrelated item blocks the recipe.
- Quantities are checked exactly. Recipes without a refining agent ignore (and never consume) whatever is in the agent slot; recipes with one require the right agent and amount.
- Verified on a test server: Bronze, Steel, Fine Silver, Refined Diamond, Electrum and Netherite all produce their outputs, and invalid inputs do not.

**Blast Furnace**
- The custom Blast Furnace block is removed. The vanilla Blast Furnace is used instead; its crafting recipe uses 5 Bronze Ingots instead of Iron, and using it still requires Hephaestus Level 2.
- Raw Silver and Silver Ore smelt only in the Blast Furnace. Raw Iron and Iron Ore smelt only in the Blast Furnace (the normal Furnace iron recipes are disabled). Zinc smelts in either.

**Arrows**: arrowhead and arrow recipes are shapeless, so diagonal and any other arrangement work.

**Monster Essence**: dropped by hostile mobs with a 50% chance (was 15%); each Looting level can add one more.

**Limestone**: 1 Sandstone in a Stonecutter gives 4 Limestone (verified).

**Ichor**: Ichor Ore now generates in the Nether (y 32 to 120, about 10 per chunk). It was not tagged as pickaxe-mineable, so mining it dropped nothing; fixed. It needs an iron-tier pickaxe, and Silk-Touched ore smelts into Ichor.

**God Altar**
- A "?" button above each offering slot opens an info box explaining how to get that item, including machines, ingredients and level requirements.
- The window was 310 px tall and the hotbar fell off the screen at normal GUI scales; it is now 226 px and items can be offered from the hotbar.
- Empty offering slots show the item needed and the amount, with a tooltip.

**Monster Book**: craft 1 Book + 1 Monster Essence. Opens a paged reference covering machines, mining, smelting, materials, every Alloy Forge recipe, equipment recipes, arrows, smithing and equipment properties. It has no god levels, offerings or rewards. All text lives in `ModGuide.java` and was checked against the actual recipes and code.

**Custom GUIs**: item names and tooltips now show when hovering in the God Altar, Alloy Forge and Fletching Table. The Fletching Table supports shift-click and clears its output when the ingredients are removed.

**Attainability fixes**
- Level 9 gave 7 Divine Shards for 9 divine items; it now gives 9, and repeating it gives 1 more.
- The God Altar and Alloy Forge had no loot tables and were not pickaxe-mineable, so breaking them destroyed them. They now drop themselves.
- Removed a Smithing recipe that turned a Fine Silver Helmet + Ichor into the same helmet (it only wasted Ichor).
- Hephaestus divine pickaxe: smelted drops were added on top of the normal drops (duplication). It now replaces the drops.
- Divine armor "full set" effect triggered with a single piece; it now needs all four.
- Metal arrow hit effects never fired (the hook targeted the wrong class); fixed.

### 0.1.0-fixed

- Fixed the startup crash (`NoSuchMethodError: class_2960.of`) caused by a half-remapped jar.

## Known issues

- The mod has no icon in the mod list.
- The anvil "no XP cost" repair mixin from the original prototype is not enabled.

## License

MIT, as declared by the original mod (`fabric.mod.json`). See [LICENSE](LICENSE).
