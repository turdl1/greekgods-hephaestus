package com.greekgods.mod.god;

import net.minecraft.util.Formatting;

/** The gods that have a progression track. Order is the altar tab order and the sync order. */
public enum God {
   HEPHAESTUS("hephaestus", "Hephaestus", Formatting.GOLD, 0xFFE07020),
   ATHENA("athena", "Athena", Formatting.AQUA, 0xFF5AA0E0),
   DEMETER("demeter", "Demeter", Formatting.GREEN, 0xFF58B040);

   public final String id;
   public final String displayName;
   public final Formatting formatting;
   public final int color;

   God(String id, String displayName, Formatting formatting, int color) {
      this.id = id;
      this.displayName = displayName;
      this.formatting = formatting;
      this.color = color;
   }

   public static God byId(String id) {
      for (God god : values()) {
         if (god.id.equals(id)) {
            return god;
         }
      }

      return null;
   }

   public static God byOrdinal(int ordinal) {
      return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
   }
}
