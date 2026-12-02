package com.greekgods.mod.powers;

import com.greekgods.mod.enchant.AthenaEnchanting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.context.LootWorldContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Angler: each catch has a 10% chance per rank to chain into another catch. Luck of the Sea: 10% per rank for divine treasure. */
public final class FishingEffects {
   public static final RegistryKey<LootTable> DIVINE_TREASURE = RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("greekgods", "gameplay/divine_treasure"));
   private static final int MAX_CHAIN = 3;

   private FishingEffects() {
   }

   public static void onCatch(FishingBobberEntity bobber, ItemStack rod) {
      if (!(bobber.getWorld() instanceof ServerWorld world)) {
         return;
      }

      PlayerEntity player = bobber.getPlayerOwner();
      if (player == null) {
         return;
      }

      List<ItemStack> extra = new ArrayList<>();
      int angler = EnchantmentEffects.level(rod, AthenaEnchanting.ANGLER);
      int chained = 0;
      while (angler > 0 && chained < MAX_CHAIN && world.random.nextFloat() < 0.1F * angler) {
         extra.addAll(roll(world, bobber, rod, player, LootTables.FISHING_GAMEPLAY));
         chained++;
      }

      if (chained > 0) {
         player.sendMessage(Text.literal("Angler: " + (chained + 1) + " catches in one cast!").formatted(Formatting.AQUA), true);
      }

      int luck = EnchantmentEffects.level(rod, AthenaEnchanting.LUCK_OF_THE_SEA);
      if (luck > 0 && world.random.nextFloat() < 0.1F * luck) {
         List<ItemStack> treasure = roll(world, bobber, rod, player, DIVINE_TREASURE);
         if (!treasure.isEmpty()) {
            extra.addAll(treasure);
            player.sendMessage(Text.literal("Divine treasure from the deep!").formatted(Formatting.GOLD), true);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6F, 1.6F);
            world.spawnParticles(ParticleTypes.GLOW, bobber.getX(), bobber.getY(), bobber.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
         }
      }

      for (ItemStack stack : extra) {
         ItemEntity item = new ItemEntity(world, bobber.getX(), bobber.getY(), bobber.getZ(), stack);
         double dx = player.getX() - bobber.getX();
         double dy = player.getY() - bobber.getY();
         double dz = player.getZ() - bobber.getZ();
         item.setVelocity(dx * 0.1, dy * 0.1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08, dz * 0.1);
         world.spawnEntity(item);
         world.spawnEntity(new ExperienceOrbEntity(world, player.getX(), player.getY() + 0.5, player.getZ() + 0.5, world.random.nextInt(6) + 1));
      }
   }

   private static List<ItemStack> roll(ServerWorld world, FishingBobberEntity bobber, ItemStack rod, PlayerEntity player, RegistryKey<LootTable> table) {
      LootWorldContext context = new LootWorldContext.Builder(world)
         .add(LootContextParameters.ORIGIN, bobber.getPos())
         .add(LootContextParameters.TOOL, rod)
         .add(LootContextParameters.THIS_ENTITY, bobber)
         .luck(player.getLuck())
         .build(LootContextTypes.FISHING);
      return world.getServer().getReloadableRegistries().getLootTable(table).generateLoot(context);
   }
}
