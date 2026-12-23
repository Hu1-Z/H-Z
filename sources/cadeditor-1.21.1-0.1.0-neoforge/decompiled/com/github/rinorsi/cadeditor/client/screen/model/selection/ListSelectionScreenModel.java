package com.github.rinorsi.cadeditor.client.screen.model.selection;

import com.github.franckyi.guapi.api.mvc.Model;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public record ListSelectionScreenModel(
   MutableComponent title,
   String initialValue,
   List<? extends ListSelectionElementModel> items,
   Consumer<String> action,
   boolean multiSelect,
   Consumer<List<ResourceLocation>> multiAction,
   Set<ResourceLocation> initiallySelected,
   List<ListSelectionFilter> filters,
   String initialFilterId
) implements Model {
   public ListSelectionScreenModel(MutableComponent title, String initialValue, List<? extends ListSelectionElementModel> items, Consumer<String> action) {
      this(title, initialValue, items, action, false, null, Collections.emptySet(), Collections.emptyList(), null);
   }

   public ListSelectionScreenModel(
      MutableComponent title,
      String initialValue,
      List<? extends ListSelectionElementModel> items,
      Consumer<String> action,
      boolean multiSelect,
      Consumer<List<ResourceLocation>> multiAction,
      Set<ResourceLocation> initiallySelected
   ) {
      this(title, initialValue, items, action, multiSelect, multiAction, initiallySelected, Collections.emptyList(), null);
   }

   public MutableComponent getTitle() {
      return this.title;
   }

   public String getInitialValue() {
      return this.initialValue;
   }

   public List<? extends ListSelectionElementModel> getElements() {
      return this.items;
   }

   public Consumer<String> getAction() {
      return this.action;
   }

   public boolean isMultiSelect() {
      return this.multiSelect;
   }

   public Consumer<List<ResourceLocation>> getMultiAction() {
      return this.multiAction;
   }

   public Set<ResourceLocation> getInitiallySelected() {
      return this.initiallySelected;
   }

   public List<ListSelectionFilter> getFilters() {
      return this.filters;
   }

   public String getInitialFilterId() {
      return this.initialFilterId;
   }
}
