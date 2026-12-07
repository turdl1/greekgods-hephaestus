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
   public static String attemptCompleteLevel(ServerPlayerEntity player, GodPlayerData data, BlessingEntry entry, List<ItemStack> offered, boolean free) {
      String blocked = GodProgression.blockedReason(data, entry);
      if (free && blocked != null && entry.level <= data.getLevel(entry.god) + 1) {
         blocked = null; // the Debug Totem skips the vow requirement
      }

      if (blocked != null) {
         return blocked;
      }

      if (!free && !offeringMatches(entry, offered)) {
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

      com.greekgods.mod.powers.GodPassives.sync(player, data);
      PlayerProgressionSync.markDirty(player);
      return null;
   }

   /** Each offering slot must hold its own requirement in full (slots are laid out by {@link com.greekgods.mod.altar.AltarLayout}). */
   private static boolean offeringMatches(BlessingEntry entry, List<ItemStack> offered) {
      List<com.greekgods.mod.altar.AltarLayout.SlotSpec> specs = com.greekgods.mod.altar.AltarLayout.specsFor(entry.god, entry.level);
      for (int i = 0; i < specs.size(); i++) {
         ItemStack stack = i < offered.size() ? offered.get(i) : ItemStack.EMPTY;
         if (!specs.get(i).accepts(stack) || stack.getCount() < specs.get(i).count()) {
            return false;
         }
      }

      return true;
   }

   /** Removes the consumed part of the offering; kept items (e.g. a mob head) stay in their slots. */
   public static void consumeOffering(BlessingEntry entry, List<ItemStack> offered) {
      List<com.greekgods.mod.altar.AltarLayout.SlotSpec> specs = com.greekgods.mod.altar.AltarLayout.specsFor(entry.god, entry.level);
      for (int i = 0; i < specs.size() && i < offered.size(); i++) {
         if (specs.get(i).requirement().consumed()) {
            offered.get(i).decrement(specs.get(i).count());
         }
      }
   }

   /**
    * Makes the player's max-health modifiers match their data: +2 hearts while any vow is active, +1 heart per Nectar drunk.
    * Called on join, respawn and whenever the vow or Nectar count changes, so the hearts survive death.
    */
   /** Nectar can add at most this many hearts. */
   public static final int MAX_NECTAR = 18;

   public static void syncHealthModifiers(ServerPlayerEntity player, GodPlayerData data) {
      EntityAttributeInstance step = player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
      if (step != null) {
         step.removeModifier(Identifier.of("greekgods", "passive/hermes_stride_2")); // removed 1.2 Hermes bonus
      }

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
         maxHealth.addPersistentModifier(new EntityAttributeModifier(NECTAR_HEALTH_MODIFIER_ID, Math.min(data.nectarConsumed, MAX_NECTAR) * 2.0, Operation.ADD_VALUE));
      }

      if (player.getHealth() > player.getMaxHealth()) {
         player.setHealth(player.getMaxHealth());
      }
   }
}
