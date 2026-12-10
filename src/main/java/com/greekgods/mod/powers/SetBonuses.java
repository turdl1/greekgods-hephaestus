package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.god.God;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/**
 * Full divine set bonuses that strike back at whoever hurts you, in the spirit of the Hephaestus set (attackers catch
 * fire). Zeus' shock is in ZeusPowers, Athena's Last Stand in AthenaPowers, Demeter's Verdant in DemeterPowers, Hermes'
 * Talaria fall immunity in HermesPowers and Poseidon's water bonus in PoseidonPowers; the reactions are here.
 * <p>
 * Every set bonus needs the god's Level 9 (its divine shard flag) to still be held.
 */
public final class SetBonuses {
   /** Athena: how long an attacker stays Exposed, and how much harder you hit Exposed enemies. */
   public static final int EXPOSED_TICKS = 100;
   public static final float EXPOSED_BONUS = 0.3F;
   /** Hermes: chance to dodge an attack completely. */
   public static final float DODGE_CHANCE = 0.2F;
   private static final List<RegistryEntry<StatusEffect>> MAENAD_AILMENTS = List.of(StatusEffects.SLOWNESS, StatusEffects.WEAKNESS, StatusEffects.POISON, StatusEffects.MINING_FATIGUE);
   private static final ThreadLocal<Boolean> REACTING = ThreadLocal.withInitial(() -> false);
   private record Mark(UUID by, long until) {
   }

   private static final Map<LivingEntity, Mark> EXPOSED = new WeakHashMap<>();

   private SetBonuses() {
   }

   /** True when the player wears all four pieces of {@code god}'s divine armor and still holds that god's Level 9. */
   public static boolean fullSet(ServerPlayerEntity player, God god, ArmorMaterial material) {
      return RepairableArmorItem.isWearingFullSet(player, material) && PlayerProgressionSync.get(player).hasFlag("divine_shard_" + god.id + ":unlocked");
   }

   public static void register() {
      ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
         if (blocked || REACTING.get() || !(entity instanceof ServerPlayerEntity player) || !player.isAlive()
            || !(source.getAttacker() instanceof LivingEntity attacker) || attacker == player || !attacker.isAlive()) {
            return;
         }

         REACTING.set(true);
         try {
            react(player, player.getServerWorld(), attacker);
         } finally {
            REACTING.set(false);
         }
      });
      // Hermes (Talaria): a chance to dodge any attack from a mob or player.
      ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
         if (entity instanceof ServerPlayerEntity player && source.getAttacker() instanceof LivingEntity attacker && attacker != player
            && player.getRandom().nextFloat() < DODGE_CHANCE && fullSet(player, God.HERMES, MaterialSystem.HERMES_DIVINE_ARMOR)) {
            ServerWorld world = player.getServerWorld();
            world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getBodyY(0.5), player.getZ(), 12, 0.4, 0.5, 0.4, 0.05);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_BREEZE_JUMP, SoundCategory.PLAYERS, 0.7F, 1.8F);
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 1, true, false, true));
            return false;
         }

         return true;
      });
      // Dionysus (Maenad): every kill sends you into a frenzy.
      ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, killed) -> {
         if (killer instanceof ServerPlayerEntity player && fullSet(player, God.DIONYSUS, MaterialSystem.DIONYSUS_DIVINE_ARMOR)) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 0));
            world.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getBodyY(0.7), player.getZ(), 12, 0.4, 0.5, 0.4, 0.0);
         }
      });
   }

   private static void react(ServerPlayerEntity player, ServerWorld world, LivingEntity attacker) {
      long now = world.getTime();
      Vec3d at = attacker.getPos().add(0, attacker.getHeight() / 2, 0);
      // Athena: the attacker is Exposed (glows, weakened) and your hits on it land harder.
      if (fullSet(player, God.ATHENA, MaterialSystem.ATHENA_DIVINE_ARMOR)) {
         attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, EXPOSED_TICKS, 0), player);
         attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, EXPOSED_TICKS, 0), player);
         EXPOSED.put(attacker, new Mark(player.getUuid(), now + EXPOSED_TICKS));
         world.spawnParticles(ParticleTypes.ENCHANTED_HIT, at.x, at.y, at.z, 8, 0.3, 0.4, 0.3, 0.1);
      }

      // Demeter: roots snare the attacker.
      if (fullSet(player, God.DEMETER, MaterialSystem.DEMETER_DIVINE_ARMOR)) {
         attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 3), player);
         world.spawnParticles(ParticleTypes.COMPOSTER, attacker.getX(), attacker.getY() + 0.2, attacker.getZ(), 15, 0.4, 0.2, 0.4, 0.0);
         world.playSound(null, attacker.getBlockPos(), SoundEvents.BLOCK_ROOTS_PLACE, SoundCategory.PLAYERS, 1.0F, 0.8F);
      }

      // Dionysus: the attacker is struck by a random ailment.
      if (fullSet(player, God.DIONYSUS, MaterialSystem.DIONYSUS_DIVINE_ARMOR)) {
         // Only ailments the attacker can get (undead ignore Poison).
         java.util.List<StatusEffectInstance> options = new java.util.ArrayList<>();
         for (RegistryEntry<StatusEffect> ailment : MAENAD_AILMENTS) {
            StatusEffectInstance instance = new StatusEffectInstance(ailment, 100, 1);
            if (attacker.canHaveStatusEffect(instance)) {
               options.add(instance);
            }
         }

         if (!options.isEmpty()) {
            attacker.addStatusEffect(options.get(world.random.nextInt(options.size())), player);
         }

         world.spawnParticles(ParticleTypes.WITCH, at.x, at.y, at.z, 8, 0.3, 0.4, 0.3, 0.0);
      }

      // Poseidon: a wave hurls a nearby attacker away.
      if (fullSet(player, God.POSEIDON, MaterialSystem.POSEIDON_DIVINE_ARMOR) && attacker.squaredDistanceTo(player) < 36.0) {
         Vec3d away = attacker.getPos().subtract(player.getPos()).multiply(1.0, 0.0, 1.0);
         away = away.lengthSquared() < 1.0E-4 ? player.getRotationVector().multiply(1.0, 0.0, 1.0) : away;
         attacker.takeKnockback(1.6, -away.x, -away.z);
         attacker.extinguish();
         attacker.damage(world, world.getDamageSources().drown(), 2.0F);
         world.spawnParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 40, 0.5, 0.5, 0.5, 0.2);
         world.spawnParticles(ParticleTypes.BUBBLE_POP, at.x, at.y, at.z, 15, 0.4, 0.4, 0.4, 0.05);
         world.playSound(null, attacker.getBlockPos(), SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS, 1.0F, 1.0F);
      }

      // Hades: the attacker withers, and you drain a little of its life.
      if (fullSet(player, God.HADES, MaterialSystem.HADES_DIVINE_ARMOR)) {
         attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 0), player);
         player.heal(2.0F);
         world.spawnParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 6, 0.3, 0.4, 0.3, 0.02);
      }
   }

   /** Athena: extra damage on an enemy you Exposed. Called with the raw damage before armor. */
   public static float exposedBonus(LivingEntity victim, DamageSource source, float amount) {
      if (!(source.getAttacker() instanceof ServerPlayerEntity player)) {
         return amount;
      }

      Mark mark = EXPOSED.get(victim);
      if (mark == null) {
         return amount;
      }

      if (mark.until() < victim.getWorld().getTime()) {
         EXPOSED.remove(victim);
         return amount;
      }

      return mark.by().equals(player.getUuid()) && fullSet(player, God.ATHENA, MaterialSystem.ATHENA_DIVINE_ARMOR) ? amount * (1.0F + EXPOSED_BONUS) : amount;
   }
}
