package net.mehvahdjukaar.supplementaries.client.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderStateShard.TexturingStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import org.joml.Matrix4f;

public class SlimedRenderTypes extends RenderType {
   private static final Int2ObjectArrayMap<RenderType> TYPES = new Int2ObjectArrayMap();

   public SlimedRenderTypes(String s, VertexFormat vertexFormat, Mode mode, int i, boolean b, boolean b1, Runnable runnable, Runnable aSuper) {
      super(s, vertexFormat, mode, i, b, b1, runnable, aSuper);
   }

   public static void clearRenderTypeCache() {
      TYPES.clear();
   }

   public static RenderType get(int width, int height, SlimedData.Type type) {
      return (RenderType)TYPES.computeIfAbsent(
         type.ordinal() << 28 | width << 14 | height & 16383,
         k -> {
            return create(
               "slimed",
               DefaultVertexFormat.NEW_ENTITY,
               Mode.QUADS,
               256,
               false,
               true,
               CompositeState.builder()
                  .setTextureState(new TextureStateShard(switch (type) {
                     case SLIME -> ModTextures.SLIME_ENTITY_OVERLAY;
                     case MUD -> ModTextures.MUD_ENTITY_OVERLAY;
                  }, false, false))
                  .setCullState(NO_CULL)
                  .setShaderState(new ShaderStateShard(ClientRegistry.ENTITY_OFFSET_SHADER))
                  .setOverlayState(OVERLAY)
                  .setLightmapState(LIGHTMAP)
                  .setDepthTestState(EQUAL_DEPTH_TEST)
                  .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                  .setTexturingState(new SlimedRenderTypes.OffsetTexturing(width, height))
                  .createCompositeState(false)
            );
         }
      );
   }

   private static class OffsetTexturing extends TexturingStateShard {
      public OffsetTexturing(int width, int height) {
         super("slime_offset_texturing", () -> {
            float u = (float)(System.currentTimeMillis() % 400000L) / 400000.0F;
            Matrix4f translation = new Matrix4f().translation(0.0F, -u, 0.0F);
            float x = width / 64.0F;
            float y = height / 64.0F;
            translation.scale(x, y, 1.0F);
            RenderSystem.setTextureMatrix(translation);
         }, RenderSystem::resetTextureMatrix);
      }
   }
}
