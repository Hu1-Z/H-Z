package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.guapi.api.node.TextArea;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.WritableBookPagesEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.WritableBookPagesEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class WritableBookPagesEntryController extends EntryController<WritableBookPagesEntryModel, WritableBookPagesEntryView> {
   private boolean updating;

   public WritableBookPagesEntryController(WritableBookPagesEntryModel model, WritableBookPagesEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.getView().setListButtonsVisible(false);
      this.getView().getResetButton().setVisible(false);
      TextArea area = this.getView().getEditorArea();
      area.setValidator(this::isLengthValid);
      area.textProperty().addListener(value -> {
         if (!this.updating) {
            this.getModel().setSelectedPage(value);
            this.updateStatusLabel(value);
         }
      });
      this.getView().getPrevButton().onAction(() -> {
         this.getModel().selectPrevious();
         this.refresh();
      });
      this.getView().getNextButton().onAction(() -> {
         this.getModel().selectNext();
         this.refresh();
      });
      this.getView().getAddButton().onAction(() -> {
         this.getModel().insertAfterCurrent();
         this.refresh();
      });
      this.getView().getRemoveButton().onAction(() -> {
         this.getModel().removeCurrent();
         this.refresh();
      });
      this.getModel().pages().addListener(this::refresh);
      this.getModel().selectedIndexProperty().addListener(i -> this.refresh());
      this.refresh();
   }

   private void refresh() {
      this.updating = true;

      try {
         String text = this.getModel().getSelectedPage();
         TextArea area = this.getView().getEditorArea();
         area.setText(text);
         int caret = text == null ? 0 : text.length();
         area.setCursorPosition(caret);
         area.setHighlightPosition(caret);
         this.updateStatusLabel(text);
         this.updateButtonStates();
      } finally {
         this.updating = false;
      }
   }

   private void updateStatusLabel(String value) {
      int length = value == null ? 0 : value.length();
      int remaining = 1024 - length;
      int index = this.getModel().getSelectedIndex();
      int total = Math.max(1, this.getModel().getPageCount());
      Component status = ModTexts.gui("book_page_indicator")
         .copy()
         .append(Component.literal(" " + (index + 1) + "/" + total).withStyle(ChatFormatting.AQUA))
         .append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY))
         .append(ModTexts.gui("book_char_count").copy())
         .append(Component.literal(" " + length + "/1024").withStyle(remaining >= 0 ? ChatFormatting.GRAY : ChatFormatting.RED));
      this.getView().getStatusLabel().setLabel(status);
   }

   private void updateButtonStates() {
      int index = this.getModel().getSelectedIndex();
      int total = this.getModel().getPageCount();
      this.getView().getPrevButton().setDisable(index <= 0);
      this.getView().getNextButton().setDisable(index >= total - 1);
      this.getView().getRemoveButton().setDisable(total <= 1);
      this.getView().getAddButton().setDisable(total >= 100);
   }

   private boolean isLengthValid(String value) {
      return value == null || value.length() <= 1024;
   }
}
