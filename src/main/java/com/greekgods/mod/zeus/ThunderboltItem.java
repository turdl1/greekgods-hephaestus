package com.greekgods.mod.zeus;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.registry.ModEntities;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Zeus' Thunderbolt. Right-click hurls a very fast bolt of lightning. The Thunderbolt itself never leaves your hand and
 * is never used up: it simply recharges (faster in a thunderstorm or with the full Zeus Divine set).
 */
public class ThunderboltItem extends Item {
   public static final int RECHARGE_TICKS = 40;
   public static final int FAST_RECHARGE_TICKS = 20;
   /** Blocks per tick; an arrow from a fully drawn bow flies at 3. */
   public static final float SPEED = 4.5F;

   public ThunderboltItem(Item.Settings settings) {
      super(settings);
   }

   @Override
   public ActionResult use(World world, PlayerEntity user, Hand hand) {
      ItemStack stack = user.getStackInHand(hand);
      if (world instanceof ServerWorld serverWorld) {
         ThunderboltEntity bolt = new ThunderboltEntity(ModEntities.THUNDERBOLT, user, serverWorld, stack.copyWithCount(1));
         bolt.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, SPEED, 0.0F);
         serverWorld.spawnEntity(bolt);
         serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ITEM_TRIDENT_THROW.value(), SoundCategory.PLAYERS, 1.0F, 1.6F);
         serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.5F, 1.8F);
      }

      user.getItemCooldownManager().set(stack, rechargeTicks(user));
      user.incrementStat(Stats.USED.getOrCreateStat(this));
      return ActionResult.SUCCESS;
   }

   public static int rechargeTicks(PlayerEntity user) {
      boolean storm = user.getWorld().isThundering();
      boolean stormborn = RepairableArmorItem.isWearingFullSet(user, MaterialSystem.ZEUS_DIVINE_ARMOR);
      return storm || stormborn ? FAST_RECHARGE_TICKS : RECHARGE_TICKS;
   }
}
