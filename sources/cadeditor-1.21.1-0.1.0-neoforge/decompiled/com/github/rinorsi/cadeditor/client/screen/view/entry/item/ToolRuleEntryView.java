package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.EnumButton;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.util.Predicates;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ToolRuleEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class ToolRuleEntryView extends EntryView {
   private Label ruleLabel;
   private TextField selectionField;
   private TexturedButton selectBlocksButton;
   private TexturedButton selectTagsButton;
   private TexturedButton deleteRuleButton;
   private TextField speedField;
   private EnumButton<ToolRuleEntryModel.DropBehavior> behaviorButton;

   @Override
   protected Node createContent() {
      return GuapiHelper.hBox(
         content -> {
            content.add(this.ruleLabel = GuapiHelper.label().prefWidth(26).prefHeight(16).textAlign(GuapiHelper.CENTER_RIGHT));
            content.add(
               GuapiHelper.hBox(
                  selection -> {
                     selection.add(
                        this.selectionField = GuapiHelper.textField()
                           .prefHeight(16)
                           .prefWidth(0)
                           .minWidth(60)
                           .maxWidth(Integer.MAX_VALUE)
                           .padding(0, 2)
                           .placeholder(ModTexts.gui("tool_rule_blocks_empty")),
                        1
                     );
                     selection.spacing(4).align(GuapiHelper.CENTER_LEFT);
                  }
               ),
               1
            );
            content.add(
               this.speedField = GuapiHelper.textField()
                  .prefWidth(60)
                  .prefHeight(16)
                  .validator(value -> value == null || value.isBlank() || Predicates.IS_DOUBLE.test(value))
                  .placeholder(ModTexts.gui("tool_rule_speed"))
            );
            content.add(this.behaviorButton = GuapiHelper.enumButton(ToolRuleEntryModel.DropBehavior.values()).prefWidth(60).prefHeight(16));
            content.spacing(6).align(GuapiHelper.CENTER_LEFT);
         }
      );
   }

   @Override
   public void build() {
      super.build();
      HBox buttonBox = this.getButtonBox();
      int resetIndex = buttonBox.getChildren().indexOf(this.getResetButton());
      if (resetIndex < 0) {
         resetIndex = buttonBox.getChildren().size();
      }

      this.selectBlocksButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.choose(ModTexts.gui("tool_rule_blocks")));
      this.selectTagsButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.choose(ModTexts.gui("tool_rule_tags")));
      this.deleteRuleButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE);
      buttonBox.getChildren().add(resetIndex, this.selectBlocksButton);
      buttonBox.getChildren().add(resetIndex + 1, this.selectTagsButton);
      buttonBox.getChildren().add(this.deleteRuleButton);
   }

   public TextField getSelectionField() {
      return this.selectionField;
   }

   public Label getRuleLabel() {
      return this.ruleLabel;
   }

   public TextField getSpeedField() {
      return this.speedField;
   }

   public EnumButton<ToolRuleEntryModel.DropBehavior> getBehaviorButton() {
      return this.behaviorButton;
   }

   public TexturedButton getSelectBlocksButton() {
      return this.selectBlocksButton;
   }

   public TexturedButton getSelectTagsButton() {
      return this.selectTagsButton;
   }

   public TexturedButton getDeleteRuleButton() {
      return this.deleteRuleButton;
   }
}
