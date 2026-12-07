package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

/** Hades: Soul Harvest, Death's Bargain, Shadow Step, Ferryman's Toll and the Hades Divine gear. */
public final class HadesPowers {
   private HadesPowers() {
   }

   public static void register() {
      ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
         if (source.getAttacker() instanceof ServerPlayerEntity player && entity instanceof Monster && Powers.has(PlayerProgressionSync.get(player), Powers.SOUL_HARVEST)) {
            soulHarvest(player, entity);
         }
      });
      ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
         if (entity instanceof ServerPlayerEntity player) {
            GodPlayerData data = PlayerProgressionSync.get(player);
            long now = player.getServerWorld().getTime();
            if (Powers.has(data, Powers.DEATHS_BARGAIN) && (!data.onCooldown(Powers.DEATHS_BARGAIN.id(), now) || com.greekgods.mod.util.DebugTotem.isHolding(player))) {
               data.startCooldown(Powers.DEATHS_BARGAIN.id(), now, Powers.DEATHS_BARGAIN.cooldownTicks());
               player.setHealth(player.getMaxHealth() / 2.0F);
               ServerWorld world = player.getServerWorld();
               world.spawnParticles(ParticleTypes.SOUL, player.getX(), player.getBodyY(0.5), player.getZ(), 40, 0.6, 0.8, 0.6, 0.05);
               world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 0.8F, 0.6F);
               player.sendMessage(Text.literal("Death's Bargain: Hades sends you back.").formatted(Formatting.DARK_GRAY), true);
               PlayerProgressionSync.markDirty(player);
               return false;
            }
         }

         return true;
      });
      // Ferryman's Toll: keep half your experience levels (the lost half drops orbs, see PlayerEntityMixin).
      ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
         if (!alive && PlayerProgressionSync.get(newPlayer).hasFlag("hades:ferryman")
            && !newPlayer.getServerWorld().getGameRules().getBoolean(net.minecraft.world.GameRules.KEEP_INVENTORY)) {
            newPlayer.setExperienceLevel(oldPlayer.experienceLevel / 2);
         }
      });
      AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
         if (!world.isClient && player.hasStatusEffect(ModEffects.SHADOW_FORM)) {
            endShadow(player);
         }

         return ActionResult.PASS;
      });
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTicks() % 5 != 0) {
            return;
         }

         for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            tick(player, server.getTicks() % 20 == 0);
         }
      });
   }

   public static boolean keepsXp(ServerPlayerEntity player) {
      return PlayerProgressionSync.get(player).hasFlag("hades:ferryman");
   }

   private static void soulHarvest(ServerPlayerEntity player, LivingEntity victim) {
      ServerWorld world = player.getServerWorld();
      if (world.random.nextFloat() >= 0.3F) {
         return;
      }

      int souls = Math.max(1, Math.min(4, (int)Math.ceil(victim.getMaxHealth() / 20.0F)));
      player.heal(souls);
      Vec3d from = victim.getPos().add(0, victim.getHeight() / 2, 0);
      Vec3d to = player.getPos().add(0, 1, 0);
      for (int s = 0; s < souls; s++) {
         for (int i = 0; i <= 8; i++) {
            Vec3d p = from.lerp(to, i / 8.0);
            world.spawnParticles(ParticleTypes.SOUL, p.x, p.y + s * 0.15, p.z, 1, 0.05, 0.05, 0.05, 0.0);
         }
      }

      world.playSound(null, player.getBlockPos(), SoundEvents.PARTICLE_SOUL_ESCAPE.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
   }

   public static boolean shadowStep(ServerPlayerEntity player) {
      player.addStatusEffect(new StatusEffectInstance(ModEffects.SHADOW_FORM, 160, 0));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 160, 0, false, false, true));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1, false, false, true));
      ServerWorld world = player.getServerWorld();
      world.spawnParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getBodyY(0.5), player.getZ(), 30, 0.4, 0.8, 0.4, 0.02);
      world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.6F, 0.5F);
      loseTrack(player, 32.0);
      return true;
   }

   private static void endShadow(net.minecraft.entity.player.PlayerEntity player) {
      player.removeStatusEffect(ModEffects.SHADOW_FORM);
      player.removeStatusEffect(StatusEffects.INVISIBILITY);
      player.removeStatusEffect(StatusEffects.SPEED);
   }

   private static void loseTrack(ServerPlayerEntity player, double radius) {
      for (MobEntity mob : player.getServerWorld().getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(radius), m -> m.getTarget() == player)) {
         mob.setTarget(null);
      }
   }

   private static void tick(ServerPlayerEntity player, boolean everySecond) {
      if (player.hasStatusEffect(ModEffects.SHADOW_FORM)) {
         loseTrack(player, 24.0);
         if (everySecond) {
            player.getServerWorld().spawnParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 0.1, player.getZ(), 3, 0.2, 0.05, 0.2, 0.0);
         }
      }

      // Helm of Darkness: invisible while sneaking.
      if (player.isSneaking() && player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.HELM_OF_DARKNESS)) {
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 15, 0, true, false, false));
      }

      // Full Hades Divine set: undead leave you alone unless you attack them.
      if (everySecond && RepairableArmorItem.isWearingFullSet(player, MaterialSystem.HADES_DIVINE_ARMOR)
         && PlayerProgressionSync.get(player).hasFlag("divine_shard_hades:unlocked")) {
         for (MobEntity mob : player.getServerWorld().getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(32.0),
            m -> m.getTarget() == player && m.getType().isIn(EntityTypeTags.UNDEAD) && m.getAttacker() != player)) {
            mob.setTarget(null);
         }
      }
   }
}
