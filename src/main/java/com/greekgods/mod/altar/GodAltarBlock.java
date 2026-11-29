package com.greekgods.mod.altar;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.AbstractBlock.Settings;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GodAltarBlock extends Block implements BlockEntityProvider {
   public GodAltarBlock(Settings var1) {
      super(var1);
   }

   @Override
   public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
      return new GodAltarBlockEntity(pos, state);
   }

   @Override
   protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
      if (!world.isClient && world.getBlockEntity(pos) instanceof GodAltarBlockEntity var6) {
         player.openHandledScreen(var6);
      }

      return ActionResult.SUCCESS;
   }
}
