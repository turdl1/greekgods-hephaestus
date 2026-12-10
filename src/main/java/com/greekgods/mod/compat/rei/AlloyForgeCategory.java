package com.greekgods.mod.compat.rei;

import com.greekgods.mod.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.text.Text;

/** Alloy Forge: a 3x3 grid (shapeless), the refining-agent slot under the arrow, and the result. */
public class AlloyForgeCategory implements DisplayCategory<AlloyForgeDisplay> {
   @Override
   public CategoryIdentifier<? extends AlloyForgeDisplay> getCategoryIdentifier() {
      return AlloyForgeDisplay.CATEGORY;
   }

   @Override
   public Text getTitle() {
      return Text.literal("Alloy Forge");
   }

   @Override
   public Renderer getIcon() {
      return EntryStacks.of(ModBlocks.ALLOY_FORGE);
   }

   @Override
   public List<Widget> setupDisplay(AlloyForgeDisplay display, Rectangle bounds) {
      Point start = new Point(bounds.getCenterX() - 58, bounds.getCenterY() - 27);
      List<Widget> widgets = new ArrayList<>();
      widgets.add(Widgets.createRecipeBase(bounds));
      List<EntryIngredient> grid = display.grid();
      for (int i = 0; i < 9; i++) {
         var slot = Widgets.createSlot(new Point(start.x + 1 + i % 3 * 18, start.y + 1 + i / 3 * 18)).markInput();
         if (i < grid.size()) {
            slot.entries(grid.get(i));
         }

         widgets.add(slot);
      }

      widgets.add(Widgets.createArrow(new Point(start.x + 60, start.y + 18)).animationDurationTicks(Math.max(1, display.ticks)));
      if (!display.agent().isEmpty()) {
         widgets.add(Widgets.createSlot(new Point(start.x + 64, start.y + 38)).entries(display.agent()).markInput());
         widgets.add(Widgets.createLabel(new Point(start.x + 73, start.y + 4), Text.literal("Agent")).noShadow().color(0xFF404040, 0xFFBBBBBB).centered());
      }

      widgets.add(Widgets.createResultSlotBackground(new Point(start.x + 95, start.y + 19)));
      widgets.add(Widgets.createSlot(new Point(start.x + 95, start.y + 19)).entries(display.getOutputEntries().get(0)).disableBackground().markOutput());
      widgets.add(Widgets.createLabel(new Point(bounds.getCenterX(), bounds.getMaxY() - 11), Text.literal((display.ticks / 20.0) + " s, shapeless grid"))
         .noShadow().color(0xFF404040, 0xFFBBBBBB).centered());
      return widgets;
   }

   @Override
   public int getDisplayHeight() {
      return 76;
   }
}
