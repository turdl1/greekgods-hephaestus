package com.greekgods.mod.mixin;

import com.greekgods.mod.progression.HermesProgression;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hermes: Silver Tongue (cheaper trades) and Patron of Merchants (villagers learn twice as fast from you). */
@Mixin(VillagerEntity.class)
public abstract class VillagerEntityMixin {
   @Shadow
   private int experience;

   /** Master villagers always sell a god idol (see ModTrades.ensureIdol). */
   @Inject(method = "fillRecipes", at = @At("TAIL"))
   private void greekgods$idolOnLevelUp(CallbackInfo ci) {
      com.greekgods.mod.registry.ModTrades.ensureIdol((VillagerEntity)(Object)this);
   }

   @Inject(method = "prepareOffersFor", at = @At("HEAD"))
   private void greekgods$idolForOldMasters(PlayerEntity player, CallbackInfo ci) {
      com.greekgods.mod.registry.ModTrades.ensureIdol((VillagerEntity)(Object)this);
   }

   @Inject(method = "prepareOffersFor", at = @At("TAIL"))
   private void greekgods$silverTongue(PlayerEntity player, CallbackInfo ci) {
      if (player instanceof ServerPlayerEntity serverPlayer && PlayerProgressionSync.get(serverPlayer).hasFlag(HermesProgression.SILVER_TONGUE_FLAG)) {
         for (TradeOffer offer : ((MerchantEntity)(Object)this).getOffers()) {
            offer.increaseSpecialPrice(-Math.max(1, (int)Math.floor(0.15 * offer.getOriginalFirstBuyItem().getCount())));
         }
      }
   }

   @Inject(method = "afterUsing", at = @At("HEAD"))
   private void greekgods$patron(TradeOffer offer, CallbackInfo ci) {
      if (((MerchantEntity)(Object)this).getCustomer() instanceof ServerPlayerEntity player
         && PlayerProgressionSync.get(player).hasFlag(HermesProgression.PATRON_FLAG)) {
         this.experience += offer.getMerchantExperience();
      }
   }
}
