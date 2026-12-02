package com.greekgods.mod.powers;

import com.greekgods.mod.god.God;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.Fertilizable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

/** Button/key-activated powers: each god's vow power and Demeter's Frost Wave. */
public final class ActivePowers {
   public static final int VOW_POWER = 0;
   public static final int FROST_WAVE = 1;
   public static final String FROST_FLAG = "demeter:frost_wave";

   private ActivePowers() {
   }

   public static int vowCooldownTicks(God god) {
      return switch (god) {
         case HEPHAESTUS -> 90 * 20;
         case ATHENA, DEMETER -> 120 * 20;
      };
   }

   public static final int FROST_COOLDOWN_TICKS = 45 * 20;

   /** Name and one-paragraph description, shared by the inventory "?" tooltip, altar and Monster Book. */
   public static String powerName(God god) {
      return switch (god) {
         case HEPHAESTUS -> "Forgeheart";
         case ATHENA -> "Aegis Stance";
         case DEMETER -> "Harvest Bloom";
      };
   }

   public static String powerDescription(God god) {
      return switch (god) {
         case HEPHAESTUS -> "A flame burst deals 6 damage to hostile mobs within 5 blocks and sets them alight. For 15 s you have Fire Resistance and Strength I, and your melee hits ignite targets.";
         case ATHENA -> "For 10 s: Resistance II, projectiles that hit you are reflected back, and hostile mobs within 16 blocks glow and are weakened.";
         case DEMETER -> "Every crop, sapling and stem within 7 blocks advances 3 growth stages. You gain Regeneration II for 8 s and are fully fed.";
      };
   }

   public static final String FROST_DESCRIPTION = "A wave of frost (8 blocks) deals 4 damage and Slowness II to hostile mobs, puts out fires and burning creatures, and freezes surface water into ice that melts on its own.";

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTicks() % 10 != 0) {
            return;
         }

         for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            GodPlayerData data = PlayerProgressionSync.get(player);
            long now = player.getServerWorld().getTime();
            keepCooldownEffect(player, ModEffects.VOW_COOLDOWN, data.vowPowerReadyAt - now);
            keepCooldownEffect(player, ModEffects.FROST_COOLDOWN, data.frostReadyAt - now);
         }
      });
   }

   /** Milk and death clear status effects; the real cooldown lives in the player's data, so the timer is put back. */
   private static void keepCooldownEffect(ServerPlayerEntity player, RegistryEntry<StatusEffect> effect, long remaining) {
      StatusEffectInstance current = player.getStatusEffect(effect);
      if (remaining <= 0L) {
         if (current != null) {
            player.removeStatusEffect(effect);
         }
      } else if (current == null || Math.abs(current.getDuration() - remaining) > 20) {
         player.removeStatusEffect(effect);
         player.addStatusEffect(new StatusEffectInstance(effect, (int)remaining, 0, false, false, true));
      }
   }

   public static void use(ServerPlayerEntity player, int ability) {
      GodPlayerData data = PlayerProgressionSync.get(player);
      ServerWorld world = player.getServerWorld();
      long now = world.getTime();
      if (ability == VOW_POWER) {
         God god = data.activeVow;
         if (god == null) {
            fail(player, "You have not sworn a vow. Take one at a God Altar (Vows button).");
            return;
         }

         if (now < data.vowPowerReadyAt) {
            fail(player, powerName(god) + " is recharging (" + (data.vowPowerReadyAt - now) / 20L + " s).");
            return;
         }

         switch (god) {
            case HEPHAESTUS -> forgeheart(player, world);
            case ATHENA -> aegisStance(player, world);
            case DEMETER -> harvestBloom(player, world);
         }

         data.vowPowerReadyAt = now + vowCooldownTicks(god);
         player.addStatusEffect(new StatusEffectInstance(ModEffects.VOW_COOLDOWN, vowCooldownTicks(god), 0, false, false, true));
         PlayerProgressionSync.markDirty(player);
      } else if (ability == FROST_WAVE) {
         if (!data.hasFlag(FROST_FLAG)) {
            fail(player, "Frost Wave is unlocked at Demeter Level 6.");
            return;
         }

         if (now < data.frostReadyAt) {
            fail(player, "Frost Wave is recharging (" + (data.frostReadyAt - now) / 20L + " s).");
            return;
         }

         frostWave(player, world);
         data.frostReadyAt = now + FROST_COOLDOWN_TICKS;
         player.addStatusEffect(new StatusEffectInstance(ModEffects.FROST_COOLDOWN, FROST_COOLDOWN_TICKS, 0, false, false, true));
         PlayerProgressionSync.markDirty(player);
      }
   }

   private static void fail(ServerPlayerEntity player, String message) {
      player.sendMessage(Text.literal(message).formatted(Formatting.GRAY), true);
   }

   private static Iterable<LivingEntity> hostilesAround(ServerPlayerEntity player, double radius) {
      return player.getServerWorld()
         .getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(radius), e -> e != player && e.isAlive() && e instanceof Monster);
   }

   private static void forgeheart(ServerPlayerEntity player, ServerWorld world) {
      world.spawnParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 120, 2.5, 1.0, 2.5, 0.08);
      world.spawnParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 1.0, player.getZ(), 20, 1.5, 0.5, 1.5, 0.0);
      world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 1.0F, 0.7F);
      for (LivingEntity target : hostilesAround(player, 5.0)) {
         target.damage(world, player.getDamageSources().playerAttack(player), 6.0F);
         target.setOnFireFor(5.0F);
      }

      player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 300, 0));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 300, 0));
      player.addStatusEffect(new StatusEffectInstance(ModEffects.FORGEHEART, 300, 0));
   }

   private static void aegisStance(ServerPlayerEntity player, ServerWorld world) {
      world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value(), SoundCategory.PLAYERS, 1.0F, 0.8F);
      world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.PLAYERS, 0.7F, 1.4F);
      world.spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0, player.getZ(), 80, 1.0, 1.0, 1.0, 0.5);
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 200, 1));
      player.addStatusEffect(new StatusEffectInstance(ModEffects.AEGIS_STANCE, 200, 0));
      for (LivingEntity target : hostilesAround(player, 16.0)) {
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0));
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 0));
      }
   }

   private static void harvestBloom(ServerPlayerEntity player, ServerWorld world) {
      BlockPos origin = player.getBlockPos();
      int grown = 0;
      for (BlockPos pos : BlockPos.iterate(origin.add(-7, -2, -7), origin.add(7, 2, 7))) {
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() instanceof CropBlock crop) {
            if (!crop.isMature(state)) {
               world.setBlockState(pos, crop.withAge(Math.min(crop.getMaxAge(), crop.getAge(state) + 3)), Block.NOTIFY_LISTENERS);
               grown++;
               world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.0);
            }
         } else if (state.getBlock() instanceof Fertilizable fertilizable && !state.isIn(BlockTags.DIRT) && !state.isOf(Blocks.GRASS_BLOCK)
            && !state.isOf(Blocks.MOSS_BLOCK)) {
            BlockPos immutable = pos.toImmutable();
            for (int i = 0; i < 3; i++) {
               BlockState current = world.getBlockState(immutable);
               if (current.getBlock() instanceof Fertilizable f && f.isFertilizable(world, immutable, current)) {
                  f.grow(world, world.random, immutable, current);
               }
            }

            grown++;
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.0);
         }
      }

      world.playSound(null, origin, SoundEvents.ITEM_BONE_MEAL_USE, SoundCategory.PLAYERS, 1.0F, 0.8F);
      world.playSound(null, origin, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 1.0F);
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1));
      player.getHungerManager().add(20, 1.0F);
      player.sendMessage(Text.literal("Harvest Bloom: " + grown + " plants quickened.").formatted(Formatting.GREEN), true);
   }

   private static void frostWave(ServerPlayerEntity player, ServerWorld world) {
      BlockPos origin = player.getBlockPos();
      world.playSound(null, origin, SoundEvents.BLOCK_POWDER_SNOW_PLACE, SoundCategory.PLAYERS, 1.5F, 0.6F);
      world.playSound(null, origin, SoundEvents.ENTITY_PLAYER_HURT_FREEZE, SoundCategory.PLAYERS, 1.0F, 1.2F);
      world.spawnParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 0.5, player.getZ(), 200, 4.0, 0.5, 4.0, 0.05);
      for (LivingEntity target : hostilesAround(player, 8.0)) {
         target.damage(world, player.getDamageSources().freeze(), 4.0F);
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
         target.extinguish();
      }

      for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, new Box(origin).expand(8.0), LivingEntity::isOnFire)) {
         entity.extinguish();
      }

      for (BlockPos pos : BlockPos.iterate(origin.add(-8, -3, -8), origin.add(8, 3, 8))) {
         if (pos.getSquaredDistance(origin) > 64.0) {
            continue;
         }

         BlockState state = world.getBlockState(pos);
         if (state.isIn(BlockTags.FIRE)) {
            world.removeBlock(pos, false);
         } else if (state.isOf(Blocks.WATER)) {
            FluidState fluid = state.getFluidState();
            if (fluid.isOf(Fluids.WATER) && fluid.isStill() && world.getBlockState(pos.up()).isAir()) {
               world.setBlockState(pos, Blocks.FROSTED_ICE.getDefaultState());
               world.scheduleBlockTick(pos, Blocks.FROSTED_ICE, MathHelper.nextInt(world.random, 60, 120));
            }
         }
      }
   }
}
