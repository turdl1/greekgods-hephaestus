package com.greekgods.mod.mixin;

import com.greekgods.mod.registry.ModEntities;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dropped divine weapons (Bident, Divine Trident, spears, Thunderbolt) never despawn. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
   @Shadow
   private int itemAge;

   @Shadow
   public abstract ItemStack getStack();

   @Inject(method = "tick", at = @At("HEAD"))
   private void greekgods$keepDivineWeapons(CallbackInfo ci) {
      if (this.itemAge != -32768) {
         ItemStack stack = this.getStack();
         if (ModEntities.spearFor(stack) != null || stack.isOf(ModItems.THUNDERBOLT)) {
            this.itemAge = -32768; // the "never despawn" marker
         }
      }
   }
}
