package com.greekgods.mod.demeter;

import com.greekgods.mod.powers.DemeterPowers;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Farmland treated with Ichor. Crops on it get extra growth ticks and a bigger harvest. Trampling or drying out turns it
 * into Ichor-Infused Soil (which a hoe turns back into Ichor Farmland), and so does breaking it.
 */
public class IchorFarmlandBlock extends FarmlandBlock {
   public static final MapCodec<IchorFarmlandBlock> CODEC = createCodec(IchorFarmlandBlock::new);
   /** Extra random ticks given to the crop above on every random tick of the soil. */
   public static final int EXTRA_TICKS = 2;

   public IchorFarmlandBlock(Settings settings) {
      super(settings);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   @Override
   public MapCodec<FarmlandBlock> getCodec() {
      return (MapCodec)CODEC;
   }

   @Override
   protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
      if (!state.canPlaceAt(world, pos)) {
         toSoil(null, state, world, pos);
      }
   }

   @Override
   protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
      int moisture = state.get(MOISTURE);
      if (!waterNearby(world, pos) && !world.hasRain(pos.up())) {
         if (moisture > 0) {
            world.setBlockState(pos, state.with(MOISTURE, moisture - 1), Block.NOTIFY_LISTENERS);
         } else if (!world.getBlockState(pos.up()).isIn(net.minecraft.registry.tag.BlockTags.MAINTAINS_FARMLAND)) {
            toSoil(null, state, world, pos);
            return;
         }
      } else if (moisture < MAX_MOISTURE) {
         world.setBlockState(pos, state.with(MOISTURE, MAX_MOISTURE), Block.NOTIFY_LISTENERS);
      }

      BlockPos cropPos = pos.up();
      for (int i = 0; i < EXTRA_TICKS; i++) {
         BlockState crop = world.getBlockState(cropPos);
         if (!DemeterPowers.isGrowingPlant(crop) || !crop.hasRandomTicks()) {
            break;
         }

         crop.randomTick(world, cropPos, random);
      }

      if (random.nextInt(4) == 0) {
         world.spawnParticles(ParticleTypes.CRIMSON_SPORE, cropPos.getX() + 0.5, cropPos.getY() + 0.1, cropPos.getZ() + 0.5, 1, 0.3, 0.05, 0.3, 0.0);
      }
   }

   @Override
   public void onLandedUpon(World world, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
      if (world instanceof ServerWorld serverWorld
         && world.random.nextFloat() < fallDistance - 0.5F
         && entity instanceof LivingEntity
         && (entity instanceof PlayerEntity || serverWorld.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING))
         && entity.getWidth() * entity.getWidth() * entity.getHeight() > 0.512F) {
         toSoil(entity, state, world, pos);
      }

      entity.handleFallDamage(fallDistance, 1.0F, entity.getDamageSources().fall());
   }

   public static void toSoil(@Nullable Entity entity, BlockState state, World world, BlockPos pos) {
      BlockState soil = pushEntitiesUpBeforeBlockChange(state, DemeterBlocks.ICHOR_SOIL.getDefaultState(), world, pos);
      world.setBlockState(pos, soil);
      world.emitGameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Emitter.of(entity, soil));
   }

   private static boolean waterNearby(World world, BlockPos pos) {
      for (BlockPos p : BlockPos.iterate(pos.add(-4, 0, -4), pos.add(4, 1, 4))) {
         if (world.getFluidState(p).isIn(FluidTags.WATER)) {
            return true;
         }
      }

      return false;
   }
}
