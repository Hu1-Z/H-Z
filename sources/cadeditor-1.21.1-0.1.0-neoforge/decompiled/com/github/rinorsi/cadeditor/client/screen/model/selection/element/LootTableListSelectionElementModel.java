package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class LootTableListSelectionElementModel extends ListSelectionElementModel {
   public LootTableListSelectionElementModel(ResourceLocation id) {
      super(id.toString(), id);
   }

   @Override
   public Component getDisplayName() {
      return Component.literal(this.getId().toString());
   }
}
