package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Dionysus: Intoxication, and the potion-drinking bonuses (Vintage, Bottomless Cup, Divine Revelry, divine armor). */
public final class DionysusPowers {
   private static final List<RegistryEntry<StatusEffect>> AILMENTS = List.of(StatusEffects.SLOWNESS, StatusEffects.WEAKNESS, StatusEffects.POISON, StatusEffects.NAUSEA);

   private DionysusPowers() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTicks() % 40 != 0) {
            return;
         }

         for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.hasStatusEffect(ModEffects.INTOXICATED)) {
               ServerWorld world = player.getServerWorld();
               world.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getBodyY(0.7), player.getZ(), 10, 0.6, 0.5, 0.6, 0.0);
               for (LivingEntity target : ActivePowers.hostilesAround(player, 8.0)) {
                  RegistryEntry<StatusEffect> effect = AILMENTS.get(world.random.nextInt(AILMENTS.size()));
                  target.addStatusEffect(new StatusEffectInstance(effect, 100, 0), player);
                  world.spawnParticles(ParticleTypes.WITCH, target.getX(), target.getBodyY(0.8), target.getZ(), 4, 0.3, 0.3, 0.3, 0.0);
               }
            }
         }
      });
   }

   public static boolean intoxication(ServerPlayerEntity player) {
      player.addStatusEffect(new StatusEffectInstance(ModEffects.INTOXICATED, 400, 0));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 0));
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 0));
      player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WANDERING_TRADER_DRINK_POTION, SoundCategory.PLAYERS, 1.0F, 0.7F);
      return true;
   }

   /**
    * Called when a player drinks a potion. Returns the effects to apply instead of the potion's own
    * (durations and amplifiers adjusted), and may give the potion back (Bottomless Cup).
    */
   public static List<StatusEffectInstance> adjustDrink(ServerPlayerEntity player, ItemStack potion, List<StatusEffectInstance> effects) {
      GodPlayerData data = PlayerProgressionSync.get(player);
      float duration = 1.0F;
      if (data.hasFlag("dionysus:vintage")) {
         duration += 0.25F;
      }

      duration += 0.05F * RepairableArmorItem.countPieces(player, MaterialSystem.DIONYSUS_DIVINE_ARMOR);
      long day = player.getServerWorld().getTimeOfDay() / 24000L;
      boolean revelry = Powers.has(data, Powers.DIVINE_REVELRY) && data.revelryDay != day && !effects.isEmpty();
      if (revelry) {
         data.revelryDay = day;
         PlayerProgressionSync.markDirty(player);
         player.sendMessage(Text.literal("Divine Revelry!").formatted(Formatting.DARK_PURPLE), true);
         player.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getBodyY(0.8), player.getZ(), 15, 0.4, 0.4, 0.4, 0.0);
      }

      List<StatusEffectInstance> result = new java.util.ArrayList<>(effects.size());
      for (StatusEffectInstance effect : effects) {
         boolean beneficial = effect.getEffectType().value().getCategory() == StatusEffectCategory.BENEFICIAL;
         int amplifier = revelry && beneficial ? effect.getAmplifier() * 2 + 1 : effect.getAmplifier();
         int ticks = effect.getEffectType().value().isInstant() || !beneficial ? effect.getDuration() : Math.round(effect.getDuration() * duration);
         result.add(new StatusEffectInstance(effect.getEffectType(), ticks, amplifier, effect.isAmbient(), effect.shouldShowParticles(), effect.shouldShowIcon()));
      }

      if (data.hasFlag("dionysus:bottomless_cup") && player.getRandom().nextFloat() < 0.25F) {
         ItemStack copy = potion.copyWithCount(1);
         if (!player.getInventory().insertStack(copy)) {
            player.dropItem(copy, false);
         }

         player.sendMessage(Text.literal("Your cup refills.").formatted(Formatting.DARK_PURPLE), true);
      }

      return result;
   }
}
