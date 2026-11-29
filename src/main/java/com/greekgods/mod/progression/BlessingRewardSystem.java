package com.greekgods.mod.progression;

import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class BlessingRewardSystem {
   private static final Identifier VOW_HEALTH_MODIFIER_ID = Identifier.of("greekgods", "hephaestus_vow_max_health");
   private static final Identifier NECTAR_HEALTH_MODIFIER_BASE = Identifier.of("greekgods", "nectar_max_health");

   private BlessingRewardSystem() {
   }

   public static boolean attemptCompleteLevel(ServerPlayerEntity var0, HephaestusPlayerData var1, BlessingEntry var2, List<ItemStack> var3) {
      if (var2.level > var1.highestCompletedLevel + 1) {
         return false;
      }

      if (!offeringMatches(var2, var3)) {
         return false;
      }

      boolean var4 = var2.level > var1.highestCompletedLevel;
      if (var4) {
         var2.onFirstComplete.accept(var0, var1);
         var1.highestCompletedLevel = var2.level;
         var0.addExperience(var2.xpReward);
      } else {
         var2.onRepeat.accept(var0, var1);
         var0.addExperience(var2.repeatXpReward);
      }

      PlayerProgressionSync.markDirty(var0);
      return true;
   }

   private static boolean offeringMatches(BlessingEntry var0, List<ItemStack> var1) {
      HashMap<net.minecraft.item.Item, Integer> var2 = new HashMap<>(var0.offering);

      for (ItemStack var4 : var1) {
         if (!var4.isEmpty()) {
            var2.merge(var4.getItem(), -var4.getCount(), Integer::sum);
         }
      }

      for (int var6 : var2.values()) {
         if (var6 > 0) {
            return false;
         }
      }

      return true;
   }

   public static void consumeOffering(BlessingEntry var0, List<ItemStack> var1) {
      HashMap<net.minecraft.item.Item, Integer> var2 = new HashMap<>(var0.offering);

      for (int var3 = 0; var3 < var1.size() && !var2.isEmpty(); var3++) {
         ItemStack var4 = (ItemStack)var1.get(var3);
         if (!var4.isEmpty()) {
            Integer var5 = (Integer)var2.get(var4.getItem());
            if (var5 != null && var5 > 0) {
               int var6 = Math.min(var5, var4.getCount());
               var4.decrement(var6);
               int var7 = var5 - var6;
               if (var7 <= 0) {
                  var2.remove(var4.getItem());
               } else {
                  var2.put(var4.getItem(), var7);
               }
            }
         }
      }
   }

   public static void grantMaxHearts(ServerPlayerEntity var0, int var1) {
      EntityAttributeInstance var2 = var0.getAttributeInstance(EntityAttributes.MAX_HEALTH);
      if (var2 != null) {
         if (var2.getModifier(VOW_HEALTH_MODIFIER_ID) == null) {
            var2.addPersistentModifier(new EntityAttributeModifier(VOW_HEALTH_MODIFIER_ID, var1 * 2.0, Operation.ADD_VALUE));
         }
      }
   }

   public static void grantNectar(ServerPlayerEntity var0, int var1) {
      EntityAttributeInstance var2 = var0.getAttributeInstance(EntityAttributes.MAX_HEALTH);
      if (var2 != null) {
         for (int var3 = 0; var3 < var1; var3++) {
            int var4 = countExistingNectarModifiers(var2) + 1;
            Identifier var5 = Identifier.of("greekgods", "nectar_max_health_" + var4);
            if (var2.getModifier(var5) == null) {
               var2.addPersistentModifier(new EntityAttributeModifier(var5, 2.0, Operation.ADD_VALUE));
            }
         }
      }
   }

   private static int countExistingNectarModifiers(EntityAttributeInstance var0) {
      int var1 = 0;

      for (int var2 = 1; var2 <= 128; var2++) {
         if (var0.getModifier(Identifier.of("greekgods", "nectar_max_health_" + var2)) != null) {
            var1++;
         }
      }

      return var1;
   }
}
