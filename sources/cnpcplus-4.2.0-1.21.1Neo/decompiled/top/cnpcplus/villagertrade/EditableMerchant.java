package top.cnpcplus.villagertrade;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public class EditableMerchant implements Merchant {
   private final MerchantOffers offers;
   private final Runnable onChange;
   @Nullable
   private Player tradingPlayer;

   public EditableMerchant(MerchantOffers offers, Runnable onChange) {
      this.offers = offers;
      this.onChange = onChange;
   }

   public MerchantOffers getOffers() {
      return this.offers;
   }

   public MerchantOffer addOffer(MerchantOffer offer) {
      this.offers.add(offer);
      this.onChange.run();
      return offer;
   }

   public void removeOffer(int index) {
      if (index >= 0 && index < this.offers.size()) {
         this.offers.remove(index);
         this.onChange.run();
      }
   }

   public void updateOffer(int index, MerchantOffer offer) {
      if (index >= 0 && index < this.offers.size()) {
         this.offers.set(index, offer);
         this.onChange.run();
      }
   }

   public void setTradingPlayer(@Nullable Player player) {
      this.tradingPlayer = player;
   }

   @Nullable
   public Player getTradingPlayer() {
      return this.tradingPlayer;
   }

   public void overrideOffers(MerchantOffers offers) {
   }

   public void notifyTrade(MerchantOffer offer) {
   }

   public void notifyTradeUpdated(ItemStack stack) {
   }

   public int getVillagerXp() {
      return 0;
   }

   public void overrideXp(int xp) {
   }

   public boolean showProgressBar() {
      return false;
   }

   public SoundEvent getNotifyTradeSound() {
      return SoundEvents.VILLAGER_YES;
   }

   public boolean isClientSide() {
      return false;
   }
}
