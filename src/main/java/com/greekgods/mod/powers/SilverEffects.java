package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

/** Silver against the undead: +40% weapon damage, a bright chime and blue soul-fire particles. */
public final class SilverEffects {
   public static final float UNDEAD_BONUS = 0.4F;

   private SilverEffects() {
   }

   public static boolean isSilver(MaterialSystem.Material material) {
      return material == MaterialSystem.Material.SILVER || material == MaterialSystem.Material.DEMETER_DIVINE;
   }

   public static boolean isUndead(Entity target) {
      return target instanceof LivingEntity && target.getType().isIn(EntityTypeTags.UNDEAD);
   }

   public static float bonus(MaterialSystem.Material material, Entity target, float baseDamage) {
      return isSilver(material) && isUndead(target) ? baseDamage * UNDEAD_BONUS : 0.0F;
   }

   public static void play(ServerWorld world, LivingEntity target) {
      world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getBodyY(0.6), target.getZ(), 14, 0.3, 0.4, 0.3, 0.03);
      world.spawnParticles(ParticleTypes.SOUL, target.getX(), target.getBodyY(0.8), target.getZ(), 4, 0.25, 0.3, 0.25, 0.02);
      world.playSound(null, target.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 1.6F);
      world.playSound(null, target.getBlockPos(), SoundEvents.PARTICLE_SOUL_ESCAPE.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
   }
}
