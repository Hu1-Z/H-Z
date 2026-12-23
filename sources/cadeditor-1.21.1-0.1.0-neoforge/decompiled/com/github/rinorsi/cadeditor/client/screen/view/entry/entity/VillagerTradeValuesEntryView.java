package com.github.rinorsi.cadeditor.client.screen.view.entry.entity;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.util.Align;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.function.Supplier;
import net.minecraft.network.chat.MutableComponent;

public class VillagerTradeValuesEntryView extends EntryView {
   private static final int SECTION_SPACING = 3;
   private static final int ROW_SPACING = 5;
   private static final int CONTENT_PADDING = 5;
   public static final int ENTRY_HEIGHT = 210;
   private static final int LABEL_WIDTH = 110;
   private static final int FIELD_WIDTH = 150;
   private static final int ROW_HEIGHT = 24;
   private Label tradeTitleLabel;
   private TextField maxUsesField;
   private TextField usesField;
   private TextField demandField;
   private TextField specialPriceField;
   private TextField priceMultiplierField;
   private CheckBox rewardExpBox;
   private TextField xpField;

   @Override
   public void build() {
      super.build();
      this.getRoot().setAlignment(Align.TOP_LEFT);
      this.getRoot().setSpacing(4);
      this.getRoot().setMinHeight(210);
      this.getRoot().setPrefHeight(210);
      this.getRoot().setMaxHeight(210);
      this.getRight().setAlignment(Align.TOP_RIGHT);
   }

   @Override
   protected Node createContent() {
      return GuapiHelper.vBox(root -> {
         root.add(this.tradeTitleLabel = GuapiHelper.label().prefWidth(0));
         root.add(this.createNumberRow(ModTexts.TRADE_MAX_USES.copy(), () -> this.maxUsesField = GuapiHelper.textField().prefWidth(150)));
         root.add(this.createNumberRow(ModTexts.TRADE_USES.copy(), () -> this.usesField = GuapiHelper.textField().prefWidth(150)));
         root.add(this.createNumberRow(ModTexts.TRADE_DEMAND.copy(), () -> this.demandField = GuapiHelper.textField().prefWidth(150)));
         root.add(this.createNumberRow(ModTexts.TRADE_SPECIAL_PRICE.copy(), () -> this.specialPriceField = GuapiHelper.textField().prefWidth(150)));
         root.add(this.createNumberRow(ModTexts.TRADE_PRICE_MULTIPLIER.copy(), () -> this.priceMultiplierField = GuapiHelper.textField().prefWidth(150)));
         root.add(this.createToggleRow(ModTexts.TRADE_REWARD_EXP.copy(), () -> this.rewardExpBox = GuapiHelper.checkBox("")));
         root.add(this.createNumberRow(ModTexts.TRADE_XP.copy(), () -> this.xpField = GuapiHelper.textField().prefWidth(150)));
         root.spacing(3).padding(5);
      });
   }

   private Node createNumberRow(MutableComponent labelText, Supplier<TextField> fieldFactory) {
      return GuapiHelper.hBox(row -> {
         row.add(GuapiHelper.label(labelText).prefWidth(110));
         row.add(fieldFactory.get());
         row.spacing(5).align(GuapiHelper.CENTER_LEFT);
         row.prefHeight(24);
         row.setMinHeight(24);
      });
   }

   private Node createToggleRow(MutableComponent labelText, Supplier<Node> controlFactory) {
      return GuapiHelper.hBox(row -> {
         row.add(GuapiHelper.label(labelText).prefWidth(110));
         row.add(controlFactory.get());
         row.spacing(5).align(GuapiHelper.CENTER_LEFT);
         row.prefHeight(24);
         row.setMinHeight(24);
      });
   }

   public Label getTradeTitleLabel() {
      return this.tradeTitleLabel;
   }

   public TextField getMaxUsesField() {
      return this.maxUsesField;
   }

   public TextField getUsesField() {
      return this.usesField;
   }

   public TextField getDemandField() {
      return this.demandField;
   }

   public TextField getSpecialPriceField() {
      return this.specialPriceField;
   }

   public TextField getPriceMultiplierField() {
      return this.priceMultiplierField;
   }

   public CheckBox getRewardExpBox() {
      return this.rewardExpBox;
   }

   public TextField getXpField() {
      return this.xpField;
   }
}
