package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import net.minecraft.resources.ResourceLocation;

public interface ImageView extends Control {
   default ResourceLocation getTextureId() {
      return this.textureIdProperty().getValue();
   }

   ObjectProperty<ResourceLocation> textureIdProperty();

   default void setTextureId(ResourceLocation value) {
      this.textureIdProperty().setValue(value);
   }

   default int getImageX() {
      return this.imageXProperty().getValue();
   }

   IntegerProperty imageXProperty();

   default void setImageX(int value) {
      this.imageXProperty().setValue(value);
   }

   default int getImageY() {
      return this.imageYProperty().getValue();
   }

   IntegerProperty imageYProperty();

   default void setImageY(int value) {
      this.imageYProperty().setValue(value);
   }

   default int getImageWidth() {
      return this.imageWidthProperty().getValue();
   }

   IntegerProperty imageWidthProperty();

   default void setImageWidth(int value) {
      this.imageWidthProperty().setValue(value);
   }

   default int getImageHeight() {
      return this.imageHeightProperty().getValue();
   }

   IntegerProperty imageHeightProperty();

   default void setImageHeight(int value) {
      this.imageHeightProperty().setValue(value);
   }
}
