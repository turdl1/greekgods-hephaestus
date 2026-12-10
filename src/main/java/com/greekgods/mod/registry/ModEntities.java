package com.greekgods.mod.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * Thrown spears. They behave exactly like thrown tridents (same entity class) but have their own entity types, so they
 * render as the spear that was thrown and do not count as tridents for advancements.
 */
public final class ModEntities {
   /** Spear item → the entity type it flies as. */
   public static final Map<Item, EntityType<TridentEntity>> SPEARS = new LinkedHashMap<>();
   public static final EntityType<TridentEntity> ATHENA_SPEAR = spear("athena_spear", ModItems.ATHENA_SPEAR);
   public static final EntityType<TridentEntity> DIVINE_SPEAR = spear("divine_spear", ModItems.DIVINE_SPEAR);
   public static final EntityType<TridentEntity> DIVINE_TRIDENT = spear("divine_trident", ModItems.DIVINE_TRIDENT);
   public static final EntityType<TridentEntity> BIDENT = spear("bident", ModItems.BIDENT);

   public static final EntityType<com.greekgods.mod.zeus.ThunderboltEntity> THUNDERBOLT = Registry.register(
      Registries.ENTITY_TYPE,
      RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of("greekgods", "thunderbolt")),
      EntityType.Builder.<com.greekgods.mod.zeus.ThunderboltEntity>create(com.greekgods.mod.zeus.ThunderboltEntity::new, SpawnGroup.MISC)
         .dropsNothing()
         .dimensions(0.3F, 0.3F)
         .maxTrackingRange(8)
         .trackingTickInterval(5)
         .build(RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of("greekgods", "thunderbolt")))
   );

   private ModEntities() {
   }

   private static EntityType<TridentEntity> spear(String name, Item item) {
      RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of("greekgods", name));
      EntityType<TridentEntity> type = Registry.register(
         Registries.ENTITY_TYPE,
         key,
         EntityType.Builder.<TridentEntity>create(TridentEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .eyeHeight(0.13F)
            .maxTrackingRange(4)
            .trackingTickInterval(20)
            .build(key)
      );
      SPEARS.put(item, type);
      return type;
   }

   @Nullable
   public static EntityType<TridentEntity> spearFor(ItemStack stack) {
      return SPEARS.get(stack.getItem());
   }

   public static void init() {
   }
}
