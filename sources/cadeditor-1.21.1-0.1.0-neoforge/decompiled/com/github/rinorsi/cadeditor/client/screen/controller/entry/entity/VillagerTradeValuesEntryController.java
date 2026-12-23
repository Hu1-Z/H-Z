package com.github.rinorsi.cadeditor.client.screen.controller.entry.entity;

import com.github.franckyi.guapi.api.node.TextField;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTradeEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTradeValuesEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.entity.VillagerTradeValuesEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.function.Consumer;

public class VillagerTradeValuesEntryController extends EntryController<VillagerTradeValuesEntryModel, VillagerTradeValuesEntryView> {
   private final DecimalFormat floatFormat = new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.ROOT));
   private final VillagerTradeEntryModel tradeModel;

   public VillagerTradeValuesEntryController(VillagerTradeValuesEntryModel model, VillagerTradeValuesEntryView view) {
      super(model, view);
      this.tradeModel = model.getTradeModel();
   }

   @Override
   public void bind() {
      super.bind();
      this.view.setListButtonsVisible(false);
      this.updateTitle(this.model.getListIndex());
      this.model.listIndexProperty().addListener(value -> {
         this.view.setListButtonsVisible(false);
         this.updateTitle(value);
      });
      this.configureIntegerField(this.view.getMaxUsesField(), this.tradeModel::setMaxUses, 1);
      this.configureIntegerField(this.view.getUsesField(), this.tradeModel::setUses, 0);
      this.configureIntegerField(this.view.getDemandField(), this.tradeModel::setDemand, null);
      this.configureIntegerField(this.view.getSpecialPriceField(), this.tradeModel::setSpecialPrice, null);
      this.configureFloatField(this.view.getPriceMultiplierField(), this.tradeModel::setPriceMultiplier);
      this.configureIntegerField(this.view.getXpField(), this.tradeModel::setXp, 0);
      this.tradeModel.maxUsesProperty().addListener(value -> this.syncIntegerField(this.view.getMaxUsesField(), value));
      this.tradeModel.usesProperty().addListener(value -> this.syncIntegerField(this.view.getUsesField(), value));
      this.tradeModel.demandProperty().addListener(value -> this.syncIntegerField(this.view.getDemandField(), value));
      this.tradeModel.specialPriceProperty().addListener(value -> this.syncIntegerField(this.view.getSpecialPriceField(), value));
      this.tradeModel.priceMultiplierProperty().addListener(value -> this.syncFloatField(this.view.getPriceMultiplierField(), value));
      this.tradeModel.xpProperty().addListener(value -> this.syncIntegerField(this.view.getXpField(), value));
      this.view.getRewardExpBox().checkedProperty().bindBidirectional(this.tradeModel.rewardExpProperty());
      this.refreshFieldTexts();
      this.updateEditorValidity();
   }

   private void updateTitle(int index) {
      this.view.getTradeTitleLabel().setLabel(ModTexts.trade(index + 1));
   }

   private void configureIntegerField(TextField field, Consumer<Integer> consumer, Integer minValue) {
      field.setValidator(text -> {
         try {
            int value = Integer.parseInt(text);
            return minValue == null || value >= minValue;
         } catch (NumberFormatException ex) {
            return false;
         }
      });
      field.textProperty().addListener(text -> {
         if (field.isValid()) {
            consumer.accept(Integer.parseInt(text));
         }

         this.updateEditorValidity();
      });
   }

   private void configureFloatField(TextField field, Consumer<Float> consumer) {
      field.setValidator(text -> {
         try {
            Float.parseFloat(text);
            return true;
         } catch (NumberFormatException ex) {
            return false;
         }
      });
      field.textProperty().addListener(text -> {
         if (field.isValid()) {
            consumer.accept(Float.parseFloat(text));
         }

         this.updateEditorValidity();
      });
   }

   private void refreshFieldTexts() {
      this.view.getMaxUsesField().setText(Integer.toString(this.tradeModel.getMaxUses()));
      this.view.getUsesField().setText(Integer.toString(this.tradeModel.getUses()));
      this.view.getDemandField().setText(Integer.toString(this.tradeModel.getDemand()));
      this.view.getSpecialPriceField().setText(Integer.toString(this.tradeModel.getSpecialPrice()));
      this.view.getPriceMultiplierField().setText(this.floatFormat.format(this.tradeModel.getPriceMultiplier()));
      this.view.getXpField().setText(Integer.toString(this.tradeModel.getXp()));
   }

   private void syncIntegerField(TextField field, int value) {
      String text = Integer.toString(value);
      if (!text.equals(field.getText())) {
         field.setText(text);
      }
   }

   private void syncFloatField(TextField field, Float value) {
      String text = this.floatFormat.format(value == null ? 0.0 : value.floatValue());
      if (!text.equals(field.getText())) {
         field.setText(text);
      }
   }

   private void updateEditorValidity() {
      boolean fieldsValid = this.view.getMaxUsesField().isValid()
         && this.view.getUsesField().isValid()
         && this.view.getDemandField().isValid()
         && this.view.getSpecialPriceField().isValid()
         && this.view.getPriceMultiplierField().isValid()
         && this.view.getXpField().isValid();
      this.tradeModel.setEditorFieldsValid(fieldsValid);
   }

   @Override
   protected void resetModel() {
      super.resetModel();
      this.refreshFieldTexts();
      this.updateEditorValidity();
      this.view.setListButtonsVisible(false);
   }
}
