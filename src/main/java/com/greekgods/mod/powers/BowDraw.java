package com.greekgods.mod.powers;

/** Draw time of the bow shot currently being fired (set around BowItem.onStoppedUsing). */
public final class BowDraw {
   public static final ThreadLocal<Integer> TICKS = new ThreadLocal<>();

   private BowDraw() {
   }
}
