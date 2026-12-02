package com.greekgods.mod.equipment;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

/** Ichor Forging (Hephaestus Lv 7): the item keeps everything, its name turns nether red and its durability doubles. Once per item. */
public final class IchorForging {
   public static final int DURABILITY_MULTIPLIER = 2;
   public static final int NETHER_RED = 0xB3262B;
   public static final String UNLOCK_FLAG = "ichor_forging:unlocked";
   private static final String MARKER = "greekgods_ichor_forged";

   private IchorForging() {
   }

   public static boolean isForged(ItemStack stack) {
      NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
      return data != null && data.copyNbt().getBoolean(MARKER);
   }

   public static ItemStack forge(ItemStack base) {
      ItemStack result = base.copyWithCount(1);
      Text name = base.getName().copy().setStyle(Style.EMPTY.withColor(NETHER_RED).withItalic(false));
      result.set(DataComponentTypes.CUSTOM_NAME, name);
      result.set(DataComponentTypes.MAX_DAMAGE, base.getMaxDamage() * DURABILITY_MULTIPLIER);
      NbtComponent.set(DataComponentTypes.CUSTOM_DATA, result, nbt -> nbt.putBoolean(MARKER, true));
      return result;
   }
}
