package com.greekgods.mod.mixin;

import com.greekgods.mod.brewing.BrewingStandHooks;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the byproduct slot (one Glass Bottle) to the brewing stand screen. */
@Mixin(BrewingStandScreenHandler.class)
public abstract class BrewingStandScreenHandlerMixin extends ScreenHandler {
   protected BrewingStandScreenHandlerMixin(@Nullable ScreenHandlerType<?> type, int syncId) {
      super(type, syncId);
   }

   @ModifyConstant(method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;)V", constant = @Constant(intValue = 5))
   private static int greekgods$clientSixSlots(int original) {
      return 6;
   }

   @ModifyConstant(
      method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;Lnet/minecraft/inventory/Inventory;Lnet/minecraft/screen/PropertyDelegate;)V",
      constant = @Constant(intValue = 5, ordinal = 0)
   )
   private int greekgods$checkSix(int original) {
      return 6;
   }

   /**
    * Shift-click: the byproduct (Aqua Fortis or a bottle) goes back to the player's inventory, and a Glass Bottle
    * shift-clicked from the inventory fills the empty byproduct slot first (vanilla would treat slot 41 as inventory).
    */
   @Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
   private void greekgods$quickMoveByproduct(net.minecraft.entity.player.PlayerEntity player, int index, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<ItemStack> cir) {
      int byproduct = 41;
      if (this.slots.size() <= byproduct || index < 0 || index >= this.slots.size()) {
         return;
      }

      Slot slot = this.slots.get(index);
      if (!slot.hasStack()) {
         return;
      }

      ItemStack stack = slot.getStack();
      ItemStack before = stack.copy();
      if (index == byproduct) {
         if (!this.insertItem(stack, 5, 41, true)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
         }
      } else if (index >= 5 && index < 41 && stack.isOf(Items.GLASS_BOTTLE) && !this.slots.get(byproduct).hasStack()) {
         this.slots.get(byproduct).setStack(stack.split(1));
      } else {
         return;
      }

      if (stack.isEmpty()) {
         slot.setStack(ItemStack.EMPTY);
      } else {
         slot.markDirty();
      }

      slot.onTakeItem(player, before);
      cir.setReturnValue(before);
   }

   @Inject(method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;Lnet/minecraft/inventory/Inventory;Lnet/minecraft/screen/PropertyDelegate;)V", at = @At("RETURN"))
   private void greekgods$byproductSlot(int syncId, PlayerInventory playerInventory, Inventory inventory, PropertyDelegate delegate, CallbackInfo ci) {
      this.addSlot(new Slot(inventory, BrewingStandHooks.BYPRODUCT_SLOT, BrewingStandHooks.BYPRODUCT_X, BrewingStandHooks.BYPRODUCT_Y) {
         @Override
         public boolean canInsert(ItemStack stack) {
            return stack.isOf(Items.GLASS_BOTTLE);
         }

         @Override
         public int getMaxItemCount() {
            return 1;
         }
      });
   }
}
