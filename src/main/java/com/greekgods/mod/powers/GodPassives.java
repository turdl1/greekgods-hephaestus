package com.greekgods.mod.powers;

import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Small permanent level rewards that are plain attribute bonuses, plus the few that only apply in some places
 * (re-checked every second). Everything is keyed by the level's flag, so a vow switch removes it automatically.
 */
public final class GodPassives {
   private record Bonus(String flag, RegistryEntry<EntityAttribute> attribute, Identifier id, double amount, Operation operation) {
   }

   private static final List<Bonus> BONUSES = new ArrayList<>();

   static {
      bonus("hermes:fleet_foot", EntityAttributes.MOVEMENT_SPEED, 0.05, Operation.ADD_MULTIPLIED_BASE);
      bonus("hermes:light_step", EntityAttributes.SAFE_FALL_DISTANCE, 2.0, Operation.ADD_VALUE);
      bonus("hermes:stride", EntityAttributes.SNEAKING_SPEED, 0.3, Operation.ADD_VALUE);
      bonus("hermes:ascension", EntityAttributes.FALL_DAMAGE_MULTIPLIER, -0.75, Operation.ADD_MULTIPLIED_TOTAL);
      bonus("zeus:herald", EntityAttributes.ATTACK_DAMAGE, 0.5, Operation.ADD_VALUE);
      bonus("zeus:vigor", EntityAttributes.ATTACK_SPEED, 0.1, Operation.ADD_MULTIPLIED_BASE);
      bonus("poseidon:sea_legs", EntityAttributes.WATER_MOVEMENT_EFFICIENCY, 0.15, Operation.ADD_VALUE);
      bonus("poseidon:gills", EntityAttributes.OXYGEN_BONUS, 1.0, Operation.ADD_VALUE);
      bonus("poseidon:angler", EntityAttributes.LUCK, 1.0, Operation.ADD_VALUE);
      bonus("poseidon:depth_walker", EntityAttributes.WATER_MOVEMENT_EFFICIENCY, 0.3, Operation.ADD_VALUE);
      bonus("poseidon:blessing", EntityAttributes.OXYGEN_BONUS, 2.0, Operation.ADD_VALUE);
      bonus("poseidon:blessing", EntityAttributes.WATER_MOVEMENT_EFFICIENCY, 0.2, Operation.ADD_VALUE);
      bonus("poseidon:blessing", EntityAttributes.LUCK, 1.0, Operation.ADD_VALUE);
      bonus("hades:nether_born", EntityAttributes.BURNING_TIME, -0.5, Operation.ADD_MULTIPLIED_BASE);
      bonus("demeter:harvest_blessing", EntityAttributes.MAX_ABSORPTION, 2.0, Operation.ADD_VALUE);
      bonus("poseidon:deep_domain", EntityAttributes.MAX_ABSORPTION, 2.0, Operation.ADD_VALUE);
      bonus("poseidon:seafarer", EntityAttributes.SUBMERGED_MINING_SPEED, 0.8, Operation.ADD_VALUE);
   }

   private static final Identifier DEEP_DOMAIN_SPEED = Identifier.of("greekgods", "passive/deep_domain_speed");
   private static final Identifier DEEP_DOMAIN_HEART = Identifier.of("greekgods", "passive/deep_domain_heart");
   private static final Identifier SOUL_WALKER_SPEED = Identifier.of("greekgods", "passive/soul_walker_speed");
   private static final Identifier ASHEN_HIDE_ARMOR = Identifier.of("greekgods", "passive/ashen_hide_armor");

   private GodPassives() {
   }

   private static void bonus(String flag, RegistryEntry<EntityAttribute> attribute, double amount, Operation operation) {
      String path = "passive/" + flag.replace(':', '_') + "_" + BONUSES.size();
      BONUSES.add(new Bonus(flag, attribute, Identifier.of("greekgods", path), amount, operation));
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTicks() % 20 == 0) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
               tick(player, PlayerProgressionSync.get(player));
            }
         }
      });
   }

   /** Makes the player's permanent attribute bonuses match their flags. */
   public static void sync(ServerPlayerEntity player, GodPlayerData data) {
      // 1.2 gave Hermes Level 5 a step-height bonus; it was removed in 1.3.
      EntityAttributeInstance step = player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
      if (step != null) {
         step.removeModifier(Identifier.of("greekgods", "passive/hermes_stride_2"));
      }

      for (Bonus bonus : BONUSES) {
         EntityAttributeInstance instance = player.getAttributeInstance(bonus.attribute);
         if (instance == null) {
            continue;
         }

         instance.removeModifier(bonus.id);
         if (data.hasFlag(bonus.flag)) {
            instance.addPersistentModifier(new EntityAttributeModifier(bonus.id, bonus.amount, bonus.operation));
         }
      }
   }

   private static void setConditional(ServerPlayerEntity player, RegistryEntry<EntityAttribute> attribute, Identifier id, boolean on, double amount, Operation op) {
      EntityAttributeInstance instance = player.getAttributeInstance(attribute);
      if (instance == null) {
         return;
      }

      boolean has = instance.hasModifier(id);
      if (on && !has) {
         instance.addTemporaryModifier(new EntityAttributeModifier(id, amount, op));
      } else if (!on && has) {
         instance.removeModifier(id);
      }
   }

   private static void tick(ServerPlayerEntity player, GodPlayerData data) {
      // Hades: Soul Walker (soul sand/soil) and Ashen Hide (in the Nether)
      BlockState below = player.getWorld().getBlockState(player.getBlockPos().down());
      boolean onSoul = below.isOf(Blocks.SOUL_SAND) || below.isOf(Blocks.SOUL_SOIL) || player.getWorld().getBlockState(player.getBlockPos()).isOf(Blocks.SOUL_SAND);
      setConditional(player, EntityAttributes.MOVEMENT_SPEED, SOUL_WALKER_SPEED, data.hasFlag("hades:soul_walker") && onSoul, 0.35, Operation.ADD_MULTIPLIED_BASE);
      boolean nether = player.getWorld().getRegistryKey() == World.NETHER;
      setConditional(player, EntityAttributes.ARMOR, ASHEN_HIDE_ARMOR, data.hasFlag("hades:ashen_hide") && nether, 2.0, Operation.ADD_VALUE);
      // Hades: Death's Door
      if (data.hasFlag("hades:deaths_door") && player.getHealth() <= 6.0F) {
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 0, true, false, true));
      }

      // Poseidon: Seafarer works like Conduit Power without the effect: you never run out of air underwater (and mine
      // at full speed there, see the attribute bonus). Night Diver's clear sight is client side (ClientPlayerEntityMixin).
      if (player.isSubmergedInWater() && data.hasFlag("poseidon:seafarer")) {
         player.setAir(player.getMaxAir());
      }

      // Poseidon: Deep Domain speed
      boolean domain = Powers.has(data, Powers.DEEP_DOMAIN) && PoseidonPowers.inDomain(player);
      setConditional(player, EntityAttributes.MOVEMENT_SPEED, DEEP_DOMAIN_SPEED, domain, 0.15, Operation.ADD_MULTIPLIED_BASE);
      // ... and an extra heart that only exists while you are in your domain (it regenerates like any other heart).
      setConditional(player, EntityAttributes.MAX_HEALTH, DEEP_DOMAIN_HEART, domain, 2.0, Operation.ADD_VALUE);
      // Dionysus: Strong Constitution and Iron Stomach
      if (data.hasFlag("dionysus:constitution") && player.hasStatusEffect(StatusEffects.NAUSEA)) {
         player.removeStatusEffect(StatusEffects.NAUSEA);
      }

      if (data.hasFlag("dionysus:iron_stomach")) {
         if (player.hasStatusEffect(StatusEffects.POISON)) {
            player.removeStatusEffect(StatusEffects.POISON);
         }

         if (player.hasStatusEffect(StatusEffects.HUNGER)) {
            player.removeStatusEffect(StatusEffects.HUNGER);
         }
      }
   }
}
