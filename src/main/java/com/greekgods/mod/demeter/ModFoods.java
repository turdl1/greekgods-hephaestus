package com.greekgods.mod.demeter;

import com.greekgods.mod.registry.ModEffects;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.ConsumableComponents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/**
 * Demeter's food system. "Restoration N" is an instant heal of N hearts. Every effect is listed in
 * {@link #EFFECT_TEXT} so the Monster Book shows exactly what the code does.
 */
public final class ModFoods {
   /** Item -> human-readable effect, in registration order (used by the Monster Book). */
   public static final Map<Item, String> EFFECT_TEXT = new LinkedHashMap<>();
   private static final int S = 20;

   public static final Item COTTON = plain("cotton");
   public static final Item FABRIC = plain("fabric");
   public static final Item FLOUR = plain("flour");
   public static final Item DOUGH = plain("dough");

   public static final Item ROASTED_BEETROOT = food("roasted_beetroot", 3, 0.6F, false, "Regeneration I (8 s)", e(StatusEffects.REGENERATION, 8, 0));
   public static final Item ROASTED_PUMPKIN = food("roasted_pumpkin", 4, 0.6F, false, "Resistance I (6 s)", e(StatusEffects.RESISTANCE, 6, 0));
   public static final Item SWEET_ROLL = food("sweet_roll", 5, 0.6F, false, "Restoration I", resto(0));
   public static final Item SUGAR_COOKIE = food("sugar_cookie", 2, 0.2F, false, "Restoration I", resto(0));
   public static final Item APPLE_PIE = food("apple_pie", 7, 0.6F, false, "Restoration I + Insight (+10% XP, 60 s)", resto(0), e(ModEffects.INSIGHT, 60, 0));
   public static final Item SWEET_BERRY_TART = food(
      "sweet_berry_tart", 6, 0.6F, false, "Restoration I + Speed I (20 s)", resto(0), e(StatusEffects.SPEED, 20, 0)
   );
   public static final Item GLOW_BERRY_TART = food(
      "glow_berry_tart", 6, 0.6F, false, "Restoration I + Night Vision (60 s)", resto(0), e(StatusEffects.NIGHT_VISION, 60, 0)
   );
   public static final Item CHOCOLATE_PASTRY = food(
      "chocolate_pastry", 6, 0.7F, false, "Restoration II + Strength I (15 s)", resto(1), e(StatusEffects.STRENGTH, 15, 0)
   );
   public static final Item MELON_TART = food("melon_tart", 6, 0.6F, false, "Restoration I + Regeneration I (8 s)", resto(0), e(StatusEffects.REGENERATION, 8, 0));
   public static final Item HONEY_PASTRY = food("honey_pastry", 7, 0.7F, false, "Restoration II + Resistance I (15 s)", resto(1), e(StatusEffects.RESISTANCE, 15, 0));
   public static final Item PUMPKIN_STEW = food("pumpkin_stew", 10, 0.8F, true, "Restoration I + Resistance I (30 s)", resto(0), e(StatusEffects.RESISTANCE, 30, 0));
   public static final Item HEARTY_MUSHROOM_STEW = food("hearty_mushroom_stew", 8, 0.7F, true, "Regeneration I (15 s)", e(StatusEffects.REGENERATION, 15, 0));
   public static final Item VEGETABLE_STEW = food(
      "vegetable_stew", 9, 0.7F, true, "Restoration I + Regeneration I (8 s)", resto(0), e(StatusEffects.REGENERATION, 8, 0)
   );
   public static final Item MUSHROOM_BEETROOT_SOUP = food("mushroom_beetroot_soup", 7, 0.6F, true, "Regeneration I (15 s)", e(StatusEffects.REGENERATION, 15, 0));
   public static final Item SPICED_MUSHROOM_STEW = food("spiced_mushroom_stew", 7, 0.6F, true, "Strength I (10 s)", e(StatusEffects.STRENGTH, 10, 0));
   public static final Item GOLDEN_VEGETABLE_STEW = food(
      "golden_vegetable_stew", 12, 1.0F, true, "Restoration III + Absorption I (60 s)", resto(2), e(StatusEffects.ABSORPTION, 60, 0)
   );
   public static final Item BERRY_SALAD = food("berry_salad", 5, 0.4F, true, "Restoration I + Speed I (20 s)", resto(0), e(StatusEffects.SPEED, 20, 0));
   public static final Item GLOW_BERRY_SALAD = food(
      "glow_berry_salad", 5, 0.4F, true, "Restoration I + Night Vision (60 s)", resto(0), e(StatusEffects.NIGHT_VISION, 60, 0)
   );
   public static final Item MELON_SALAD = food("melon_salad", 4, 0.4F, true, "Regeneration I (10 s)", e(StatusEffects.REGENERATION, 10, 0));
   public static final Item APPLE_SALAD = food("apple_salad", 5, 0.5F, true, "Insight (+10% XP, 120 s)", e(ModEffects.INSIGHT, 120, 0));

   private ModFoods() {
   }

   private static StatusEffectInstance e(RegistryEntry<StatusEffect> effect, int seconds, int amplifier) {
      return new StatusEffectInstance(effect, seconds * S, amplifier);
   }

   private static StatusEffectInstance resto(int amplifier) {
      return new StatusEffectInstance(ModEffects.RESTORATION, 1, amplifier);
   }

   private static Item plain(String name) {
      Identifier id = Identifier.of("greekgods", name);
      return Registry.register(Registries.ITEM, id, new Item(new Item.Settings().registryKey(RegistryKey.of(RegistryKeys.ITEM, id))));
   }

   private static Item food(String name, int nutrition, float saturation, boolean bowl, String effectText, StatusEffectInstance... effects) {
      Identifier id = Identifier.of("greekgods", name);
      Item.Settings settings = new Item.Settings().registryKey(RegistryKey.of(RegistryKeys.ITEM, id));
      settings.food(new FoodComponent.Builder().nutrition(nutrition).saturationModifier(saturation).build(), consumable(effects));
      if (bowl) {
         settings.maxCount(1).useRemainder(Items.BOWL);
      }

      Item item = Registry.register(Registries.ITEM, id, new Item(settings));
      EFFECT_TEXT.put(item, effectText);
      return item;
   }

   public static ConsumableComponent consumable(StatusEffectInstance... effects) {
      ConsumableComponent.Builder builder = ConsumableComponents.food();
      if (effects.length > 0) {
         builder.consumeEffect(new ApplyEffectsConsumeEffect(List.of(effects)));
      }

      return builder.build();
   }

   /** Vanilla foods whose effects change under Demeter's food system. Text for the Monster Book. */
   public static final Map<Item, String> VANILLA_EFFECT_TEXT = new LinkedHashMap<>();

   public static void init() {
      Map<Item, ConsumableComponent> vanilla = new LinkedHashMap<>();
      vanillaFood(vanilla, Items.BAKED_POTATO, "Restoration I", resto(0));
      vanillaFood(vanilla, Items.BREAD, "Restoration I", resto(0));
      vanillaFood(vanilla, Items.COOKIE, "Restoration I", resto(0));
      vanillaFood(vanilla, Items.PUMPKIN_PIE, "Restoration I + Resistance I (8 s)", resto(0), e(StatusEffects.RESISTANCE, 8, 0));
      vanillaFood(vanilla, Items.MUSHROOM_STEW, "Restoration I + Regeneration I (5 s)", resto(0), e(StatusEffects.REGENERATION, 5, 0));
      vanillaFood(vanilla, Items.BEETROOT_SOUP, "Regeneration I (10 s)", e(StatusEffects.REGENERATION, 10, 0));
      vanillaFood(vanilla, Items.RABBIT_STEW, "Restoration II + Regeneration I (10 s)", resto(1), e(StatusEffects.REGENERATION, 10, 0));
      vanillaFood(vanilla, Items.SWEET_BERRIES, "Speed I (5 s)", e(StatusEffects.SPEED, 5, 0));
      vanillaFood(vanilla, Items.GLOW_BERRIES, "Night Vision (15 s)", e(StatusEffects.NIGHT_VISION, 15, 0));
      vanillaFood(
         vanilla,
         Items.GOLDEN_APPLE,
         "Regeneration II (5 s), Absorption I (2 min) + Insight (+10% XP, 2 min)",
         e(StatusEffects.REGENERATION, 5, 1),
         e(StatusEffects.ABSORPTION, 120, 0),
         e(ModEffects.INSIGHT, 120, 0)
      );
      vanillaFood(
         vanilla,
         Items.ENCHANTED_GOLDEN_APPLE,
         "Regeneration III (25 s), Absorption IV (3 min), Resistance I (5 min), Fire Resistance (5 min), Insight (5 min)",
         e(StatusEffects.REGENERATION, 25, 2),
         e(StatusEffects.ABSORPTION, 180, 3),
         e(StatusEffects.RESISTANCE, 300, 0),
         e(StatusEffects.FIRE_RESISTANCE, 300, 0),
         e(ModEffects.INSIGHT, 300, 0)
      );
      VANILLA_EFFECT_TEXT.put(Items.CAKE, "Restoration I per slice");
      DefaultItemComponentEvents.MODIFY.register(context -> {
         for (Map.Entry<Item, ConsumableComponent> entry : vanilla.entrySet()) {
            context.modify(entry.getKey(), builder -> builder.add(DataComponentTypes.CONSUMABLE, entry.getValue()));
         }
      });
   }

   private static void vanillaFood(Map<Item, ConsumableComponent> into, Item item, String text, StatusEffectInstance... effects) {
      into.put(item, consumable(effects));
      VANILLA_EFFECT_TEXT.put(item, text);
   }

   public static List<Item> allFoods() {
      return new ArrayList<>(EFFECT_TEXT.keySet());
   }
}
