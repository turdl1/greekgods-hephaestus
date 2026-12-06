package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.Seasons;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cycle of Seasons: in Winter it snows wherever it would otherwise rain (water is left unfrozen), and every season
 * gives grass and leaves a very slight tint (Autumn and Winter share one).
 */
@Mixin(Biome.class)
public abstract class BiomeMixin {
   @Unique
   private static final ThreadLocal<Boolean> ICE_CHECK = ThreadLocal.withInitial(() -> false);

   @Shadow
   public abstract boolean hasPrecipitation();

   @Inject(method = "doesNotSnow", at = @At("RETURN"), cancellable = true)
   private void greekgods$winterSnow(BlockPos pos, int seaLevel, CallbackInfoReturnable<Boolean> cir) {
      if (cir.getReturnValueZ() && Seasons.ACTIVE == Seasons.WINTER && !ICE_CHECK.get() && this.hasPrecipitation()) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "canSetIce(Lnet/minecraft/world/WorldView;Lnet/minecraft/util/math/BlockPos;Z)Z", at = @At("HEAD"))
   private void greekgods$iceStart(WorldView world, BlockPos pos, boolean doWaterCheck, CallbackInfoReturnable<Boolean> cir) {
      ICE_CHECK.set(true);
   }

   @Inject(method = "canSetIce(Lnet/minecraft/world/WorldView;Lnet/minecraft/util/math/BlockPos;Z)Z", at = @At("RETURN"))
   private void greekgods$iceEnd(WorldView world, BlockPos pos, boolean doWaterCheck, CallbackInfoReturnable<Boolean> cir) {
      ICE_CHECK.set(false);
   }

   @Inject(method = "getGrassColorAt", at = @At("RETURN"), cancellable = true)
   private void greekgods$grassTint(double x, double z, CallbackInfoReturnable<Integer> cir) {
      int season = Seasons.ACTIVE;
      if (season != Seasons.NONE) {
         cir.setReturnValue(greekgods$tint(cir.getReturnValueI(), season));
      }
   }

   @Inject(method = "getFoliageColor", at = @At("RETURN"), cancellable = true)
   private void greekgods$foliageTint(CallbackInfoReturnable<Integer> cir) {
      int season = Seasons.ACTIVE;
      if (season != Seasons.NONE) {
         cir.setReturnValue(greekgods$tint(cir.getReturnValueI(), season));
      }
   }

   @Unique
   private static int greekgods$tint(int color, int season) {
      int target;
      float amount;
      switch (season) {
         case Seasons.SPRING -> {
            target = 0x6ED047;
            amount = 0.12F;
         }
         case Seasons.SUMMER -> {
            target = 0xB8C040;
            amount = 0.10F;
         }
         default -> {
            target = 0xC08A3E;
            amount = 0.18F;
         }
      }

      int r = Math.round(((color >> 16) & 0xFF) * (1.0F - amount) + ((target >> 16) & 0xFF) * amount);
      int g = Math.round(((color >> 8) & 0xFF) * (1.0F - amount) + ((target >> 8) & 0xFF) * amount);
      int b = Math.round((color & 0xFF) * (1.0F - amount) + (target & 0xFF) * amount);
      return color & 0xFF000000 | r << 16 | g << 8 | b;
   }
}
