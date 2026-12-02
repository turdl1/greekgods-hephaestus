package com.greekgods.mod.mixin.client;

import com.greekgods.mod.client.ClientGodData;
import com.greekgods.mod.powers.AthenaPowers;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Athena's Owl's Sight: while sneaking, hostile mobs within 16 blocks are outlined for this player only. */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
   @Shadow
   public ClientPlayerEntity player;

   @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
   private void greekgods$owlSight(Entity entity, CallbackInfoReturnable<Boolean> cir) {
      ClientPlayerEntity self = this.player;
      if (self != null
         && entity instanceof Monster
         && self.isSneaking()
         && ClientGodData.hasFlag(AthenaPowers.OWL_SIGHT_FLAG)
         && entity.squaredDistanceTo(self) <= 256.0) {
         cir.setReturnValue(true);
      }
   }
}
