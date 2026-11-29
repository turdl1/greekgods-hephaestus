package com.greekgods.mod.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.IngredientPlacement;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.book.RecipeBookCategories;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.world.World;

/**
 * Alloy Forge recipe. The 3x3 grid is fully shapeless: each entry in {@code grid_ingredients} is one item
 * that may sit in any slot, and several of them may share one stack. Extra matching items stay in the grid
 * for the next craft; any item that belongs to none of the ingredients blocks the recipe.
 *
 * <p>The refining agent is optional. When {@code refining_agent} is omitted (or the count is 0) the agent slot
 * is ignored and never consumed, so a leftover agent cannot block e.g. Bronze.
 */
public record AlloyForgeRecipe(
   List<Ingredient> gridIngredients, Optional<Ingredient> refiningAgent, int refiningAgentCount, int processingTimeTicks, int fuelTicksRequired, ItemStack output
) implements Recipe<AlloyForgeRecipeInput> {
   public static final MapCodec<AlloyForgeRecipe> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Ingredient.CODEC.listOf(1, AlloyForgeRecipeInput.GRID_SIZE).fieldOf("grid_ingredients").forGetter(AlloyForgeRecipe::gridIngredients),
            Ingredient.CODEC.optionalFieldOf("refining_agent").forGetter(AlloyForgeRecipe::refiningAgent),
            Codec.INT.optionalFieldOf("refining_agent_count", 1).forGetter(AlloyForgeRecipe::refiningAgentCount),
            Codec.INT.fieldOf("processing_time_ticks").forGetter(AlloyForgeRecipe::processingTimeTicks),
            Codec.INT.optionalFieldOf("fuel_ticks_required", 0).forGetter(AlloyForgeRecipe::fuelTicksRequired),
            ItemStack.CODEC.fieldOf("output").forGetter(AlloyForgeRecipe::output)
         )
         .apply(i, AlloyForgeRecipe::new)
   );
   public static final PacketCodec<RegistryByteBuf, AlloyForgeRecipe> PACKET_CODEC = PacketCodec.tuple(
      Ingredient.PACKET_CODEC.collect(PacketCodecs.toList()),
      AlloyForgeRecipe::gridIngredients,
      PacketCodecs.optional(Ingredient.PACKET_CODEC),
      AlloyForgeRecipe::refiningAgent,
      PacketCodecs.INTEGER,
      AlloyForgeRecipe::refiningAgentCount,
      PacketCodecs.INTEGER,
      AlloyForgeRecipe::processingTimeTicks,
      PacketCodecs.INTEGER,
      AlloyForgeRecipe::fuelTicksRequired,
      ItemStack.PACKET_CODEC,
      AlloyForgeRecipe::output,
      AlloyForgeRecipe::new
   );

   public boolean usesRefiningAgent() {
      return this.refiningAgent.isPresent() && this.refiningAgentCount > 0;
   }

   @Override
   public boolean matches(AlloyForgeRecipeInput input, World world) {
      if (this.usesRefiningAgent()) {
         ItemStack agent = input.refiningAgentStack();
         if (agent.isEmpty() || !this.refiningAgent.get().test(agent) || agent.getCount() < this.refiningAgentCount) {
            return false;
         }
      }

      return this.allocate(input.gridStacks()) != null;
   }

   /**
    * Works out how many items to take from each grid slot for one craft.
    *
    * @return per-slot counts to consume, or null when the grid does not satisfy this recipe
    */
   public int[] allocate(List<ItemStack> grid) {
      for (ItemStack stack : grid) {
         if (!stack.isEmpty() && this.gridIngredients.stream().noneMatch(ing -> ing.test(stack))) {
            return null;
         }
      }

      int[] remaining = new int[grid.size()];
      for (int slot = 0; slot < grid.size(); slot++) {
         remaining[slot] = grid.get(slot).getCount();
      }

      int[] taken = new int[grid.size()];
      return this.assign(0, grid, remaining, taken) ? taken : null;
   }

   private boolean assign(int ingredientIndex, List<ItemStack> grid, int[] remaining, int[] taken) {
      if (ingredientIndex == this.gridIngredients.size()) {
         return true;
      }

      Ingredient ingredient = this.gridIngredients.get(ingredientIndex);
      for (int slot = 0; slot < grid.size(); slot++) {
         if (remaining[slot] > 0 && ingredient.test(grid.get(slot))) {
            remaining[slot]--;
            taken[slot]++;
            if (this.assign(ingredientIndex + 1, grid, remaining, taken)) {
               return true;
            }

            remaining[slot]++;
            taken[slot]--;
         }
      }

      return false;
   }

   @Override
   public ItemStack craft(AlloyForgeRecipeInput input, WrapperLookup lookup) {
      return this.output.copy();
   }

   @Override
   public boolean isIgnoredInRecipeBook() {
      return true;
   }

   @Override
   public IngredientPlacement getIngredientPlacement() {
      return IngredientPlacement.NONE;
   }

   @Override
   public RecipeSerializer<? extends Recipe<AlloyForgeRecipeInput>> getSerializer() {
      return ModRecipeTypes.ALLOY_FORGE_SERIALIZER;
   }

   @Override
   public RecipeType<? extends Recipe<AlloyForgeRecipeInput>> getType() {
      return ModRecipeTypes.ALLOY_FORGE;
   }

   @Override
   public RecipeBookCategory getRecipeBookCategory() {
      return RecipeBookCategories.CRAFTING_MISC;
   }
}
