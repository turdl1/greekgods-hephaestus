package com.greekgods.mod.mixin.client;

import com.greekgods.mod.client.ClientGodData;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Poseidon's Night Diver: clear sight underwater straight away, without any status effect. */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
   @Inject(method = "getUnderwaterVisibility", at = @At("RETURN"), cancellable = true)
   private void greekgods$nightDiver(CallbackInfoReturnable<Float> cir) {
      if (((ClientPlayerEntity)(Object)this).isSubmergedIn(net.minecraft.registry.tag.FluidTags.WATER) && ClientGodData.hasFlag("poseidon:night_diver")) {
         cir.setReturnValue(1.0F);
      }
   }
}
