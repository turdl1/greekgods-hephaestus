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
 * leaves the ground can never trigger it. A press while wall running, or just after letting go of a wall, is always a
 * wall kick and never uses up the double jump.
 */
public final class HermesMovement {
   /** Horizontal speed while wall running (sprinting on the ground is about 0.28). */
   static final double WALL_RUN_SPEED = 0.30;
   static final int WALL_RUN_MAX_TICKS = 50;
   /** Ticks in the air before a wall can be grabbed, so brushing a wall while jumping past it does nothing. */
   static final int MIN_AIR_TICKS = 4;
   /** After a wall run ends, a jump press within this many ticks still kicks off that wall. */
   static final int KICK_GRACE_TICKS = 6;
   /** After a wall run ends, no new one can start for this many ticks. */
   static final int REGRAB_TICKS = 10;

   private static boolean jumpWasDown;
   private static boolean sprintWasDown;
   /** Set once the jump key has been released while airborne; a press after that is a mid-air jump. */
   private static boolean jumpArmed;
   private static boolean riptideJumpReady;
   private static boolean hermesJumpReady;
   private static boolean airDashReady;
   private static int wallRunTicks;
   private static boolean wallRunning;
   private static int airTicks;
   private static int regrabCooldown;
   private static int kickGrace;
   private static Vec3d lastWall;
   /** The wall last run on this time in the air: the same wall can't be grabbed again until you land. */
   private static Vec3d usedWall;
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

      if (regrabCooldown > 0) {
         regrabCooldown--;
      }

      if (kickGrace > 0) {
         kickGrace--;
      }

      if (grounded) {
         riptideJumpReady = true;
         hermesJumpReady = true;
         airDashReady = true;
         jumpArmed = false;
         wallRunTicks = 0;
         wallRunning = false;
         airTicks = 0;
         kickGrace = 0;
         usedWall = null;
      } else if (free) {
         airTicks++;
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

         if (freshPress && ascended && kickGrace > 0 && lastWall != null) {
            // Just let go of a wall (for example by looking away from it): this press is the wall kick, not the double jump.
            jumpArmed = false;
            kick(player, lastWall);
         } else if (freshPress) {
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
      // Looking well away from the wall lets go.
      boolean lookingAway = wall != null && flatLook.dotProduct(wall) > 0.75;
      if (wall == null || !forward || lookingAway) {
         stop();
         return false;
      }

      Vec3d along = new Vec3d(-wall.z, 0.0, wall.x);
      if (along.dotProduct(flatLook) < 0.0) {
         along = along.multiply(-1.0);
      }

      if (!wallRunning) {
         Vec3d velocity = player.getVelocity();
         // Only a real sprint-jump that carries you along the wall starts a run: not touching a wall, jumping
         // straight at it, or standing next to it and hopping.
         boolean sprinting = lastSprinting || player.isSprinting();
         boolean movingAlong = Math.abs(velocity.x * along.x + velocity.z * along.z) > 0.12;
         boolean facingAlong = flatLook.dotProduct(wall) > -0.85;
         boolean sameWall = usedWall != null && usedWall.equals(wall);
         if (!sprinting || !movingAlong || !facingAlong || sameWall || airTicks < MIN_AIR_TICKS || regrabCooldown > 0 || wallRunTicks >= WALL_RUN_MAX_TICKS) {
            return false;
         }

         wallRunning = true;
         lastWall = wall;
         usedWall = wall;
         // Starting a wall run gives back the double jump and the air dash.
         hermesJumpReady = true;
         riptideJumpReady = true;
         airDashReady = true;
         ClientPlayNetworking.send(new ModNetworking.HermesMovePayload(HermesPowers.MOVE_WALL_RUN));
      }

      wallRunTicks++;
      lastWall = wall;
      if (jumpPressed) {
         kick(player, wall);
         return true;
      }

      if (wallRunTicks > WALL_RUN_MAX_TICKS) {
         stop();
         return false;
      }

      double fall = Math.min(player.getVelocity().y, 0.0);
      double lift = wallRunTicks < 6 ? 0.06 : Math.max(fall, -0.06);
      player.setVelocity(along.x * WALL_RUN_SPEED - wall.x * 0.05, lift, along.z * WALL_RUN_SPEED - wall.z * 0.05);
      player.setSprinting(true);
      player.fallDistance = 0.0F;
      return true;
   }

   /** Ends a wall run (if one was going): the wall can still be kicked off for a moment. */
   private static void stop() {
      if (wallRunning) {
         wallRunning = false;
         kickGrace = KICK_GRACE_TICKS;
         regrabCooldown = REGRAB_TICKS;
      }
   }

   /** Jump off a wall. This is its own jump: the double jump stays available afterwards. */
   private static void kick(ClientPlayerEntity player, Vec3d wall) {
      Vec3d look = player.getRotationVector();
      wallRunning = false;
      kickGrace = 0;
      regrabCooldown = REGRAB_TICKS;
      hermesJumpReady = true;
      riptideJumpReady = true;
      player.setVelocity(wall.x * 0.45 + look.x * 0.3, 0.55, wall.z * 0.45 + look.z * 0.3);
      player.fallDistance = 0.0F;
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
