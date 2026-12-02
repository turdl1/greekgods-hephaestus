package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.BowDraw;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Remembers how long the bow was drawn so Power / Perfect Shot can scale the arrows it creates. */
@Mixin(BowItem.class)
public abstract class BowItemMixin {
   @Inject(method = "onStoppedUsing", at = @At("HEAD"))
   private void greekgods$recordDraw(ItemStack stack, World world, LivingEntity user, int remainingUseTicks, CallbackInfoReturnable<Boolean> cir) {
      BowDraw.TICKS.set(((BowItem)(Object)this).getMaxUseTime(stack, user) - remainingUseTicks);
   }

   @Inject(method = "onStoppedUsing", at = @At("RETURN"))
   private void greekgods$clearDraw(ItemStack stack, World world, LivingEntity user, int remainingUseTicks, CallbackInfoReturnable<Boolean> cir) {
      BowDraw.TICKS.remove();
   }
}
