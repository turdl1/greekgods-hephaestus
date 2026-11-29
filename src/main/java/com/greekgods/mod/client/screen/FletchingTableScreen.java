package com.greekgods.mod.client.screen;

import com.greekgods.mod.fletching.FletchingTableScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class FletchingTableScreen extends HandledScreen<FletchingTableScreenHandler> {
   private static final int PANEL_WIDTH = 176;
   private static final int PANEL_HEIGHT = 166;

   public FletchingTableScreen(FletchingTableScreenHandler var1, PlayerInventory var2, Text var3) {
      super(var1, var2, var3);
      this.backgroundWidth = 176;
      this.backgroundHeight = 166;
      this.titleY = 6;
      this.playerInventoryTitleY = 72;
   }

   @Override
   protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
      int var5 = (this.width - this.backgroundWidth) / 2;
      int var6 = (this.height - this.backgroundHeight) / 2;
      context.fill(var5, var6, var5 + this.backgroundWidth, var6 + this.backgroundHeight, -3750202);
      context.fill(var5, var6, var5 + this.backgroundWidth, var6 + 2, -1);
      context.fill(var5, var6, var5 + 2, var6 + this.backgroundHeight, -1);
      context.fill(var5, var6 + this.backgroundHeight - 2, var5 + this.backgroundWidth, var6 + this.backgroundHeight, -11184811);
      context.fill(var5 + this.backgroundWidth - 2, var6, var5 + this.backgroundWidth, var6 + this.backgroundHeight, -11184811);
      context.fill(var5 + 4, var6 + 70, var5 + this.backgroundWidth - 4, var6 + this.backgroundHeight - 5, -4671304);

      for (Slot var8 : this.handler.slots) {
         int var9 = var5 + var8.x - 1;
         int var10 = var6 + var8.y - 1;
         context.fill(var9, var10, var9 + 18, var10 + 18, -13158601);
         context.fill(var9, var10, var9 + 17, var10 + 1, -8947849);
         context.fill(var9, var10, var9 + 1, var10 + 17, -8947849);
         context.fill(var9 + 1, var10 + 1, var9 + 17, var10 + 17, -7631989);
         context.drawBorder(var9, var10, 18, 18, -10987432);
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      this.drawMouseoverTooltip(context, mouseX, mouseY);
   }

   @Override
   protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
      super.drawForeground(context, mouseX, mouseY);
   }
}
