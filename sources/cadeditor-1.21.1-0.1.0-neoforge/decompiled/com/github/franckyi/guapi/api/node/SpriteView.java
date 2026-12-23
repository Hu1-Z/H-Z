package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import java.util.function.Supplier;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public interface SpriteView extends Control {
   default Supplier<TextureAtlasSprite> getSpriteFactory() {
      return this.spriteFactoryProperty().getValue();
   }

   ObjectProperty<Supplier<TextureAtlasSprite>> spriteFactoryProperty();

   default void setSpriteFactory(Supplier<TextureAtlasSprite> value) {
      this.spriteFactoryProperty().setValue(value);
   }

   TextureAtlasSprite getSprite();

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
