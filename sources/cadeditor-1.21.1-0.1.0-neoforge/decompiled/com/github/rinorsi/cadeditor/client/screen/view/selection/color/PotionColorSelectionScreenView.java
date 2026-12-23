package com.github.rinorsi.cadeditor.client.screen.view.selection.color;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Node;

public class PotionColorSelectionScreenView extends ColorSelectionScreenView {
   private ItemView examplePotion;

   @Override
   protected Node createExample() {
      return this.examplePotion = GuapiHelper.itemView();
   }

   public ItemView getExamplePotion() {
      return this.examplePotion;
   }
}
