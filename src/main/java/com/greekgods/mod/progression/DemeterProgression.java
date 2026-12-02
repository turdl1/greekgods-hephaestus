package com.greekgods.mod.progression;

import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.demeter.ModFoods;
import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.ActivePowers;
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
            .require(Items.CARROT, 16)
            .require(Items.POTATO, 16)
            .require(Items.EMERALD, 8)
            .xp(50)
            .repeatXp(15)
            .flags(FABRIC_FLAG, GREEN_THUMB_FLAG)
            .describeReward("Unlocks Fabric crafting (4 Cotton -> 1 Fabric)")
            .describeReward("Green Thumb power (permanent)")
            .describePower(
               "Green Thumb (passive): harvesting a fully grown crop has a 25% chance to drop 1 extra crop. Fabric is used for God Armor and other divine crafts. Wild Cotton grows in plains, savannas and meadows."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 2, "bountiful_fields", "Bountiful Fields")
            .require(ModFoods.COTTON, 32)
            .require(Items.BEETROOT, 16)
            .require(Items.PUMPKIN, 8)
            .require(Items.EMERALD, 16)
            .xp(90)
            .repeatXp(20)
            .flags(BONEMEAL_FLAG)
            .describeReward("Bone Meal you use spreads to a 3x3 area")
            .describeReward("Grants XP")
            .describePower("Bountiful Fields (passive): each Bone Meal you use also fertilizes the 8 blocks around the target, at no extra cost.")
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
            .describeReward("Grants XP")
            .describePower("Husbandry (passive): animals you breed have a 30% chance to produce a second baby.")
            .build()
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
            .describeReward("Grants XP")
            .describePower("Baker's Gift (passive): every timed effect you get from eating or drinking lasts 50% longer.")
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
            .describeReward("Grants XP")
            .describePower(
               "Use Ichor on farmland to treat the 3x3 farmland around it (uses 1 Ichor). Crops on treated soil grow about 4x faster and drop 3x the normal harvest. The soil stays treated until it stops being farmland."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 6, "demeters_frost", "Demeter's Frost")
            .require(Items.SNOWBALL, 32)
            .require(Items.ICE, 16)
            .require(ModFoods.FABRIC, 16)
            .require(Items.EMERALD, 48)
            .require(ModItems.MONSTER_ESSENCE, 20)
            .xp(260)
            .repeatXp(40)
            .flags(ActivePowers.FROST_FLAG)
            .describeReward("Frost Wave ability (permanent)")
            .describeReward("Grants XP")
            .describePower("Frost Wave (inventory button or key, 45 s cooldown): " + ActivePowers.FROST_DESCRIPTION)
            .build()
      );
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
            .describeReward("2 Golden Apple Saplings + the sapling recipe")
            .describeReward("Grants XP")
            .describePower(
               "Plant a Golden Apple Sapling; it grows into a tree of Golden Apple Leaves. Ripe leaves (with fruit) drop a Golden Apple when right-clicked, then regrow. More saplings: Oak Sapling + 4 Gold Blocks + 4 Golden Apples."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 8, "demeter_vow", "Demeter's Vow")
            .require(Items.BREAD, 64)
            .require(Items.GOLDEN_CARROT, 32)
            .require(ModFoods.FABRIC, 32)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.ICHOR, 4)
            .xp(420)
            .repeatXp(50)
            .flags("demeter:vow_power")
            .describeReward("Makes Demeter's Vow available (take it with the Vows button)")
            .describeReward("While sworn: +2 max hearts and the Harvest Bloom power")
            .describePower("Harvest Bloom (Vow Power, 120 s cooldown): " + ActivePowers.powerDescription(God.DEMETER))
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 9, "demeter_divine_equipment", "Divine Equipment")
            .require(ModItems.METAL_GEAR.get(MaterialSystem.Material.SILVER).get("helmet"), 1)
            .require(ModItems.METAL_GEAR.get(MaterialSystem.Material.SILVER).get("chestplate"), 1)
            .require(ModItems.METAL_GEAR.get(MaterialSystem.Material.SILVER).get("leggings"), 1)
            .require(ModItems.METAL_GEAR.get(MaterialSystem.Material.SILVER).get("boots"), 1)
            .require(Items.DIAMOND, 16)
            .require(Items.EMERALD, 80)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.ICHOR, 4)
            .xp(520)
            .repeatXp(60)
            .flags("divine_shard_demeter:unlocked")
            .onFirstComplete((player, data) -> GodProgression.giveItems(player, ModItems.DIVINE_SHARD_DEMETER, GodProgression.firstEver(data, G, 9) ? 5 : 1))
            .onRepeat((player, data) -> GodProgression.giveItems(player, ModItems.DIVINE_SHARD_DEMETER, 1))
            .describeReward("5 Divine Shards of Demeter (4 armor, Divine Sickle); repeats give 1 more")
            .describeReward("Grants XP")
            .describePower(
               "Smithing Table: Ichor Forging Template + silver armor piece / silver hoe + Divine Shard of Demeter. Each Demeter Divine piece slows hunger by 10%. Full set (Verdant): Regeneration I while standing on grass, farmland or moss in daylight, and nearby crops grow faster. The Divine Sickle harvests and replants a 3x3 area of crops with one click."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 10, "demeter_final_ascension", "Final Ascension")
            .require(Items.GOLDEN_APPLE, 64)
            .require(ModFoods.FABRIC, 64)
            .require(Items.EMERALD, 128)
            .require(ModItems.MONSTER_ESSENCE, 40)
            .require(ModItems.ICHOR, 8)
            .xp(1000)
            .repeatXp(100)
            .flags(ETERNAL_HARVEST_FLAG)
            .onFirstComplete((player, data) -> {
               if (GodProgression.firstEver(data, G, 10)) {
                  GodProgression.giveItems(player, ModItems.NECTAR, 1);
               }
            })
            .describeReward("Eternal Harvest power")
            .describeReward("1 Nectar (first time only): drink it for +1 permanent heart")
            .describeReward("Large XP reward")
            .describePower(
               "Eternal Harvest (passive): crops within 16 blocks of you grow faster, and your hunger never drops below 3 drumsticks."
            )
            .build()
      );
   }
}
