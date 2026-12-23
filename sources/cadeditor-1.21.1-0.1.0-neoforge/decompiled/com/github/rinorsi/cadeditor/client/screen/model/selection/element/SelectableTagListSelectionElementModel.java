package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import com.github.franckyi.databindings.api.BooleanProperty;
import net.minecraft.resources.ResourceLocation;

public class SelectableTagListSelectionElementModel extends TagListSelectionElementModel implements SelectableListSelectionElementModel {
   private final BooleanProperty selectedProperty = BooleanProperty.create(false);

   public SelectableTagListSelectionElementModel(ResourceLocation id) {
      super(id);
   }

   @Override
   public BooleanProperty selectedProperty() {
      return this.selectedProperty;
   }
}
