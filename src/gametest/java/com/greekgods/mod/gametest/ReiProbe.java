package com.greekgods.mod.gametest;

import com.greekgods.mod.brewing.Poisons;
import com.greekgods.mod.compat.rei.AlloyForgeDisplay;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.plugin.common.BuiltinPlugin;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.item.ItemStack;

/** Reads REI's registries. Only loaded when REI is installed (see GreekGodsClientGameTest.reiChecks). */
final class ReiProbe {
   private ReiProbe() {
   }

   static boolean hasAlloyCategory() {
      return CategoryRegistry.getInstance().tryGet(AlloyForgeDisplay.CATEGORY).isPresent();
   }

   static int alloyDisplays() {
      return DisplayRegistry.getInstance().get(AlloyForgeDisplay.CATEGORY).size();
   }

   static int ichorForgingDisplays() {
      int count = 0;
      for (Display display : DisplayRegistry.getInstance().get(BuiltinPlugin.SMITHING)) {
         if (display.getDisplayLocation().map(id -> id.getNamespace().equals("greekgods") && id.getPath().equals("ichor_forging")).orElse(false)) {
            count++;
         }
      }

      return count;
   }

   static int poisonBrewingDisplays() {
      int count = 0;
      for (Display display : DisplayRegistry.getInstance().get(BuiltinPlugin.BREWING)) {
         boolean poison = false;
         for (EntryIngredient output : display.getOutputEntries()) {
            for (EntryStack<?> stack : output) {
               if (stack.getValue() instanceof ItemStack item && Poisons.poisonOf(item) != null) {
                  poison = true;
               }
            }
         }

         if (poison) {
            count++;
         }
      }

      return count;
   }

   static boolean hasInfoFor(ItemStack wanted) {
      for (Display display : DisplayRegistry.getInstance().get(BuiltinPlugin.INFO)) {
         if (display instanceof DefaultInformationDisplay info) {
            for (EntryStack<?> stack : info.getEntryStacks()) {
               if (stack.getValue() instanceof ItemStack item && ItemStack.areItemsEqual(item, wanted)) {
                  return true;
               }
            }
         }
      }

      return false;
   }
}
