package net.conczin.immersive_furniture.client.model;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.TransparencyType;
import net.conczin.immersive_furniture.mixin.client.SpriteContentsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TransparencyManager {
   public static final TransparencyManager INSTANCE = new TransparencyManager();
   private final Map<ResourceLocation, TransparencyType> transparencyCache = new ConcurrentHashMap<>();

   public TransparencyType getTransparencyType(SpriteContents s) {
      return this.transparencyCache.computeIfAbsent(s.name(), location -> this.compute(s));
   }

   public void clear() {
      this.transparencyCache.clear();
   }

   public boolean isCornerTransparent(SpriteContents s) {
      try {
         NativeImage image = ((SpriteContentsAccessor)s).getMipLevelData()[0];
         return ABGR32.alpha(image.getPixelRGBA(0, 0)) < 128
            && ABGR32.alpha(image.getPixelRGBA(image.getWidth() - 1, 0)) < 128
            && ABGR32.alpha(image.getPixelRGBA(image.getWidth() - 1, image.getHeight() - 1)) < 128
            && ABGR32.alpha(image.getPixelRGBA(0, image.getHeight() - 1)) < 128;
      } catch (IllegalStateException e) {
         this.warnUnavailableImage(s.name(), e);
         return false;
      }
   }

   private TransparencyType compute(SpriteContents s) {
      try {
         NativeImage image = ((SpriteContentsAccessor)s).getMipLevelData()[0];
         boolean hasTransparency = false;

         for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
               int alpha = ABGR32.alpha(image.getPixelRGBA(x, y));
               if (alpha == 0) {
                  hasTransparency = true;
               } else if (alpha < 255) {
                  return TransparencyType.TRANSLUCENT;
               }
            }
         }

         return hasTransparency ? TransparencyType.CUTOUT_MIPPED : TransparencyType.SOLID;
      } catch (IllegalStateException e) {
         this.warnUnavailableImage(s.name(), e);
         return TransparencyType.TRANSLUCENT;
      }
   }

   private void warnUnavailableImage(ResourceLocation sprite, IllegalStateException e) {
      Common.logger.warn("Sprite image '{}' is unavailable while checking transparency; using a safe fallback.", sprite, e);
   }

   public static void prepare(FurnitureData data) {
      for (FurnitureData.Element element : data.elements) {
         if (element.type == FurnitureData.ElementType.ELEMENT) {
            BlockState state = ((Block)BuiltInRegistries.BLOCK.get(element.material.source)).defaultBlockState();
            RenderType renderType = ItemBlockRenderTypes.getChunkRenderType(state);
            element.material.transparency = fromRenderType(renderType);
         }
      }
   }

   public static TransparencyType fromRenderType(RenderType renderType) {
      if (renderType == RenderType.translucent()) {
         return TransparencyType.TRANSLUCENT;
      } else if (renderType == RenderType.cutoutMipped()) {
         return TransparencyType.CUTOUT_MIPPED;
      } else {
         return renderType == RenderType.cutout() ? TransparencyType.CUTOUT : TransparencyType.SOLID;
      }
   }

   public static TransparencyType fromSprite(FurnitureData.Element element) {
      TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
      TextureAtlasSprite sprite = atlas.getSprite(element.sprite.sprite);
      return INSTANCE.getTransparencyType(sprite.contents());
   }

   public static void heySodiumImInUse(FurnitureData data) {
      for (FurnitureData.Element element : data.elements) {
         if (element.type == FurnitureData.ElementType.SPRITE) {
            TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
            atlas.getSprite(element.sprite.sprite);
         }
      }
   }
}
