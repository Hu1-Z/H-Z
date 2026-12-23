package com.github.rinorsi.cadeditor.client.screen.view.selection.color;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;

public class TextColorSelectionScreenView extends ColorSelectionScreenView {
   private Label exampleLabel;

   @Override
   protected Node createExample() {
      return this.exampleLabel = GuapiHelper.label().textAlign(GuapiHelper.CENTER);
   }

   public Label getExampleLabel() {
      return this.exampleLabel;
   }
}
