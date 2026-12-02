package com.greekgods.mod.altar;

import com.greekgods.mod.god.God;
import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.BlessingRewardSystem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.progression.GodProgression;
import com.greekgods.mod.progression.VowSystem;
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
import net.minecraft.util.Formatting;

/**
 * The altar serves every god. Tabs pick the god, arrows pick the level, and the Vows panel lets the player swear
 * (or switch) their single active vow.
 */
public class GodAltarScreenHandler extends ScreenHandler {
   public static final int CONFIRM_BUTTON = 0;
   public static final int PREVIOUS_BUTTON = 11;
   public static final int NEXT_BUTTON = 12;
   public static final int GOD_TAB_BUTTON = 20;
   public static final int VOWS_BUTTON = 30;
   public static final int TAKE_VOW_BUTTON = 100;

   public static final int PROP_GOD = 0;
   public static final int PROP_LEVEL = 1;
   /** Properties 2..4 hold each god's completed level. */
   public static final int PROP_GOD_LEVELS = 2;
   public static final int PROP_VOW = 5;
   public static final int PROP_VOW_MODE = 6;
   public static final int PROP_VOW_CHANGE_SECONDS = 7;
   private static final int PROP_COUNT = 8;

   // Layout (shared with GodAltarScreen). The whole panel is 226 px tall so the hotbar stays on screen at normal GUI scales.
   public static final int OFFERING_X = 9;
   public static final int OFFERING_Y = 58;
   public static final int OFFERING_STEP_X = 22;
   public static final int OFFERING_STEP_Y = 26;
   public static final int INVENTORY_X = 80;
   public static final int INVENTORY_Y = 146;
   public static final int HOTBAR_Y = 204;
   public final Inventory offeringInventory;
   public final PropertyDelegate propertyDelegate;
   private final GodAltarBlockEntity blockEntity;
   private final ServerPlayerEntity serverPlayer;

   public GodAltarScreenHandler(int syncId, PlayerInventory playerInventory, Inventory offeringInventory, GodAltarBlockEntity blockEntity) {
      super(ModScreenHandlers.GOD_ALTAR_SCREEN_HANDLER, syncId);
      this.offeringInventory = offeringInventory;
      this.blockEntity = blockEntity;
      this.serverPlayer = playerInventory.player instanceof ServerPlayerEntity sp ? sp : null;
      this.propertyDelegate = new ArrayPropertyDelegate(PROP_COUNT);
      this.propertyDelegate.set(PROP_LEVEL, 1);
      if (playerInventory.player instanceof ServerPlayerEntity player) {
         GodPlayerData data = PlayerProgressionSync.get(player);
         God start = data.activeVow != null ? data.activeVow : God.HEPHAESTUS;
         this.refresh(player, data);
         this.selectGod(start, data);
      }

      this.addProperties(this.propertyDelegate);

      for (int i = 0; i < AltarLayout.SLOT_COUNT; i++) {
         final int index = i;
         this.addSlot(new Slot(offeringInventory, index, OFFERING_X + i % 6 * OFFERING_STEP_X, OFFERING_Y + i / 6 * OFFERING_STEP_Y) {
            private AltarLayout.SlotSpec spec() {
               return GodAltarScreenHandler.this.isVowMode() ? null : GodAltarScreenHandler.this.getOfferingSpec(index);
            }

            @Override
            public boolean isEnabled() {
               return this.spec() != null;
            }

            @Override
            public boolean canInsert(ItemStack stack) {
               AltarLayout.SlotSpec spec = this.spec();
               return spec != null && stack.isOf(spec.item());
            }

            @Override
            public int getMaxItemCount() {
               AltarLayout.SlotSpec spec = this.spec();
               return spec == null ? 0 : spec.count();
            }

            @Override
            public int getMaxItemCount(ItemStack stack) {
               return this.canInsert(stack) ? this.getMaxItemCount() : 0;
            }
         });
      }

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col + row * 9 + 9, INVENTORY_X + col * 18, INVENTORY_Y + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(playerInventory, col, INVENTORY_X + col * 18, HOTBAR_Y));
      }
   }

   // ---- synced state ---------------------------------------------------------------------------

   public God getSelectedGod() {
      return God.byOrdinal(this.propertyDelegate.get(PROP_GOD));
   }

   public int getSelectedLevel() {
      return this.propertyDelegate.get(PROP_LEVEL);
   }

   public int getGodLevel(God god) {
      return this.propertyDelegate.get(PROP_GOD_LEVELS + god.ordinal());
   }

   public int getCurrentLevel() {
      return this.getGodLevel(this.getSelectedGod());
   }

   /** The sworn god, or null. */
   public God getActiveVow() {
      int value = this.propertyDelegate.get(PROP_VOW);
      return value <= 0 ? null : God.byOrdinal(value - 1);
   }

   public boolean isVowMode() {
      return this.propertyDelegate.get(PROP_VOW_MODE) != 0;
   }

   public int getVowChangeSeconds() {
      return this.propertyDelegate.get(PROP_VOW_CHANGE_SECONDS);
   }

   public int getOfferingSlotCount() {
      return AltarLayout.specsFor(this.getSelectedGod(), this.getSelectedLevel()).size();
   }

   public AltarLayout.SlotSpec getOfferingSpec(int index) {
      List<AltarLayout.SlotSpec> specs = AltarLayout.specsFor(this.getSelectedGod(), this.getSelectedLevel());
      return index >= 0 && index < specs.size() ? specs.get(index) : null;
   }

   public boolean isOfferingSlotFull(int index) {
      AltarLayout.SlotSpec spec = this.getOfferingSpec(index);
      return spec != null && this.offeringInventory.getStack(index).getCount() >= spec.count();
   }

   private void refresh(ServerPlayerEntity player, GodPlayerData data) {
      for (God god : God.values()) {
         this.propertyDelegate.set(PROP_GOD_LEVELS + god.ordinal(), data.getLevel(god));
      }

      this.propertyDelegate.set(PROP_VOW, data.activeVow == null ? 0 : data.activeVow.ordinal() + 1);
      long remaining = data.activeVow == null ? 0L : Math.max(0L, data.vowChangeAllowedAt - player.getServerWorld().getTime());
      this.propertyDelegate.set(PROP_VOW_CHANGE_SECONDS, (int)Math.min(Short.MAX_VALUE, (remaining + 19L) / 20L));
   }

   private void selectGod(God god, GodPlayerData data) {
      this.propertyDelegate.set(PROP_GOD, god.ordinal());
      this.propertyDelegate.set(PROP_LEVEL, Math.min(GodProgression.MAX_LEVEL, data.getLevel(god) + 1));
   }

   @Override
   public void sendContentUpdates() {
      if (this.serverPlayer != null) {
         this.refresh(this.serverPlayer, PlayerProgressionSync.get(this.serverPlayer));
      }

      super.sendContentUpdates();
   }

   // ---- buttons --------------------------------------------------------------------------------

   @Override
   public boolean onButtonClick(PlayerEntity player, int id) {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
         return false;
      }

      GodPlayerData data = PlayerProgressionSync.get(serverPlayer);
      this.refresh(serverPlayer, data);

      if (id >= GOD_TAB_BUTTON && id < GOD_TAB_BUTTON + God.values().length) {
         this.returnOfferingItems(serverPlayer);
         this.selectGod(God.byOrdinal(id - GOD_TAB_BUTTON), data);
         this.propertyDelegate.set(PROP_VOW_MODE, 0);
         return true;
      }

      if (id == VOWS_BUTTON) {
         this.returnOfferingItems(serverPlayer);
         this.propertyDelegate.set(PROP_VOW_MODE, this.isVowMode() ? 0 : 1);
         return true;
      }

      if (id >= TAKE_VOW_BUTTON && id < TAKE_VOW_BUTTON + God.values().length) {
         God god = God.byOrdinal(id - TAKE_VOW_BUTTON);
         String error = VowSystem.takeVow(serverPlayer, god);
         if (error != null) {
            serverPlayer.sendMessage(Text.literal(error).formatted(Formatting.RED), true);
         }

         this.refresh(serverPlayer, data);
         if (this.getSelectedLevel() > data.getLevel(this.getSelectedGod()) + 1) {
            this.selectGod(this.getSelectedGod(), data);
         }

         return error == null;
      }

      if (id == PREVIOUS_BUTTON || id == NEXT_BUTTON) {
         int current = this.getSelectedLevel();
         int target = current + (id == PREVIOUS_BUTTON ? -1 : 1);
         int max = Math.min(GodProgression.MAX_LEVEL, data.getLevel(this.getSelectedGod()) + 1);
         if (target >= 1 && target <= max && target != current) {
            this.returnOfferingItems(serverPlayer);
            this.propertyDelegate.set(PROP_LEVEL, target);
         }

         return true;
      }

      if (id != CONFIRM_BUTTON || this.isVowMode()) {
         return false;
      }

      BlessingEntry entry = GodProgression.byLevel(this.getSelectedGod(), this.getSelectedLevel());
      if (entry == null) {
         return false;
      }

      List<ItemStack> offered = new ArrayList<>(this.getOfferingSlotCount());
      for (int i = 0; i < this.getOfferingSlotCount(); i++) {
         offered.add(this.offeringInventory.getStack(i));
      }

      String error = BlessingRewardSystem.attemptCompleteLevel(serverPlayer, data, entry, offered);
      if (error != null) {
         serverPlayer.sendMessage(Text.literal(error).formatted(Formatting.RED), true);
         return false;
      }

      BlessingRewardSystem.consumeOffering(entry, offered);
      this.offeringInventory.markDirty();
      this.refresh(serverPlayer, data);
      this.selectGod(entry.god, data);
      serverPlayer.sendMessage(Text.translatable("greekgods.altar.success", entry.displayName), true);
      return true;
   }

   private void returnOfferingItems(PlayerEntity player) {
      for (int i = 0; i < AltarLayout.SLOT_COUNT; i++) {
         ItemStack stack = this.offeringInventory.getStack(i);
         if (!stack.isEmpty()) {
            this.offeringInventory.setStack(i, ItemStack.EMPTY);
            if (!player.getInventory().insertStack(stack)) {
               player.dropItem(stack, false);
            }
         }
      }

      this.offeringInventory.markDirty();
   }

   @Override
   public ItemStack quickMove(PlayerEntity player, int slot) {
      if (slot < 0 || slot >= this.slots.size()) {
         return ItemStack.EMPTY;
      }

      Slot source = this.slots.get(slot);
      if (!source.hasStack()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = source.getStack();
      ItemStack original = stack.copy();
      if (slot < AltarLayout.SLOT_COUNT) {
         if (!this.insertItem(stack, AltarLayout.SLOT_COUNT, this.slots.size(), true)) {
            return ItemStack.EMPTY;
         }
      } else {
         boolean moved = false;
         for (int i = 0; i < AltarLayout.SLOT_COUNT && !stack.isEmpty(); i++) {
            Slot target = this.slots.get(i);
            if (target.isEnabled() && target.canInsert(stack) && this.insertItem(stack, i, i + 1, false)) {
               moved = true;
            }
         }

         if (!moved) {
            return ItemStack.EMPTY;
         }
      }

      if (stack.isEmpty()) {
         source.setStack(ItemStack.EMPTY);
      } else {
         source.markDirty();
      }

      return original;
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
