package com.greekgods.mod.gametest.mixin;

import net.minecraft.client.option.GameOptions;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Test runs only: master volume 0, and the hidden (unfocused) window never pauses the game. */
@Mixin(GameOptions.class)
public abstract class QuietOptionsMixin {
   @Inject(method = "load", at = @At("TAIL"))
   private void greekgodsTest$quiet(CallbackInfo ci) {
      GameOptions options = (GameOptions)(Object)this;
      options.pauseOnLostFocus = false;
      options.getSoundVolumeOption(SoundCategory.MASTER).setValue(0.0);
   }
}
