package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import net.minecraft.resources.ResourceLocation;

public class ImageListSelectionElementModel extends ListSelectionElementModel {
   private final ResourceLocation textureId;

   public ImageListSelectionElementModel(String name, ResourceLocation id, ResourceLocation textureId) {
      super(name, id);
      this.textureId = textureId;
   }

   public ResourceLocation getTextureId() {
      return this.textureId;
   }

   @Override
   public ListSelectionElementModel.Type getType() {
      return ListSelectionElementModel.Type.IMAGE;
   }
}
