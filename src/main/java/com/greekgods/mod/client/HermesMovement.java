package com.greekgods.mod.client;

import com.greekgods.mod.network.ModNetworking;
import com.greekgods.mod.powers.EnchantmentEffects;
import com.greekgods.mod.powers.HermesPowers;
import com.greekgods.mod.powers.Powers;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Client-side movement: double jumps (Riptide boots first, then Hermes), Wall Run, Air Dash and Quickstep.
 * <p>
 * A mid-air jump only fires on a fresh press of the jump key after it has been let go in the air, so the press that
 * leaves the ground can never trigger it.
 */
public final class HermesMovement {
   /** Horizontal speed while wall running (sprinting on the ground is about 0.28). */
   private static final double WALL_RUN_SPEED = 0.42;
   private static final int WALL_RUN_MAX_TICKS = 50;

   private static boolean jumpWasDown;
   private static boolean sprintWasDown;
   /** Set once the jump key has been released while airborne; a press after that is a mid-air jump. */
   private static boolean jumpArmed;
   private static boolean riptideJumpReady;
   private static boolean hermesJumpReady;
   private static boolean airDashReady;
   private static int wallRunTicks;
   private static boolean wallRunning;
   private static double lastSpeed;
   private static boolean lastSprinting;
   private static Vec3d lastInput = Vec3d.ZERO;
   private static int quickstepCooldown;

   private HermesMovement() {
   }

   public static void tick(MinecraftClient client) {
      ClientPlayerEntity player = client.player;
      if (player == null) {
         return;
      }

      boolean jumpDown = client.options.jumpKey.isPressed();
      boolean sprintDown = client.options.sprintKey.isPressed();
      boolean grounded = player.isOnGround() || player.isTouchingWater() || player.isClimbing();
      boolean free = !player.getAbilities().flying && !player.hasVehicle() && !player.isGliding();
      boolean ascended = ClientGodData.has(Powers.WALL_RUN);
      if (quickstepCooldown > 0) {
         quickstepCooldown--;
      }

      if (grounded) {
         riptideJumpReady = true;
         hermesJumpReady = true;
         airDashReady = true;
         jumpArmed = false;
         wallRunTicks = 0;
         wallRunning = false;
      } else if (free) {
         if (!jumpDown) {
            jumpArmed = true;
         }

         boolean freshPress = jumpDown && !jumpWasDown && jumpArmed;
         if (ascended && wallRun(player, client, freshPress)) {
            if (freshPress) {
               jumpArmed = false;
            }

            jumpWasDown = jumpDown;
            sprintWasDown = sprintDown;
            lastSprinting = player.isSprinting();
            return;
         }

         if (freshPress) {
            // Riptide boots fire first; Hermes' double jump is a separate, further jump.
            if (riptideJumpReady && EnchantmentEffects.canDoubleJump(player)) {
               riptideJumpReady = false;
               jumpArmed = false;
               player.setVelocity(player.getVelocity().x, EnchantmentEffects.doubleJumpVelocity(player), player.getVelocity().z);
               player.fallDistance = 0.0F;
               ClientPlayNetworking.send(new ModNetworking.DoubleJumpPayload(0));
            } else if (hermesJumpReady && ClientGodData.has(Powers.DOUBLE_JUMP)) {
               hermesJumpReady = false;
               jumpArmed = false;
               Vec3d v = player.getVelocity();
               player.setVelocity(v.x * 1.1, 0.5, v.z * 1.1);
               player.fallDistance = 0.0F;
               ClientPlayNetworking.send(new ModNetworking.DoubleJumpPayload(1));
            }
         }

         // Air Dash: tap sprint in mid-air.
         if (ascended && sprintDown && !sprintWasDown && airDashReady) {
            airDashReady = false;
            Vec3d look = player.getRotationVector();
            Vec3d flat = new Vec3d(look.x, 0.0, look.z).normalize();
            player.setVelocity(flat.x * 0.9, Math.max(player.getVelocity().y, 0.15), flat.z * 0.9);
            ClientPlayNetworking.send(new ModNetworking.HermesMovePayload(HermesPowers.MOVE_AIR_DASH));
         }
      }

      // Quickstep: a burst of speed when you sharply change direction on the ground.
      Vec3d input = new Vec3d(player.input.movementSideways, 0.0, player.input.movementForward);
      if (ascended && player.isOnGround() && quickstepCooldown == 0 && input.lengthSquared() > 0.5 && lastInput.lengthSquared() > 0.5
         && input.normalize().dotProduct(lastInput.normalize()) < -0.2) {
         quickstepCooldown = 30;
         float yaw = player.getYaw() * (float)(Math.PI / 180.0);
         Vec3d dir = input.normalize();
         double dx = dir.x * Math.cos(yaw) - dir.z * Math.sin(yaw);
         double dz = dir.z * Math.cos(yaw) + dir.x * Math.sin(yaw);
         player.setVelocity(dx * 0.6, player.getVelocity().y, dz * 0.6);
         ClientPlayNetworking.send(new ModNetworking.HermesMovePayload(HermesPowers.MOVE_QUICKSTEP));
      }

      lastInput = input;
      lastSpeed = player.getVelocity().horizontalLength();
      lastSprinting = player.isSprinting();
      jumpWasDown = jumpDown;
      sprintWasDown = sprintDown;
   }

   /** Returns true while a wall run is in progress (so other air moves don't fire). */
   private static boolean wallRun(ClientPlayerEntity player, MinecraftClient client, boolean jumpPressed) {
      Vec3d wall = wallNormal(player);
      boolean forward = client.options.forwardKey.isPressed();
      Vec3d look = player.getRotationVector();
      Vec3d flatLook = new Vec3d(look.x, 0.0, look.z);
      flatLook = flatLook.lengthSquared() < 1.0E-4 ? Vec3d.ZERO : flatLook.normalize();
      // Looking away from the wall (more than about 45 degrees off it) lets go.
      boolean lookingAway = wall != null && flatLook.dotProduct(wall) > 0.7;
      if (wall == null || !forward || lookingAway) {
         wallRunning = false;
         return false;
      }

      if (!wallRunning) {
         // A sprint (or any real run-up) is enough to start.
         boolean runUp = lastSprinting || player.isSprinting() || lastSpeed > 0.12;
         if (!runUp || wallRunTicks >= WALL_RUN_MAX_TICKS) {
            return false;
         }

         wallRunning = true;
         ClientPlayNetworking.send(new ModNetworking.HermesMovePayload(HermesPowers.MOVE_WALL_RUN));
      }

      wallRunTicks++;
      if (jumpPressed) {
         // Kick off the wall.
         wallRunning = false;
         hermesJumpReady = true;
         riptideJumpReady = true;
         player.setVelocity(wall.x * 0.45 + look.x * 0.35, 0.55, wall.z * 0.45 + look.z * 0.35);
         return true;
      }

      if (wallRunTicks > WALL_RUN_MAX_TICKS) {
         wallRunning = false;
         return false;
      }

      Vec3d along = new Vec3d(-wall.z, 0.0, wall.x);
      if (along.dotProduct(flatLook) < 0.0) {
         along = along.multiply(-1.0);
      }

      double fall = Math.min(player.getVelocity().y, 0.0);
      double lift = wallRunTicks < 6 ? 0.08 : Math.max(fall, -0.06);
      player.setVelocity(along.x * WALL_RUN_SPEED - wall.x * 0.05, lift, along.z * WALL_RUN_SPEED - wall.z * 0.05);
      player.setSprinting(true);
      player.fallDistance = 0.0F;
      lastSpeed = WALL_RUN_SPEED;
      return true;
   }

   /** The direction pointing away from a wall the player is touching, or null. */
   private static Vec3d wallNormal(ClientPlayerEntity player) {
      double reach = 0.1;
      if (!player.getWorld().isSpaceEmpty(player, player.getBoundingBox().offset(reach, 0.0, 0.0))) {
         return new Vec3d(-1.0, 0.0, 0.0);
      }

      if (!player.getWorld().isSpaceEmpty(player, player.getBoundingBox().offset(-reach, 0.0, 0.0))) {
         return new Vec3d(1.0, 0.0, 0.0);
      }

      if (!player.getWorld().isSpaceEmpty(player, player.getBoundingBox().offset(0.0, 0.0, reach))) {
         return new Vec3d(0.0, 0.0, -1.0);
      }

      if (!player.getWorld().isSpaceEmpty(player, player.getBoundingBox().offset(0.0, 0.0, -reach))) {
         return new Vec3d(0.0, 0.0, 1.0);
      }

      return null;
   }
}
