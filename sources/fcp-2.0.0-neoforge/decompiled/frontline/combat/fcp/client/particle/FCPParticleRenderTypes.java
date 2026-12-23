package frontline.combat.fcp.client.particle;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.io.IOException;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

@EventBusSubscriber(modid = "fcp", bus = Bus.MOD, value = Dist.CLIENT)
public final class FCPParticleRenderTypes {
   private static ShaderInstance softShader;
   private static RenderTarget depthCopy;
   private static Object irisApi;
   private static Method shaderPackInUse;
   private static boolean irisLookedUp;
   private static final ParticleRenderType NO_DEPTH_WRITE = new ParticleRenderType() {
      public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
         return FCPParticleRenderTypes.setUp(tesselator);
      }

      @Override
      public String toString() {
         return "FCP_NO_DEPTH_WRITE";
      }
   };
   public static final ParticleRenderType SOFT = new ParticleRenderType() {
      public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
         FCPParticleRenderTypes.copySceneDepth();
         BufferBuilder builder = FCPParticleRenderTypes.setUp(tesselator);
         RenderSystem.setShaderTexture(1, FCPParticleRenderTypes.depthCopy.getDepthTextureId());
         RenderSystem.setShader(() -> FCPParticleRenderTypes.softShader);
         return builder;
      }

      @Override
      public String toString() {
         return "FCP_SOFT";
      }
   };

   private static void copySceneDepth() {
      Minecraft mc = Minecraft.getInstance();
      RenderTarget particlesTarget = mc.levelRenderer.getParticlesTarget();
      RenderTarget scene = particlesTarget != null ? particlesTarget : mc.getMainRenderTarget();
      if (depthCopy == null) {
         depthCopy = new TextureTarget(scene.width, scene.height, true, Minecraft.ON_OSX);
      } else if (depthCopy.width != scene.width || depthCopy.height != scene.height) {
         depthCopy.resize(scene.width, scene.height, Minecraft.ON_OSX);
      }

      depthCopy.copyDepthFrom(scene);
      scene.bindWrite(true);
   }

   private FCPParticleRenderTypes() {
   }

   public static ParticleRenderType noDepthWrite() {
      return shaderPackInUse() ? ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT : NO_DEPTH_WRITE;
   }

   public static boolean shaderPackInUse() {
      if (!irisLookedUp) {
         irisLookedUp = true;

         try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            irisApi = api.getMethod("getInstance").invoke(null);
            shaderPackInUse = api.getMethod("isShaderPackInUse");
         } catch (ReflectiveOperationException | LinkageError e) {
            shaderPackInUse = null;
         }
      }

      if (shaderPackInUse == null) {
         return false;
      }

      try {
         return (Boolean)shaderPackInUse.invoke(irisApi);
      } catch (ReflectiveOperationException e) {
         return false;
      }
   }

   private static BufferBuilder setUp(Tesselator tesselator) {
      RenderSystem.depthMask(false);
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
      return tesselator.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
   }

   @SubscribeEvent
   public static void registerShaders(RegisterShadersEvent event) throws IOException {
      event.registerShader(
         new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("fcp", "soft_particle"), DefaultVertexFormat.PARTICLE),
         shader -> softShader = shader
      );
   }
}
