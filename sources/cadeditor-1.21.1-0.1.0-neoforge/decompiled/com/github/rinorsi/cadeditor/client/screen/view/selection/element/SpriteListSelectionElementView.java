package com.github.rinorsi.cadeditor.client.screen.view.selection.element;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.SpriteView;

public class SpriteListSelectionElementView extends ListSelectionElementView {
   private SpriteView spriteView;

   @Override
   public void build() {
      super.build();
      this.getRoot().getChildren().add(0, this.spriteView = GuapiHelper.spriteView(null, 18, 18));
   }

   public SpriteView getSpriteView() {
      return this.spriteView;
   }
}
