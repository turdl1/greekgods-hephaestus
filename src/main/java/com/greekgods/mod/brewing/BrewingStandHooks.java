package com.greekgods.mod.brewing;

import java.util.UUID;

/** Implemented on BrewingStandBlockEntity by mixin: who brews here, and the brew timer. */
public interface BrewingStandHooks {
   int BYPRODUCT_SLOT = 5;
   int BYPRODUCT_X = 141;
   int BYPRODUCT_Y = 51;

   UUID greekgods$brewer();

   void greekgods$setBrewer(UUID brewer);

   int greekgods$brewTime();

   void greekgods$setBrewTime(int ticks);
}
