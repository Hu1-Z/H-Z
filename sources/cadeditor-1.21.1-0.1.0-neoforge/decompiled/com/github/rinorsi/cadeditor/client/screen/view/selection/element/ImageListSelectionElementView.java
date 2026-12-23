package com.github.rinorsi.cadeditor.client.screen.view.selection.element;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ImageView;

public class ImageListSelectionElementView extends ListSelectionElementView {
   private ImageView imageView;

   @Override
   public void build() {
      super.build();
      this.getRoot().getChildren().add(0, this.imageView = GuapiHelper.imageView(null));
   }

   public ImageView getImageView() {
      return this.imageView;
   }
}
