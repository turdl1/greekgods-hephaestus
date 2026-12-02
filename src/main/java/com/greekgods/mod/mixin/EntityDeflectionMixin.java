package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.EnchantmentEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ProjectileDeflection;
import net.minecraft.entity.projectile.ProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Deflection (shield enchantment) and Athena's Aegis Stance send projectiles back toward whoever fired them. */
@Mixin(Entity.class)
public abstract class EntityDeflectionMixin {
   @Inject(method = "getProjectileDeflection", at = @At("HEAD"), cancellable = true)
   private void greekgods$deflect(ProjectileEntity projectile, CallbackInfoReturnable<ProjectileDeflection> cir) {
      if ((Object)this instanceof LivingEntity living && EnchantmentEffects.shouldReflect(living, projectile)) {
         cir.setReturnValue((p, hitEntity, random) -> EnchantmentEffects.reflect(p, living));
      }
   }
}
