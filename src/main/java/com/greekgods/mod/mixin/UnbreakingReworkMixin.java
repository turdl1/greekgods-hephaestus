package com.greekgods.mod.mixin;

import com.greekgods.mod.equipment.RepairSystem;
import java.util.function.Consumer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class UnbreakingReworkMixin {
   @Inject(
      method = "damage(ILnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/network/ServerPlayerEntity;Ljava/util/function/Consumer;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void greekgods$reworkUnbreakingAndPreventDestruction(int var1, ServerWorld var2, ServerPlayerEntity var3, Consumer<Item> var4, CallbackInfo var5) {
      ItemStack var6 = (ItemStack)(Object)this;
      if (RepairSystem.isUnbreakableCapableItem(var6)) {
         int var7 = Math.min(var6.getDamage() + var1, var6.getMaxDamage() - 1);
         var6.setDamage(var7);
         var5.cancel();
      }
   }
}
