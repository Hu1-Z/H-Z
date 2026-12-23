package com.github.rinorsi.cadeditor.client.screen.model.category.entity;

import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.AddListEntryEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTradeEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTradeItemsEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTradeValuesEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.MutableComponent;

public class EntityVillagerTradeCategoryModel extends EntityCategoryModel {
   private static final String OFFERS_TAG = "Offers";
   private static final String RECIPES_TAG = "Recipes";
   private int tradeListStartIndex = -1;
   private CompoundTag offersExtra = new CompoundTag();
   private final List<VillagerTradeEntryModel> tradeEntries = new ArrayList<>();

   public EntityVillagerTradeCategoryModel(EntityEditorModel editor) {
      super(ModTexts.VILLAGER_TRADES, editor);
   }

   @Override
   protected void setupEntries() {
      this.tradeListStartIndex = 0;
      this.tradeEntries.clear();
      CompoundTag data = this.getData();
      CompoundTag offers = data.contains("Offers", 10) ? data.getCompound("Offers").copy() : new CompoundTag();
      this.offersExtra = offers.copy();
      this.offersExtra.remove("Recipes");
      ListTag recipes = offers.contains("Recipes", 9) ? offers.getList("Recipes", 10) : new ListTag();

      for (int i = 0; i < recipes.size(); i++) {
         VillagerTradeEntryModel trade = new VillagerTradeEntryModel(this, recipes.getCompound(i));
         this.tradeEntries.add(trade);
         this.appendTradeEntries(trade);
      }
   }

   @Override
   public int getEntryListStart() {
      return this.tradeListStartIndex;
   }

   @Override
   protected boolean canAddEntryInList() {
      return true;
   }

   @Override
   protected MutableComponent getAddListEntryButtonTooltip() {
      return ModTexts.TRADE_ADD;
   }

   @Override
   public int getEntryHeight() {
      return 210;
   }

   @Override
   public void apply() {
      super.apply();
      this.writeOffers();
   }

   @Override
   public void addEntryInList() {
      VillagerTradeEntryModel trade = new VillagerTradeEntryModel(this, null);
      this.tradeEntries.add(trade);
      this.insertTradeEntries(this.tradeEntries.size() - 1, trade);
      this.updateEntryListIndexes();
   }

   @Override
   public void moveEntryUp(int index) {
      if (index > 0 && index < this.tradeEntries.size()) {
         this.swapTrades(index, index - 1);
      }
   }

   @Override
   public void moveEntryDown(int index) {
      if (index >= 0 && index < this.tradeEntries.size() - 1) {
         this.swapTrades(index, index + 1);
      }
   }

   @Override
   public void deleteEntry(int index) {
      if (index >= 0 && index < this.tradeEntries.size()) {
         int baseIndex = this.getTradeItemsIndex(index);
         this.getEntries().remove(baseIndex + 1);
         this.getEntries().remove(baseIndex);
         this.tradeEntries.remove(index);
         this.updateEntryListIndexes();
      }
   }

   @Override
   public void updateEntryListIndexes() {
      int size = this.tradeEntries.size();
      int entryCount = this.getEntries().size();

      for (int i = 0; i < size; i++) {
         VillagerTradeEntryModel trade = this.tradeEntries.get(i);
         trade.setListSize(size);
         trade.setListIndex(i);
         int baseIndex = this.getTradeItemsIndex(i);
         if (entryCount <= baseIndex + 1) {
            return;
         }

         EntryModel itemsEntry = this.getEntries().get(baseIndex);
         EntryModel valuesEntry = this.getEntries().get(baseIndex + 1);
         itemsEntry.setListSize(size);
         itemsEntry.setListIndex(i);
         valuesEntry.setListSize(size);
         valuesEntry.setListIndex(i);
      }
   }

   private void writeOffers() {
      ListTag recipeList = new ListTag();

      for (VillagerTradeEntryModel trade : this.tradeEntries) {
         if (!trade.getResultItem().isEmpty() && trade.isValid()) {
            recipeList.add(trade.toCompoundTag());
         }
      }

      if (recipeList.isEmpty() && this.offersExtra.isEmpty()) {
         this.getData().remove("Offers");
      } else {
         CompoundTag offers = this.offersExtra.copy();
         if (!recipeList.isEmpty()) {
            offers.put("Recipes", recipeList);
         } else {
            offers.remove("Recipes");
         }

         this.getData().put("Offers", offers);
      }
   }

   private void appendTradeEntries(VillagerTradeEntryModel trade) {
      this.getEntries().add(new VillagerTradeItemsEntryModel(trade));
      this.getEntries().add(new VillagerTradeValuesEntryModel(trade));
   }

   private void insertTradeEntries(int tradeIndex, VillagerTradeEntryModel trade) {
      int baseIndex = this.getTradeItemsIndex(tradeIndex);
      int size = this.getEntries().size();
      if (this.canAddEntryInList() && size > 0) {
         EntryModel last = this.getEntries().get(size - 1);
         if (last instanceof AddListEntryEntryModel && baseIndex >= size - 1) {
            baseIndex = size - 1;
         }
      }

      this.getEntries().add(baseIndex, new VillagerTradeItemsEntryModel(trade));
      this.getEntries().add(baseIndex + 1, new VillagerTradeValuesEntryModel(trade));
   }

   private void swapTrades(int from, int to) {
      if (from != to) {
         EntryModel fromItems = this.getEntries().get(this.getTradeItemsIndex(from));
         EntryModel fromValues = this.getEntries().get(this.getTradeItemsIndex(from) + 1);
         EntryModel toItems = this.getEntries().get(this.getTradeItemsIndex(to));
         EntryModel toValues = this.getEntries().get(this.getTradeItemsIndex(to) + 1);
         this.getEntries().set(this.getTradeItemsIndex(from), toItems);
         this.getEntries().set(this.getTradeItemsIndex(from) + 1, toValues);
         this.getEntries().set(this.getTradeItemsIndex(to), fromItems);
         this.getEntries().set(this.getTradeItemsIndex(to) + 1, fromValues);
         VillagerTradeEntryModel tradeFrom = this.tradeEntries.get(from);
         this.tradeEntries.set(from, this.tradeEntries.get(to));
         this.tradeEntries.set(to, tradeFrom);
         this.updateEntryListIndexes();
      }
   }

   private int getTradeItemsIndex(int tradeIndex) {
      return this.tradeListStartIndex + tradeIndex * 2;
   }
}
