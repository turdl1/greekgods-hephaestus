package com.greekgods.mod;

import com.greekgods.mod.altar.GodAltarBlockEntity;
import com.greekgods.mod.fletching.FletchingTableBlock;
import com.greekgods.mod.forge.AlloyForgeBlockEntity;
import com.greekgods.mod.powers.HephaestusPowers;
import com.greekgods.mod.progression.HephaestusProgression;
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
      LOGGER.info("[GreekGods] Initializing Hephaestus prototype");
      ModSounds.init();
      ModItems.init();
      MonsterEssenceDrops.init();
      ModBlocks.init();
      ModWorldgen.init();
      ModItemGroups.init();
      FletchingTableBlock.init();
      BlastFurnaceGate.init();
      GreekGodsMod.ModBlockEntitiesInit.init();
      ModScreenHandlers.init();
      ModRecipeTypes.init();
      HephaestusProgression.init();
      HephaestusPowers.registerEventListeners();
      PlayerProgressionSync.registerServerEvents();
      LOGGER.info("[GreekGods] Hephaestus prototype ready.");
   }

   private static final class ModBlockEntitiesInit {
      static void init() {
         GodAltarBlockEntity.BLOCK_ENTITY_TYPE_HOLDER_CLASS_LOADED_MARKER();
         AlloyForgeBlockEntity.BLOCK_ENTITY_TYPE_HOLDER_CLASS_LOADED_MARKER();
      }
   }
}
