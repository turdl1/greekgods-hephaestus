package com.greekgods.mod.mixin;

import com.greekgods.mod.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A divine spear thrown into the void goes back to whoever threw it instead of being lost. */
@Mixin(Entity.class)
public abstract class EntityVoidMixin {
   @Inject(method = "tickInVoid", at = @At("HEAD"))
   private void greekgods$returnSpear(CallbackInfo ci) {
      if ((Object)this instanceof TridentEntity spear && !spear.getWorld().isClient && ModEntities.spearFor(spear.getItemStack()) != null
         && spear.getOwner() instanceof PlayerEntity owner && owner.isAlive()) {
         ItemStack stack = spear.getItemStack().copy();
         if (!stack.isEmpty() && !owner.getInventory().insertStack(stack)) {
            owner.dropItem(stack, false);
         }
      }
   }
}
