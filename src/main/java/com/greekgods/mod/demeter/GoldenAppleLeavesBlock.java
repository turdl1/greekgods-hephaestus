package com.greekgods.mod.demeter;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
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
 * Leaves of the Golden Apple Tree. They decay like oak leaves and drop Golden Apples exactly as rarely as oak leaves drop
 * apples (ripeness does not change that). They ripen slowly through ages 0-3 on random ticks, and a ripe leaf can be
 * picked by right-clicking it.
 */
public class GoldenAppleLeavesBlock extends LeavesBlock {
   public static final MapCodec<GoldenAppleLeavesBlock> CODEC = createCodec(GoldenAppleLeavesBlock::new);
   public static final IntProperty AGE = Properties.AGE_3;
   public static final int RIPE = 3;
   /** One in this many random ticks moves a leaf one ripeness stage on. */
   public static final int RIPEN_CHANCE = 35;

   public GoldenAppleLeavesBlock(Settings settings) {
      super(settings);
      this.setDefaultState(this.getDefaultState().with(AGE, 0));
   }

   @Override
   public MapCodec<? extends LeavesBlock> getCodec() {
      return CODEC;
   }

   @Override
   protected boolean hasRandomTicks(BlockState state) {
      return state.get(AGE) < RIPE || super.hasRandomTicks(state);
   }

   @Override
   protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
      if (this.shouldDecay(state)) {
         // Trees grown before these leaves could decay never stored a distance: work it out before giving up on them.
         this.scheduledTick(state, world, pos, random);
         state = world.getBlockState(pos);
         if (!state.isOf(this)) {
            return;
         }

         if (this.shouldDecay(state)) {
            super.randomTick(state, world, pos, random);
            return;
         }
      }

      // About 2 hours of game time per leaf on average (a random tick reaches a block every ~68 s).
      if (state.get(AGE) < RIPE && random.nextInt(RIPEN_CHANCE) == 0) {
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
      super.appendProperties(builder);
      builder.add(AGE);
   }
}
