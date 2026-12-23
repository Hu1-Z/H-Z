package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.WritableBookPagesEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;

public class ItemWritableBookPagesCategoryModel extends ItemEditorCategoryModel {
   private WritableBookPagesEntryModel pagesEntry;
   private List<String> stagedPages = List.of();

   public ItemWritableBookPagesCategoryModel(ItemEditorModel editor) {
      super(ModTexts.gui("writable_book_content"), editor);
   }

   @Override
   protected void setupEntries() {
      List<String> pages = this.readPages();
      this.pagesEntry = new WritableBookPagesEntryModel(this, pages, this::collectPages);
      this.getEntries().add(this.pagesEntry);
   }

   @Override
   public int getEntryListStart() {
      return -1;
   }

   @Override
   public int getEntryHeight() {
      return 190;
   }

   @Override
   public EntryModel createNewListEntry() {
      return null;
   }

   @Override
   public void apply() {
      this.stagedPages = List.of();
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      List<String> pages = this.stagedPages;
      boolean hasContent = pages.stream().anyMatch(text -> !text.isBlank());
      if (!hasContent) {
         stack.remove(DataComponents.WRITABLE_BOOK_CONTENT);
         pages = List.of();
      } else {
         List<Filterable<String>> filterables = pages.stream().limit(100L).map(text -> Filterable.passThrough(this.sanitizePage(text))).toList();
         stack.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(filterables));
      }

      this.writeLegacyPages(pages);
   }

   private List<String> readPages() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      List<String> result = new ArrayList<>();
      WritableBookContent content = (WritableBookContent)stack.get(DataComponents.WRITABLE_BOOK_CONTENT);
      if (content != null) {
         content.getPages(false).limit(100L).map(this::sanitizePage).forEach(result::add);
      }

      if (!result.isEmpty()) {
         return result;
      }

      CompoundTag data = this.getData();
      if (data != null && data.contains("tag", 10)) {
         CompoundTag tag = data.getCompound("tag");
         if (!tag.contains("pages", 9)) {
            return result;
         }

         ListTag list = tag.getList("pages", 8);

         for (int i = 0; i < list.size() && result.size() < 100; i++) {
            result.add(this.sanitizePage(list.getString(i)));
         }

         return result;
      } else {
         return result;
      }
   }

   private void collectPages(List<String> pages) {
      List<String> sanitized = new ArrayList<>(pages.size());
      pages.stream().limit(100L).map(this::sanitizePage).forEach(sanitized::add);
      this.stagedPages = List.copyOf(sanitized);
   }

   private void writeLegacyPages(List<String> pages) {
      CompoundTag data = this.getData();
      if (data != null) {
         if (pages.isEmpty()) {
            if (data.contains("tag", 10)) {
               CompoundTag tag = data.getCompound("tag");
               tag.remove("pages");
               if (tag.isEmpty()) {
                  data.remove("tag");
               }
            }
         } else {
            if (!data.contains("tag", 10)) {
               data.put("tag", new CompoundTag());
            }

            CompoundTag tag = data.getCompound("tag");
            ListTag list = new ListTag();
            pages.stream().limit(100L).map(this::sanitizePage).map(StringTag::valueOf).forEach(list::add);
            tag.put("pages", list);
         }
      }
   }

   private String sanitizePage(String text) {
      String value = text == null ? "" : text.replace("\r", "");
      return value.length() > 1024 ? value.substring(0, 1024) : value;
   }
}
