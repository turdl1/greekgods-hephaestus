package com.greekgods.mod.progression;

import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.demeter.ModFoods;
import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class DemeterProgression {
   private static final God G = God.DEMETER;
   public static final String FABRIC_FLAG = "demeter:fabric";
   public static final String GREEN_THUMB_FLAG = "demeter:green_thumb";
   public static final String BONEMEAL_FLAG = "demeter:bountiful_fields";
   public static final String TWINS_FLAG = "demeter:husbandry";
   public static final String BAKER_FLAG = "demeter:bakers_gift";
   public static final String ICHOR_SOIL_FLAG = "demeter:ichor_agriculture";
   public static final String ORCHARD_FLAG = "demeter:golden_orchard";
   public static final String ETERNAL_HARVEST_FLAG = "demeter:eternal_harvest";

   private DemeterProgression() {
   }

   static void register() {
      GodProgression.add(
         BlessingEntry.builder(G, 1, "first_harvest", "First Harvest")
            .require(Items.WHEAT, 32)
            .require(ModFoods.COTTON, 16)
            .require(Items.EMERALD, 8)
            .xp(50)
            .repeatXp(15)
            .flags(FABRIC_FLAG, GREEN_THUMB_FLAG)
            .describeReward("Unlocks Fabric crafting (4 Cotton -> 1 Fabric)")
            .describeReward("Green Thumb power (permanent)")
            .describePower(
               "Green Thumb (passive): grown crops you harvest have a 25% chance to drop 1 extra crop. Wild Cotton grows in plains, savannas and meadows."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 2, "bountiful_fields", "Bountiful Fields")
            .require(Items.WHEAT, 48)
            .require(ModFoods.COTTON, 32)
            .require(Items.EMERALD, 16)
            .xp(90)
            .repeatXp(20)
            .flags(BONEMEAL_FLAG)
            .describeReward("Bone Meal you use spreads to a 3x3 area")
            .describePower("Bountiful Fields (passive): Bone Meal you use also fertilizes the 8 blocks around the target.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 3, "husbandry", "Husbandry")
            .require(Items.LEATHER, 16)
            .require(Items.EGG, 16)
            .require(Items.WHITE_WOOL, 16)
            .require(Items.EMERALD, 16)
            .require(ModItems.MONSTER_ESSENCE, 8)
            .xp(140)
            .repeatXp(25)
            .flags(TWINS_FLAG)
            .describeReward("Animals you breed may have twins")
            .describePower("Husbandry (passive): animals you breed have a 30% chance to produce a second baby.")
            .repeatGift(Items.BREAD, 8, "Bread").repeatGift(Items.BONE_MEAL, 16, "Bone Meal").build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 4, "bakers_gift", "Baker's Gift")
            .require(ModFoods.FLOUR, 32)
            .require(Items.SUGAR, 16)
            .require(Items.BREAD, 8)
            .require(Items.PUMPKIN_PIE, 8)
            .require(Items.EMERALD, 24)
            .xp(160)
            .repeatXp(30)
            .flags(BAKER_FLAG)
            .describeReward("Food effects last 50% longer for you")
            .describePower("Baker's Gift (passive): effects from food and drink last 50% longer.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 5, "ichor_agriculture", "Ichor Agriculture")
            .require(Items.WHEAT, 64)
            .require(ModFoods.FABRIC, 32)
            .require(ModItems.ICHOR, 4)
            .require(Items.EMERALD, 32)
            .require(ModItems.MONSTER_ESSENCE, 16)
            .xp(200)
            .repeatXp(35)
            .flags(ICHOR_SOIL_FLAG)
            .describeReward("Unlocks Ichor Agriculture")
            .describePower(
               "Use Ichor on farmland to turn the 3x3 around it into Ichor Farmland. Crops on it grow much faster and drop 3x the harvest. If it is trampled or dries out it becomes Ichor-Infused Soil; till it with a hoe to make Ichor Farmland again."
            )
            .build()
      );
      GodProgression.add(BlessingEntry.builder(G, 6, "harvest_blessing", "Harvest Blessing")
         .require(Items.BREAD, 32).require(Items.HAY_BLOCK, 16).require(ModFoods.FABRIC, 16).require(Items.EMERALD, 48).require(ModItems.MONSTER_ESSENCE, 20)
         .standardXp().power(Powers.HARVEST_BLESSING).repeatGift(Items.GOLDEN_CARROT, 8, "Golden Carrots").build());
      GodProgression.add(
         BlessingEntry.builder(G, 7, "golden_orchard", "Golden Orchard")
            .require(Items.GOLDEN_APPLE, 16)
            .require(Items.GOLD_BLOCK, 8)
            .require(ModFoods.FABRIC, 32)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .xp(320)
            .repeatXp(45)
            .flags(ORCHARD_FLAG)
            .onFirstComplete((player, data) -> GodProgression.giveItems(player, DemeterBlocks.GOLDEN_APPLE_SAPLING_ITEM, 2))
            .describeReward("2 Golden Apple Saplings")
            .describePower(
               "Golden Apple Saplings can only be planted on Ichor-Infused Soil (break or trample Ichor Farmland to get it). They grow into trees whose leaves drop Golden Apples as rarely as oak leaves drop apples; slowly ripening leaves can also be picked by hand. More saplings: Oak Sapling + 4 Gold Blocks + 4 Golden Apples."
            )
            .repeatGift(Items.GOLDEN_APPLE, 1, "Golden Apple").build()
      );
      GodProgression.add(BlessingEntry.builder(G, 8, "demeter_vow", "Demeter's Vow")
         .require(Items.SNOWBALL, 32).require(Items.PACKED_ICE, 16).require(ModFoods.FABRIC, 32).require(Items.EMERALD, 64).require(ModItems.MONSTER_ESSENCE, 24).require(ModItems.ICHOR, 4)
         .standardXp().power(Powers.FROST_WAVE).build());
      GodProgression.add(BlessingEntry.builder(G, 9, "demeter_divine_equipment", "Divine Equipment")
         .require(Items.GOLDEN_APPLE, 8).require(Items.GOLDEN_CARROT, 32).require(Items.CAKE, 2).require(Items.DIAMOND, 16).require(Items.EMERALD, 80).require(ModItems.MONSTER_ESSENCE, 24).require(ModItems.ICHOR, 4)
         .standardXp()
         .divineShards(ModItems.DIVINE_SHARD_DEMETER, 5,
            "Smithing Table: Ichor Forging Template + silver armor piece / silver hoe + Divine Shard of Demeter. Each piece slows hunger by 10%. Full set (Verdant): whoever hits you is snared by roots (heavy Slowness for 3 s); Regeneration while standing on grass, farmland or moss in daylight, and nearby crops grow faster. The Divine Sickle harvests and replants a 3x3 area of crops.")
         .build());
      GodProgression.add(BlessingEntry.builder(G, 10, "demeter_final_ascension", "Final Ascension")
         .require(Items.GOLDEN_APPLE, 32).require(ModFoods.FABRIC, 64).require(Items.EMERALD, 128).require(ModItems.MONSTER_ESSENCE, 40).require(ModItems.ICHOR, 8)
         .standardXp().power(Powers.CYCLE_OF_SEASONS).nectar().build());
   }
}
