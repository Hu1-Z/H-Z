package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;

public class SelectionEntryView extends StringEntryView {
   private TexturedButton selectionScreenButton;
   private HBox selectionBox;
   private Node previewNode;
   private Node textContent;

   @Override
   protected Node createLabeledContent() {
      this.textContent = super.createLabeledContent();
      return this.selectionBox = GuapiHelper.hBox(box -> {
         box.add(this.textContent, 1);
         box.add(this.selectionScreenButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false));
         box.align(GuapiHelper.CENTER).spacing(4);
      });
   }

   protected HBox getSelectionBox() {
      return this.selectionBox;
   }

   public TexturedButton getSelectionScreenButton() {
      return this.selectionScreenButton;
   }

   public void setPreview(Node node) {
      if (this.previewNode != null) {
         this.selectionBox.getChildren().remove(this.previewNode);
      }

      this.previewNode = node;
      if (this.previewNode != null) {
         this.previewNode.setVisible(false);
      }
   }

   public void setPreviewVisible(boolean visible) {
      if (this.previewNode != null) {
         ObservableList<Node> children = this.selectionBox.getChildren();
         boolean contains = children.contains(this.previewNode);
         if (visible && !contains) {
            children.add(0, this.previewNode);
         } else if (!visible && contains) {
            children.remove(this.previewNode);
         }

         this.previewNode.setVisible(visible);
      }
   }

   public Node getPreview() {
      return this.previewNode;
   }
}
