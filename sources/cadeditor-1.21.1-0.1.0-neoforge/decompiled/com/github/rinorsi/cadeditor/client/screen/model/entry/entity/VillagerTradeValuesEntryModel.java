package com.github.rinorsi.cadeditor.client.screen.model.entry.entity;

import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;

public class VillagerTradeValuesEntryModel extends EntryModel {
   private final VillagerTradeEntryModel tradeModel;

   public VillagerTradeValuesEntryModel(VillagerTradeEntryModel tradeModel) {
      super(tradeModel.getCategory());
      this.tradeModel = tradeModel;
      super.setValid(tradeModel.isValid());
      tradeModel.validProperty().addListener(this::syncValidFromTrade);
   }

   public VillagerTradeEntryModel getTradeModel() {
      return this.tradeModel;
   }

   @Override
   public void apply() {
      this.tradeModel.apply();
   }

   @Override
   public void reset() {
      this.tradeModel.reset();
   }

   @Override
   public boolean isResetable() {
      return this.tradeModel.isResetable();
   }

   @Override
   public boolean isDeletable() {
      return this.tradeModel.isDeletable();
   }

   @Override
   public void setListIndex(int value) {
      super.setListIndex(value);
      this.tradeModel.setListIndex(value);
   }

   @Override
   public void setListSize(int value) {
      super.setListSize(value);
      this.tradeModel.setListSize(value);
   }

   @Override
   public void setValid(boolean value) {
      this.tradeModel.setValid(value);
      super.setValid(value);
   }

   private void syncValidFromTrade(boolean value) {
      super.setValid(value);
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.VILLAGER_TRADE_VALUES;
   }
}
