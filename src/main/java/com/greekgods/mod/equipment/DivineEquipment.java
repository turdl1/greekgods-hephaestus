package com.greekgods.mod.equipment;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.ServerRecipeManager;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DivineEquipment {
   private DivineEquipment() {
   }

   /**
    * Hephaestus divine pickaxe: the block's normal drops (respecting Fortune and Silk Touch) come out
    * already smelted. Returns true when it handled the break itself, so the caller cancels the vanilla break.
    */
   public static boolean breakWithSmeltedDrops(ServerWorld world, BlockPos pos, BlockState state, BlockEntity blockEntity, PlayerEntity player) {
      ItemStack tool = player.getMainHandStack();
      if (!player.canHarvest(state)) {
         return false;
      }

      List<ItemStack> drops = Block.getDroppedStacks(state, world, pos, blockEntity, player, tool);
      List<ItemStack> smelted = new ArrayList<>();
      boolean anySmelted = false;
      for (ItemStack drop : drops) {
         Optional<ItemStack> result = smelt(world, drop);
         if (result.isPresent()) {
            ItemStack out = result.get().copyWithCount(result.get().getCount() * drop.getCount());
            smelted.add(out);
            anySmelted = true;
         } else {
            smelted.add(drop);
         }
      }

      if (!anySmelted) {
         return false;
      }

      ItemStack toolBefore = tool.copy();
      world.breakBlock(pos, false, player);
      state.onStacksDropped(world, pos, tool, true);
      tool.postMine(world, state, pos, player);
      for (ItemStack stack : smelted) {
         Block.dropStack(world, pos, stack);
      }

      player.incrementStat(net.minecraft.stat.Stats.MINED.getOrCreateStat(state.getBlock()));
      player.addExhaustion(0.005F);
      if (tool.isEmpty() && !toolBefore.isEmpty()) {
         player.onEquipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, toolBefore, ItemStack.EMPTY);
      }

      return true;
   }

   private static Optional<ItemStack> smelt(ServerWorld world, ItemStack input) {
      ServerRecipeManager recipes = world.getRecipeManager();
      SingleStackRecipeInput recipeInput = new SingleStackRecipeInput(input);
      Optional<ItemStack> smelted = recipes.getFirstMatch(RecipeType.SMELTING, recipeInput, world)
         .map(entry -> entry.value().craft(recipeInput, world.getRegistryManager()));
      if (smelted.isEmpty()) {
         smelted = recipes.getFirstMatch(RecipeType.BLASTING, recipeInput, world)
            .map(entry -> entry.value().craft(recipeInput, world.getRegistryManager()));
      }

      return smelted.filter(stack -> !stack.isEmpty());
   }
}
