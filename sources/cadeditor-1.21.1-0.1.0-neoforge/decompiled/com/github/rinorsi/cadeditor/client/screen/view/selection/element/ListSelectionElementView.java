package com.github.rinorsi.cadeditor.client.screen.view.selection.element;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.View;
import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Label;

public class ListSelectionElementView implements View {
   private HBox root;
   private Label nameLabel;
   private Label idLabel;
   private CheckBox selectionCheckBox;

   @Override
   public void build() {
      this.root = GuapiHelper.hBox(root -> {
         root.add(GuapiHelper.vBox(labels -> {
            labels.add(this.nameLabel = GuapiHelper.label());
            labels.add(this.idLabel = GuapiHelper.label());
            labels.fillWidth().spacing(2).align(GuapiHelper.CENTER);
         }), 1);
         root.fillHeight().spacing(5).align(GuapiHelper.CENTER);
      });
   }

   public HBox getRoot() {
      return this.root;
   }

   public Label getNameLabel() {
      return this.nameLabel;
   }

   public Label getIdLabel() {
      return this.idLabel;
   }

   public void enableSelection() {
      if (this.selectionCheckBox == null) {
         this.selectionCheckBox = GuapiHelper.checkBox();
         this.root.getChildren().add(0, this.selectionCheckBox);
      }
   }

   public CheckBox getSelectionCheckBox() {
      return this.selectionCheckBox;
   }
}
