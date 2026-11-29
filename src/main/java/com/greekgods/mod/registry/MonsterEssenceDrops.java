package com.greekgods.mod.registry;

import java.util.Set;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents.Modify;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.EnchantedCountIncreaseLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.util.Identifier;

public final class MonsterEssenceDrops {
   private static final Set<String> HOSTILES = Set.of(
      "blaze",
      "bogged",
      "breeze",
      "cave_spider",
      "creeper",
      "drowned",
      "elder_guardian",
      "endermite",
      "ender_dragon",
      "enderman",
      "evoker",
      "ghast",
      "guardian",
      "hoglin",
      "husk",
      "magma_cube",
      "phantom",
      "piglin_brute",
      "pillager",
      "ravager",
      "shulker",
      "silverfish",
      "skeleton",
      "slime",
      "spider",
      "stray",
      "vex",
      "vindicator",
      "warden",
      "witch",
      "wither",
      "wither_skeleton",
      "zoglin",
      "zombie",
      "zombie_villager",
      "zombified_piglin"
   );

   /** Chance per kill; each Looting level adds 0-1 extra essence when it drops. */
   public static final float DROP_CHANCE = 0.5F;

   private MonsterEssenceDrops() {
   }

   public static void init() {
      LootTableEvents.MODIFY
         .register(
            (Modify)(var0, var1, var2, var3) -> {
               Identifier var4 = var0.getValue();
               if (var4.getNamespace().equals("minecraft") && var4.getPath().startsWith("entities/")) {
                  String var5 = var4.getPath().substring("entities/".length());
                  if (HOSTILES.contains(var5)) {
                     var1.pool(
                        LootPool.builder()
                           .rolls(ConstantLootNumberProvider.create(1.0F))
                           .conditionally(RandomChanceLootCondition.builder(DROP_CHANCE))
                           .with(ItemEntry.builder(ModItems.MONSTER_ESSENCE))
                           .apply(EnchantedCountIncreaseLootFunction.builder(var3, UniformLootNumberProvider.create(0.0F, 1.0F)))
                     );
                  }
               }
            }
         );
   }
}
