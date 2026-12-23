package top.cnpcplus.villagertrade;

import bin.cnpcplus.mixin.villagertrade.MerchantContainerAccessor;
import bin.cnpcplus.mixin.villagertrade.MerchantMenuAccessor;
import java.util.Optional;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.slf4j.LoggerFactory;
import top.cnpcplus.roles.TradeData;

public class EditableMerchantMenu extends MerchantMenu {
   private final Merchant merchant;
   private final Runnable onChange;
   private boolean syncing = false;
   public int entryClickIndex = -1;

   public EditableMerchantMenu(int containerId, Inventory playerInventory, Merchant merchant, Runnable onChange) {
      super(containerId, playerInventory, merchant);
      this.merchant = merchant;
      this.onChange = onChange;
   }

   public int takeEntryClick() {
      int i = this.entryClickIndex;
      this.entryClickIndex = -1;
      return i;
   }

   public void broadcastChanges() {
   }

   public void sendAllDataToRemote() {
   }

   public void tryMoveItems(int index) {
      if (EditMode.active) {
         this.entryClickIndex = index;
      } else {
         super.tryMoveItems(index);
      }
   }

   public void clicked(int slotId, int button, ClickType clickType, Player player) {
      if (clickType != ClickType.QUICK_MOVE) {
         super.clicked(slotId, button, clickType, player);
      }
   }

   public void syncFromSlots(int idx) {
      if (!this.syncing) {
         this.syncing = true;

         try {
            MerchantContainer container = ((MerchantMenuAccessor)this).getTradeContainer();
            MerchantOffers offers = this.merchant.getOffers();
            if (idx >= 0 && idx < offers.size()) {
               MerchantOffer old = (MerchantOffer)offers.get(idx);
               ItemStack costA = container.getItem(0).copy();
               ItemStack costB = container.getItem(1).copy();
               ItemStack result = container.getItem(2).copy();
               MerchantOffer newOffer = new MerchantOffer(
                  TradeData.cost(costA),
                  costB.isEmpty() ? Optional.empty() : Optional.of(TradeData.cost(costB)),
                  result,
                  old.getMaxUses(),
                  old.getXp(),
                  old.getPriceMultiplier()
               );
               offers.set(idx, newOffer);
               if (this.onChange != null) {
                  this.onChange.run();
               }
            } else {
               LoggerFactory.getLogger("cnpcplus").debug("[vt] sync skip idx={} offers={}", idx, offers.size());
            }
         } finally {
            this.syncing = false;
         }
      }
   }

   public void loadOfferToSlots(int index) {
      if (!this.syncing) {
         this.syncing = true;

         try {
            MerchantContainer container = ((MerchantMenuAccessor)this).getTradeContainer();
            MerchantOffers offers = this.merchant.getOffers();
            if (index >= 0 && index < offers.size()) {
               MerchantOffer offer = (MerchantOffer)offers.get(index);
               container.setItem(0, offer.getCostA().copy());
               container.setItem(1, offer.getCostB().copy());
               container.setItem(2, offer.getResult().copy());
               ((MerchantContainerAccessor)container).setSelectionHint(index);
            }
         } finally {
            this.syncing = false;
         }
      }
   }
}
