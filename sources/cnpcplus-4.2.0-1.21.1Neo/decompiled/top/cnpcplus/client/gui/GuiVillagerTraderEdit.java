package top.cnpcplus.client.gui;

import bin.cnpcplus.mixin.villagertrade.MerchantMenuAccessor;
import bin.cnpcplus.mixin.villagertrade.MerchantScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketNpcRoleSave;
import org.slf4j.LoggerFactory;
import top.cnpcplus.roles.RoleVillagerTrader;
import top.cnpcplus.roles.TradeData;
import top.cnpcplus.villagertrade.EditMode;
import top.cnpcplus.villagertrade.EditableMerchant;
import top.cnpcplus.villagertrade.EditableMerchantMenu;
import top.cnpcplus.villagertrade.TradeDataStore;
import top.cnpcplus.villagertrade.network.PacketEditInventoryCommit;

public class GuiVillagerTraderEdit extends MerchantScreen {
   private final EntityNPCInterface npc;
   private final RoleVillagerTrader role;
   private final EditableMerchant merchant;
   private final EditableMerchantMenu merchantMenu;
   private final List<TradeData> trades;
   private Button btnAdd;
   private Button btnDelete;
   private Button btnLimit;
   private Button btnNameOnly;
   private EditBox limitCountBox;
   private EditBox refreshTimeBox;
   private int lastShopItem = -1;
   private ItemStack[] invSnapshot;

   public GuiVillagerTraderEdit(EntityNPCInterface npc, EditableMerchantMenu menu, Inventory inv, Component title, EditableMerchant merchant) {
      super(menu, inv, title);
      this.npc = npc;
      this.role = (RoleVillagerTrader)npc.role;
      this.merchantMenu = menu;
      this.trades = this.role.getTrades();
      this.merchant = merchant;
      this.takeSnapshot();
   }

   protected void slotClicked(Slot slot, int slotId, int button, ClickType clickType) {
      int id = slot != null ? slot.index : slotId;
      ItemStack[] before = this.tradeSlotSnapshot();
      this.merchantMenu.clicked(id, button, clickType, Minecraft.getInstance().player);
      if (this.lastShopItem >= 0 && this.lastShopItem < this.merchant.getOffers().size() && this.tradeSlotsChanged(before)) {
         this.merchantMenu.syncFromSlots(this.lastShopItem);
         this.syncTradesFromOffers();
      }
   }

   private ItemStack[] tradeSlotSnapshot() {
      MerchantContainer c = ((MerchantMenuAccessor)this.merchantMenu).getTradeContainer();
      return new ItemStack[]{c.getItem(0).copy(), c.getItem(1).copy(), c.getItem(2).copy()};
   }

   private boolean tradeSlotsChanged(ItemStack[] before) {
      MerchantContainer c = ((MerchantMenuAccessor)this.merchantMenu).getTradeContainer();

      for (int i = 0; i < 3; i++) {
         if (!ItemStack.matches(before[i], c.getItem(i))) {
            return true;
         }
      }

      return false;
   }

   private void takeSnapshot() {
      LocalPlayer lp = Minecraft.getInstance().player;
      if (lp != null) {
         Inventory inv = lp.getInventory();
         this.invSnapshot = new ItemStack[inv.items.size() + inv.armor.size() + inv.offhand.size()];
         int i = 0;

         for (ItemStack s : inv.items) {
            this.invSnapshot[i++] = s.copy();
         }

         for (ItemStack s : inv.armor) {
            this.invSnapshot[i++] = s.copy();
         }

         for (ItemStack s : inv.offhand) {
            this.invSnapshot[i++] = s.copy();
         }
      }
   }

   private void restoreSnapshot() {
      if (this.invSnapshot != null) {
         LocalPlayer lp = Minecraft.getInstance().player;
         if (lp != null) {
            Inventory inv = lp.getInventory();
            int i = 0;

            for (int j = 0; j < inv.items.size(); j++) {
               inv.items.set(j, this.invSnapshot[i++].copy());
            }

            for (int j = 0; j < inv.armor.size(); j++) {
               inv.armor.set(j, this.invSnapshot[i++].copy());
            }

            for (int j = 0; j < inv.offhand.size(); j++) {
               inv.offhand.set(j, this.invSnapshot[i++].copy());
            }

            this.merchantMenu.setCarried(ItemStack.EMPTY);
         }
      }
   }

   protected void init() {
      EditMode.active = true;
      super.init();
      int lx = this.leftPos - 100;
      int ly = this.topPos + 10;
      this.btnAdd = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("cnpcplus.villagertrader.add"), b -> this.onAddTrade()).bounds(lx, ly, 95, 20).build()
      );
      this.btnDelete = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("cnpcplus.villagertrader.delete"), b -> this.onDeleteTrade()).bounds(lx, ly + 25, 95, 20).build()
      );
      this.btnLimit = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("cnpcplus.villagertrader.limit.off"), b -> this.onToggleLimit()).bounds(lx, ly + 50, 95, 20).build()
      );
      this.btnNameOnly = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("cnpcplus.trader.nameonly.off"), b -> this.onToggleNameOnly()).bounds(lx, ly + 95, 95, 20).build()
      );
      this.limitCountBox = new EditBox(this.font, lx, ly + 75, 40, 16, Component.translatable("cnpcplus.villagertrader.limitcount"));
      this.limitCountBox.setMaxLength(4);
      this.limitCountBox.setFilter(s -> s.matches("\\d*"));
      this.limitCountBox.setTooltip(Tooltip.create(Component.translatable("cnpcplus.villagertrader.limitcount.tooltip")));
      this.limitCountBox.setResponder(s -> {
         int idx = this.lastShopItem;
         if (idx >= 0 && idx < this.trades.size()) {
            try {
               this.trades.get(idx).limitCount = Integer.parseInt(s.isEmpty() ? "0" : s);
               this.maybeArmRefresh(this.trades.get(idx));
               this.saveTrades();
            } catch (NumberFormatException var4) {
            }
         }
      });
      this.addRenderableWidget(this.limitCountBox);
      this.refreshTimeBox = new EditBox(this.font, lx + 50, ly + 75, 45, 16, Component.translatable("cnpcplus.villagertrader.refreshsecs"));
      this.refreshTimeBox.setMaxLength(5);
      this.refreshTimeBox.setFilter(s -> s.matches("\\d*"));
      this.refreshTimeBox.setTooltip(Tooltip.create(Component.translatable("cnpcplus.villagertrader.refreshsecs.tooltip")));
      this.refreshTimeBox.setResponder(s -> {
         int idx = this.lastShopItem;
         if (idx >= 0 && idx < this.trades.size()) {
            try {
               this.trades.get(idx).refreshInterval = Float.parseFloat(s.isEmpty() ? "0" : s);
               this.maybeArmRefresh(this.trades.get(idx));
               this.saveTrades();
            } catch (NumberFormatException var4) {
            }
         }
      });
      this.addRenderableWidget(this.refreshTimeBox);
      this.updateButtons();
   }

   public void removed() {
      if (this.lastShopItem >= 0 && this.lastShopItem < this.merchant.getOffers().size()) {
         this.merchantMenu.syncFromSlots(this.lastShopItem);
         this.syncTradesFromOffers();
      }

      EditMode.active = false;
      super.removed();
      LocalPlayer lp = Minecraft.getInstance().player;
      if (lp != null) {
         if (Minecraft.getInstance().hasSingleplayerServer()) {
            ItemStack carried = this.merchantMenu.getCarried();
            if (!carried.isEmpty() && lp.getInventory().add(carried)) {
               this.merchantMenu.setCarried(ItemStack.EMPTY);
            }

            this.commitInventoryChanges();
         } else {
            this.restoreSnapshot();
         }
      }
   }

   private void commitInventoryChanges() {
      if (this.invSnapshot != null) {
         LocalPlayer lp = Minecraft.getInstance().player;
         if (lp != null) {
            Inventory inv = lp.getInventory();
            List<PacketEditInventoryCommit.Entry> changes = new ArrayList<>();
            int i = 0;
            int armorBase = inv.items.size();
            int offhandBase = armorBase + inv.armor.size();

            for (int j = 0; j < inv.items.size(); i++) {
               if (!ItemStack.matches(this.invSnapshot[i], (ItemStack)inv.items.get(j))) {
                  changes.add(new PacketEditInventoryCommit.Entry(i, ((ItemStack)inv.items.get(j)).copy()));
               }

               j++;
            }

            for (int j = 0; j < inv.armor.size(); i++) {
               if (!ItemStack.matches(this.invSnapshot[i], (ItemStack)inv.armor.get(j))) {
                  changes.add(new PacketEditInventoryCommit.Entry(armorBase + j, ((ItemStack)inv.armor.get(j)).copy()));
               }

               j++;
            }

            for (int j = 0; j < inv.offhand.size(); i++) {
               if (!ItemStack.matches(this.invSnapshot[i], (ItemStack)inv.offhand.get(j))) {
                  changes.add(new PacketEditInventoryCommit.Entry(offhandBase + j, ((ItemStack)inv.offhand.get(j)).copy()));
               }

               j++;
            }

            if (!changes.isEmpty()) {
               PacketDistributor.sendToServer(new PacketEditInventoryCommit(changes), new CustomPacketPayload[0]);
            }
         }
      }
   }

   private void saveTrades() {
      this.role.saveTrades(this.trades);
      CompoundTag data = this.role.save(new CompoundTag());
      data.put("CNPCPlusVillagerTrades", TradeDataStore.encodeTrades(this.npc.level().registryAccess(), this.trades));
      Packets.sendServer(new SPacketNpcRoleSave(data));
   }

   private void syncTradesFromOffers() {
      MerchantOffers offers = this.merchant.getOffers();
      int oldSize = this.trades.size();
      List<TradeData> newTrades = new ArrayList<>();

      for (int i = 0; i < offers.size(); i++) {
         MerchantOffer o = (MerchantOffer)offers.get(i);
         TradeData t = new TradeData(o.getCostA().copy(), o.getCostB().copy(), o.getResult().copy(), o.getMaxUses(), o.getXp(), o.getPriceMultiplier());
         if (i < oldSize) {
            TradeData old = this.trades.get(i);
            t.limitEnabled = old.limitEnabled;
            t.limitCount = old.limitCount;
            t.refreshInterval = old.refreshInterval;
            t.uses = old.uses;
            t.limitResetAt = old.limitResetAt;
            t.nameOnly = old.nameOnly;
         }

         newTrades.add(t);
      }

      this.trades.clear();
      this.trades.addAll(newTrades);
      this.saveTrades();
   }

   private void onAddTrade() {
      this.merchant.addOffer(new TradeData().toOffer());
      this.syncTradesFromOffers();
      this.rebuildWidgets();
      int newIdx = this.merchant.getOffers().size() - 1;
      ((MerchantScreenAccessor)this).setShopItem(newIdx);
      this.merchantMenu.loadOfferToSlots(newIdx);
      this.lastShopItem = newIdx;
      this.updateButtons();
   }

   private void onDeleteTrade() {
      int idx = this.lastShopItem;
      if (idx >= 0 && idx < this.merchant.getOffers().size()) {
         this.merchant.removeOffer(idx);
         this.syncTradesFromOffers();
         if (!this.merchant.getOffers().isEmpty()) {
            int newIdx = Math.min(idx, this.merchant.getOffers().size() - 1);
            ((MerchantScreenAccessor)this).setShopItem(newIdx);
            this.merchantMenu.loadOfferToSlots(newIdx);
            this.lastShopItem = newIdx;
         } else {
            ((MerchantScreenAccessor)this).setShopItem(-1);
            this.lastShopItem = -1;
         }

         this.rebuildWidgets();
         this.updateButtons();
      }
   }

   private void onToggleLimit() {
      int idx = this.lastShopItem;
      if (idx >= 0 && idx < this.trades.size()) {
         TradeData t = this.trades.get(idx);
         t.limitEnabled = !t.limitEnabled;
         if (t.limitEnabled) {
            this.maybeArmRefresh(t);
         } else {
            t.uses = 0;
            t.limitResetAt = 0L;
         }

         this.saveTrades();
         this.updateButtons();
      }
   }

   private void maybeArmRefresh(TradeData t) {
      if (t.limitEnabled && t.uses >= Math.max(1, t.limitCount) && t.refreshInterval > 0.0 && t.limitResetAt <= 0L) {
         t.limitResetAt = System.currentTimeMillis() + (long)(t.refreshInterval * 1000.0);
      }
   }

   private void onToggleNameOnly() {
      int idx = this.lastShopItem;
      if (idx >= 0 && idx < this.trades.size()) {
         TradeData t = this.trades.get(idx);
         t.nameOnly = !t.nameOnly;
         this.saveTrades();
         this.updateButtons();
      }
   }

   private int getSelectedTradeIndex() {
      return ((MerchantScreenAccessor)this).getShopItem();
   }

   private void updateButtons() {
      int idx = this.lastShopItem;
      boolean has = idx >= 0 && idx < this.trades.size();
      boolean limitOn = has && this.trades.get(idx).limitEnabled;
      if (this.btnLimit != null) {
         this.btnLimit.active = has;
         if (has) {
            this.btnLimit
               .setMessage(Component.translatable(this.trades.get(idx).limitEnabled ? "cnpcplus.villagertrader.limit.on" : "cnpcplus.villagertrader.limit.off"));
         }
      }

      if (this.btnDelete != null) {
         this.btnDelete.active = has;
      }

      if (this.btnNameOnly != null) {
         this.btnNameOnly.active = has;
         if (has) {
            this.btnNameOnly.setMessage(Component.translatable(this.trades.get(idx).nameOnly ? "cnpcplus.trader.nameonly.on" : "cnpcplus.trader.nameonly.off"));
         }
      }

      if (this.limitCountBox != null) {
         this.limitCountBox.setEditable(limitOn);
         this.limitCountBox.setVisible(limitOn);
         if (limitOn) {
            this.limitCountBox.setValue(String.valueOf(this.trades.get(idx).limitCount));
         }
      }

      if (this.refreshTimeBox != null) {
         this.refreshTimeBox.setEditable(limitOn);
         this.refreshTimeBox.setVisible(limitOn);
         if (limitOn) {
            this.refreshTimeBox.setValue(String.valueOf((int)this.trades.get(idx).refreshInterval));
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      boolean result = super.mouseClicked(mouseX, mouseY, button);
      int clicked = this.merchantMenu.takeEntryClick();
      if (clicked >= 0 && clicked < this.merchant.getOffers().size()) {
         this.merchantMenu.loadOfferToSlots(clicked);
         this.lastShopItem = clicked;
         this.updateButtons();
      }

      return result;
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      boolean result = super.mouseReleased(mouseX, mouseY, button);
      int curIdx = this.getSelectedTradeIndex();
      if (this.lastShopItem >= 0 && curIdx == this.lastShopItem && curIdx < this.merchant.getOffers().size()) {
         this.merchantMenu.syncFromSlots(this.lastShopItem);
         this.syncTradesFromOffers();
      }

      return result;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      boolean r = super.mouseScrolled(mouseX, mouseY, scrollX, delta);
      this.clampScrollOff();
      return r;
   }

   private void clampScrollOff() {
      MerchantScreenAccessor acc = (MerchantScreenAccessor)this;
      int max = Math.max(0, this.merchant.getOffers().size() - 7);
      int so = acc.getScrollOff();
      if (so < 0 || so > max) {
         int fixed = Math.max(0, Math.min(so, max));
         acc.setScrollOff(fixed);
         LoggerFactory.getLogger("cnpcplus").debug("[vt] clamp scrollOff -> {}", fixed);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.clampScrollOff();
      int offerCount = this.merchant.getOffers().size();
      int idx = this.getSelectedTradeIndex();
      if (idx >= offerCount) {
         ((MerchantScreenAccessor)this).setShopItem(offerCount > 0 ? 0 : -1);
      }

      boolean tempFix = false;
      if (idx < 0 && offerCount > 0) {
         ((MerchantScreenAccessor)this).setShopItem(0);
         tempFix = true;
      }

      super.render(graphics, mouseX, mouseY, partialTicks);
      if (tempFix) {
         ((MerchantScreenAccessor)this).setShopItem(-1);
      }

      int lx = this.leftPos - 100;
      int ly = this.topPos + 127;
      if ((this.lastShopItem < 0 || this.lastShopItem >= this.trades.size()) && !this.trades.isEmpty()) {
         graphics.drawString(this.font, I18n.get("cnpcplus.villagertrader.selecthint", new Object[0]), lx, ly, 8421504, false);
      } else if (this.lastShopItem >= 0 && this.lastShopItem < this.trades.size()) {
         TradeData t = this.trades.get(this.lastShopItem);
         if (t.limitEnabled && t.uses >= Math.max(1, t.limitCount) && t.limitResetAt > 0L) {
            long remainMs = t.limitResetAt - System.currentTimeMillis();
            if (remainMs > 0L) {
               graphics.drawString(this.font, I18n.get("cnpcplus.villagertrader.refreshin", new Object[]{(remainMs + 999L) / 1000L}), lx, ly, 16733525, false);
            } else {
               graphics.drawString(this.font, I18n.get("cnpcplus.villagertrader.refreshready", new Object[0]), lx, ly, 5635925, false);
            }
         }
      }
   }
}
