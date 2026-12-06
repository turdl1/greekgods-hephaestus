package com.greekgods.mod.client.screen;

import com.greekgods.mod.guide.ModGuide;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Paged reference book with a clickable tab per chapter. Content comes from {@link ModGuide#CHAPTERS}. */
public class MonsterBookScreen extends Screen {
   private static final int PANEL_WIDTH = 300;
   private static final int PANEL_HEIGHT = 210;
   private static final int TEXT_WIDTH = PANEL_WIDTH - 28;
   private static final int LINE_HEIGHT = 10;
   private static final int LINES_PER_PAGE = 15;
   private static final int TAB_WIDTH = 70;
   private static final int TAB_HEIGHT = 18;
   private static final int TAB_STEP = 21;
   /** Page the book was left open on, kept while the game runs. */
   private static int lastPage;

   private record Page(int chapter, String title, List<OrderedText> lines) {
   }

   private final List<Page> pages = new ArrayList<>();
   private final List<Integer> chapterStarts = new ArrayList<>();
   private final List<ButtonWidget> tabs = new ArrayList<>();
   private int page;
   private int left;
   private int top;
   private ButtonWidget previous;
   private ButtonWidget next;

   public MonsterBookScreen() {
      super(Text.translatable("item.greekgods.monster_book"));
      this.page = lastPage;
   }

   @Override
   protected void init() {
      this.buildPages();
      // Room for the tabs on the left of the page.
      this.left = Math.max(TAB_WIDTH + 6, (this.width - PANEL_WIDTH + TAB_WIDTH) / 2);
      this.top = (this.height - PANEL_HEIGHT) / 2;
      this.previous = this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> this.turn(-1)).dimensions(this.left + 10, this.top + PANEL_HEIGHT - 26, 30, 20).build());
      this.next = this.addDrawableChild(
         ButtonWidget.builder(Text.literal(">"), b -> this.turn(1)).dimensions(this.left + PANEL_WIDTH - 40, this.top + PANEL_HEIGHT - 26, 30, 20).build()
      );
      this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> this.close()).dimensions(this.left + PANEL_WIDTH / 2 - 40, this.top + PANEL_HEIGHT - 26, 80, 20).build());
      this.tabs.clear();
      for (int i = 0; i < ModGuide.CHAPTERS.size(); i++) {
         int chapter = i;
         this.tabs.add(this.addDrawableChild(
            ButtonWidget.builder(Text.literal(ModGuide.CHAPTERS.get(i).name()), b -> this.openChapter(chapter))
               .dimensions(this.left - TAB_WIDTH - 2, this.top + 4 + i * TAB_STEP, TAB_WIDTH, TAB_HEIGHT)
               .build()
         ));
      }

      this.updateButtons();
   }

   private void buildPages() {
      this.pages.clear();
      this.chapterStarts.clear();
      for (int c = 0; c < ModGuide.CHAPTERS.size(); c++) {
         this.chapterStarts.add(this.pages.size());
         for (ModGuide.Section section : ModGuide.CHAPTERS.get(c).sections()) {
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
               this.pages.add(new Page(c, title, chunk));
               part++;
            }
         }
      }

      this.page = Math.max(0, Math.min(this.page, this.pages.size() - 1));
   }

   private void openChapter(int chapter) {
      if (chapter < this.chapterStarts.size()) {
         this.page = this.chapterStarts.get(chapter);
         this.updateButtons();
      }
   }

   private void turn(int delta) {
      this.page = Math.max(0, Math.min(this.pages.size() - 1, this.page + delta));
      this.updateButtons();
   }

   private int currentChapter() {
      return this.pages.isEmpty() ? 0 : this.pages.get(this.page).chapter();
   }

   private void updateButtons() {
      lastPage = this.page;
      if (this.previous != null) {
         this.previous.active = this.page > 0;
         this.next.active = this.page < this.pages.size() - 1;
      }

      int chapter = this.currentChapter();
      for (int i = 0; i < this.tabs.size(); i++) {
         this.tabs.get(i).active = i != chapter;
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
      if (this.pages.isEmpty()) {
         return;
      }

      Page current = this.pages.get(this.page);
      context.drawText(this.textRenderer, Text.literal(current.title()), this.left + 14, this.top + 12, 0xFF5A2E0C, false);
      String counter = (this.page + 1) + " / " + this.pages.size();
      context.drawText(this.textRenderer, counter, this.left + PANEL_WIDTH - 14 - this.textRenderer.getWidth(counter), this.top + 12, 0xFF7A6040, false);
      context.fill(this.left + 14, this.top + 23, this.left + PANEL_WIDTH - 14, this.top + 24, 0xFFB8986A);
      int y = this.top + 30;
      for (OrderedText line : current.lines()) {
         context.drawText(this.textRenderer, line, this.left + 14, y, 0xFF2B2016, false);
         y += LINE_HEIGHT;
      }
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
      super.renderBackground(context, mouseX, mouseY, delta);
      int chapter = this.currentChapter();
      // The open chapter's tab joins the page.
      int tabY = this.top + 4 + chapter * TAB_STEP;
      context.fill(this.left - TAB_WIDTH - 4, tabY - 2, this.left, tabY + TAB_HEIGHT + 2, 0xFF3B2410);
      context.fill(this.left - 2, this.top - 2, this.left + PANEL_WIDTH + 2, this.top + PANEL_HEIGHT + 2, 0xFF3B2410);
      context.fill(this.left, this.top, this.left + PANEL_WIDTH, this.top + PANEL_HEIGHT, 0xFFF3E6C4);
      context.fill(this.left + 4, this.top + 4, this.left + PANEL_WIDTH - 4, this.top + PANEL_HEIGHT - 4, 0xFFFAF1D8);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }
}
