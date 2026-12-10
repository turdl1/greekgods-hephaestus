package com.greekgods.mod.powers;

import com.greekgods.mod.athena.AegisItem;
import com.greekgods.mod.athena.AthenaSpearItem;
import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.items.RepairableSwordItem;
import com.greekgods.mod.items.RepairableToolItem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Code-driven parts of Athena's enchantments (the rest is in the enchantment JSON files). */
public final class EnchantmentEffects {
   public static final RegistryKey<DamageType> WALL_SLAM = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of("greekgods", "wall_slam"));
   private static final float[] PROTECTION_TABLE = {0.0F, 0.2F, 0.35F, 0.5F, 0.65F, 0.75F};
   private static final float[] LOYALTY_BONUS = {0.0F, 0.15F, 0.3F, 0.5F};
   private static final float[] DEFLECT_CHANCE = {0.0F, 0.15F, 0.25F, 0.35F};
   /** The tick sounds when the bow is fully drawn; releasing within the window after it is a Perfect Shot. */
   public static final int PERFECT_SHOT_TICK = 20;
   public static final int PERFECT_SHOT_WINDOW = 6;
   /** Wall Slam can hit the same mob only once per this many ticks. */
   private static final long WALL_SLAM_COOLDOWN = 60L;
   /** Momentum: how long a burst lasts and the hidden wait before it can trigger again. */
   private static final int MOMENTUM_TICKS = 100;
   private static final long MOMENTUM_COOLDOWN = 600L;
   private static final Identifier MOMENTUM_ID = Identifier.of("greekgods", "momentum_burst");
   private static final Map<UUID, long[]> MOMENTUM = new HashMap<>(); // [burst ends at, can trigger again at]
   private static final Map<UUID, Long> WALL_SLAM_READY = new HashMap<>();
   public static final int MAX_DRAW_TICKS = 60;
   private static final Map<UUID, WallSlam> WALL_SLAMS = new HashMap<>();
   private static final Map<UUID, Heat> HEAT = new HashMap<>();
   private static final Map<UUID, Combo> COMBOS = new HashMap<>();

   private record WallSlam(ServerWorld world, UUID attacker, int level, long expires) {
   }

   private record Heat(int targetId, int heat) {
   }

   private record Combo(int targetId, int hits) {
   }

   private EnchantmentEffects() {
   }

   // ---------------------------------------------------------------------------------------------
   // Level lookups (by key, so no registry access is needed and EnchantmentHelper hooks never recurse)

   public static int level(ItemStack stack, RegistryKey<Enchantment> key) {
      if (stack == null || stack.isEmpty()) {
         return 0;
      }

      ItemEnchantmentsComponent enchantments = stack.getOrDefault(DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT);
      for (var entry : enchantments.getEnchantmentEntries()) {
         if (entry.getKey().matchesKey(key)) {
            return entry.getIntValue();
         }
      }

      return 0;
   }

   public static int highestArmorLevel(LivingEntity entity, RegistryKey<Enchantment> key) {
      int best = 0;
      for (ItemStack stack : entity.getArmorItems()) {
         if (!ItemBreakage.isBroken(stack)) {
            best = Math.max(best, level(stack, key));
         }
      }

      return best;
   }

   // ---------------------------------------------------------------------------------------------
   // Melee damage (called from PlayerEntity.attack for the main target)

   public static float modifyMeleeDamage(PlayerEntity player, Entity target, float amount) {
      if (!(player instanceof ServerPlayerEntity serverPlayer) || !(target instanceof LivingEntity living) || amount <= 0.0F) {
         return amount;
      }

      ItemStack weapon = player.getMainHandStack();
      if (ItemBreakage.isBroken(weapon)) {
         return amount;
      }

      float chance = Math.min(3, level(weapon, AthenaEnchanting.CRITICAL_CHANCE)) * 0.05F;
      if (isMaterial(weapon, MaterialSystem.Material.STEEL)) {
         chance += 0.10F;
      }

      boolean crit = player.getRandom().nextFloat() < chance;
      GodPlayerData data = PlayerProgressionSync.get(serverPlayer);
      if (data.hasFlag(com.greekgods.mod.progression.ZeusProgression.STORM_SENSE_FLAG) && ZeusPowers.rainingOn(player)) {
         amount *= 1.15F;
      }

      if (data.hasFlag("athena:wisdom_of_war")) {
         Combo combo = COMBOS.get(player.getUuid());
         int hits = combo != null && combo.targetId == target.getId() ? combo.hits + 1 : 1;
         if (hits >= 4) {
            crit = true;
            hits = 0;
         }

         COMBOS.put(player.getUuid(), new Combo(target.getId(), hits));
      }

      if (crit) {
         ServerWorld world = serverPlayer.getServerWorld();
         world.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0F, 0.8F);
         world.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.8F, 0.7F);
         world.spawnParticles(ParticleTypes.CRIT, living.getX(), living.getBodyY(0.5), living.getZ(), 12, 0.4, 0.4, 0.4, 0.3);
         bleed(world, living);
         return amount * 3.0F;
      }

      return amount;
   }

   /** Red droplets for critical hits. */
   public static void bleed(ServerWorld world, LivingEntity target) {
      world.spawnParticles(new net.minecraft.particle.DustParticleEffect(0x9A0E0E, 1.3F), target.getX(), target.getBodyY(0.55), target.getZ(), 18, 0.3, 0.35, 0.3, 0.0);
      world.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.REDSTONE_BLOCK.getDefaultState()),
         target.getX(), target.getBodyY(0.6), target.getZ(), 14, 0.25, 0.3, 0.25, 0.15);
   }

   private static boolean isMaterial(ItemStack stack, MaterialSystem.Material material) {
      return stack.getItem() instanceof RepairableSwordItem sword && sword.material == material
         || stack.getItem() instanceof RepairableToolItem tool && tool.material == material;
   }

   // ---------------------------------------------------------------------------------------------
   // Sweeping Edge: radius and extra-target cap

   public static double sweepRadiusMultiplier(PlayerEntity player) {
      int level = Math.min(3, level(player.getMainHandStack(), AthenaEnchanting.SWEEPING_EDGE));
      return 1.0 + 0.1 * level;
   }

   public static <T extends LivingEntity> List<T> limitSweepTargets(PlayerEntity player, Entity target, List<T> candidates) {
      int level = Math.min(3, level(player.getMainHandStack(), AthenaEnchanting.SWEEPING_EDGE));
      if (level <= 0) {
         return candidates;
      }

      int cap = 1 + level;
      candidates.removeIf(e -> e == player || e == target);
      candidates.sort((a, b) -> Double.compare(a.squaredDistanceTo(target), b.squaredDistanceTo(target)));
      return candidates.size() > cap ? candidates.subList(0, cap) : candidates;
   }

   // ---------------------------------------------------------------------------------------------
   // Outgoing damage (LivingEntity.damage HEAD): thrown tridents/spears, Piercing chain, Smite weakening

   public static float modifyIncomingRaw(LivingEntity victim, DamageSource source, float amount) {
      amount = SetBonuses.exposedBonus(victim, source, amount);
      Entity direct = source.getSource();
      if (direct instanceof TridentHooks trident) {
         ItemStack stack = ((PersistentProjectileEntity)direct).getItemStack();
         if (stack.getItem() instanceof AthenaSpearItem spear) {
            amount += spear.thrownBonus;
         }

         if (trident.greekgods$isLoyaltyCharged()) {
            int loyalty = Math.min(3, level(stack, AthenaEnchanting.LOYALTY));
            amount *= 1.0F + LOYALTY_BONUS[loyalty];
         }
      } else if (direct instanceof PersistentProjectileEntity arrow && arrow.getPierceLevel() > 0 && direct instanceof PiercingHooks pierced) {
         int piercing = level(arrow.getWeaponStack(), AthenaEnchanting.PIERCING);
         int previous = Math.max(0, pierced.greekgods$piercedCount() - 1);
         if (piercing > 0 && previous > 0) {
            amount *= 1.0F + (0.025F + 0.025F * piercing) * previous;
         }
      }

      if (source.getAttacker() instanceof LivingEntity attacker) {
         StatusEffectInstance smitten = attacker.getStatusEffect(ModEffects.SMITTEN);
         if (smitten != null) {
            amount *= Math.max(0.0F, 1.0F - 0.1F * (smitten.getAmplifier() + 1));
         }
      }

      return amount;
   }

   // ---------------------------------------------------------------------------------------------
   // Incoming damage after armor (LivingEntity.modifyAppliedDamage RETURN)

   public static float modifyApplied(LivingEntity victim, DamageSource source, float amount) {
      if (amount <= 0.0F || source.isIn(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
         return amount;
      }

      float reduction = 0.0F;
      if (source.isIn(DamageTypeTags.IS_PROJECTILE)) {
         reduction += PROTECTION_TABLE[Math.min(4, highestArmorLevel(victim, AthenaEnchanting.PROJECTILE_PROTECTION))];
         reduction += 0.05F * RepairableArmorItem.countPieces(victim, MaterialSystem.ATHENA_DIVINE_ARMOR);
      }

      if (source.isIn(DamageTypeTags.IS_EXPLOSION)) {
         reduction += PROTECTION_TABLE[Math.min(4, highestArmorLevel(victim, AthenaEnchanting.BLAST_PROTECTION))];
      }

      if (source.isIn(DamageTypeTags.IS_FIRE)) {
         reduction += PROTECTION_TABLE[Math.min(4, highestArmorLevel(victim, AthenaEnchanting.FIRE_PROTECTION))];
         reduction += 0.1F * RepairableArmorItem.countPieces(victim, MaterialSystem.HADES_DIVINE_ARMOR);
      }

      if (victim.isBlocking()) {
         ItemStack shield = victim.getActiveItem();
         reduction += 0.1F * Math.min(3, level(shield, AthenaEnchanting.BULWARK));
         if (shield.getItem() instanceof AegisItem aegis) {
            reduction += aegis.builtInBulwark;
         }
      }

      if (victim instanceof ServerPlayerEntity player && PlayerProgressionSync.get(player).hasFlag("athena:wisdom_of_war")) {
         reduction += 0.1F;
      }

      if (victim instanceof ServerPlayerEntity player && source.getAttacker() instanceof net.minecraft.entity.mob.Monster
         && PlayerProgressionSync.get(player).hasFlag(com.greekgods.mod.progression.ZeusProgression.STORM_SHIELD_FLAG) && ZeusPowers.rainingOn(player)) {
         reduction += 0.15F;
      }

      return amount * (1.0F - Math.min(0.9F, reduction));
   }

   // ---------------------------------------------------------------------------------------------
   // Deflection (blocking shield) and Aegis Stance (any direction)

   public static boolean shouldReflect(LivingEntity entity, ProjectileEntity projectile) {
      if (entity.getWorld().isClient) {
         return false;
      }

      if (entity.hasStatusEffect(ModEffects.AEGIS_STANCE)) {
         return true;
      }

      if (!entity.isBlocking()) {
         return false;
      }

      int level = Math.min(3, level(entity.getActiveItem(), AthenaEnchanting.DEFLECTION));
      if (level <= 0) {
         return false;
      }

      Vec3d facing = entity.getRotationVector(0.0F, entity.getHeadYaw());
      Vec3d toEntity = projectile.getPos().relativize(entity.getPos());
      toEntity = new Vec3d(toEntity.x, 0.0, toEntity.z).normalize();
      return toEntity.dotProduct(facing) < 0.0 && entity.getRandom().nextFloat() < DEFLECT_CHANCE[level];
   }

   public static void reflect(ProjectileEntity projectile, Entity deflector) {
      Entity owner = projectile.getOwner();
      double speed = Math.max(1.0, projectile.getVelocity().length());
      if (owner != null && owner != deflector) {
         Vec3d direction = owner.getEyePos().subtract(projectile.getPos()).normalize();
         projectile.setVelocity(direction.multiply(speed));
      } else {
         projectile.setVelocity(projectile.getVelocity().multiply(-1.0));
      }

      projectile.setOwner(deflector);
      projectile.velocityDirty = true;
      deflector.getWorld().playSound(null, deflector.getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 1.5F);
   }

   // ---------------------------------------------------------------------------------------------
   // Power / Perfect Shot

   public static float bowDamageMultiplier(ItemStack bow, int drawTicks, boolean[] perfectOut) {
      int power = level(bow, AthenaEnchanting.POWER);
      if (power <= 0) {
         return 1.0F;
      }

      float multiplier = 1.0F + 0.1F * power;
      if (drawTicks >= PERFECT_SHOT_TICK && drawTicks <= PERFECT_SHOT_TICK + PERFECT_SHOT_WINDOW) {
         multiplier += 0.25F + 0.25F * power;
         perfectOut[0] = true;
      } else if (drawTicks > PERFECT_SHOT_TICK + PERFECT_SHOT_WINDOW) {
         int start = PERFECT_SHOT_TICK + PERFECT_SHOT_WINDOW;
         multiplier += 0.25F * Math.min(1.0F, (drawTicks - start) / (float)(MAX_DRAW_TICKS - start));
      }

      return multiplier;
   }

   // ---------------------------------------------------------------------------------------------
   // Riptide boots double jump (client performs the jump; server validates and clears fall damage)

   public static boolean canDoubleJump(PlayerEntity player) {
      ItemStack boots = player.getEquippedStack(EquipmentSlot.FEET);
      return level(boots, AthenaEnchanting.RIPTIDE) > 0 && !ItemBreakage.isBroken(boots) && player.getWorld().hasRain(player.getBlockPos().up());
   }

   public static double doubleJumpVelocity(PlayerEntity player) {
      int level = Math.min(3, level(player.getEquippedStack(EquipmentSlot.FEET), AthenaEnchanting.RIPTIDE));
      return switch (level) {
         case 1 -> 0.65;
         case 2 -> 0.75;
         default -> 0.84;
      };
   }

   public static void onDoubleJump(ServerPlayerEntity player) {
      if (canDoubleJump(player)) {
         player.fallDistance = 0.0F;
         ServerWorld world = player.getServerWorld();
         world.spawnParticles(ParticleTypes.SPLASH, player.getX(), player.getY(), player.getZ(), 30, 0.4, 0.1, 0.4, 0.2);
         world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_TRIDENT_RIPTIDE_1.value(), SoundCategory.PLAYERS, 0.6F, 1.4F);
      }
   }

   // ---------------------------------------------------------------------------------------------
   // Event wiring: Wall Slam, Afterburn, Momentum, Perfect Shot tick sound, Forgeheart ignite

   public static void register() {
      ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
         if (blocked || entity.getWorld().isClient || !(entity.getWorld() instanceof ServerWorld world)) {
            return;
         }

         if (source.getAttacker() instanceof ServerPlayerEntity player) {
            ItemStack weapon = ItemStack.EMPTY;
            if (source.getSource() == player) {
               weapon = player.getMainHandStack();
            } else if (source.getSource() instanceof PersistentProjectileEntity arrow && arrow.getWeaponStack() != null
               && arrow.getWeaponStack().getItem() instanceof net.minecraft.item.RangedWeaponItem) {
               weapon = arrow.getWeaponStack();
            }

            if (!weapon.isEmpty() && !ItemBreakage.isBroken(weapon)) {
               int knockback = level(weapon, AthenaEnchanting.KNOCKBACK);
               if (knockback > 0 && entity.isAlive()) {
                  WALL_SLAMS.put(entity.getUuid(), new WallSlam(world, player.getUuid(), Math.min(3, knockback), world.getTime() + 15L));
               }

               afterburn(player, world, entity, level(weapon, AthenaEnchanting.AFTERBURN));
            }

            if (source.getSource() == player && player.hasStatusEffect(ModEffects.FORGEHEART)) {
               entity.setOnFireFor(4.0F);
            }

            // Demeter's Winter: what you hit is chilled.
            if (source.getSource() == player && Seasons.chills(player)) {
               Seasons.chill(world, entity);
            }
         }
      });
      PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
         if (player instanceof ServerPlayerEntity serverPlayer) {
            momentum(serverPlayer, level(player.getMainHandStack(), AthenaEnchanting.EFFICIENCY));
         }
      });
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         tickWallSlams();
         for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            tickMomentum(player);
            if (player.isUsingItem() && player.getActiveItem().getItem() instanceof BowItem
               && level(player.getActiveItem(), AthenaEnchanting.POWER) > 0 && player.getItemUseTime() == PERFECT_SHOT_TICK) {
               player.playSoundToPlayer(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), SoundCategory.PLAYERS, 0.7F, 2.0F);
            }
         }
      });
   }

   private static void tickWallSlams() {
      Iterator<Map.Entry<UUID, WallSlam>> iterator = WALL_SLAMS.entrySet().iterator();
      while (iterator.hasNext()) {
         Map.Entry<UUID, WallSlam> entry = iterator.next();
         WallSlam slam = entry.getValue();
         Entity entity = slam.world.getEntity(entry.getKey());
         if (!(entity instanceof LivingEntity living) || !living.isAlive() || slam.world.getTime() > slam.expires) {
            iterator.remove();
            continue;
         }

         if (living.horizontalCollision) {
            iterator.remove();
            long now = slam.world.getTime();
            Long ready = WALL_SLAM_READY.get(living.getUuid());
            if (ready != null && now < ready) {
               continue; // hidden cooldown: pinning a mob against a wall can't chain slams
            }

            WALL_SLAM_READY.put(living.getUuid(), now + WALL_SLAM_COOLDOWN);
            if (WALL_SLAM_READY.size() > 256) {
               WALL_SLAM_READY.values().removeIf(time -> time < now);
            }

            Entity attacker = slam.world.getEntity(slam.attacker);
            RegistryEntry<DamageType> type = slam.world.getRegistryManager().getOrThrow(RegistryKeys.DAMAGE_TYPE).getOrThrow(WALL_SLAM);
            float damage = 2.0F + 2.0F * slam.level; // 2, 3, 4 hearts
            living.timeUntilRegen = 0;
            living.damage(slam.world, new DamageSource(type, attacker), damage);
            slam.world.spawnParticles(ParticleTypes.EXPLOSION, living.getX(), living.getBodyY(0.5), living.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            slam.world.playSound(null, living.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.5F, 1.6F);
            slam.world.playSound(null, living.getBlockPos(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.6F, 0.6F);
         }
      }
   }

   /**
    * Momentum (the Efficiency rework): breaking a block may start a burst of much faster mining (up to three times as
    * fast at rank V). There is a hidden wait between bursts, and a sound plays when one starts. No status effect.
    */
   private static void momentum(ServerPlayerEntity player, int level) {
      if (level <= 0) {
         return;
      }

      long now = player.getServerWorld().getTime();
      long[] state = MOMENTUM.get(player.getUuid());
      if (state != null && now < state[1] || player.getRandom().nextFloat() >= 0.05F * level) {
         return;
      }

      MOMENTUM.put(player.getUuid(), new long[]{now + MOMENTUM_TICKS, now + MOMENTUM_TICKS + MOMENTUM_COOLDOWN});
      var speed = player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.BLOCK_BREAK_SPEED);
      if (speed != null) {
         speed.removeModifier(MOMENTUM_ID);
         speed.addTemporaryModifier(new net.minecraft.entity.attribute.EntityAttributeModifier(
            MOMENTUM_ID, 0.4 * Math.min(5, level), net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }

      player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 0.9F, 1.6F);
      player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.5F, 2.0F);
   }

   private static void tickMomentum(ServerPlayerEntity player) {
      long[] state = MOMENTUM.get(player.getUuid());
      if (state == null || player.getServerWorld().getTime() < state[0]) {
         return;
      }

      var speed = player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.BLOCK_BREAK_SPEED);
      if (speed != null && speed.hasModifier(MOMENTUM_ID)) {
         speed.removeModifier(MOMENTUM_ID);
      }

      if (player.getServerWorld().getTime() >= state[1]) {
         MOMENTUM.remove(player.getUuid());
      }
   }

   private static void afterburn(ServerPlayerEntity player, ServerWorld world, LivingEntity target, int level) {
      if (level <= 0) {
         HEAT.remove(player.getUuid());
         return;
      }

      level = Math.min(3, level);
      if (target.isFireImmune()) {
         return;
      }

      target.setOnFireFor(2.0F + level);
      Heat heat = HEAT.get(player.getUuid());
      int value = heat != null && heat.targetId == target.getId() ? heat.heat + 1 : 1;
      int threshold = 6 - level;
      if (value >= threshold) {
         value = 0;
         target.timeUntilRegen = 0;
         target.damage(world, player.getDamageSources().inFire(), 3.0F + 1.5F * level);
         world.spawnParticles(ParticleTypes.FLAME, target.getX(), target.getBodyY(0.5), target.getZ(), 40, 0.4, 0.6, 0.4, 0.08);
         world.playSound(null, target.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 0.8F, 1.3F);
      } else {
         world.spawnParticles(ParticleTypes.SMALL_FLAME, target.getX(), target.getBodyY(0.5), target.getZ(), 4 * value, 0.3, 0.4, 0.3, 0.02);
      }

      HEAT.put(player.getUuid(), new Heat(target.getId(), value));
   }

   /** Implemented on TridentEntity by mixin. */
   public interface TridentHooks {
      boolean greekgods$isLoyaltyCharged();
   }

   /** Implemented on PersistentProjectileEntity by mixin. */
   public interface PiercingHooks {
      int greekgods$piercedCount();
   }
}
