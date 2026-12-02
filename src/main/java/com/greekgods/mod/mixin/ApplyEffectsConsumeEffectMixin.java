package com.greekgods.mod.mixin;

import com.greekgods.mod.progression.DemeterProgression;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Demeter's Baker's Gift: timed effects from food and drink last 50% longer. */
@Mixin(ApplyEffectsConsumeEffect.class)
public abstract class ApplyEffectsConsumeEffectMixin {
   @Unique
   private static final ThreadLocal<Boolean> BAKER = ThreadLocal.withInitial(() -> false);

   @Inject(method = "onConsume", at = @At("HEAD"))
   private void greekgods$checkBaker(World world, ItemStack stack, LivingEntity user, CallbackInfoReturnable<Boolean> cir) {
      BAKER.set(user instanceof ServerPlayerEntity player && PlayerProgressionSync.get(player).hasFlag(DemeterProgression.BAKER_FLAG));
   }

   @ModifyArg(
      method = "onConsume",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;)Z")
   )
   private StatusEffectInstance greekgods$longer(StatusEffectInstance effect) {
      if (BAKER.get() && effect.getDuration() > 1 && !effect.isInfinite()) {
         return new StatusEffectInstance(
            effect.getEffectType(), effect.getDuration() * 3 / 2, effect.getAmplifier(), effect.isAmbient(), effect.shouldShowParticles(), effect.shouldShowIcon()
         );
      }

      return effect;
   }
}
