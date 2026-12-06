package com.greekgods.mod.mixin.client;

import com.greekgods.mod.client.ArrowStateLook;
import net.minecraft.client.render.entity.state.ArrowEntityRenderState;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ArrowEntityRenderState.class)
public abstract class ArrowEntityRenderStateMixin implements ArrowStateLook {
   @Unique
   private Identifier greekgods$texture;

   @Override
   public Identifier greekgods$texture() {
      return this.greekgods$texture;
   }

   @Override
   public void greekgods$setTexture(Identifier texture) {
      this.greekgods$texture = texture;
   }
}
