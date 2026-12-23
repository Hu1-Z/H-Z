package traben.entity_model_features.mixin.mixins.accessor;

import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SpriteCoordinateExpander.class)
public interface SpriteCoordinateExpanderAccessor {
   @Accessor("sprite")
   TextureAtlasSprite emf$getSprite();
}
