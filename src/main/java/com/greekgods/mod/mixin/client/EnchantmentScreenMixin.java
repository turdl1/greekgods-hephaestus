package com.greekgods.mod.mixin.client;

import com.greekgods.mod.enchant.EnchantCosts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.EnchantmentScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The Enchanting Table tooltip shows the real (higher) level cost from EnchantCosts instead of vanilla's 1/2/3. */
@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends HandledScreen<EnchantmentScreenHandler> {
   private EnchantmentScreenMixin(EnchantmentScreenHandler handler, PlayerInventory inventory, Text title) {
      super(handler, inventory, title);
   }

   @Unique
   private int greekgods$cost(int slot) {
      MinecraftClient client = MinecraftClient.getInstance();
      RegistryEntry<Enchantment> clue = client.world == null ? null : client.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT)
         .getEntry(this.handler.enchantmentId[slot]).map(entry -> (RegistryEntry<Enchantment>)entry).orElse(null);
      return EnchantCosts.tableCost(slot, clue);
   }

   /** "N Enchantment Levels" for slots 2 and 3. */
   @ModifyArg(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/text/Text;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/text/MutableText;", ordinal = 3),
      index = 1
   )
   private Object[] greekgods$levelCost(Object[] args) {
      if (args.length == 1 && args[0] instanceof Integer rank) {
         return new Object[]{this.greekgods$cost(Math.max(0, Math.min(2, rank - 1)))};
      }

      return args;
   }

   /** Slot 1 says "1 Enchantment Level" in vanilla; show its real cost. */
   @Redirect(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/text/Text;translatable(Ljava/lang/String;)Lnet/minecraft/text/MutableText;", ordinal = 1)
   )
   private MutableText greekgods$firstSlotCost(String key) {
      if ("container.enchant.level.one".equals(key)) {
         return Text.translatable("container.enchant.level.many", this.greekgods$cost(0));
      }

      return Text.translatable(key);
   }
}
