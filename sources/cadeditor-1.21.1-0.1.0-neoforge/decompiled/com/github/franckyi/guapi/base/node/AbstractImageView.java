package com.github.franckyi.guapi.base.node;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.guapi.api.node.ImageView;
import net.minecraft.resources.ResourceLocation;

public abstract class AbstractImageView extends AbstractControl implements ImageView {
   private final ObjectProperty<ResourceLocation> textureIdProperty = ObjectProperty.create();
   private final IntegerProperty imageXProperty = IntegerProperty.create();
   private final IntegerProperty imageYProperty = IntegerProperty.create();
   private final IntegerProperty imageWidthProperty = IntegerProperty.create();
   private final IntegerProperty imageHeightProperty = IntegerProperty.create();

   public AbstractImageView(ResourceLocation textureId) {
      this(textureId, 0, 0);
   }

   public AbstractImageView(ResourceLocation textureId, int imageWidth, int imageHeight) {
      this.setTextureId(textureId);
      this.setImageWidth(imageWidth);
      this.setImageHeight(imageHeight);
      this.setPrefWidth(imageWidth);
      this.setPrefHeight(imageHeight);
   }

   @Override
   public ObjectProperty<ResourceLocation> textureIdProperty() {
      return this.textureIdProperty;
   }

   @Override
   public IntegerProperty imageXProperty() {
      return this.imageXProperty;
   }

   @Override
   public IntegerProperty imageYProperty() {
      return this.imageYProperty;
   }

   @Override
   public IntegerProperty imageWidthProperty() {
      return this.imageWidthProperty;
   }

   @Override
   public IntegerProperty imageHeightProperty() {
      return this.imageHeightProperty;
   }
}
