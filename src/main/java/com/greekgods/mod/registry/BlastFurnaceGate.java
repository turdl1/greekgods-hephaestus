package com.greekgods.mod.registry;

import com.greekgods.mod.util.PlayerProgressionSync;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

/**
 * The mod uses Minecraft's own Blast Furnace (its recipe is changed to Bronze in
 * data/minecraft/recipe/blast_furnace.json). Opening it still requires Hephaestus Level 2.
 */
public final class BlastFurnaceGate {
   public static final String FLAG = "blast_furnace:unlocked";

   private BlastFurnaceGate() {
   }

   public static void init() {
      UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
         if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) {
            return ActionResult.PASS;
         }

         if (!world.getBlockState(hit.getBlockPos()).isOf(Blocks.BLAST_FURNACE)) {
            return ActionResult.PASS;
         }

         if (player.shouldCancelInteraction() && !player.getStackInHand(hand).isEmpty()) {
            return ActionResult.PASS;
         }

         boolean debug = player.getMainHandStack().isOf(ModItems.DEBUG_TOTEM) || player.getOffHandStack().isOf(ModItems.DEBUG_TOTEM);
         if (!debug && !PlayerProgressionSync.get(serverPlayer).hasFlag(FLAG)) {
            player.sendMessage(Text.translatable("greekgods.blast_furnace.locked"), true);
            return ActionResult.FAIL;
         }

         return ActionResult.PASS;
      });
   }
}
