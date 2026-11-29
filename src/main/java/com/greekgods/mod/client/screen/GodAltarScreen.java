package com.greekgods.mod.client.screen;

import com.greekgods.mod.altar.AltarLayout;
import com.greekgods.mod.altar.GodAltarScreenHandler;
import com.greekgods.mod.guide.ModGuide;
import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.HephaestusProgression;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class GodAltarScreen extends HandledScreen<GodAltarScreenHandler> {
   private static final int PANEL_WIDTH = 320;
   private static final int PANEL_HEIGHT = 226;
   private static final int BUTTON_Y = 108;
   private static final int TIP_SIZE = 9;
   private static final int REWARD_X = 150;
   private static final int REWARD_WIDTH = PANEL_WIDTH - REWARD_X - 8;

   /** Offering slot whose info box is open, or -1. */
   private int openTip = -1;

   public GodAltarScreen(GodAltarScreenHandler handler, PlayerInventory inventory, Text title) {
      super(handler, inventory, title);
      this.backgroundWidth = PANEL_WIDTH;
      this.backgroundHeight = PANEL_HEIGHT;
      this.titleY = 6;
      this.playerInventoryTitleX = GodAltarScreenHandler.INVENTORY_X;
      this.playerInventoryTitleY = GodAltarScreenHandler.INVENTORY_Y - 11;
   }

   @Override
   protected void init() {
      super.init();
      this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> this.click(GodAltarScreenHandler.PREVIOUS_BUTTON))
         .dimensions(this.x + 8, this.y + BUTTON_Y, 20, 20).build());
      this.addDrawableChild(ButtonWidget.builder(Text.translatable("greekgods.altar.confirm"), b -> this.click(GodAltarScreenHandler.CONFIRM_BUTTON))
         .dimensions(this.x + 30, this.y + BUTTON_Y, 90, 20).build());
      this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> this.click(GodAltarScreenHandler.NEXT_BUTTON))
         .dimensions(this.x + 122, this.y + BUTTON_Y, 20, 20).build());
   }

   private void click(int id) {
      this.openTip = -1;
      if (this.client != null && this.client.interactionManager != null) {
         this.client.interactionManager.clickButton(this.handler.syncId, id);
      }
   }

   // ---- geometry -------------------------------------------------------------------------------

   private static int slotX(int index) {
      return GodAltarScreenHandler.OFFERING_X + index % 6 * GodAltarScreenHandler.OFFERING_STEP_X;
   }

   private static int slotY(int index) {
      return GodAltarScreenHandler.OFFERING_Y + index / 6 * GodAltarScreenHandler.OFFERING_STEP_Y;
   }

   /** The "?" button sits centred just above each offering slot (relative to the panel). */
   private static int tipX(int index) {
      return slotX(index) + 4;
   }

   private static int tipY(int index) {
      return slotY(index) - TIP_SIZE - 2;
   }

   private int tipAt(double mouseX, double mouseY) {
      double relX = mouseX - this.x;
      double relY = mouseY - this.y;
      for (int i = 0; i < this.handler.getOfferingSlotCount(); i++) {
         if (relX >= tipX(i) && relX < tipX(i) + TIP_SIZE && relY >= tipY(i) && relY < tipY(i) + TIP_SIZE) {
            return i;
         }
      }

      return -1;
   }

   // ---- rendering ------------------------------------------------------------------------------

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      if (this.openTip >= this.handler.getOfferingSlotCount()) {
         this.openTip = -1;
      }

      super.render(context, mouseX, mouseY, delta);
      if (this.openTip >= 0) {
         this.drawTipBox(context);
         return;
      }

      int hoveredTip = this.tipAt(mouseX, mouseY);
      if (hoveredTip >= 0) {
         context.drawTooltip(this.textRenderer, Text.literal("How to get this item"), mouseX, mouseY);
         return;
      }

      Slot hovered = this.focusedSlot;
      int index = hovered == null ? -1 : this.handler.slots.indexOf(hovered);
      if (index >= 0 && index < AltarLayout.SLOT_COUNT && !hovered.hasStack()) {
         AltarLayout.SlotSpec spec = this.handler.getOfferingSpec(index);
         if (spec != null) {
            ItemStack ghost = new ItemStack(spec.item());
            context.drawTooltip(this.textRenderer, List.of(
               ghost.getName(),
               Text.literal("Needed: " + spec.count()).formatted(Formatting.GRAY),
               Text.literal("Click ? above the slot to see how to get it").formatted(Formatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
         }
      }

      this.drawMouseoverTooltip(context, mouseX, mouseY);
   }

   @Override
   protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
      int left = this.x;
      int top = this.y;
      drawPanel(context, left, top);

      for (int i = 0; i < this.handler.slots.size(); i++) {
         Slot slot = this.handler.slots.get(i);
         if (!slot.isEnabled()) {
            continue;
         }

         int frameX = left + slot.x - 1;
         int frameY = top + slot.y - 1;
         boolean offering = i < AltarLayout.SLOT_COUNT;
         int border = offering && this.handler.isOfferingSlotFull(i) ? 0xFF369A50 : 0xFF5A5A58;
         drawSlotFrame(context, frameX, frameY, border);
         if (offering) {
            this.drawTipButton(context, left + tipX(i), top + tipY(i), this.tipAt(mouseX, mouseY) == i || this.openTip == i);
            AltarLayout.SlotSpec spec = this.handler.getOfferingSpec(i);
            if (spec != null && !slot.hasStack()) {
               context.drawItem(new ItemStack(spec.item()), frameX + 1, frameY + 1);
               context.fill(frameX + 1, frameY + 1, frameX + 17, frameY + 17, 0x88A0A0A0);
               String count = Integer.toString(spec.count());
               context.drawText(this.textRenderer, count, frameX + 18 - this.textRenderer.getWidth(count), frameY + 10, 0xFFFFFFFF, true);
            }
         }
      }
   }

   private void drawTipButton(DrawContext context, int x, int y, boolean highlighted) {
      context.fill(x, y, x + TIP_SIZE, y + TIP_SIZE, highlighted ? 0xFF2F6FB0 : 0xFF4A4A4A);
      context.drawBorder(x, y, TIP_SIZE, TIP_SIZE, 0xFFE0E0E0);
      context.drawText(this.textRenderer, "?", x + 2, y + 1, 0xFFFFFFFF, false);
   }

   private static void drawPanel(DrawContext context, int left, int top) {
      context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFFC6C6C6);
      context.fill(left, top, left + PANEL_WIDTH, top + 2, 0xFFFFFFFF);
      context.fill(left, top, left + 2, top + PANEL_HEIGHT, 0xFFFFFFFF);
      context.fill(left, top + PANEL_HEIGHT - 2, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF555555);
      context.fill(left + PANEL_WIDTH - 2, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF555555);
      // Reward panel
      context.fill(left + REWARD_X - 4, top + 38, left + PANEL_WIDTH - 5, top + BUTTON_Y + 20, 0xFFB8B8B8);
      // Inventory area
      context.fill(left + 4, top + GodAltarScreenHandler.INVENTORY_Y - 14, left + PANEL_WIDTH - 4, top + PANEL_HEIGHT - 4, 0xFFB8B8B8);
   }

   private static void drawSlotFrame(DrawContext context, int x, int y, int border) {
      context.fill(x, y, x + 18, y + 18, 0xFF373737);
      context.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
      context.drawBorder(x, y, 18, 18, border);
   }

   @Override
   protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
      super.drawForeground(context, mouseX, mouseY);
      context.drawText(this.textRenderer, Text.translatable("greekgods.altar.level", this.handler.getCurrentLevel()), 8, 18, 0xFF202020, false);
      BlessingEntry entry = HephaestusProgression.byLevel(this.handler.getSelectedLevel());
      if (entry == null) {
         context.drawText(this.textRenderer, Text.literal("All Hephaestus levels complete!"), 8, 30, 0xFF385B27, false);
         return;
      }

      boolean repeat = entry.level <= this.handler.getCurrentLevel();
      String heading = entry.displayName + " (Level " + entry.level + (repeat ? ", repeat" : "") + ")";
      context.drawText(this.textRenderer, Text.literal(heading), 8, 30, 0xFF202020, false);
      context.drawText(this.textRenderer, Text.literal("Reward").formatted(Formatting.BOLD), REWARD_X, 42, 0xFF202020, false);
      int y = 54;
      for (String line : entry.rewardDescriptionLines) {
         for (OrderedText wrapped : this.textRenderer.wrapLines(Text.literal("- " + line), REWARD_WIDTH)) {
            if (y > BUTTON_Y + 8) {
               return;
            }

            context.drawText(this.textRenderer, wrapped, REWARD_X, y, 0xFF303030, false);
            y += 9;
         }
      }
   }

   private void drawTipBox(DrawContext context) {
      AltarLayout.SlotSpec spec = this.handler.getOfferingSpec(this.openTip);
      if (spec == null) {
         return;
      }

      int boxLeft = this.x + 16;
      int boxTop = this.y + 36;
      int boxWidth = PANEL_WIDTH - 32;
      List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(ModGuide.altarTip(spec.item())), boxWidth - 16);
      int boxHeight = 44 + lines.size() * 10;
      context.getMatrices().push();
      context.getMatrices().translate(0.0F, 0.0F, 400.0F);
      context.fill(boxLeft, boxTop, boxLeft + boxWidth, boxTop + boxHeight, 0xF0101820);
      context.drawBorder(boxLeft, boxTop, boxWidth, boxHeight, 0xFFFFFFFF);
      context.drawItem(new ItemStack(spec.item()), boxLeft + 8, boxTop + 6);
      context.drawText(this.textRenderer, new ItemStack(spec.item()).getName(), boxLeft + 30, boxTop + 10, 0xFFFFE080, false);
      int y = boxTop + 28;
      for (OrderedText line : lines) {
         context.drawText(this.textRenderer, line, boxLeft + 8, y, 0xFFFFFFFF, false);
         y += 10;
      }

      context.drawText(this.textRenderer, "Click anywhere to close", boxLeft + 8, boxTop + boxHeight - 12, 0xFFB0B0B0, false);
      context.getMatrices().pop();
   }

   // ---- input ----------------------------------------------------------------------------------

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.openTip >= 0) {
         this.openTip = -1;
         return true;
      }

      int tip = this.tipAt(mouseX, mouseY);
      if (tip >= 0 && button == 0) {
         this.openTip = tip;
         return true;
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.openTip >= 0 && keyCode == 256) { // Escape closes the info box first
         this.openTip = -1;
         return true;
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }
}
