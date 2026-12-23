package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Button;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextArea;
import com.github.franckyi.guapi.api.node.VBox;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.network.chat.Component;

public class WritableBookPagesEntryView extends EntryView {
   private Button prevButton;
   private Button nextButton;
   private Button addButton;
   private Button removeButton;
   private Label statusLabel;
   private TextArea editorArea;

   @Override
   public void build() {
      super.build();
      this.getButtonBox().getChildren().clear();
      this.getButtonBox().getChildren().add(this.createButtonColumn());
   }

   @Override
   protected Node createContent() {
      return GuapiHelper.vBox(content -> {
         content.add(this.editorArea = GuapiHelper.textArea().prefHeight(160).prefWidth(260).maxWidth(Integer.MAX_VALUE).validator(s -> true));
         content.add(this.statusLabel = GuapiHelper.label(Component.empty()));
         content.spacing(4).fillWidth();
      });
   }

   private VBox createButtonColumn() {
      return GuapiHelper.vBox(column -> {
         column.add(this.prevButton = GuapiHelper.button(ModTexts.gui("book_page_prev")).prefWidth(120));
         column.add(this.nextButton = GuapiHelper.button(ModTexts.gui("book_page_next")).prefWidth(120));
         column.add(this.addButton = GuapiHelper.button(ModTexts.gui("book_page_add")).prefWidth(120));
         column.add(this.removeButton = GuapiHelper.button(ModTexts.gui("book_page_remove")).prefWidth(120));
         column.spacing(4).align(GuapiHelper.TOP_RIGHT).fillWidth();
      });
   }

   public Button getPrevButton() {
      return this.prevButton;
   }

   public Button getNextButton() {
      return this.nextButton;
   }

   public Button getAddButton() {
      return this.addButton;
   }

   public Button getRemoveButton() {
      return this.removeButton;
   }

   public Label getStatusLabel() {
      return this.statusLabel;
   }

   public TextArea getEditorArea() {
      return this.editorArea;
   }
}
