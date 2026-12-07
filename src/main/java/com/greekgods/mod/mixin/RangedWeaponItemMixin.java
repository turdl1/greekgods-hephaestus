package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.BowDraw;
import com.greekgods.mod.powers.EnchantmentEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RangedWeaponItem.class)
public abstract class RangedWeaponItemMixin {
   /** Split Shot: only the middle arrow can be picked up. Afterburn: arrows leave the bow burning. */
   @Inject(method = "createArrowEntity", at = @At("RETURN"))
   private void greekgods$splitShotAndAfterburn(
      World world, LivingEntity shooter, ItemStack weapon, ItemStack projectile, boolean critical, CallbackInfoReturnable<ProjectileEntity> cir
   ) {
      if (cir.getReturnValue() instanceof PersistentProjectileEntity arrow) {
         if (projectile.contains(net.minecraft.component.DataComponentTypes.INTANGIBLE_PROJECTILE)) {
            arrow.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
         }

         if (EnchantmentEffects.level(weapon, com.greekgods.mod.enchant.AthenaEnchanting.AFTERBURN) > 0) {
            arrow.setOnFireFor(100.0F);
         }

         com.greekgods.mod.brewing.Poisons.onShoot(shooter, weapon, arrow);
      }
   }

   @Inject(method = "createArrowEntity", at = @At("RETURN"))
   private void greekgods$perfectShot(
      World world, LivingEntity shooter, ItemStack weapon, ItemStack projectile, boolean critical, CallbackInfoReturnable<ProjectileEntity> cir
   ) {
      Integer draw = BowDraw.TICKS.get();
      // Perfect Shot is for bows only: a crossbow has no release to time.
      if (draw != null && weapon.getItem() instanceof net.minecraft.item.BowItem && cir.getReturnValue() instanceof PersistentProjectileEntity arrow) {
         boolean[] perfect = new boolean[1];
         float multiplier = EnchantmentEffects.bowDamageMultiplier(weapon, draw, perfect);
         if (multiplier != 1.0F) {
            arrow.setDamage(arrow.getDamage() * multiplier);
         }

         if (perfect[0]) {
            arrow.setCritical(true);
            if (shooter instanceof ServerPlayerEntity player) {
               player.playSoundToPlayer(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.8F, 1.8F);
            }
         }
      }
   }
}
