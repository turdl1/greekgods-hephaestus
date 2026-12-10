package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.network.ModNetworking;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Poseidon: Tidal Surge, Deep Domain (with the blue water heart) and the Poseidon Divine armor. */
public final class PoseidonPowers {
   private static final List<Wave> WAVES = new ArrayList<>();
   private static final Map<UUID, Tracker> TRACKERS = new HashMap<>();
   private static final Identifier ARMOR_SWIM_ID = Identifier.of("greekgods", "poseidon_divine_swim");

   private static final class Wave {
      final ServerWorld world;
      final ServerPlayerEntity owner;
      Vec3d pos;
      final Vec3d direction;
      int age;
      final java.util.Set<Integer> hit = new java.util.HashSet<>();

      Wave(ServerPlayerEntity owner, Vec3d pos, Vec3d direction) {
         this.world = owner.getServerWorld();
         this.owner = owner;
         this.pos = pos;
         this.direction = direction;
      }
   }

   private static final class Tracker {
      boolean wasInWater;
      boolean wasInDomain;
      long blueReadyAt;
      long domainReadyAt;
      float blue;
   }

   private PoseidonPowers() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         tickWaves();
         for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            tickDomain(player);
            if (server.getTicks() % 20 == 0) {
               tickArmor(player);
            }
         }
      });
   }

   // ---------------------------------------------------------------- Tidal Surge

   public static boolean tidalSurge(ServerPlayerEntity player) {
      ServerWorld world = player.getServerWorld();
      Vec3d look = player.getRotationVector();
      Vec3d direction = new Vec3d(look.x, 0.0, look.z).normalize();
      if (direction.lengthSquared() < 1.0E-4) {
         direction = new Vec3d(0, 0, 1);
      }

      WAVES.add(new Wave(player, player.getPos().add(direction.multiply(1.5)), direction));
      world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_TRIDENT_RIPTIDE_3.value(), SoundCategory.PLAYERS, 1.0F, 0.8F);
      world.playSound(null, player.getBlockPos(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundCategory.PLAYERS, 1.0F, 1.0F);
      if (player.isTouchingWater()) {
         player.setVelocity(player.getVelocity().add(look.multiply(2.2)));
         player.velocityModified = true;
         player.fallDistance = 0.0F;
      }

      return true;
   }

   private static void tickWaves() {
      Iterator<Wave> iterator = WAVES.iterator();
      while (iterator.hasNext()) {
         Wave wave = iterator.next();
         if (wave.age++ >= 14 || wave.owner.isRemoved()) {
            iterator.remove();
            continue;
         }

         wave.pos = wave.pos.add(wave.direction.multiply(0.9));
         Vec3d side = new Vec3d(-wave.direction.z, 0, wave.direction.x);
         for (int i = -3; i <= 3; i++) {
            Vec3d p = wave.pos.add(side.multiply(i * 0.6));
            wave.world.spawnParticles(ParticleTypes.SPLASH, p.x, p.y + 0.4, p.z, 6, 0.2, 0.4, 0.2, 0.1);
            wave.world.spawnParticles(ParticleTypes.BUBBLE_POP, p.x, p.y + 0.8, p.z, 2, 0.2, 0.3, 0.2, 0.05);
         }

         Box box = new Box(wave.pos, wave.pos).expand(2.2, 1.5, 2.2).offset(0, 1, 0);
         for (LivingEntity target : wave.world.getEntitiesByClass(LivingEntity.class, box, e -> e != wave.owner && e.isAlive())) {
            if (target.isOnFire()) {
               target.extinguish();
            }

            if (target instanceof net.minecraft.entity.mob.Monster && wave.hit.add(target.getId())) {
               target.damage(wave.world, wave.owner.getDamageSources().playerAttack(wave.owner), 6.0F);
               target.takeKnockback(1.6, -wave.direction.x, -wave.direction.z);
            }
         }

         BlockPos center = BlockPos.ofFloored(wave.pos);
         for (BlockPos pos : BlockPos.iterate(center.add(-2, -1, -2), center.add(2, 2, 2))) {
            BlockState state = wave.world.getBlockState(pos);
            if (state.isIn(BlockTags.FIRE)) {
               wave.world.removeBlock(pos, false);
            }
         }
      }
   }

   // ---------------------------------------------------------------- Deep Domain

   public static boolean inDomain(ServerPlayerEntity player) {
      if (player.isTouchingWater()) {
         return true;
      }

      BlockPos spawn = player.getSpawnPointPosition();
      if (spawn == null || player.getSpawnPointDimension() != player.getWorld().getRegistryKey()) {
         spawn = player.getServerWorld().getSpawnPos();
      }

      double dx = player.getX() - spawn.getX();
      double dz = player.getZ() - spawn.getZ();
      return dx * dx + dz * dz > 100.0 * 100.0;
   }

   public static int blueHearts(ServerPlayerEntity player) {
      Tracker tracker = TRACKERS.get(player.getUuid());
      return tracker == null ? 0 : (int)Math.ceil(Math.min(tracker.blue, player.getAbsorptionAmount()) / 2.0F);
   }

   private static void tickDomain(ServerPlayerEntity player) {
      GodPlayerData data = PlayerProgressionSync.get(player);
      if (!Powers.has(data, Powers.DEEP_DOMAIN)) {
         TRACKERS.remove(player.getUuid());
         return;
      }

      Tracker tracker = TRACKERS.computeIfAbsent(player.getUuid(), uuid -> new Tracker());
      long now = player.getServerWorld().getTime();
      int blueBefore = blueHearts(player);
      boolean inWater = player.isTouchingWater();
      if (inWater && !tracker.wasInWater && now >= tracker.blueReadyAt) {
         tracker.blueReadyAt = now + 1200L;
         float added = addAbsorption(player, 2.0F);
         tracker.blue = Math.min(tracker.blue + added, player.getAbsorptionAmount());
      }

      // (The domain heart is a max-health bonus now, see GodPassives.)
      tracker.wasInWater = inWater;
      tracker.blue = Math.min(tracker.blue, player.getAbsorptionAmount());
      if (blueHearts(player) != blueBefore) {
         ModNetworking.sync(player, data);
      }
   }

   /** Adds absorption up to the player's cap; returns how much was added. */
   public static float addAbsorption(ServerPlayerEntity player, float amount) {
      float before = player.getAbsorptionAmount();
      player.setAbsorptionAmount(Math.min(player.getMaxAbsorption(), before + amount));
      return player.getAbsorptionAmount() - before;
   }

   // ---------------------------------------------------------------- Poseidon Divine armor

   private static void tickArmor(ServerPlayerEntity player) {
      int pieces = RepairableArmorItem.countPieces(player, MaterialSystem.POSEIDON_DIVINE_ARMOR);
      EntityAttributeInstance swim = player.getAttributeInstance(EntityAttributes.WATER_MOVEMENT_EFFICIENCY);
      if (swim != null) {
         double wanted = 0.1 * pieces;
         EntityAttributeModifier current = swim.getModifier(ARMOR_SWIM_ID);
         if (current == null ? wanted > 0.0 : current.value() != wanted) {
            swim.removeModifier(ARMOR_SWIM_ID);
            if (wanted > 0.0) {
               swim.addTemporaryModifier(new EntityAttributeModifier(ARMOR_SWIM_ID, wanted, EntityAttributeModifier.Operation.ADD_VALUE));
            }
         }
      }

      // Full set (Tideborn): in water or rain, Dolphin's Grace, Regeneration and Resistance. (The wave against attackers is in SetBonuses.)
      if (pieces == 4 && (player.isTouchingWater() || ZeusPowers.rainingOn(player)) && PlayerProgressionSync.get(player).hasFlag("divine_shard_poseidon:unlocked")) {
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 60, 0, true, false, true));
         StatusEffectInstance regen = player.getStatusEffect(StatusEffects.REGENERATION);
         if (regen == null || regen.getDuration() < 40) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 80, 0, true, false, true));
         }
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0, true, false, true));
      }
   }
}
