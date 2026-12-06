package com.greekgods.mod.gametest.mixin;

import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Test runs only: no sound is ever played. */
@Mixin(SoundManager.class)
public abstract class SilentSoundMixin {
   @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
   private void greekgodsTest$mute(SoundInstance sound, CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V", at = @At("HEAD"), cancellable = true)
   private void greekgodsTest$muteDelayed(SoundInstance sound, int delay, CallbackInfo ci) {
      ci.cancel();
   }
}
