package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextArea;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.node.TexturedToggleButton;
import com.github.franckyi.guapi.api.node.TreeView;
import com.github.franckyi.guapi.api.node.VBox;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.model.SNBTPreviewNode;
import com.github.rinorsi.cadeditor.client.screen.widget.SyntaxHighlightingTextArea;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;

public class SNBTEditorView extends ScreenView {
   private TextArea textArea;
   private TexturedButton formatButton;
   private TexturedToggleButton previewToggle;
   private VBox editorContainer;
   private VBox previewPane;
   private TreeView<SNBTPreviewNode> previewTree;
   private Label previewStatus;

   @Override
   protected MutableComponent getHeaderLabelText() {
      return ModTexts.editorTitle(ModTexts.gui("raw_data_text"));
   }

   @Override
   protected Node createButtonBar() {
      Node res = super.createButtonBar();
      this.buttonBarLeft
         .getChildren()
         .addAll(
            GuapiHelper.hBox(
               2,
               this.formatButton = this.createButton(ModTextures.FORMAT, ModTexts.FORMAT),
               this.previewToggle = GuapiHelper.texturedToggleButton(ModTextures.LIST_TAG, 16, 16, false)
                  .tooltip(ModTexts.SNBT_PREVIEW_TOGGLE)
                  .action(this::togglePreview)
            )
         );
      return res;
   }

   @Override
   protected Node createEditor() {
      this.textArea = new SyntaxHighlightingTextArea().minHeight(200).prefHeight(Integer.MAX_VALUE).maxHeight(Integer.MAX_VALUE);
      this.previewPane = GuapiHelper.vBox(
         preview -> {
            preview.spacing(4).fillWidth();
            preview.add(
               this.previewTree = GuapiHelper.treeView(SNBTPreviewNode.class)
                  .showRoot()
                  .itemHeight(18)
                  .childrenFocusable()
                  .padding(4)
                  .renderer(node -> GuapiHelper.label(GuapiHelper.text(node.getLabel()))),
               1
            );
            preview.add(this.previewStatus = GuapiHelper.label(ModTexts.SNBT_PREVIEW_INVALID).textAlign(GuapiHelper.CENTER).visible(false).prefHeight(14));
         }
      );
      return this.editorContainer = GuapiHelper.vBox(container -> {
         container.fillWidth();
         container.add(this.textArea, 1);
      });
   }

   public TextArea getTextArea() {
      return this.textArea;
   }

   public TexturedButton getFormatButton() {
      return this.formatButton;
   }

   public TexturedToggleButton getPreviewToggle() {
      return this.previewToggle;
   }

   public TreeView<SNBTPreviewNode> getPreviewTree() {
      return this.previewTree;
   }

   public Label getPreviewStatus() {
      return this.previewStatus;
   }

   private void togglePreview() {
      boolean show = this.previewToggle.isActive();
      this.editorContainer.getChildren().clear();
      if (show) {
         this.editorContainer.getChildren().add(this.previewPane);
         this.editorContainer.setWeight(this.previewPane, 1);
      } else {
         this.editorContainer.getChildren().add(this.textArea);
         this.editorContainer.setWeight(this.textArea, 1);
      }
   }

   @Override
   public void build() {
      super.build();
      this.togglePreview();
   }

   public void refreshPreviewPane() {
      this.togglePreview();
   }
}
