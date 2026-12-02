package com.greekgods.mod.client;

import com.greekgods.mod.client.screen.AlloyForgeScreen;
import com.greekgods.mod.client.screen.FletchingTableScreen;
import com.greekgods.mod.client.screen.GodAltarScreen;
import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.equipment.IchorForging;
import com.greekgods.mod.god.God;
import com.greekgods.mod.mixin.client.HandledScreenAccessor;
import com.greekgods.mod.network.ModNetworking;
import com.greekgods.mod.powers.ActivePowers;
import com.greekgods.mod.powers.EnchantmentEffects;
import com.greekgods.mod.powers.ItemBreakage;
import com.greekgods.mod.registry.ModScreenHandlers;
import com.greekgods.mod.util.RecipeGates;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class GreekGodsModClient implements ClientModInitializer {
   public static final String VERSION_LABEL = "Greek Gods v1.1";
   private static KeyBinding vowPowerKey;
   private static KeyBinding frostKey;
   private static boolean jumpWasDown;
   private static boolean doubleJumpReady;

   @Override
   public void onInitializeClient() {
      HandledScreens.register(ModScreenHandlers.GOD_ALTAR_SCREEN_HANDLER, GodAltarScreen::new);
      HandledScreens.register(ModScreenHandlers.ALLOY_FORGE_SCREEN_HANDLER, AlloyForgeScreen::new);
      HandledScreens.register(ModScreenHandlers.FLETCHING_TABLE_SCREEN_HANDLER, FletchingTableScreen::new);
      BlockRenderLayerMap.INSTANCE.putBlocks(
         RenderLayer.getCutout(), DemeterBlocks.COTTON, DemeterBlocks.WILD_COTTON, DemeterBlocks.GOLDEN_APPLE_SAPLING, DemeterBlocks.GOLDEN_APPLE_LEAVES
      );

      ClientPlayNetworking.registerGlobalReceiver(ModNetworking.GodSyncPayload.ID, (payload, context) -> ClientGodData.apply(payload));
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientGodData.reset());

      vowPowerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.greekgods.vow_power", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.greekgods"));
      frostKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.greekgods.frost_wave", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.greekgods"));
      ClientTickEvents.END_CLIENT_TICK.register(GreekGodsModClient::tick);

      ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
         if (screen instanceof InventoryScreen inventory) {
            addPowerButtons(inventory);
         } else if (screen instanceof TitleScreen) {
            ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) ->
               context.drawTextWithShadow(client.textRenderer, VERSION_LABEL, 2, s.height - 20, 0xFFD27D)
            );
         }
      });

      ItemTooltipCallback.EVENT.register((stack, tooltipContext, type, lines) -> addTooltip(stack, lines));
   }

   // ---- abilities ------------------------------------------------------------------------------

   private static void useAbility(int ability) {
      ClientPlayNetworking.send(new ModNetworking.UseAbilityPayload(ability));
   }

   private static void tick(MinecraftClient client) {
      ClientGodData.tick();
      ClientPlayerEntity player = client.player;
      if (player == null) {
         return;
      }

      while (vowPowerKey.wasPressed()) {
         useAbility(ActivePowers.VOW_POWER);
      }

      while (frostKey.wasPressed()) {
         useAbility(ActivePowers.FROST_WAVE);
      }

      // Riptide boots: press jump again in mid-air (in rain) for a second jump.
      boolean jumpDown = client.options.jumpKey.isPressed();
      if (player.isOnGround() || player.isTouchingWater() || player.isClimbing()) {
         doubleJumpReady = true;
      } else if (jumpDown
         && !jumpWasDown
         && doubleJumpReady
         && !player.getAbilities().flying
         && !player.hasVehicle()
         && EnchantmentEffects.canDoubleJump(player)) {
         doubleJumpReady = false;
         player.setVelocity(player.getVelocity().x, EnchantmentEffects.doubleJumpVelocity(player), player.getVelocity().z);
         player.fallDistance = 0.0F;
         ClientPlayNetworking.send(new ModNetworking.DoubleJumpPayload());
      }

      jumpWasDown = jumpDown;
   }

   private static void addPowerButtons(InventoryScreen screen) {
      HandledScreenAccessor accessor = (HandledScreenAccessor)screen;
      ButtonWidget vow = ButtonWidget.builder(Text.literal("Vow Power"), b -> useAbility(ActivePowers.VOW_POWER)).dimensions(0, 0, 104, 16).build();
      ButtonWidget vowHelp = ButtonWidget.builder(Text.literal("?"), b -> {}).dimensions(0, 0, 16, 16).build();
      ButtonWidget frost = ButtonWidget.builder(Text.literal("Frost Wave"), b -> useAbility(ActivePowers.FROST_WAVE)).dimensions(0, 0, 36, 16).build();
      ButtonWidget frostHelp = ButtonWidget.builder(Text.literal("?"), b -> {}).dimensions(0, 0, 16, 16).build();
      frostHelp.setTooltip(Tooltip.of(Text.literal("Frost Wave (Demeter Level 6, key G, 45 s cooldown)\n" + ActivePowers.FROST_DESCRIPTION)));
      List<net.minecraft.client.gui.widget.ClickableWidget> buttons = Screens.getButtons(screen);
      buttons.add(vow);
      buttons.add(vowHelp);
      buttons.add(frost);
      buttons.add(frostHelp);

      Runnable update = () -> {
         int left = accessor.greekgods$getX();
         int top = accessor.greekgods$getY() - 18;
         vow.setPosition(left, top);
         vowHelp.setPosition(left + 105, top);
         frost.setPosition(left + 124, top);
         frostHelp.setPosition(left + 161, top);

         God god = ClientGodData.activeVow();
         int vowCooldown = ClientGodData.vowCooldownSeconds();
         if (god == null) {
            vow.setMessage(Text.literal("No Vow").formatted(Formatting.GRAY));
            vow.active = false;
            vowHelp.setTooltip(Tooltip.of(Text.literal(
               "Vow Power: reach Level 8 with a god, then swear their vow in the God Altar's Vows panel. Only one vow can be active. Key: V."
            )));
         } else {
            String name = ActivePowers.powerName(god);
            vow.setMessage(vowCooldown > 0 ? Text.literal(name + " " + vowCooldown + "s").formatted(Formatting.GRAY) : Text.literal(name).formatted(god.formatting));
            vow.active = vowCooldown <= 0;
            vowHelp.setTooltip(Tooltip.of(Text.literal(
               name + " (" + god.displayName + "'s Vow, key V, " + ActivePowers.vowCooldownTicks(god) / 20 + " s cooldown)\n" + ActivePowers.powerDescription(god)
            )));
         }

         boolean hasFrost = ClientGodData.hasFlag(ActivePowers.FROST_FLAG);
         int frostCooldown = ClientGodData.frostCooldownSeconds();
         frost.visible = hasFrost;
         frostHelp.visible = hasFrost;
         frost.active = frostCooldown <= 0;
         frost.setMessage(frostCooldown > 0 ? Text.literal(frostCooldown + "s").formatted(Formatting.GRAY) : Text.literal("Frost").formatted(Formatting.AQUA));
      };
      update.run();
      ScreenEvents.afterTick(screen).register(s -> update.run());
   }

   // ---- tooltips -------------------------------------------------------------------------------

   private static void addTooltip(ItemStack stack, List<Text> lines) {
      if (ItemBreakage.isBroken(stack)) {
         lines.add(Text.literal("Broken - repair it at an anvil to use it again").formatted(Formatting.RED));
      }

      if (IchorForging.isForged(stack)) {
         lines.add(Text.literal("Ichor-forged: double durability").withColor(IchorForging.NETHER_RED));
      }

      List<Text> details = new ArrayList<>();
      Identifier id = Registries.ITEM.getId(stack.getItem());
      String gate = RecipeGates.requirement(stack.getItem());
      if (gate != null) {
         details.add(Text.literal("Crafting requires " + gate).formatted(Formatting.GOLD));
      }

      String food = com.greekgods.mod.demeter.ModFoods.EFFECT_TEXT.get(stack.getItem());
      if (food == null) {
         food = com.greekgods.mod.demeter.ModFoods.VANILLA_EFFECT_TEXT.get(stack.getItem());
      }

      if (food != null) {
         details.add(Text.literal("When eaten: " + food).formatted(Formatting.BLUE));
      }

      if (id.getNamespace().equals("greekgods")) {
         String metalLine = metalTooltipKey(id.getPath());
         if (metalLine != null) {
            details.add(Text.translatable(metalLine).formatted(Formatting.GRAY));
         }

         if (id.getPath().equals("monster_book")) {
            details.add(Text.translatable("greekgods.book.open").formatted(Formatting.GRAY));
         }

         String key = "tooltip.greekgods." + id.getPath();
         if (net.minecraft.util.Language.getInstance().hasTranslation(key)) {
            details.add(Text.translatable(key).formatted(Formatting.GRAY));
         }
      }

      addEnchantmentDetails(stack.getOrDefault(DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT), details);
      addEnchantmentDetails(stack.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT), details);

      if (details.isEmpty()) {
         return;
      }

      if (Screen.hasShiftDown()) {
         lines.addAll(details);
      } else {
         lines.add(Text.literal("Hold Shift for details").formatted(Formatting.DARK_GRAY, Formatting.ITALIC));
      }
   }

   private static void addEnchantmentDetails(ItemEnchantmentsComponent enchantments, List<Text> details) {
      for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : enchantments.getEnchantmentEntries()) {
         AthenaEnchanting.Info info = AthenaEnchanting.info(entry.getKey());
         if (info != null) {
            details.add(Text.literal(info.name() + ": ").formatted(Formatting.AQUA).append(Text.literal(info.description()).formatted(Formatting.GRAY)));
         }
      }
   }

   private static String metalTooltipKey(String path) {
      String metal = null;
      for (String candidate : new String[]{"copper", "bronze", "steel", "silver", "electrum", "iron", "diamond", "netherite"}) {
         if (path.startsWith(candidate + "_")) {
            metal = candidate;
            break;
         }
      }

      if (path.startsWith("fine_silver_")) {
         metal = "silver";
      }

      if (metal == null) {
         return null;
      }

      String kind;
      if (path.endsWith("_arrow")) {
         kind = "arrow";
      } else if (path.endsWith("_sword") && metal.equals("copper")) {
         kind = "sword";
      } else if (path.contains("helmet") || path.contains("chestplate") || path.contains("leggings") || path.contains("boots")) {
         kind = "armor";
      } else if (path.contains("sword") || path.contains("pickaxe") || path.contains("axe") || path.contains("shovel") || path.contains("hoe")) {
         kind = "tool";
      } else {
         return null;
      }

      return "tooltip.greekgods." + metal + "." + kind;
   }
}
