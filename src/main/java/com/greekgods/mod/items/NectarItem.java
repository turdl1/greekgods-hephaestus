package com.greekgods.mod.items;

import com.greekgods.mod.progression.BlessingRewardSystem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Drinking Nectar grants +1 maximum heart permanently (the heart is restored after death), up to
 * {@link BlessingRewardSystem#MAX_NECTAR} extra hearts. Past the cap it can't be drunk.
 */
public class NectarItem extends Item {
   public NectarItem(Settings settings) {
      super(settings);
   }

   @Override
   public ActionResult use(World world, PlayerEntity user, Hand hand) {
      if (user instanceof ServerPlayerEntity player && PlayerProgressionSync.get(player).nectarConsumed >= BlessingRewardSystem.MAX_NECTAR) {
         player.sendMessage(Text.literal("You already have all " + BlessingRewardSystem.MAX_NECTAR + " hearts Nectar can give.").formatted(Formatting.GRAY), true);
         return ActionResult.FAIL;
      }

      return super.use(world, user, hand);
   }

   @Override
   public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
      if (user instanceof ServerPlayerEntity player) {
         GodPlayerData data = PlayerProgressionSync.get(player);
         if (data.nectarConsumed >= BlessingRewardSystem.MAX_NECTAR) {
            return stack;
         }

         data.nectarConsumed++;
         BlessingRewardSystem.syncHealthModifiers(player, data);
         player.heal(2.0F);
         PlayerProgressionSync.markDirty(player);
         world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.8F, 1.6F);
         player.sendMessage(Text.literal("The Nectar of the gods grants you +1 permanent heart (" + data.nectarConsumed + "/"
            + BlessingRewardSystem.MAX_NECTAR + ").").formatted(Formatting.GOLD), true);
      }

      return super.finishUsing(stack, world, user);
   }
}
