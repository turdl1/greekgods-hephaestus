package com.greekgods.mod.powers;

import com.greekgods.mod.equipment.DivineEquipment;
import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.MetalArrowItem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.items.RepairableSwordItem;
import com.greekgods.mod.items.RepairableToolItem;
import com.greekgods.mod.progression.HephaestusPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class HephaestusPowers {
   private static final Map<UUID, Long> WRATH_COOLDOWN = new HashMap<>();
   private static final long WRATH_COOLDOWN_TICKS = 160L;
   private static final Map<UUID, Long> FORGEHEART_FIRE_RES_UNTIL = new HashMap<>();
   private static final ThreadLocal<Boolean> REFLECTING_DAMAGE = ThreadLocal.withInitial(() -> false);

   private HephaestusPowers() {
   }

   public static void registerEventListeners() {
      AttackEntityCallback.EVENT.register(HephaestusPowers::onPlayerAttack);
      ServerLivingEntityEvents.AFTER_DAMAGE.register(HephaestusPowers::onAfterDamage);
      PlayerBlockBreakEvents.BEFORE.register(HephaestusPowers::onBlockBreaking);
      ServerTickEvents.END_SERVER_TICK.register((EndTick)var0 -> {
         for (ServerPlayerEntity var2 : var0.getPlayerManager().getPlayerList()) {
            if (hasMetalArmor(var2, MaterialSystem.Material.ELECTRUM) && !var2.hasStatusEffect(StatusEffects.SPEED)) {
               var2.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 3, 0, true, false, false));
            }
         }
      });
   }

   private static ActionResult onPlayerAttack(PlayerEntity var0, World var1, Hand var2, Entity var3, EntityHitResult var4) {
      if (var1.isClient) {
         return ActionResult.PASS;
      } else if (!(var0 instanceof ServerPlayerEntity var5)) {
         return ActionResult.PASS;
      } else if (var3 instanceof LivingEntity var6) {
         ItemStack var7 = var0.getStackInHand(var2);
         MaterialSystem.Material var8 = var7.getItem() instanceof RepairableSwordItem var10
            ? var10.material
            : (var7.getItem() instanceof RepairableToolItem var9 ? var9.material : null);
         if (var8 == MaterialSystem.Material.BRONZE) {
            var6.takeKnockback(0.75, var6.getX() - var0.getX(), var6.getZ() - var0.getZ());
         } else if (var8 == MaterialSystem.Material.COPPER
            && var7.getItem() instanceof RepairableSwordItem
            && var1.isThundering()
            && var1.random.nextFloat() < 0.1F) {
            strikeWithLightning((ServerWorld)var1, var6);
         } else if (var8 == MaterialSystem.Material.SILVER && isUndeadOrSupernatural(var6)) {
            var6.damage((ServerWorld)var1, var0.getDamageSources().playerAttack(var0), 2.0F);
            var1.playSound((PlayerEntity)null, var6.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.PLAYERS, 0.35F, 1.8F);
         } else if (var8 == MaterialSystem.Material.STEEL && var1.random.nextFloat() < 0.2F) {
            var6.damage((ServerWorld)var1, var0.getDamageSources().playerAttack(var0), 2.0F);
         }

         HephaestusPlayerData var12 = PlayerProgressionSync.get(var5);
         if (!var12.hasFlag("power:fire_transfer")) {
            return ActionResult.PASS;
         }

         if (var0.getFireTicks() <= 0) {
            return ActionResult.PASS;
         }

         int var13 = var0.getFireTicks();
         var6.damage((ServerWorld)var1, var0.getDamageSources().playerAttack(var0), 3.2F);
         var6.setFireTicks(Math.max(var6.getFireTicks(), var13));
         var0.extinguish();
         var1.playSound((PlayerEntity)null, var0.getBlockPos(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 1.0F, 1.2F);
         return ActionResult.PASS;
      } else {
         return ActionResult.PASS;
      }
   }

   private static void onAfterDamage(LivingEntity var0, DamageSource var1, float var2, float var3, boolean var4) {
      if (!var0.getWorld().isClient) {
         if (var1.getAttacker() instanceof LivingEntity var5 && !REFLECTING_DAMAGE.get()) {
            LivingEntity var13 = var0;
            if (var13.getWorld().isThundering() && hasMetalArmor(var13, MaterialSystem.Material.COPPER) && var13.getWorld().random.nextFloat() < 0.1F) {
               strikeWithLightning((ServerWorld)var13.getWorld(), var5);
            }

            if (hasMetalArmor(var13, MaterialSystem.Material.SILVER) && isUndeadOrSupernatural(var5)) {
               var13.heal(Math.min(var3 * 0.25F, Math.max(0.0F, var13.getMaxHealth() - var13.getHealth())));
            }

            if (hasMetalArmor(var13, MaterialSystem.Material.STEEL) && var13.getWorld().random.nextFloat() < 0.1F) {
               REFLECTING_DAMAGE.set(true);

               try {
                  var5.damage((ServerWorld)var13.getWorld(), var13.getDamageSources().thorns(var13), Math.max(1.0F, var3 * 1.0F));
               } finally {
                  REFLECTING_DAMAGE.set(false);
               }
            }
         }

         RepairableArmorItem.onWearerStruckByAttack(var0, var1);
         if (var0 instanceof ServerPlayerEntity var12) {
            HephaestusPlayerData var14 = PlayerProgressionSync.get(var12);
            if (var14.hasFlag("power:forgeheart")
               && RepairableArmorItem.isWearingFullHephaestusDivineArmor(var12)
               && !var12.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
               var12.setStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 80, 0, false, false), null);
            }

            if (var14.hasFlag("power:wrath_of_the_forge") && var3 > 16.0F) {
               long var7 = var12.getWorld().getTime();
               Long var9 = WRATH_COOLDOWN.get(var12.getUuid());
               if (var9 == null || var7 - var9 >= 160L) {
                  WRATH_COOLDOWN.put(var12.getUuid(), var7);
                  triggerWrathOfTheForge(var12, var1, var3);
               }
            }
         }
      }
   }

   private static void triggerWrathOfTheForge(ServerPlayerEntity var0, DamageSource var1, float var2) {
      ServerWorld var3 = (ServerWorld)var0.getWorld();
      var3.spawnParticles(ParticleTypes.FLAME, var0.getX(), var0.getY() + 1.0, var0.getZ(), 60, 1.5, 1.0, 1.5, 0.05);
      var3.playSound((PlayerEntity)null, var0.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.0F, 0.8F);
      double var4 = 4.0;

      for (LivingEntity var7 : var3.getEntitiesByClass(LivingEntity.class, var0.getBoundingBox().expand(var4), var1x -> var1x != var0 && var1x.isAttackable())) {
         if (var7 instanceof HostileEntity || var7 == var1.getAttacker()) {
            var7.damage(var3, var0.getDamageSources().onFire(), var2);
            var7.setFireTicks(60);
         }
      }
   }

   public static void onMetalArrowHit(MetalArrowItem var0, LivingEntity var1, LivingEntity var2, World var3) {
      if (var3 instanceof ServerWorld var4) {
         switch (var0.material) {
            case COPPER:
               if (var3.isThundering() && var3.random.nextFloat() < 0.1F) {
                  LightningEntity var5 = EntityType.LIGHTNING_BOLT.create(var3, SpawnReason.TRIGGERED);
                  if (var5 != null) {
                     var5.refreshPositionAfterTeleport(var2.getX(), var2.getY(), var2.getZ());
                     var3.spawnEntity(var5);
                  }
               }
               break;
            case BRONZE:
               var2.takeKnockback(0.75, var2.getX() - var1.getX(), var2.getZ() - var1.getZ());
               break;
            case SILVER:
               if (isUndeadOrSupernatural(var2)) {
                  var2.damage(var4, var1.getDamageSources().arrow(null, var1), 3.0F);
                  var3.playSound((PlayerEntity)null, var2.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.PLAYERS, 0.35F, 1.8F);
               }
               break;
            case STEEL:
               if (var3.random.nextFloat() < 0.2F) {
                  var2.damage(var4, var1.getDamageSources().arrow(null, var1), 2.0F);
               }
         }
      }
   }

   private static boolean isUndeadOrSupernatural(LivingEntity var0) {
      return var0.getType().isIn(EntityTypeTags.UNDEAD);
   }

   private static boolean onBlockBreaking(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
      if (world instanceof ServerWorld serverWorld
         && player.getMainHandStack().getItem() instanceof RepairableToolItem tool
         && tool.material == MaterialSystem.Material.HEPHAESTUS_DIVINE
         && tool.isPickaxe()
         && DivineEquipment.breakWithSmeltedDrops(serverWorld, pos, state, blockEntity, player)) {
         return false;
      }

      return true;
   }

   private static boolean hasMetalArmor(LivingEntity var0, MaterialSystem.Material var1) {
      for (ItemStack var3 : var0.getArmorItems()) {
         if (var3.getItem() instanceof RepairableArmorItem var4 && var4.greekgods$getMetal() == var1) {
            return true;
         }
      }

      return false;
   }

   private static void strikeWithLightning(ServerWorld var0, LivingEntity var1) {
      LightningEntity var2 = EntityType.LIGHTNING_BOLT.create(var0, SpawnReason.TRIGGERED);
      if (var2 != null) {
         var2.refreshPositionAfterTeleport(var1.getX(), var1.getY(), var1.getZ());
         var0.spawnEntity(var2);
      }
   }
}
