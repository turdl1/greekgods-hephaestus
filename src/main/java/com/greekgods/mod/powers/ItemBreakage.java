package com.greekgods.mod.powers;

import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.equipment.RepairSystem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.random.Random;

/**
 * Unbreaking rework: items with Unbreaking (and all of the mod's metal gear) are never destroyed. At zero durability
 * they stay in the inventory as "Broken" and do nothing until repaired. Each durability loss has a chance to restore
 * durability instead (about 8% per Unbreaking level, 25% at III).
 */
public final class ItemBreakage {
   private ItemBreakage() {
   }

   public static boolean isIndestructible(ItemStack stack) {
      return RepairSystem.isUnbreakableCapableItem(stack) || EnchantmentEffects.level(stack, AthenaEnchanting.UNBREAKING) > 0;
   }

   public static boolean isBroken(ItemStack stack) {
      return stack != null && !stack.isEmpty() && stack.isDamageable() && stack.getDamage() >= stack.getMaxDamage() && isIndestructible(stack);
   }

   /** Returns true when this method handled the durability change (the vanilla path must then be skipped). */
   public static boolean damage(ItemStack stack, int amount, Random random) {
      if (amount <= 0 || !stack.isDamageable() || !isIndestructible(stack)) {
         return false;
      }

      int unbreaking = EnchantmentEffects.level(stack, AthenaEnchanting.UNBREAKING);
      if (unbreaking > 0 && random.nextFloat() < 0.25F * Math.min(3, unbreaking) / 3.0F) {
         stack.setDamage(Math.max(0, stack.getDamage() - amount));
         return true;
      }

      stack.setDamage(Math.min(stack.getMaxDamage(), stack.getDamage() + amount));
      return true;
   }
}
