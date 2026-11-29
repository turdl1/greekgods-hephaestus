package com.greekgods.mod.recipe;

import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.RecipeInput;

public record AlloyForgeRecipeInput(List<ItemStack> gridStacks, ItemStack refiningAgentStack) implements RecipeInput {
   public static final int GRID_SIZE = 9;

   @Override
   public ItemStack getStackInSlot(int slot) {
      return slot < this.gridStacks.size() ? this.gridStacks.get(slot) : this.refiningAgentStack;
   }

   @Override
   public int size() {
      return this.gridStacks.size() + 1;
   }
}
