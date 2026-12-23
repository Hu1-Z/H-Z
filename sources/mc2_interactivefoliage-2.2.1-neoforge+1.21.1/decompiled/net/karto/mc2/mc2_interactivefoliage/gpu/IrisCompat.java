package net.karto.mc2.mc2_interactivefoliage.gpu;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

final class IrisCompat {
   private static final boolean IRIS = ModTemplate.xplat().isModLoaded("iris");

   private IrisCompat() {
   }

   static boolean shaderPackInUse() {
      return IRIS && IrisFoliageShaders.shaderPackInUse();
   }

   static boolean renderingShadows() {
      return IRIS && IrisFoliageShaders.renderingShadows();
   }

   static boolean programsReady() {
      return IRIS && IrisFoliageShaders.ready();
   }

   static boolean hasShadowProgram() {
      return IRIS && IrisFoliageShaders.hasShadowProgram();
   }

   static int programGeneration() {
      return IRIS ? IrisFoliageShaders.generation() : 0;
   }

   static VertexFormat shaderPackFormat() {
      return IrisFoliageShaders.FORMAT;
   }

   static VertexFormat shaderPackMeshFormat() {
      return IrisVertexFormats.TERRAIN;
   }

   static void setUp(IrisCompat.ShadowDraw drawShadow) {
      if (IRIS) {
         IrisFoliageShaders.setUp(drawShadow);
      }
   }

   static ShaderInstance program(boolean shadowPass, boolean solid) {
      return IRIS ? IrisFoliageShaders.program(shadowPass, solid) : null;
   }

   static void setSwayUniforms(
      ShaderInstance program,
      float intensity,
      float calmSway,
      Vector4f edge,
      int cameraX,
      int cameraY,
      int cameraZ,
      float offsetX,
      float offsetY,
      float offsetZ,
      float gameTime,
      Vector4f weather,
      Vector3f subLevelDown,
      float subLevelWindX,
      float subLevelWindZ,
      Vector3f subLevelHang
   ) {
      if (IRIS) {
         IrisFoliageShaders.setSwayUniforms(
            program,
            intensity,
            calmSway,
            edge.x,
            edge.y,
            edge.z,
            edge.w,
            cameraX,
            cameraY,
            cameraZ,
            offsetX,
            offsetY,
            offsetZ,
            gameTime,
            weather,
            subLevelDown,
            subLevelWindX,
            subLevelWindZ,
            subLevelHang
         );
      }
   }

   static void beginBlock(BufferBuilder builder, BlockState state, int x, int y, int z) {
      if (IRIS) {
         IrisFoliageShaders.beginBlock(builder, state, x, y, z);
      }
   }

   static void endBlock(BufferBuilder builder) {
      if (IRIS) {
         IrisFoliageShaders.endBlock(builder);
      }
   }

   static boolean hasOpaquePrograms() {
      return IRIS && IrisFoliageShaders.hasOpaquePrograms();
   }

   static void setTerrainPhase(boolean solid) {
      if (IRIS) {
         IrisFoliageShaders.setTerrainPhase(solid);
      }
   }

   static void inTerrainPhase(Runnable draw) {
      if (!IRIS) {
         draw.run();
      } else {
         Object previous = IrisFoliageShaders.beginTerrainPhase();

         try {
            draw.run();
         } finally {
            IrisFoliageShaders.endTerrainPhase(previous);
         }
      }
   }

   @FunctionalInterface
   interface ShadowDraw {
      void draw(Matrix4f var1, Matrix4f var2, double var3, double var5, double var7);
   }
}
