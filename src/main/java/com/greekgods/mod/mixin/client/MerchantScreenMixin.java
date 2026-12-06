package com.greekgods.mod.mixin.client;

import com.greekgods.mod.market.Market;
import com.greekgods.mod.market.MarketHolder;
import com.greekgods.mod.market.MarketInventory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the market strip under the villager trade screen: a sell slot, the Emerald it pays, and the buy offers. */
@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends HandledScreen<MerchantScreenHandler> {
   @Unique
   private static final int VANILLA_HEIGHT = 166;
   @Unique
   private static final int STRIP_HEIGHT = 50;
   @Unique
   private static final int OFFERS_X = 100;
   @Unique
   private static final int OFFER_STEP = 22;
   @Unique
   private static final int OFFERS_SHOWN = 7;
   @Unique
   private static final Identifier ARROW = Identifier.ofVanilla("container/villager/trade_arrow");
   @Unique
   private static final Identifier ARROW_REFUSED = Identifier.ofVanilla("container/villager/trade_arrow_out_of_stock");
   @Unique
   private final List<ButtonWidget> greekgods$offerButtons = new ArrayList<>();
   @Unique
   private int greekgods$page;
   @Unique
   private ButtonWidget greekgods$prev;
   @Unique
   private ButtonWidget greekgods$next;

   private MerchantScreenMixin(MerchantScreenHandler handler, PlayerInventory inventory, Text title) {
      super(handler, inventory, title);
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void greekgods$taller(MerchantScreenHandler handler, PlayerInventory inventory, Text title, CallbackInfo ci) {
      this.backgroundHeight = VANILLA_HEIGHT + STRIP_HEIGHT;
   }

   @ModifyArg(
      method = "drawBackground",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIFFIIII)V",
         ordinal = 0
      ),
      index = 7
   )
   private int greekgods$vanillaPanelHeight(int height) {
      return VANILLA_HEIGHT;
   }

   @Unique
   private MarketHolder greekgods$holder() {
      return (MarketHolder)this.handler;
   }

   @Inject(method = "init", at = @At("RETURN"))
   private void greekgods$marketButtons(CallbackInfo ci) {
      this.greekgods$offerButtons.clear();
      for (int i = 0; i < OFFERS_SHOWN; i++) {
         final int slot = i;
         ButtonWidget button = ButtonWidget.builder(Text.empty(), b -> this.greekgods$buy(slot))
            .dimensions(this.x + OFFERS_X + i * OFFER_STEP, this.y + VANILLA_HEIGHT + 18, 20, 20)
            .build();
         this.greekgods$offerButtons.add(this.addDrawableChild(button));
      }

      this.greekgods$prev = this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> this.greekgods$page--)
         .dimensions(this.x + OFFERS_X - 12, this.y + VANILLA_HEIGHT + 20, 10, 16).build());
      this.greekgods$next = this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> this.greekgods$page++)
         .dimensions(this.x + OFFERS_X + OFFERS_SHOWN * OFFER_STEP, this.y + VANILLA_HEIGHT + 20, 10, 16).build());
   }

   @Unique
   private void greekgods$buy(int slot) {
      int index = this.greekgods$page * OFFERS_SHOWN + slot;
      if (this.client != null && this.client.interactionManager != null) {
         this.client.interactionManager.clickButton(this.handler.syncId, MarketHolder.BUY_BUTTON + index);
      }
   }

   @Inject(method = "drawBackground", at = @At("TAIL"))
   private void greekgods$drawMarket(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
      int left = this.x;
      int top = this.y + VANILLA_HEIGHT - 3;
      int right = this.x + this.backgroundWidth;
      int bottom = this.y + this.backgroundHeight;
      context.fill(left, top, right, bottom, 0xFFC6C6C6);
      context.fill(left, top, left + 2, bottom, 0xFFFFFFFF);
      context.fill(left, bottom - 2, right, bottom, 0xFF555555);
      context.fill(right - 2, top, right, bottom, 0xFF555555);
      context.fill(left + 4, top + 1, right - 4, top + 2, 0xFF8B8B8B);

      int profession = this.greekgods$holder().greekgods$profession();
      context.drawText(this.textRenderer, Text.literal("Sell"), left + 8, top + 6, 0xFF404040, false);
      context.drawText(this.textRenderer, Text.literal(profession == 0 ? "Buy" : "Buy from the " + Market.name(profession)), left + OFFERS_X, top + 6, 0xFF404040, false);
      for (int slotX : new int[]{MarketHolder.SELL_SLOT_X, MarketHolder.OUTPUT_SLOT_X}) {
         int fx = left + slotX - 1;
         int fy = this.y + MarketHolder.SLOT_Y - 1;
         context.fill(fx, fy, fx + 18, fy + 18, 0xFF373737);
         context.fill(fx + 1, fy + 1, fx + 18, fy + 18, 0xFFFFFFFF);
         context.fill(fx + 1, fy + 1, fx + 17, fy + 17, 0xFF8B8B8B);
      }

      MarketInventory market = (MarketInventory)this.greekgods$holder().greekgods$market();
      ItemStack offered = market.getStack(0);
      boolean refused = !offered.isEmpty() && market.needed() == 0;
      int arrowX = left + 46;
      int arrowY = this.y + MarketHolder.SLOT_Y + 4;
      context.drawGuiTexture(RenderLayer::getGuiTextured, refused ? ARROW_REFUSED : ARROW, arrowX, arrowY, 10, 9);
      if (!offered.isEmpty() && !refused) {
         String cost = market.needed() + ":1";
         context.drawText(this.textRenderer, cost, arrowX + 5 - this.textRenderer.getWidth(cost) / 2, arrowY + 11, 0xFF2E6B2E, false);
      }

      if (offered.isEmpty()) {
         context.drawText(this.textRenderer, Text.literal("1").formatted(Formatting.GRAY), left + MarketHolder.OUTPUT_SLOT_X + 18, this.y + MarketHolder.SLOT_Y + 9, 0xFF707070, false);
      }

      // Offers
      List<Market.Offer> offers = Market.offers(profession);
      int pages = Math.max(1, (offers.size() + OFFERS_SHOWN - 1) / OFFERS_SHOWN);
      this.greekgods$page = Math.floorMod(this.greekgods$page, pages);
      this.greekgods$prev.visible = pages > 1;
      this.greekgods$next.visible = pages > 1;
      for (int i = 0; i < OFFERS_SHOWN; i++) {
         int index = this.greekgods$page * OFFERS_SHOWN + i;
         ButtonWidget button = this.greekgods$offerButtons.get(i);
         button.visible = index < offers.size();
         if (button.visible) {
            Market.Offer offer = offers.get(index);
            button.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.literal(
               offer.stack().getCount() + " " + offer.stack().getName().getString() + " for " + offer.price() + " Emerald" + (offer.price() == 1 ? "" : "s")
            )));
         }
      }
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void greekgods$marketOverlay(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      int profession = this.greekgods$holder().greekgods$profession();
      List<Market.Offer> offers = Market.offers(profession);
      for (int i = 0; i < OFFERS_SHOWN; i++) {
         int index = this.greekgods$page * OFFERS_SHOWN + i;
         ButtonWidget button = this.greekgods$offerButtons.get(i);
         if (index < offers.size() && button.visible) {
            Market.Offer offer = offers.get(index);
            context.drawItem(offer.stack(), button.getX() + 2, button.getY() + 2);
            context.drawStackOverlay(this.textRenderer, offer.stack(), button.getX() + 2, button.getY() + 2);
            String price = Integer.toString(offer.price());
            context.drawText(this.textRenderer, price, button.getX() + 10 - this.textRenderer.getWidth(price) / 2, button.getY() + 21, 0xFF1E7A35, false);
         }
      }

      MarketInventory market = (MarketInventory)this.greekgods$holder().greekgods$market();
      ItemStack offered = market.getStack(0);
      int arrowX = this.x + 40;
      int arrowY = this.y + MarketHolder.SLOT_Y;
      if (!offered.isEmpty() && market.needed() == 0 && mouseX >= arrowX && mouseX < arrowX + 22 && mouseY >= arrowY && mouseY < arrowY + 18) {
         Market.Value value = Market.value(offered);
         Text tip = value == null
            ? Text.literal("No villager buys this").formatted(Formatting.RED)
            : Text.literal("Find a " + Market.name(value.profession()) + " instead").formatted(Formatting.RED);
         context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
      } else if (offered.isEmpty() && mouseX >= this.x + MarketHolder.SELL_SLOT_X && mouseX < this.x + MarketHolder.SELL_SLOT_X + 16
         && mouseY >= arrowY && mouseY < arrowY + 16 && this.handler.getCursorStack().isEmpty()) {
         context.drawTooltip(this.textRenderer, Text.literal("Put items here to sell them for Emeralds"), mouseX, mouseY);
      }
   }
}
