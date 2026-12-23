package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.function.Supplier;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

public class SpriteListSelectionElementModel extends ListSelectionElementModel {
   private final Supplier<TextureAtlasSprite> spriteFactory;

   public SpriteListSelectionElementModel(String name, ResourceLocation id, Supplier<TextureAtlasSprite> spriteFactory) {
      super(name, id);
      this.spriteFactory = spriteFactory;
   }

   public Supplier<TextureAtlasSprite> getSpriteFactory() {
      return this.spriteFactory;
   }

   @Override
   public ListSelectionElementModel.Type getType() {
      return ListSelectionElementModel.Type.SPRITE;
   }
}
