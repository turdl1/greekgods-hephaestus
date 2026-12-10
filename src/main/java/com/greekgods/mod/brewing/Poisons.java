package com.greekgods.mod.brewing;

import com.greekgods.mod.progression.DionysusProgression;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.util.PlayerProgressionSync;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

/**
 * Poisons: brewed from Styx Water (Water + Monster Essence). They can't be drunk; instead they coat a weapon for a
 * number of hits. Gunpowder makes splash poisons as usual.
 */
public final class Poisons {
   public static final RegistryEntry<Potion> STYX_WATER = register("styx_water");
   public static final RegistryEntry<Potion> FIRE_POISON = register("fire_poison", new StatusEffectInstance(ModEffects.SEARING, 200, 0));
   public static final RegistryEntry<Potion> VENOM = register("venom", new StatusEffectInstance(StatusEffects.POISON, 200, 1));
   public static final RegistryEntry<Potion> CRIPPLING_POISON = register("crippling_poison", new StatusEffectInstance(StatusEffects.SLOWNESS, 300, 1));
   public static final RegistryEntry<Potion> ENFEEBLING_POISON = register("enfeebling_poison", new StatusEffectInstance(StatusEffects.WEAKNESS, 300, 1));
   public static final RegistryEntry<Potion> WITHERING_POISON = register("withering_poison", new StatusEffectInstance(StatusEffects.WITHER, 160, 0));
   public static final List<RegistryEntry<Potion>> ALL = List.of(STYX_WATER, FIRE_POISON, VENOM, CRIPPLING_POISON, ENFEEBLING_POISON, WITHERING_POISON);
   public static final int BASE_CHARGES = 12;
   /** Projectiles fired from a coated weapon and the poison they carry. */
   private static final java.util.Map<net.minecraft.entity.Entity, RegistryEntry<Potion>> COATED_PROJECTILES = new java.util.WeakHashMap<>();

   /** A weapon's coating: which poison and how many hits are left. */
   public record Coating(RegistryEntry<Potion> potion, int charges) {
      public static final Codec<Coating> CODEC = RecordCodecBuilder.create(instance -> instance.group(
         Potion.CODEC.fieldOf("potion").forGetter(Coating::potion),
         Codec.INT.fieldOf("charges").forGetter(Coating::charges)
      ).apply(instance, Coating::new));
      public static final PacketCodec<RegistryByteBuf, Coating> PACKET_CODEC = PacketCodec.tuple(
         PacketCodecs.registryEntry(net.minecraft.registry.RegistryKeys.POTION), Coating::potion, PacketCodecs.VAR_INT, Coating::charges, Coating::new
      );
   }

   public static final ComponentType<Coating> COATING = Registry.register(
      Registries.DATA_COMPONENT_TYPE,
      Identifier.of("greekgods", "poison_coating"),
      ComponentType.<Coating>builder().codec(Coating.CODEC).packetCodec(Coating.PACKET_CODEC).build()
   );

   private Poisons() {
   }

   private static RegistryEntry<Potion> register(String name, StatusEffectInstance... effects) {
      return Registry.registerReference(Registries.POTION, Identifier.of("greekgods", name), new Potion(name, effects));
   }

   public static void init() {
      FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
         builder.registerPotionRecipe(Potions.WATER, ModItems.MONSTER_ESSENCE, STYX_WATER);
         builder.registerPotionRecipe(STYX_WATER, Items.MAGMA_CREAM, FIRE_POISON);
         builder.registerPotionRecipe(STYX_WATER, Items.SPIDER_EYE, VENOM);
         builder.registerPotionRecipe(STYX_WATER, Items.COBWEB, CRIPPLING_POISON);
         builder.registerPotionRecipe(STYX_WATER, Items.FERMENTED_SPIDER_EYE, ENFEEBLING_POISON);
         builder.registerPotionRecipe(STYX_WATER, Items.WITHER_ROSE, WITHERING_POISON);
      });
      ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
         if (blocked || !(source.getAttacker() instanceof ServerPlayerEntity player) || entity == player) {
            return;
         }

         if (source.getSource() == player) {
            strike(player, player.getMainHandStack(), entity);
         } else if (source.getSource() != null) {
            RegistryEntry<Potion> arrowPoison = COATED_PROJECTILES.get(source.getSource());
            if (arrowPoison != null) {
               applyPoison(player, arrowPoison, entity);
            }
         }
      });
   }

   /** The poison in this potion stack, or null if it is not a poison. */
   public static RegistryEntry<Potion> poisonOf(ItemStack stack) {
      PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
      if (contents == null || contents.potion().isEmpty()) {
         return null;
      }

      RegistryEntry<Potion> potion = contents.potion().get();
      return ALL.contains(potion) ? potion : null;
   }

   /** A drinkable poison bottle (splash and lingering poisons are thrown as usual). */
   public static boolean isDrinkablePoison(ItemStack stack) {
      return stack.isOf(Items.POTION) && poisonOf(stack) != null;
   }

   public static boolean isWeapon(ItemStack stack) {
      return !stack.isEmpty() && (stack.isIn(ItemTags.WEAPON_ENCHANTABLE) || stack.isIn(ItemTags.AXES) || stack.isIn(ItemTags.SWORDS)
         || stack.isIn(ItemTags.BOW_ENCHANTABLE) || stack.isIn(ItemTags.CROSSBOW_ENCHANTABLE) || stack.isIn(ItemTags.TRIDENT_ENCHANTABLE)
         || stack.getItem() instanceof net.minecraft.item.RangedWeaponItem || stack.getItem() instanceof com.greekgods.mod.athena.AthenaSpearItem);
   }

   /** Arrows fired from a coated bow or crossbow carry the poison (each arrow uses one charge). */
   public static void onShoot(net.minecraft.entity.LivingEntity shooter, ItemStack weapon, net.minecraft.entity.Entity projectile) {
      Coating coating = weapon.get(COATING);
      if (coating == null || shooter.getWorld().isClient) {
         return;
      }

      COATED_PROJECTILES.put(projectile, coating.potion());
      useCharge(shooter, weapon, coating);
   }

   /** Coats {@code weapon} with the poison in {@code poison}; returns true on success (the poison is used up and its bottle given back). */
   public static boolean coat(PlayerEntity player, ItemStack poison, ItemStack weapon) {
      return coat(player, poison, weapon, null);
   }

   /**
    * Coats {@code weapon}. The empty Glass Bottle goes where the poison was ({@code putBottle}, when the poison stack is used up),
    * like drinking a potion; otherwise into the inventory.
    */
   public static boolean coat(PlayerEntity player, ItemStack poison, ItemStack weapon, java.util.function.Consumer<ItemStack> putBottle) {
      RegistryEntry<Potion> potion = poisonOf(poison);
      if (potion == null || potion == STYX_WATER || !isWeapon(weapon)) {
         return false;
      }

      int charges = BASE_CHARGES;
      if (player instanceof ServerPlayerEntity serverPlayer && PlayerProgressionSync.get(serverPlayer).hasFlag(DionysusProgression.STYX_MASTERY_FLAG)) {
         charges = charges * 3 / 2;
      }

      weapon.set(COATING, new Coating(potion, charges));
      if (!player.getAbilities().creativeMode) {
         poison.decrement(1);
         ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
         if (poison.isEmpty() && putBottle != null) {
            putBottle.accept(bottle);
         } else if (!player.getInventory().insertStack(bottle)) {
            player.dropItem(bottle, false);
         }
      }

      player.playSound(SoundEvents.ITEM_BOTTLE_EMPTY, 0.8F, 0.8F);
      if (!player.getWorld().isClient) {
         player.sendMessage(Text.literal(weapon.getName().getString() + " is coated with " + name(potion) + " (" + charges + " hits).").formatted(Formatting.DARK_GREEN), true);
      }

      return true;
   }

   /** Using a poison bottle: coat the weapon in the other hand, or explain how poisons work. */
   public static boolean tryUse(PlayerEntity player, Hand hand, ItemStack poison) {
      Hand other = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
      if (coat(player, poison, player.getStackInHand(other), bottle -> player.setStackInHand(hand, bottle))) {
         return true;
      }

      if (!player.getWorld().isClient) {
         player.sendMessage(Text.literal(poisonOf(poison) == STYX_WATER
            ? "Styx Water is a base for poisons. Brew an ingredient into it."
            : "Poisons go on weapons: hold the weapon in your other hand, or right-click the weapon with the poison in your inventory.").formatted(Formatting.GRAY), true);
      }

      return false;
   }

   private static void strike(ServerPlayerEntity player, ItemStack weapon, LivingEntity target) {
      Coating coating = weapon.get(COATING);
      if (coating == null) {
         return;
      }

      applyPoison(player, coating.potion(), target);
      useCharge(player, weapon, coating);
   }

   private static void applyPoison(ServerPlayerEntity player, RegistryEntry<Potion> potion, LivingEntity target) {
      for (StatusEffectInstance effect : potion.value().getEffects()) {
         target.addStatusEffect(new StatusEffectInstance(effect.getEffectType(), Math.max(20, effect.getDuration() / 2), effect.getAmplifier()), player);
      }
   }

   private static void useCharge(net.minecraft.entity.LivingEntity holder, ItemStack weapon, Coating coating) {
      int left = coating.charges() - 1;
      if (left <= 0) {
         weapon.remove(COATING);
         holder.getWorld().playSound(null, holder.getBlockPos(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.3F, 1.8F);
      } else {
         weapon.set(COATING, new Coating(coating.potion(), left));
      }
   }

   public static String name(RegistryEntry<Potion> potion) {
      String id = potion.getKey().map(key -> key.getValue().getPath()).orElse("poison");
      StringBuilder builder = new StringBuilder();
      for (String word : id.split("_")) {
         builder.append(builder.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
      }

      return builder.toString();
   }
}
