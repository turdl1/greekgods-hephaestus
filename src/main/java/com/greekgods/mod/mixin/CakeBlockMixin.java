package com.greekgods.mod.mixin;

import com.greekgods.mod.registry.ModEffects;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CakeBlock;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Each slice of (vanilla) cake gives Restoration I. */
@Mixin(CakeBlock.class)
public abstract class CakeBlockMixin {
   @Inject(method = "tryEat", at = @At("RETURN"))
   private static void greekgods$restore(WorldAccess world, BlockPos pos, BlockState state, PlayerEntity player, CallbackInfoReturnable<ActionResult> cir) {
      if (!world.isClient() && state.isOf(Blocks.CAKE) && cir.getReturnValue().isAccepted()) {
         player.addStatusEffect(new StatusEffectInstance(ModEffects.RESTORATION, 1, 0));
      }
   }
}
