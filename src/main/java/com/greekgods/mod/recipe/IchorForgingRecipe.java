package com.greekgods.mod.recipe;

import com.greekgods.mod.equipment.IchorForging;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.IngredientPlacement;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.recipe.display.SmithingRecipeDisplay;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

/** Smithing Table: Ichor Forging Template + any tool, weapon or armor piece + Ichor. Keeps everything, doubles durability, nether-red name. */
public class IchorForgingRecipe implements SmithingRecipe {
   public static final MapCodec<IchorForgingRecipe> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Ingredient.CODEC.optionalFieldOf("template").forGetter(r -> r.template),
            Ingredient.CODEC.optionalFieldOf("base").forGetter(r -> r.base),
            Ingredient.CODEC.optionalFieldOf("addition").forGetter(r -> r.addition)
         )
         .apply(instance, IchorForgingRecipe::new)
   );
   public static final PacketCodec<RegistryByteBuf, IchorForgingRecipe> PACKET_CODEC = PacketCodec.tuple(
      Ingredient.OPTIONAL_PACKET_CODEC,
      r -> r.template,
      Ingredient.OPTIONAL_PACKET_CODEC,
      r -> r.base,
      Ingredient.OPTIONAL_PACKET_CODEC,
      r -> r.addition,
      IchorForgingRecipe::new
   );
   public static final RecipeSerializer<IchorForgingRecipe> SERIALIZER = new RecipeSerializer<>() {
      @Override
      public MapCodec<IchorForgingRecipe> codec() {
         return CODEC;
      }

      @Override
      public PacketCodec<RegistryByteBuf, IchorForgingRecipe> packetCodec() {
         return PACKET_CODEC;
      }
   };
   final Optional<Ingredient> template;
   final Optional<Ingredient> base;
   final Optional<Ingredient> addition;
   private IngredientPlacement placement;

   public IchorForgingRecipe(Optional<Ingredient> template, Optional<Ingredient> base, Optional<Ingredient> addition) {
      this.template = template;
      this.base = base;
      this.addition = addition;
   }

   @Override
   public boolean matches(SmithingRecipeInput input, World world) {
      return SmithingRecipe.super.matches(input, world) && input.base().isDamageable() && !IchorForging.isForged(input.base());
   }

   @Override
   public ItemStack craft(SmithingRecipeInput input, RegistryWrapper.WrapperLookup registries) {
      return IchorForging.forge(input.base());
   }

   @Override
   public Optional<Ingredient> template() {
      return this.template;
   }

   @Override
   public Optional<Ingredient> base() {
      return this.base;
   }

   @Override
   public Optional<Ingredient> addition() {
      return this.addition;
   }

   @Override
   public RecipeSerializer<IchorForgingRecipe> getSerializer() {
      return SERIALIZER;
   }

   @Override
   public IngredientPlacement getIngredientPlacement() {
      if (this.placement == null) {
         this.placement = IngredientPlacement.forMultipleSlots(List.of(this.template, this.base, this.addition));
      }

      return this.placement;
   }

   @Override
   public List<RecipeDisplay> getDisplays() {
      return List.of(
         new SmithingRecipeDisplay(
            Ingredient.toDisplay(this.template),
            Ingredient.toDisplay(this.base),
            Ingredient.toDisplay(this.addition),
            Ingredient.toDisplay(this.base),
            new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)
         )
      );
   }
}
