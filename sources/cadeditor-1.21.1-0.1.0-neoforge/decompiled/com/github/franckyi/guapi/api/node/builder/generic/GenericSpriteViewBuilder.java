package com.github.franckyi.guapi.api.node.builder.generic;

import com.github.franckyi.guapi.api.node.SpriteView;
import java.util.function.Supplier;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public interface GenericSpriteViewBuilder<N extends SpriteView> extends SpriteView, GenericControlBuilder<N> {
   default N spriteFactory(Supplier<TextureAtlasSprite> value) {
      return this.with(n -> n.setSpriteFactory(value));
   }

   default N imageWidth(int value) {
      return this.with(n -> n.setImageWidth(value));
   }

   default N imageHeight(int value) {
      return this.with(n -> n.setImageHeight(value));
   }
}
