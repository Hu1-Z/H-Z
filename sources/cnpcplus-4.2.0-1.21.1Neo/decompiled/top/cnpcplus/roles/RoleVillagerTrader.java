package top.cnpcplus.roles;

import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleInterface;
import org.jetbrains.annotations.Nullable;
import top.cnpcplus.villagertrade.TradeDataStore;

public class RoleVillagerTrader extends RoleInterface {
   public int tradeListId = 0;
   private List<TradeData> cache = null;

   public RoleVillagerTrader(EntityNPCInterface npc) {
      super(npc);
      if (npc.level() != null && !npc.level().isClientSide && TradeDataStore.isReady()) {
         this.tradeListId = TradeDataStore.nextId();
      }
   }

   public List<TradeData> getTrades() {
      if (this.npc.level().isClientSide) {
         if (this.cache == null) {
            this.cache = TradeDataStore.loadClient(this.npc.level().registryAccess(), this.tradeListId);
         }

         return this.cache;
      } else {
         if (this.tradeListId <= 0 && TradeDataStore.isReady()) {
            this.tradeListId = TradeDataStore.nextId();
         }

         return TradeDataStore.load(this.npc.level().registryAccess(), this.tradeListId);
      }
   }

   public void saveTrades(List<TradeData> trades) {
      this.cache = trades;
      RegistryAccess registries = this.npc.level().registryAccess();
      if (this.npc.level().isClientSide) {
         TradeDataStore.updateClientCache(this.tradeListId, TradeDataStore.encodeTrades(registries, trades));
      } else {
         if (this.tradeListId <= 0 && TradeDataStore.isReady()) {
            this.tradeListId = TradeDataStore.nextId();
         }

         TradeDataStore.save(registries, this.tradeListId, trades);
      }
   }

   public MerchantOffers buildOffers() {
      MerchantOffers offers = new MerchantOffers();
      List<TradeData> trades = this.getTrades();
      boolean dirty = false;

      for (int i = 0; i < trades.size(); i++) {
         TradeData t = trades.get(i);
         if (!t.output.isEmpty()) {
            int maxU = t.limitEnabled ? Math.max(1, t.limitCount) : t.maxUses;
            int uses = t.uses;
            if (t.limitEnabled && uses >= maxU && t.refreshInterval > 0.0) {
               if (t.limitResetAt <= 0L) {
                  t.limitResetAt = System.currentTimeMillis() + (long)(t.refreshInterval * 1000.0);
                  dirty = true;
               } else if (System.currentTimeMillis() >= t.limitResetAt) {
                  uses = 0;
                  t.uses = 0;
                  t.limitResetAt = 0L;
                  dirty = true;
               }
            }

            MerchantOffer offer = t.toOffer(uses, maxU);
            offers.add(offer);
         }
      }

      if (dirty) {
         this.saveTrades(trades);
      }

      return offers;
   }

   public void onTradeConsumed(int nonEmptyIdx, MerchantOffer offer) {
      if (this.npc != null && !this.npc.level().isClientSide) {
         List<TradeData> trades = this.getTrades();
         int seen = -1;

         for (int i = 0; i < trades.size(); i++) {
            if (!trades.get(i).output.isEmpty()) {
               if (++seen == nonEmptyIdx) {
                  TradeData t = trades.get(i);
                  if (!t.limitEnabled) {
                     return;
                  }

                  t.uses = offer.getUses();
                  int maxU = Math.max(1, t.limitCount);
                  if (t.uses >= maxU && t.refreshInterval > 0.0) {
                     t.limitResetAt = System.currentTimeMillis() + (long)(t.refreshInterval * 1000.0);
                  } else if (t.uses < maxU) {
                     t.limitResetAt = 0L;
                  }

                  this.saveTrades(trades);
                  return;
               }
            }
         }
      }
   }

   public CompoundTag save(CompoundTag compound) {
      compound.putInt("TradeListId", this.tradeListId);
      return compound;
   }

   public void load(CompoundTag compound) {
      if (compound.contains("TradeListId")) {
         this.tradeListId = compound.getInt("TradeListId");
         TradeDataStore.reserve(this.tradeListId);
         this.cache = null;
      }

      if (this.npc.level().isClientSide && compound.contains("CNPCPlusVillagerTrades", 10)) {
         TradeDataStore.updateClientCache(this.tradeListId, compound.getCompound("CNPCPlusVillagerTrades").copy());
         this.cache = null;
      }
   }

   public void interact(Player player) {
      if (this.npc != null && !this.npc.level().isClientSide) {
         MerchantOffers offers = this.buildOffers();
         RoleVillagerTrader.SimpleMerchant merchant = new RoleVillagerTrader.SimpleMerchant(this, offers);
         merchant.setTradingPlayer(player);
         merchant.openTradingScreen(player, this.npc.getName(), 0);
      }
   }

   public int getType() {
      return 8;
   }

   private static class SimpleMerchant implements Merchant {
      private final MerchantOffers offers;
      private final RoleVillagerTrader owner;
      @Nullable
      private Player tradingPlayer;

      SimpleMerchant(RoleVillagerTrader owner, MerchantOffers offers) {
         this.owner = owner;
         this.offers = offers;
      }

      public void setTradingPlayer(@Nullable Player player) {
         this.tradingPlayer = player;
      }

      @Nullable
      public Player getTradingPlayer() {
         return this.tradingPlayer;
      }

      public MerchantOffers getOffers() {
         return this.offers;
      }

      public void overrideOffers(MerchantOffers offers) {
      }

      public void notifyTrade(MerchantOffer offer) {
         offer.increaseUses();
         int nonEmptyIdx = this.offers.indexOf(offer);
         if (nonEmptyIdx >= 0) {
            this.owner.onTradeConsumed(nonEmptyIdx, offer);
         }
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
}
