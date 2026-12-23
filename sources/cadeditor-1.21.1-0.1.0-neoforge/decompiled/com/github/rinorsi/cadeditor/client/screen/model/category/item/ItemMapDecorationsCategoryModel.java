package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.MapDecorationEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

public class ItemMapDecorationsCategoryModel extends ItemEditorCategoryModel {
   private MapDecorationEntryModel decorationEntry;

   public ItemMapDecorationsCategoryModel(ItemEditorModel editor) {
      super(ModTexts.MAP_DECORATION, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      MapDecorations decorations = (MapDecorations)stack.get(DataComponents.MAP_DECORATIONS);
      if (decorations != null && !decorations.decorations().isEmpty()) {
         Entry<String, net.minecraft.world.item.component.MapDecorations.Entry> firstDecoration = (Entry<String, net.minecraft.world.item.component.MapDecorations.Entry>)decorations.decorations()
            .entrySet()
            .iterator()
            .next();
         this.decorationEntry = new MapDecorationEntryModel(this, firstDecoration.getKey(), firstDecoration.getValue());
      } else {
         this.decorationEntry = new MapDecorationEntryModel(this);
      }

      this.getEntries().add(this.decorationEntry);
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      RegistryLookup<MapDecorationType> decorationLookup = (RegistryLookup<MapDecorationType>)ClientUtil.registryAccess()
         .lookup(Registries.MAP_DECORATION_TYPE)
         .orElse(null);
      Map<String, net.minecraft.world.item.component.MapDecorations.Entry> parsedDecorations = new LinkedHashMap<>();
      boolean hasInvalid = false;
      if (this.decorationEntry != null) {
         Optional<Entry<String, net.minecraft.world.item.component.MapDecorations.Entry>> parsed = this.decorationEntry.buildDecoration(decorationLookup);
         if (!this.decorationEntry.isBlank()) {
            if (parsed.isPresent()) {
               parsedDecorations.put(parsed.get().getKey(), parsed.get().getValue());
            } else {
               hasInvalid = true;
            }
         }
      }

      if (!hasInvalid) {
         if (parsedDecorations.isEmpty()) {
            stack.remove(DataComponents.MAP_DECORATIONS);
         } else {
            stack.set(DataComponents.MAP_DECORATIONS, new MapDecorations(parsedDecorations));
         }
      }
   }

   @Override
   public int getEntryHeight() {
      return 120;
   }
}
