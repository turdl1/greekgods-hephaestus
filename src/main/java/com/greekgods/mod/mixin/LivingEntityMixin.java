package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.EnchantmentEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   /** Thrown spear/Loyalty bonus, Piercing chain bonus and Smite's weakening of undead attackers. */
   @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private float greekgods$outgoing(float amount, ServerWorld world, DamageSource source, float originalAmount) {
      return EnchantmentEffects.modifyIncomingRaw((LivingEntity)(Object)this, source, amount);
   }

   /** Projectile/Blast/Fire Protection rework, Bulwark, Athena armor and Wisdom of War reductions. */
   @Inject(method = "modifyAppliedDamage", at = @At("RETURN"), cancellable = true)
   private void greekgods$reductions(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
      cir.setReturnValue(EnchantmentEffects.modifyApplied((LivingEntity)(Object)this, source, cir.getReturnValueF()));
   }
}
