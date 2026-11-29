package com.greekgods.mod.fletching;

import com.greekgods.mod.progression.HephaestusPlayerData;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public final class FletchingTableBlock {
   private FletchingTableBlock() {
   }

   public static void init() {
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(var0, var1, var2, var3) -> {
               if (!var1.getBlockState(var3.getBlockPos()).isOf(Blocks.FLETCHING_TABLE)) {
                  return ActionResult.PASS;
               } else if (var1.isClient) {
                  return ActionResult.SUCCESS;
               } else if (!(var0 instanceof ServerPlayerEntity var4)) {
                  return ActionResult.SUCCESS;
               } else {
                  boolean var5 = var0.getMainHandStack().isOf(ModItems.DEBUG_TOTEM) || var0.getOffHandStack().isOf(ModItems.DEBUG_TOTEM);
                  HephaestusPlayerData var6 = PlayerProgressionSync.get(var4);
                  if (!var5 && !var6.hasFlag("fletching_table:unlocked")) {
                     var0.sendMessage(Text.translatable("greekgods.fletching_table.locked"), true);
                     return ActionResult.FAIL;
                  } else {
                     var0.openHandledScreen(
                        new SimpleNamedScreenHandlerFactory(
                           (var0x, var1x, var2x) -> new FletchingTableScreenHandler(var0x, var1x), Text.translatable("block.minecraft.fletching_table")
                        )
                     );
                     return ActionResult.SUCCESS;
                  }
               }
            }
         );
   }
}
