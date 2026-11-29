package com.greekgods.mod.progression;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;

public final class BlessingEntry {
   public final int level;
   public final String id;
   public final String displayName;
   public final Map<Item, Integer> offering;
   public final int xpReward;
   public final int repeatXpReward;
   public final BiConsumer<ServerPlayerEntity, HephaestusPlayerData> onFirstComplete;
   public final BiConsumer<ServerPlayerEntity, HephaestusPlayerData> onRepeat;
   public final List<String> rewardDescriptionLines;

   private BlessingEntry(BlessingEntry.Builder var1) {
      this.level = var1.level;
      this.id = var1.id;
      this.displayName = var1.displayName;
      this.offering = var1.offering;
      this.xpReward = var1.xpReward;
      this.repeatXpReward = var1.repeatXpReward;
      this.onFirstComplete = var1.onFirstComplete;
      this.onRepeat = var1.onRepeat;
      this.rewardDescriptionLines = var1.rewardDescriptionLines;
   }

   public static BlessingEntry.Builder builder(int var0, String var1, String var2) {
      return new BlessingEntry.Builder(var0, var1, var2);
   }

   public static final class Builder {
      private final int level;
      private final String id;
      private final String displayName;
      private final Map<Item, Integer> offering = new LinkedHashMap<>();
      private int xpReward = 0;
      private int repeatXpReward = 0;
      private BiConsumer<ServerPlayerEntity, HephaestusPlayerData> onFirstComplete = (var0, var1x) -> {};
      private BiConsumer<ServerPlayerEntity, HephaestusPlayerData> onRepeat = (var0, var1x) -> {};
      private final List<String> rewardDescriptionLines = new ArrayList<>();

      private Builder(int var1, String var2, String var3) {
         this.level = var1;
         this.id = var2;
         this.displayName = var3;
      }

      public BlessingEntry.Builder require(Item var1, int var2) {
         this.offering.put(var1, var2);
         return this;
      }

      public BlessingEntry.Builder xp(int var1) {
         this.xpReward = var1;
         return this;
      }

      public BlessingEntry.Builder repeatXp(int var1) {
         this.repeatXpReward = var1;
         return this;
      }

      public BlessingEntry.Builder onFirstComplete(BiConsumer<ServerPlayerEntity, HephaestusPlayerData> var1) {
         this.onFirstComplete = this.onFirstComplete.andThen(var1);
         return this;
      }

      public BlessingEntry.Builder onRepeat(BiConsumer<ServerPlayerEntity, HephaestusPlayerData> var1) {
         this.onRepeat = this.onRepeat.andThen(var1);
         return this;
      }

      public BlessingEntry.Builder describeReward(String var1) {
         this.rewardDescriptionLines.add(var1);
         return this;
      }

      public BlessingEntry build() {
         return new BlessingEntry(this);
      }
   }
}
