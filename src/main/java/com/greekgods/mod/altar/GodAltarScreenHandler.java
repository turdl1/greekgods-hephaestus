package com.greekgods.mod.altar;

import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.BlessingRewardSystem;
import com.greekgods.mod.progression.HephaestusPlayerData;
import com.greekgods.mod.progression.HephaestusProgression;
import com.greekgods.mod.registry.ModBlocks;
import com.greekgods.mod.registry.ModScreenHandlers;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class GodAltarScreenHandler extends ScreenHandler {
   public static final int CONFIRM_BUTTON = 0;
   public static final int PREVIOUS_BUTTON = 11;
   public static final int NEXT_BUTTON = 12;
   // Layout (shared with GodAltarScreen). The whole panel is 226 px tall so the hotbar stays on screen at normal GUI scales.
   public static final int OFFERING_X = 9;
   public static final int OFFERING_Y = 52;
   public static final int OFFERING_STEP_X = 22;
   public static final int OFFERING_STEP_Y = 32;
   public static final int INVENTORY_X = 80;
   public static final int INVENTORY_Y = 146;
   public static final int HOTBAR_Y = 204;
   public final Inventory offeringInventory;
   public final PropertyDelegate propertyDelegate;
   private final GodAltarBlockEntity blockEntity;
   private final PlayerInventory playerInventory;

   public GodAltarScreenHandler(int var1, PlayerInventory var2, Inventory var3, GodAltarBlockEntity var4) {
      super(ModScreenHandlers.GOD_ALTAR_SCREEN_HANDLER, var1);
      this.offeringInventory = var3;
      this.blockEntity = var4;
      this.playerInventory = var2;
      this.propertyDelegate = new ArrayPropertyDelegate(2);
      if (var2.player instanceof ServerPlayerEntity var5) {
         HephaestusPlayerData var10 = PlayerProgressionSync.get(var5);
         this.propertyDelegate.set(0, var10.highestCompletedLevel);
         this.propertyDelegate.set(1, Math.min(10, var10.highestCompletedLevel + 1));
      } else {
         this.propertyDelegate.set(1, 1);
      }

      this.addProperties(this.propertyDelegate);

      for (int var7 = 0; var7 < 12; var7++) {
         final int var11 = var7;
         this.addSlot(new Slot(var3, var11, OFFERING_X + var7 % 6 * OFFERING_STEP_X, OFFERING_Y + var7 / 6 * OFFERING_STEP_Y) {
            private AltarLayout.SlotSpec spec() {
               List var1x = AltarLayout.specsFor(GodAltarScreenHandler.this.getSelectedLevel());
               return var11 < var1x.size() ? (AltarLayout.SlotSpec)var1x.get(var11) : null;
            }

            @Override
            public boolean isEnabled() {
               return this.spec() != null;
            }

            @Override
            public boolean canInsert(ItemStack stack) {
               AltarLayout.SlotSpec var2x = this.spec();
               return var2x != null && stack.isOf(var2x.item());
            }

            @Override
            public int getMaxItemCount() {
               AltarLayout.SlotSpec var1x = this.spec();
               return var1x == null ? 0 : var1x.count();
            }

            @Override
            public int getMaxItemCount(ItemStack stack) {
               return this.canInsert(stack) ? this.getMaxItemCount() : 0;
            }
         });
      }

      for (int var8 = 0; var8 < 3; var8++) {
         for (int var12 = 0; var12 < 9; var12++) {
            this.addSlot(new Slot(var2, var12 + var8 * 9 + 9, INVENTORY_X + var12 * 18, INVENTORY_Y + var8 * 18));
         }
      }

      for (int var9 = 0; var9 < 9; var9++) {
         this.addSlot(new Slot(var2, var9, INVENTORY_X + var9 * 18, HOTBAR_Y));
      }
   }

   public int getCurrentLevel() {
      return this.propertyDelegate.get(0);
   }

   public int getSelectedLevel() {
      return this.propertyDelegate.get(1);
   }

   public int getOfferingSlotCount() {
      return AltarLayout.specsFor(this.getSelectedLevel()).size();
   }

   public AltarLayout.SlotSpec getOfferingSpec(int var1) {
      List var2 = AltarLayout.specsFor(this.getSelectedLevel());
      return var1 >= 0 && var1 < var2.size() ? (AltarLayout.SlotSpec)var2.get(var1) : null;
   }

   public boolean isOfferingSlotFull(int var1) {
      AltarLayout.SlotSpec var2 = this.getOfferingSpec(var1);
      return var2 != null && this.offeringInventory.getStack(var1).getCount() >= var2.count();
   }

   @Override
   public boolean onButtonClick(PlayerEntity player, int id) {
      if (!(player instanceof ServerPlayerEntity var3)) {
         return false;
      } else {
         HephaestusPlayerData var4 = PlayerProgressionSync.get(var3);
         if (id == 11 || id == 12) {
            int var9 = this.getSelectedLevel();
            int var10 = var9 + (id == 11 ? -1 : 1);
            if (var10 >= 1 && var10 <= Math.min(10, var4.highestCompletedLevel + 1) && var10 != var9) {
               this.returnOfferingItems(var3);
               this.propertyDelegate.set(1, var10);
            }

            return true;
         } else {
            if (id != 0) {
               return false;
            }

            int var5 = this.getSelectedLevel();
            if (var5 >= 1 && var5 <= var4.highestCompletedLevel + 1) {
               BlessingEntry var6 = HephaestusProgression.byLevel(var5);
               if (var6 == null) {
                  return false;
               }

               ArrayList var7 = new ArrayList(this.getOfferingSlotCount());

               for (int var8 = 0; var8 < this.getOfferingSlotCount(); var8++) {
                  var7.add(this.offeringInventory.getStack(var8));
               }

               if (!BlessingRewardSystem.attemptCompleteLevel(var3, var4, var6, var7)) {
                  var3.sendMessage(Text.translatable("greekgods.altar.not_enough"), true);
                  return false;
               } else {
                  BlessingRewardSystem.consumeOffering(var6, var7);
                  this.offeringInventory.markDirty();
                  this.propertyDelegate.set(0, var4.highestCompletedLevel);
                  this.propertyDelegate.set(1, Math.min(10, var4.highestCompletedLevel + 1));
                  var3.sendMessage(Text.translatable("greekgods.altar.success", var6.displayName), true);
                  return true;
               }
            } else {
               return false;
            }
         }
      }
   }

   private void returnOfferingItems(PlayerEntity var1) {
      for (int var2 = 0; var2 < 12; var2++) {
         ItemStack var3 = this.offeringInventory.getStack(var2);
         if (!var3.isEmpty()) {
            this.offeringInventory.setStack(var2, ItemStack.EMPTY);
            if (!var1.getInventory().insertStack(var3)) {
               var1.dropItem(var3, false);
            }
         }
      }

      this.offeringInventory.markDirty();
   }

   @Override
   public ItemStack quickMove(PlayerEntity player, int slot) {
      if (slot >= 0 && slot < this.slots.size()) {
         Slot var3 = this.slots.get(slot);
         if (!var3.hasStack()) {
            return ItemStack.EMPTY;
         }

         ItemStack var4 = var3.getStack();
         ItemStack var5 = var4.copy();
         if (slot < 12) {
            if (!this.insertItem(var4, 12, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else {
            boolean var6 = false;

            for (int var7 = 0; var7 < 12 && !var4.isEmpty(); var7++) {
               Slot var8 = this.slots.get(var7);
               if (var8.isEnabled() && var8.canInsert(var4) && this.insertItem(var4, var7, var7 + 1, false)) {
                  var6 = true;
               }
            }

            if (!var6) {
               return ItemStack.EMPTY;
            }
         }

         if (var4.isEmpty()) {
            var3.setStack(ItemStack.EMPTY);
         } else {
            var3.markDirty();
         }

         return var5;
      } else {
         return ItemStack.EMPTY;
      }
   }

   @Override
   public void onClosed(PlayerEntity player) {
      super.onClosed(player);
      if (!player.getWorld().isClient) {
         this.returnOfferingItems(player);
      }
   }

   @Override
   public boolean canUse(PlayerEntity player) {
      return this.blockEntity == null
         || player.getWorld().getBlockState(this.blockEntity.getPos()).isOf(ModBlocks.GOD_ALTAR)
            && player.squaredDistanceTo(this.blockEntity.getPos().getX() + 0.5, this.blockEntity.getPos().getY() + 0.5, this.blockEntity.getPos().getZ() + 0.5)
               <= 64.0;
   }
}
