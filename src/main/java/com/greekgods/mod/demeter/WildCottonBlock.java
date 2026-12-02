package com.greekgods.mod.demeter;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/** Naturally generating cotton bush. Breaking it gives Cotton and Cotton Seeds (loot table). */
public class WildCottonBlock extends PlantBlock {
   public static final MapCodec<WildCottonBlock> CODEC = createCodec(WildCottonBlock::new);
   private static final VoxelShape SHAPE = net.minecraft.block.Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);

   public WildCottonBlock(Settings settings) {
      super(settings);
   }

   @Override
   protected MapCodec<? extends PlantBlock> getCodec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
      return SHAPE;
   }
}
