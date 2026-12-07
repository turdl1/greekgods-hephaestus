package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

/** Everything the mod remembers about one player: per-god levels, unlocked flags, the active vow, cooldowns and Nectar. */
public class GodPlayerData {
   private final EnumMap<God, Integer> levels = new EnumMap<>(God.class);
   public final Set<String> permanentFlags = new HashSet<>();
   /** Flags granted by a level's first completion, keyed "god:level", so a vow switch can take them back. */
   public final Map<String, Set<String>> levelFlags = new HashMap<>();
   /** "god:level" for every level ever completed for the first time; never revoked (stops reward farming). */
   public final Set<String> everCompleted = new HashSet<>();
   public God activeVow = null;
   /** Game time after which the vow may be changed again. */
   public long vowChangeAllowedAt = 0L;
   /** Power id -> game time at which it is ready again. */
   public final Map<String, Long> cooldowns = new HashMap<>();
   /** The altar tab the player last looked at. */
   public God lastAltarGod = null;
   /** Day number on which Divine Revelry was last used. */
   public long revelryDay = -1L;
   public int nectarConsumed = 0;

   public int getLevel(God god) {
      return this.levels.getOrDefault(god, 0);
   }

   public void setLevel(God god, int level) {
      this.levels.put(god, level);
   }

   public boolean hasFlag(String flag) {
      return this.permanentFlags.contains(flag);
   }

   public void setFlag(String flag) {
      this.permanentFlags.add(flag);
   }

   public boolean isLevelCompleted(God god, int level) {
      return this.getLevel(god) >= level;
   }

   public boolean hasVow(God god) {
      return this.activeVow == god;
   }

   public long readyAt(String power) {
      return this.cooldowns.getOrDefault(power, 0L);
   }

   public boolean onCooldown(String power, long now) {
      return now < this.readyAt(power);
   }

   public void startCooldown(String power, long now, long ticks) {
      this.cooldowns.put(power, now + ticks);
   }

   public NbtCompound writeNbt() {
      NbtCompound nbt = new NbtCompound();
      NbtCompound levelsNbt = new NbtCompound();
      for (Map.Entry<God, Integer> entry : this.levels.entrySet()) {
         levelsNbt.putInt(entry.getKey().id, entry.getValue());
      }

      nbt.put("levels", levelsNbt);
      nbt.put("permanentFlags", toList(this.permanentFlags));
      nbt.put("everCompleted", toList(this.everCompleted));
      NbtCompound levelFlagsNbt = new NbtCompound();
      for (Map.Entry<String, Set<String>> entry : this.levelFlags.entrySet()) {
         levelFlagsNbt.put(entry.getKey(), toList(entry.getValue()));
      }

      nbt.put("levelFlags", levelFlagsNbt);
      if (this.activeVow != null) {
         nbt.putString("activeVow", this.activeVow.id);
      }

      nbt.putLong("vowChangeAllowedAt", this.vowChangeAllowedAt);
      NbtCompound cooldownsNbt = new NbtCompound();
      this.cooldowns.forEach(cooldownsNbt::putLong);
      nbt.put("cooldowns", cooldownsNbt);
      if (this.lastAltarGod != null) {
         nbt.putString("lastAltarGod", this.lastAltarGod.id);
      }

      nbt.putLong("revelryDay", this.revelryDay);
      nbt.putInt("nectarConsumed", this.nectarConsumed);
      return nbt;
   }

   public static GodPlayerData readNbt(NbtCompound nbt) {
      GodPlayerData data = new GodPlayerData();
      readList(nbt, "permanentFlags", data.permanentFlags);
      readList(nbt, "everCompleted", data.everCompleted);
      if (nbt.contains("levels", NbtElement.COMPOUND_TYPE)) {
         NbtCompound levelsNbt = nbt.getCompound("levels");
         for (God god : God.values()) {
            data.levels.put(god, levelsNbt.getInt(god.id));
         }

         NbtCompound levelFlagsNbt = nbt.getCompound("levelFlags");
         for (String key : levelFlagsNbt.getKeys()) {
            Set<String> flags = new HashSet<>();
            readList(levelFlagsNbt, key, flags);
            data.levelFlags.put(key, flags);
         }

         data.activeVow = God.byId(nbt.getString("activeVow"));
         data.vowChangeAllowedAt = 0L; // vow changes no longer have a waiting time
         NbtCompound cooldownsNbt = nbt.getCompound("cooldowns");
         for (String key : cooldownsNbt.getKeys()) {
            data.cooldowns.put(key, cooldownsNbt.getLong(key));
         }

         data.lastAltarGod = God.byId(nbt.getString("lastAltarGod"));
         data.revelryDay = nbt.contains("revelryDay") ? nbt.getLong("revelryDay") : -1L;
         data.nectarConsumed = nbt.getInt("nectarConsumed");
      } else {
         // 0.2.0 save: a single Hephaestus track.
         int level = nbt.getInt("highestCompletedLevel");
         data.levels.put(God.HEPHAESTUS, level);
         for (int i = 1; i <= level; i++) {
            data.everCompleted.add(God.HEPHAESTUS.id + ":" + i);
         }

         data.levelFlags.put("hephaestus:8", new HashSet<>(Set.of("power:forgeheart")));
         data.levelFlags.put("hephaestus:9", new HashSet<>(Set.of("divine_shard_hephaestus:unlocked")));
         data.levelFlags.put("hephaestus:10", new HashSet<>(Set.of("final_ascension:granted", "power:wrath_of_the_forge")));
         if (nbt.getBoolean("hasHephaestusVow")) {
            data.activeVow = God.HEPHAESTUS;
         }

         data.nectarConsumed = nbt.getInt("nectar");
      }

      data.migrateFlags();

      return data;
   }

   /** 1.1 Demeter flags: Frost Wave moved from level 6 to the vow, Harvest became a level-6 passive, Seasons replaced Eternal Harvest. */
   private void migrateFlags() {
      this.renameFlag("demeter:frost_wave", "demeter:harvest_blessing");
      this.renameFlag("demeter:vow_power", "demeter:frost_vow");
      this.renameFlag("demeter:eternal_harvest", "demeter:seasons");
   }

   private void renameFlag(String from, String to) {
      if (this.permanentFlags.remove(from)) {
         this.permanentFlags.add(to);
      }

      for (Set<String> flags : this.levelFlags.values()) {
         if (flags.remove(from)) {
            flags.add(to);
         }
      }
   }

   private static NbtList toList(Set<String> values) {
      NbtList list = new NbtList();
      for (String value : values) {
         list.add(NbtString.of(value));
      }

      return list;
   }

   private static void readList(NbtCompound nbt, String key, Set<String> into) {
      if (nbt.get(key) instanceof NbtList list) {
         for (int i = 0; i < list.size(); i++) {
            into.add(list.getString(i));
         }
      }
   }
}
