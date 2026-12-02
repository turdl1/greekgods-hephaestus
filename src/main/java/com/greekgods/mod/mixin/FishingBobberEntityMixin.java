package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.FishingEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Angler (chain catches) and Luck of the Sea's bonus treasure, applied after a successful catch. */
@Mixin(FishingBobberEntity.class)
public abstract class FishingBobberEntityMixin {
   @Shadow
   private int hookCountdown;
   @Shadow
   private Entity hookedEntity;
   @Unique
   private boolean greekgods$catching;

   @Inject(method = "use", at = @At("HEAD"))
   private void greekgods$beforeUse(ItemStack usedItem, CallbackInfoReturnable<Integer> cir) {
      FishingBobberEntity self = (FishingBobberEntity)(Object)this;
      this.greekgods$catching = !self.getWorld().isClient && this.hookedEntity == null && this.hookCountdown > 0 && self.getPlayerOwner() != null;
   }

   @Inject(method = "use", at = @At("RETURN"))
   private void greekgods$afterUse(ItemStack usedItem, CallbackInfoReturnable<Integer> cir) {
      if (this.greekgods$catching && cir.getReturnValueI() == 1) {
         FishingEffects.onCatch((FishingBobberEntity)(Object)this, usedItem);
      }

      this.greekgods$catching = false;
   }
}
