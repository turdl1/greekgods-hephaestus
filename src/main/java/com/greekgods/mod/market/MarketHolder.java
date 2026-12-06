package com.greekgods.mod.market;

import net.minecraft.inventory.Inventory;

/** Implemented on MerchantScreenHandler by mixin. */
public interface MarketHolder {
   int SELL_SLOT_X = 12;
   int OUTPUT_SLOT_X = 70;
   int SLOT_Y = 186;
   int BUY_BUTTON = 1000;

   Inventory greekgods$market();

   /** Market profession index (see {@link Market#PROFESSIONS}), 0 when this trader has no market. */
   int greekgods$profession();

   /** Index of the first market slot in the handler. */
   int greekgods$firstMarketSlot();
}
