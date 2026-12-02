package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;

/** One altar level of one god: its offering, rewards and the text the altar shows. */
public final class BlessingEntry {
   public final God god;
   public final int level;
   public final String id;
   public final String displayName;
   public final Map<Item, Integer> offering;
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
      this.offering = builder.offering;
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

   public static final class Builder {
      private final God god;
      private final int level;
      private final String id;
      private final String displayName;
      private final Map<Item, Integer> offering = new LinkedHashMap<>();
      private int xpReward = 0;
      private int repeatXpReward = 0;
      private BiConsumer<ServerPlayerEntity, GodPlayerData> onFirstComplete = (player, data) -> {};
      private BiConsumer<ServerPlayerEntity, GodPlayerData> onRepeat = (player, data) -> {};
      private final List<String> rewardDescriptionLines = new ArrayList<>();
      private final List<String> powerDescriptionLines = new ArrayList<>();

      private Builder(God god, int level, String id, String displayName) {
         this.god = god;
         this.level = level;
         this.id = id;
         this.displayName = displayName;
      }

      public Builder require(Item item, int count) {
         this.offering.merge(item, count, Integer::sum);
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

      public BlessingEntry build() {
         return new BlessingEntry(this);
      }
   }
}
