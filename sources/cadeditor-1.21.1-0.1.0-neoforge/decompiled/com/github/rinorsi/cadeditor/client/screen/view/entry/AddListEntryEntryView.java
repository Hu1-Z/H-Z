package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.util.Align;
import com.github.franckyi.guapi.api.util.Insets;
import com.github.rinorsi.cadeditor.client.ModTextures;

public class AddListEntryEntryView extends EntryView {
   private TexturedButton button;
   private HBox contentContainer;

   @Override
   public void build() {
      super.build();
      this.getRoot().setAlignment(Align.TOP_CENTER);
      this.getRoot().setPadding(new Insets(4, 0, 4, 0));
   }

   @Override
   protected Node createContent() {
      this.contentContainer = GuapiHelper.hBox(this.button = GuapiHelper.texturedButton(ModTextures.ADD, 16, 16, false)).prefHeight(16).align(Align.CENTER);
      return this.contentContainer;
   }

   public TexturedButton getButton() {
      return this.button;
   }

   public HBox getContentContainer() {
      return this.contentContainer;
   }
}
