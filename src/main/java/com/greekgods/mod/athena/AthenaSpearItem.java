package com.greekgods.mod.athena;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.TridentItem;
import net.minecraft.util.Identifier;

/**
 * Athena's spear: a reach weapon that can also be thrown like a trident (and takes trident enchantments).
 * Minecraft 1.21.4 has no spear entity, so in flight it is drawn as a trident.
 */
public class AthenaSpearItem extends TridentItem {
   public final float meleeDamage;
   /** Extra damage over a trident's 8 when thrown. */
   public final float thrownBonus;

   public AthenaSpearItem(Item.Settings settings, float meleeDamage, float thrownBonus) {
      super(settings.attributeModifiers(modifiers(meleeDamage)));
      this.meleeDamage = meleeDamage;
      this.thrownBonus = thrownBonus;
   }

   private static AttributeModifiersComponent modifiers(float damage) {
      return AttributeModifiersComponent.builder()
         .add(
            EntityAttributes.ATTACK_DAMAGE,
            new EntityAttributeModifier(BASE_ATTACK_DAMAGE_MODIFIER_ID, damage - 1.0F, EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND
         )
         .add(
            EntityAttributes.ATTACK_SPEED,
            new EntityAttributeModifier(BASE_ATTACK_SPEED_MODIFIER_ID, -2.8F, EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND
         )
         .add(
            EntityAttributes.ENTITY_INTERACTION_RANGE,
            new EntityAttributeModifier(Identifier.of("greekgods", "spear_reach"), 1.0, EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND
         )
         .build();
   }
}
