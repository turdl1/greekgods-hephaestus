package com.greekgods.mod.fletching;

import com.greekgods.mod.registry.ModScreenHandlers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;

public class FletchingTableScreenHandler extends ScreenHandler {
   private final CraftingInventory craftingInventory;
   private final CraftingResultInventory resultInventory = new CraftingResultInventory();
   private final PlayerEntity player;

   public FletchingTableScreenHandler(int var1, PlayerInventory var2) {
      super(ModScreenHandlers.FLETCHING_TABLE_SCREEN_HANDLER, var1);
      this.player = var2.player;
      this.craftingInventory = new CraftingInventory(this, 3, 3);
      this.addSlot(new CraftingResultSlot(var2.player, this.craftingInventory, this.resultInventory, 0, 124, 35));

      for (int var3 = 0; var3 < 3; var3++) {
         for (int var4 = 0; var4 < 3; var4++) {
            this.addSlot(new Slot(this.craftingInventory, var4 + var3 * 3, 30 + var4 * 18, 17 + var3 * 18));
         }
      }

      for (int var5 = 0; var5 < 3; var5++) {
         for (int var7 = 0; var7 < 9; var7++) {
            this.addSlot(new Slot(var2, var7 + var5 * 9 + 9, 8 + var7 * 18, 84 + var5 * 18));
         }
      }

      for (int var6 = 0; var6 < 9; var6++) {
         this.addSlot(new Slot(var2, var6, 8 + var6 * 18, 142));
      }
   }

   @Override
   public void onContentChanged(Inventory inventory) {
      if (this.player instanceof ServerPlayerEntity var2) {
         CraftingRecipeInput var4 = this.craftingInventory.createRecipeInput();
         this.resultInventory.setLastRecipe(null);
         this.player
            .getServer()
            .getRecipeManager()
            .getFirstMatch(RecipeType.CRAFTING, var4, var2.getServerWorld())
            .ifPresentOrElse(
               var3 -> this.resultInventory.setStack(0, var3.value().craft(var4, var2.getRegistryManager())),
               () -> this.resultInventory.setStack(0, ItemStack.EMPTY)
            );
      }
   }

   @Override
   public ItemStack quickMove(PlayerEntity player, int slot) {
      // Slot 0 = result, 1-9 = grid, 10-36 = main inventory, 37-45 = hotbar.
      Slot source = this.slots.get(slot);
      if (!source.hasStack()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = source.getStack();
      ItemStack original = stack.copy();
      if (slot == 0) {
         stack.getItem().onCraftByPlayer(stack, player.getWorld(), player);
         if (!this.insertItem(stack, 10, 46, true)) {
            return ItemStack.EMPTY;
         }

         source.onQuickTransfer(stack, original);
      } else if (slot < 10) {
         if (!this.insertItem(stack, 10, 46, false)) {
            return ItemStack.EMPTY;
         }
      } else if (!this.insertItem(stack, 1, 10, false)) {
         return ItemStack.EMPTY;
      }

      if (stack.isEmpty()) {
         source.setStack(ItemStack.EMPTY);
      } else {
         source.markDirty();
      }

      if (stack.getCount() == original.getCount()) {
         return ItemStack.EMPTY;
      }

      source.onTakeItem(player, stack);
      return original;
   }

   @Override
   public boolean canUse(PlayerEntity player) {
      return true;
   }

   @Override
   public void onClosed(PlayerEntity player) {
      super.onClosed(player);

      for (int var2 = 0; var2 < this.craftingInventory.size(); var2++) {
         ItemStack var3 = this.craftingInventory.getStack(var2);
         if (!var3.isEmpty() && !player.getInventory().insertStack(var3)) {
            player.dropItem(var3, false);
         }
      }
   }
}
