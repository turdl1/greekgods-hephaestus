package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

/**
 * Hermes: Double Jump, Windstep and the Wall Run ascension. Movement itself is done on the client (see the client tick);
 * the server is told about it so fall damage is forgiven and Momentum can be granted as a speed bonus.
 */
public final class HermesPowers {
   public static final int MOVE_WALL_RUN = 1;
   public static final int MOVE_AIR_DASH = 2;
   public static final int MOVE_QUICKSTEP = 3;
   public static final int MAX_MOMENTUM = 4;
   private static final Identifier MOMENTUM_ID = Identifier.of("greekgods", "hermes_momentum");
   private static final Identifier ARMOR_SPEED_ID = Identifier.of("greekgods", "hermes_divine_speed");
   private static final Map<UUID, int[]> MOMENTUM = new HashMap<>(); // [stacks, ticks since last wall run]

   private HermesPowers() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            tickMomentum(player);
            if (server.getTicks() % 20 == 0) {
               tickArmor(player);
            }
         }
      });
      // Talaria (full Hermes Divine set): no fall damage.
      ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !(entity instanceof ServerPlayerEntity player
         && source.isOf(DamageTypes.FALL)
         && RepairableArmorItem.isWearingFullSet(player, MaterialSystem.HERMES_DIVINE_ARMOR)
         && PlayerProgressionSync.get(player).hasFlag("divine_shard_hermes:unlocked")));
   }

   public static boolean windstep(ServerPlayerEntity player) {
      ServerWorld world = player.getServerWorld();
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 2));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 600, 0));
      world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2, player.getZ(), 30, 0.5, 0.1, 0.5, 0.05);
      world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_BREEZE_WIND_BURST.value(), SoundCategory.PLAYERS, 0.8F, 1.3F);
      return true;
   }

   public static void onDoubleJump(ServerPlayerEntity player) {
      if (!Powers.has(PlayerProgressionSync.get(player), Powers.DOUBLE_JUMP)) {
         return;
      }

      player.fallDistance = 0.0F;
      player.getServerWorld().spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 8, 0.3, 0.05, 0.3, 0.02);
      player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_BREEZE_JUMP, SoundCategory.PLAYERS, 0.4F, 1.6F);
   }

   public static void onMove(ServerPlayerEntity player, int action) {
      GodPlayerData data = PlayerProgressionSync.get(player);
      if (!Powers.has(data, Powers.WALL_RUN)) {
         return;
      }

      player.fallDistance = 0.0F;
      if (action == MOVE_WALL_RUN) {
         int[] state = MOMENTUM.computeIfAbsent(player.getUuid(), uuid -> new int[2]);
         state[0] = Math.min(MAX_MOMENTUM, state[0] + 1);
         state[1] = 0;
      } else if (action == MOVE_AIR_DASH) {
         player.getServerWorld().spawnParticles(ParticleTypes.GUST, player.getX(), player.getBodyY(0.5), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_BREEZE_SHOOT, SoundCategory.PLAYERS, 0.5F, 1.5F);
      }
   }

   public static int momentum(ServerPlayerEntity player) {
      int[] state = MOMENTUM.get(player.getUuid());
      return state == null ? 0 : state[0];
   }

   /** Momentum is kept while airborne or wall running and fades after a few seconds of walking on the ground. */
   private static void tickMomentum(ServerPlayerEntity player) {
      int[] state = MOMENTUM.get(player.getUuid());
      EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
      if (speed == null) {
         return;
      }

      int stacks = 0;
      if (state != null) {
         if (player.isOnGround()) {
            state[1]++;
            if (state[1] > 60 && state[1] % 20 == 0) {
               state[0]--;
            }
         }

         if (state[0] <= 0 || !Powers.has(PlayerProgressionSync.get(player), Powers.WALL_RUN)) {
            MOMENTUM.remove(player.getUuid());
         } else {
            stacks = state[0];
         }
      }

      EntityAttributeModifier current = speed.getModifier(MOMENTUM_ID);
      double wanted = 0.06 * stacks;
      if (current == null ? wanted > 0.0 : current.value() != wanted) {
         speed.removeModifier(MOMENTUM_ID);
         if (wanted > 0.0) {
            speed.addTemporaryModifier(new EntityAttributeModifier(MOMENTUM_ID, wanted, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         }
      }
   }

   /** Hermes Divine armor: +3% speed per piece. */
   private static void tickArmor(ServerPlayerEntity player) {
      EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
      if (speed == null) {
         return;
      }

      int pieces = RepairableArmorItem.countPieces(player, MaterialSystem.HERMES_DIVINE_ARMOR);
      double wanted = 0.03 * pieces;
      EntityAttributeModifier current = speed.getModifier(ARMOR_SPEED_ID);
      if (current == null ? wanted > 0.0 : current.value() != wanted) {
         speed.removeModifier(ARMOR_SPEED_ID);
         if (wanted > 0.0) {
            speed.addTemporaryModifier(new EntityAttributeModifier(ARMOR_SPEED_ID, wanted, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         }
      }
   }
}
