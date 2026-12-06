package com.greekgods.mod.mixin;

import com.greekgods.mod.market.Market;
import com.greekgods.mod.market.MarketHolder;
import com.greekgods.mod.market.MarketInventory;
import com.greekgods.mod.market.MarketSlots;
import java.util.List;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.village.Merchant;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The market below the trade screen: sell almost anything to the right profession, and buy their staples. */
@Mixin(MerchantScreenHandler.class)
public abstract class MerchantScreenHandlerMixin extends ScreenHandler implements MarketHolder {
   @Unique
   private PropertyDelegate greekgods$marketProps;
   @Unique
   private MarketInventory greekgods$market;
   @Unique
   private int greekgods$firstSlot;
   @Unique
   private PlayerEntity greekgods$player;

   protected MerchantScreenHandlerMixin(@Nullable ScreenHandlerType<?> type, int syncId) {
      super(type, syncId);
   }

   @Inject(method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;Lnet/minecraft/village/Merchant;)V", at = @At("RETURN"))
   private void greekgods$addMarket(int syncId, PlayerInventory playerInventory, Merchant merchant, CallbackInfo ci) {
      this.greekgods$player = playerInventory.player;
      this.greekgods$marketProps = new ArrayPropertyDelegate(1);
      if (merchant instanceof VillagerEntity villager) {
         this.greekgods$marketProps.set(0, Market.professionIndex(villager.getVillagerData().getProfession()));
      }

      this.addProperties(this.greekgods$marketProps);
      this.greekgods$market = new MarketInventory(() -> this.greekgods$marketProps.get(0), playerInventory.player);
      this.greekgods$firstSlot = this.slots.size();
      this.addSlot(new MarketSlots.Sell(this.greekgods$market, SELL_SLOT_X, SLOT_Y));
      this.addSlot(new MarketSlots.Output(this.greekgods$market, OUTPUT_SLOT_X, SLOT_Y));
   }

   @Override
   public Inventory greekgods$market() {
      return this.greekgods$market;
   }

   @Override
   public int greekgods$profession() {
      return this.greekgods$marketProps == null ? 0 : this.greekgods$marketProps.get(0);
   }

   @Override
   public int greekgods$firstMarketSlot() {
      return this.greekgods$firstSlot;
   }

   @Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
   private void greekgods$marketQuickMove(PlayerEntity player, int index, CallbackInfoReturnable<ItemStack> cir) {
      int sell = this.greekgods$firstSlot;
      if (index == sell) {
         Slot slot = this.slots.get(index);
         ItemStack stack = slot.getStack();
         ItemStack original = stack.copy();
         if (!stack.isEmpty() && this.insertItem(stack, 3, 39, true)) {
            slot.markDirty();
            cir.setReturnValue(original);
         } else {
            cir.setReturnValue(ItemStack.EMPTY);
         }
      } else if (index == sell + 1) {
         // Take as many Emeralds as the offered stack covers.
         int taken = 0;
         while (!this.greekgods$market.getStack(1).isEmpty()) {
            ItemStack emerald = new ItemStack(Items.EMERALD);
            if (!this.insertItem(emerald, 3, 39, true)) {
               break;
            }

            this.greekgods$market.consumeForOne();
            taken++;
         }

         if (taken > 0 && !player.getWorld().isClient) {
            player.playSoundToPlayer(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.4F, 1.6F);
         }

         cir.setReturnValue(ItemStack.EMPTY);
      } else if (index >= 3 && index < 39) {
         // Items this villager buys go straight into the sell slot.
         Slot slot = this.slots.get(index);
         ItemStack stack = slot.getStack();
         Market.Value value = Market.value(stack);
         if (value != null && value.profession() == this.greekgods$profession()) {
            ItemStack original = stack.copy();
            if (this.insertItem(stack, sell, sell + 1, false)) {
               slot.markDirty();
               this.greekgods$market.markDirty();
               cir.setReturnValue(stack.isEmpty() ? ItemStack.EMPTY : original);
            }
         }
      }
   }

   @Inject(method = "onClosed", at = @At("TAIL"))
   private void greekgods$returnSellSlot(PlayerEntity player, CallbackInfo ci) {
      if (!player.getWorld().isClient && this.greekgods$market != null) {
         ItemStack offered = this.greekgods$market.removeStack(0);
         this.greekgods$market.setStack(1, ItemStack.EMPTY);
         if (!offered.isEmpty()) {
            player.getInventory().offerOrDrop(offered);
         }
      }
   }

   @Override
   public boolean onButtonClick(PlayerEntity player, int id) {
      List<Market.Offer> offers = Market.offers(this.greekgods$profession());
      int index = id - BUY_BUTTON;
      if (index < 0 || index >= offers.size()) {
         return false;
      }

      Market.Offer offer = offers.get(index);
      if (!player.getAbilities().creativeMode) {
         int emeralds = player.getInventory().count(Items.EMERALD);
         if (emeralds < offer.price()) {
            return false;
         }

         int remaining = offer.price();
         PlayerInventory inventory = player.getInventory();
         for (int i = 0; i < inventory.size() && remaining > 0; i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isOf(Items.EMERALD)) {
               int take = Math.min(remaining, stack.getCount());
               stack.decrement(take);
               remaining -= take;
            }
         }
      }

      player.getInventory().offerOrDrop(offer.stack().copy());
      if (!player.getWorld().isClient) {
         player.playSoundToPlayer(SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 0.6F, 1.0F);
      }

      return true;
   }
}
