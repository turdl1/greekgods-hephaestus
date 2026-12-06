package com.greekgods.mod.mixin.client;

import com.greekgods.mod.client.ArrowStateLook;
import com.greekgods.mod.items.ArrowLook;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.render.entity.ArrowEntityRenderer;
import net.minecraft.client.render.entity.state.ArrowEntityRenderState;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Metal arrows in flight use their own texture (greekgods:textures/entity/projectiles/<arrow>.png). */
@Mixin(ArrowEntityRenderer.class)
public abstract class ArrowEntityRendererMixin {
   @Unique
   private static final Map<Integer, Identifier> GREEKGODS_TEXTURES = new HashMap<>();

   @Inject(method = "updateRenderState(Lnet/minecraft/entity/projectile/ArrowEntity;Lnet/minecraft/client/render/entity/state/ArrowEntityRenderState;F)V", at = @At("TAIL"))
   private void greekgods$look(ArrowEntity arrow, ArrowEntityRenderState state, float tickDelta, CallbackInfo ci) {
      int raw = ((ArrowLook)arrow).greekgods$arrowItem();
      ((ArrowStateLook)state).greekgods$setTexture(raw < 0 ? null : GREEKGODS_TEXTURES.computeIfAbsent(raw, id -> {
         Identifier item = Registries.ITEM.getId(Registries.ITEM.get(id));
         return Identifier.of(item.getNamespace(), "textures/entity/projectiles/" + item.getPath() + ".png");
      }));
   }

   @Inject(method = "getTexture(Lnet/minecraft/client/render/entity/state/ArrowEntityRenderState;)Lnet/minecraft/util/Identifier;", at = @At("HEAD"), cancellable = true)
   private void greekgods$texture(ArrowEntityRenderState state, CallbackInfoReturnable<Identifier> cir) {
      Identifier texture = ((ArrowStateLook)state).greekgods$texture();
      if (texture != null && !state.tipped) {
         cir.setReturnValue(texture);
      }
   }
}
