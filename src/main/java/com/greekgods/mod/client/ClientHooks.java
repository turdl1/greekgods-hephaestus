package com.greekgods.mod.client;

import com.greekgods.mod.client.screen.MonsterBookScreen;
import net.minecraft.client.MinecraftClient;

/** Client-only entry points called from common code behind a world.isClient check. */
public final class ClientHooks {
   private ClientHooks() {
   }

   public static void openMonsterBook() {
      MinecraftClient.getInstance().setScreen(new MonsterBookScreen());
   }
}
