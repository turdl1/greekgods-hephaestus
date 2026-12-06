package com.greekgods.mod.athena;

import net.minecraft.item.Item;
import net.minecraft.item.ShieldItem;

/** Athena's shield: extra damage reduction while blocking (stacks with Bulwark). */
public class AegisItem extends ShieldItem {
   public final float builtInBulwark;

   public AegisItem(Item.Settings settings, float builtInBulwark) {
      super(settings);
      this.builtInBulwark = builtInBulwark;
   }
}
