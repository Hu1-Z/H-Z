package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;

final class BacklightType extends RenderType {
   private static final TransparencyStateShard ADDED_BY_ALPHA = new TransparencyStateShard("fracturepoint_added_by_alpha", () -> {
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
   }, () -> {
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
   });
   private static final Map<ResourceLocation, RenderType> TYPES = new ConcurrentHashMap<>();
   private static final Map<ResourceLocation, RenderType> ON_MODEL = new ConcurrentHashMap<>();

   private BacklightType() {
      super("fracturepoint_backlight", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 256, false, false, () -> {}, () -> {});
   }

   static RenderType of(ResourceLocation texture) {
      return TYPES.computeIfAbsent(
         texture,
         key -> create(
            "fracturepoint_backlight",
            DefaultVertexFormat.NEW_ENTITY,
            Mode.QUADS,
            256,
            false,
            true,
            CompositeState.builder()
               .setShaderState(RENDERTYPE_EYES_SHADER)
               .setTextureState(new TextureStateShard(key, false, false))
               .setTransparencyState(ADDED_BY_ALPHA)
               .setWriteMaskState(COLOR_WRITE)
               .createCompositeState(false)
         )
      );
   }

   static RenderType onModel(ResourceLocation texture) {
      return ON_MODEL.computeIfAbsent(
         texture,
         key -> create(
            "fracturepoint_backlight_on_model",
            DefaultVertexFormat.NEW_ENTITY,
            Mode.QUADS,
            256,
            false,
            true,
            CompositeState.builder()
               .setShaderState(RENDERTYPE_EYES_SHADER)
               .setTextureState(new TextureStateShard(key, false, false))
               .setTransparencyState(ADDED_BY_ALPHA)
               .setWriteMaskState(COLOR_WRITE)
               .setCullState(NO_CULL)
               .setLayeringState(VIEW_OFFSET_Z_LAYERING)
               .createCompositeState(false)
         )
      );
   }
}
