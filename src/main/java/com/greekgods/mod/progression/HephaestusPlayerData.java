package com.greekgods.mod.progression;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

public class HephaestusPlayerData {
   public int highestCompletedLevel = 0;
   public final Set<String> permanentFlags = new HashSet<>();
   public int crystallizedHoney = 0;
   public int nectar = 0;
   public boolean hasHephaestusVow = false;
   public boolean vowMaxHeartsGranted = false;
   public int divineShardsHephaestus = 0;

   public boolean hasFlag(String var1) {
      return this.permanentFlags.contains(var1);
   }

   public void setFlag(String var1) {
      this.permanentFlags.add(var1);
   }

   public boolean isLevelCompleted(int var1) {
      return this.highestCompletedLevel >= var1;
   }

   public NbtCompound writeNbt() {
      NbtCompound var1 = new NbtCompound();
      var1.putInt("highestCompletedLevel", this.highestCompletedLevel);
      var1.putInt("crystallizedHoney", this.crystallizedHoney);
      var1.putInt("nectar", this.nectar);
      var1.putBoolean("hasHephaestusVow", this.hasHephaestusVow);
      var1.putBoolean("vowMaxHeartsGranted", this.vowMaxHeartsGranted);
      var1.putInt("divineShardsHephaestus", this.divineShardsHephaestus);
      NbtList var2 = new NbtList();

      for (String var4 : this.permanentFlags) {
         var2.add(NbtString.of(var4));
      }

      var1.put("permanentFlags", var2);
      return var1;
   }

   public static HephaestusPlayerData readNbt(NbtCompound var0) {
      HephaestusPlayerData var1 = new HephaestusPlayerData();
      var1.highestCompletedLevel = var0.getInt("highestCompletedLevel");
      var1.crystallizedHoney = var0.getInt("crystallizedHoney");
      var1.nectar = var0.getInt("nectar");
      var1.hasHephaestusVow = var0.getBoolean("hasHephaestusVow");
      var1.vowMaxHeartsGranted = var0.getBoolean("vowMaxHeartsGranted");
      var1.divineShardsHephaestus = var0.getInt("divineShardsHephaestus");
      if (var0.get("permanentFlags") instanceof NbtList var2) {
         for (int var4 = 0; var4 < var2.size(); var4++) {
            var1.permanentFlags.add(var2.getString(var4));
         }
      }

      return var1;
   }
}
