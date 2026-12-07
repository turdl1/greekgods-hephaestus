package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/** One altar level of one god: its offering, rewards and the text the altar shows. */
public final class BlessingEntry {
   public final God god;
   public final int level;
   public final String id;
   public final String displayName;
   public final List<Requirement> offering;
   public final int xpReward;
   public final int repeatXpReward;
   public final BiConsumer<ServerPlayerEntity, GodPlayerData> onFirstComplete;
   public final BiConsumer<ServerPlayerEntity, GodPlayerData> onRepeat;
   /** Short reward summary lines. */
   public final List<String> rewardDescriptionLines;
   /** Longer explanation of what the unlocked power/feature actually does (altar "Power" panel). */
   public final List<String> powerDescriptionLines;

   private BlessingEntry(Builder builder) {
      this.god = builder.god;
      this.level = builder.level;
      this.id = builder.id;
      this.displayName = builder.displayName;
      this.offering = List.copyOf(builder.offering);
      this.xpReward = builder.xpReward;
      this.repeatXpReward = builder.repeatXpReward;
      this.onFirstComplete = builder.onFirstComplete;
      this.onRepeat = builder.onRepeat;
      this.rewardDescriptionLines = List.copyOf(builder.rewardDescriptionLines);
      this.powerDescriptionLines = List.copyOf(builder.powerDescriptionLines);
   }

   public static Builder builder(God god, int level, String id, String displayName) {
      return new Builder(god, level, id, displayName);
   }

   public String key() {
      return this.god.id + ":" + this.level;
   }

   public static final String NECTAR_TEXT = "1 Nectar every time: drink it for +1 permanent heart (up to " + BlessingRewardSystem.MAX_NECTAR + ")";

   public static final class Builder {
      private final God god;
      private final int level;
      private final String id;
      private final String displayName;
      private final List<Requirement> offering = new ArrayList<>();
      private int xpReward = 0;
      private int repeatXpReward = 0;
      private BiConsumer<ServerPlayerEntity, GodPlayerData> onFirstComplete = (player, data) -> {};
      private BiConsumer<ServerPlayerEntity, GodPlayerData> onRepeat = (player, data) -> {};
      private final List<String> rewardDescriptionLines = new ArrayList<>();
      private final List<String> powerDescriptionLines = new ArrayList<>();
      private final List<String> repeatGifts = new ArrayList<>();

      private Builder(God god, int level, String id, String displayName) {
         this.god = god;
         this.level = level;
         this.id = id;
         this.displayName = displayName;
      }

      public Builder require(Item item, int count) {
         this.offering.add(Requirement.of(item, count));
         return this;
      }

      /** Any mix of the listed items counts. */
      public Builder requireAny(String label, int count, Item... items) {
         this.offering.add(new Requirement(List.of(items), count, stack -> true, label, true));
         return this;
      }

      /** Like {@link #requireAny} but the items are handed back after the offering. */
      public Builder showAny(String label, int count, Item... items) {
         this.offering.add(new Requirement(List.of(items), count, stack -> true, label, false));
         return this;
      }

      /** Only stacks passing {@code test} count (e.g. "an Enchanted Book with a rank III+ enchantment"). */
      public Builder requireMatching(Item item, int count, String label, Predicate<ItemStack> test) {
         this.offering.add(new Requirement(List.of(item), count, test, label, true));
         return this;
      }

      public Builder xp(int xp) {
         this.xpReward = xp;
         return this;
      }

      public Builder repeatXp(int xp) {
         this.repeatXpReward = xp;
         return this;
      }

      /** Runs the first time the level is completed (and again if it is redone after a vow switch reset it). */
      public Builder onFirstComplete(BiConsumer<ServerPlayerEntity, GodPlayerData> action) {
         this.onFirstComplete = this.onFirstComplete.andThen(action);
         return this;
      }

      public Builder onRepeat(BiConsumer<ServerPlayerEntity, GodPlayerData> action) {
         this.onRepeat = this.onRepeat.andThen(action);
         return this;
      }

      /** Convenience: sets flags on first completion. */
      public Builder flags(String... flags) {
         return this.onFirstComplete((player, data) -> {
            for (String flag : flags) {
               data.setFlag(flag);
            }
         });
      }

      public Builder describeReward(String line) {
         this.rewardDescriptionLines.add(line);
         return this;
      }

      public Builder describePower(String line) {
         this.powerDescriptionLines.add(line);
         return this;
      }

      private static final int[] XP = {50, 90, 140, 160, 200, 260, 320, 420, 520, 1000};
      private static final int[] REPEAT_XP = {15, 20, 25, 30, 35, 40, 45, 50, 60, 100};

      /** The usual XP for this level. */
      public Builder standardXp() {
         this.xpReward = XP[this.level - 1];
         this.repeatXpReward = REPEAT_XP[this.level - 1];
         return this;
      }

      /** A small named passive bonus. */
      public Builder passive(String flag, String name, String description) {
         return this.flags(flag).describeReward(name).describePower(name + ": " + description);
      }

      /** Unlocks a named power (passive, active or the vow power). */
      public Builder power(com.greekgods.mod.powers.Powers.Power power) {
         this.flags(power.flag());
         if (power.vow()) {
            this.describeReward("Makes " + this.god.displayName + "'s Vow available (take it with the Vows button)");
            this.describeReward("While sworn: +2 max hearts and " + power.name());
         } else {
            this.describeReward(power.name() + (power.active() ? " (power)" : " (passive)"));
         }

         String cooldown = power.hasCooldown() ? " (cooldown " + com.greekgods.mod.powers.Powers.formatTicks(power.cooldownTicks()) + ")" : "";
         return this.describePower(power.name() + cooldown + ": " + power.description());
      }

      /** Level 9: divine shards on first completion, one more on each repeat. */
      public Builder divineShards(Item shard, int count, String recipeText) {
         God god = this.god;
         int level = this.level;
         return this.flags("divine_shard_" + god.id + ":unlocked")
            .onFirstComplete((player, data) -> GodProgression.giveItems(player, shard, GodProgression.firstEver(data, god, level) ? count : 1))
            .onRepeat((player, data) -> GodProgression.giveItems(player, shard, 1))
            .describeReward(count + " Divine Shards of " + god.displayName + "; repeats give 1 more")
            .describePower(recipeText);
      }

      /** Level 10: one Nectar every time it is completed (so a lost one can be earned again). */
      public Builder nectar() {
         return this.onFirstComplete((player, data) -> GodProgression.giveItems(player, com.greekgods.mod.registry.ModItems.NECTAR, 1))
            .onRepeat((player, data) -> GodProgression.giveItems(player, com.greekgods.mod.registry.ModItems.NECTAR, 1))
            .describeReward(NECTAR_TEXT);
      }

      /** Items handed out every time this level is repeated (listed together in one "Repeat reward" line). */
      public Builder repeatGift(Item item, int count, String name) {
         this.repeatGifts.add(count + " " + name);
         return this.onRepeat((player, data) -> GodProgression.giveItems(player, item, count));
      }

      public BlessingEntry build() {
         if (!this.repeatGifts.isEmpty()) {
            this.describeReward("Repeat reward: " + String.join(", ", this.repeatGifts) + ", XP");
         }

         return new BlessingEntry(this);
      }
   }
}
