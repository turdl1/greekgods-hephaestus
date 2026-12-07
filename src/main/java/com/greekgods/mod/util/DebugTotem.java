package com.greekgods.mod.util;

import com.greekgods.mod.registry.ModItems;
import net.minecraft.entity.player.PlayerEntity;

/** The creative-only Debug Totem: held in either hand it skips altar costs, unlock checks and every power cooldown, and shows damage numbers. */
public final class DebugTotem {
   private DebugTotem() {
   }

   public static boolean isHolding(PlayerEntity player) {
      return player != null && (player.getMainHandStack().isOf(ModItems.DEBUG_TOTEM) || player.getOffHandStack().isOf(ModItems.DEBUG_TOTEM));
   }
}
