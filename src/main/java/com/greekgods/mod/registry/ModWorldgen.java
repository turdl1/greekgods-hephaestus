package com.greekgods.mod.registry;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep.Feature;

public final class ModWorldgen {
   private ModWorldgen() {
   }

   public static void init() {
      for (String var3 : new String[]{"zinc_ore_upper", "zinc_ore_middle", "zinc_ore_small", "silver_ore", "silver_ore_lower"}) {
         RegistryKey var4 = RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of("greekgods", var3));
         BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), Feature.UNDERGROUND_ORES, var4);
      }

      RegistryKey var5 = RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of("greekgods", "ichor_ore"));
      BiomeModifications.addFeature(BiomeSelectors.foundInTheNether(), Feature.UNDERGROUND_ORES, var5);
      BiomeModifications.addFeature(
         BiomeSelectors.includeByKey(
            net.minecraft.world.biome.BiomeKeys.PLAINS,
            net.minecraft.world.biome.BiomeKeys.SUNFLOWER_PLAINS,
            net.minecraft.world.biome.BiomeKeys.SAVANNA,
            net.minecraft.world.biome.BiomeKeys.MEADOW
         ),
         Feature.VEGETAL_DECORATION,
         RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of("greekgods", "wild_cotton_patch"))
      );
   }
}
