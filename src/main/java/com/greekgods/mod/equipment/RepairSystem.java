package com.greekgods.mod.equipment;

import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.items.RepairableSwordItem;
import com.greekgods.mod.items.RepairableToolItem;
import net.minecraft.item.ItemStack;

public final class RepairSystem {
   public static final float[] UNBREAKING_RESTORE_CHANCE = new float[]{0.05F, 0.1F, 0.15F, 0.2F, 0.25F};

   private RepairSystem() {
   }

   public static boolean isUnbreakableCapableItem(ItemStack var0) {
      return var0.getItem() instanceof RepairableArmorItem || var0.getItem() instanceof RepairableSwordItem || var0.getItem() instanceof RepairableToolItem;
   }
}
