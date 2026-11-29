package com.greekgods.mod.registry;

import com.greekgods.mod.altar.GodAltarScreenHandler;
import com.greekgods.mod.fletching.FletchingTableScreenHandler;
import com.greekgods.mod.forge.AlloyForgeScreenHandler;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.ScreenHandlerType.Factory;
import net.minecraft.util.Identifier;

public final class ModScreenHandlers {
   public static final ScreenHandlerType<GodAltarScreenHandler> GOD_ALTAR_SCREEN_HANDLER = register(
      "god_altar", (var0, var1) -> new GodAltarScreenHandler(var0, var1, new SimpleInventory(12), null)
   );
   public static final ScreenHandlerType<AlloyForgeScreenHandler> ALLOY_FORGE_SCREEN_HANDLER = register(
      "alloy_forge", (var0, var1) -> new AlloyForgeScreenHandler(var0, var1, new SimpleInventory(12), emptyProperties(4))
   );
   public static final ScreenHandlerType<FletchingTableScreenHandler> FLETCHING_TABLE_SCREEN_HANDLER = register(
      "fletching_table", (var0, var1) -> new FletchingTableScreenHandler(var0, var1)
   );

   private ModScreenHandlers() {
   }

   private static PropertyDelegate emptyProperties(final int var0) {
      return new PropertyDelegate() {
         private final int[] values = new int[var0];

         @Override
         public int get(int index) {
            return this.values[index];
         }

         @Override
         public void set(int index, int value) {
            this.values[index] = value;
         }

         @Override
         public int size() {
            return this.values.length;
         }
      };
   }

   private static <T extends ScreenHandler> ScreenHandlerType<T> register(String var0, Factory<T> var1) {
      return Registry.register(Registries.SCREEN_HANDLER, Identifier.of("greekgods", var0), new ScreenHandlerType<>(var1, FeatureFlags.VANILLA_FEATURES));
   }

   public static void init() {
   }
}
