package com.greekgods.mod.gametest;

import com.greekgods.mod.altar.AltarLayout;
import com.greekgods.mod.altar.GodAltarBlockEntity;
import com.greekgods.mod.client.ClientGodData;
import com.greekgods.mod.client.screen.GodAltarScreen;
import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.demeter.ModFoods;
import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.equipment.IchorForging;
import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.ActivePowers;
import com.greekgods.mod.powers.DemeterPowers;
import com.greekgods.mod.powers.SilverEffects;
import com.greekgods.mod.progression.BlessingEntry;
import com.greekgods.mod.progression.BlessingRewardSystem;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.progression.GodProgression;
import com.greekgods.mod.progression.VowSystem;
import com.greekgods.mod.recipe.IchorForgingRecipe;
import com.greekgods.mod.registry.ModBlocks;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.util.PlayerProgressionSync;
import com.greekgods.mod.util.RecipeGates;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TextColor;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.village.VillagerProfession;
import com.greekgods.mod.brewing.Poisons;
import com.greekgods.mod.client.screen.MonsterBookScreen;
import com.greekgods.mod.demeter.GoldenAppleLeavesBlock;
import com.greekgods.mod.items.ArrowLook;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.powers.Seasons;
import com.greekgods.mod.registry.ModEntities;

/**
 * Plays through the 1.1 feature list in a real client + integrated server and writes a pass/fail report.
 * Run with: ./gradlew runClientGameTest
 */
public class GreekGodsClientGameTest implements FabricClientGameTest {
   private final List<String> report = new ArrayList<>();
   private int failures;

   private void check(String name, boolean ok, Object detail) {
      String line = (ok ? "PASS  " : "FAIL  ") + name + (detail == null ? "" : "  [" + detail + "]");
      this.report.add(line);
      if (!ok) {
         this.failures++;
      }

      System.out.println("[GreekGodsTest] " + line);
   }

   private void check(String name, boolean ok) {
      this.check(name, ok, null);
   }

   private static ServerPlayerEntity player(MinecraftServer server) {
      return server.getPlayerManager().getPlayerList().getFirst();
   }

   @Override
   public void runTest(ClientGameTestContext ctx) {
      try {
         this.run(ctx);
      } catch (Throwable t) {
         this.check("test run finished without an exception", false, t);
         t.printStackTrace();
      } finally {
         this.writeReport();
      }

      if (this.failures > 0) {
         throw new AssertionError(this.failures + " Greek Gods checks failed; see greekgods-test-report.txt");
      }
   }

   private void writeReport() {
      try {
         Path file = FabricLoader.getInstance().getGameDir().resolve("greekgods-test-report.txt");
         List<String> lines = new ArrayList<>(this.report);
         lines.add("");
         lines.add((this.report.size() - this.failures) + " passed, " + this.failures + " failed");
         Files.write(file, lines);
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   private void run(ClientGameTestContext ctx) {
      // ---- version / title screen ---------------------------------------------------------------
      ctx.waitForScreen(TitleScreen.class);
      String version = FabricLoader.getInstance().getModContainer("greekgods").orElseThrow().getMetadata().getVersion().getFriendlyString();
      String modName = FabricLoader.getInstance().getModContainer("greekgods").orElseThrow().getMetadata().getName();
      this.check("mod list shows version 1.3.0", version.equals("1.3.0"), version);
      this.check("mod list name is Greek Gods", modName.equals("Greek Gods"), modName);
      java.util.List<String> unnamed = ctx.computeOnClient(client -> {
         java.util.List<String> missing = new java.util.ArrayList<>();
         for (net.minecraft.item.Item item : net.minecraft.registry.Registries.ITEM) {
            if (net.minecraft.registry.Registries.ITEM.getId(item).getNamespace().equals("greekgods")
               && !net.minecraft.client.resource.language.I18n.hasTranslation(item.getTranslationKey())) {
               missing.add(item.getTranslationKey());
            }
         }

         for (net.minecraft.block.Block block : net.minecraft.registry.Registries.BLOCK) {
            if (net.minecraft.registry.Registries.BLOCK.getId(block).getNamespace().equals("greekgods")
               && !net.minecraft.client.resource.language.I18n.hasTranslation(block.getTranslationKey())) {
               missing.add(block.getTranslationKey());
            }
         }

         return missing;
      });
      this.check("every item and block has a real name (no placeholder keys)", unnamed.isEmpty(), unnamed);
      ctx.takeScreenshot("greekgods_01_title_screen");

      TestWorldSave save;
      try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
         try {
            sp.getClientWorld().waitForChunksRender();
         } catch (AssertionError e) {
            // A hidden window sometimes never reports the chunks as drawn; the checks below do not need them.
            System.out.println("[GreekGodsTest] WARN  chunks did not finish rendering; continuing");
         }

         save = sp.getWorldSave();
         sp.getServer().runCommand("gamemode survival @a");
         sp.getServer().runCommand("gamerule doDaylightCycle false");
         sp.getServer().runCommand("time set day");
         sp.getServer().runCommand("weather clear");
         ctx.waitTicks(10);

         sp.getServer().runOnServer(this::dataChecks);
         sp.getServer().runOnServer(this::progressionChecks);
         ctx.waitTicks(5);
         this.clientSyncChecks(ctx, God.DEMETER);
         sp.getServer().runOnServer(this::itemChecks);
         sp.getServer().runOnServer(this::demeterChecks);
         sp.getServer().runOnServer(this::powerChecks);
         sp.getServer().runOnServer(this::v12Checks);
         sp.getServer().runOnServer(this::v13Checks);
         this.combatChecks(ctx, sp);
         this.guiChecks(ctx, sp);
         this.v12GuiChecks(ctx, sp);
         sp.getServer().runOnServer(server -> {
            GodPlayerData data = PlayerProgressionSync.get(player(server));
            this.check("before save: Demeter vow active", data.activeVow == God.DEMETER);
         });
      }

      // ---- save / reload --------------------------------------------------------------------------
      try (TestSingleplayerContext sp = save.open()) {
         try {
            sp.getClientWorld().waitForChunksRender();
         } catch (AssertionError e) {
            System.out.println("[GreekGodsTest] WARN  chunks did not finish rendering after reload; continuing");
         }

         ctx.waitTicks(10);
         sp.getServer().runOnServer(server -> {
            ServerPlayerEntity player = player(server);
            GodPlayerData data = PlayerProgressionSync.get(player);
            this.check("reload: Hephaestus level kept", data.getLevel(God.HEPHAESTUS) == 10, data.getLevel(God.HEPHAESTUS));
            this.check("reload: Athena reset to 7 kept", data.getLevel(God.ATHENA) == 7, data.getLevel(God.ATHENA));
            this.check("reload: Demeter level kept", data.getLevel(God.DEMETER) == 10, data.getLevel(God.DEMETER));
            this.check("reload: vow kept", data.activeVow == God.DEMETER, data.activeVow);
            this.check("reload: nectar count kept", data.nectarConsumed == 1, data.nectarConsumed);
            double expected = 20.0 + 2 * BlessingRewardSystem.VOW_HEARTS + 2.0;
            this.check("reload: max health includes vow + nectar hearts", Math.abs(player.getMaxHealth() - expected) < 0.01, player.getMaxHealth());
            this.check("reload: Ichor soil remembered", DemeterPowers.isIchorSoil(player.getServerWorld(), this.soilPos), this.soilPos);
         });
         this.clientSyncChecks(ctx, God.DEMETER);
      }
   }

   // =================================================================================================
   private void dataChecks(MinecraftServer server) {
      Registry<Enchantment> enchantments = server.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
      int present = 0;
      for (RegistryKey<Enchantment> key : AthenaEnchanting.ALL.keySet()) {
         if (enchantments.getOptional(key).isPresent()) {
            present++;
         }
      }

      this.check("all 25 Athena enchantments are registered", present == AthenaEnchanting.ALL.size() && present == 25, present);
      int inTable = 0;
      boolean removedOffered = false;
      for (RegistryEntry<Enchantment> entry : enchantments.iterateEntries(EnchantmentTags.IN_ENCHANTING_TABLE)) {
         inTable++;
         String path = entry.getKey().orElseThrow().getValue().getPath();
         if (AthenaEnchanting.REMOVED.contains(path)) {
            removedOffered = true;
         }
      }

      this.check("enchanting table pool has exactly the 25 enchantments", inTable == 25, inTable);
      this.check("removed enchantments are never offered", !removedOffered);

      for (String table : new String[]{"blocks/cotton_crop", "blocks/wild_cotton", "blocks/golden_apple_leaves", "blocks/golden_apple_sapling", "gameplay/divine_treasure"}) {
         LootTable loot = server.getReloadableRegistries().getLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("greekgods", table)));
         this.check("loot table greekgods:" + table + " loaded", loot != LootTable.EMPTY);
      }

      var recipes = server.getRecipeManager();
      for (String id : new String[]{"greekgods:ichor_forging", "greekgods:fabric", "greekgods:dough", "minecraft:bread", "greekgods:aegis", "greekgods:athena_spear",
         "greekgods:golden_apple_sapling", "greekgods:athena_divine_chestplate", "greekgods:demeter_divine_boots", "greekgods:divine_sickle",
         "greekgods:fine_silver_chestplate", "greekgods:pumpkin_stew", "greekgods:chocolate_cake", "greekgods:roasted_pumpkin"}) {
         boolean found = recipes.get(RegistryKey.of(RegistryKeys.RECIPE, Identifier.of(id))).isPresent();
         this.check("recipe " + id + " loaded", found);
      }

      this.check("bread is now smelted from dough", recipes.get(RegistryKey.of(RegistryKeys.RECIPE, Identifier.of("minecraft:bread")))
         .map(e -> e.value().getType() == RecipeType.SMELTING).orElse(false));
      for (God god : God.values()) {
         this.check(god.displayName + " has 10 altar levels that fit the altar", GodProgression.levels(god).size() == 10);
      }

      boolean honeyRequired = false;
      for (God god : God.values()) {
         for (BlessingEntry entry : GodProgression.levels(god)) {
            honeyRequired |= entry.offering.stream().anyMatch(r -> r.items().contains(ModItems.CRYSTALLIZED_HONEY));
         }
      }

      this.check("Crystallized Honey is not required by any level", !honeyRequired);
   }

   // =================================================================================================
   private String complete(ServerPlayerEntity player, God god, int level) {
      BlessingEntry entry = GodProgression.byLevel(god, level);
      List<ItemStack> offered = new ArrayList<>();
      for (AltarLayout.SlotSpec spec : AltarLayout.specsFor(god, level)) {
         ItemStack stack = new ItemStack(spec.item(), spec.count());
         if (!spec.requirement().matches(stack) && stack.isOf(Items.ENCHANTED_BOOK)) {
            stack.set(DataComponentTypes.STORED_ENCHANTMENTS, single(player.getServerWorld(), AthenaEnchanting.SMITE, 3));
         }

         offered.add(stack);
      }

      String result = BlessingRewardSystem.attemptCompleteLevel(player, PlayerProgressionSync.get(player), entry, offered, false);
      if (result == null) {
         BlessingRewardSystem.consumeOffering(entry, offered);
      }

      return result;
   }

   private int countItem(ServerPlayerEntity player, net.minecraft.item.Item item) {
      int count = 0;
      for (int i = 0; i < player.getInventory().size(); i++) {
         ItemStack stack = player.getInventory().getStack(i);
         if (stack.isOf(item)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private void progressionChecks(MinecraftServer server) {
      ServerPlayerEntity player = player(server);
      GodPlayerData data = PlayerProgressionSync.get(player);
      double baseHealth = player.getMaxHealth();

      this.check("an empty offering is refused", BlessingRewardSystem.attemptCompleteLevel(player, data, GodProgression.byLevel(God.HEPHAESTUS, 1), List.of(), false) != null);
      this.check("levels cannot be skipped", this.complete(player, God.ATHENA, 2) != null);

      // Hephaestus 1-8, vow, 9-10
      boolean ok = true;
      for (int level = 1; level <= 8; level++) {
         String error = this.complete(player, God.HEPHAESTUS, level);
         ok &= error == null;
         if (error != null) {
            this.check("Hephaestus level " + level, false, error);
         }
      }

      this.check("Hephaestus levels 1-8 complete", ok && data.getLevel(God.HEPHAESTUS) == 8, data.getLevel(God.HEPHAESTUS));
      this.check("Level 8 does not swear the vow by itself", data.activeVow == null);
      this.check("Level 9 needs the vow", this.complete(player, God.HEPHAESTUS, 9) != null);
      this.check("vow cannot be taken for a god below Level 8", VowSystem.takeVow(player, God.ATHENA) != null);
      String vow = VowSystem.takeVow(player, God.HEPHAESTUS);
      this.check("take Hephaestus's vow", vow == null, vow);
      this.check("vow gives +2 hearts", Math.abs(player.getMaxHealth() - baseHealth - 4.0) < 0.01, player.getMaxHealth());
      this.check("Hephaestus Level 9 (Divine Equipment)", this.complete(player, God.HEPHAESTUS, 9) == null);
      this.check("Level 9 gives Divine Shards", this.countItem(player, ModItems.DIVINE_SHARD_HEPHAESTUS) >= 9, this.countItem(player, ModItems.DIVINE_SHARD_HEPHAESTUS));
      this.check("Hephaestus Level 10 (Final Ascension)", this.complete(player, God.HEPHAESTUS, 10) == null);
      this.check("first Level 10 gives 1 Nectar", this.countItem(player, ModItems.NECTAR) == 1, this.countItem(player, ModItems.NECTAR));

      // Athena 1-8, switch vow (cooldown), 9-10
      ok = true;
      for (int level = 1; level <= 8; level++) {
         ok &= this.complete(player, God.ATHENA, level) == null;
      }

      this.check("Athena levels 1-8 complete", ok && data.getLevel(God.ATHENA) == 8);
      this.check("Athena Level 8 lifts the enchantment count cap", AthenaEnchanting.maxCount(data) > 50, AthenaEnchanting.maxCount(data));
      this.check("switch vow to Athena (no cooldown)", VowSystem.takeVow(player, God.ATHENA) == null);
      this.check("breaking Hephaestus's vow resets him to Level 7", data.getLevel(God.HEPHAESTUS) == 7, data.getLevel(God.HEPHAESTUS));
      this.check("broken vow removes Level 8-10 powers", !data.hasFlag("power:forgeheart") && !data.hasFlag("divine_shard_hephaestus:unlocked"));
      this.check("Levels 1-7 powers stay", data.hasFlag(IchorForging.UNLOCK_FLAG));
      this.check("still +2 vow hearts (one vow active)", Math.abs(player.getMaxHealth() - baseHealth - 4.0) < 0.01, player.getMaxHealth());
      this.check("Athena Level 9", this.complete(player, God.ATHENA, 9) == null);
      this.check("Athena Level 10", this.complete(player, God.ATHENA, 10) == null);
      this.check("Athena's first Level 10 gives a Nectar", this.countItem(player, ModItems.NECTAR) == 2, this.countItem(player, ModItems.NECTAR));

      // Switch back to Hephaestus: must redo 8-10, and no second Nectar
      data.vowChangeAllowedAt = 0L;
      this.check("cannot swear Hephaestus again until Level 8 is redone", VowSystem.takeVow(player, God.HEPHAESTUS) != null);
      this.check("redo Hephaestus Level 8", this.complete(player, God.HEPHAESTUS, 8) == null);
      this.check("switch back to Hephaestus", VowSystem.takeVow(player, God.HEPHAESTUS) == null);
      this.check("Athena reset to 7 after switching away", data.getLevel(God.ATHENA) == 7);
      this.complete(player, God.HEPHAESTUS, 9);
      this.check("redo Hephaestus Level 10", this.complete(player, God.HEPHAESTUS, 10) == null);
      this.check("redoing Level 10 gives another Nectar", this.countItem(player, ModItems.NECTAR) == 3, this.countItem(player, ModItems.NECTAR));

      // Drink a Nectar
      ItemStack nectar = new ItemStack(ModItems.NECTAR);
      nectar.finishUsing(player.getServerWorld(), player);
      this.check("Nectar adds a permanent heart", data.nectarConsumed == 1 && Math.abs(player.getMaxHealth() - baseHealth - 6.0) < 0.01, player.getMaxHealth());

      // Demeter 1-10 under her vow
      ok = true;
      for (int level = 1; level <= 8; level++) {
         String error = this.complete(player, God.DEMETER, level);
         if (error != null) {
            this.check("Demeter level " + level, false, error);
         }

         ok &= error == null;
      }

      data.vowChangeAllowedAt = 0L;
      this.check("switch vow to Demeter", VowSystem.takeVow(player, God.DEMETER) == null);
      this.check("Demeter Level 9", this.complete(player, God.DEMETER, 9) == null);
      this.check("Demeter Level 10", this.complete(player, God.DEMETER, 10) == null);
      this.check("Demeter levels complete", ok && data.getLevel(God.DEMETER) == 10);
      this.check("Hephaestus reset to 7 after switching to Demeter", data.getLevel(God.HEPHAESTUS) == 7);
      // Restore Hephaestus to 10 permanently for the remaining checks? He stays at 7 by design; keep Ichor Forging (Lv 7).
      data.setLevel(God.HEPHAESTUS, 10); // marker for the reload check (data-only; no flags)
      PlayerProgressionSync.markDirty(player);

      // NBT round trip
      GodPlayerData copy = GodPlayerData.readNbt(data.writeNbt());
      this.check("player data survives an NBT round trip", copy.getLevel(God.DEMETER) == 10 && copy.activeVow == God.DEMETER
         && copy.permanentFlags.equals(data.permanentFlags) && copy.nectarConsumed == data.nectarConsumed);
   }

   private void clientSyncChecks(ClientGameTestContext ctx, God expectedVow) {
      ctx.waitTicks(5);
      boolean synced = ctx.computeOnClient(client -> ClientGodData.activeVow() == expectedVow && ClientGodData.level(God.DEMETER) == 10
         && ClientGodData.hasFlag(Powers.FROST_WAVE.flag()));
      this.check("client received god data (vow, levels, flags)", synced);
   }

   // =================================================================================================
   private BlockPos soilPos = BlockPos.ORIGIN;

   private void itemChecks(MinecraftServer server) {
      ServerPlayerEntity player = player(server);
      ServerWorld world = player.getServerWorld();

      // Ichor forging
      ItemStack sword = new ItemStack(Items.IRON_SWORD);
      RegistryEntry<Enchantment> smite = world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(AthenaEnchanting.SMITE);
      sword.addEnchantment(smite, 3);
      SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.ICHOR_FORGING_TEMPLATE), sword, new ItemStack(ModItems.ICHOR));
      Optional<RecipeEntry<SmithingRecipe>> match = server.getRecipeManager().getFirstMatch(RecipeType.SMITHING, input, world);
      this.check("Ichor forging matches template + sword + Ichor", match.isPresent() && match.get().value() instanceof IchorForgingRecipe);
      if (match.isPresent()) {
         ItemStack forged = match.get().value().craft(input, world.getRegistryManager());
         this.check("Ichor forging doubles durability", forged.getMaxDamage() == Items.IRON_SWORD.getDefaultStack().getMaxDamage() * 2, forged.getMaxDamage());
         TextColor color = forged.getName().getStyle().getColor();
         this.check("Ichor-forged name is nether red", color != null && color.getRgb() == IchorForging.NETHER_RED, color);
         this.check("Ichor forging keeps enchantments", EnchantmentHelperLevel.of(forged, smite) == 3);
         SmithingRecipeInput again = new SmithingRecipeInput(new ItemStack(ModItems.ICHOR_FORGING_TEMPLATE), forged, new ItemStack(ModItems.ICHOR));
         this.check("an item can be Ichor-forged only once", server.getRecipeManager().getFirstMatch(RecipeType.SMITHING, again, world).isEmpty());
      }

      // Recipe gates (Fabric unlocked by Demeter 1; Aegis needs Athena 4 which was reset by the vow switch)
      this.check("Fabric recipe unlocked by Demeter Level 1", RecipeGates.allowed(player, new ItemStack(ModFoods.FABRIC)));
      this.check("Aegis recipe still unlocked (Athena Level 4 is below the vow reset)", RecipeGates.allowed(player, new ItemStack(ModItems.AEGIS)));

      // Anvil: no Too Expensive, only learned enchantments
      AnvilScreenHandler anvil = new AnvilScreenHandler(0, player.getInventory(), ScreenHandlerContext.create(world, player.getBlockPos()));
      ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
      book.set(DataComponentTypes.STORED_ENCHANTMENTS, single(world, AthenaEnchanting.CRITICAL_CHANCE, 3));
      ItemStack heavy = new ItemStack(ModItems.METAL_GEAR.get(com.greekgods.mod.equipment.MaterialSystem.Material.STEEL).get("sword"));
      heavy.set(DataComponentTypes.REPAIR_COST, 200);
      anvil.getSlot(0).setStack(heavy);
      anvil.getSlot(1).setStack(book);
      anvil.updateResult();
      ItemStack output = anvil.getSlot(2).getStack();
      this.check("anvil applies a learned enchantment despite a huge prior-work cost", !output.isEmpty(), output);
      this.check("anvil cost is capped (never Too Expensive)", anvil.getLevelCost() <= 30 && anvil.getLevelCost() > 0, anvil.getLevelCost());
      this.check("anvil output has no prior-work penalty", output.getOrDefault(DataComponentTypes.REPAIR_COST, 0) == 0);
      anvil.onClosed(player);

      // Silver vs undead
      SkeletonEntity skeleton = EntityType.SKELETON.create(world, SpawnReason.COMMAND);
      this.check("silver adds 40% vs undead", skeleton != null && Math.abs(SilverEffects.bonus(com.greekgods.mod.equipment.MaterialSystem.Material.SILVER, skeleton, 10.0F) - 4.0F) < 0.001);
      CowEntity cowTarget = EntityType.COW.create(world, SpawnReason.COMMAND);
      this.check("silver adds nothing vs living mobs", SilverEffects.bonus(com.greekgods.mod.equipment.MaterialSystem.Material.SILVER, cowTarget, 10.0F) == 0.0F);
   }

   private static ItemEnchantmentsComponent single(ServerWorld world, RegistryKey<Enchantment> key, int level) {
      ItemEnchantmentsComponent.Builder builder = new ItemEnchantmentsComponent.Builder(ItemEnchantmentsComponent.DEFAULT);
      builder.add(world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(key), level);
      return builder.build();
   }

   private static final class EnchantmentHelperLevel {
      static int of(ItemStack stack, RegistryEntry<Enchantment> enchantment) {
         return stack.getOrDefault(DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT).getLevel(enchantment);
      }
   }

   // =================================================================================================
   private void demeterChecks(MinecraftServer server) {
      ServerPlayerEntity player = player(server);
      ServerWorld world = player.getServerWorld();
      BlockPos base = player.getBlockPos().add(4, -1, 0);

      // 3x3 farmland with mature wheat around the centre, at a fixed height in the air above the player's feet level
      for (BlockPos pos : BlockPos.iterate(base.add(-2, 0, -2), base.add(2, 3, 2))) {
         world.setBlockState(pos, Blocks.AIR.getDefaultState());
      }

      for (BlockPos pos : BlockPos.iterate(base.add(-1, -1, -1), base.add(1, -1, 1))) {
         world.setBlockState(pos, Blocks.DIRT.getDefaultState());
      }

      for (BlockPos pos : BlockPos.iterate(base.add(-1, 0, -1), base.add(1, 0, 1))) {
         world.setBlockState(pos, Blocks.FARMLAND.getDefaultState());
         world.setBlockState(pos.up(), ((CropBlock)Blocks.WHEAT).withAge(7));
      }

      // Divine Sickle
      player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.DIVINE_SICKLE));
      BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(base.up()), Direction.UP, base.up(), false);
      UseBlockCallback.EVENT.invoker().interact(player, world, Hand.MAIN_HAND, hit);
      boolean replanted = true;
      for (BlockPos pos : BlockPos.iterate(base.add(-1, 1, -1), base.add(1, 1, 1))) {
         replanted &= world.getBlockState(pos).isOf(Blocks.WHEAT) && ((CropBlock)Blocks.WHEAT).getAge(world.getBlockState(pos)) == 0;
      }

      int drops = world.getEntitiesByClass(ItemEntity.class, new Box(base).expand(3), e -> e.getStack().isOf(Items.WHEAT)).size();
      this.check("Divine Sickle harvests and replants 3x3", replanted && drops >= 9, "wheat item entities " + drops);
      world.getEntitiesByClass(ItemEntity.class, new Box(base).expand(4), e -> true).forEach(net.minecraft.entity.Entity::discard);

      // Bountiful Fields: bone meal spreads to neighbours
      player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 8));
      UseBlockCallback.EVENT.invoker().interact(player, world, Hand.MAIN_HAND, hit);
      int grown = 0;
      for (BlockPos pos : BlockPos.iterate(base.add(-1, 1, -1), base.add(1, 1, 1))) {
         if (!pos.equals(base.up()) && ((CropBlock)Blocks.WHEAT).getAge(world.getBlockState(pos)) > 0) {
            grown++;
         }
      }

      this.check("Bountiful Fields: bone meal also grows the 8 neighbours", grown == 8, grown);

      // Ichor Agriculture
      player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.ICHOR, 2));
      BlockHitResult soilHit = new BlockHitResult(Vec3d.ofCenter(base), Direction.UP, base, false);
      UseBlockCallback.EVENT.invoker().interact(player, world, Hand.MAIN_HAND, soilHit);
      this.soilPos = base.toImmutable();
      this.check("crops stay planted when farmland becomes Ichor Farmland", world.getBlockState(base.up()).isOf(Blocks.WHEAT), world.getBlockState(base.up()));
      this.check("Ichor treats the 3x3 farmland and uses 1 Ichor", DemeterPowers.isIchorSoil(world, base) && DemeterPowers.isIchorSoil(world, base.add(1, 0, 1))
         && player.getMainHandStack().getCount() == 1, player.getMainHandStack().getCount());
      world.setBlockState(base.up(), DemeterBlocks.COTTON.getDefaultState().with(CropBlock.AGE, 7));
      List<ItemStack> tripled = DemeterPowers.modifyCropDrops(world.getBlockState(base.up()), world, base.up(), null, List.of(new ItemStack(ModFoods.COTTON, 2)));
      this.check("crops on Ichor soil drop 3x", tripled.size() == 1 && tripled.get(0).getCount() == 6, tripled);
      player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);

      // Husbandry twins (30%): 30 breedings should give clearly more than 30 calves
      BlockPos pen = player.getBlockPos().add(-6, 0, 0);
      int before = world.getEntitiesByClass(CowEntity.class, new Box(pen).expand(8), c -> c.isBaby()).size();
      CowEntity a = EntityType.COW.create(world, SpawnReason.COMMAND);
      CowEntity b = EntityType.COW.create(world, SpawnReason.COMMAND);
      a.refreshPositionAndAngles(pen, 0, 0);
      b.refreshPositionAndAngles(pen, 0, 0);
      a.setAiDisabled(true);
      b.setAiDisabled(true);
      world.spawnEntity(a);
      world.spawnEntity(b);
      for (int i = 0; i < 30; i++) {
         a.setBreedingAge(0);
         b.setBreedingAge(0);
         a.lovePlayer(player);
         b.lovePlayer(player);
         a.breed(world, b);
      }

      List<CowEntity> calves = world.getEntitiesByClass(CowEntity.class, new Box(pen).expand(8), c -> c.isBaby());
      this.check("Husbandry: some breedings produce twins", calves.size() - before > 30, (calves.size() - before) + " calves from 30 breedings");
      calves.forEach(net.minecraft.entity.Entity::discard);
      a.discard();
      b.discard();
   }

   // =================================================================================================
   private void powerChecks(MinecraftServer server) {
      ServerPlayerEntity player = player(server);
      GodPlayerData data = PlayerProgressionSync.get(player);
      long now = player.getServerWorld().getTime();
      ActivePowers.useVowPower(player);
      this.check("Vow Power (Frost Wave) starts a one-day cooldown", data.readyAt(Powers.FROST_WAVE.id()) >= now + Powers.DAY - 5, data.readyAt(Powers.FROST_WAVE.id()) - now);
      this.check("cooldowns are not shown as status effects", !player.hasStatusEffect(ModEffects.VOW_COOLDOWN) && !player.hasStatusEffect(ModEffects.FROST_COOLDOWN));
      long readyAt = data.readyAt(Powers.FROST_WAVE.id());
      ActivePowers.useVowPower(player);
      this.check("Vow Power can't be reused during cooldown", data.readyAt(Powers.FROST_WAVE.id()) == readyAt);
      player.clearStatusEffects();
      this.check("clearing effects doesn't clear the cooldown", data.onCooldown(Powers.FROST_WAVE.id(), player.getServerWorld().getTime()));
      this.check("Demeter Level 10 grants Cycle of Seasons", Powers.has(data, Powers.CYCLE_OF_SEASONS));
      ActivePowers.use(player, Powers.CYCLE_OF_SEASONS.id());
      this.check("Winter power brings Winter", Seasons.current(server) == Seasons.WINTER, Seasons.current(server));
      this.check("Winter lasts three minutes", Math.abs(Seasons.ticksLeft(server) - Seasons.LENGTH) < 20, Seasons.ticksLeft(server));
   }

   // =================================================================================================
   private void v13Checks(MinecraftServer server) {
      ServerPlayerEntity player = player(server);
      GodPlayerData data = PlayerProgressionSync.get(player);
      this.check("Crystallized Honey is not food", !new ItemStack(ModItems.CRYSTALLIZED_HONEY).contains(DataComponentTypes.FOOD));

      int drunk = data.nectarConsumed;
      data.nectarConsumed = BlessingRewardSystem.MAX_NECTAR;
      ItemStack bottle = new ItemStack(ModItems.NECTAR);
      bottle.finishUsing(player.getServerWorld(), player);
      this.check("Nectar stops at 18 extra hearts", data.nectarConsumed == 18 && bottle.getCount() == 1, data.nectarConsumed);
      data.nectarConsumed = drunk;
      BlessingRewardSystem.syncHealthModifiers(player, data);

      int arrows = this.countItem(player, Items.ARROW);
      String repeat = this.complete(player, God.ATHENA, 3);
      this.check("repeating Athena Level 3 gives 16 Arrows", repeat == null && this.countItem(player, Items.ARROW) - arrows == 16, repeat == null ? this.countItem(player, Items.ARROW) - arrows : repeat);

      var enchantments = server.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.ENCHANTMENT);
      int knockback = enchantments.getOrThrow(net.minecraft.enchantment.Enchantments.KNOCKBACK).value().getMaxLevel();
      int unbreaking = enchantments.getOrThrow(net.minecraft.enchantment.Enchantments.UNBREAKING).value().getMaxLevel();
      this.check("Wall Slam and Unbreaking stop at III", knockback == 3 && unbreaking == 3, knockback + "/" + unbreaking);
      StringBuilder overVanilla = new StringBuilder();
      for (var key : List.of(AthenaEnchanting.SWEEPING_EDGE, AthenaEnchanting.BULWARK, AthenaEnchanting.CRITICAL_CHANCE)) {
         if (enchantments.getOrThrow(key).value().getMaxLevel() != 3) {
            overVanilla.append(key.getValue()).append(' ');
         }
      }

      for (var key : List.of(AthenaEnchanting.PROJECTILE_PROTECTION, AthenaEnchanting.BLAST_PROTECTION, AthenaEnchanting.FIRE_PROTECTION)) {
         if (enchantments.getOrThrow(key).value().getMaxLevel() != 4) {
            overVanilla.append(key.getValue()).append(' ');
         }
      }

      this.check("no enchantment goes past its vanilla level (Sweeping, Bulwark, Critical Chance III; protections IV)", overVanilla.isEmpty(), overVanilla);

      net.minecraft.entity.passive.VillagerEntity master = EntityType.VILLAGER.create(player.getServerWorld(), SpawnReason.COMMAND);
      master.refreshPositionAndAngles(player.getX() + 3.0, player.getY(), player.getZ(), 0.0F, 0.0F);
      master.setVillagerData(master.getVillagerData().withProfession(net.minecraft.village.VillagerProfession.LIBRARIAN).withLevel(5));
      player.getServerWorld().spawnEntity(master);
      com.greekgods.mod.registry.ModTrades.ensureIdol(master);
      long idolTrades = master.getOffers().stream().filter(offer -> com.greekgods.mod.registry.ModIdols.isIdol(offer.getSellItem())).count();
      this.check("master villagers always sell one god idol", idolTrades == 1, idolTrades);
      master.discard();
   }

   private void v12Checks(MinecraftServer server) {
      ServerPlayerEntity player = player(server);
      ServerWorld world = player.getServerWorld();
      BlockPos base = player.getBlockPos().add(-4, -1, 4);
      for (BlockPos pos : BlockPos.iterate(base.add(-1, 0, -1), base.add(1, 3, 1))) {
         world.setBlockState(pos, Blocks.AIR.getDefaultState());
      }

      world.setBlockState(base.down(), Blocks.DIRT.getDefaultState());

      // Ichor Farmland: drops soil, trampling turns it into soil, a hoe turns soil back into farmland.
      BlockState farmland = DemeterBlocks.ICHOR_FARMLAND.getDefaultState();
      world.setBlockState(base, farmland);
      List<ItemStack> drops = Block.getDroppedStacks(farmland, world, base, null);
      this.check("breaking Ichor Farmland gives Ichor-Infused Soil", drops.size() == 1 && drops.get(0).isOf(DemeterBlocks.ICHOR_SOIL_ITEM), drops);
      world.setBlockState(base.up(), ((CropBlock)Blocks.WHEAT).withAge(2));
      this.check("crops can be planted on Ichor Farmland", Blocks.WHEAT.getDefaultState().canPlaceAt(world, base.up()));
      world.setBlockState(base.up(), Blocks.AIR.getDefaultState());
      farmland.getBlock().onLandedUpon(world, farmland, base, player, 10.0F);
      this.check("trampled Ichor Farmland becomes Ichor-Infused Soil", world.getBlockState(base).isOf(DemeterBlocks.ICHOR_SOIL), world.getBlockState(base));
      player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
      Items.IRON_HOE.useOnBlock(new net.minecraft.item.ItemUsageContext(player, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(base), Direction.UP, base, false)));
      this.check("a hoe tills Ichor-Infused Soil into Ichor Farmland", world.getBlockState(base).isOf(DemeterBlocks.ICHOR_FARMLAND), world.getBlockState(base));
      player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
      world.setBlockState(base.up(), ((CropBlock)Blocks.WHEAT).withAge(7));
      List<ItemStack> wheat = DemeterPowers.modifyCropDrops(world.getBlockState(base.up()), world, base.up(), null, List.of(new ItemStack(Items.WHEAT, 1)));
      this.check("Ichor Farmland gives a bigger harvest", wheat.stream().mapToInt(ItemStack::getCount).sum() >= 3, wheat);
      world.setBlockState(base.up(), Blocks.AIR.getDefaultState());
      world.setBlockState(base, Blocks.AIR.getDefaultState());

      // Golden Apple Leaves
      BlockState ripe = DemeterBlocks.GOLDEN_APPLE_LEAVES.getDefaultState().with(GoldenAppleLeavesBlock.AGE, GoldenAppleLeavesBlock.RIPE);
      List<ItemStack> leafDrops = Block.getDroppedStacks(ripe, world, base, null);
      this.check("a ripe Golden Apple leaf always drops a Golden Apple", leafDrops.stream().anyMatch(s -> s.isOf(Items.GOLDEN_APPLE)), leafDrops);
      int apples = 0;
      BlockState young = DemeterBlocks.GOLDEN_APPLE_LEAVES.getDefaultState();
      for (int i = 0; i < 2000; i++) {
         apples += Block.getDroppedStacks(young, world, base, null).stream().filter(s -> s.isOf(Items.GOLDEN_APPLE)).count();
      }

      this.check("unripe leaves sometimes drop a Golden Apple (about 2%)", apples > 10 && apples < 100, apples + " in 2000");
      world.setBlockState(base.up(2), young, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
      world.getBlockState(base.up(2)).randomTick(world, base.up(2), world.random);
      this.check("Golden Apple Leaves away from logs decay", world.getBlockState(base.up(2)).isAir(), world.getBlockState(base.up(2)));
      world.setBlockState(base.up(), Blocks.OAK_LOG.getDefaultState());
      world.setBlockState(base.up(2), young, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
      world.getBlockState(base.up(2)).randomTick(world, base.up(2), world.random);
      this.check("Golden Apple Leaves next to a log stay", world.getBlockState(base.up(2)).isOf(DemeterBlocks.GOLDEN_APPLE_LEAVES));
      world.setBlockState(base.up(), Blocks.AIR.getDefaultState());
      world.setBlockState(base.up(2), Blocks.AIR.getDefaultState());

      // Spears fly as their own entities; tridents stay tridents.
      TridentEntity spear = new TridentEntity(world, player, new ItemStack(ModItems.ATHENA_SPEAR));
      this.check("a thrown Spear of Athena is its own entity (no trident advancement)", spear.getType() == ModEntities.ATHENA_SPEAR, spear.getType());
      TridentEntity bident = new TridentEntity(world, player, new ItemStack(ModItems.BIDENT));
      this.check("a thrown Bident is its own entity", bident.getType() == ModEntities.BIDENT, bident.getType());
      TridentEntity trident = new TridentEntity(world, player, new ItemStack(Items.TRIDENT));
      this.check("a thrown Trident is still a trident", trident.getType() == EntityType.TRIDENT, trident.getType());

      // Metal arrows tell the client which arrow they are.
      net.minecraft.item.Item bronzeArrow = net.minecraft.registry.Registries.ITEM.get(Identifier.of("greekgods", "bronze_arrow"));
      ArrowEntity arrow = new ArrowEntity(world, player, new ItemStack(bronzeArrow), new ItemStack(Items.BOW));
      this.check("metal arrows sync their look", ((ArrowLook)arrow).greekgods$arrowItem() == net.minecraft.registry.Registries.ITEM.getRawId(bronzeArrow));
      ArrowEntity plain = new ArrowEntity(world, player, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
      this.check("plain arrows keep the vanilla look", ((ArrowLook)plain).greekgods$arrowItem() == -1);

      // Recipes and recipe-book unlocks
      var recipes = server.getRecipeManager();
      for (String id : new String[]{"greekgods:ichor_forging_template", "greekgods:hermes_divine_helmet", "greekgods:helm_of_darkness", "greekgods:bident",
         "greekgods:divine_trident", "greekgods:poseidon_divine_boots"}) {
         this.check("recipe " + id + " loaded", recipes.get(RegistryKey.of(RegistryKeys.RECIPE, Identifier.of(id))).isPresent());
      }

      int unlocks = 0;
      for (var entry : server.getAdvancementLoader().getAdvancements()) {
         if (entry.id().getNamespace().equals("greekgods") && entry.id().getPath().startsWith("recipes/")) {
            unlocks++;
         }
      }

      this.check("every mod recipe has a recipe-book unlock", unlocks >= 160, unlocks);

      // Enchanting caps
      this.check("rank cap follows the Athena level", AthenaEnchanting.rankCap(0) == 1 && AthenaEnchanting.rankCap(3) == 3);
      this.check("enchantment count cap starts at 2 and rises", AthenaEnchanting.countCap(0) == 2 && AthenaEnchanting.countCap(4) == 4 && AthenaEnchanting.countCap(7) > 50);

      // Brewing: Styx Water and poisons
      var brewing = world.getBrewingRecipeRegistry();
      ItemStack water = net.minecraft.component.type.PotionContentsComponent.createStack(Items.POTION, net.minecraft.potion.Potions.WATER);
      ItemStack styx = brewing.craft(new ItemStack(ModItems.MONSTER_ESSENCE), water);
      this.check("Monster Essence brews Water into Styx Water", isPotion(styx, Poisons.STYX_WATER), styx);
      ItemStack venom = brewing.craft(new ItemStack(Items.SPIDER_EYE), styx);
      this.check("Styx Water + Spider Eye brews Venom", isPotion(venom, Poisons.VENOM), venom);
      ItemStack splash = brewing.craft(new ItemStack(Items.GUNPOWDER), venom);
      this.check("Gunpowder makes a splash poison", splash.isOf(Items.SPLASH_POTION) && isPotion(splash, Poisons.VENOM), splash);

      // Market and idols
      this.check("cobblestone has a market value", com.greekgods.mod.market.Market.value(new ItemStack(Items.COBBLESTONE)) != null);
      this.check("there is an Idol for every god", com.greekgods.mod.registry.ModIdols.ITEMS.size() == God.values().length);
   }

   private static boolean isPotion(ItemStack stack, RegistryEntry<net.minecraft.potion.Potion> potion) {
      var contents = stack.get(DataComponentTypes.POTION_CONTENTS);
      return contents != null && contents.potion().isPresent() && contents.potion().get().equals(potion);
   }

   // =================================================================================================
   private void combatChecks(ClientGameTestContext ctx, TestSingleplayerContext sp) {
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity player = player(server);
         player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.METAL_GEAR.get(com.greekgods.mod.equipment.MaterialSystem.Material.SILVER).get("sword")));
         SkeletonEntity skeleton = EntityType.SKELETON.create(player.getServerWorld(), SpawnReason.COMMAND);
         skeleton.refreshPositionAndAngles(player.getBlockPos().add(0, 0, 2), 0, 0);
         skeleton.setAiDisabled(true);
         skeleton.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
         skeleton.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.FIRE_RESISTANCE, 2000)); // no daylight-burn invulnerability frames
         player.getServerWorld().spawnEntity(skeleton);
         this.skeletonId = skeleton.getUuid();
         CowEntity cow = EntityType.COW.create(player.getServerWorld(), SpawnReason.COMMAND);
         cow.refreshPositionAndAngles(player.getBlockPos().add(2, 0, 0), 0, 0);
         cow.setAiDisabled(true);
         player.getServerWorld().spawnEntity(cow);
         this.cowId = cow.getUuid();
      });
      ctx.waitTicks(40); // full attack cooldown
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity player = player(server);
         CowEntity cow = (CowEntity)player.getServerWorld().getEntity(this.cowId);
         float before = cow.getHealth();
         player.attack(cow);
         this.controlDamage = before - cow.getHealth();
         cow.discard();
      });
      ctx.waitTicks(40);
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity player = player(server);
         SkeletonEntity skeleton = (SkeletonEntity)player.getServerWorld().getEntity(this.skeletonId);
         float base = this.controlDamage; // same sword, same swing, on a non-undead cow
         skeleton.extinguish();
         skeleton.timeUntilRegen = 0;
         float before = skeleton.getHealth();
         player.attack(skeleton);
         float dealt = before - skeleton.getHealth();
         this.check("silver sword really deals +40% to undead", Math.abs(dealt - base * 1.4F) < 0.6F, "dealt " + dealt + ", base " + base);
         skeleton.discard();
         player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
      });
   }

   private java.util.UUID skeletonId;
   private java.util.UUID cowId;
   private float controlDamage;

   // =================================================================================================
   private void guiChecks(ClientGameTestContext ctx, TestSingleplayerContext sp) {
      // Inventory with the Vow Power and Frost buttons
      ctx.setScreen(() -> new InventoryScreen(MinecraftClient.getInstance().player));
      ctx.waitTicks(5);
      boolean buttons = ctx.computeOnClient(client -> client.currentScreen != null
         && client.currentScreen.children().stream().anyMatch(c -> c instanceof ButtonWidget b && b.getMessage().getString().startsWith("Fro")));
      this.check("inventory shows the Vow Power button (cooling down shows seconds)", buttons);
      ctx.takeScreenshot("greekgods_02_inventory_power_buttons");
      ctx.setScreen(() -> null);

      // Altar GUI
      BlockPos altarPos = sp.getServer().computeOnServer(server -> {
         ServerPlayerEntity player = player(server);
         BlockPos pos = player.getBlockPos().add(0, 0, 3);
         player.getServerWorld().setBlockState(pos, ModBlocks.GOD_ALTAR.getDefaultState());
         player.openHandledScreen((GodAltarBlockEntity)player.getServerWorld().getBlockEntity(pos));
         return pos;
      });
      ctx.waitForScreen(GodAltarScreen.class);
      ctx.waitTicks(5);
      ctx.takeScreenshot("greekgods_03_altar_demeter");
      this.clickAltar(ctx, com.greekgods.mod.altar.GodAltarScreenHandler.GOD_TAB_BUTTON + God.ATHENA.ordinal());
      ctx.takeScreenshot("greekgods_04_altar_athena_tab");
      boolean athena = ctx.computeOnClient(c -> c.currentScreen instanceof GodAltarScreen s && s.getScreenHandler().getSelectedGod() == God.ATHENA
         && s.getScreenHandler().getSelectedLevel() == 8);
      this.check("altar tab switches to Athena at her next level (8)", athena);
      this.pressWidget(ctx, "Power ?");
      ctx.takeScreenshot("greekgods_05_altar_power_description");
      ctx.runOnClient(c -> c.currentScreen.mouseClicked(1, 1, 0));
      this.clickAltar(ctx, com.greekgods.mod.altar.GodAltarScreenHandler.VOWS_BUTTON);
      ctx.takeScreenshot("greekgods_06_altar_vows_panel");
      boolean vowPanel = ctx.computeOnClient(c -> c.currentScreen instanceof GodAltarScreen s && s.getScreenHandler().isVowMode()
         && s.getScreenHandler().getActiveVow() == God.DEMETER);
      this.check("Vows panel opens and shows the Demeter vow", vowPanel);
      ctx.runOnClient(c -> c.player.closeHandledScreen());
      ctx.waitTicks(2);
      sp.getServer().runOnServer(server -> player(server).getServerWorld().setBlockState(altarPos, Blocks.AIR.getDefaultState()));
   }

   // =================================================================================================
   private void v12GuiChecks(ClientGameTestContext ctx, TestSingleplayerContext sp) {
      // Monster Book tabs
      ctx.setScreen(MonsterBookScreen::new);
      ctx.waitTicks(3);
      ctx.takeScreenshot("greekgods_07_monster_book");
      this.pressWidget(ctx, "Brewing");
      boolean onBrewing = ctx.computeOnClient(c -> c.currentScreen != null && c.currentScreen.children().stream()
         .anyMatch(w -> w instanceof ButtonWidget b && b.getMessage().getString().equals("Brewing") && !b.active));
      this.check("Monster Book tab opens its chapter", onBrewing);
      ctx.takeScreenshot("greekgods_08_monster_book_brewing");
      ctx.setScreen(() -> null);

      // Brewing stand byproduct slot
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity player = player(server);
         BlockPos pos = player.getBlockPos().add(2, 0, 2);
         player.getServerWorld().setBlockState(pos, Blocks.BREWING_STAND.getDefaultState());
         player.openHandledScreen((net.minecraft.block.entity.BrewingStandBlockEntity)player.getServerWorld().getBlockEntity(pos));
         this.brewingPos = pos;
      });
      ctx.waitForScreen(BrewingStandScreen.class);
      ctx.waitTicks(3);
      int brewingSlots = ctx.computeOnClient(c -> c.player.currentScreenHandler.slots.size());
      this.check("brewing stand has a byproduct slot", brewingSlots == 42, brewingSlots);
      ctx.takeScreenshot("greekgods_09_brewing_stand");
      ctx.runOnClient(c -> c.player.closeHandledScreen());
      ctx.waitTicks(2);
      sp.getServer().runOnServer(server -> player(server).getServerWorld().setBlockState(this.brewingPos, Blocks.AIR.getDefaultState()));

      // Villager market
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity player = player(server);
         VillagerEntity villager = EntityType.VILLAGER.create(player.getServerWorld(), SpawnReason.COMMAND);
         villager.refreshPositionAndAngles(player.getBlockPos().add(0, 0, -2), 0, 0);
         villager.setAiDisabled(true);
         villager.setVillagerData(villager.getVillagerData().withProfession(VillagerProfession.MASON).withLevel(2));
         player.getServerWorld().spawnEntity(villager);
         player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.COBBLESTONE, 64));
         this.villagerId = villager.getUuid();
         villager.interactMob(player, Hand.OFF_HAND);
      });
      ctx.waitForScreen(MerchantScreen.class);
      ctx.waitTicks(5);
      int merchantSlots = ctx.computeOnClient(c -> c.player.currentScreenHandler.slots.size());
      this.check("trade screen has the market slots", merchantSlots == 41, merchantSlots);
      ctx.takeScreenshot("greekgods_10_villager_market");
      ctx.runOnClient(c -> c.player.closeHandledScreen());
      ctx.waitTicks(2);
      sp.getServer().runOnServer(server -> {
         var villager = player(server).getServerWorld().getEntity(this.villagerId);
         if (villager != null) {
            villager.discard();
         }

         player(server).setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
      });

      // Spear and Aegis models: first person, a spear in flight, and third person
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity player = player(server);
         player.networkHandler.requestTeleport(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);
         player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.ATHENA_SPEAR));
         player.setStackInHand(Hand.OFF_HAND, new ItemStack(ModItems.AEGIS));
         ServerWorld world = player.getServerWorld();
         TridentEntity flying = new TridentEntity(world, player, new ItemStack(ModItems.DIVINE_SPEAR));
         flying.setPosition(player.getX(), player.getEyeY() - 0.2, player.getZ() + 3.0);
         flying.setNoGravity(true);
         flying.setVelocity(0.001, 0.0, 0.0);
         world.spawnEntity(flying);
         this.spearId = flying.getUuid();
      });
      ctx.waitTicks(10);
      ctx.runOnClient(c -> {
         c.inGameHud.getChatHud().clear(false);
         c.getToastManager().clear();
      });
      ctx.waitTicks(2);
      ctx.takeScreenshot("greekgods_11_spear_aegis_first_person");
      sp.getServer().runOnServer(server -> {
         var spear = player(server).getServerWorld().getEntity(this.spearId);
         if (spear != null) {
            spear.discard();
         }
      });
      ctx.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT));
      ctx.waitTicks(5);
      ctx.takeScreenshot("greekgods_12_spear_aegis_third_person");
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity p = player(server);
         p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), 90.0F, 0.0F);
      });
      ctx.waitTicks(5);
      ctx.takeScreenshot("greekgods_12b_spear_turned_view");
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity p = player(server);
         p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), 0.0F, 0.0F);
      });
      ctx.waitTicks(3);
      // Charging a throw: the flat spear sprite, raised to throw.
      ctx.getInput().holdKey(o -> o.useKey);
      ctx.waitTicks(15);
      ctx.takeScreenshot("greekgods_12c_spear_charging_third_person");
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity p = player(server);
         p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), 90.0F, 0.0F);
      });
      ctx.waitTicks(4);
      ctx.takeScreenshot("greekgods_12d_spear_charging_side");
      ctx.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON));
      ctx.waitTicks(3);
      ctx.takeScreenshot("greekgods_12e_spear_charging_first_person");
      // Swapping the spear out cancels the throw; a divine sword shows the handheld pose.
      sp.getServer().runOnServer(server -> player(server).setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.HEPHAESTUS_DIVINE_SWORD)));
      ctx.waitTicks(2);
      ctx.getInput().releaseKey(o -> o.useKey);
      ctx.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT));
      ctx.waitTicks(4);
      ctx.takeScreenshot("greekgods_12f_sword_third_person");
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity p = player(server);
         p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), 0.0F, 0.0F);
      });
      ctx.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON));
      ctx.waitTicks(10);
      ctx.takeScreenshot("greekgods_12g_sword_first_person");
      sp.getServer().runOnServer(server -> player(server).setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.DIVINE_SPEAR)));
      ctx.waitTicks(20);
      ctx.takeScreenshot("greekgods_12h_divine_spear_first_person");
      ctx.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT));
      ctx.waitTicks(3);
      // An empty main hand lets the use key raise the Aegis.
      sp.getServer().runOnServer(server -> player(server).setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY));
      ctx.waitTicks(3);
      ctx.getInput().holdKey(o -> o.useKey);
      ctx.waitTicks(10);
      ctx.takeScreenshot("greekgods_13_aegis_blocking_third_person");
      ctx.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON));
      ctx.waitTicks(3);
      ctx.takeScreenshot("greekgods_14_aegis_blocking_first_person");
      ctx.getInput().releaseKey(o -> o.useKey);
      ctx.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON));
      sp.getServer().runOnServer(server -> {
         ServerPlayerEntity player = player(server);
         var spear = player.getServerWorld().getEntity(this.spearId);
         if (spear != null) {
            spear.discard();
         }

         player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
         player.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
      });
   }

   private BlockPos brewingPos = BlockPos.ORIGIN;
   private java.util.UUID villagerId;
   private java.util.UUID spearId;

   private void clickAltar(ClientGameTestContext ctx, int id) {
      ctx.runOnClient(c -> c.interactionManager.clickButton(c.player.currentScreenHandler.syncId, id));
      ctx.waitTicks(5);
   }

   private void pressWidget(ClientGameTestContext ctx, String label) {
      ctx.runOnClient(c -> {
         for (var child : c.currentScreen.children()) {
            if (child instanceof ClickableWidget w && w.getMessage().getString().equals(label) && w instanceof ButtonWidget b) {
               b.onPress();
               return;
            }
         }
      });
      ctx.waitTicks(2);
   }
}
