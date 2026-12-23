package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObservableList;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemEditorCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class WritableBookPagesEntryModel extends EntryModel {
   private final ObservableList<String> pages = ObservableList.create();
   private final List<String> defaultPages = new ArrayList<>();
   private final IntegerProperty selectedIndexProperty = IntegerProperty.create(0);
   private final Consumer<List<String>> onApply;

   public WritableBookPagesEntryModel(ItemEditorCategoryModel category, List<String> initialPages, Consumer<List<String>> onApply) {
      super(category);
      this.onApply = Objects.requireNonNull(onApply, "onApply");
      if (initialPages != null && !initialPages.isEmpty()) {
         initialPages.stream().limit(100L).forEach(this.pages::add);
      } else {
         this.pages.add("");
      }

      this.defaultPages.addAll(this.pages);
      this.ensureValidSelection();
   }

   public ObservableList<String> pages() {
      return this.pages;
   }

   public int getSelectedIndex() {
      return this.selectedIndexProperty().getValue();
   }

   public void setSelectedIndex(int index) {
      int clamped = Math.max(0, Math.min(index, Math.max(this.pages.size() - 1, 0)));
      this.selectedIndexProperty().setValue(clamped);
   }

   public IntegerProperty selectedIndexProperty() {
      return this.selectedIndexProperty;
   }

   public String getSelectedPage() {
      int index = this.getSelectedIndex();
      return index >= 0 && index < this.pages.size() ? this.pages.get(index) : "";
   }

   public void setSelectedPage(String text) {
      int index = this.getSelectedIndex();
      if (index >= 0 && index < this.pages.size()) {
         String trimmed = sanitizePage(text);
         this.pages.set(index, trimmed);
      }
   }

   public void selectPrevious() {
      this.setSelectedIndex(this.getSelectedIndex() - 1);
   }

   public void selectNext() {
      this.setSelectedIndex(this.getSelectedIndex() + 1);
   }

   public void insertAfterCurrent() {
      if (this.pages.size() < 100) {
         int insertAt = Math.min(this.getSelectedIndex() + 1, this.pages.size());
         this.pages.add(insertAt, "");
         this.setSelectedIndex(insertAt);
      }
   }

   public void removeCurrent() {
      if (this.pages.size() <= 1) {
         this.pages.set(0, "");
         this.setSelectedIndex(0);
      } else {
         int index = this.getSelectedIndex();
         if (index >= 0 && index < this.pages.size()) {
            this.pages.remove(index);
            this.setSelectedIndex(Math.min(index, this.pages.size() - 1));
         }
      }
   }

   public int getPageCount() {
      return this.pages.size();
   }

   @Override
   public void apply() {
      this.onApply.accept(List.copyOf(this.pages));
   }

   @Override
   public void reset() {
      this.pages.clear();
      this.pages.addAll(this.defaultPages);
      this.ensureValidSelection();
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.WRITABLE_BOOK_PAGES;
   }

   private void ensureValidSelection() {
      if (this.pages.isEmpty()) {
         this.pages.add("");
      }

      int clamped = Math.max(0, Math.min(this.selectedIndexProperty.getValue(), this.pages.size() - 1));
      this.selectedIndexProperty.setValue(clamped);
   }

   private static String sanitizePage(String text) {
      String value = text == null ? "" : text;
      return value.length() > 1024 ? value.substring(0, 1024) : value;
   }
}
