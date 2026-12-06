package com.greekgods.mod.forge;

import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModBlocks;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.util.PlayerProgressionSync;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.AbstractBlock.Settings;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AlloyForgeBlock extends BlockWithEntity {
   private static final MapCodec<AlloyForgeBlock> CODEC = createCodec(AlloyForgeBlock::new);

   public static final net.minecraft.state.property.EnumProperty<net.minecraft.util.math.Direction> FACING = net.minecraft.state.property.Properties.HORIZONTAL_FACING;

   public AlloyForgeBlock(Settings var1) {
      super(var1);
      this.setDefaultState(this.getDefaultState().with(FACING, net.minecraft.util.math.Direction.NORTH));
   }

   @Override
   protected void appendProperties(net.minecraft.state.StateManager.Builder<net.minecraft.block.Block, BlockState> builder) {
      builder.add(FACING);
   }

   @Override
   public BlockState getPlacementState(net.minecraft.item.ItemPlacementContext ctx) {
      return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
   }

   @Override
   protected MapCodec<? extends BlockWithEntity> getCodec() {
      return CODEC;
   }

   @Override
   protected BlockRenderType getRenderType(BlockState state) {
      return BlockRenderType.MODEL;
   }

   @Override
   public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
      return new AlloyForgeBlockEntity(pos, state);
   }

   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
      return world.isClient ? null : validateTicker(type, ModBlocks.ALLOY_FORGE_BLOCK_ENTITY, AlloyForgeBlockEntity::tick);
   }

   @Override
   protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
      if (!world.isClient) {
         if (!ModItems.DEBUG_TOTEM.equals(player.getMainHandStack().getItem())
            && !ModItems.DEBUG_TOTEM.equals(player.getOffHandStack().getItem())
            && player instanceof ServerPlayerEntity var6) {
            GodPlayerData var7 = PlayerProgressionSync.get(var6);
            if (!var7.hasFlag("alloy_forge:unlocked")) {
               player.sendMessage(Text.translatable("greekgods.alloy_forge.locked"), true);
               return ActionResult.FAIL;
            }
         }

         if (world.getBlockEntity(pos) instanceof AlloyForgeBlockEntity var8) {
            player.openHandledScreen(var8);
         }
      }

      return ActionResult.SUCCESS;
   }
}
