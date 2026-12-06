package com.greekgods.mod.altar;

import com.greekgods.mod.god.God;
import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.GodProgression;
import com.greekgods.mod.progression.Requirement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Splits a level's offering into altar slots of at most one stack each. */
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
      for (Requirement requirement : entry.offering) {
         int remaining = requirement.count();
         int stackSize = requirement.stackSize();
         while (remaining > 0) {
            int count = Math.min(stackSize, remaining);
            specs.add(new AltarLayout.SlotSpec(requirement, count));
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

   public record SlotSpec(Requirement requirement, int count) {
      public Item item() {
         return this.requirement.first();
      }

      public boolean accepts(ItemStack stack) {
         return this.requirement.matches(stack);
      }

      public ItemStack display(long time) {
         return new ItemStack(this.requirement.displayItem(time));
      }
   }
}
