package com.greekgods.mod.mixin;

import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.powers.EnchantmentEffects;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Plunder replaces Looting and Fortune: every loot table/function that asks for Looting or Fortune gets the
 * Plunder level instead. The Divine Sickle always counts as Plunder III for this purpose.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
   @Inject(method = "getLevel", at = @At("HEAD"), cancellable = true)
   private static void greekgods$plunderAsFortune(RegistryEntry<Enchantment> enchantment, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      if (enchantment.matchesKey(Enchantments.FORTUNE) || enchantment.matchesKey(Enchantments.LOOTING)) {
         int level = Math.min(3, EnchantmentEffects.level(stack, AthenaEnchanting.PLUNDER));
         if (stack.isOf(ModItems.DIVINE_SICKLE)) {
            level = Math.max(level, 3);
         }

         cir.setReturnValue(level);
      }
   }

   @Inject(method = "getEquipmentLevel", at = @At("HEAD"), cancellable = true)
   private static void greekgods$plunderAsLooting(RegistryEntry<Enchantment> enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
      if (enchantment.matchesKey(Enchantments.LOOTING) || enchantment.matchesKey(Enchantments.FORTUNE)) {
         ItemStack stack = entity.getEquippedStack(EquipmentSlot.MAINHAND);
         int level = Math.min(3, EnchantmentEffects.level(stack, AthenaEnchanting.PLUNDER));
         if (stack.isOf(ModItems.DIVINE_SICKLE)) {
            level = Math.max(level, 3);
         }

         cir.setReturnValue(level);
      }
   }
}
