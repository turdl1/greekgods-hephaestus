package com.greekgods.mod.items;

import com.greekgods.mod.progression.BlessingRewardSystem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/** Drinking Nectar grants +1 maximum heart permanently; the heart is restored after death. */
public class NectarItem extends Item {
   public NectarItem(Settings settings) {
      super(settings);
   }

   @Override
   public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
      if (user instanceof ServerPlayerEntity player) {
         GodPlayerData data = PlayerProgressionSync.get(player);
         data.nectarConsumed++;
         BlessingRewardSystem.syncHealthModifiers(player, data);
         player.heal(2.0F);
         PlayerProgressionSync.markDirty(player);
         world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.8F, 1.6F);
         player.sendMessage(Text.literal("The Nectar of the gods grants you +1 permanent heart.").formatted(Formatting.GOLD), true);
      }

      return super.finishUsing(stack, world, user);
   }
}
