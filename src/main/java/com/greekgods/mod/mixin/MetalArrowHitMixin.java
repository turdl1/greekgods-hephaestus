package com.greekgods.mod.mixin;

import com.greekgods.mod.items.MetalArrowItem;
import com.greekgods.mod.powers.HephaestusPowers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Arrows override ProjectileEntity#onEntityHit, so the hook must target PersistentProjectileEntity
 * itself; hooking the base class never fired for arrows.
 */
@Mixin(PersistentProjectileEntity.class)
public abstract class MetalArrowHitMixin {
   @Inject(method = "onEntityHit(Lnet/minecraft/util/hit/EntityHitResult;)V", at = @At("HEAD"))
   private void greekgods$applyMetalArrowEffect(EntityHitResult hit, CallbackInfo ci) {
      PersistentProjectileEntity arrow = (PersistentProjectileEntity)(Object)this;
      if (arrow.getWorld().isClient) {
         return;
      }

      ItemStack stack = arrow.getItemStack();
      if (stack.getItem() instanceof MetalArrowItem metal
         && arrow.getOwner() instanceof LivingEntity owner
         && hit.getEntity() instanceof LivingEntity target) {
         HephaestusPowers.onMetalArrowHit(metal, owner, target, arrow.getWorld());
      }
   }
}
