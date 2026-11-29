package com.greekgods.mod.client;

import com.greekgods.mod.client.screen.AlloyForgeScreen;
import com.greekgods.mod.client.screen.FletchingTableScreen;
import com.greekgods.mod.client.screen.GodAltarScreen;
import com.greekgods.mod.registry.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class GreekGodsModClient implements ClientModInitializer {
   public void onInitializeClient() {
      HandledScreens.register(ModScreenHandlers.GOD_ALTAR_SCREEN_HANDLER, GodAltarScreen::new);
      HandledScreens.register(ModScreenHandlers.ALLOY_FORGE_SCREEN_HANDLER, AlloyForgeScreen::new);
      HandledScreens.register(ModScreenHandlers.FLETCHING_TABLE_SCREEN_HANDLER, FletchingTableScreen::new);
      ItemTooltipCallback.EVENT
         .register(
            (ItemTooltipCallback)(var0, var1, var2, var3) -> {
               Identifier var4 = Registries.ITEM.getId(var0.getItem());
               if (var4.getNamespace().equals("greekgods")) {
                  String var5 = var4.getPath();
                  if (var5.equals("monster_book")) {
                     var3.add(Text.translatable("greekgods.book.open"));
                  } else {
                     String var6 = null;

                     for (String var10 : new String[]{"copper", "bronze", "steel", "silver", "electrum", "iron", "diamond", "netherite"}) {
                        if (var5.startsWith(var10 + "_")) {
                           var6 = var10;
                           break;
                        }
                     }

                     if (var5.startsWith("fine_silver_")) {
                        var6 = "silver";
                     }

                     if (var6 != null) {
                        String var11 = var5.endsWith("_arrow")
                           ? "arrow"
                           : (
                              var5.endsWith("_sword") && var6.equals("copper")
                                 ? "sword"
                                 : (
                                    !var5.contains("helmet") && !var5.contains("chestplate") && !var5.contains("leggings") && !var5.contains("boots")
                                       ? (
                                          !var5.contains("sword")
                                                && !var5.contains("pickaxe")
                                                && !var5.contains("axe")
                                                && !var5.contains("shovel")
                                                && !var5.contains("hoe")
                                             ? null
                                             : "tool"
                                       )
                                       : "armor"
                                 )
                           );
                        if (var11 != null) {
                           var3.add(Text.translatable("tooltip.greekgods." + var6 + "." + var11));
                        }
                     }
                  }
               }
            }
         );
   }
}
