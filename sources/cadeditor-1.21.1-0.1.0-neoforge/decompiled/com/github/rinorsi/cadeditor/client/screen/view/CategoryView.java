package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.View;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;

public class CategoryView implements View {
   private Label root;

   @Override
   public void build() {
      this.root = GuapiHelper.label().textAlign(GuapiHelper.CENTER);
   }

   public Label getLabel() {
      return this.root;
   }

   @Override
   public Node getRoot() {
      return this.root;
   }
}
