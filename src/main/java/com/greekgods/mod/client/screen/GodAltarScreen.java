package com.greekgods.mod.client.screen;

import com.greekgods.mod.altar.AltarLayout;
import com.greekgods.mod.altar.GodAltarScreenHandler;
import com.greekgods.mod.god.God;
import com.greekgods.mod.guide.ModGuide;
import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.GodProgression;
import java.util.ArrayList;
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
   private static final int BUTTON_Y = 110;
   private static final int TIP_SIZE = 9;
   private static final int REWARD_X = 150;
   private static final int REWARD_WIDTH = PANEL_WIDTH - REWARD_X - 8;
   private static final int VOW_ROW_Y = 52;
   private static final int VOW_ROW_STEP = 20;
   private static final int VOW_COLUMN_WIDTH = (PANEL_WIDTH - 12) / 2;
   /** God tabs hang off the left edge of the panel. */
   private static final int TAB_WIDTH = 66;
   private static final int TAB_HEIGHT = 16;
   private static final int TAB_STEP = 18;

   private final List<ButtonWidget> godTabs = new ArrayList<>();
   private final List<ButtonWidget> vowButtons = new ArrayList<>();
   private final List<ButtonWidget> offeringButtons = new ArrayList<>();
   private final List<ButtonWidget> resetButtons = new ArrayList<>();
   private ButtonWidget vowsToggle;

   /** Open info box: offering slot index (>= 0), POWER_BOX, or -1. */
   private int openBox = -1;
   private static final int POWER_BOX = 1000;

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
      this.x = Math.max(TAB_WIDTH + 18, this.x + TAB_WIDTH / 2);
      this.godTabs.clear();
      this.vowButtons.clear();
      this.offeringButtons.clear();
      this.resetButtons.clear();

      for (God god : God.values()) {
         int tabY = this.y + 4 + god.ordinal() * TAB_STEP;
         this.godTabs.add(this.addDrawableChild(
            ButtonWidget.builder(Text.literal(god.displayName), b -> this.click(GodAltarScreenHandler.GOD_TAB_BUTTON + god.ordinal()))
               .dimensions(this.x - TAB_WIDTH, tabY, TAB_WIDTH, TAB_HEIGHT)
               .build()
         ));
         ButtonWidget reset = ButtonWidget.builder(Text.literal("R").formatted(Formatting.RED), b -> this.click(GodAltarScreenHandler.RESET_BUTTON + god.ordinal()))
            .dimensions(this.x - TAB_WIDTH - 16, tabY, 15, TAB_HEIGHT)
            .tooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.literal("Debug Totem: reset " + god.displayName + " to level 0")))
            .build();
         this.resetButtons.add(this.addDrawableChild(reset));
      }

      this.vowsToggle = this.addDrawableChild(
         ButtonWidget.builder(Text.literal("Vows"), b -> this.click(GodAltarScreenHandler.VOWS_BUTTON))
            .dimensions(this.x - TAB_WIDTH, this.y + 8 + God.values().length * TAB_STEP, TAB_WIDTH, TAB_HEIGHT)
            .build()
      );

      for (God god : God.values()) {
         int column = god.ordinal() / 4;
         int row = god.ordinal() % 4;
         this.vowButtons.add(this.addDrawableChild(
            ButtonWidget.builder(Text.literal("Take Vow"), b -> this.click(GodAltarScreenHandler.TAKE_VOW_BUTTON + god.ordinal()))
               .dimensions(this.x + 6 + column * VOW_COLUMN_WIDTH + VOW_COLUMN_WIDTH - 56, this.y + VOW_ROW_Y - 3 + row * VOW_ROW_STEP, 52, 16)
               .build()
         ));
      }

      this.offeringButtons.add(this.addDrawableChild(
         ButtonWidget.builder(Text.literal("<"), b -> this.click(GodAltarScreenHandler.PREVIOUS_BUTTON)).dimensions(this.x + 8, this.y + BUTTON_Y, 20, 20).build()
      ));
      this.offeringButtons.add(this.addDrawableChild(
         ButtonWidget.builder(Text.translatable("greekgods.altar.confirm"), b -> this.click(GodAltarScreenHandler.CONFIRM_BUTTON))
            .dimensions(this.x + 30, this.y + BUTTON_Y, 90, 20)
            .build()
      ));
      this.offeringButtons.add(this.addDrawableChild(
         ButtonWidget.builder(Text.literal(">"), b -> this.click(GodAltarScreenHandler.NEXT_BUTTON)).dimensions(this.x + 122, this.y + BUTTON_Y, 20, 20).build()
      ));
      this.offeringButtons.add(this.addDrawableChild(
         ButtonWidget.builder(Text.literal("Power ?"), b -> this.openBox = POWER_BOX).dimensions(this.x + PANEL_WIDTH - 58, this.y + BUTTON_Y, 52, 20).build()
      ));
      this.updateWidgets();
   }

   private void click(int id) {
      this.openBox = -1;
      if (this.client != null && this.client.interactionManager != null) {
         this.client.interactionManager.clickButton(this.handler.syncId, id);
      }
   }

   private void updateWidgets() {
      boolean vowMode = this.handler.isVowMode();
      God selected = this.handler.getSelectedGod();
      boolean debug = this.client != null && com.greekgods.mod.util.DebugTotem.isHolding(this.client.player);
      for (God god : God.values()) {
         ButtonWidget tab = this.godTabs.get(god.ordinal());
         tab.active = vowMode || god != selected;
         tab.setMessage(god == selected && !vowMode ? Text.literal(god.displayName).formatted(god.formatting) : Text.literal(god.displayName));

         this.resetButtons.get(god.ordinal()).visible = debug;
         ButtonWidget vow = this.vowButtons.get(god.ordinal());
         vow.visible = vowMode;
         God active = this.handler.getActiveVow();
         boolean available = this.handler.getGodLevel(god) >= GodProgression.VOW_LEVEL;
         boolean cooling = active != null && this.handler.getVowChangeSeconds() > 0;
         vow.active = available && active != god && !cooling;
         vow.setMessage(Text.literal(active == god ? "Sworn" : (active == null ? "Swear" : "Switch")));
      }

      this.vowsToggle.setMessage(Text.literal(vowMode ? "Back" : "Vows"));
      for (ButtonWidget button : this.offeringButtons) {
         button.visible = !vowMode;
      }

      this.offeringButtons.get(1).setMessage(debug ? Text.literal("Level Up (Debug)").formatted(Formatting.LIGHT_PURPLE) : Text.translatable("greekgods.altar.confirm"));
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
      if (this.handler.isVowMode()) {
         return -1;
      }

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
      this.updateWidgets();
      if (this.openBox >= 0 && this.openBox != POWER_BOX && (this.openBox >= this.handler.getOfferingSlotCount() || this.handler.isVowMode())) {
         this.openBox = -1;
      }

      super.render(context, mouseX, mouseY, delta);
      if (this.openBox == POWER_BOX) {
         this.drawPowerBox(context);
         return;
      }

      if (this.openBox >= 0) {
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
            ItemStack ghost = spec.display(net.minecraft.util.Util.getMeasuringTimeMs() / 50L);
            String label = spec.requirement().labelOrNull();
            context.drawTooltip(this.textRenderer, List.of(
               label != null ? Text.literal(label) : ghost.getName(),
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
      boolean vowMode = this.handler.isVowMode();
      drawPanel(context, left, top, vowMode);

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
            this.drawTipButton(context, left + tipX(i), top + tipY(i), this.tipAt(mouseX, mouseY) == i || this.openBox == i);
            AltarLayout.SlotSpec spec = this.handler.getOfferingSpec(i);
            if (spec != null && !slot.hasStack()) {
               context.drawItem(spec.display(net.minecraft.util.Util.getMeasuringTimeMs() / 50L), frameX + 1, frameY + 1);
               context.fill(frameX + 1, frameY + 1, frameX + 17, frameY + 17, 0x88A0A0A0);
               String count = Integer.toString(spec.count());
               context.getMatrices().push();
               context.getMatrices().translate(0.0F, 0.0F, 200.0F); // above the item icon, like vanilla stack counts
               context.drawText(this.textRenderer, count, frameX + 18 - this.textRenderer.getWidth(count), frameY + 10, 0xFFFFFFFF, true);
               context.getMatrices().pop();
            }
         }
      }
   }

   private void drawTipButton(DrawContext context, int x, int y, boolean highlighted) {
      context.fill(x, y, x + TIP_SIZE, y + TIP_SIZE, highlighted ? 0xFF2F6FB0 : 0xFF4A4A4A);
      context.drawBorder(x, y, TIP_SIZE, TIP_SIZE, 0xFFE0E0E0);
      context.drawText(this.textRenderer, "?", x + 2, y + 1, 0xFFFFFFFF, false);
   }

   private static void drawPanel(DrawContext context, int left, int top, boolean vowMode) {
      context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFFC6C6C6);
      context.fill(left, top, left + PANEL_WIDTH, top + 2, 0xFFFFFFFF);
      context.fill(left, top, left + 2, top + PANEL_HEIGHT, 0xFFFFFFFF);
      context.fill(left, top + PANEL_HEIGHT - 2, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF555555);
      context.fill(left + PANEL_WIDTH - 2, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF555555);
      if (!vowMode) {
         context.fill(left + REWARD_X - 4, top + 42, left + PANEL_WIDTH - 5, top + BUTTON_Y - 2, 0xFFB8B8B8);
      } else {
         context.fill(left + 4, top + VOW_ROW_Y - 6, left + PANEL_WIDTH - 4, top + VOW_ROW_Y + 4 * VOW_ROW_STEP - 4, 0xFFB8B8B8);
      }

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
      if (this.handler.isVowMode()) {
         this.drawVowPanel(context);
         return;
      }

      God god = this.handler.getSelectedGod();
      String status = god.displayName + " Level: " + this.handler.getCurrentLevel() + " / " + GodProgression.MAX_LEVEL;
      context.drawText(this.textRenderer, Text.literal(status), 8, 20, 0xFF202020, false);
      if (this.handler.getActiveVow() == god) {
         int width = this.textRenderer.getWidth(status);
         context.drawText(this.textRenderer, Text.literal("  (Sworn)"), 8 + width, 20, god.color, false);
      }

      BlessingEntry entry = GodProgression.byLevel(god, this.handler.getSelectedLevel());
      if (entry == null) {
         return;
      }

      boolean repeat = entry.level <= this.handler.getCurrentLevel();
      String heading = entry.displayName + " (Level " + entry.level + (repeat ? ", repeat" : "") + ")";
      context.drawText(this.textRenderer, Text.literal(heading), 8, 32, 0xFF202020, false);
      if (entry.level > GodProgression.VOW_LEVEL && this.handler.getActiveVow() != god) {
         context.drawText(this.textRenderer, Text.literal("Needs " + god.displayName + "'s Vow").formatted(Formatting.DARK_RED), REWARD_X, 32, 0xFF8B0000, false);
      }

      context.drawText(this.textRenderer, Text.literal("Reward").formatted(Formatting.BOLD), REWARD_X, 46, 0xFF202020, false);
      int y = 57;
      for (String line : entry.rewardDescriptionLines) {
         for (OrderedText wrapped : this.textRenderer.wrapLines(Text.literal("- " + line), REWARD_WIDTH)) {
            if (y > BUTTON_Y - 11) {
               return;
            }

            context.drawText(this.textRenderer, wrapped, REWARD_X, y, 0xFF303030, false);
            y += 9;
         }
      }
   }

   private void drawVowPanel(DrawContext context) {
      List<OrderedText> rules = this.textRenderer.wrapLines(
         Text.literal("One vow at a time: +2 hearts, the god's Vow Power, and Levels 9-10. Switching resets the old god to Level 7."),
         PANEL_WIDTH - 16
      );
      int y = 20;
      for (OrderedText line : rules) {
         if (y > 29) {
            break;
         }

         context.drawText(this.textRenderer, line, 8, y, 0xFF303030, false);
         y += 9;
      }

      God active = this.handler.getActiveVow();
      int seconds = this.handler.getVowChangeSeconds();
      String footer = active == null
         ? "You have not sworn a vow."
         : (seconds > 0 ? "You can change vows in " + seconds / 60 + "m " + seconds % 60 + "s." : "You may change your vow.");
      context.drawText(this.textRenderer, Text.literal(footer), 8, 38, 0xFF505050, false);
      for (God god : God.values()) {
         int columnX = 10 + god.ordinal() / 4 * VOW_COLUMN_WIDTH;
         int rowY = VOW_ROW_Y + god.ordinal() % 4 * VOW_ROW_STEP;
         int level = this.handler.getGodLevel(god);
         context.drawText(this.textRenderer, Text.literal(god.displayName).formatted(Formatting.BOLD), columnX, rowY - 2, god.color, false);
         String state;
         int color;
         if (active == god) {
            state = "Sworn, Level " + level;
            color = 0xFF1E6B2A;
         } else if (level >= GodProgression.VOW_LEVEL) {
            state = "Available, Level " + level;
            color = 0xFF303030;
         } else {
            state = "Level " + level + " / " + GodProgression.VOW_LEVEL;
            color = 0xFF707070;
         }

         context.drawText(this.textRenderer, Text.literal(state), columnX, rowY + 7, color, false);
      }
   }

   private void drawInfoBox(DrawContext context, ItemStack icon, Text title, List<OrderedText> lines) {
      int boxLeft = this.x + 12;
      int boxWidth = PANEL_WIDTH - 24;
      int boxHeight = Math.min(PANEL_HEIGHT - 16, 44 + lines.size() * 10);
      int boxTop = this.y + Math.max(8, (PANEL_HEIGHT - boxHeight) / 2 - 20);
      context.getMatrices().push();
      context.getMatrices().translate(0.0F, 0.0F, 400.0F);
      context.fill(boxLeft, boxTop, boxLeft + boxWidth, boxTop + boxHeight, 0xF0101820);
      context.drawBorder(boxLeft, boxTop, boxWidth, boxHeight, 0xFFFFFFFF);
      int titleX = boxLeft + 8;
      if (!icon.isEmpty()) {
         context.drawItem(icon, boxLeft + 8, boxTop + 6);
         titleX = boxLeft + 30;
      }

      context.drawText(this.textRenderer, title, titleX, boxTop + 10, 0xFFFFE080, false);
      int y = boxTop + 28;
      for (OrderedText line : lines) {
         if (y > boxTop + boxHeight - 22) {
            break;
         }

         context.drawText(this.textRenderer, line, boxLeft + 8, y, 0xFFFFFFFF, false);
         y += 10;
      }

      context.drawText(this.textRenderer, "Click anywhere to close", boxLeft + 8, boxTop + boxHeight - 12, 0xFFB0B0B0, false);
      context.getMatrices().pop();
   }

   private void drawTipBox(DrawContext context) {
      AltarLayout.SlotSpec spec = this.handler.getOfferingSpec(this.openBox);
      if (spec != null) {
         ItemStack icon = new ItemStack(spec.item());
         this.drawInfoBox(context, icon, icon.getName(), this.textRenderer.wrapLines(Text.literal(ModGuide.altarTip(spec.item())), PANEL_WIDTH - 40));
      }
   }

   private void drawPowerBox(DrawContext context) {
      God god = this.handler.getSelectedGod();
      BlessingEntry entry = GodProgression.byLevel(god, this.handler.getSelectedLevel());
      if (entry == null) {
         this.openBox = -1;
         return;
      }

      List<OrderedText> lines = new ArrayList<>();
      List<String> source = entry.powerDescriptionLines.isEmpty() ? entry.rewardDescriptionLines : entry.powerDescriptionLines;
      for (String line : source) {
         lines.addAll(this.textRenderer.wrapLines(Text.literal(line), PANEL_WIDTH - 40));
         lines.add(OrderedText.EMPTY);
      }

      this.drawInfoBox(context, ItemStack.EMPTY, Text.literal(god.displayName + " " + entry.level + ": " + entry.displayName), lines);
   }

   // ---- input ----------------------------------------------------------------------------------

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.openBox >= 0) {
         this.openBox = -1;
         return true;
      }

      int tip = this.tipAt(mouseX, mouseY);
      if (tip >= 0 && button == 0) {
         this.openBox = tip;
         return true;
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.openBox >= 0 && keyCode == 256) { // Escape closes the info box first
         this.openBox = -1;
         return true;
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }
}
