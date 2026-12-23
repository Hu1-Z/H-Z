package net.mehvahdjukaar.supplementaries.client.renderers;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.renderer.RenderType;

public class GlowRenderType extends RenderType {
   public GlowRenderType(String string, VertexFormat vertexFormat, Mode mode, int i, boolean bl, boolean bl2, Runnable runnable, Runnable runnable2) {
      super(string, vertexFormat, mode, i, bl, bl2, runnable, runnable2);
   }
}
