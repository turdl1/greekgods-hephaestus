package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.Seasons;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Crops and stems grow 1.5x slower than vanilla (a third of their random ticks are skipped). In Spring nothing is
 * skipped and a third of the ticks count twice.
 */
@Mixin({CropBlock.class, StemBlock.class})
public abstract class CropGrowthMixin {
   @Unique
   private static boolean greekgods$extraTick;

   @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
   private void greekgods$slowGrowth(BlockState state, ServerWorld world, BlockPos pos, Random random, CallbackInfo ci) {
      if (!greekgods$extraTick && Seasons.ACTIVE != Seasons.SPRING && random.nextInt(3) == 0) {
         ci.cancel();
      }
   }

   @Inject(method = "randomTick", at = @At("TAIL"))
   private void greekgods$springGrowth(BlockState state, ServerWorld world, BlockPos pos, Random random, CallbackInfo ci) {
      if (!greekgods$extraTick && Seasons.ACTIVE == Seasons.SPRING && random.nextInt(3) == 0) {
         BlockState now = world.getBlockState(pos);
         if (now.hasRandomTicks()) {
            greekgods$extraTick = true;
            try {
               now.randomTick(world, pos, random);
            } finally {
               greekgods$extraTick = false;
            }
         }
      }
   }
}
