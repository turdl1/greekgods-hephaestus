package com.greekgods.mod.mixin;

import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.powers.ItemBreakage;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.util.PlayerProgressionSync;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.ForgingSlotsManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Athena's anvil: no "Too Expensive" (cost capped at 30 levels, halved with Mastery), no prior-work penalty, ranks and
 * enchantment count capped by Athena level, +3 levels per enchantment already on the item, +2 per rank of a damage enchantment, and repairing
 * anything with its repair material costs no XP.
 */
@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin extends ForgingScreenHandler {
   @Shadow
   @Final
   private Property levelCost;

   private AnvilScreenHandlerMixin(ScreenHandlerType<?> type, int syncId, net.minecraft.entity.player.PlayerInventory inv, ScreenHandlerContext ctx, ForgingSlotsManager slots) {
      super(type, syncId, inv, ctx, slots);
   }

   // Vanilla compares the cost against 40 twice ("Too Expensive"); lift that limit and cap the cost at TAIL instead.
   @ModifyConstant(method = "updateResult", constant = {@Constant(intValue = 40, ordinal = 1), @Constant(intValue = 40, ordinal = 2)})
   private int greekgods$noTooExpensive(int original) {
      return Integer.MAX_VALUE;
   }

   private int greekgods$cap(int cost) {
      int capped = Math.min(cost, 30);
      if (this.player instanceof ServerPlayerEntity serverPlayer && PlayerProgressionSync.get(serverPlayer).hasFlag(AthenaEnchanting.MASTERY_FLAG)) {
         capped = Math.max(1, capped / 2);
      }

      return capped;
   }

   /** Vanilla refuses to hand out a 0-level result; free material repairs must still be takeable. */
   @Inject(method = "canTakeOutput", at = @At("HEAD"), cancellable = true)
   private void greekgods$freeRepair(PlayerEntity player, boolean present, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
      ItemStack left = this.input.getStack(0);
      ItemStack right = this.input.getStack(1);
      if (present && this.levelCost.get() == 0 && !right.isEmpty() && left.canRepairWith(right)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "updateResult", at = @At("TAIL"))
   private void greekgods$athenaRules(CallbackInfo ci) {
      ItemStack output = this.output.getStack(0);
      if (output.isEmpty()) {
         return;
      }

      if (this.input.getStack(0).getCount() > 1 && !this.input.getStack(1).isEmpty() && !this.player.getAbilities().creativeMode) {
         this.output.setStack(0, ItemStack.EMPTY); // vanilla never enchants stacked items
         this.levelCost.set(0);
         this.sendContentUpdates();
         return;
      }

      ItemStack left = this.input.getStack(0);
      ItemStack right = this.input.getStack(1);
      ItemEnchantmentsComponent before = EnchantmentHelper.getEnchantments(left);
      ItemEnchantmentsComponent after = EnchantmentHelper.getEnchantments(output);
      boolean addsEnchantments = false;
      for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : after.getEnchantmentEntries()) {
         if (entry.getIntValue() > before.getLevel(entry.getKey())) {
            addsEnchantments = true;
         }
      }

      if (this.player instanceof ServerPlayerEntity serverPlayer) {
         GodPlayerData data = PlayerProgressionSync.get(serverPlayer);
         // The enchantment count cap applies in creative too.
         if (after.getSize() > Math.max(before.getSize(), AthenaEnchanting.maxCount(data))) {
            serverPlayer.sendMessage(net.minecraft.text.Text.literal("This item can only hold " + AthenaEnchanting.maxCount(data)
               + " enchantments at your Athena level.").formatted(net.minecraft.util.Formatting.RED), true);
            this.output.setStack(0, ItemStack.EMPTY);
            this.levelCost.set(0);
            this.sendContentUpdates();
            return;
         }
      }

      if (this.player instanceof ServerPlayerEntity serverPlayer && !serverPlayer.getAbilities().creativeMode) {
         GodPlayerData data = PlayerProgressionSync.get(serverPlayer);
         for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : EnchantmentHelper.getEnchantments(output).getEnchantmentEntries()) {
            if (entry.getIntValue() > before.getLevel(entry.getKey()) && !AthenaEnchanting.allowed(data, entry.getKey(), entry.getIntValue())) {
               AthenaEnchanting.Info info = AthenaEnchanting.info(entry.getKey());
               if (info != null) {
                  serverPlayer.sendMessage(net.minecraft.text.Text.literal(info.name() + " " + AthenaEnchanting.roman(entry.getIntValue()) + " needs Athena Level "
                     + entry.getIntValue() + ".").formatted(net.minecraft.util.Formatting.RED), true);
               }

               this.output.setStack(0, ItemStack.EMPTY);
               this.levelCost.set(0);
               this.sendContentUpdates();
               return;
            }
         }
      }

      output.set(DataComponentTypes.REPAIR_COST, 0);
      int cost = this.greekgods$cap(this.levelCost.get());
      if (addsEnchantments) {
         // Each enchantment already on the item makes the next one dearer, and damage enchantments cost extra per rank added.
         cost += com.greekgods.mod.enchant.EnchantCosts.ANVIL_PER_EXISTING * before.getSize();
         for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : after.getEnchantmentEntries()) {
            int gained = entry.getIntValue() - before.getLevel(entry.getKey());
            if (gained > 0 && com.greekgods.mod.enchant.EnchantCosts.isDamage(entry.getKey())) {
               cost += com.greekgods.mod.enchant.EnchantCosts.ANVIL_PER_DAMAGE_RANK * gained;
            }
         }
      }

      // Never reach 40, which the client shows as "Too Expensive!": the cost is always shown and checked like vanilla.
      this.levelCost.set(Math.min(39, cost));
      // Repairing with the item's material never costs XP.
      if (!right.isEmpty() && left.canRepairWith(right)) {
         this.levelCost.set(0);
      }

      this.sendContentUpdates();
   }
}
