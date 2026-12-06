package com.greekgods.mod.client;

import com.greekgods.mod.network.ModNetworking;
import com.greekgods.mod.powers.EnchantmentEffects;
import com.greekgods.mod.powers.HermesPowers;
import com.greekgods.mod.powers.Powers;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Client-side movement: double jumps (Hermes and Riptide boots), Wall Run, Air Dash and Quickstep. */
public final class HermesMovement {
   private static boolean jumpWasDown;
   private static boolean sprintWasDown;
   private static boolean doubleJumpReady;
   private static boolean airDashReady;
   private static int wallRunTicks;
   private static boolean wallRunning;
   private static double lastSpeed;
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
         doubleJumpReady = true;
         airDashReady = true;
         wallRunTicks = 0;
         wallRunning = false;
      } else if (free) {
         if (ascended && wallRun(player, client, jumpDown && !jumpWasDown)) {
            jumpWasDown = jumpDown;
            sprintWasDown = sprintDown;
            return;
         }

         if (jumpDown && !jumpWasDown && doubleJumpReady) {
            if (EnchantmentEffects.canDoubleJump(player)) {
               doubleJumpReady = false;
               player.setVelocity(player.getVelocity().x, EnchantmentEffects.doubleJumpVelocity(player), player.getVelocity().z);
               player.fallDistance = 0.0F;
               ClientPlayNetworking.send(new ModNetworking.DoubleJumpPayload(0));
            } else if (ClientGodData.has(Powers.DOUBLE_JUMP)) {
               doubleJumpReady = false;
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
      jumpWasDown = jumpDown;
      sprintWasDown = sprintDown;
   }

   /** Returns true while a wall run is in progress (so other air moves don't fire). */
   private static boolean wallRun(ClientPlayerEntity player, MinecraftClient client, boolean jumpPressed) {
      Vec3d wall = wallNormal(player);
      boolean forward = client.options.forwardKey.isPressed();
      if (wall == null || !forward) {
         if (wallRunning) {
            wallRunning = false;
         }

         return false;
      }

      if (!wallRunning) {
         if (lastSpeed < 0.2 || wallRunTicks >= 40) {
            return false;
         }

         wallRunning = true;
         ClientPlayNetworking.send(new ModNetworking.HermesMovePayload(HermesPowers.MOVE_WALL_RUN));
      }

      wallRunTicks++;
      if (jumpPressed) {
         // Kick off the wall.
         wallRunning = false;
         doubleJumpReady = true;
         Vec3d look = player.getRotationVector();
         player.setVelocity(wall.x * 0.45 + look.x * 0.3, 0.5, wall.z * 0.45 + look.z * 0.3);
         return true;
      }

      if (wallRunTicks > 40) {
         wallRunning = false;
         return false;
      }

      Vec3d look = player.getRotationVector();
      Vec3d along = new Vec3d(-wall.z, 0.0, wall.x);
      if (along.dotProduct(look) < 0.0) {
         along = along.multiply(-1.0);
      }

      double speed = Math.max(0.22, Math.min(lastSpeed, 0.4));
      double fall = Math.min(player.getVelocity().y, 0.0);
      player.setVelocity(along.x * speed - wall.x * 0.05, Math.max(fall, -0.08), along.z * speed - wall.z * 0.05);
      player.fallDistance = 0.0F;
      lastSpeed = speed;
      return true;
   }

   /** The direction pointing away from a wall the player is touching, or null. */
   private static Vec3d wallNormal(ClientPlayerEntity player) {
      double reach = 0.08;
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
