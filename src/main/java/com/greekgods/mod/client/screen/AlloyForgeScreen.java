package com.greekgods.mod.client.screen;

import com.greekgods.mod.forge.AlloyForgeScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class AlloyForgeScreen extends HandledScreen<AlloyForgeScreenHandler> {
   public AlloyForgeScreen(AlloyForgeScreenHandler var1, PlayerInventory var2, Text var3) {
      super(var1, var2, var3);
      this.backgroundWidth = 184;
      this.backgroundHeight = 184;
      this.titleY = 6;
      this.playerInventoryTitleY = 90;
   }

   @Override
   protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
      int var5 = (this.width - this.backgroundWidth) / 2;
      int var6 = (this.height - this.backgroundHeight) / 2;
      drawPanel(context, var5, var6, this.backgroundWidth, this.backgroundHeight);

      for (int var7 = 0; var7 < this.handler.slots.size(); var7++) {
         Slot var8 = this.handler.slots.get(var7);
         int var9 = var5 + var8.x - 1;
         int var10 = var6 + var8.y - 1;
         if (var7 == 11) {
            context.fill(var9 - 2, var10 - 2, var9 + 20, var10 + 20, -11184811);
            drawSlot(context, var9 - 1, var10 - 1, -11184811);
         }

         drawSlot(context, var9, var10, -11184811);
      }

      int var11 = this.handler.getProcessingProgress();
      context.fill(var5 + 116, var6 + 46, var5 + 140, var6 + 52, -11184811);
      context.fill(var5 + 117, var6 + 47, var5 + 117 + 22 * var11 / 100, var6 + 51, -9984696);
      context.drawBorder(var5 + 116, var6 + 46, 24, 6, -13421773);
      int var12 = this.handler.getFuelProgress();
      context.fill(var5 + 99, var6 + 44, var5 + 105, var6 + 58, -11184811);
      context.fill(var5 + 100, var6 + 57 - 12 * var12 / 100, var5 + 104, var6 + 57, -2319310);
      context.drawBorder(var5 + 99, var6 + 44, 6, 14, -13421773);
   }

   private static void drawPanel(DrawContext var0, int var1, int var2, int var3, int var4) {
      var0.fill(var1, var2, var1 + var3, var2 + var4, -3750202);
      var0.fill(var1, var2, var1 + var3, var2 + 2, -1);
      var0.fill(var1, var2, var1 + 2, var2 + var4, -1);
      var0.fill(var1, var2 + var4 - 2, var1 + var3, var2 + var4, -11184811);
      var0.fill(var1 + var3 - 2, var2, var1 + var3, var2 + var4, -11184811);
      var0.fill(var1 + 4, var2 + 88, var1 + var3 - 4, var2 + var4 - 5, -4671304);
   }

   private static void drawSlot(DrawContext var0, int var1, int var2, int var3) {
      var0.fill(var1, var2, var1 + 18, var2 + 18, -13158601);
      var0.fill(var1, var2, var1 + 17, var2 + 1, -8947849);
      var0.fill(var1, var2, var1 + 1, var2 + 17, -8947849);
      var0.fill(var1 + 1, var2 + 1, var1 + 17, var2 + 17, -7631989);
      var0.drawBorder(var1, var2, 18, 18, var3);
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      this.drawMouseoverTooltip(context, mouseX, mouseY);
   }

   @Override
   protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
      super.drawForeground(context, mouseX, mouseY);
      context.drawText(this.textRenderer, Text.literal("Agent"), 91, 8, 3158064, false);
      context.drawText(this.textRenderer, Text.literal("Fuel"), 92, 80, 3158064, false);
      context.drawText(this.textRenderer, Text.literal("Output"), 143, 29, 3158064, false);
      context.drawText(this.textRenderer, Text.literal(this.handler.getProcessingProgress() + "%"), 117, 54, 3158064, false);
   }
}
