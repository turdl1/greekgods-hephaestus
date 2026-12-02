# Greek Gods

A Fabric mod for Minecraft 1.21.4 that adds the divine progressions of Hephaestus, Athena and Demeter, metallurgy (bronze, steel, silver, fine silver, electrum, refined diamond), the Alloy Forge, the God Altar, metal arrows and a Monster Book reference guide.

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

## Changing textures

Every texture is a PNG in `src/main/resources/assets/greekgods/textures/`. Replace a file with your own of the same name and size, then rebuild (`./gradlew build`). No code changes are needed.

- `item/`: inventory icons for items, 16x16.
- `block/`: block faces, 16x16. Block items such as ores, the altar and the forge use their block's texture in the inventory too, so one file changes both.
- `entity/equipment/humanoid/` and `humanoid_leggings/`: worn armor, 64x32, following the vanilla armor layout.
- `mob_effect/`: status effect icons, 18x18.

`tools/TextureGen.java` created the current placeholder art. Don't run it again after adding your own textures, because it overwrites them.

## Changelog

### Since 1.1.0 (not yet released)

- God Altar, Alloy Forge, ores, Wild Cotton, the Golden Apple sapling and leaves, and Chocolate Cake now show their real names instead of placeholder keys.
- Ores, the God Altar and the Alloy Forge show as 3D blocks in the inventory, like the Ichor Ore.
- Altar offering counts now draw on top of the item icons.

### 1.1.0

Full design notes and every decision made where the change list left a value open: [docs/DESIGN-1.1.md](docs/DESIGN-1.1.md).

**Gods and vows**
- The God Altar now serves **Hephaestus, Athena and Demeter**, ten levels each. Pick a god with the tabs at the top; **Power ?** explains what the selected level grants.
- Level 8 makes a god's vow available. Swear it in the altar's **Vows** panel. You can be sworn to only one god. Switching (once per in-game day) resets the old god to Level 7. Levels 9 and 10 need that god's vow.
- Each vow gives +2 hearts and a **Vow Power**: Forgeheart, Aegis Stance or Harvest Bloom. Use it from the button above the inventory (the **?** explains it) or press **V**. The cooldown shows as a "Vow Power Cooldown" status effect.
- **Nectar** is now a drink: +1 permanent heart that survives death. Each god's first Level 10 gives one.

**Athena: enchanting and mastery**
- Only the 25 listed enchantments exist. The Enchanting Table offers only enchantments you have learned from Athena (rank III cap until Mastery). The Anvil has no "Too Expensive" and no prior-work penalty, and an item can hold any number of enchantments.
- New enchantments: Critical Chance, Afterburn, Amphibious, Split Shot, Bulwark, Deflection, Angler and Plunder. Reworked: Projectile/Blast/Fire Protection, Knockback (Wall Slam), Power (Perfect Shot), Sweeping Edge, Smite, Loyalty, Riptide (boots double jump), Piercing, Unbreaking (items become Broken instead of breaking) and Luck of the Sea.
- Added the Spear of Athena, the Aegis, steel-based Athena divine armor (Last Stand), the Divine Spear and the Divine Aegis.

**Demeter: farming and food**
- Wild Cotton, cotton crops, Fabric, Flour, Dough, and bread made from dough.
- About 20 new dishes, stews and salads. Vanilla foods get effects; hold **Shift** over a food to see them.
- Level powers:
  - Green Thumb
  - Bountiful Fields (3x3 bone meal)
  - Husbandry (twins)
  - Baker's Gift
  - Ichor Agriculture (3x drops, faster growth)
  - Frost Wave (**G**)
  - Golden Apple Tree
  - Eternal Harvest
- Silver-based Demeter divine armor (Verdant) and the Divine Sickle.
- Villagers buy the new crops, dishes and the mod's metals for Emeralds.

**Fixes**
- Fine Silver chestplate, leggings and boots.
- Crystallized Honey is no longer required by any level. It is now an edible reward.
- Ichor Forging works at the Smithing Table: Ichor Forging Template + item + Ichor. The result has a nether-red name and ×2 durability, and keeps everything else.
- Silver weapons really deal +40 % damage to undead, with a sound and blue soul particles.
- Item tooltips are behind **Shift**.
- The title screen and mod list show **Greek Gods v1.1**.

**Testing**
- Run `./gradlew runClientGameTest` for an automated in-game test of progression, vows, items, Demeter powers, combat, the GUIs and save/reload. It writes `build/run/clientGameTest/greekgods-test-report.txt` and screenshots.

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
