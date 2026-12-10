package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Zeus: Static Charge, Chain Lightning, Wrath of Olympus and the smaller storm passives. */
public final class ZeusPowers {
   private static final Map<UUID, Long> CHAIN_READY = new HashMap<>();
   private static final ThreadLocal<Boolean> DISCHARGING = ThreadLocal.withInitial(() -> false);

   private ZeusPowers() {
   }

   public static void register() {
      ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
         if (blocked || DISCHARGING.get() || !(entity.getWorld() instanceof ServerWorld world)) {
            return;
         }

         if (source.getAttacker() instanceof ServerPlayerEntity player && entity != player) {
            GodPlayerData data = PlayerProgressionSync.get(player);
            if (source.getSource() == player && entity instanceof Monster) {
               DISCHARGING.set(true);
               try {
                  if (Powers.has(data, Powers.STATIC_CHARGE)) {
                     staticCharge(player, world, entity);
                  }

                  if (Powers.has(data, Powers.CHAIN_LIGHTNING)) {
                     chainLightning(player, world, entity);
                  }
               } finally {
                  DISCHARGING.set(false);
               }
            } else if (source.getSource() instanceof PersistentProjectileEntity && data.hasFlag("zeus:charged_arrows")
               && world.isSkyVisible(entity.getBlockPos()) && world.random.nextFloat() < 0.1F) {
               DISCHARGING.set(true);
               try {
                  bolt(world, entity.getPos());
                  entity.damage(world, lightning(world, player), 5.0F);
                  entity.setOnFireFor(3.0F);
               } finally {
                  DISCHARGING.set(false);
               }
            }
         }

         // Zeus Divine armor: each piece has a 5% chance to shock whoever hits you. The full set (Stormborn) shocks every
         // attacker for more and leaves it Charged.
         if (entity instanceof ServerPlayerEntity wearer && source.getAttacker() instanceof LivingEntity attacker && attacker != wearer && attacker.isAlive()) {
            int pieces = RepairableArmorItem.countPieces(wearer, MaterialSystem.ZEUS_DIVINE_ARMOR);
            boolean stormborn = stormborn(wearer, PlayerProgressionSync.get(wearer));
            if (stormborn || pieces > 0 && world.random.nextFloat() < 0.05F * pieces) {
               DISCHARGING.set(true);
               try {
                  attacker.damage(world, lightning(world, wearer), stormborn ? 5.0F : 3.0F);
                  sparks(world, wearer.getPos().add(0, 1, 0), attacker.getPos().add(0, attacker.getHeight() / 2, 0));
                  if (stormborn) {
                     attacker.addStatusEffect(new StatusEffectInstance(ModEffects.CHARGED, 200, 0), wearer);
                     world.playSound(null, attacker.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.5F, 1.9F);
                  }
               } finally {
                  DISCHARGING.set(false);
               }
            }
         }
      });
      // Grounded (Level 3): immune to lightning.
      ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
         if (entity instanceof ServerPlayerEntity player && source.isIn(DamageTypeTags.IS_LIGHTNING)) {
            GodPlayerData data = PlayerProgressionSync.get(player);
            if (data.hasFlag("zeus:grounded")) {
               player.extinguish();
               return false;
            }
         }

         return true;
      });
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTicks() % 20 == 0) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
               if (rainingOn(player) && stormborn(player, PlayerProgressionSync.get(player))) {
                  player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 1, true, false, true));
                  player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 0, true, false, true));
               }
            }
         }
      });
   }

   private static boolean stormborn(ServerPlayerEntity player, GodPlayerData data) {
      return data.hasFlag("divine_shard_zeus:unlocked") && RepairableArmorItem.isWearingFullSet(player, MaterialSystem.ZEUS_DIVINE_ARMOR);
   }

   public static boolean rainingOn(Entity entity) {
      return entity.getWorld().hasRain(entity.getBlockPos()) || entity.getWorld().hasRain(entity.getBlockPos().up());
   }

   static DamageSource lightning(ServerWorld world, Entity attacker) {
      return world.getDamageSources().create(DamageTypes.LIGHTNING_BOLT, attacker);
   }

   private static List<LivingEntity> hostilesNear(ServerWorld world, Vec3d center, double radius, Entity except) {
      return world.getEntitiesByClass(LivingEntity.class, new Box(center, center).expand(radius),
         e -> e != except && e.isAlive() && e instanceof Monster && e.squaredDistanceTo(center) <= radius * radius);
   }

   private static void staticCharge(ServerPlayerEntity player, ServerWorld world, LivingEntity target) {
      if (target.hasStatusEffect(ModEffects.CHARGED)) {
         target.removeStatusEffect(ModEffects.CHARGED);
         Vec3d center = target.getPos().add(0, target.getHeight() / 2, 0);
         world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 40, 1.2, 0.8, 1.2, 0.4);
         world.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.6F, 1.8F);
         target.timeUntilRegen = 0;
         target.damage(world, lightning(world, player), 3.0F);
         for (LivingEntity other : hostilesNear(world, center, 3.5, target)) {
            other.damage(world, lightning(world, player), 3.0F);
            sparks(world, center, other.getPos().add(0, other.getHeight() / 2, 0));
            if (world.random.nextFloat() < 0.4F) {
               other.addStatusEffect(new StatusEffectInstance(ModEffects.CHARGED, 200, 0));
            }
         }
      } else if (world.random.nextFloat() < 0.25F) {
         target.addStatusEffect(new StatusEffectInstance(ModEffects.CHARGED, 200, 0));
         world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getBodyY(0.6), target.getZ(), 12, 0.3, 0.4, 0.3, 0.2);
      }
   }

   private static void chainLightning(ServerPlayerEntity player, ServerWorld world, LivingEntity target) {
      long now = world.getTime();
      if (now < CHAIN_READY.getOrDefault(player.getUuid(), 0L)) {
         return;
      }

      CHAIN_READY.put(player.getUuid(), now + 12L);
      Vec3d from = target.getPos().add(0, target.getHeight() / 2, 0);
      List<LivingEntity> others = hostilesNear(world, from, 4.0, target);
      if (others.isEmpty()) {
         return;
      }

      world.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.3F, 2.0F);
      for (LivingEntity other : others) {
         other.timeUntilRegen = 0;
         other.damage(world, lightning(world, player), 4.0F);
         sparks(world, from, other.getPos().add(0, other.getHeight() / 2, 0));
      }
   }

   static void sparks(ServerWorld world, Vec3d from, Vec3d to) {
      Vec3d step = to.subtract(from);
      int count = Math.max(2, (int)(step.length() * 4.0));
      for (int i = 0; i <= count; i++) {
         Vec3d point = from.add(step.multiply(i / (double)count));
         world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 1, 0.05, 0.05, 0.05, 0.0);
      }
   }

   static void bolt(ServerWorld world, Vec3d pos) {
      LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world, SpawnReason.TRIGGERED);
      if (bolt != null) {
         bolt.setCosmetic(true);
         bolt.refreshPositionAfterTeleport(pos.x, pos.y, pos.z);
         world.spawnEntity(bolt);
      }
   }

   // ---------------------------------------------------------------- Zeus' Thunderbolt

   public static final float THUNDERBOLT_DAMAGE = 12.0F;
   public static final float THUNDERBOLT_STORM_BONUS = 4.0F;
   public static final float THUNDERBOLT_ARC_DAMAGE = 5.0F;

   /** A thrown Thunderbolt hits {@code target}: heavy lightning damage, the target is Charged, and arcs jump to up to 3 nearby hostiles. */
   public static void thunderboltHit(ServerWorld world, Entity bolt, @org.jetbrains.annotations.Nullable Entity owner, LivingEntity target) {
      Entity attacker = owner != null ? owner : bolt;
      float damage = THUNDERBOLT_DAMAGE + (rainingOn(target) ? THUNDERBOLT_STORM_BONUS : 0.0F);
      Vec3d center = target.getPos().add(0, target.getHeight() / 2, 0);
      target.damage(world, world.getDamageSources().create(DamageTypes.LIGHTNING_BOLT, bolt, attacker), damage);
      target.addStatusEffect(new StatusEffectInstance(ModEffects.CHARGED, 200, 0));
      world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 40, 0.5, 0.6, 0.5, 0.5);
      world.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 1.0F, 1.4F);
      if (world.isThundering() && world.isSkyVisible(target.getBlockPos())) {
         bolt(world, target.getPos());
      }

      DISCHARGING.set(true);
      try {
         List<LivingEntity> others = hostilesNear(world, center, 5.0, target);
         others.remove(owner);
         others.sort((a, b) -> Double.compare(a.squaredDistanceTo(center), b.squaredDistanceTo(center)));
         for (int i = 0; i < others.size() && i < 3; i++) {
            LivingEntity other = others.get(i);
            other.timeUntilRegen = 0;
            other.damage(world, lightning(world, attacker), THUNDERBOLT_ARC_DAMAGE);
            sparks(world, center, other.getPos().add(0, other.getHeight() / 2, 0));
         }
      } finally {
         DISCHARGING.set(false);
      }
   }

   /** A thrown Thunderbolt hits a block: a small burst that shocks hostile mobs within 2.5 blocks. */
   public static void thunderboltBurst(ServerWorld world, Entity bolt, @org.jetbrains.annotations.Nullable Entity owner, Vec3d at) {
      world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 30, 0.4, 0.4, 0.4, 0.4);
      world.playSound(null, BlockPos.ofFloored(at), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.7F, 1.7F);
      DISCHARGING.set(true);
      try {
         for (LivingEntity other : hostilesNear(world, at, 2.5, owner)) {
            other.damage(world, lightning(world, owner != null ? owner : bolt), 4.0F);
            sparks(world, at, other.getPos().add(0, other.getHeight() / 2, 0));
         }
      } finally {
         DISCHARGING.set(false);
      }
   }

   public static boolean wrathOfOlympus(ServerPlayerEntity player) {
      ServerWorld world = player.getServerWorld();
      HitResult hit = player.raycast(48.0, 0.0F, false);
      if (hit.getType() != HitResult.Type.BLOCK) {
         ActivePowers.fail(player, "Look at the ground within 48 blocks.");
         return false;
      }

      BlockPos pos = ((BlockHitResult)hit).getBlockPos();
      Vec3d impact = Vec3d.ofBottomCenter(pos.up());
      bolt(world, impact);
      world.playSound(null, pos, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 2.0F, 0.8F);
      DISCHARGING.set(true);
      try {
         for (LivingEntity target : hostilesNear(world, impact, 3.5, player)) {
            target.damage(world, lightning(world, player), 14.0F);
            target.setOnFireFor(4.0F);
         }

         List<LivingEntity> chained = new ArrayList<>(hostilesNear(world, impact, 10.0, player));
         chained.removeIf(e -> e.squaredDistanceTo(impact) <= 3.5 * 3.5);
         chained.sort((a, b) -> Double.compare(a.squaredDistanceTo(impact), b.squaredDistanceTo(impact)));
         Vec3d previous = impact.add(0, 1, 0);
         for (int i = 0; i < chained.size() && i < 8; i++) {
            LivingEntity target = chained.get(i);
            Vec3d at = target.getPos().add(0, target.getHeight() / 2, 0);
            sparks(world, previous, at);
            bolt(world, target.getPos());
            target.timeUntilRegen = 0;
            target.damage(world, lightning(world, player), 8.0F);
            previous = at;
         }
      } finally {
         DISCHARGING.set(false);
      }

      return true;
   }
}
