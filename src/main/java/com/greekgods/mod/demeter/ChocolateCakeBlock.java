package com.greekgods.mod.demeter;

import com.greekgods.mod.registry.ModEffects;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.CakeBlock;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A cake whose slices give Restoration II and Absorption I. Candles cannot be placed on it. */
public class ChocolateCakeBlock extends CakeBlock {
   public static final MapCodec<CakeBlock> CODEC = createCodec(ChocolateCakeBlock::new);

   public ChocolateCakeBlock(Settings settings) {
      super(settings);
   }

   @Override
   public MapCodec<CakeBlock> getCodec() {
      return CODEC;
   }

   @Override
   protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
      return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
   }

   @Override
   protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
      boolean canEat = player.canConsume(false);
      ActionResult result = super.onUse(state, world, pos, player, hit);
      if (!world.isClient && canEat && result.isAccepted()) {
         player.addStatusEffect(new StatusEffectInstance(ModEffects.RESTORATION, 1, 1));
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 0));
      }

      return result;
   }
}
