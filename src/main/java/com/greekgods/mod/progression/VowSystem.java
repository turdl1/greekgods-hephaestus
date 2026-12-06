package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.Set;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Vow rules: a god's Level 8 makes its vow available; the player must then take it in the altar's Vows panel.
 * Only one vow can be active. Switching resets the previous god to Level 7 (losing every Level 8-10 power and the
 * vow hearts), and vows can be changed once per in-game day.
 */
public final class VowSystem {
   public static final long CHANGE_COOLDOWN_TICKS = 24000L;

   private VowSystem() {
   }

   public static boolean isAvailable(GodPlayerData data, God god) {
      return data.getLevel(god) >= GodProgression.VOW_LEVEL;
   }

   /** Returns null on success or a message explaining why not. */
   public static String takeVow(ServerPlayerEntity player, God god) {
      GodPlayerData data = PlayerProgressionSync.get(player);
      if (data.activeVow == god) {
         return "You are already sworn to " + god.displayName + ".";
      }

      if (!isAvailable(data, god)) {
         return "Complete " + god.displayName + " Level " + GodProgression.VOW_LEVEL + " to make this vow available.";
      }

      long now = player.getServerWorld().getTime();
      if (data.activeVow != null && now < data.vowChangeAllowedAt && !com.greekgods.mod.util.DebugTotem.isHolding(player)) {
         long seconds = (data.vowChangeAllowedAt - now) / 20L;
         return "You can change vows again in " + seconds / 60L + "m " + seconds % 60L + "s.";
      }

      God previous = data.activeVow;
      if (previous != null) {
         resetAfterVowLevel(data, previous);
         player.sendMessage(
            Text.literal("You broke your vow to " + previous.displayName + ". Their Level 8-10 powers are gone until you redo those levels.")
               .formatted(Formatting.RED),
            false
         );
      }

      data.activeVow = god;
      data.vowChangeAllowedAt = now + CHANGE_COOLDOWN_TICKS;
      BlessingRewardSystem.syncHealthModifiers(player, data);
      com.greekgods.mod.powers.GodPassives.sync(player, data);
      PlayerProgressionSync.markDirty(player);
      player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0F, 1.2F);
      player.sendMessage(Text.literal("You swore a vow to " + god.displayName + ".").formatted(god.formatting), false);
      return null;
   }

   /** Debug totem: wipes all progress with one god. */
   public static void resetGod(ServerPlayerEntity player, God god) {
      GodPlayerData data = PlayerProgressionSync.get(player);
      for (int level = 1; level <= GodProgression.MAX_LEVEL; level++) {
         Set<String> flags = data.levelFlags.remove(god.id + ":" + level);
         if (flags != null) {
            data.permanentFlags.removeAll(flags);
         }

         data.everCompleted.remove(god.id + ":" + level);
      }

      data.setLevel(god, 0);
      if (data.activeVow == god) {
         data.activeVow = null;
      }

      data.vowChangeAllowedAt = 0L;
      BlessingRewardSystem.syncHealthModifiers(player, data);
      com.greekgods.mod.powers.GodPassives.sync(player, data);
      PlayerProgressionSync.markDirty(player);
      player.sendMessage(Text.literal(god.displayName + " progress reset.").formatted(Formatting.YELLOW), true);
   }

   /** Takes the god back to Level 7 and removes every flag its Level 8-10 granted. */
   static void resetAfterVowLevel(GodPlayerData data, God god) {
      for (int level = GodProgression.VOW_LEVEL; level <= GodProgression.MAX_LEVEL; level++) {
         Set<String> flags = data.levelFlags.remove(god.id + ":" + level);
         if (flags != null) {
            data.permanentFlags.removeAll(flags);
         }
      }

      if (data.getLevel(god) >= GodProgression.VOW_LEVEL) {
         data.setLevel(god, GodProgression.VOW_LEVEL - 1);
      }
   }
}
