package net.mehvahdjukaar.supplementaries.client.renderers;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.Function;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderStateShard.TexturingStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;

public abstract class SphereRenderType extends RenderType {
   private static final VertexFormat SPHERE_FORMAT = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV0", VertexFormatElement.UV0)
      .add("UV1", VertexFormatElement.UV1)
      .add("UV2", VertexFormatElement.UV2)
      .add("Normal", VertexFormatElement.NORMAL)
      .padding(1)
      .build();
   public static final Function<ResourceLocation, RenderType> RENDER_TYPE = Util.memoize(
      resourceLocation -> {
         CompositeState compositeState = CompositeState.builder()
            .setShaderState(new ShaderStateShard(ClientRegistry.SPHERE_SHADER))
            .setTextureState(new TextureStateShard(resourceLocation, false, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setTexturingState(new TexturingStateShard("sphere_texturing", () -> {
               ShaderInstance shader = ClientRegistry.SPHERE_SHADER.get();
               shader.safeGetUniform("SphereTexture").set(0);
            }, () -> {}))
            .createCompositeState(true);
         return create("spherify", SPHERE_FORMAT, Mode.QUADS, 256, true, false, compositeState);
      }
   );

   public SphereRenderType(
      String name, VertexFormat format, Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState
   ) {
      super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
   }
}
