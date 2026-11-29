package com.greekgods.mod.items;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Right-click opens the Monster Book reference screen (client side only). */
public class MonsterBookItem extends Item {
   public MonsterBookItem(Settings settings) {
      super(settings);
   }

   @Override
   public ActionResult use(World world, PlayerEntity user, Hand hand) {
      if (world.isClient) {
         // world.isClient is never true on a dedicated server, so the client class is never loaded there.
         com.greekgods.mod.client.ClientHooks.openMonsterBook();
      }

      return ActionResult.SUCCESS;
   }
}
