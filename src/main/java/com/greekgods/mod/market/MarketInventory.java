package com.greekgods.mod.market;

import java.util.function.IntSupplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Slot 0: what the player offers; slot 1: the Emerald they would get for it. */
public class MarketInventory extends SimpleInventory {
   private final IntSupplier profession;
   private final PlayerEntity player;
   private boolean updating;

   public MarketInventory(IntSupplier profession, PlayerEntity player) {
      super(2);
      this.profession = profession;
      this.player = player;
   }

   /** Items needed for one Emerald, or 0 if this villager won't buy the offered item. */
   public int needed() {
      ItemStack offered = this.getStack(0);
      Market.Value value = Market.value(offered);
      if (value == null || value.profession() != this.profession.getAsInt()) {
         return 0;
      }

      return Market.perEmerald(value, this.player);
   }

   @Override
   public void markDirty() {
      super.markDirty();
      if (this.updating) {
         return;
      }

      this.updating = true;
      try {
         int needed = this.needed();
         ItemStack output = needed > 0 && this.getStack(0).getCount() >= needed ? new ItemStack(Items.EMERALD) : ItemStack.EMPTY;
         if (!ItemStack.areEqual(output, this.getStack(1))) {
            this.setStack(1, output);
         }
      } finally {
         this.updating = false;
      }
   }

   /** Called when the Emerald is taken: pays for it with the offered items. */
   public void consumeForOne() {
      int needed = this.needed();
      if (needed > 0) {
         this.getStack(0).decrement(needed);
      }

      this.markDirty();
   }
}
