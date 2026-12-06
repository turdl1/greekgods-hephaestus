package com.greekgods.mod.powers;

import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.demeter.GoldenAppleLeavesBlock;
import com.greekgods.mod.demeter.GoldenAppleSaplingBlock;
import com.greekgods.mod.demeter.IchorFarmlandBlock;
import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.progression.DemeterProgression;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.util.PlayerProgressionSync;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import net.minecraft.world.WorldEvents;

/** Demeter's farming powers: Green Thumb, Bountiful Fields, Ichor Agriculture, the Divine Sickle, Verdant and Eternal Harvest. */
public final class DemeterPowers {
   private static final String SOIL_STATE_ID = "greekgods_ichor_soil";

   private DemeterPowers() {
   }

   public static void register() {
      UseBlockCallback.EVENT.register(DemeterPowers::onUseBlock);
      ServerTickEvents.END_WORLD_TICK.register(world -> {
         if (world.getTime() % 20L == 0L) {
            tickIchorSoil(world);
         }
      });
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTicks() % 20 == 0) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
               tickPlayer(player);
            }
         }
      });
   }

   /** Crops, stems, berries, cocoa, nether wart, saplings and the Golden Apple tree. */
   public static boolean isGrowingPlant(BlockState state) {
      Block block = state.getBlock();
      return block instanceof CropBlock
         || block instanceof StemBlock
         || block instanceof SweetBerryBushBlock
         || block instanceof CocoaBlock
         || block instanceof NetherWartBlock
         || block instanceof SaplingBlock
         || block instanceof GoldenAppleSaplingBlock
         || block instanceof GoldenAppleLeavesBlock;
   }

   // ---------------------------------------------------------------- drops

   public static List<ItemStack> modifyCropDrops(BlockState state, ServerWorld world, BlockPos pos, Entity breaker, List<ItemStack> drops) {
      if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMature(state) || drops.isEmpty()) {
         return drops;
      }

      List<ItemStack> result = new ArrayList<>(drops.size() + 1);
      for (ItemStack stack : drops) {
         result.add(stack.copy());
      }

      if (breaker instanceof ServerPlayerEntity player
         && PlayerProgressionSync.get(player).hasFlag(DemeterProgression.GREEN_THUMB_FLAG)
         && world.random.nextFloat() < 0.25F) {
         result.add(new ItemStack(cropItem(state, result)));
      }

      int season = Seasons.current(world.getServer());
      if (season == Seasons.SUMMER) {
         result.add(new ItemStack(cropItem(state, result)));
      } else if (season == Seasons.AUTUMN) {
         Item seed = state.getBlock().asItem();
         if (seed != cropItem(state, result)) {
            result.add(new ItemStack(seed, 1 + world.random.nextInt(2)));
         }
      }

      if (breaker instanceof ServerPlayerEntity blessed
         && com.greekgods.mod.powers.Powers.has(PlayerProgressionSync.get(blessed), com.greekgods.mod.powers.Powers.HARVEST_BLESSING)
         && world.random.nextFloat() < 0.15F) {
         if (PoseidonPowers.addAbsorption(blessed, 2.0F) > 0.0F) {
            world.spawnParticles(net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER, blessed.getX(), blessed.getBodyY(0.8), blessed.getZ(), 5, 0.3, 0.3, 0.3, 0.0);
         }
      }

      if (isIchorSoil(world, pos.down())) {
         for (ItemStack stack : result) {
            stack.setCount(stack.getCount() * 3);
         }
      }

      return result;
   }

   private static Item cropItem(BlockState state, List<ItemStack> drops) {
      Item seed = state.getBlock().asItem();
      for (ItemStack stack : drops) {
         if (!stack.isOf(seed)) {
            return stack.getItem();
         }
      }

      return seed;
   }

   // ---------------------------------------------------------------- right-click uses

   private static ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
      if (player.isSpectator()) {
         return ActionResult.PASS;
      }

      ItemStack stack = player.getStackInHand(hand);
      BlockPos pos = hit.getBlockPos();
      BlockState state = world.getBlockState(pos);

      if (stack.isOf(ModItems.DIVINE_SICKLE) && state.getBlock() instanceof CropBlock crop && crop.isMature(state)) {
         if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
            sickleHarvest(serverWorld, serverPlayer, stack, pos);
         }

         return ActionResult.SUCCESS;
      }

      if (stack.isOf(ModItems.ICHOR) && state.isOf(Blocks.FARMLAND)) {
         if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
            treatSoil(serverWorld, serverPlayer, stack, pos);
         }

         return ActionResult.SUCCESS;
      }

      if (stack.isOf(Items.BONE_MEAL) && world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
         spreadBoneMeal(serverWorld, serverPlayer, pos, state);
      }

      return ActionResult.PASS;
   }

   private static void sickleHarvest(ServerWorld world, ServerPlayerEntity player, ItemStack sickle, BlockPos center) {
      int harvested = 0;
      for (BlockPos pos : BlockPos.iterate(center.add(-1, 0, -1), center.add(1, 0, 1))) {
         BlockState state = world.getBlockState(pos);
         if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMature(state)) {
            continue;
         }

         BlockPos immutable = pos.toImmutable();
         List<ItemStack> drops = new ArrayList<>(Block.getDroppedStacks(state, world, immutable, null, player, sickle));
         Item seed = state.getBlock().asItem();
         for (ItemStack drop : drops) {
            if (drop.isOf(seed)) {
               drop.decrement(1);
               break;
            }
         }

         world.setBlockState(immutable, crop.withAge(0), Block.NOTIFY_ALL);
         for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
               Block.dropStack(world, immutable, drop);
            }
         }

         world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, immutable.getX() + 0.5, immutable.getY() + 0.5, immutable.getZ() + 0.5, 3, 0.3, 0.2, 0.3, 0.0);
         harvested++;
      }

      if (harvested > 0) {
         world.playSound(null, center, SoundEvents.ITEM_CROP_PLANT, SoundCategory.PLAYERS, 1.0F, 1.0F);
         sickle.damage(1, player, net.minecraft.entity.EquipmentSlot.MAINHAND);
      }
   }

   private static void treatSoil(ServerWorld world, ServerPlayerEntity player, ItemStack ichor, BlockPos center) {
      if (!PlayerProgressionSync.get(player).hasFlag(DemeterProgression.ICHOR_SOIL_FLAG)) {
         player.sendMessage(Text.literal("Ichor Agriculture requires Demeter Level 5.").formatted(Formatting.RED), true);
         return;
      }

      int treated = 0;
      for (BlockPos pos : BlockPos.iterate(center.add(-1, 0, -1), center.add(1, 0, 1))) {
         if (world.getBlockState(pos).isOf(Blocks.FARMLAND)) {
            BlockState old = world.getBlockState(pos);
            world.setBlockState(pos, DemeterBlocks.ICHOR_FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, old.get(FarmlandBlock.MOISTURE)), Block.NOTIFY_ALL);
            treated++;
            world.spawnParticles(ParticleTypes.CRIMSON_SPORE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 6, 0.3, 0.05, 0.3, 0.0);
         }
      }

      if (treated == 0) {
         player.sendMessage(Text.literal("There is no farmland here to treat.").formatted(Formatting.GRAY), true);
         return;
      }

      if (!player.getAbilities().creativeMode) {
         ichor.decrement(1);
      }

      world.playSound(null, center, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.PLAYERS, 0.8F, 1.3F);
   }

   private static void spreadBoneMeal(ServerWorld world, ServerPlayerEntity player, BlockPos center, BlockState centerState) {
      if (!PlayerProgressionSync.get(player).hasFlag(DemeterProgression.BONEMEAL_FLAG)
         || !isGrowingPlant(centerState)
         || !(centerState.getBlock() instanceof Fertilizable fertilizable)
         || !fertilizable.isFertilizable(world, center, centerState)) {
         return;
      }

      for (BlockPos pos : BlockPos.iterate(center.add(-1, -1, -1), center.add(1, 1, 1))) {
         if (pos.equals(center)) {
            continue;
         }

         BlockState state = world.getBlockState(pos);
         if (isGrowingPlant(state) && state.getBlock() instanceof Fertilizable) {
            BlockPos immutable = pos.toImmutable();
            if (BoneMealItem.useOnFertilizable(new ItemStack(Items.BONE_MEAL), world, immutable)) {
               world.syncWorldEvent(WorldEvents.BONE_MEAL_USED, immutable, 15);
            }
         }
      }
   }

   // ---------------------------------------------------------------- ticking

   private static void tickIchorSoil(ServerWorld world) {
      // Older saves tracked treated farmland by position; turn those into real Ichor Farmland blocks.
      SoilState soil = soilIfPresent(world);
      if (soil == null || soil.positions.isEmpty()) {
         return;
      }

      boolean changed = false;
      for (var it = soil.positions.iterator(); it.hasNext(); ) {
         BlockPos pos = BlockPos.fromLong(it.nextLong());
         if (!world.isChunkLoaded(pos)) {
            continue;
         }

         BlockState state = world.getBlockState(pos);
         if (state.isOf(Blocks.FARMLAND)) {
            world.setBlockState(pos, DemeterBlocks.ICHOR_FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, state.get(FarmlandBlock.MOISTURE)), Block.NOTIFY_ALL);
         }

         it.remove();
         changed = true;
      }

      if (changed) {
         soil.markDirty();
      }
   }

   private static void tickPlayer(ServerPlayerEntity player) {
      ServerWorld world = player.getServerWorld();
      GodPlayerData data = PlayerProgressionSync.get(player);
      boolean verdant = data.hasFlag("divine_shard_demeter:unlocked") && RepairableArmorItem.isWearingFullSet(player, MaterialSystem.DEMETER_DIVINE_ARMOR);
      boolean eternal = data.hasFlag(DemeterProgression.ETERNAL_HARVEST_FLAG);

      if (verdant) {
         BlockState below = world.getBlockState(player.getBlockPos().down());
         boolean natural = below.isOf(Blocks.GRASS_BLOCK) || below.isOf(Blocks.FARMLAND) || below.isOf(Blocks.MOSS_BLOCK);
         if (natural && world.isDay() && world.isSkyVisible(player.getBlockPos())) {
            StatusEffectInstance regen = player.getStatusEffect(StatusEffects.REGENERATION);
            if (regen == null || regen.getDuration() < 40) {
               player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 80, 0, true, false, true));
            }
         }

         growNearby(world, player.getBlockPos(), 4, 6);
      }

      if (eternal) {
         growNearby(world, player.getBlockPos(), 16, 140);
         if (player.getHungerManager().getFoodLevel() < 6) {
            player.getHungerManager().setFoodLevel(6);
         }
      }
   }

   /** Roughly one extra random tick per plant per vanilla random tick, sampled at random positions. */
   private static void growNearby(ServerWorld world, BlockPos center, int radius, int samples) {
      Random random = world.random;
      int speed = world.getGameRules().getInt(GameRules.RANDOM_TICK_SPEED);
      if (speed <= 0) {
         return;
      }

      int total = samples * speed / 3;
      BlockPos.Mutable pos = new BlockPos.Mutable();
      for (int i = 0; i < total; i++) {
         pos.set(
            center.getX() + random.nextBetween(-radius, radius), center.getY() + random.nextBetween(-2, 2), center.getZ() + random.nextBetween(-radius, radius)
         );
         BlockState state = world.getBlockState(pos);
         if (isGrowingPlant(state) && state.hasRandomTicks()) {
            state.randomTick(world, pos.toImmutable(), random);
         }
      }
   }

   // ---------------------------------------------------------------- treated soil storage

   public static boolean isIchorSoil(ServerWorld world, BlockPos pos) {
      return world.getBlockState(pos).getBlock() instanceof IchorFarmlandBlock;
   }

   private static SoilState soil(ServerWorld world) {
      return world.getPersistentStateManager().getOrCreate(SoilState.TYPE, SOIL_STATE_ID);
   }

   private static SoilState soilIfPresent(ServerWorld world) {
      return soil(world); // getOrCreate caches; plain get() would re-read the file every call
   }

   public static class SoilState extends PersistentState {
      public static final Type<SoilState> TYPE = new Type<>(SoilState::new, (nbt, registries) -> {
         SoilState state = new SoilState();
         for (long value : nbt.getLongArray("positions")) {
            state.positions.add(value);
         }

         return state;
      }, null);
      final LongSet positions = new LongOpenHashSet();

      @Override
      public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
         nbt.putLongArray("positions", this.positions.toLongArray());
         return nbt;
      }
   }
}
