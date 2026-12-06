package com.greekgods.mod.mixin;

import com.greekgods.mod.progression.HadesProgression;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PiglinBrain;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hades' Gold Tribute: piglins treat the player as if they wore gold. */
@Mixin(PiglinBrain.class)
public abstract class PiglinBrainMixin {
   @Inject(method = "isWearingPiglinSafeArmor", at = @At("HEAD"), cancellable = true)
   private static void greekgods$goldTribute(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
      if (entity instanceof ServerPlayerEntity player && PlayerProgressionSync.get(player).hasFlag(HadesProgression.GOLD_TRIBUTE_FLAG)) {
         cir.setReturnValue(true);
      }
   }
}
