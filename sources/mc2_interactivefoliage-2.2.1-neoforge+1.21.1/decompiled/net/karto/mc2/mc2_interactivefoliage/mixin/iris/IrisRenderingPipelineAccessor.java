package net.karto.mc2.mc2_interactivefoliage.mixin.iris;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import net.irisshaders.iris.gl.blending.AlphaTest;
import net.irisshaders.iris.gl.state.FogMode;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.shaderpack.loading.ProgramId;
import net.irisshaders.iris.shaderpack.programs.ProgramFallbackResolver;
import net.irisshaders.iris.shaderpack.programs.ProgramSource;
import net.irisshaders.iris.shadows.ShadowRenderTargets;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = IrisRenderingPipeline.class, remap = false)
public interface IrisRenderingPipelineAccessor {
   @Accessor("resolver")
   ProgramFallbackResolver mc2$resolver();

   @Accessor("shadowRenderTargets")
   ShadowRenderTargets mc2$shadowRenderTargets();

   @Invoker("createShader")
   ShaderInstance mc2$createShader(
      String var1,
      ProgramSource var2,
      ProgramId var3,
      AlphaTest var4,
      VertexFormat var5,
      FogMode var6,
      boolean var7,
      boolean var8,
      boolean var9,
      boolean var10,
      boolean var11
   ) throws IOException;

   @Invoker("createShadowShader")
   ShaderInstance mc2$createShadowShader(
      String var1, ProgramSource var2, ProgramId var3, AlphaTest var4, VertexFormat var5, boolean var6, boolean var7, boolean var8, boolean var9
   ) throws IOException;
}
