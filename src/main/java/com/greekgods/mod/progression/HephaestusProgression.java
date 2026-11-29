package com.greekgods.mod.progression;

import com.greekgods.mod.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;

public final class HephaestusProgression {
   public static final List<BlessingEntry> LEVELS = new ArrayList<>();

   private HephaestusProgression() {
   }

   public static void init() {
      LEVELS.clear();
      LEVELS.add(
         BlessingEntry.builder(1, "alloy_forge", "Alloy Forge")
            .require(ModItems.COPPER_INGOT_REF(), 8)
            .require(ModItems.ZINC_INGOT, 4)
            .require(Items.BREAD, 4)
            .xp(50)
            .repeatXp(15)
            .onFirstComplete((var0, var1) -> var1.setFlag("alloy_forge:unlocked"))
            .describeReward("Unlocks use of the Alloy Forge")
            .describeReward("Grants XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(2, "blast_furnace", "Blast Furnace")
            .require(ModItems.BRONZE_INGOT, 32)
            .require(Items.EMERALD, 12)
            .require(ModItems.MONSTER_ESSENCE, 12)
            .require(Items.BREAD, 8)
            .xp(90)
            .repeatXp(20)
            .onFirstComplete((var0, var1) -> var1.setFlag("blast_furnace:unlocked"))
            .describeReward("Unlocks use of the Blast Furnace (needed to smelt Iron and Silver)")
            .describeReward("Grants XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(3, "steel", "Steel")
            .require(Items.IRON_INGOT, 32)
            .require(ModItems.BRONZE_INGOT, 32)
            .require(Items.EMERALD, 32)
            .require(ModItems.MONSTER_ESSENCE, 16)
            .xp(140)
            .repeatXp(25)
            .onFirstComplete((var0, var1) -> {
               var1.setFlag("steel:unlocked");
               var1.setFlag("steel:faster_smelting_unlocked");
            })
            .onRepeat((var0, var1) -> {
               giveItems(var0, Items.BREAD, 8);
               giveItems(var0, ModItems.CRYSTALLIZED_HONEY, 1);
            })
            .describeReward("Unlocks Steel + faster smelting")
            .describeReward("Reward: 8 Bread, 1 Crystallized Honey, XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(4, "metal_arrows", "Metal Arrows")
            .require(ModItems.STEEL_INGOT, 24)
            .require(Items.EMERALD, 16)
            .require(ModItems.MONSTER_ESSENCE, 8)
            .xp(160)
            .repeatXp(30)
            .onFirstComplete((var0, var1) -> {
               var1.setFlag("metal_arrows:unlocked");
               var1.setFlag("fletching_table:unlocked");
            })
            .describeReward("Unlocks Metal Arrows + Fletching Table crafting")
            .describeReward("Grants XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(5, "advanced_refinement", "Advanced Refinement")
            .require(Items.EMERALD, 50)
            .require(Items.DIAMOND, 16)
            .require(ModItems.SILVER_INGOT, 16)
            .require(ModItems.AQUA_FORTIS, 8)
            .xp(200)
            .repeatXp(35)
            .onFirstComplete((var0, var1) -> {
               var1.setFlag("refined_diamond:unlocked");
               var1.setFlag("fine_silver:unlocked");
               var1.setFlag("diamond_refinement:unlocked");
               var1.setFlag("silver_refinement:unlocked");
            })
            .describeReward("Unlocks Refined Diamond + Fine Silver refinement")
            .describeReward("Grants XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(6, "fire_transfer", "Fire Transfer")
            .require(ModItems.STEEL_INGOT, 64)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .xp(260)
            .repeatXp(40)
            .onFirstComplete((var0, var1) -> var1.setFlag("power:fire_transfer"))
            .onRepeat((var0, var1) -> giveItems(var0, ModItems.CRYSTALLIZED_HONEY, 2))
            .describeReward("Unlocks the Fire Transfer divine power (permanent)")
            .describeReward("Reward: 2 Crystallized Honey, XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(7, "ichor_forging", "Ichor Forging")
            .require(Items.DIAMOND, 8)
            .require(ModItems.silverHelmetItemRef(), 1)
            .require(ModItems.STEEL_INGOT, 16)
            .require(Items.IRON_INGOT, 16)
            .require(ModItems.BRONZE_INGOT, 16)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .xp(320)
            .repeatXp(45)
            .onFirstComplete((var0, var1) -> var1.setFlag("ichor_forging:unlocked"))
            .onRepeat((var0, var1) -> giveItems(var0, ModItems.CRYSTALLIZED_HONEY, 2))
            .describeReward("Unlocks Ichor Forging at the Smithing Table")
            .describeReward("Reward: 2 Crystallized Honey, XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(8, "hephaestus_vow", "Hephaestus Vow")
            .require(ModItems.ELECTRUM_INGOT, 32)
            .require(ModItems.REFINED_DIAMOND, 16)
            .require(ModItems.STEEL_INGOT, 32)
            .require(ModItems.FINE_SILVER_INGOT, 16)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.CRYSTALLIZED_HONEY, 2)
            .require(ModItems.ICHOR, 4)
            .xp(420)
            .repeatXp(50)
            .onFirstComplete((var0, var1) -> {
               var1.hasHephaestusVow = true;
               var1.setFlag("power:forgeheart");
               if (!var1.vowMaxHeartsGranted) {
                  var1.vowMaxHeartsGranted = true;
                  BlessingRewardSystem.grantMaxHearts(var0, 2);
               }
            })
            .describeReward("Grants the Hephaestus Vow + Forgeheart power")
            .describeReward("+2 maximum hearts (one-time)")
            .describeReward("Grants XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(9, "divine_equipment", "Divine Equipment")
            .require(ModItems.electrumHelmetItemRef(), 1)
            .require(ModItems.electrumChestplateItemRef(), 1)
            .require(ModItems.electrumLeggingsItemRef(), 1)
            .require(ModItems.electrumBootsItemRef(), 1)
            .require(Items.DIAMOND, 16)
            .require(Items.EMERALD, 80)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.CRYSTALLIZED_HONEY, 2)
            .require(ModItems.ICHOR, 4)
            .xp(520)
            .repeatXp(60)
            .onFirstComplete((var0, var1) -> {
               var1.setFlag("divine_shard_hephaestus:unlocked");
               var1.divineShardsHephaestus += 9;
               giveItems(var0, ModItems.DIVINE_SHARD_HEPHAESTUS, 9);
            })
            .onRepeat((var0, var1) -> giveItems(var0, ModItems.DIVINE_SHARD_HEPHAESTUS, 1))
            .describeReward("Unlocks the Divine Shard of Hephaestus")
            .describeReward("Grants 9 Divine Shards (4 armor, 5 tools); repeats grant 1 more")
            .describeReward("Grants XP")
            .build()
      );
      LEVELS.add(
         BlessingEntry.builder(10, "final_ascension", "Final Ascension")
            .require(ModItems.REFINED_DIAMOND, 32)
            .require(ModItems.FINE_SILVER_INGOT, 32)
            .require(ModItems.ELECTRUM_INGOT, 32)
            .require(Items.EMERALD, 128)
            .require(ModItems.MONSTER_ESSENCE, 40)
            .require(ModItems.ICHOR, 8)
            .xp(1000)
            .repeatXp(100)
            .onFirstComplete((var0, var1) -> {
               var1.setFlag("final_ascension:granted");
               var1.setFlag("power:wrath_of_the_forge");
               var1.nectar++;
               BlessingRewardSystem.grantNectar(var0, 1);
            })
            .describeReward("Final Ascension (one-time)")
            .describeReward("Grants 1 Nectar (+1 max heart, permanent)")
            .describeReward("Grants Wrath of the Forge divine power")
            .describeReward("Large XP reward")
            .build()
      );
   }

   public static BlessingEntry byLevel(int var0) {
      for (BlessingEntry var2 : LEVELS) {
         if (var2.level == var0) {
            return var2;
         }
      }

      return null;
   }

   private static void giveItems(ServerPlayerEntity var0, Item var1, int var2) {
      ItemStack var3 = new ItemStack(var1, var2);
      if (!var0.getInventory().insertStack(var3)) {
         var0.dropItem(var3, false);
      }
   }
}
