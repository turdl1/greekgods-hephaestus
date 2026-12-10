package com.greekgods.mod.zeus;

import com.greekgods.mod.powers.ZeusPowers;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** The bolt thrown by Zeus' Thunderbolt: flies straight and very fast, then shocks what it hits. It can't be picked up. */
public class ThunderboltEntity extends ThrownItemEntity {
   /** Despawns after this many ticks in flight (about 135 blocks). */
   private static final int MAX_AGE = 30;

   public ThunderboltEntity(EntityType<? extends ThunderboltEntity> type, World world) {
      super(type, world);
   }

   public ThunderboltEntity(EntityType<? extends ThunderboltEntity> type, LivingEntity owner, World world, ItemStack stack) {
      super(type, owner, world, stack);
   }

   @Override
   protected Item getDefaultItem() {
      return ModItems.THUNDERBOLT;
   }

   @Override
   protected double getGravity() {
      return 0.0;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.getWorld().isClient) {
         for (int i = 0; i < 3; i++) {
            this.getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX() - this.getVelocity().x * i / 3.0, this.getY() - this.getVelocity().y * i / 3.0,
               this.getZ() - this.getVelocity().z * i / 3.0, 0.0, 0.0, 0.0);
         }
      } else if (this.age > MAX_AGE) {
         this.discard();
      }
   }

   @Override
   protected void onEntityHit(EntityHitResult hit) {
      super.onEntityHit(hit);
      if (this.getWorld() instanceof ServerWorld world && hit.getEntity() instanceof LivingEntity target && target != this.getOwner()) {
         ZeusPowers.thunderboltHit(world, this, this.getOwner(), target);
      }
   }

   @Override
   protected void onBlockHit(BlockHitResult hit) {
      super.onBlockHit(hit);
      if (this.getWorld() instanceof ServerWorld world) {
         ZeusPowers.thunderboltBurst(world, this, this.getOwner(), hit.getPos());
      }
   }

   @Override
   protected void onCollision(HitResult hit) {
      super.onCollision(hit);
      if (!this.getWorld().isClient) {
         this.discard();
      }
   }
}
