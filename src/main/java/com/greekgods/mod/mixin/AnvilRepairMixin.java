package com.greekgods.mod.mixin;

import com.greekgods.mod.equipment.RepairSystem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public class AnvilRepairMixin {
   @Shadow
   @Final
   private Property levelCost;

   @Inject(method = "updateResult", at = @At("TAIL"))
   private void greekgods$removeXpPenaltyForCustomEquipment(CallbackInfo var1) {
      AnvilScreenHandler var2 = (AnvilScreenHandler)(Object)this;
      ItemStack var3 = var2.getSlot(0).getStack();
      if (!var3.isEmpty() && RepairSystem.isUnbreakableCapableItem(var3)) {
         this.levelCost.set(0);
      }
   }
}
