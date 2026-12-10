package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Athena full-set bonus Last Stand. (Owl's Sight is drawn client-side, see ClientHooks.) */
public final class AthenaPowers {
   public static final String OWL_SIGHT_FLAG = "athena:owl_sight";
   public static final long LAST_STAND_COOLDOWN = 900L;

   private AthenaPowers() {
   }

   public static void register() {
      ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
         if (entity instanceof ServerPlayerEntity player && player.isAlive()) {
            tryLastStand(player);
         }
      });
   }

   private static void tryLastStand(ServerPlayerEntity player) {
      if (player.getHealth() >= player.getMaxHealth() * 0.4F || !RepairableArmorItem.isWearingFullSet(player, MaterialSystem.ATHENA_DIVINE_ARMOR)) {
         return;
      }

      ServerWorld world = player.getServerWorld();
      GodPlayerData data = PlayerProgressionSync.get(player);
      if (!data.hasFlag("divine_shard_athena:unlocked")) {
         return; // the set bonus needs Athena Level 9 to still be held
      }

      long now = world.getTime();
      if (data.onCooldown("last_stand", now) && !com.greekgods.mod.util.DebugTotem.isHolding(player)) {
         return;
      }

      data.startCooldown("last_stand", now, LAST_STAND_COOLDOWN);
      PlayerProgressionSync.markDirty(player);
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 1));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 160, 1));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 0));
      // A shield bash throws back every hostile mob around you.
      for (net.minecraft.entity.LivingEntity mob : ActivePowers.hostilesAround(player, 5.0)) {
         net.minecraft.util.math.Vec3d away = mob.getPos().subtract(player.getPos());
         mob.takeKnockback(1.5, -away.x, -away.z);
      }

      world.spawnParticles(ParticleTypes.ENCHANTED_HIT, player.getX(), player.getBodyY(0.5), player.getZ(), 30, 0.5, 0.8, 0.5, 0.2);
      world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 0.6F);
      player.sendMessage(Text.literal("Last Stand! Athena shields you.").formatted(Formatting.AQUA), true);
   }
}
