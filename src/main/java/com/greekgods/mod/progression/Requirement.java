package com.greekgods.mod.progression;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * One line of an altar offering: any of {@link #items} (optionally filtered by {@link #test}), {@link #count} in total.
 * Items that are not {@link #consumed} are handed back after the offering (e.g. Zeus's mob head).
 */
public record Requirement(List<Item> items, int count, Predicate<ItemStack> test, String label, boolean consumed) {
   public Requirement {
      items = List.copyOf(items);
   }

   public static Requirement of(Item item, int count) {
      return new Requirement(List.of(item), count, stack -> true, null, true);
   }

   public boolean matches(ItemStack stack) {
      return !stack.isEmpty() && this.items.contains(stack.getItem()) && this.test.test(stack);
   }

   /** The item drawn in the empty slot; cycles through the alternatives once a second. */
   public Item displayItem(long time) {
      return this.items.get((int)(time / 20L % this.items.size()));
   }

   public Item first() {
      return this.items.get(0);
   }

   /** Name shown in tooltips; null means "use the item's own name". */
   public String labelOrNull() {
      return this.label;
   }

   public int stackSize() {
      int size = 64;
      for (Item item : this.items) {
         size = Math.min(size, Math.max(1, item.getMaxCount()));
      }

      return size;
   }
}
