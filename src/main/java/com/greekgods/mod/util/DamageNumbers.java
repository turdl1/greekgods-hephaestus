package com.greekgods.mod.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Debug Totem: while a player within 32 blocks holds one, every bit of damage dealt nearby pops up as a floating
 * number (damage after armor and enchantments, in health points).
 */
public final class DamageNumbers {
   private static final String TAG = "greekgods_damage_number";
   private static final int LIFETIME = 25;
   private static final List<Popup> POPUPS = new ArrayList<>();

   private record Popup(DisplayEntity.TextDisplayEntity entity, int[] age) {
   }

   private DamageNumbers() {
   }

   public static void register() {
      ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
         if (entity.getWorld() instanceof ServerWorld world && watched(world, entity)) {
            Text text = blocked
               ? Text.literal("Blocked").formatted(Formatting.GRAY)
               : Text.literal(String.format(Locale.ROOT, "%.1f", damageTaken)).formatted(damageTaken >= 10.0F ? Formatting.GOLD : Formatting.RED);
            spawn(world, entity, text);
         }
      });
      ServerTickEvents.END_SERVER_TICK.register(server -> tick());
      // Leftovers from a world that was closed while numbers were showing.
      ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
         if (entity.getCommandTags().contains(TAG) && POPUPS.stream().noneMatch(popup -> popup.entity == entity)) {
            entity.discard();
         }
      });
   }

   private static boolean watched(ServerWorld world, LivingEntity victim) {
      for (var player : world.getPlayers()) {
         if (DebugTotem.isHolding(player) && player.squaredDistanceTo(victim) < 32.0 * 32.0) {
            return true;
         }
      }

      return false;
   }

   private static void spawn(ServerWorld world, LivingEntity victim, Text text) {
      DisplayEntity.TextDisplayEntity display = EntityType.TEXT_DISPLAY.create(world, net.minecraft.entity.SpawnReason.COMMAND);
      if (display == null) {
         return;
      }

      double x = victim.getX() + (world.random.nextDouble() - 0.5) * 0.6;
      double z = victim.getZ() + (world.random.nextDouble() - 0.5) * 0.6;
      display.refreshPositionAndAngles(x, victim.getY() + victim.getHeight() + 0.2, z, 0.0F, 0.0F);
      display.setText(text);
      display.setBillboardMode(DisplayEntity.BillboardMode.CENTER);
      display.setBackground(0);
      display.setTeleportDuration(2);
      display.addCommandTag(TAG);
      world.spawnEntity(display);
      POPUPS.add(new Popup(display, new int[1]));
   }

   private static void tick() {
      Iterator<Popup> iterator = POPUPS.iterator();
      while (iterator.hasNext()) {
         Popup popup = iterator.next();
         Entity entity = popup.entity;
         if (entity.isRemoved() || ++popup.age[0] > LIFETIME) {
            entity.discard();
            iterator.remove();
            continue;
         }

         entity.setPosition(entity.getX(), entity.getY() + 0.04, entity.getZ());
      }
   }
}
