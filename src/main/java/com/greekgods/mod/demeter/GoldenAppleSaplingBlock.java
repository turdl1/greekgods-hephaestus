package com.greekgods.mod.demeter;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

/**
 * Grows (random ticks or bone meal) into a Golden Apple Tree: an oak trunk crowned with Golden Apple Leaves.
 * It can only be planted on Ichor-Infused Soil (or Ichor Farmland).
 */
public class GoldenAppleSaplingBlock extends PlantBlock implements Fertilizable {
   public static final MapCodec<GoldenAppleSaplingBlock> CODEC = createCodec(GoldenAppleSaplingBlock::new);
   public static final IntProperty STAGE = Properties.STAGE;
   private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

   public GoldenAppleSaplingBlock(Settings settings) {
      super(settings);
      this.setDefaultState(this.stateManager.getDefaultState().with(STAGE, 0));
   }

   @Override
   protected MapCodec<? extends PlantBlock> getCodec() {
      return CODEC;
   }

   @Override
   protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
      return floor.isOf(DemeterBlocks.ICHOR_SOIL) || floor.isOf(DemeterBlocks.ICHOR_FARMLAND);
   }

   @Override
   protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
      return SHAPE;
   }

   @Override
   protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
      // Slower than an oak sapling: a substantial reward.
      if (world.getLightLevel(pos.up()) >= 9 && random.nextInt(12) == 0) {
         this.advance(world, pos, state, random);
      }
   }

   private void advance(ServerWorld world, BlockPos pos, BlockState state, Random random) {
      if (state.get(STAGE) == 0) {
         world.setBlockState(pos, state.with(STAGE, 1), Block.NO_REDRAW);
      } else {
         growTree(world, pos, random);
      }
   }

   public static boolean growTree(ServerWorld world, BlockPos pos, Random random) {
      int height = 4 + random.nextInt(2);
      for (int y = 1; y <= height + 1; y++) {
         if (!world.getBlockState(pos.up(y)).isReplaceable()) {
            return false;
         }
      }

      BlockState leaves = DemeterBlocks.GOLDEN_APPLE_LEAVES.getDefaultState();
      int top = height;
      for (int dy = top - 2; dy <= top + 1; dy++) {
         int radius = dy >= top ? 1 : 2;
         for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
               if (radius == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2 && random.nextBoolean()) {
                  continue;
               }

               if (dy == top + 1 && Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                  continue;
               }

               BlockPos leafPos = pos.add(dx, dy, dz);
               if (world.getBlockState(leafPos).isReplaceable() || world.getBlockState(leafPos).isIn(net.minecraft.registry.tag.BlockTags.LEAVES)) {
                  world.setBlockState(leafPos, leaves.with(GoldenAppleLeavesBlock.AGE, 0), Block.NOTIFY_ALL);
               }
            }
         }
      }

      for (int y = 0; y < height; y++) {
         world.setBlockState(pos.up(y), Blocks.OAK_LOG.getDefaultState(), Block.NOTIFY_ALL);
      }

      world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.0F, 1.4F);
      return true;
   }

   @Override
   public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state) {
      return true;
   }

   @Override
   public boolean canGrow(World world, Random random, BlockPos pos, BlockState state) {
      return random.nextFloat() < 0.3F;
   }

   @Override
   public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
      this.advance(world, pos, state, random);
   }

   @Override
   protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
      builder.add(STAGE);
   }
}
