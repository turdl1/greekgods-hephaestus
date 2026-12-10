package com.greekgods.mod.guide;

import java.util.ArrayList;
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

   /** A group of sections with its own tab in the Monster Book. */
   public record Chapter(String name, List<Section> sections) {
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
         case "greekgods:aqua_fortis" -> "Put a Glass Bottle in the Brewing Stand's extra (byproduct) slot on the right, then brew any potion: when the brew finishes the bottle has become Aqua Fortis.";
         case "greekgods:fine_silver_ingot" -> "Alloy Forge: 4 Silver Ingots in the grid + 1 Aqua Fortis in the refining-agent slot, plus fuel -> 4 Fine Silver Ingots.";
         case "greekgods:fine_silver_helmet" -> "Craft 5 Fine Silver Ingots in the helmet shape with 1 Refined Diamond in the top middle. Fine Silver comes from the Alloy Forge "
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
         case "minecraft:arrow" -> "Craft Flint + Stick + Feather -> 4 Arrows, or collect them from Skeletons and Fletcher villagers.";
         case "minecraft:basalt" -> "Mine it in Basalt Deltas and Soul Sand Valleys in the Nether.";
         case "minecraft:blackstone" -> "Mine it in Basalt Deltas, around Bastion Remnants and in Nether lava lakes.";
         case "minecraft:blaze_powder" -> "Craft 1 Blaze Rod -> 2 Blaze Powder.";
         case "minecraft:blaze_rod" -> "Dropped by Blazes, which spawn in Nether Fortresses.";
         case "minecraft:bone" -> "Dropped by Skeletons; also found in desert temples and other chests.";
         case "minecraft:bone_block" -> "Craft 9 Bone Meal; also found in Nether fossils and desert/swamp fossils.";
         case "minecraft:book" -> "Craft 3 Paper + 1 Leather, or break Bookshelves.";
         case "minecraft:bow" -> "Craft 3 Sticks + 3 String, or get one from Skeletons and Fletcher villagers.";
         case "minecraft:cake" -> "Craft 3 Milk Buckets, 2 Sugar, 1 Egg and 3 Wheat.";
         case "minecraft:cod" -> "Catch it with a Fishing Rod or kill Cod in oceans.";
         case "minecraft:compass" -> "Craft 4 Iron Ingots around 1 Redstone Dust.";
         case "minecraft:crossbow" -> "Craft 3 Sticks, 2 String, 1 Iron Ingot and 1 Tripwire Hook, or get one from Pillagers.";
         case "minecraft:crying_obsidian" -> "Found in Ruined Portals and Bastion Remnants, or bartered from Piglins.";
         case "minecraft:dragon_breath" -> "Use a Glass Bottle on the Ender Dragon's breath attack in the End.";
         case "minecraft:egg" -> "Laid by Chickens every few minutes.";
         case "minecraft:ender_pearl" -> "Dropped by Endermen; Cleric villagers also sell them.";
         case "minecraft:experience_bottle" -> "Bought from Cleric villagers or found in chests (Pillager Outposts, Shipwrecks).";
         case "minecraft:feather" -> "Dropped by Chickens.";
         case "minecraft:fermented_spider_eye" -> "Craft a Spider Eye + Brown Mushroom + Sugar.";
         case "minecraft:ghast_tear" -> "Dropped by Ghasts in the Nether.";
         case "minecraft:glass_bottle" -> "Craft 3 Glass in a V shape -> 3 Glass Bottles.";
         case "minecraft:glistering_melon_slice" -> "Craft 1 Melon Slice surrounded by 8 Gold Nuggets.";
         case "minecraft:glowstone_dust" -> "Break Glowstone in the Nether, or get it from Witches and Cleric villagers.";
         case "minecraft:glow_berries" -> "Pick them from Cave Vines in Lush Caves.";
         case "minecraft:glow_ink_sac" -> "Dropped by Glow Squid in dark underground water.";
         case "minecraft:golden_carrot" -> "Craft 1 Carrot surrounded by 8 Gold Nuggets.";
         case "minecraft:gold_block" -> "Craft 9 Gold Ingots.";
         case "minecraft:gold_ingot" -> "Mine Gold Ore (smelt the Raw Gold) or kill Zombified Piglins.";
         case "minecraft:gunpowder" -> "Dropped by Creepers, Ghasts and Witches.";
         case "minecraft:hay_block" -> "Craft 9 Wheat; also found in villages.";
         case "minecraft:heart_of_the_sea" -> "Found in buried treasure chests (follow a Buried Treasure Map from shipwrecks or ocean ruins).";
         case "minecraft:kelp" -> "Break Kelp growing in oceans.";
         case "minecraft:lapis_lazuli" -> "Mine Lapis Lazuli Ore underground.";
         case "minecraft:leather" -> "Dropped by Cows, Horses and Llamas.";
         case "minecraft:lightning_rod" -> "Craft 3 Copper Ingots in a column.";
         case "minecraft:magma_cream" -> "Dropped by Magma Cubes, or craft Slimeball + Blaze Powder.";
         case "minecraft:nautilus_shell" -> "Fished up as treasure, dropped by Drowned holding one, or sold by Wandering Traders.";
         case "minecraft:netherite_scrap" -> "Smelt Ancient Debris (deep in the Nether, y 8 to 22).";
         case "minecraft:nether_bricks" -> "Craft 4 Nether Bricks (smelted Netherrack), or mine them from Nether Fortresses.";
         case "minecraft:nether_star" -> "Dropped by the Wither.";
         case "minecraft:nether_wart" -> "Found in Nether Fortresses; plant it on Soul Sand to grow more.";
         case "minecraft:packed_ice" -> "Craft 9 Ice, or mine it in Ice Spikes and frozen biomes with Silk Touch.";
         case "minecraft:paper" -> "Craft 3 Sugar Cane -> 3 Paper.";
         case "minecraft:phantom_membrane" -> "Dropped by Phantoms, which come for players who haven't slept for a few nights.";
         case "minecraft:prismarine_crystals" -> "Dropped by Guardians around Ocean Monuments.";
         case "minecraft:prismarine_shard" -> "Dropped by Guardians around Ocean Monuments.";
         case "minecraft:rabbit_foot" -> "Sometimes dropped by Rabbits.";
         case "minecraft:rabbit_hide" -> "Dropped by Rabbits.";
         case "minecraft:redstone" -> "Mine Redstone Ore deep underground.";
         case "minecraft:resin_clump" -> "Grows on logs next to Creaking Hearts in Pale Gardens when a Creaking is hurt.";
         case "minecraft:rotten_flesh" -> "Dropped by Zombies.";
         case "minecraft:salmon" -> "Catch it with a Fishing Rod or kill Salmon in rivers and cold oceans.";
         case "minecraft:sculk" -> "Mine it in the Deep Dark, or let a Sculk Catalyst spread it.";
         case "minecraft:sea_pickle" -> "Found on coral reefs in warm oceans.";
         case "minecraft:shield" -> "Craft 6 Planks + 1 Iron Ingot.";
         case "minecraft:snowball" -> "Dig Snow with a shovel.";
         case "minecraft:soul_sand" -> "Mine it in Soul Sand Valleys and around Nether Fortresses.";
         case "minecraft:soul_soil" -> "Mine it in Soul Sand Valleys.";
         case "minecraft:spider_eye" -> "Dropped by Spiders and Witches.";
         case "minecraft:string" -> "Dropped by Spiders; break Cobwebs with a sword.";
         case "minecraft:sweet_berries" -> "Pick them from Sweet Berry Bushes in taiga biomes.";
         case "minecraft:totem_of_undying" -> "Dropped by Evokers in Woodland Mansions and during Raids.";
         case "minecraft:trident" -> "Sometimes dropped by Drowned that hold one.";
         case "minecraft:wheat" -> "Grow Wheat Seeds on farmland and harvest them when fully grown.";
         case "minecraft:white_wool" -> "Shear Sheep, or craft 4 String.";
         case "minecraft:wither_skeleton_skull" -> "Sometimes dropped by Wither Skeletons in Nether Fortresses.";
         default -> com.greekgods.mod.registry.ModIdols.isIdol(new net.minecraft.item.ItemStack(item))
            ? "Bought from master-level villagers: every master sells a god idol."
            : "Check the Monster Book for this mod's recipes and sources.";
      };
   }

   // ---------------------------------------------------------------------------------------------
   // Monster Book (reference only: no god levels, offerings, rewards or divine powers)
   // ---------------------------------------------------------------------------------------------

   // ---------------------------------------------------------------------------------------------
   // Monster Book: one tab per chapter
   // ---------------------------------------------------------------------------------------------

   public static final List<Chapter> CHAPTERS = buildChapters();

   private static Section section(String title, String... paragraphs) {
      return new Section(title, List.of(paragraphs));
   }

   private static List<Chapter> buildChapters() {
      List<Chapter> chapters = new ArrayList<>();
      chapters.add(new Chapter("Start", List.of(
         section("Monster Book",
            "A reference for the materials, machines, recipes, food and mechanics added by Greek Gods.",
            "Use the tabs on the left to jump to a chapter, and the arrows (or arrow keys) to turn pages.",
            "Some machines and recipes must first be unlocked at the God Altar; the altar shows what it needs. "
               + "Recipes appear in the recipe book once you have one of their ingredients."),
         section("Machines",
            "God Altar: 3 Stone Bricks on top, Stone Bricks + Gold Ingot + Stone Bricks in the middle, 3 Smooth Stone on the bottom. Mine it with a pickaxe.",
            "Alloy Forge: 8 Bricks around a Furnace. It has a 3x3 ingredient grid, a refining-agent slot, a fuel slot and an output slot.",
            "Blast Furnace: crafted from 5 Bronze Ingots, 1 Furnace and 3 Smooth Stone (Bronze replaces Iron).",
            "Stonecutter, Smithing Table and Fletching Table are the normal Minecraft blocks. The Fletching Table opens a 3x3 crafting grid.")
      )));
      chapters.add(new Chapter("Metals", List.of(
         section("Mining",
            "Zinc Ore: Overworld stone and deepslate, y -64 to 72, and very common in mountains above y 80. Needs a stone pickaxe or better.",
            "Silver Ore: Overworld, y -64 to 32 (richest around y -16). Needs an iron-tier pickaxe.",
            "Ichor Ore: the Nether, in netherrack, basalt and blackstone between y 32 and 120. Needs an iron-tier pickaxe. Drops Ichor.",
            "Every metal pickaxe from this mod is iron-tier: it mines diamonds, but not obsidian or ancient debris."),
         section("Smelting",
            "Raw Zinc, Zinc Ore -> Zinc Ingot: Furnace or Blast Furnace.",
            "Raw Silver, Silver Ore -> Silver Ingot: Blast Furnace only.",
            "Raw Iron, Iron Ore -> Iron Ingot: Blast Furnace only. A normal Furnace cannot smelt iron.",
            "Ichor Ore -> Ichor: Furnace."),
         section("Materials",
            "Limestone: Stonecutter, 1 Sandstone -> 4 Limestone.",
            "Aqua Fortis: put a Glass Bottle in the Brewing Stand's extra (byproduct) slot and brew any potion. The bottle becomes Aqua Fortis when the brew finishes.",
            "Monster Essence: hostile mobs have a 50% chance to drop 1 when killed. Each Looting level can add 1 more.",
            "Fine Silver, Refined Diamond, Bronze, Steel, Electrum: made in the Alloy Forge.",
            "Crystallized Honey, Nectar and Divine Shards are only given by the God Altar."),
         section("Alloy Forge",
            "Put the ingredients anywhere in the 3x3 grid; they may also be stacked in one slot. Extra items stay for the next batch.",
            "Bronze: 3 Copper Ingots + 1 Zinc Ingot -> 4 Bronze Ingots.",
            "Steel: 4 Iron Ingots + 1 Coal or Charcoal, agent 1 Limestone -> 4 Steel Ingots.",
            "Fine Silver: 4 Silver Ingots, agent 1 Aqua Fortis -> 4 Fine Silver Ingots.",
            "Refined Diamond: 4 Diamonds, agent 1 Aqua Fortis -> 4 Refined Diamonds.",
            "Electrum: 2 Gold Ingots + 2 Fine Silver Ingots, agent 1 Limestone, Aqua Fortis or Blaze Powder -> 4 Electrum Ingots.",
            "Netherite: 4 Ancient Debris, agent 2 Blaze Powder -> 4 Netherite Ingots.")
      )));
      chapters.add(new Chapter("Equipment", List.of(
         section("Equipment Recipes",
            "Copper, Bronze, Steel, Silver and Electrum each have a sword, pickaxe, axe, shovel, hoe, helmet, chestplate, leggings and boots, "
               + "crafted in the normal shapes with the matching ingot. Fine Silver has armor only: each piece also takes 1 Refined Diamond (shown in the recipe book) and is as strong as diamond armor.",
            "Repair gear on an Anvil with its matching ingot; repairing with materials never costs XP. Divine gear is repaired with its Divine Shard."),
         section("Arrows",
            "Arrowheads: 3 matching ingots -> 4 arrowheads. Silver arrowheads use Fine Silver, Diamond arrowheads use Refined Diamonds.",
            "Arrows: 1 arrowhead + 1 Stick + 1 Feather in any arrangement -> 4 arrows. Use a crafting table or the Fletching Table."),
         section("Equipment Properties",
            "Mod gear never breaks: at zero durability it becomes Broken (no stats, cannot be used) until repaired on an Anvil.",
            "Copper: swords may call lightning on hit in a thunderstorm; armor may strike attackers with lightning in a thunderstorm.",
            "Bronze: swords and tools add knockback; armor gives knockback resistance.",
            "Steel: swords and tools sometimes land a triple-damage critical hit; armor sometimes reflects damage.",
            "Silver (and Fine Silver): swords and tools deal more damage to undead; armor heals you when undead hurt you.",
            "Electrum: swords and tools attack faster; Electrum armor gives Speed.",
            "Arrow damage bonus: Copper +0.5, Bronze +1, Iron/Steel/Silver/Electrum +1.5, Diamond +2 (+1 per Power level), Netherite +2.5."),
         section("Smithing",
            "Ichor Forging Template: crafting table, Iron Nuggets around Ichor (top middle) and Limestone (centre) -> 2 templates. The template is used up each time.",
            "Ichor Forging: Template + any tool, weapon or armor piece + 1 Ichor. The item keeps everything, gets a nether-red name and double durability. Once per item.",
            "Divine gear: Template + base + that god's Divine Shard.",
            "Hephaestus: Iron tools and armor. Athena: Steel armor, Spear of Athena, Aegis. Demeter: Silver armor, Silver Hoe (Divine Sickle).",
            "Hermes: Electrum armor. Zeus: Bronze armor. Dionysus: Golden armor. Poseidon: Diamond armor, Trident (Divine Trident). "
               + "Hades: Netherite armor (the helmet becomes the Helm of Darkness), Netherite Sword (Bident)."),
         section("Athena's Gear",
            "Aegis: Steel Ingot, Refined Diamond, Steel Ingot / Steel Ingot, Shield, Steel Ingot / blank, Steel Ingot, blank.",
            "Spear of Athena: Stick (bottom left), Stick and Steel Ingot (middle), Steel Ingot and Refined Diamond (top right). "
               + "It reaches further, can be thrown, and takes trident enchantments.",
            "Both recipes must first be unlocked at the God Altar.")
      )));
      chapters.add(new Chapter("Divine Gear", List.of(
         section("Divine Gear",
            "Each god's Level 9 gives Divine Shards. At a Smithing Table, Ichor Forging Template + the base item + a Divine Shard makes that god's divine version.",
            "Pieces give their bonus on their own. A full set of four armor pieces adds the set power, which needs that god's Level 9 to still be held.",
            "Divine gear never breaks for good: at zero durability it is Broken until repaired with its Divine Shard."),
         section("Hephaestus",
            "Base: iron armor and iron tools.",
            "Divine Sword: 9 damage; every hit sets the target on fire and deals 3 extra fire damage.",
            "Divine Pickaxe: smelts what it mines, so ores drop ingots.",
            "Full set: whoever hits you catches fire. With Forgeheart you also gain Fire Resistance when hit."),
         section("Athena",
            "Base: steel armor, Spear of Athena, Aegis.",
            "Armor: each piece cuts projectile damage by 5%.",
            "Full set: whoever hits you is Exposed for 5 s (glows, is weakened and takes 30% more damage from you).",
            "Last Stand (full set): below 40% health you gain Resistance II, Strength and 4 absorption hearts for 8 s and throw back nearby monsters (45 s cooldown).",
            "Divine Spear: 11 damage, +1 reach, can be thrown and takes trident enchantments.",
            "Divine Aegis: blocking takes 25% less damage (the Aegis 15%). Sworn to Athena, it slows the attackers it blocks."),
         section("Demeter",
            "Base: silver armor, silver hoe.",
            "Armor: each piece slows hunger by 10%.",
            "Full set, Verdant: whoever hits you is snared by roots (heavy Slowness for 3 s). Regeneration while standing on grass, farmland or moss in daylight, and nearby crops grow faster.",
            "Divine Sickle: right-click a grown crop to harvest and replant a 3x3 area. Counts as Plunder III for crops."),
         section("Hermes",
            "Base: electrum armor.",
            "Armor: each piece makes you 3% faster.",
            "Full set, Talaria: no fall damage, and a 20% chance to dodge any attack completely (with a burst of speed)."),
         section("Zeus",
            "Base: bronze armor, Lightning Rod (Thunderbolt).",
            "Armor: each piece has a 5% chance to shock whoever hits you.",
            "Full set, Stormborn: every attacker is shocked for 2.5 hearts and Charged. In rain: Speed II and Strength. The Thunderbolt recharges twice as fast.",
            "Thunderbolt: Smithing Table, Ichor Forging Template + Lightning Rod + Divine Shard of Zeus. Right-click to hurl a very fast lightning bolt: 12 damage (16 if the target is in rain), the target is Charged and arcs hit up to 3 nearby monsters. It never leaves your hand and is never used up; it recharges in 2 s (1 s in a thunderstorm or with the full Zeus Divine set)."),
         section("Dionysus",
            "Base: golden armor.",
            "Armor: each piece makes beneficial potions last 5% longer.",
            "Full set, Maenad: whoever hits you is struck by a random ailment, and every kill gives you Strength, Speed and Regeneration for 8 s."),
         section("Poseidon",
            "Base: diamond armor, Trident.",
            "Armor: each piece makes you swim faster.",
            "Full set, Tideborn: a wave hurls back whoever hits you up close. In water or rain: Dolphin's Grace, Regeneration and Resistance.",
            "Divine Trident: 11 damage, +1 reach, takes trident enchantments and hits harder when thrown."),
         section("Hades",
            "Base: netherite armor, netherite sword.",
            "Helm of Darkness: invisible while sneaking. Each piece cuts fire damage by 10%.",
            "Full set, Lord of the Dead: whoever hits you withers and you drain a heart from them. Undead stop hunting you.",
            "Bident: 11 damage, +1 reach, takes trident enchantments and hits harder when thrown.")
      )));
      List<Section> enchanting = new ArrayList<>();
      enchanting.add(section("Enchanting",
         "Any enchantment can be put on an item, but its rank is capped by your Athena level: rank II needs Athena Level 2, rank III Level 3 and so on.",
         "Items hold a limited number of enchantments: 2 at first, 3 from Athena Level 2, 4 from Level 4, 5 from Level 6 and any number from Level 7.",
         "Enchanting costs more than usual: the Enchanting Table takes 3, 6 or 9 levels, and 5, 10 or 15 when it offers an enchantment that adds damage "
            + "(Critical Chance, Wall Slam, Smite, Sweeping Edge, Power, Split Shot, Piercing, Afterburn).",
         "At the Anvil, damage enchantments cost the most, and every enchantment already on an item makes adding another one cost more levels.",
         "Flame and Fire Aspect are replaced by Afterburn, which works on melee weapons, bows and crossbows.",
         "Enchantments not listed in this book no longer exist."));
      for (int tier = 1; tier <= 6; tier++) {
         List<String> lines = new ArrayList<>();
         for (com.greekgods.mod.enchant.AthenaEnchanting.Info info : com.greekgods.mod.enchant.AthenaEnchanting.forTier(tier)) {
            lines.add(info.name() + " (" + info.appliesTo() + ")" + (info.description().isEmpty() ? "" : ": " + info.description()));
         }

         if (!lines.isEmpty()) {
            enchanting.add(new Section("Enchantments " + tier + "/6", lines));
         }
      }

      chapters.add(new Chapter("Enchanting", enchanting));
      chapters.add(new Chapter("Brewing", List.of(
         section("Brewing Stand",
            "The Brewing Stand has an extra (byproduct) slot on the right. It starts empty: put a Glass Bottle in it yourself and the bottle becomes Aqua Fortis when the brew finishes. This is the only way to make Aqua Fortis."),
         section("Poisons",
            "Styx Water: brew Monster Essence into a Water Bottle.",
            "Fire Poison: Styx Water + Magma Cream. Venom: Styx Water + Spider Eye. Crippling Poison: Styx Water + Cobweb. "
               + "Enfeebling Poison: Styx Water + Fermented Spider Eye. Withering Poison: Styx Water + Wither Rose.",
            "Add Gunpowder to make a splash poison.",
            "Poisons can't be drunk. Pick one up and right-click it onto a weapon in your inventory to coat the weapon: "
               + "its next hits poison whatever they strike.")
      )));
      chapters.add(new Chapter("Farming", List.of(
         section("Crops",
            "Crops and stems grow more slowly than in vanilla Minecraft.",
            "Ichor Farmland: use Ichor on farmland. Crops on it grow much faster and give a bigger harvest. "
               + "If it is trampled or dries out, or you break it, it becomes Ichor-Infused Soil; till that with a hoe to make Ichor Farmland again."),
         section("Cotton",
            "Wild Cotton grows in plains, sunflower plains, savannas and meadows. Breaking it gives Cotton and Cotton Seeds.",
            "Plant Cotton Seeds on farmland and harvest them when the bolls turn white.",
            "Fabric: 4 Cotton -> 1 Fabric."),
         section("Golden Apple Tree",
            "Golden Apple Sapling: Gold Block in the corners, Golden Apples on the sides, Oak Sapling in the centre.",
            "It can ONLY be planted on Ichor-Infused Soil (or Ichor Farmland): use Ichor on farmland, and break or trample the Ichor Farmland to get the soil. It grows slowly (Bone Meal helps) into a tree with Golden Apple Leaves.",
            "Leaves ripen slowly (about two hours of play each). Right-click a ripe leaf to pick a Golden Apple.",
            "The leaves decay like oak leaves and drop a Golden Apple as rarely as oak leaves drop apples (Plunder raises the chance). Shears collect them."),
         section("Baking",
            "Flour: 1 Wheat. Dough: 2 Flour + 1 Water Bucket -> 2 Dough. Bread: smelt Dough.",
            "Cake: 3 Milk Buckets, Sugar, Egg, Sugar, 3 Flour. Chocolate Cake: 3 Milk Buckets, Sugar, Flour, Sugar, Cocoa Beans, Egg, Cocoa Beans.",
            "Cookies (8): 2 Flour, Cocoa Beans, Sugar. Sugar Cookies (4): 2 Flour, 2 Sugar. Sweet Roll: 2 Flour, Sugar.",
            "Apple Pie: Flour, Sugar, Apple, Egg. Pumpkin Pie: Flour, Sugar, Pumpkin, Egg.",
            "Tarts and pastries (Flour + Sugar + filling): Sweet Berry Tart (3 Sweet Berries), Glow Berry Tart (3 Glow Berries), Melon Tart (3 Melon Slices), "
               + "Chocolate Pastry (2 Cocoa Beans), Honey Pastry (Honey Bottle).",
            "Roasted Beetroot and Roasted Pumpkin: cook Beetroot or a Pumpkin."),
         section("Stews and Salads",
            "Every stew and salad needs a Bowl. \"Any Mushroom\" means Brown or Red.",
            "Pumpkin Stew: Pumpkin, Potato, any Mushroom. Hearty Mushroom Stew: Brown + Red Mushroom, Potato.",
            "Vegetable Stew: Carrot, Potato, Beetroot, any Mushroom. Mushroom & Beetroot Soup: any Mushroom, Beetroot.",
            "Spiced Mushroom Stew: any Mushroom, Cocoa Beans, Sugar. Golden Vegetable Stew: Carrot, Potato, Beetroot, Golden Carrot.",
            "Berry Salad: Sweet Berries, Apple, Melon Slice. Glow Berry Salad: Glow Berries, Melon Slice, Apple.",
            "Melon Salad: 2 Melon Slices, Sweet Berries. Apple Salad: Apple, Melon Slice, Sweet Berries."),
         new Section("Food Effects", foodEffects())
      )));
      chapters.add(new Chapter("Villagers", List.of(
         section("Market",
            "Every villager with a job has a market under its trades. Put items in the Sell slot: the number shows how many it takes to make one Emerald, "
               + "and you can take as many Emeralds as your stack pays for.",
            "Each item is bought by one kind of villager. A red X means this one won't buy it; hover over it to see who will.",
            "Prices are low: a stack of Cobblestone or Dirt is worth about one Emerald.",
            "The Buy list holds goods that villager always sells and never runs out of. Masons sell stone and concrete in bulk."),
         section("Idols",
            "Every god has an Idol. They can be placed as decorations.",
            "Every master villager sells a god Idol for 32 Emeralds. Each villager has its own god.")
      )));
      chapters.add(new Chapter("Gods", List.of(
         section("The God Altar",
            "The altar serves Hephaestus, Athena, Demeter, Hermes, Zeus, Dionysus, Poseidon and Hades. Pick a god with the tabs on its left side; "
               + "it opens on the god you looked at last.",
            "Each god has ten levels of offerings. Items you put in the altar stay there until the level is complete."),
         section("Vows",
            "Level 8 of a god makes their Vow available. Swear it in the altar's Vows panel. You can be sworn to only one god at a time.",
            "A vow grants extra hearts and that god's Vow Power, and lets you continue to Levels 9 and 10.",
            "You can change your vow at any time. Breaking a vow takes that god back to Level 7."),
         section("Powers",
            "Powers you can use appear as buttons above your inventory, which also show their cooldowns.",
            "V uses your Vow Power. Click the small box inside a power's button to bind it to G. Every power can also get its own key in Controls.",
            "Vow Powers recharge once per Minecraft day."),
         section("Winter",
            "Demeter's Level 10 power, used while sworn to Demeter, brings Winter to the Overworld for 3 minutes. It shows at the top of the screen.",
            "In Winter rain turns to snow, and mobs that touch you or that you hit are chilled and slowed. It never reaches the Nether or the End.")
      )));
      return List.copyOf(chapters);
   }

   private static List<String> foodEffects() {
      List<String> food = new ArrayList<>();
      food.add("Hold Shift over any food to see its effect. Restoration heals instantly; Insight increases the experience you collect.");
      com.greekgods.mod.demeter.ModFoods.EFFECT_TEXT.forEach((item, text) -> food.add(new net.minecraft.item.ItemStack(item).getName().getString() + ": " + text));
      com.greekgods.mod.demeter.ModFoods.VANILLA_EFFECT_TEXT.forEach((item, text) -> food.add(new net.minecraft.item.ItemStack(item).getName().getString() + ": " + text));
      return food;
   }
}
