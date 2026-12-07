package com.greekgods.mod.powers;

import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.particle.ParticleTypes;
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

/** Runs button/key-activated powers. Cooldowns live in the player's data and are only shown in the inventory. */
public final class ActivePowers {
   private ActivePowers() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTicks() % 20 != 0) {
            return;
         }

         // 1.1 showed cooldowns as status effects; they are now only shown in the inventory.
         for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.hasStatusEffect(ModEffects.VOW_COOLDOWN)) {
               player.removeStatusEffect(ModEffects.VOW_COOLDOWN);
            }

            if (player.hasStatusEffect(ModEffects.FROST_COOLDOWN)) {
               player.removeStatusEffect(ModEffects.FROST_COOLDOWN);
            }
         }
      });
   }

   /** Uses the sworn god's vow power. */
   public static void useVowPower(ServerPlayerEntity player) {
      GodPlayerData data = PlayerProgressionSync.get(player);
      if (data.activeVow == null) {
         fail(player, "You have not sworn a vow.");
         return;
      }

      Powers.Power power = Powers.vowPower(data.activeVow);
      if (power == null || !power.active()) {
         fail(player, data.activeVow.displayName + "'s vow power is passive.");
         return;
      }

      use(player, power.id());
   }

   public static void use(ServerPlayerEntity player, String powerId) {
      Powers.Power power = Powers.byId(powerId);
      if (power == null || !power.active()) {
         return;
      }

      GodPlayerData data = PlayerProgressionSync.get(player);
      if (!Powers.has(data, power)) {
         fail(player, power.vow() && data.hasFlag(power.flag())
            ? power.name() + " needs " + power.god().displayName + "'s vow."
            : power.name() + " is unlocked at " + power.god().displayName + " Level " + power.level() + ".");
         return;
      }

      if (power == Powers.CYCLE_OF_SEASONS && !Seasons.sworn(data)) {
         fail(player, power.name() + " needs " + power.god().displayName + "'s vow.");
         return;
      }

      ServerWorld world = player.getServerWorld();
      long now = world.getTime();
      // The debug totem skips every cooldown.
      if (data.onCooldown(power.id(), now) && !com.greekgods.mod.util.DebugTotem.isHolding(player)) {
         fail(player, power.name() + " is recharging (" + Powers.formatTicks(data.readyAt(power.id()) - now) + ").");
         return;
      }

      boolean used = switch (power.id()) {
         case "forgeheart" -> forgeheart(player, world);
         case "aegis_stance" -> aegisStance(player, world);
         case "frost_wave" -> frostWave(player, world);
         case "cycle_of_seasons" -> Seasons.cycle(player);
         case "windstep" -> HermesPowers.windstep(player);
         case "wrath_of_olympus" -> ZeusPowers.wrathOfOlympus(player);
         case "intoxication" -> DionysusPowers.intoxication(player);
         case "tidal_surge" -> PoseidonPowers.tidalSurge(player);
         case "shadow_step" -> HadesPowers.shadowStep(player);
         default -> false;
      };
      if (used) {
         data.startCooldown(power.id(), now, power.cooldownTicks());
         PlayerProgressionSync.markDirty(player);
      }
   }

   static void fail(ServerPlayerEntity player, String message) {
      player.sendMessage(Text.literal(message).formatted(Formatting.GRAY), true);
   }

   public static Iterable<LivingEntity> hostilesAround(ServerPlayerEntity player, double radius) {
      return player.getServerWorld()
         .getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(radius), e -> e != player && e.isAlive() && e instanceof Monster);
   }

   private static boolean forgeheart(ServerPlayerEntity player, ServerWorld world) {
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
      return true;
   }

   private static boolean aegisStance(ServerPlayerEntity player, ServerWorld world) {
      world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value(), SoundCategory.PLAYERS, 1.0F, 0.8F);
      world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.PLAYERS, 0.7F, 1.4F);
      world.spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0, player.getZ(), 80, 1.0, 1.0, 1.0, 0.5);
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 200, 1));
      player.addStatusEffect(new StatusEffectInstance(ModEffects.AEGIS_STANCE, 200, 0));
      for (LivingEntity target : hostilesAround(player, 16.0)) {
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0));
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 0));
      }

      return true;
   }

   public static final int FROST_RADIUS = 10;

   private static boolean frostWave(ServerPlayerEntity player, ServerWorld world) {
      BlockPos origin = player.getBlockPos();
      world.playSound(null, origin, SoundEvents.BLOCK_POWDER_SNOW_PLACE, SoundCategory.PLAYERS, 1.5F, 0.6F);
      world.playSound(null, origin, SoundEvents.ENTITY_PLAYER_HURT_FREEZE, SoundCategory.PLAYERS, 1.0F, 1.2F);
      world.spawnParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 0.5, player.getZ(), 260, 5.0, 0.5, 5.0, 0.05);
      for (LivingEntity target : hostilesAround(player, FROST_RADIUS)) {
         target.damage(world, player.getDamageSources().freeze(), 6.0F);
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 160, 2));
         target.setFrozenTicks(Math.max(target.getFrozenTicks(), target.getMinFreezeDamageTicks() + 100));
         target.extinguish();
      }

      for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, new Box(origin).expand(FROST_RADIUS), LivingEntity::isOnFire)) {
         entity.extinguish();
      }

      int r2 = FROST_RADIUS * FROST_RADIUS;
      for (BlockPos pos : BlockPos.iterate(origin.add(-FROST_RADIUS, -3, -FROST_RADIUS), origin.add(FROST_RADIUS, 3, FROST_RADIUS))) {
         if (pos.getSquaredDistance(origin) > r2) {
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

      return true;
   }
}
