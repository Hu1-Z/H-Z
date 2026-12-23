package net.karto.mc2.mc2_interactivefoliage.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.pipeline.WorldRenderingPhase;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.pipeline.programs.ShaderKey;
import net.irisshaders.iris.shaderpack.loading.ProgramId;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.shaderpack.programs.ProgramSource;
import net.irisshaders.iris.vertices.BlockSensitiveBufferBuilder;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.karto.mc2.mc2_interactivefoliage.mixin.iris.IrisRenderingPipelineAccessor;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;

public final class IrisFoliageShaders {
   public static final VertexFormat FORMAT = format();
   private static final ThreadLocal<Boolean> BUILDING = ThreadLocal.withInitial(() -> false);
   private static final Pattern POSITION_INPUT = Pattern.compile("\\bin\\s+vec3\\s+iris_Position\\s*;");
   private static final Pattern POSITION = Pattern.compile("\\biris_Position\\b");
   private static final Pattern MAIN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(?:void\\s*)?\\)");
   private static final String SWAYED_POSITION = "mc2_swayedPosition";
   private static boolean configured;
   private static IrisRenderingPipeline owner;
   private static ShaderInstance main;
   private static ShaderInstance shadow;
   private static ShaderInstance mainSolid;
   private static ShaderInstance shadowSolid;
   private static int generation;
   private static IrisCompat.ShadowDraw foliageShadowDraw;
   private static final String SWAY_SHADER = "// Added by MC2 - Interactive Foliage: the foliage it draws sways as it does without a shader pack.\nin float SwayCell;\nin float SwayWeights;\nuniform float mc2_SwayIntensity;\nuniform float mc2_CalmSway;\nuniform vec4 mc2_SwayEdge;\nuniform vec4 mc2_Weather;\nuniform ivec3 mc2_CameraBlockPos;\nuniform vec3 mc2_CameraOffset;\nuniform float mc2_GameTime;\n#define MC2_MAX_CELLS 128\nlayout(std140) uniform FoliageInteraction {\n    int mc2_CellCount;\n    vec4 mc2_CellBoundsMin;\n    vec4 mc2_CellBoundsMax;\n    vec4 mc2_CellPosition[MC2_MAX_CELLS];\n    vec4 mc2_CellForce[MC2_MAX_CELLS];\n};\n"
      + SubLevelFoliageShader.withSway(readSway(), false)
      + "\nvoid main() {\n    vec3 mc2_offset = iris_ChunkOffset;\n    mc2_swayedPosition =mc2_subLevelBend(mc2_sway(iris_Position + mc2_offset, mc2_offset, mc2_CameraBlockPos,\nmc2_CameraOffset, mc2_GameTime, SwayCell, SwayWeights), SwayCell, SwayWeights, mc2_GameTime)             - mc2_offset;\n    mc2_packMain();\n}\n";

   private IrisFoliageShaders() {
   }

   private static VertexFormat format() {
      return GpuFoliageRenderer.withSwayValues(IrisVertexFormats.TERRAIN);
   }

   static void setUp(IrisCompat.ShadowDraw shadowDraw) {
      configured = true;
      foliageShadowDraw = shadowDraw;
   }

   static boolean hasOpaquePrograms() {
      return owner != null && mainSolid != null && (shadow == null || shadowSolid != null);
   }

   public static void drawShadow(Matrix4f modelView, Matrix4f projection, double cameraX, double cameraY, double cameraZ) {
      if (owner != null && shadow != null && foliageShadowDraw != null && Iris.getPipelineManager().getPipelineNullable() == owner) {
         foliageShadowDraw.draw(modelView, projection, cameraX, cameraY, cameraZ);
      }
   }

   static boolean renderingShadows() {
      return IrisApi.getInstance().isRenderingShadowPass();
   }

   static boolean shaderPackInUse() {
      return IrisApi.getInstance().isShaderPackInUse();
   }

   static boolean ready() {
      if (configured && Iris.getPipelineManager().getPipelineNullable() instanceof IrisRenderingPipeline current) {
         if (current != owner) {
            closePrograms();
            owner = current;
            generation++;
            build(current);
         }

         return main != null;
      } else {
         if (owner != null) {
            closePrograms();
            owner = null;
         }

         return false;
      }
   }

   static int generation() {
      return generation;
   }

   static ShaderInstance program(boolean shadowPass, boolean solid) {
      if (solid) {
         return shadowPass ? shadowSolid : mainSolid;
      } else {
         return shadowPass ? shadow : main;
      }
   }

   static void setSwayUniforms(
      ShaderInstance program,
      float intensity,
      float calmSway,
      float edgeMinX,
      float edgeMinZ,
      float edgeMaxX,
      float edgeMaxZ,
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
      int id = program.getId();
      GL20.glUniform3f(GL20.glGetUniformLocation(id, "mc2_SubLevelDown"), subLevelDown.x, subLevelDown.y, subLevelDown.z);
      GL20.glUniform2f(GL20.glGetUniformLocation(id, "mc2_SubLevelWind"), subLevelWindX, subLevelWindZ);
      GL20.glUniform3f(GL20.glGetUniformLocation(id, "mc2_SubLevelHang"), subLevelHang.x, subLevelHang.y, subLevelHang.z);
      GL20.glUniform1f(GL20.glGetUniformLocation(id, "mc2_SwayIntensity"), intensity);
      GL20.glUniform1f(GL20.glGetUniformLocation(id, "mc2_CalmSway"), calmSway);
      GL20.glUniform4f(GL20.glGetUniformLocation(id, "mc2_SwayEdge"), edgeMinX, edgeMinZ, edgeMaxX, edgeMaxZ);
      GL20.glUniform3i(GL20.glGetUniformLocation(id, "mc2_CameraBlockPos"), cameraX, cameraY, cameraZ);
      GL20.glUniform3f(GL20.glGetUniformLocation(id, "mc2_CameraOffset"), offsetX, offsetY, offsetZ);
      GL20.glUniform1f(GL20.glGetUniformLocation(id, "mc2_GameTime"), gameTime);
      GL20.glUniform4f(GL20.glGetUniformLocation(id, "mc2_Weather"), weather.x, weather.y, weather.z, weather.w);
   }

   static boolean hasShadowProgram() {
      return shadow != null;
   }

   static void beginBlock(BufferBuilder builder, BlockState state, int x, int y, int z) {
      Object2IntMap<BlockState> ids = WorldRenderingSettings.INSTANCE.getBlockStateIds();
      if (ids != null && builder instanceof BlockSensitiveBufferBuilder blocks) {
         blocks.beginBlock(ids.getOrDefault(state, -1), (byte)0, (byte)state.getLightEmission(), x, y, z);
      }
   }

   static void endBlock(BufferBuilder builder) {
      if (builder instanceof BlockSensitiveBufferBuilder blocks) {
         blocks.endBlock();
      }
   }

   static Object beginTerrainPhase() {
      WorldRenderingPipeline current = Iris.getPipelineManager().getPipelineNullable();
      if (current == null) {
         return null;
      }

      WorldRenderingPhase previous = current.getPhase();
      current.setPhase(WorldRenderingPhase.TERRAIN_CUTOUT);
      return previous;
   }

   static void setTerrainPhase(boolean solid) {
      WorldRenderingPipeline current = Iris.getPipelineManager().getPipelineNullable();
      if (current != null) {
         current.setPhase(solid ? WorldRenderingPhase.TERRAIN_SOLID : WorldRenderingPhase.TERRAIN_CUTOUT);
      }
   }

   static void endTerrainPhase(Object previous) {
      WorldRenderingPipeline current = Iris.getPipelineManager().getPipelineNullable();
      if (current != null && previous instanceof WorldRenderingPhase phase) {
         current.setPhase(phase);
      }
   }

   private static void build(IrisRenderingPipeline created) {
      IrisRenderingPipelineAccessor access = (IrisRenderingPipelineAccessor)created;
      BUILDING.set(true);

      try {
         Optional<ProgramSource> terrain = access.mc2$resolver().resolve(ProgramId.TerrainCutout);
         if (!terrain.isEmpty()) {
            main = finish(
               access.mc2$createShader(
                  "mc2_foliage",
                  terrain.get(),
                  ProgramId.TerrainCutout,
                  ShaderKey.TERRAIN_CUTOUT.getAlphaTest(),
                  FORMAT,
                  ShaderKey.TERRAIN_CUTOUT.getFogMode(),
                  false,
                  false,
                  false,
                  false,
                  false
               )
            );
            if (access.mc2$shadowRenderTargets() != null) {
               Optional<ProgramSource> shadowSource = access.mc2$resolver().resolve(ProgramId.ShadowCutout);
               if (shadowSource.isPresent()) {
                  shadow = finish(
                     access.mc2$createShadowShader(
                        "mc2_foliage_shadow",
                        shadowSource.get(),
                        ProgramId.ShadowCutout,
                        ShaderKey.SHADOW_TERRAIN_CUTOUT.getAlphaTest(),
                        FORMAT,
                        false,
                        false,
                        false,
                        false
                     )
                  );
               }
            }

            buildSolid(access);
            return;
         }

         ModTemplate.LOGGER.warn("The shader pack has no terrain program; foliage near the player is left to the chunk mesh while it is loaded");
      } catch (Throwable e) {
         closePrograms();
         ModTemplate.LOGGER
            .error("Could not build the foliage programs for this shader pack; foliage near the player is left to the chunk mesh while it is loaded", e);
         return;
      } finally {
         BUILDING.set(false);
      }
   }

   private static ShaderInstance finish(ShaderInstance program) {
      int id = program.getId();
      if (GlStateManager.glGetProgrami(id, 35714) == 0) {
         throw new IllegalStateException("Linking failed: " + GlStateManager.glGetProgramInfoLog(id, 32768));
      }

      int index = GL31.glGetUniformBlockIndex(id, "FoliageInteraction");
      if (index != -1) {
         GL31.glUniformBlockBinding(id, index, 12);
      }

      return program;
   }

   private static void closePrograms() {
      main = null;
      shadow = null;
      mainSolid = null;
      shadowSolid = null;
   }

   private static void buildSolid(IrisRenderingPipelineAccessor access) {
      try {
         Optional<ProgramSource> terrain = access.mc2$resolver().resolve(ProgramId.TerrainSolid);
         if (terrain.isEmpty()) {
            return;
         }

         ShaderInstance solid = finish(
            access.mc2$createShader(
               "mc2_foliage_solid",
               terrain.get(),
               ProgramId.TerrainSolid,
               ShaderKey.TERRAIN_SOLID.getAlphaTest(),
               FORMAT,
               ShaderKey.TERRAIN_SOLID.getFogMode(),
               false,
               false,
               false,
               false,
               false
            )
         );
         ShaderInstance solidShadow = null;
         if (shadow != null) {
            Optional<ProgramSource> shadowSource = access.mc2$resolver().resolve(ProgramId.ShadowSolid);
            if (shadowSource.isEmpty()) {
               return;
            }

            solidShadow = finish(
               access.mc2$createShadowShader(
                  "mc2_foliage_shadow_solid",
                  shadowSource.get(),
                  ProgramId.ShadowSolid,
                  ShaderKey.TERRAIN_SOLID.getAlphaTest(),
                  FORMAT,
                  false,
                  false,
                  false,
                  false
               )
            );
         }

         mainSolid = solid;
         shadowSolid = solidShadow;
      } catch (Throwable e) {
         ModTemplate.LOGGER
            .warn(
               "Could not build the solid foliage programs for this shader pack; Fast leaves near the player are left to the chunk mesh while it is loaded", e
            );
      }
   }

   public static boolean isBuilding() {
      return BUILDING.get();
   }

   public static String patchVertex(String vertex) {
      if (count(POSITION_INPUT, vertex) != 1) {
         throw new IllegalStateException("Expected one position input in the translated vertex shader");
      }

      if (count(MAIN, vertex) != 1) {
         throw new IllegalStateException("Expected one main function in the translated vertex shader");
      }

      String patched = POSITION.matcher(vertex).replaceAll("mc2_swayedPosition");
      patched = patched.replaceFirst("\\bin\\s+vec3\\s+mc2_swayedPosition\\s*;", "in vec3 iris_Position;\nvec3 mc2_swayedPosition;");
      patched = MAIN.matcher(patched).replaceFirst("void mc2_packMain()");
      return patched + "\n" + SWAY_SHADER;
   }

   private static int count(Pattern pattern, String text) {
      Matcher matcher = pattern.matcher(text);
      int found = 0;

      while (matcher.find()) {
         found++;
      }

      return found;
   }

   private static String readSway() {
      String path = "/assets/mc2_interactivefoliage/shaders/include/sway.glsl";

      try (InputStream in = IrisFoliageShaders.class.getResourceAsStream(path)) {
         if (in == null) {
            throw new IllegalStateException("Missing " + path);
         } else {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
         }
      } catch (IOException e) {
         throw new IllegalStateException("Could not read " + path, e);
      }
   }
}
