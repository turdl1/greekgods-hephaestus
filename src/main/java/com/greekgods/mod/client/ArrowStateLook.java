package com.greekgods.mod.client;

import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/** Implemented by ArrowEntityRenderState (via mixin): the texture of the metal arrow, if any. */
public interface ArrowStateLook {
   @Nullable
   Identifier greekgods$texture();

   void greekgods$setTexture(@Nullable Identifier texture);
}
