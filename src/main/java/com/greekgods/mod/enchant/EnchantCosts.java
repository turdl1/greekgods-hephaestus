package com.greekgods.mod.enchant;

import java.util.Set;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;

/**
 * XP costs for enchanting. Everything costs more than in vanilla Minecraft, and the enchantments that add damage cost
 * the most. (Their anvil costs are also raised in the enchantment data files.)
 */
public final class EnchantCosts {
   /** Enchantments that make a weapon hit harder. */
   public static final Set<RegistryKey<Enchantment>> DAMAGE = Set.of(
      AthenaEnchanting.CRITICAL_CHANCE, AthenaEnchanting.KNOCKBACK, AthenaEnchanting.SMITE, AthenaEnchanting.SWEEPING_EDGE,
      AthenaEnchanting.POWER, AthenaEnchanting.SPLIT_SHOT, AthenaEnchanting.PIERCING, AthenaEnchanting.AFTERBURN
   );
   /** Levels per table slot (vanilla takes 1, 2 or 3). */
   public static final int TABLE_LEVELS_PER_SLOT = 3;
   /** Extra levels per table slot when the offer is a damage enchantment. */
   public static final int TABLE_DAMAGE_EXTRA_PER_SLOT = 2;
   /** Anvil: extra levels for every enchantment already on the item. */
   public static final int ANVIL_PER_EXISTING = 3;
   /** Anvil: extra levels for every rank of a damage enchantment added. */
   public static final int ANVIL_PER_DAMAGE_RANK = 2;

   /** Implemented on EnchantmentScreenHandler by mixin. */
   public interface TableHooks {
      int greekgods$levelsFor(net.minecraft.entity.player.PlayerEntity player, int vanillaLevels);
   }

   private EnchantCosts() {
   }

   public static boolean isDamage(@Nullable RegistryEntry<Enchantment> enchantment) {
      return enchantment != null && enchantment.getKey().map(DAMAGE::contains).orElse(false);
   }

   /** Levels the Enchanting Table takes for slot 0, 1 or 2 whose shown enchantment is {@code clue}: 3/6/9, or 5/10/15 for damage. */
   public static int tableCost(int slot, @Nullable RegistryEntry<Enchantment> clue) {
      int rank = slot + 1;
      return rank * TABLE_LEVELS_PER_SLOT + (isDamage(clue) ? rank * TABLE_DAMAGE_EXTRA_PER_SLOT : 0);
   }
}
