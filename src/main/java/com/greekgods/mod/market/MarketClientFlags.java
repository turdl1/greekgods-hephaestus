package com.greekgods.mod.market;

/** Set by the client from synced flags, so the market screen can show Market Sense prices. */
public final class MarketClientFlags {
   private static volatile boolean marketSense;

   private MarketClientFlags() {
   }

   public static boolean marketSense() {
      return marketSense;
   }

   public static void setMarketSense(boolean value) {
      marketSense = value;
   }
}
