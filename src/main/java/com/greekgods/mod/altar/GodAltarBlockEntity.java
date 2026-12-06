package com.greekgods.mod.altar;

import com.greekgods.mod.registry.ModBlocks;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

/**
 * The altar keeps what has been offered: every god level has its own set of offering slots, saved with the block
 * and dropped when the altar is broken.
 */
public class GodAltarBlockEntity extends BlockEntity implements NamedScreenHandlerFactory {
   public static final int OFFERING_SLOT_COUNT = AltarLayout.SLOT_COUNT;
   private final Map<String, DefaultedList<ItemStack>> stored = new HashMap<>();

   public GodAltarBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlocks.GOD_ALTAR_BLOCK_ENTITY, pos, state);
   }

   public static void BLOCK_ENTITY_TYPE_HOLDER_CLASS_LOADED_MARKER() {
   }

   public DefaultedList<ItemStack> stacks(String key) {
      return this.stored.computeIfAbsent(key, k -> DefaultedList.ofSize(OFFERING_SLOT_COUNT, ItemStack.EMPTY));
   }

   public Iterable<DefaultedList<ItemStack>> allStacks() {
      return this.stored.values();
   }

   /** An inventory showing whichever god level {@code key} currently names. */
   public Inventory view(Supplier<String> key) {
      return new Inventory() {
         private DefaultedList<ItemStack> list() {
            return GodAltarBlockEntity.this.stacks(key.get());
         }

         @Override
         public int size() {
            return OFFERING_SLOT_COUNT;
         }

         @Override
         public boolean isEmpty() {
            return this.list().stream().allMatch(ItemStack::isEmpty);
         }

         @Override
         public ItemStack getStack(int slot) {
            return this.list().get(slot);
         }

         @Override
         public ItemStack removeStack(int slot, int amount) {
            ItemStack result = Inventories.splitStack(this.list(), slot, amount);
            if (!result.isEmpty()) {
               this.markDirty();
            }

            return result;
         }

         @Override
         public ItemStack removeStack(int slot) {
            return Inventories.removeStack(this.list(), slot);
         }

         @Override
         public void setStack(int slot, ItemStack stack) {
            this.list().set(slot, stack);
            this.markDirty();
         }

         @Override
         public void markDirty() {
            GodAltarBlockEntity.this.markDirty();
         }

         @Override
         public boolean canPlayerUse(PlayerEntity player) {
            return true;
         }

         @Override
         public void clear() {
            this.list().clear();
         }
      };
   }

   @Override
   protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
      super.writeNbt(nbt, registries);
      NbtCompound offerings = new NbtCompound();
      this.stored.forEach((key, list) -> {
         if (list.stream().anyMatch(stack -> !stack.isEmpty())) {
            offerings.put(key, Inventories.writeNbt(new NbtCompound(), list, registries));
         }
      });
      nbt.put("offerings", offerings);
   }

   @Override
   protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
      super.readNbt(nbt, registries);
      this.stored.clear();
      NbtCompound offerings = nbt.getCompound("offerings");
      for (String key : offerings.getKeys()) {
         Inventories.readNbt(offerings.getCompound(key), this.stacks(key), registries);
      }
   }

   @Override
   public Text getDisplayName() {
      return Text.translatable("block.greekgods.god_altar");
   }

   @Override
   public ScreenHandler createMenu(int syncId, PlayerInventory inventory, PlayerEntity player) {
      return new GodAltarScreenHandler(syncId, inventory, null, this);
   }
}
