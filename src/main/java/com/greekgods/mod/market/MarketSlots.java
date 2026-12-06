package com.greekgods.mod.market;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public final class MarketSlots {
   private MarketSlots() {
   }

   public static class Sell extends Slot {
      public Sell(MarketInventory inventory, int x, int y) {
         super(inventory, 0, x, y);
      }

      @Override
      public void markDirty() {
         super.markDirty();
         this.inventory.markDirty();
      }
   }

   public static class Output extends Slot {
      private final MarketInventory market;

      public Output(MarketInventory inventory, int x, int y) {
         super(inventory, 1, x, y);
         this.market = inventory;
      }

      @Override
      public boolean canInsert(ItemStack stack) {
         return false;
      }

      @Override
      public void onTakeItem(PlayerEntity player, ItemStack stack) {
         this.market.consumeForOne();
         super.onTakeItem(player, stack);
      }
   }
}
