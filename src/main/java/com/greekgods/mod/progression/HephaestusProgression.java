package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class HephaestusProgression {
   private static final God G = God.HEPHAESTUS;

   private HephaestusProgression() {
   }

   static void register() {
      GodProgression.add(
         BlessingEntry.builder(G, 1, "alloy_forge", "Alloy Forge")
            .require(Items.COPPER_INGOT, 8)
            .require(ModItems.ZINC_INGOT, 4)
            .require(Items.BREAD, 4)
            .xp(50)
            .repeatXp(15)
            .flags("alloy_forge:unlocked")
            .describeReward("Unlocks use of the Alloy Forge")
            .describeReward("Grants XP")
            .describePower("The Alloy Forge combines metals in a 3x3 grid (any arrangement) with fuel to make Bronze, Steel and later alloys.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 2, "blast_furnace", "Blast Furnace")
            .require(ModItems.BRONZE_INGOT, 32)
            .require(Items.EMERALD, 12)
            .require(ModItems.MONSTER_ESSENCE, 12)
            .require(Items.BREAD, 8)
            .xp(90)
            .repeatXp(20)
            .flags("blast_furnace:unlocked")
            .describeReward("Unlocks use of the Blast Furnace")
            .describeReward("Grants XP")
            .describePower("Iron and Silver ores only smelt in a Blast Furnace, which now needs this level to use.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 3, "steel", "Steel")
            .require(Items.IRON_INGOT, 32)
            .require(ModItems.BRONZE_INGOT, 32)
            .require(Items.EMERALD, 32)
            .require(ModItems.MONSTER_ESSENCE, 16)
            .xp(140)
            .repeatXp(25)
            .flags("steel:unlocked", "steel:faster_smelting_unlocked")
            .onRepeat((player, data) -> {
               GodProgression.giveItems(player, Items.BREAD, 8);
               GodProgression.giveItems(player, ModItems.CRYSTALLIZED_HONEY, 1);
            })
            .describeReward("Unlocks Steel + faster smelting")
            .describeReward("Repeat reward: 8 Bread, 1 Crystallized Honey, XP")
            .describePower("Steel is made in the Alloy Forge. Steel weapons have a chance to land a 3x critical hit.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 4, "metal_arrows", "Metal Arrows")
            .require(ModItems.STEEL_INGOT, 24)
            .require(Items.EMERALD, 16)
            .require(ModItems.MONSTER_ESSENCE, 8)
            .xp(160)
            .repeatXp(30)
            .flags("metal_arrows:unlocked", "fletching_table:unlocked")
            .describeReward("Unlocks Metal Arrows + Fletching Table")
            .describeReward("Grants XP")
            .describePower("The Fletching Table turns arrowheads, sticks and feathers into metal arrows; each metal adds its own effect.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 5, "advanced_refinement", "Advanced Refinement")
            .require(Items.EMERALD, 50)
            .require(Items.DIAMOND, 16)
            .require(ModItems.SILVER_INGOT, 16)
            .require(ModItems.AQUA_FORTIS, 8)
            .xp(200)
            .repeatXp(35)
            .flags("refined_diamond:unlocked", "fine_silver:unlocked", "diamond_refinement:unlocked", "silver_refinement:unlocked")
            .describeReward("Unlocks Refined Diamond + Fine Silver")
            .describeReward("Grants XP")
            .describePower("Refine Diamonds and Silver in the Alloy Forge using Aqua Fortis as the refining agent.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 6, "fire_transfer", "Fire Transfer")
            .require(ModItems.STEEL_INGOT, 64)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .xp(260)
            .repeatXp(40)
            .flags("power:fire_transfer")
            .onRepeat((player, data) -> GodProgression.giveItems(player, ModItems.CRYSTALLIZED_HONEY, 2))
            .describeReward("Unlocks the Fire Transfer power (permanent)")
            .describeReward("Repeat reward: 2 Crystallized Honey, XP")
            .describePower("Passive. While you are on fire, your next melee hit moves the flames to the target: it deals extra fire damage, sets them burning and puts you out.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 7, "ichor_forging", "Ichor Forging")
            .require(Items.DIAMOND, 8)
            .require(ModItems.FINE_SILVER_HELMET, 1)
            .require(ModItems.STEEL_INGOT, 16)
            .require(Items.IRON_INGOT, 16)
            .require(ModItems.BRONZE_INGOT, 16)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .xp(320)
            .repeatXp(45)
            .flags("ichor_forging:unlocked")
            .onRepeat((player, data) -> GodProgression.giveItems(player, ModItems.CRYSTALLIZED_HONEY, 2))
            .describeReward("Unlocks Ichor Forging at the Smithing Table")
            .describeReward("Repeat reward: 2 Crystallized Honey, XP")
            .describePower(
               "Smithing Table: Ichor Forging Template + any tool, weapon or armor + Ichor. The item's name turns nether red and its durability doubles; enchantments are kept. Each item can be forged once."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 8, "hephaestus_vow", "Hephaestus's Vow")
            .require(ModItems.ELECTRUM_INGOT, 32)
            .require(ModItems.REFINED_DIAMOND, 16)
            .require(ModItems.STEEL_INGOT, 32)
            .require(ModItems.FINE_SILVER_INGOT, 16)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.ICHOR, 4)
            .xp(420)
            .repeatXp(50)
            .flags("power:forgeheart")
            .describeReward("Makes Hephaestus's Vow available (take it with the Vows button)")
            .describeReward("While sworn: +2 max hearts and the Forgeheart power")
            .describePower(
               "Forgeheart (Vow Power, 90 s cooldown): a flame burst deals 6 fire damage to nearby hostile mobs and sets them alight; you gain Fire Resistance and Strength I for 15 s and your hits ignite. With full Hephaestus Divine armor you also gain Fire Resistance whenever you are hit."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 9, "divine_equipment", "Divine Equipment")
            .require(ModItems.ELECTRUM_HELMET, 1)
            .require(ModItems.ELECTRUM_CHESTPLATE, 1)
            .require(ModItems.ELECTRUM_LEGGINGS, 1)
            .require(ModItems.ELECTRUM_BOOTS, 1)
            .require(Items.DIAMOND, 16)
            .require(Items.EMERALD, 80)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.ICHOR, 4)
            .xp(520)
            .repeatXp(60)
            .flags("divine_shard_hephaestus:unlocked")
            .onFirstComplete((player, data) -> GodProgression.giveItems(
               player, ModItems.DIVINE_SHARD_HEPHAESTUS, GodProgression.firstEver(data, G, 9) ? 9 : 1
            ))
            .onRepeat((player, data) -> GodProgression.giveItems(player, ModItems.DIVINE_SHARD_HEPHAESTUS, 1))
            .describeReward("9 Divine Shards of Hephaestus (4 armor, 5 tools); repeats give 1 more")
            .describeReward("Grants XP")
            .describePower(
               "Smithing Table: Ichor Forging Template + an iron armor piece or iron tool + Divine Shard makes Hephaestus Divine equipment. Full set: attackers catch fire. The divine pickaxe smelts what it mines."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 10, "final_ascension", "Final Ascension")
            .require(ModItems.REFINED_DIAMOND, 32)
            .require(ModItems.FINE_SILVER_INGOT, 32)
            .require(ModItems.ELECTRUM_INGOT, 32)
            .require(Items.EMERALD, 128)
            .require(ModItems.MONSTER_ESSENCE, 40)
            .require(ModItems.ICHOR, 8)
            .xp(1000)
            .repeatXp(100)
            .flags("final_ascension:granted", "power:wrath_of_the_forge")
            .onFirstComplete((player, data) -> {
               if (GodProgression.firstEver(data, G, 10)) {
                  GodProgression.giveItems(player, ModItems.NECTAR, 1);
               }
            })
            .describeReward("Wrath of the Forge power")
            .describeReward("1 Nectar (first time only): drink it for +1 permanent heart")
            .describeReward("Large XP reward")
            .describePower(
               "Wrath of the Forge (passive, 8 s cooldown): when a single hit deals you more than 8 hearts, you erupt in flame, hitting nearby hostile mobs and your attacker for the same damage."
            )
            .build()
      );
   }
}
