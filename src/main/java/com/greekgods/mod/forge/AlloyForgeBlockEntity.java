package com.greekgods.mod.forge;

import com.greekgods.mod.recipe.AlloyForgeRecipe;
import com.greekgods.mod.recipe.AlloyForgeRecipeInput;
import com.greekgods.mod.recipe.ModRecipeTypes;
import com.greekgods.mod.registry.ModBlocks;
import com.greekgods.mod.registry.ModTags;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.ServerRecipeManager;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class AlloyForgeBlockEntity extends BlockEntity implements SidedInventory, NamedScreenHandlerFactory {
   public static final int GRID_SIZE = 9;
   public static final int REFINING_AGENT_SLOT = 9;
   public static final int FUEL_SLOT = 10;
   public static final int OUTPUT_SLOT = 11;
   public static final int SLOT_COUNT = 12;
   private DefaultedList<ItemStack> inventory = DefaultedList.ofSize(12, ItemStack.EMPTY);
   public int processingTime;
   public int processingTimeTotal;
   public int fuelTimeRemaining;
   public int fuelTimeTotal;

   public AlloyForgeBlockEntity(BlockPos var1, BlockState var2) {
      super(ModBlocks.ALLOY_FORGE_BLOCK_ENTITY, var1, var2);
   }

   public static void BLOCK_ENTITY_TYPE_HOLDER_CLASS_LOADED_MARKER() {
   }

   public static void tick(World var0, BlockPos var1, BlockState var2, AlloyForgeBlockEntity var3) {
      if (!var0.isClient) {
         boolean var4 = var3.fuelTimeRemaining > 0;
         Optional var5 = var3.getCurrentRecipe(var0);
         if (var5.isPresent() && var3.canOutput((AlloyForgeRecipe)((RecipeEntry)var5.get()).value())) {
            if (var3.fuelTimeRemaining <= 0) {
               var3.tryConsumeFuel(var0);
            }

            if (var3.fuelTimeRemaining > 0) {
               var3.fuelTimeRemaining--;
               var3.processingTime++;
               var3.processingTimeTotal = ((AlloyForgeRecipe)((RecipeEntry)var5.get()).value()).processingTimeTicks();
               if (var3.processingTime >= var3.processingTimeTotal) {
                  var3.craft((AlloyForgeRecipe)((RecipeEntry)var5.get()).value());
                  var3.processingTime = 0;
               }

               var3.markDirty();
            } else {
               var3.processingTime = 0;
            }
         } else {
            var3.processingTime = 0;
         }

         if (var4 != var3.fuelTimeRemaining > 0) {
            var3.markDirty();
         }
      }
   }

   private Optional<RecipeEntry<AlloyForgeRecipe>> getCurrentRecipe(World var1) {
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < 9; var3++) {
         var2.add(this.inventory.get(var3));
      }

      AlloyForgeRecipeInput var4 = new AlloyForgeRecipeInput(var2, this.inventory.get(9));
      return ((ServerRecipeManager)var1.getRecipeManager()).getFirstMatch(ModRecipeTypes.ALLOY_FORGE, var4, var1);
   }

   private boolean canOutput(AlloyForgeRecipe var1) {
      ItemStack var2 = this.inventory.get(11);
      return var2.isEmpty() || ItemStack.areItemsAndComponentsEqual(var2, var1.output()) && var2.getCount() + var1.output().getCount() <= var2.getMaxCount();
   }

   private void tryConsumeFuel(World var1) {
      ItemStack var2 = this.inventory.get(10);
      int var3 = var1.getFuelRegistry().getFuelTicks(var2);
      if (var3 > 0) {
         this.fuelTimeRemaining = var3;
         this.fuelTimeTotal = var3;
         var2.decrement(1);
      }
   }

   private void craft(AlloyForgeRecipe var1) {
      int[] taken = var1.allocate(this.inventory.subList(0, 9));
      if (taken == null) {
         return;
      }

      for (int slot = 0; slot < 9; slot++) {
         if (taken[slot] > 0) {
            this.inventory.get(slot).decrement(taken[slot]);
         }
      }

      if (var1.usesRefiningAgent()) {
         this.inventory.get(9).decrement(var1.refiningAgentCount());
      }

      ItemStack var6 = this.inventory.get(11);
      if (var6.isEmpty()) {
         this.inventory.set(11, var1.output().copy());
      } else {
         var6.increment(var1.output().getCount());
      }
   }

   @Override
   public int size() {
      return 12;
   }

   @Override
   public boolean isEmpty() {
      return this.inventory.stream().allMatch(ItemStack::isEmpty);
   }

   @Override
   public ItemStack getStack(int slot) {
      return this.inventory.get(slot);
   }

   @Override
   public ItemStack removeStack(int slot, int amount) {
      return Inventories.splitStack(this.inventory, slot, amount);
   }

   @Override
   public ItemStack removeStack(int slot) {
      return Inventories.removeStack(this.inventory, slot);
   }

   @Override
   public void setStack(int slot, ItemStack stack) {
      this.inventory.set(slot, stack);
      this.markDirty();
   }

   @Override
   public boolean canPlayerUse(PlayerEntity player) {
      return true;
   }

   @Override
   public void clear() {
      for (int var1 = 0; var1 < this.inventory.size(); var1++) {
         this.inventory.set(var1, ItemStack.EMPTY);
      }

      this.markDirty();
   }

   @Override
   public boolean isValid(int slot, ItemStack stack) {
      if (slot != 10) {
         return slot == 9 ? stack.isIn(ModTags.REFINING_AGENTS) : slot != 11;
      } else {
         return this.getWorld() != null && this.getWorld().getFuelRegistry().isFuel(stack);
      }
   }

   @Override
   public int[] getAvailableSlots(Direction side) {
      int[] var2 = new int[12];
      int var3 = 0;

      while (var3 < 12) {
         var2[var3] = var3++;
      }

      return var2;
   }

   @Override
   public boolean canInsert(int slot, ItemStack stack, Direction dir) {
      return this.isValid(slot, stack);
   }

   @Override
   public boolean canExtract(int slot, ItemStack stack, Direction dir) {
      return slot == 11;
   }

   @Override
   public Text getDisplayName() {
      return Text.translatable("block.greekgods.alloy_forge");
   }

   @Override
   public ScreenHandler createMenu(int var1, PlayerInventory var2, PlayerEntity var3) {
      return new AlloyForgeScreenHandler(var1, var2, this, this.propertyDelegate());
   }

   private PropertyDelegate propertyDelegate() {
      return new PropertyDelegate() {
         @Override
         public int get(int index) {
            return switch (index) {
               case 0 -> AlloyForgeBlockEntity.this.processingTime;
               case 1 -> AlloyForgeBlockEntity.this.processingTimeTotal;
               case 2 -> AlloyForgeBlockEntity.this.fuelTimeRemaining;
               case 3 -> AlloyForgeBlockEntity.this.fuelTimeTotal;
               default -> 0;
            };
         }

         @Override
         public void set(int index, int value) {
            switch (index) {
               case 0:
                  AlloyForgeBlockEntity.this.processingTime = value;
                  break;
               case 1:
                  AlloyForgeBlockEntity.this.processingTimeTotal = value;
                  break;
               case 2:
                  AlloyForgeBlockEntity.this.fuelTimeRemaining = value;
                  break;
               case 3:
                  AlloyForgeBlockEntity.this.fuelTimeTotal = value;
            }
         }

         @Override
         public int size() {
            return 4;
         }
      };
   }

   @Override
   protected void readNbt(NbtCompound nbt, WrapperLookup registries) {
      super.readNbt(nbt, registries);
      this.inventory = DefaultedList.ofSize(12, ItemStack.EMPTY);
      Inventories.readNbt(nbt, this.inventory, registries);
      this.processingTime = nbt.getInt("processingTime");
      this.fuelTimeRemaining = nbt.getInt("fuelTimeRemaining");
      this.fuelTimeTotal = nbt.getInt("fuelTimeTotal");
   }

   @Override
   protected void writeNbt(NbtCompound nbt, WrapperLookup registries) {
      super.writeNbt(nbt, registries);
      Inventories.writeNbt(nbt, this.inventory, registries);
      nbt.putInt("processingTime", this.processingTime);
      nbt.putInt("fuelTimeRemaining", this.fuelTimeRemaining);
      nbt.putInt("fuelTimeTotal", this.fuelTimeTotal);
   }
}
