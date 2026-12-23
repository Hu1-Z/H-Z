package com.github.rinorsi.cadeditor.client.screen.model.selection;

import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.network.chat.MutableComponent;

public final class ListSelectionFilter {
   private final String id;
   private final MutableComponent label;
   private final Predicate<ListSelectionElementModel> predicate;

   public ListSelectionFilter(String id, MutableComponent label, Predicate<ListSelectionElementModel> predicate) {
      this.id = Objects.requireNonNull(id, "id");
      this.label = Objects.requireNonNull(label, "label");
      this.predicate = predicate == null ? element -> true : predicate;
   }

   public String getId() {
      return this.id;
   }

   public MutableComponent label() {
      return this.label;
   }

   public boolean test(ListSelectionElementModel element) {
      return this.predicate.test(element);
   }
}
