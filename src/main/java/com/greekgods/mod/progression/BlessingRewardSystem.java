package com.greekgods.mod.progression;

import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class BlessingRewardSystem {
   private static final Identifier VOW_HEALTH_MODIFIER_ID = Identifier.of("greekgods", "hephaestus_vow_max_health");
   private static final Identifier NECTAR_HEALTH_MODIFIER_ID = Identifier.of("greekgods", "nectar_max_health");
   public static final int VOW_HEARTS = 2;

   private BlessingRewardSystem() {
   }

   /** Returns null on success, or the message explaining why the offering was refused. */
   public static String attemptCompleteLevel(ServerPlayerEntity player, GodPlayerData data, BlessingEntry entry, List<ItemStack> offered) {
      String blocked = GodProgression.blockedReason(data, entry);
      if (blocked != null) {
         return blocked;
      }

      if (!offeringMatches(entry, offered)) {
         return "Fill the outlined altar slots with the required offering.";
      }

      boolean first = entry.level > data.getLevel(entry.god);
      if (first) {
         Set<String> before = new HashSet<>(data.permanentFlags);
         entry.onFirstComplete.accept(player, data);
         Set<String> granted = new HashSet<>(data.permanentFlags);
         granted.removeAll(before);
         data.levelFlags.computeIfAbsent(entry.key(), k -> new HashSet<>()).addAll(granted);
         data.everCompleted.add(entry.key());
         data.setLevel(entry.god, entry.level);
         player.addExperience(entry.xpReward);
      } else {
         entry.onRepeat.accept(player, data);
         player.addExperience(entry.repeatXpReward);
      }

      PlayerProgressionSync.markDirty(player);
      return null;
   }

   private static boolean offeringMatches(BlessingEntry entry, List<ItemStack> offered) {
      HashMap<Item, Integer> missing = new HashMap<>(entry.offering);
      for (ItemStack stack : offered) {
         if (!stack.isEmpty()) {
            missing.merge(stack.getItem(), -stack.getCount(), Integer::sum);
         }
      }

      for (int count : missing.values()) {
         if (count > 0) {
            return false;
         }
      }

      return true;
   }

   public static void consumeOffering(BlessingEntry entry, List<ItemStack> offered) {
      HashMap<Item, Integer> remaining = new HashMap<>(entry.offering);
      for (int i = 0; i < offered.size() && !remaining.isEmpty(); i++) {
         ItemStack stack = offered.get(i);
         if (!stack.isEmpty()) {
            Integer needed = remaining.get(stack.getItem());
            if (needed != null && needed > 0) {
               int taken = Math.min(needed, stack.getCount());
               stack.decrement(taken);
               if (needed - taken <= 0) {
                  remaining.remove(stack.getItem());
               } else {
                  remaining.put(stack.getItem(), needed - taken);
               }
            }
         }
      }
   }

   /**
    * Makes the player's max-health modifiers match their data: +2 hearts while any vow is active, +1 heart per Nectar drunk.
    * Called on join, respawn and whenever the vow or Nectar count changes, so the hearts survive death.
    */
   public static void syncHealthModifiers(ServerPlayerEntity player, GodPlayerData data) {
      EntityAttributeInstance maxHealth = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
      if (maxHealth == null) {
         return;
      }

      maxHealth.removeModifier(VOW_HEALTH_MODIFIER_ID);
      if (data.activeVow != null) {
         maxHealth.addPersistentModifier(new EntityAttributeModifier(VOW_HEALTH_MODIFIER_ID, VOW_HEARTS * 2.0, Operation.ADD_VALUE));
      }

      // 0.2.0 stored one modifier per Nectar; fold them into a single one.
      for (int i = 1; i <= 128; i++) {
         maxHealth.removeModifier(Identifier.of("greekgods", "nectar_max_health_" + i));
      }

      maxHealth.removeModifier(NECTAR_HEALTH_MODIFIER_ID);
      if (data.nectarConsumed > 0) {
         maxHealth.addPersistentModifier(new EntityAttributeModifier(NECTAR_HEALTH_MODIFIER_ID, data.nectarConsumed * 2.0, Operation.ADD_VALUE));
      }

      if (player.getHealth() > player.getMaxHealth()) {
         player.setHealth(player.getMaxHealth());
      }
   }
}
