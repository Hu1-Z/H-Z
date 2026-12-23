package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;

public abstract class LabeledEntryView extends EntryView {
   private Label label;
   private Node labeledContent;

   @Override
   public void build() {
      super.build();
      this.labeledContent = this.createLabeledContent();
      this.getRight().getChildren().add(0, this.labeledContent);
      this.getRight().setWeight(this.labeledContent, 1);
      this.getRoot().setWeight(this.getRight(), 2);
   }

   @Override
   protected Node createContent() {
      return this.label = GuapiHelper.label().padding(GuapiHelper.right(5)).textAlign(GuapiHelper.CENTER_RIGHT);
   }

   protected abstract Node createLabeledContent();

   public Label getLabel() {
      return this.label;
   }

   public Node getLabeledContent() {
      return this.labeledContent;
   }
}
