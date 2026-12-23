package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;

final class BloodRenderType extends RenderType {
   private static final Function<ResourceLocation, RenderType> DECAL = Util.memoize(
      tex -> create(
         "bbo_blood_decal",
         DefaultVertexFormat.NEW_ENTITY,
         Mode.QUADS,
         256,
         false,
         true,
         CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
            .setTextureState(new TextureStateShard(tex, false, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setLayeringState(POLYGON_OFFSET_LAYERING)
            .setDepthTestState(LEQUAL_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(true)
      )
   );
   private static final Function<ResourceLocation, RenderType> WOUND = Util.memoize(
      tex -> create(
         "bbo_wound_overlay",
         DefaultVertexFormat.NEW_ENTITY,
         Mode.QUADS,
         256,
         true,
         true,
         CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
            .setTextureState(new TextureStateShard(tex, false, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setLayeringState(POLYGON_OFFSET_LAYERING)
            .setDepthTestState(LEQUAL_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(true)
      )
   );
   private static final Function<ResourceLocation, RenderType> VOXEL = Util.memoize(
      tex -> create(
         "bbo_blood_voxel",
         DefaultVertexFormat.NEW_ENTITY,
         Mode.QUADS,
         256,
         true,
         false,
         CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
            .setTextureState(new TextureStateShard(tex, false, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(true)
      )
   );

   private BloodRenderType() {
      super("", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 256, false, false, () -> {}, () -> {});
      throw new AssertionError();
   }

   static RenderType decal(ResourceLocation texture) {
      return DECAL.apply(texture);
   }

   static RenderType woundOverlay(ResourceLocation texture) {
      return WOUND.apply(texture);
   }

   static RenderType voxel(ResourceLocation texture) {
      return VOXEL.apply(texture);
   }

   static float nx(Matrix3f m, float x, float y, float z) {
      return m.m00() * x + m.m10() * y + m.m20() * z;
   }

   static float ny(Matrix3f m, float x, float y, float z) {
      return m.m01() * x + m.m11() * y + m.m21() * z;
   }

   static float nz(Matrix3f m, float x, float y, float z) {
      return m.m02() * x + m.m12() * y + m.m22() * z;
   }
}
