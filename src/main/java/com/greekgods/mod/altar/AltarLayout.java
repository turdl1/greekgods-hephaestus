package com.greekgods.mod.altar;

import com.greekgods.mod.god.God;
import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.GodProgression;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;

public final class AltarLayout {
   public static final int SLOT_COUNT = 12;

   private AltarLayout() {
   }

   public static List<AltarLayout.SlotSpec> specsFor(God god, int level) {
      BlessingEntry entry = GodProgression.byLevel(god, level);
      if (entry == null) {
         return List.of();
      }

      List<AltarLayout.SlotSpec> specs = new ArrayList<>();
      for (Map.Entry<Item, Integer> required : entry.offering.entrySet()) {
         int remaining = required.getValue();
         int stackSize = Math.max(1, required.getKey().getMaxCount());
         while (remaining > 0) {
            int count = Math.min(stackSize, remaining);
            specs.add(new AltarLayout.SlotSpec(required.getKey(), count));
            remaining -= count;
         }
      }

      if (specs.size() > SLOT_COUNT) {
         throw new IllegalStateException(god.displayName + " level " + level + " needs " + specs.size() + " slots; maximum is " + SLOT_COUNT);
      }

      return List.copyOf(specs);
   }

   /** Fails fast at startup if any level's offering does not fit in the altar. */
   public static void validate() {
      for (God god : God.values()) {
         for (int level = 1; level <= GodProgression.MAX_LEVEL; level++) {
            specsFor(god, level);
         }
      }
   }

   public record SlotSpec(Item item, int count) {
   }
}
