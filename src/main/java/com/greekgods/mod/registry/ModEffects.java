package com.greekgods.mod.registry;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class ModEffects {
   /** Display-only timer for the active vow power's recharge; the real cooldown lives in the player's data. */
   public static final RegistryEntry<StatusEffect> VOW_COOLDOWN = register("vow_cooldown", new MarkerEffect(StatusEffectCategory.NEUTRAL, 0x8A7BD0));
   public static final RegistryEntry<StatusEffect> FROST_COOLDOWN = register("frost_cooldown", new MarkerEffect(StatusEffectCategory.NEUTRAL, 0x9BE3F0));
   /** Instant heal of 1 heart per level (food "health restoration"). */
   public static final RegistryEntry<StatusEffect> RESTORATION = register("restoration", new RestorationEffect());
   /** +10% XP gained per level. */
   public static final RegistryEntry<StatusEffect> INSIGHT = register("insight", new MarkerEffect(StatusEffectCategory.BENEFICIAL, 0x7FE36A));
   /** Smite rework: the afflicted mob deals 10% less damage per level. */
   public static final RegistryEntry<StatusEffect> SMITTEN = register("smitten", new MarkerEffect(StatusEffectCategory.HARMFUL, 0xF0E6A0));
   /** Momentum (Efficiency rework): +50% block break speed. */
   public static final RegistryEntry<StatusEffect> MOMENTUM = register(
      "momentum",
      new MarkerEffect(StatusEffectCategory.BENEFICIAL, 0xE0B040)
         .addAttributeModifier(
            EntityAttributes.BLOCK_BREAK_SPEED, Identifier.of("greekgods", "effect.momentum"), 0.5, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
         )
   );
   /** Athena's Aegis Stance: reflects projectiles while active (resistance is applied separately). */
   public static final RegistryEntry<StatusEffect> AEGIS_STANCE = register("aegis_stance", new MarkerEffect(StatusEffectCategory.BENEFICIAL, 0x5AA0E0));
   /** Hephaestus's Forgeheart: melee hits ignite. */
   public static final RegistryEntry<StatusEffect> FORGEHEART = register("forgeheart", new MarkerEffect(StatusEffectCategory.BENEFICIAL, 0xE07020));

   /** Zeus: Static Charge. Striking a charged mob releases a burst. */
   public static final RegistryEntry<StatusEffect> CHARGED = register("charged", new MarkerEffect(StatusEffectCategory.HARMFUL, 0x9AD8FF));
   /** Dionysus: Intoxication (nearby hostile mobs are afflicted while it lasts). */
   public static final RegistryEntry<StatusEffect> INTOXICATED = register("intoxicated", new MarkerEffect(StatusEffectCategory.BENEFICIAL, 0x9A3AA0));
   /** Hades: Shadow Step. */
   public static final RegistryEntry<StatusEffect> SHADOW_FORM = register("shadow_form", new MarkerEffect(StatusEffectCategory.BENEFICIAL, 0x2A2238));
   /** Fire Poison: keeps the target burning. */
   public static final RegistryEntry<StatusEffect> SEARING = register("searing", new SearingEffect());

   private ModEffects() {
   }

   private static RegistryEntry<StatusEffect> register(String name, StatusEffect effect) {
      return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("greekgods", name), effect);
   }

   public static void init() {
   }

   public static class MarkerEffect extends StatusEffect {
      public MarkerEffect(StatusEffectCategory category, int color) {
         super(category, color);
      }
   }

   public static class SearingEffect extends StatusEffect {
      public SearingEffect() {
         super(StatusEffectCategory.HARMFUL, 0xE8641E);
      }

      @Override
      public boolean canApplyUpdateEffect(int duration, int amplifier) {
         return duration % 10 == 0;
      }

      @Override
      public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
         if (!entity.isFireImmune() && !entity.isWet()) {
            entity.setFireTicks(Math.max(entity.getFireTicks(), 20));
         }

         return true;
      }
   }

   public static class RestorationEffect extends InstantStatusEffect {
      public RestorationEffect() {
         super(StatusEffectCategory.BENEFICIAL, 0xF26B8A);
      }

      @Override
      public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
         entity.heal(2.0F * (amplifier + 1));
         return true;
      }

      @Override
      public void applyInstantEffect(ServerWorld world, @Nullable Entity effectEntity, @Nullable Entity attacker, LivingEntity target, int amplifier, double proximity) {
         target.heal((float)(proximity * 2.0 * (amplifier + 1)));
      }
   }
}
