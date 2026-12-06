package com.greekgods.mod.mixin;

import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Enchanting Table follows Athena's rules: only the 1.1 enchantments, ranks and enchantment count capped by Athena level. */
@Mixin(EnchantmentScreenHandler.class)
public abstract class EnchantmentScreenHandlerMixin {
   @Unique
   private ServerPlayerEntity greekgods$player;

   @Inject(method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;Lnet/minecraft/screen/ScreenHandlerContext;)V", at = @At("RETURN"))
   private void greekgods$capturePlayer(int syncId, PlayerInventory inventory, ScreenHandlerContext context, CallbackInfo ci) {
      if (inventory.player instanceof ServerPlayerEntity player) {
         this.greekgods$player = player;
      }
   }

   @ModifyArg(
      method = "generateEnchantments",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/enchantment/EnchantmentHelper;generateEnchantments(Lnet/minecraft/util/math/random/Random;Lnet/minecraft/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"
      ),
      index = 3
   )
   private Stream<RegistryEntry<Enchantment>> greekgods$onlyUnlocked(Stream<RegistryEntry<Enchantment>> candidates) {
      if (this.greekgods$player == null) {
         return candidates;
      }

      GodPlayerData data = PlayerProgressionSync.get(this.greekgods$player);
      return candidates.filter(entry -> AthenaEnchanting.isUnlocked(data, entry));
   }

   @Inject(method = "generateEnchantments", at = @At("RETURN"))
   private void greekgods$capRanks(DynamicRegistryManager registries, ItemStack stack, int slot, int level, CallbackInfoReturnable<List<EnchantmentLevelEntry>> cir) {
      if (this.greekgods$player == null) {
         return;
      }

      GodPlayerData data = PlayerProgressionSync.get(this.greekgods$player);
      int max = AthenaEnchanting.maxRank(data);
      int count = AthenaEnchanting.maxCount(data);
      while (cir.getReturnValue().size() > count) {
         cir.getReturnValue().remove(cir.getReturnValue().size() - 1);
      }

      List<EnchantmentLevelEntry> list = cir.getReturnValue();
      for (int i = 0; i < list.size(); i++) {
         EnchantmentLevelEntry entry = list.get(i);
         if (entry.level > max) {
            list.set(i, new EnchantmentLevelEntry(entry.enchantment, max));
         }
      }
   }
}
