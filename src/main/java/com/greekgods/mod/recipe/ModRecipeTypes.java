package com.greekgods.mod.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModRecipeTypes {
   public static final RecipeType<AlloyForgeRecipe> ALLOY_FORGE = register("alloy_forging");
   public static final RecipeSerializer<AlloyForgeRecipe> ALLOY_FORGE_SERIALIZER = Registry.register(
      Registries.RECIPE_SERIALIZER, Identifier.of("greekgods", "alloy_forging"), new RecipeSerializer<AlloyForgeRecipe>() {
         @Override
         public MapCodec<AlloyForgeRecipe> codec() {
            return AlloyForgeRecipe.CODEC;
         }

         @Override
         public PacketCodec<RegistryByteBuf, AlloyForgeRecipe> packetCodec() {
            return AlloyForgeRecipe.PACKET_CODEC;
         }
      }
   );

   private ModRecipeTypes() {
   }

   private static <T extends Recipe<?>> RecipeType<T> register(final String var0) {
      return Registry.register(Registries.RECIPE_TYPE, Identifier.of("greekgods", var0), new RecipeType<T>() {
         @Override
         public String toString() {
            return "greekgods:" + var0;
         }
      });
   }

   public static void init() {
      net.minecraft.registry.Registry.register(
         net.minecraft.registry.Registries.RECIPE_SERIALIZER, Identifier.of("greekgods", "ichor_forging"), IchorForgingRecipe.SERIALIZER
      );
   }
}
