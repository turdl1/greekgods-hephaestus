package com.greekgods.mod.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ModSounds {
   public static final SoundEvent GOD_ALTAR_BLESSING_COMPLETE = register("block.god_altar.blessing_complete");

   private ModSounds() {
   }

   private static SoundEvent register(String var0) {
      Identifier var1 = Identifier.of("greekgods", var0);
      return Registry.register(Registries.SOUND_EVENT, var1, SoundEvent.of(var1));
   }

   public static void init() {
   }
}
