package com.greekgods.mod.mixin.client;

import com.greekgods.mod.client.ClientGodData;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Poseidon's Deep Domain: the absorption hearts granted by water are drawn as plain blue hearts. */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
   @Unique
   private int greekgods$absorbingDrawn;
   @Unique
   private int greekgods$absorbingTotal;

   @Inject(method = "renderHealthBar", at = @At("HEAD"))
   private void greekgods$countHearts(
      DrawContext context, PlayerEntity player, int x, int y, int lines, int regeneratingHeartIndex, float maxHealth, int lastHealth, int health,
      int absorption, boolean blinking, CallbackInfo ci
   ) {
      this.greekgods$absorbingDrawn = 0;
      this.greekgods$absorbingTotal = MathHelper.ceil(absorption / 2.0);
   }

   @Redirect(
      method = "renderHealthBar",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/InGameHud;drawHeart(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/gui/hud/InGameHud$HeartType;IIZZZ)V",
         ordinal = 1
      )
   )
   private void greekgods$blueHeart(InGameHud hud, DrawContext context, InGameHud.HeartType type, int x, int y, boolean hardcore, boolean blinking, boolean half) {
      int drawn = this.greekgods$absorbingDrawn++;
      if (type == InGameHud.HeartType.ABSORBING && drawn >= this.greekgods$absorbingTotal - ClientGodData.blueHearts()) {
         String name = "hud/heart/blue_" + (hardcore ? "hardcore_" : "") + (half ? "half" : "full") + (blinking ? "_blinking" : "");
         context.drawGuiTexture(RenderLayer::getGuiTextured, Identifier.of("greekgods", name), x, y, 9, 9);
         return;
      }

      context.drawGuiTexture(RenderLayer::getGuiTextured, type.getTexture(hardcore, half, blinking), x, y, 9, 9);
   }
}
