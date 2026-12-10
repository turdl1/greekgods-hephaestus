package com.greekgods.mod;

import com.greekgods.mod.altar.GodAltarBlockEntity;
import com.greekgods.mod.fletching.FletchingTableBlock;
import com.greekgods.mod.forge.AlloyForgeBlockEntity;
import com.greekgods.mod.powers.HephaestusPowers;
import com.greekgods.mod.altar.AltarLayout;
import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.demeter.ModFoods;
import com.greekgods.mod.network.ModNetworking;
import com.greekgods.mod.powers.ActivePowers;
import com.greekgods.mod.powers.AthenaPowers;
import com.greekgods.mod.powers.DemeterPowers;
import com.greekgods.mod.powers.EnchantmentEffects;
import com.greekgods.mod.progression.GodProgression;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.registry.ModTrades;
import com.greekgods.mod.recipe.ModRecipeTypes;
import com.greekgods.mod.registry.BlastFurnaceGate;
import com.greekgods.mod.registry.ModBlocks;
import com.greekgods.mod.registry.ModItemGroups;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.registry.ModScreenHandlers;
import com.greekgods.mod.registry.ModSounds;
import com.greekgods.mod.registry.ModWorldgen;
import com.greekgods.mod.registry.MonsterEssenceDrops;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GreekGodsMod implements ModInitializer {
   public static final String MOD_ID = "greekgods";
   public static final Logger LOGGER = LoggerFactory.getLogger("greekgods");

   public void onInitialize() {
      LOGGER.info("[GreekGods] Initializing Greek Gods 1.3");
      ModSounds.init();
      ModEffects.init();
      ModItems.init();
      com.greekgods.mod.registry.ModIdols.init();
      com.greekgods.mod.registry.ModEntities.init();
      com.greekgods.mod.brewing.Poisons.init();
      DemeterBlocks.init();
      ModFoods.init();
      MonsterEssenceDrops.init();
      ModBlocks.init();
      ModWorldgen.init();
      ModItemGroups.init();
      FletchingTableBlock.init();
      BlastFurnaceGate.init();
      GreekGodsMod.ModBlockEntitiesInit.init();
      ModScreenHandlers.init();
      ModRecipeTypes.init();
      GodProgression.init();
      AltarLayout.validate();
      ModNetworking.init();
      HephaestusPowers.registerEventListeners();
      AthenaPowers.register();
      DemeterPowers.register();
      ActivePowers.register();
      com.greekgods.mod.powers.GodPassives.register();
      com.greekgods.mod.powers.HermesPowers.register();
      com.greekgods.mod.powers.ZeusPowers.register();
      com.greekgods.mod.powers.DionysusPowers.register();
      com.greekgods.mod.powers.PoseidonPowers.register();
      com.greekgods.mod.powers.HadesPowers.register();
      com.greekgods.mod.powers.SetBonuses.register();
      com.greekgods.mod.powers.Seasons.register();
      EnchantmentEffects.register();
      com.greekgods.mod.util.DamageNumbers.register();
      ModTrades.init();
      PlayerProgressionSync.registerServerEvents();
      LOGGER.info("[GreekGods] Greek Gods 1.3 ready.");
   }

   private static final class ModBlockEntitiesInit {
      static void init() {
         GodAltarBlockEntity.BLOCK_ENTITY_TYPE_HOLDER_CLASS_LOADED_MARKER();
         AlloyForgeBlockEntity.BLOCK_ENTITY_TYPE_HOLDER_CLASS_LOADED_MARKER();
      }
   }
}
