package com.greekgods.mod.demeter;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * Leaves of the Golden Apple Tree. They never decay, ripen through ages 0-3 on random ticks (about 15-25 minutes per fruit)
 * and drop a Golden Apple when a ripe leaf is right-clicked.
 */
public class GoldenAppleLeavesBlock extends Block {
   public static final MapCodec<GoldenAppleLeavesBlock> CODEC = createCodec(GoldenAppleLeavesBlock::new);
   public static final IntProperty AGE = Properties.AGE_3;
   public static final int RIPE = 3;

   public GoldenAppleLeavesBlock(Settings settings) {
      super(settings);
      this.setDefaultState(this.stateManager.getDefaultState().with(AGE, 0));
   }

   @Override
   protected MapCodec<? extends Block> getCodec() {
      return CODEC;
   }

   @Override
   protected boolean hasRandomTicks(BlockState state) {
      return state.get(AGE) < RIPE;
   }

   @Override
   protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
      if (state.get(AGE) < RIPE && random.nextInt(5) == 0) {
         world.setBlockState(pos, state.with(AGE, state.get(AGE) + 1), Block.NOTIFY_LISTENERS);
      }
   }

   @Override
   protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
      if (state.get(AGE) < RIPE) {
         return ActionResult.PASS;
      }

      if (!world.isClient) {
         Block.dropStack(world, pos, hit.getSide(), new ItemStack(Items.GOLDEN_APPLE));
         world.setBlockState(pos, state.with(AGE, 0), Block.NOTIFY_LISTENERS);
         world.playSound(null, pos, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PICK_BERRIES, SoundCategory.BLOCKS, 1.0F, 1.2F);
      }

      return ActionResult.SUCCESS;
   }

   @Override
   protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
      builder.add(AGE);
   }
}
