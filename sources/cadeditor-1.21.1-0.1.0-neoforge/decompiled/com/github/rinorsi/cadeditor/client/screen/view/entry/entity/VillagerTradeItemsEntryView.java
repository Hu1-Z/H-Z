package com.github.rinorsi.cadeditor.client.screen.view.entry.entity;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.node.builder.HBoxBuilder;
import com.github.franckyi.guapi.api.util.Align;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.MutableComponent;

public class VillagerTradeItemsEntryView extends EntryView {
   private static final int SECTION_SPACING = 20;
   private static final int ROW_SPACING = 5;
   private static final int CONTENT_PADDING = 5;
   public static final int ENTRY_HEIGHT = 210;
   private static final int BUTTON_GROUP_WIDTH = 120;
   private static final int NAME_LABEL_WIDTH = 100;
   private static final int ROW_HEIGHT = 24;
   private Label tradeTitleLabel;
   private ItemView primaryItemView;
   private Label primaryItemNameLabel;
   private TexturedButton primaryChooseButton;
   private TexturedButton primaryEditButton;
   private TexturedButton primarySnbtButton;
   private TexturedButton primaryClearButton;
   private TexturedButton primaryVaultButton;
   private ItemView secondaryItemView;
   private Label secondaryItemNameLabel;
   private TexturedButton secondaryChooseButton;
   private TexturedButton secondaryEditButton;
   private TexturedButton secondarySnbtButton;
   private TexturedButton secondaryClearButton;
   private TexturedButton secondaryVaultButton;
   private ItemView resultItemView;
   private Label resultItemNameLabel;
   private TexturedButton resultChooseButton;
   private TexturedButton resultEditButton;
   private TexturedButton resultSnbtButton;
   private TexturedButton resultClearButton;
   private TexturedButton resultVaultButton;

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
      return GuapiHelper.vBox(
         root -> {
            root.add(this.tradeTitleLabel = GuapiHelper.label().prefWidth(0));
            root.add(
               this.createItemSection(
                  ModTexts.TRADE_INPUT_PRIMARY.copy(),
                  () -> this.primaryItemView = GuapiHelper.itemView().prefWidth(24).prefHeight(24).drawDecorations(),
                  () -> this.primaryItemNameLabel = GuapiHelper.label().prefWidth(0),
                  buttons -> {
                     buttons.add(this.primaryVaultButton = GuapiHelper.texturedButton(ModTextures.PASTE, 16, 16, false).tooltip(ModTexts.LOAD_VAULT));
                     buttons.add(this.primaryChooseButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.CHOOSE_ITEM));
                     buttons.add(this.primaryEditButton = GuapiHelper.texturedButton(ModTextures.EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_EDITOR));
                     buttons.add(this.primarySnbtButton = GuapiHelper.texturedButton(ModTextures.SNBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_SNBT_EDITOR));
                     buttons.add(this.primaryClearButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE));
                  }
               )
            );
            root.add(
               this.createItemSection(
                  ModTexts.TRADE_INPUT_SECONDARY.copy(),
                  () -> this.secondaryItemView = GuapiHelper.itemView().prefWidth(24).prefHeight(24).drawDecorations(),
                  () -> this.secondaryItemNameLabel = GuapiHelper.label().prefWidth(0),
                  buttons -> {
                     buttons.add(this.secondaryVaultButton = GuapiHelper.texturedButton(ModTextures.PASTE, 16, 16, false).tooltip(ModTexts.LOAD_VAULT));
                     buttons.add(this.secondaryChooseButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.CHOOSE_ITEM));
                     buttons.add(this.secondaryEditButton = GuapiHelper.texturedButton(ModTextures.EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_EDITOR));
                     buttons.add(
                        this.secondarySnbtButton = GuapiHelper.texturedButton(ModTextures.SNBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_SNBT_EDITOR)
                     );
                     buttons.add(this.secondaryClearButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE));
                  }
               )
            );
            root.add(
               this.createItemSection(
                  ModTexts.TRADE_OUTPUT.copy(),
                  () -> this.resultItemView = GuapiHelper.itemView().prefWidth(24).prefHeight(24).drawDecorations(),
                  () -> this.resultItemNameLabel = GuapiHelper.label().prefWidth(0),
                  buttons -> {
                     buttons.add(this.resultVaultButton = GuapiHelper.texturedButton(ModTextures.PASTE, 16, 16, false).tooltip(ModTexts.LOAD_VAULT));
                     buttons.add(this.resultChooseButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.CHOOSE_ITEM));
                     buttons.add(this.resultEditButton = GuapiHelper.texturedButton(ModTextures.EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_EDITOR));
                     buttons.add(this.resultSnbtButton = GuapiHelper.texturedButton(ModTextures.SNBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_SNBT_EDITOR));
                     buttons.add(this.resultClearButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE));
                  }
               )
            );
            root.spacing(20).padding(5);
         }
      );
   }

   private Node createItemSection(
      MutableComponent title, Supplier<ItemView> itemViewFactory, Supplier<Label> nameLabelFactory, Consumer<HBoxBuilder> buttonsBuilder
   ) {
      return GuapiHelper.vBox(section -> {
         section.add(GuapiHelper.label(title).prefWidth(0));
         section.add(GuapiHelper.hBox(row -> {
            row.add(itemViewFactory.get());
            Label nameLabel = nameLabelFactory.get();
            nameLabel.setPrefWidth(100);
            nameLabel.setMaxWidth(100);
            row.add(nameLabel, 0);
            row.add(GuapiHelper.hBox(), 1);
            row.add(GuapiHelper.hBox(buttonRow -> {
               buttonsBuilder.accept(buttonRow);
               buttonRow.spacing(2).align(Align.CENTER_RIGHT);
            }).prefWidth(120).padding(0, 0, 0, 8));
            row.spacing(5).align(GuapiHelper.CENTER_LEFT);
            row.prefHeight(24);
         }));
         section.spacing(5);
      });
   }

   public Label getTradeTitleLabel() {
      return this.tradeTitleLabel;
   }

   public ItemView getPrimaryItemView() {
      return this.primaryItemView;
   }

   public Label getPrimaryItemNameLabel() {
      return this.primaryItemNameLabel;
   }

   public TexturedButton getPrimaryChooseButton() {
      return this.primaryChooseButton;
   }

   public TexturedButton getPrimaryEditButton() {
      return this.primaryEditButton;
   }

   public TexturedButton getPrimarySnbtButton() {
      return this.primarySnbtButton;
   }

   public TexturedButton getPrimaryClearButton() {
      return this.primaryClearButton;
   }

   public TexturedButton getPrimaryVaultButton() {
      return this.primaryVaultButton;
   }

   public ItemView getSecondaryItemView() {
      return this.secondaryItemView;
   }

   public Label getSecondaryItemNameLabel() {
      return this.secondaryItemNameLabel;
   }

   public TexturedButton getSecondaryChooseButton() {
      return this.secondaryChooseButton;
   }

   public TexturedButton getSecondaryEditButton() {
      return this.secondaryEditButton;
   }

   public TexturedButton getSecondarySnbtButton() {
      return this.secondarySnbtButton;
   }

   public TexturedButton getSecondaryClearButton() {
      return this.secondaryClearButton;
   }

   public TexturedButton getSecondaryVaultButton() {
      return this.secondaryVaultButton;
   }

   public ItemView getResultItemView() {
      return this.resultItemView;
   }

   public Label getResultItemNameLabel() {
      return this.resultItemNameLabel;
   }

   public TexturedButton getResultChooseButton() {
      return this.resultChooseButton;
   }

   public TexturedButton getResultEditButton() {
      return this.resultEditButton;
   }

   public TexturedButton getResultSnbtButton() {
      return this.resultSnbtButton;
   }

   public TexturedButton getResultClearButton() {
      return this.resultClearButton;
   }

   public TexturedButton getResultVaultButton() {
      return this.resultVaultButton;
   }
}
