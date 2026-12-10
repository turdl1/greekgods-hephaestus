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
import com.greekgods.mod.client.ui.PowerButton;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.powers.Seasons;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.item.Items;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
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
   public static final String VERSION_LABEL = "Greek Gods v" + net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("greekgods")
      .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("1.4.0");
   private static final int TOOLTIP_WIDTH = 220;
   private static KeyBinding vowPowerKey;
   private static KeyBinding boundPowerKey;
   private static final Map<String, KeyBinding> POWER_KEYS = new LinkedHashMap<>();

   @Override
   public void onInitializeClient() {
      com.greekgods.mod.registry.ModEntities.SPEARS.forEach(
         (item, type) -> net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
            type, context -> new com.greekgods.mod.client.render.SpearEntityRenderer(context, item)
         )
      );
      net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
         com.greekgods.mod.registry.ModEntities.THUNDERBOLT, context -> new net.minecraft.client.render.entity.FlyingItemEntityRenderer<>(context, 1.5F, true)
      );
      HandledScreens.register(ModScreenHandlers.GOD_ALTAR_SCREEN_HANDLER, GodAltarScreen::new);
      HandledScreens.register(ModScreenHandlers.ALLOY_FORGE_SCREEN_HANDLER, AlloyForgeScreen::new);
      HandledScreens.register(ModScreenHandlers.FLETCHING_TABLE_SCREEN_HANDLER, FletchingTableScreen::new);
      BlockRenderLayerMap.INSTANCE.putBlocks(
         RenderLayer.getCutout(), DemeterBlocks.COTTON, DemeterBlocks.WILD_COTTON, DemeterBlocks.GOLDEN_APPLE_SAPLING, DemeterBlocks.GOLDEN_APPLE_LEAVES
      );

      ClientPlayNetworking.registerGlobalReceiver(ModNetworking.GodSyncPayload.ID, (payload, context) -> ClientGodData.apply(payload));
      ClientPlayNetworking.registerGlobalReceiver(ModNetworking.SeasonPayload.ID, (payload, context) -> {
         int before = Seasons.ACTIVE;
         ClientGodData.applySeason(payload);
         Seasons.ACTIVE = payload.season();
         MinecraftClient client = context.client();
         if (before != payload.season() && client.worldRenderer != null && client.world != null) {
            client.worldRenderer.reload();
         }
      });
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
         ClientGodData.reset();
         Seasons.ACTIVE = Seasons.NONE;
      });
      HudRenderCallback.EVENT.register((context, tickCounter) -> drawSeason(context));

      vowPowerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.greekgods.vow_power", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.greekgods"));
      boundPowerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.greekgods.bound_power", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.greekgods"));
      for (Powers.Power power : Powers.ALL.values()) {
         if (power.active()) {
            POWER_KEYS.put(power.id(), KeyBindingHelper.registerKeyBinding(
               new KeyBinding("key.greekgods.power." + power.id(), InputUtil.Type.KEYSYM, InputUtil.UNKNOWN_KEY.getCode(), "category.greekgods")
            ));
         }
      }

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

      ItemTooltipCallback.EVENT.register((stack, tooltipContext, type, lines) -> {
         addTooltip(stack, lines);
         wrapTooltip(lines);
      });
   }

   // ---- abilities ------------------------------------------------------------------------------

   private static void useAbility(String power) {
      ClientPlayNetworking.send(new ModNetworking.UseAbilityPayload(power));
   }

   private static void tick(MinecraftClient client) {
      ClientGodData.tick();
      if (client.player == null) {
         return;
      }

      while (vowPowerKey.wasPressed()) {
         useAbility("");
      }

      while (boundPowerKey.wasPressed()) {
         String bound = ClientConfig.boundPower();
         Powers.Power power = Powers.byId(bound);
         if (power != null && ClientGodData.has(power)) {
            useAbility(bound);
         } else {
            client.player.sendMessage(Text.literal("No power bound. Open your inventory and click the small box on a power button.").formatted(Formatting.GRAY), true);
         }
      }

      POWER_KEYS.forEach((id, key) -> {
         while (key.wasPressed()) {
            useAbility(id);
         }
      });
      HermesMovement.tick(client);
   }

   /** Powers shown in the inventory: every unlocked power you use with a button or key (passives, even ones with a cooldown, are not shown). */
   private static List<Powers.Power> shownPowers() {
      List<Powers.Power> list = new ArrayList<>();
      for (Powers.Power power : Powers.ALL.values()) {
         if (power.active() && ClientGodData.has(power)) {
            list.add(power);
         }
      }

      return list;
   }

   private static void addPowerButtons(InventoryScreen screen) {
      HandledScreenAccessor accessor = (HandledScreenAccessor)screen;
      List<net.minecraft.client.gui.widget.ClickableWidget> widgets = Screens.getButtons(screen);
      List<PowerButton> buttons = new ArrayList<>();
      ButtonWidget none = ButtonWidget.builder(Text.literal("No powers yet").formatted(Formatting.GRAY), b -> {}).dimensions(0, 0, 100, 16).build();
      none.active = false;
      none.setTooltip(Tooltip.of(Text.literal("Powers come from the God Altar. Vow powers need the god's vow (Vows panel).")));
      widgets.add(none);
      String[] shown = {""};
      Runnable update = () -> {
         List<Powers.Power> powers = shownPowers();
         String signature = powers.stream().map(Powers.Power::id).reduce("", (a, b) -> a + "," + b);
         if (!signature.equals(shown[0])) {
            shown[0] = signature;
            widgets.removeAll(buttons);
            buttons.clear();
            int width = powers.size() <= 1 ? 120 : Math.max(60, 176 / powers.size() - 2);
            for (Powers.Power power : powers) {
               PowerButton button = new PowerButton(power, width, GreekGodsModClient::useAbility);
               buttons.add(button);
               widgets.add(button);
            }
         }

         int left = accessor.greekgods$getX();
         int top = accessor.greekgods$getY() - 18;
         none.visible = buttons.isEmpty();
         none.setPosition(left, top);
         int x = left;
         String keyName = boundPowerKey.getBoundKeyLocalizedText().getString();
         for (PowerButton button : buttons) {
            button.setPosition(x, top);
            button.update(keyName);
            x += button.getWidth() + 2;
         }
      };
      update.run();
      ScreenEvents.afterTick(screen).register(s -> update.run());
   }

   // ---- season icon ----------------------------------------------------------------------------

   private static void drawSeason(net.minecraft.client.gui.DrawContext context) {
      MinecraftClient client = MinecraftClient.getInstance();
      int season = ClientGodData.season();
      if (season < 0 || client.options.hudHidden || client.player == null || client.world == null
         || client.world.getRegistryKey() != net.minecraft.world.World.OVERWORLD) {
         return;
      }

      ItemStack icon = new ItemStack(switch (season) {
         case Seasons.SPRING -> Items.PINK_PETALS;
         case Seasons.SUMMER -> Items.SUNFLOWER;
         case Seasons.AUTUMN -> Items.PUMPKIN;
         default -> Items.SNOWBALL;
      });
      String name = Seasons.NAMES[season];
      int width = 20 + client.textRenderer.getWidth(name);
      int x = (context.getScaledWindowWidth() - width) / 2 + 120;
      context.drawItem(icon, x, 2);
      context.drawTextWithShadow(client.textRenderer, Text.literal(name).formatted(Seasons.COLORS[season]), x + 19, 6, 0xFFFFFFFF);
   }

   // ---- tooltips -------------------------------------------------------------------------------

   private static void addTooltip(ItemStack stack, List<Text> lines) {
      if (ItemBreakage.isBroken(stack)) {
         lines.add(Text.literal("Broken - repair it at an anvil to use it again").formatted(Formatting.RED));
      }

      com.greekgods.mod.brewing.Poisons.Coating coating = stack.get(com.greekgods.mod.brewing.Poisons.COATING);
      if (coating != null) {
         lines.add(Text.literal("Coated with " + com.greekgods.mod.brewing.Poisons.name(coating.potion()) + " (" + coating.charges() + " hits)").formatted(Formatting.DARK_GREEN));
      }

      if (com.greekgods.mod.brewing.Poisons.isDrinkablePoison(stack)) {
         lines.add(Text.literal("Can't be drunk: right-click a weapon with it in your inventory, or use it with the weapon in your other hand").formatted(Formatting.GRAY));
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
         if (metalLine != null && net.minecraft.util.Language.getInstance().hasTranslation(metalLine)) {
            details.add(Text.translatable(metalLine).formatted(Formatting.GRAY));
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

   /** Splits long tooltip lines (after the item name) so tooltips stay narrow. */
   private static void wrapTooltip(List<Text> lines) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.textRenderer == null) {
         return;
      }

      for (int i = lines.size() - 1; i >= 1; i--) {
         Text line = lines.get(i);
         if (client.textRenderer.getWidth(line) <= TOOLTIP_WIDTH) {
            continue;
         }

         List<StringVisitable> parts = client.textRenderer.getTextHandler().wrapLines(line, TOOLTIP_WIDTH, Style.EMPTY);
         List<Text> wrapped = new ArrayList<>(parts.size());
         for (StringVisitable part : parts) {
            MutableText text = Text.empty();
            part.visit((style, string) -> {
               text.append(Text.literal(string).setStyle(style));
               return Optional.empty();
            }, Style.EMPTY);
            wrapped.add(text);
         }

         lines.remove(i);
         lines.addAll(i, wrapped);
      }
   }

   private static void addEnchantmentDetails(ItemEnchantmentsComponent enchantments, List<Text> details) {
      for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : enchantments.getEnchantmentEntries()) {
         AthenaEnchanting.Info info = AthenaEnchanting.info(entry.getKey());
         if (info != null && !info.description().isEmpty()) {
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
