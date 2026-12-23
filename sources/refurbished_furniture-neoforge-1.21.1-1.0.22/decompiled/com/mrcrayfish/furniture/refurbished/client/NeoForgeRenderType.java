package com.mrcrayfish.furniture.refurbished.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mrcrayfish.furniture.refurbished.image.TextureCache;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.EmptyTextureStateShard;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;

public class NeoForgeRenderType extends RenderType {
   private static final Function<ResourceLocation, RenderType> TELEVISION_SCREEN = Util.memoize(
      id -> RenderType.create(
         "refurbished_furniture_television_screen",
         DefaultVertexFormat.BLOCK,
         Mode.QUADS,
         2097152,
         false,
         false,
         CompositeState.builder()
            .setLightmapState(LIGHTMAP)
            .setShaderState(RENDERTYPE_SOLID_SHADER)
            .setTextureState(new TextureStateShard(id, false, false))
            .createCompositeState(true)
      )
   );
   private static final Function<ResourceLocation, RenderType> PALETTE_IMAGE = id -> RenderType.create(
      "refurbished_furniture_palette_image",
      DefaultVertexFormat.BLOCK,
      Mode.QUADS,
      2097152,
      false,
      false,
      CompositeState.builder()
         .setLightmapState(RenderType.LIGHTMAP)
         .setShaderState(RENDERTYPE_CUTOUT_SHADER)
         .setTextureState(new NeoForgeRenderType.DoorMatTextureStateShard(id))
         .createCompositeState(true)
   );

   public static RenderType televisionScreen(ResourceLocation id) {
      return TELEVISION_SCREEN.apply(id);
   }

   public static RenderType createPaletteImage(ResourceLocation id) {
      return PALETTE_IMAGE.apply(id);
   }

   public NeoForgeRenderType(String id, VertexFormat format, Mode mode, int bufferSize, boolean b1, boolean b2, Runnable run1, Runnable run2) {
      super(id, format, mode, bufferSize, b1, b2, run1, run2);
      throw new UnsupportedOperationException();
   }

   private static class DoorMatTextureStateShard extends EmptyTextureStateShard {
      private final Optional<ResourceLocation> texture;

      public DoorMatTextureStateShard(ResourceLocation id) {
         super(() -> {
            AbstractTexture texture = TextureCache.get().getTexture(id);
            texture.setFilter(false, false);
            RenderSystem.setShaderTexture(0, texture.getId());
         }, () -> {});
         this.texture = Optional.of(id);
      }

      protected Optional<ResourceLocation> cutoutTexture() {
         return this.texture;
      }
   }
}
