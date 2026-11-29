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
         case "minecraft:bread" -> "Craft 3 Wheat in a row at a crafting table.";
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

   public static final List<Section> MONSTER_BOOK = List.of(
      new Section("Monster Book", List.of(
         "A reference for every material, machine and recipe added by Greek Gods: Hephaestus.",
         "Sections: Machines, Mining, Smelting, Materials, Alloy Forge, Equipment Recipes, Arrows, Smithing, Equipment Properties.",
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
         "Crystallized Honey and Divine Shards of Hephaestus are only given by the God Altar."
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
         "Fine Silver Helmet: 5 Fine Silver Ingots in the helmet shape.",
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
         "Mod gear never breaks: durability stops at 1. Repair it on an Anvil.",
         "Copper: sword has a 10% chance to call lightning on hit during a thunderstorm; armor has a 10% chance to strike attackers with lightning in a thunderstorm.",
         "Bronze: swords and tools add knockback; each armor piece gives knockback resistance.",
         "Steel: swords and tools have a 20% chance to deal 2 extra damage; armor has a 10% chance to reflect damage and adds armor toughness.",
         "Silver (and Fine Silver): swords and tools deal 2 extra damage to undead; armor heals you for 25% of damage taken from undead.",
         "Electrum: swords and tools attack faster; wearing any Electrum armor gives Speed.",
         "Arrow damage bonus: Copper +0.5, Bronze +1, Iron/Steel/Silver/Electrum +1.5, Diamond +2 (+1 per Power level), Netherite +2.5.",
         "Arrow effects: Copper may call lightning in storms, Bronze adds knockback, Steel has a 20% chance of +2 damage, Silver deals +3 to undead.",
         "Hephaestus divine pickaxe: mined blocks drop already smelted. A full set of divine armor sets attackers on fire."
      ))
   );
}
