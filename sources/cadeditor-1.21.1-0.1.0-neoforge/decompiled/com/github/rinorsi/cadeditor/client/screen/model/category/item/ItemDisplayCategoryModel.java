package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.TextEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ValueEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

public class ItemDisplayCategoryModel extends ItemEditorCategoryModel {
   private TextEntryModel itemNameEntry;
   private TextEntryModel customNameEntry;

   public ItemDisplayCategoryModel(ItemEditorModel editor) {
      super(ModTexts.DISPLAY, editor);
   }

   @Override
   protected void setupEntries() {
      this.itemNameEntry = new TextEntryModel(this, ModTexts.ITEM_NAME, this.getItemNameOverride(), this::setItemNameOverride);
      this.customNameEntry = new TextEntryModel(this, ModTexts.CUSTOM_NAME, this.getCustomName(), this::setCustomName);
      this.getEntries().add(this.itemNameEntry);
      this.getEntries().add(this.customNameEntry);
      ItemLore lore = (ItemLore)this.getStack().get(DataComponents.LORE);
      if (lore != null) {
         lore.lines().stream().<MutableComponent>map(Component::copy).map(this::createLoreEntry).forEach(this.getEntries()::add);
      }
   }

   @Override
   public int getEntryListStart() {
      return 2;
   }

   @Override
   public MutableComponent getAddListEntryButtonTooltip() {
      return ModTexts.LORE_ADD;
   }

   @Override
   public EntryModel createNewListEntry() {
      return this.createLoreEntry(null);
   }

   private EntryModel createLoreEntry(MutableComponent value) {
      TextEntryModel entry = new TextEntryModel(this, null, value, lore -> {});
      entry.listIndexProperty().addListener(index -> entry.setLabel(ModTexts.lore(index + 1)));
      return entry;
   }

   @Override
   public void apply() {
      super.apply();
      this.setItemNameOverride(this.itemNameEntry.getValue());
      this.setCustomName(this.customNameEntry.getValue());
      ItemStack stack = this.getStack();
      List<Component> loreLines = this.getLoreEntries()
         .stream()
         .map(ValueEntryModel::getValue)
         .map(this::normalizeLoreLine)
         .filter(v -> v != null)
         .map(Component.class::cast)
         .toList();
      if (!loreLines.isEmpty()) {
         stack.set(DataComponents.LORE, new ItemLore(loreLines));
      } else {
         stack.remove(DataComponents.LORE);
      }

      Component customName = (Component)stack.get(DataComponents.CUSTOM_NAME);
      if (customName != null && customName.getString().isEmpty()) {
         stack.remove(DataComponents.CUSTOM_NAME);
      }
   }

   private MutableComponent getItemNameOverride() {
      Component component = (Component)this.getStack().get(DataComponents.ITEM_NAME);
      return component != null ? component.copy() : Component.translatable(this.getStack().getDescriptionId()).copy();
   }

   private void setItemNameOverride(MutableComponent value) {
      ItemStack stack = this.getStack();
      if (isBlank(value)) {
         stack.remove(DataComponents.ITEM_NAME);
      } else {
         MutableComponent copy = value.copy();
         if (!copy.getSiblings().isEmpty() && copy.getContents() instanceof PlainTextContents lc && lc.text().isEmpty()) {
            copy = copy.withStyle(style -> style.withItalic(false));
         }

         stack.set(DataComponents.ITEM_NAME, copy);
      }
   }

   private MutableComponent getCustomName() {
      Component component = (Component)this.getStack().get(DataComponents.CUSTOM_NAME);
      return component == null ? null : component.copy();
   }

   private void setCustomName(MutableComponent value) {
      if (isBlank(value)) {
         this.getStack().remove(DataComponents.CUSTOM_NAME);
      } else {
         if (!value.getString().isEmpty()) {
            MutableComponent copy = value.copy();
            if (!copy.getSiblings().isEmpty() && copy.getContents() instanceof PlainTextContents lc && lc.text().isEmpty()) {
               copy = copy.withStyle(style -> style.withItalic(false));
            }

            this.getStack().set(DataComponents.CUSTOM_NAME, copy);
         } else {
            this.getStack().remove(DataComponents.CUSTOM_NAME);
         }
      }
   }

   private List<TextEntryModel> getLoreEntries() {
      int start = this.getEntryListStart();
      if (start < 0) {
         return List.of();
      }

      int end = this.getEntries().size();
      if (this.canAddEntryInList()) {
         end--;
      }

      return start >= end
         ? List.of()
         : this.getEntries().subList(start, end).stream().filter(TextEntryModel.class::isInstance).map(TextEntryModel.class::cast).toList();
   }

   private MutableComponent normalizeLoreLine(MutableComponent value) {
      if (value == null) {
         return null;
      }

      MutableComponent copy = value.copy();
      if (copy.getString().isEmpty() && copy.getSiblings().isEmpty()) {
         return null;
      }

      if (!copy.getString().isEmpty() && copy.getContents() instanceof PlainTextContents lc && lc.text().isEmpty() && !copy.getSiblings().isEmpty()) {
         copy = copy.withStyle(style -> style.withItalic(false).withColor(ChatFormatting.WHITE));
      }

      return copy;
   }

   private static boolean isBlank(Component c) {
      return c == null || c.getString().isEmpty();
   }

   private ItemStack getStack() {
      return this.getParent().getContext().getItemStack();
   }
}
