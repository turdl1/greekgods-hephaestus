package com.greekgods.mod.altar;

import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.HephaestusProgression;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.item.Item;

public final class AltarLayout {
   public static final int SLOT_COUNT = 12;

   private AltarLayout() {
   }

   public static List<AltarLayout.SlotSpec> specsFor(int var0) {
      BlessingEntry var1 = HephaestusProgression.byLevel(var0);
      if (var1 == null) {
         return List.of();
      }

      ArrayList var2 = new ArrayList();

      for (Entry var4 : var1.offering.entrySet()) {
         int var5 = (Integer)var4.getValue();
         int var6 = Math.max(1, ((Item)var4.getKey()).getMaxCount());

         while (var5 > 0) {
            int var7 = Math.min(var6, var5);
            var2.add(new AltarLayout.SlotSpec((Item)var4.getKey(), var7));
            var5 -= var7;
         }
      }

      if (var2.size() > 12) {
         throw new IllegalStateException("Altar level " + var0 + " needs " + var2.size() + " slots; maximum is 12");
      } else {
         return List.copyOf(var2);
      }
   }

   public record SlotSpec(Item item, int count) {
   }
}
