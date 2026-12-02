package com.greekgods.mod.guide;

import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/**
 * Single source of truth for player-facing "how do I get this" text, used by the God Altar tips and the
 * Monster Book. Every statement here must match an implemented recipe, loot table, worldgen feature or
 * mechanic. Update this file whenever recipes/data change.
 */
public final class ModGuide {
   private ModGuide() {
   }

   public record Section(String title, List<String> paragraphs) {
   }

   // ---------------------------------------------------------------------------------------------
   // God Altar tips (may mention altar progression, unlike the Monster Book)
   // ---------------------------------------------------------------------------------------------

   public static String altarTip(Item item) {
      Identifier id = Registries.ITEM.getId(item);
      return switch (id.toString()) {
         case "minecraft:copper_ingot" -> "Mine Copper Ore in the Overworld and smelt the Raw Copper in a Furnace or Blast Furnace.";
         case "greekgods:zinc_ingot" -> "Mine Zinc Ore in the Overworld (stone or deepslate, y -64 to 72, and very common in mountains above y 80). "
            + "A stone pickaxe or better works. Smelt the Raw Zinc in a Furnace or Blast Furnace.";
         case "minecraft:bread" -> "Smelt Dough in a Furnace, Smoker or campfire. Dough: 2 Flour + 1 Water Bucket (the bucket is returned) -> 2 Dough. Flour: 1 Wheat.";
         case "greekgods:cotton" -> "Break Wild Cotton (plains, sunflower plains, savannas and meadows) or grow Cotton Seeds on farmland and harvest them when fully white.";
         case "greekgods:fabric" -> "Craft 4 Cotton -> 1 Fabric (needs Demeter Level 1).";
         case "greekgods:flour" -> "Craft 1 Wheat -> 1 Flour.";
         case "minecraft:pumpkin_pie" -> "Craft Flour + Sugar + Pumpkin + Egg.";
         case "minecraft:sugar" -> "Craft from Sugar Cane (or Honey Bottles).";
         case "minecraft:golden_apple" -> "Craft an Apple surrounded by 8 Gold Ingots, or pick ripe Golden Apple Leaves (Demeter Level 7).";
         case "greekgods:steel_helmet", "greekgods:steel_chestplate", "greekgods:steel_leggings", "greekgods:steel_boots" ->
            "Craft Steel Ingots in the normal armor shape. Steel: Alloy Forge, 4 Iron Ingots + 1 Coal with 1 Limestone agent -> 4.";
         case "greekgods:silver_helmet", "greekgods:silver_chestplate", "greekgods:silver_leggings", "greekgods:silver_boots" ->
            "Craft Silver Ingots in the normal armor shape. Silver: mine Silver Ore and smelt it in a Blast Furnace.";
         case "minecraft:emerald" -> "Mine Emerald Ore in mountain biomes or trade with villagers.";
         case "greekgods:monster_essence" -> "Kill hostile mobs: each kill has a 50% chance to drop Monster Essence, and Looting adds up to 1 extra per level.";
         case "greekgods:bronze_ingot" -> "Alloy Forge (usable from Hephaestus Level 1; craft 8 Bricks around a Furnace): "
            + "3 Copper Ingots + 1 Zinc Ingot in the grid, refining-agent slot empty, plus fuel -> 4 Bronze Ingots.";
         case "minecraft:iron_ingot" -> "Smelt Raw Iron or Iron Ore in a Blast Furnace (a normal Furnace cannot smelt iron). "
            + "Craft the Blast Furnace from 5 Bronze Ingots, a Furnace and 3 Smooth Stone; it can be used from Hephaestus Level 2. "
            + "Iron Golems and chest loot also give iron.";
         case "greekgods:steel_ingot" -> "Alloy Forge: 4 Iron Ingots + 1 Coal or Charcoal in the grid, 1 Limestone in the refining-agent slot, plus fuel "
            + "-> 4 Steel Ingots. Limestone: put Sandstone in a Stonecutter (1 -> 4).";
         case "minecraft:diamond" -> "Mine Diamond Ore deep underground (most common near y -59). Any iron-tier pickaxe works, including every metal pickaxe from this mod.";
         case "greekgods:silver_ingot" -> "Mine Silver Ore underground (y -64 to 32) with an iron-tier pickaxe, then smelt the Raw Silver in a Blast Furnace "
            + "(usable from Hephaestus Level 2).";
         case "greekgods:aqua_fortis" -> "Craft 1 Glass Bottle + 1 Iron Ingot + 1 Spider Eye in any arrangement.";
         case "greekgods:fine_silver_ingot" -> "Alloy Forge: 4 Silver Ingots in the grid + 1 Aqua Fortis in the refining-agent slot, plus fuel -> 4 Fine Silver Ingots.";
         case "greekgods:fine_silver_helmet" -> "Craft 5 Fine Silver Ingots in the helmet shape. Fine Silver comes from the Alloy Forge "
            + "(4 Silver Ingots + 1 Aqua Fortis agent -> 4).";
         case "greekgods:refined_diamond" -> "Alloy Forge: 4 Diamonds in the grid + 1 Aqua Fortis in the refining-agent slot, plus fuel -> 4 Refined Diamonds.";
         case "greekgods:electrum_ingot" -> "Alloy Forge: 2 Gold Ingots + 2 Fine Silver Ingots in the grid + 1 refining agent (Limestone, Aqua Fortis or Blaze Powder), "
            + "plus fuel -> 4 Electrum Ingots.";
         case "greekgods:electrum_helmet", "greekgods:electrum_chestplate", "greekgods:electrum_leggings", "greekgods:electrum_boots" ->
            "Craft Electrum Ingots in the normal armor shape (helmet 5, chestplate 8, leggings 7, boots 4). "
               + "Electrum: Alloy Forge, 2 Gold + 2 Fine Silver + 1 refining agent -> 4.";
         case "greekgods:crystallized_honey" -> "Given by this altar when you repeat a completed level: Level 3 gives 1, Levels 6 and 7 give 2 each.";
         case "greekgods:ichor" -> "Mine Ichor Ore in the Nether (netherrack, basalt or blackstone, y 32 to 120) with an iron-tier pickaxe. "
            + "It drops Ichor (Fortune adds more); Silk-Touched ore can be smelted into Ichor.";
         default -> "Obtained the normal Minecraft way. The Monster Book lists every recipe added by this mod.";
      };
   }

   // ---------------------------------------------------------------------------------------------
   // Monster Book (reference only: no god levels, offerings, rewards or divine powers)
   // ---------------------------------------------------------------------------------------------

   public static final List<Section> MONSTER_BOOK = withExtras(List.of(
      new Section("Monster Book", List.of(
         "A reference for every material, machine, recipe, food and enchantment added by Greek Gods 1.1.",
         "Sections: Machines, Mining, Smelting, Materials, Alloy Forge, Equipment Recipes, Arrows, Smithing, Ichor Forging, Equipment Properties, Athena's Gear, Enchanting, Enchantments, Cotton, Baking, Stews and Salads, Food Effects, Golden Apple Tree, Gods and Vows.",
         "Some machines must first be unlocked at the God Altar; the altar shows what it needs."
      )),
      new Section("Machines", List.of(
         "God Altar: 3 Stone Bricks on top, Stone Bricks + Diamond + Stone Bricks in the middle, 3 Obsidian on the bottom. Mine it with a pickaxe.",
         "Alloy Forge: 8 Bricks around a Furnace. It has a 3x3 ingredient grid, a refining-agent slot, a fuel slot (any furnace fuel) and an output slot.",
         "Blast Furnace: the normal Minecraft block, but crafted from 5 Bronze Ingots, 1 Furnace and 3 Smooth Stone (Bronze replaces Iron).",
         "Stonecutter, Smithing Table and Fletching Table are the normal Minecraft blocks. The Fletching Table opens a 3x3 crafting grid."
      )),
      new Section("Mining", List.of(
         "Zinc Ore: Overworld stone and deepslate, y -64 to 72, and very common in mountains above y 80. Needs a stone pickaxe or better. Drops Raw Zinc.",
         "Silver Ore: Overworld, y -64 to 32 (richest around y -16), with a few extra veins at y -64 to -48. Needs an iron-tier pickaxe. Drops Raw Silver.",
         "Ichor Ore: the Nether, in netherrack, basalt and blackstone between y 32 and 120. Needs an iron-tier pickaxe. Drops Ichor.",
         "Fortune increases all three drops. Silk Touch gives the ore block, which can be smelted.",
         "Every metal pickaxe from this mod is iron-tier: it mines diamonds, but not obsidian or ancient debris."
      )),
      new Section("Smelting", List.of(
         "Raw Zinc, Zinc Ore -> Zinc Ingot: Furnace or Blast Furnace.",
         "Raw Silver, Silver Ore -> Silver Ingot: Blast Furnace only.",
         "Raw Iron, Iron Ore -> Iron Ingot: Blast Furnace only. A normal Furnace cannot smelt iron.",
         "Raw Copper, Copper Ore -> Copper Ingot: Furnace or Blast Furnace (unchanged).",
         "Ichor Ore -> Ichor: Furnace."
      )),
      new Section("Materials", List.of(
         "Limestone: Stonecutter, 1 Sandstone -> 4 Limestone.",
         "Aqua Fortis: crafting table, 1 Glass Bottle + 1 Iron Ingot + 1 Spider Eye in any arrangement.",
         "Monster Essence: hostile mobs (zombies, skeletons, creepers, spiders, endermen, witches, illagers, Nether and End mobs, bosses and more) "
            + "have a 50% chance to drop 1 when killed. Each Looting level can add 1 more.",
         "Ichor: mine Ichor Ore in the Nether (see Mining).",
         "Fine Silver, Refined Diamond, Bronze, Steel, Electrum: made in the Alloy Forge (see Alloy Forge).",
         "Ichor Forging Template: crafting table, 1 Iron Nugget.",
         "Monster Book: crafting table, 1 Book + 1 Monster Essence.",
         "Crystallized Honey, Nectar and Divine Shards are only given by the God Altar. Crystallized Honey is edible (Absorption); Nectar is a drink that permanently adds 1 heart."
      )),
      new Section("Alloy Forge", List.of(
         "Put the ingredients anywhere in the 3x3 grid, in any arrangement; they may also be stacked in one slot. Extra items stay for the next batch.",
         "Fuel is any normal furnace fuel. The refining agent goes in its own slot and is only used by recipes that need one.",
         "Bronze: 3 Copper Ingots + 1 Zinc Ingot, no agent -> 4 Bronze Ingots (5 s).",
         "Steel: 4 Iron Ingots + 1 Coal or Charcoal, agent 1 Limestone -> 4 Steel Ingots (8 s).",
         "Fine Silver: 4 Silver Ingots, agent 1 Aqua Fortis -> 4 Fine Silver Ingots (8 s).",
         "Refined Diamond: 4 Diamonds, agent 1 Aqua Fortis -> 4 Refined Diamonds (10 s).",
         "Electrum: 2 Gold Ingots + 2 Fine Silver Ingots, agent 1 Limestone, Aqua Fortis or Blaze Powder -> 4 Electrum Ingots (9 s).",
         "Netherite: 4 Ancient Debris, agent 2 Blaze Powder -> 4 Netherite Ingots (12 s)."
      )),
      new Section("Equipment Recipes", List.of(
         "Copper, Bronze, Steel, Silver and Electrum each have a sword, pickaxe, axe, shovel, hoe, helmet, chestplate, leggings and boots.",
         "Craft them at a crafting table with the matching ingot in the normal Minecraft shapes (Silver gear uses Silver Ingots).",
         "Fine Silver armor: Fine Silver Ingots in the normal helmet, chestplate, leggings and boots shapes.",
         "Repair gear on an Anvil with its matching ingot (Fine Silver Helmet: Fine Silver Ingot). Hephaestus divine gear is repaired with a Divine Shard."
      )),
      new Section("Arrows", List.of(
         "Arrowheads: 3 matching ingots in any arrangement -> 4 arrowheads.",
         "Copper, Bronze, Iron, Steel and Electrum arrowheads use their own ingots. Silver arrowheads use Fine Silver, Diamond arrowheads use Refined Diamonds, "
            + "Netherite arrowheads use Netherite Ingots.",
         "Arrows: 1 arrowhead + 1 Stick + 1 Feather in any arrangement, including diagonals -> 4 arrows. Use a crafting table or the Fletching Table."
      )),
      new Section("Smithing", List.of(
         "Hephaestus divine gear is made at a Smithing Table: Ichor Forging Template + an Iron piece + 1 Divine Shard of Hephaestus.",
         "Iron sword, pickaxe, axe, shovel, hoe, helmet, chestplate, leggings or boots each become the matching Hephaestus divine piece.",
         "The template is used up each time; craft another from 1 Iron Nugget."
      )),
      new Section("Equipment Properties", List.of(
         "Mod gear never breaks: at zero durability it becomes Broken (no stats, cannot be used) until repaired on an Anvil. Material repairs cost no XP.",
         "Copper: sword has a 10% chance to call lightning on hit during a thunderstorm; armor has a 10% chance to strike attackers with lightning in a thunderstorm.",
         "Bronze: swords and tools add knockback; each armor piece gives knockback resistance.",
         "Steel: swords and tools have a 10% chance to land a triple-damage critical hit; armor has a 10% chance to reflect damage and adds armor toughness.",
         "Silver (and Fine Silver): swords and tools deal 40% more damage to undead, with a chime and blue soul flames; armor heals you for 25% of damage taken from undead.",
         "Electrum: swords and tools attack faster; wearing any Electrum armor gives Speed.",
         "Arrow damage bonus: Copper +0.5, Bronze +1, Iron/Steel/Silver/Electrum +1.5, Diamond +2 (+1 per Power level), Netherite +2.5.",
         "Arrow effects: Copper may call lightning in storms, Bronze adds knockback, Steel has a 20% chance of +2 damage, Silver deals +3 to undead.",
         "Hephaestus divine pickaxe: mined blocks drop already smelted. A full set of divine armor sets attackers on fire."
      ))
   ));

   private static List<Section> withExtras(List<Section> base) {
      List<Section> all = new java.util.ArrayList<>(base);
      all.add(new Section("Ichor Forging", List.of(
         "Smithing Table: Ichor Forging Template + any tool, weapon or armor piece + 1 Ichor.",
         "The result keeps its enchantments and everything else, gets a nether-red name and double durability. Each item can be Ichor-forged once.",
         "Ichor Forging must first be unlocked at the God Altar."
      )));
      all.add(new Section("Athena's Gear", List.of(
         "Aegis: crafting table, Steel Ingot, Refined Diamond, Steel Ingot / Steel Ingot, Shield, Steel Ingot / blank, Steel Ingot, blank. A sturdier shield with built-in Bulwark.",
         "Spear of Athena: crafting table, diagonal of Stick (bottom left), Stick and Steel Ingot (middle), Steel Ingot and Refined Diamond (top right). "
            + "A reach weapon that can be thrown like a trident and takes trident enchantments.",
         "Both recipes must first be unlocked at the God Altar.",
         "Divine Equipment (Smithing Table, Ichor Forging Template + base + Divine Shard): Athena - Steel armor, Spear of Athena, Aegis. "
            + "Demeter - Silver armor and a Silver Hoe (becomes the Divine Sickle).",
         "The Divine Sickle harvests and replants a 3x3 patch of grown crops when you right-click one."
      )));
      all.add(new Section("Enchanting", List.of(
         "Enchanting Table and Anvil work as usual, but they only offer enchantments you have learned from Athena, and only up to rank III until Athena's Mastery.",
         "There is no limit to how many enchantments an item can hold, the Anvil never says Too Expensive, and items do not get more expensive with each use.",
         "Enchantments not listed in this book no longer exist."
      )));
      for (int tier = 1; tier <= 6; tier++) {
         List<String> lines = new java.util.ArrayList<>();
         for (com.greekgods.mod.enchant.AthenaEnchanting.Info info : com.greekgods.mod.enchant.AthenaEnchanting.forTier(tier)) {
            lines.add(info.name() + " (" + info.appliesTo() + "): " + info.description());
         }

         all.add(new Section("Enchantments " + tier + "/6", lines));
      }

      all.add(new Section("Cotton", List.of(
         "Wild Cotton grows in plains, sunflower plains, savannas and meadows. Breaking it gives Cotton and Cotton Seeds.",
         "Plant Cotton Seeds on farmland. When the bolls turn white, harvest for Cotton and more seeds.",
         "Fabric: 4 Cotton -> 1 Fabric (must first be unlocked at the God Altar). Fabric is used for divine offerings and god armor.",
         "Villagers buy Cotton (Farmer) and Fabric (Shepherd) for Emeralds."
      )));
      all.add(new Section("Baking", List.of(
         "Flour: 1 Wheat. Dough: 2 Flour + 1 Water Bucket -> 2 Dough (the bucket is returned). Bread: smelt Dough (Furnace, Smoker or campfire).",
         "Cake: 3 Milk Buckets (top), Sugar, Egg, Sugar (middle), 3 Flour (bottom). Chocolate Cake: 3 Milk Buckets, Sugar, Flour, Sugar, Cocoa Beans, Egg, Cocoa Beans.",
         "Cookies (8): 2 Flour, Cocoa Beans, Sugar. Sugar Cookies (4): 2 Flour, 2 Sugar. Sweet Roll: 2 Flour, Sugar.",
         "Apple Pie: Flour, Sugar, Apple, Egg. Pumpkin Pie: Flour, Sugar, Pumpkin, Egg.",
         "Tarts and pastries (Flour + Sugar + filling): Sweet Berry Tart (3 Sweet Berries), Glow Berry Tart (3 Glow Berries), Melon Tart (3 Melon Slices), "
            + "Chocolate Pastry (2 Cocoa Beans), Honey Pastry (Honey Bottle).",
         "Roasted Beetroot and Roasted Pumpkin: cook Beetroot or a Pumpkin.",
         "All shapeless except the cakes: put the ingredients anywhere in the grid."
      )));
      all.add(new Section("Stews and Salads", List.of(
         "Every stew and salad needs a Bowl. \"Any Mushroom\" means Brown or Red.",
         "Pumpkin Stew: Pumpkin, Potato, any Mushroom. Hearty Mushroom Stew: Brown + Red Mushroom, Potato.",
         "Vegetable Stew: Carrot, Potato, Beetroot, any Mushroom. Mushroom & Beetroot Soup: any Mushroom, Beetroot.",
         "Spiced Mushroom Stew: any Mushroom, Cocoa Beans, Sugar. Golden Vegetable Stew: Carrot, Potato, Beetroot, Golden Carrot.",
         "Berry Salad: Sweet Berries, Apple, Melon Slice. Glow Berry Salad: Glow Berries, Melon Slice, Apple.",
         "Melon Salad: 2 Melon Slices, Sweet Berries. Apple Salad: Apple, Melon Slice, Sweet Berries."
      )));
      List<String> food = new java.util.ArrayList<>();
      food.add("Hold Shift over any food to see its effect. Restoration heals instantly; Insight increases the experience you collect.");
      com.greekgods.mod.demeter.ModFoods.EFFECT_TEXT.forEach((item, text) -> food.add(new net.minecraft.item.ItemStack(item).getName().getString() + ": " + text));
      com.greekgods.mod.demeter.ModFoods.VANILLA_EFFECT_TEXT.forEach((item, text) -> food.add(new net.minecraft.item.ItemStack(item).getName().getString() + ": " + text));
      all.add(new Section("Food Effects", food));
      all.add(new Section("Golden Apple Tree", List.of(
         "Golden Apple Sapling: crafting table, Gold Block in the corners, Golden Apples on the sides, Oak Sapling in the centre (must first be unlocked at the God Altar).",
         "Plant it on dirt or grass. It grows slowly (Bone Meal helps) into a tree with Golden Apple Leaves.",
         "Leaves ripen over time. Right-click a ripe leaf (golden fruit visible) to pick a Golden Apple; it then grows a new one.",
         "Golden Apple Leaves do not decay. Shears collect them; otherwise they sometimes drop a sapling."
      )));
      all.add(new Section("Gods and Vows", List.of(
         "The God Altar serves Hephaestus, Athena and Demeter. Pick a god with the tabs at the top; each has ten levels of offerings.",
         "Level 8 of a god makes their Vow available. Swear it in the altar's Vows panel. You can be sworn to only one god at a time.",
         "A vow grants extra hearts and that god's Vow Power, used with the button above your inventory or the V key. It also lets you continue to Levels 9 and 10.",
         "Changing your vow is allowed once per in-game day. Breaking a vow takes that god back to Level 7: their Level 8-10 powers are lost until you complete those levels again.",
         "Demeter's Frost Wave (Level 6) has its own button and the G key."
      )));
      return List.copyOf(all);
   }
}
