package com.greekgods.mod.util;

import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.demeter.ModFoods;
import com.greekgods.mod.progression.DemeterProgression;
import com.greekgods.mod.registry.ModItems;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/** Crafting outputs that need a god level first. */
public final class RecipeGates {
   private static final Map<Item, String> GATES = new LinkedHashMap<>();
   private static final Map<Item, String> REASONS = new LinkedHashMap<>();

   private RecipeGates() {
   }

   private static void gate(Item item, String flag, String reason) {
      GATES.put(item, flag);
      REASONS.put(item, reason);
   }

   private static void ensure() {
      if (GATES.isEmpty()) {
         gate(ModFoods.FABRIC, DemeterProgression.FABRIC_FLAG, "Demeter Level 1");
         gate(ModItems.AEGIS, "athena:aegis_recipe", "Athena Level 4");
         gate(ModItems.ATHENA_SPEAR, "athena:spear_recipe", "Athena Level 5");
         gate(DemeterBlocks.GOLDEN_APPLE_SAPLING_ITEM, DemeterProgression.ORCHARD_FLAG, "Demeter Level 7");
      }
   }

   public static boolean allowed(PlayerEntity player, ItemStack result) {
      if (result.isEmpty() || !(player instanceof ServerPlayerEntity serverPlayer) || serverPlayer.getAbilities().creativeMode) {
         return true;
      }

      ensure();
      String flag = GATES.get(result.getItem());
      return flag == null || PlayerProgressionSync.get(serverPlayer).hasFlag(flag);
   }

   /** "Requires Athena Level 4" etc., or null when the item is not gated. */
   public static String requirement(Item item) {
      ensure();
      return REASONS.get(item);
   }
}
