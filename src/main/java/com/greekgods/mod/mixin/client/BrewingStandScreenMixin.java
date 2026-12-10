package com.greekgods.mod.mixin.client;

import com.greekgods.mod.brewing.BrewingStandHooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the byproduct slot frame and explains it. */
@Mixin(BrewingStandScreen.class)
public abstract class BrewingStandScreenMixin extends HandledScreen<BrewingStandScreenHandler> {
   private BrewingStandScreenMixin(BrewingStandScreenHandler handler, PlayerInventory inventory, Text title) {
      super(handler, inventory, title);
   }

   @Inject(method = "drawBackground", at = @At("TAIL"))
   private void greekgods$byproductFrame(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
      int x = this.x + BrewingStandHooks.BYPRODUCT_X - 1;
      int y = this.y + BrewingStandHooks.BYPRODUCT_Y - 1;
      context.fill(x, y, x + 18, y + 18, 0xFF373737);
      context.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
      context.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
      // The slot starts empty: it only works with a Glass Bottle you put in yourself (no ghost bottle is drawn).
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void greekgods$byproductTip(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      int x = this.x + BrewingStandHooks.BYPRODUCT_X;
      int y = this.y + BrewingStandHooks.BYPRODUCT_Y;
      Slot slot = this.handler.slots.size() > 41 ? this.handler.slots.get(41) : null;
      if (slot != null && !slot.hasStack() && this.handler.getCursorStack().isEmpty() && mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
         context.drawTooltip(this.textRenderer, java.util.List.of(Text.literal("Byproduct slot (empty)"), Text.literal("Put a Glass Bottle here before brewing:").formatted(net.minecraft.util.Formatting.GRAY), Text.literal("it fills with Aqua Fortis when the brew finishes.").formatted(net.minecraft.util.Formatting.GRAY)), mouseX, mouseY);
      }
   }
}
