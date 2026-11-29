package com.greekgods.mod.client.screen;

import com.greekgods.mod.guide.ModGuide;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Paged reference book. Content comes from {@link ModGuide#MONSTER_BOOK}. */
public class MonsterBookScreen extends Screen {
   private static final int PANEL_WIDTH = 300;
   private static final int PANEL_HEIGHT = 210;
   private static final int TEXT_WIDTH = PANEL_WIDTH - 28;
   private static final int LINE_HEIGHT = 10;
   private static final int LINES_PER_PAGE = 15;

   private record Page(String title, List<OrderedText> lines) {
   }

   private final List<Page> pages = new ArrayList<>();
   private int page;
   private ButtonWidget previous;
   private ButtonWidget next;

   public MonsterBookScreen() {
      super(Text.translatable("item.greekgods.monster_book"));
   }

   @Override
   protected void init() {
      this.buildPages();
      int left = (this.width - PANEL_WIDTH) / 2;
      int top = (this.height - PANEL_HEIGHT) / 2;
      this.previous = this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> this.turn(-1)).dimensions(left + 10, top + PANEL_HEIGHT - 26, 30, 20).build());
      this.next = this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> this.turn(1)).dimensions(left + PANEL_WIDTH - 40, top + PANEL_HEIGHT - 26, 30, 20).build());
      this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> this.close()).dimensions(left + PANEL_WIDTH / 2 - 40, top + PANEL_HEIGHT - 26, 80, 20).build());
      this.updateButtons();
   }

   private void buildPages() {
      this.pages.clear();
      for (ModGuide.Section section : ModGuide.MONSTER_BOOK) {
         List<OrderedText> lines = new ArrayList<>();
         for (String paragraph : section.paragraphs()) {
            if (!lines.isEmpty()) {
               lines.add(OrderedText.EMPTY);
            }

            lines.addAll(this.textRenderer.wrapLines(Text.literal(paragraph), TEXT_WIDTH));
         }

         int part = 0;
         for (int start = 0; start < lines.size(); start += LINES_PER_PAGE) {
            List<OrderedText> chunk = new ArrayList<>(lines.subList(start, Math.min(lines.size(), start + LINES_PER_PAGE)));
            while (!chunk.isEmpty() && chunk.get(0) == OrderedText.EMPTY) {
               chunk.remove(0);
            }

            String title = part == 0 ? section.title() : section.title() + " (cont.)";
            this.pages.add(new Page(title, chunk));
            part++;
         }
      }

      this.page = Math.max(0, Math.min(this.page, this.pages.size() - 1));
   }

   private void turn(int delta) {
      this.page = Math.max(0, Math.min(this.pages.size() - 1, this.page + delta));
      this.updateButtons();
   }

   private void updateButtons() {
      if (this.previous != null) {
         this.previous.active = this.page > 0;
         this.next.active = this.page < this.pages.size() - 1;
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 263 || keyCode == 266) { // left arrow / page up
         this.turn(-1);
         return true;
      }

      if (keyCode == 262 || keyCode == 267) { // right arrow / page down
         this.turn(1);
         return true;
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      int left = (this.width - PANEL_WIDTH) / 2;
      int top = (this.height - PANEL_HEIGHT) / 2;
      if (this.pages.isEmpty()) {
         return;
      }

      Page current = this.pages.get(this.page);
      context.drawText(this.textRenderer, Text.literal(current.title()), left + 14, top + 12, 0xFF5A2E0C, false);
      String counter = (this.page + 1) + " / " + this.pages.size();
      context.drawText(this.textRenderer, counter, left + PANEL_WIDTH - 14 - this.textRenderer.getWidth(counter), top + 12, 0xFF7A6040, false);
      context.fill(left + 14, top + 23, left + PANEL_WIDTH - 14, top + 24, 0xFFB8986A);
      int y = top + 30;
      for (OrderedText line : current.lines()) {
         context.drawText(this.textRenderer, line, left + 14, y, 0xFF2B2016, false);
         y += LINE_HEIGHT;
      }
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
      super.renderBackground(context, mouseX, mouseY, delta);
      int left = (this.width - PANEL_WIDTH) / 2;
      int top = (this.height - PANEL_HEIGHT) / 2;
      context.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, 0xFF3B2410);
      context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFFF3E6C4);
      context.fill(left + 4, top + 4, left + PANEL_WIDTH - 4, top + PANEL_HEIGHT - 4, 0xFFFAF1D8);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }
}
