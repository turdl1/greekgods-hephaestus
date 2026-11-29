package com.greekgods.mod.forge;

import com.greekgods.mod.registry.ModScreenHandlers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class AlloyForgeScreenHandler extends ScreenHandler {
   private final Inventory inventory;
   public final PropertyDelegate propertyDelegate;

   public AlloyForgeScreenHandler(int var1, PlayerInventory var2, Inventory var3, PropertyDelegate var4) {
      super(ModScreenHandlers.ALLOY_FORGE_SCREEN_HANDLER, var1);
      this.inventory = var3;
      this.propertyDelegate = var4;
      this.addProperties(var4);

      for (int var5 = 0; var5 < 3; var5++) {
         for (int var6 = 0; var6 < 3; var6++) {
            this.addSlot(new Slot(var3, var5 * 3 + var6, 20 + var6 * 18, 24 + var5 * 18));
         }
      }

      this.addSlot(new Slot(var3, 9, 92, 24) {
         @Override
         public boolean canInsert(ItemStack stack) {
            return this.inventory.isValid(9, stack);
         }
      });
      this.addSlot(new Slot(var3, 10, 92, 60) {
         @Override
         public boolean canInsert(ItemStack stack) {
            return this.inventory.isValid(10, stack);
         }
      });
      this.addSlot(new Slot(var3, 11, 146, 42) {
         @Override
         public boolean canInsert(ItemStack stack) {
            return false;
         }
      });

      for (int var7 = 0; var7 < 3; var7++) {
         for (int var9 = 0; var9 < 9; var9++) {
            this.addSlot(new Slot(var2, var9 + var7 * 9 + 9, 8 + var9 * 18, 102 + var7 * 18));
         }
      }

      for (int var8 = 0; var8 < 9; var8++) {
         this.addSlot(new Slot(var2, var8, 8 + var8 * 18, 160));
      }
   }

   public int getProcessingProgress() {
      int var1 = this.propertyDelegate.get(1);
      return var1 == 0 ? 0 : this.propertyDelegate.get(0) * 100 / var1;
   }

   public int getFuelProgress() {
      int var1 = this.propertyDelegate.get(3);
      return var1 == 0 ? 0 : this.propertyDelegate.get(2) * 100 / var1;
   }

   @Override
   public ItemStack quickMove(PlayerEntity player, int slot) {
      Slot var3 = this.slots.get(slot);
      if (var3 != null && var3.hasStack()) {
         ItemStack var4 = var3.getStack();
         ItemStack var5 = var4.copy();
         byte var6 = 12;
         if (slot < var6) {
            if (!this.insertItem(var4, var6, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.insertItem(var4, 0, var6, false)) {
            return ItemStack.EMPTY;
         }

         if (var4.isEmpty()) {
            var3.setStack(ItemStack.EMPTY);
         } else {
            var3.markDirty();
         }

         return var5;
      } else {
         return ItemStack.EMPTY;
      }
   }

   @Override
   public boolean canUse(PlayerEntity player) {
      return this.inventory.canPlayerUse(player);
   }
}
