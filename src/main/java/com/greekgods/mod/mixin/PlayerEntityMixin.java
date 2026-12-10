package com.greekgods.mod.mixin;

import com.greekgods.mod.athena.AegisItem;
import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.EnchantmentEffects;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.registry.ModEffects;
import com.greekgods.mod.util.PlayerProgressionSync;
import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.RepairableArmorItem;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
   @Unique
   private Entity greekgods$attackTarget;

   /**
    * Hades' Ferryman's Toll: half your levels are kept (see HadesPowers); the half you lose still drops orbs the way
    * vanilla would for that many levels (7 per level, at most 100 points). The rest of the experience is gone.
    */
   @Inject(method = "getExperienceToDrop", at = @At("HEAD"), cancellable = true)
   private void greekgods$ferryman(net.minecraft.server.world.ServerWorld world, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Integer> cir) {
      if ((Object)this instanceof ServerPlayerEntity player && com.greekgods.mod.powers.HadesPowers.keepsXp(player)) {
         PlayerEntity self = (PlayerEntity)(Object)this;
         if (self.isSpectator() || world.getGameRules().getBoolean(net.minecraft.world.GameRules.KEEP_INVENTORY)) {
            return;
         }

         int lost = self.experienceLevel - self.experienceLevel / 2;
         cir.setReturnValue(Math.min(100, lost * 7));
      }
   }

   @Inject(method = "attack", at = @At("HEAD"))
   private void greekgods$captureTarget(Entity target, CallbackInfo ci) {
      this.greekgods$attackTarget = target;
   }

   /** Critical Chance, Steel's built-in crit and Wisdom of War, applied to the main target's damage. */
   @ModifyArg(
      method = "attack",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;sidedDamage(Lnet/minecraft/entity/damage/DamageSource;F)Z"),
      index = 1
   )
   private float greekgods$criticalHits(float amount) {
      return EnchantmentEffects.modifyMeleeDamage((PlayerEntity)(Object)this, this.greekgods$attackTarget, amount);
   }

   /** Sweeping Edge: larger sweep box and a cap on how many extra enemies are hit. */
   @Redirect(
      method = "attack",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getNonSpectatingEntities(Ljava/lang/Class;Lnet/minecraft/util/math/Box;)Ljava/util/List;"
      )
   )
   private <T extends Entity> List<T> greekgods$sweepTargets(World world, Class<T> type, Box box) {
      PlayerEntity self = (PlayerEntity)(Object)this;
      double scale = EnchantmentEffects.sweepRadiusMultiplier(self);
      Box scaled = scale > 1.0 ? box.expand((box.getLengthX() * (scale - 1.0)) / 2.0, 0.0, (box.getLengthZ() * (scale - 1.0)) / 2.0) : box;
      List<T> list = new java.util.ArrayList<>(world.getNonSpectatingEntities(type, scaled));
      @SuppressWarnings("unchecked")
      List<T> limited = (List<T>)(List<?>)EnchantmentEffects.limitSweepTargets(self, this.greekgods$attackTarget, (List<LivingEntity>)(List<?>)list);
      return limited;
   }

   @ModifyConstant(method = "attack", constant = @Constant(doubleValue = 9.0))
   private double greekgods$sweepReach(double original) {
      double scale = EnchantmentEffects.sweepRadiusMultiplier((PlayerEntity)(Object)this);
      return original * scale * scale;
   }

   /** Insight: +10% XP per level, with fractional XP rounded randomly so small orbs still benefit. */
   @ModifyVariable(method = "addExperience", at = @At("HEAD"), argsOnly = true)
   private int greekgods$insight(int experience) {
      PlayerEntity self = (PlayerEntity)(Object)this;
      StatusEffectInstance insight = self.getStatusEffect(ModEffects.INSIGHT);
      if (insight == null || experience <= 0) {
         return experience;
      }

      float boosted = experience * (1.0F + 0.1F * (insight.getAmplifier() + 1));
      int whole = MathHelper.floor(boosted);
      return whole + (self.getRandom().nextFloat() < boosted - whole ? 1 : 0);
   }

   /** Demeter Divine armor: each piece slows hunger by 10%. */
   @ModifyVariable(method = "addExhaustion", at = @At("HEAD"), argsOnly = true)
   private float greekgods$demeterHunger(float exhaustion) {
      int pieces = RepairableArmorItem.countPieces((PlayerEntity)(Object)this, MaterialSystem.DEMETER_DIVINE_ARMOR);
      return pieces > 0 ? exhaustion * (1.0F - 0.1F * pieces) : exhaustion;
   }

   /** Vanilla only damages the vanilla shield; the Aegis takes durability the same way. */
   @Inject(method = "damageShield", at = @At("HEAD"))
   private void greekgods$damageAegis(float amount, CallbackInfo ci) {
      PlayerEntity self = (PlayerEntity)(Object)this;
      ItemStack active = self.getActiveItem();
      if (active.getItem() instanceof AegisItem && !active.isOf(Items.SHIELD) && amount >= 3.0F && !self.getWorld().isClient) {
         Hand hand = self.getActiveHand();
         active.damage(1 + MathHelper.floor(amount), self, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
      }
   }

   /** An Aegis held by an Athena-vowed player slows melee attackers it blocks. */
   @Inject(method = "takeShieldHit", at = @At("HEAD"))
   private void greekgods$aegisSlow(LivingEntity attacker, CallbackInfo ci) {
      PlayerEntity self = (PlayerEntity)(Object)this;
      if (self instanceof ServerPlayerEntity player && player.getActiveItem().getItem() instanceof AegisItem) {
         GodPlayerData data = PlayerProgressionSync.get(player);
         if (data.hasVow(God.ATHENA)) {
            attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
            player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK, player.getSoundCategory(), 0.6F, 0.6F);
         }
      }
   }

   /** The Enchanting Table takes more levels than vanilla (see EnchantCosts). */
   @org.spongepowered.asm.mixin.injection.ModifyVariable(method = "applyEnchantmentCosts", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private int greekgods$tableCost(int levels) {
      PlayerEntity self = (PlayerEntity)(Object)this;
      if (self.currentScreenHandler instanceof com.greekgods.mod.enchant.EnchantCosts.TableHooks table) {
         return table.greekgods$levelsFor(self, levels);
      }

      return levels;
   }
}
