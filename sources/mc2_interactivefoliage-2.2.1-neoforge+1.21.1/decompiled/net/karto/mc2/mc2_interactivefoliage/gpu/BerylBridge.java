package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;

final class BerylBridge {
   static final String REGION = "UBO 2";
   private static final boolean LOADED = ModTemplate.xplat().isModLoaded("beryl") && ModTemplate.xplat().isModLoaded("vulkanmod");
   private static final int VERTEX_STAGE = 1;
   private static final String LIT_LIGHT_TEXTURE = "LightTexture";
   private static final String SHADOW_LIGHT_TEXTURE = "Sampler2";
   private static final Map<Object, Object> UNDER = new IdentityHashMap<>();
   private static Object litPipeline;
   private static Object shadowPipeline;
   private static String builtFor;
   private static int litFreeBinding;
   private static int shadowFreeBinding;
   private static int freeBinding;
   private static String lightTexture = "LightTexture";
   private static int normalLocation;
   private static int swayLocation;
   private static boolean litFailed;
   private static boolean shadowFailed;
   private static final int[] CURVED = new int[256];
   private static Object legacyPipeline;
   private static String legacyBuiltFor;
   private static Object legacyShadowPipeline;

   private BerylBridge() {
   }

   static boolean light(Object vertexFormat, int normalAt, int swayAt, int swaySize, int interactionSize, Object... pipelines) {
      if (!LOADED) {
         return false;
      }

      normalLocation = normalAt;
      swayLocation = swayAt;
      boolean shadow = false;

      try {
         String stage = BerylBridge.Names.stage();
         shadow = "SHADOW_MAP".equals(stage);
         boolean terrain = "TERRAIN".equals(stage);
         if (shadow && !shadowFailed || terrain && !litFailed) {
            String options = BerylBridge.Names.options();
            if (!options.equals(builtFor)) {
               unlight();

               for (Object built : new Object[]{litPipeline, shadowPipeline}) {
                  if (built != null) {
                     BerylBridge.Names.SCHEDULE_CLEAN_UP.invoke(built);
                  }
               }

               litPipeline = null;
               shadowPipeline = null;
               builtFor = options;
            }

            Object under;
            if (shadow) {
               if (shadowPipeline == null) {
                  shadowPipeline = BerylBridge.Names.buildShadow(vertexFormat, swaySize, interactionSize);
               }

               under = shadowPipeline;
               freeBinding = shadowFreeBinding;
               lightTexture = "Sampler2";
            } else {
               if (litPipeline == null) {
                  litPipeline = BerylBridge.Names.buildLit(vertexFormat, swaySize, interactionSize);
               }

               under = litPipeline;
               freeBinding = litFreeBinding;
               lightTexture = "LightTexture";
            }

            if (under == null) {
               fail(shadow, null);
               return false;
            }

            for (Object pipeline : pipelines) {
               if (!UNDER.containsKey(pipeline) && BerylBridge.Names.GET_PIPELINE.invoke(pipeline) == null) {
                  unlight();
                  return false;
               }
            }

            for (Object pipeline : pipelines) {
               if (UNDER.put(pipeline, under) != under) {
                  BerylBridge.Names.REDIRECT.invoke(pipeline, under);
               }
            }

            return true;
         } else {
            unlight();
            return false;
         }
      } catch (Throwable e) {
         fail(shadow, e);
         return false;
      }
   }

   private static void fail(boolean shadow, Throwable cause) {
      if (shadow) {
         shadowFailed = true;
      } else {
         litFailed = true;
      }

      String what = shadow ? "foliage casts no shadow under Beryl" : "foliage is drawn without Beryl's light and shadows";
      if (cause == null) {
         ModTemplate.LOGGER.warn("Beryl's shaders are not the ones the GPU foliage renderer knows how to follow; " + what);
      } else {
         ModTemplate.LOGGER.warn("The GPU foliage renderer can't draw through Beryl's shaders; " + what, cause);
      }

      try {
         unlight();
      } catch (Throwable e) {
         UNDER.clear();
      }
   }

   static String globals() {
      return "UBO " + freeBinding;
   }

   static String sway() {
      return "UBO " + (freeBinding + 1);
   }

   static String interaction() {
      return "UBO " + (freeBinding + 2);
   }

   static String lightTexture() {
      return lightTexture;
   }

   static boolean straightensColours() {
      if (LOADED && !litFailed) {
         try {
            return (Boolean)BerylBridge.Shared.SRGB_COLOURS.invoke(null);
         } catch (Throwable e) {
            return false;
         }
      } else {
         return false;
      }
   }

   static int beforeStraightening(int packed) {
      return packed & 0xFF000000 | CURVED[packed >> 16 & 0xFF] << 16 | CURVED[packed >> 8 & 0xFF] << 8 | CURVED[packed & 0xFF];
   }

   static int materialBits(Object blockState) {
      if (!LOADED) {
         return 0;
      }

      try {
         Method blockId = BerylBridge.Shared.blockId(blockState);
         return blockId == null ? 0 : Math.max((Integer)blockId.invoke(null, blockState), 0) << 8;
      } catch (Throwable e) {
         return 0;
      }
   }

   static Object legacyLit(Object vertexFormat, int normalAt, int swayAt) {
      if (LOADED && !litFailed) {
         try {
            if ((Boolean)BerylBridge.Shared.USING_SHADERS.invoke(null) && "TERRAIN".equals(String.valueOf(BerylBridge.Shared.STAGE.invoke(null)))) {
               String options = BerylBridge.Shared.options();
               if (!options.equals(legacyBuiltFor)) {
                  if (legacyPipeline != null) {
                     legacyPipeline.getClass().getMethod("scheduleCleanUp").invoke(legacyPipeline);
                  }

                  legacyPipeline = BerylBridge.Shared.buildLegacyLit(vertexFormat, normalAt, swayAt, options);
                  legacyBuiltFor = options;
                  if (legacyPipeline == null) {
                     fail(false, null);
                  }
               }

               return legacyPipeline;
            } else {
               return null;
            }
         } catch (Throwable e) {
            legacyPipeline = null;
            fail(false, e);
            return null;
         }
      } else {
         return null;
      }
   }

   static Object legacyShadow(Object vertexFormat, int normalAt, int swayAt) {
      if (LOADED && !shadowFailed) {
         try {
            if ((Boolean)BerylBridge.Shared.USING_SHADERS.invoke(null) && "SHADOW_MAP".equals(String.valueOf(BerylBridge.Shared.STAGE.invoke(null)))) {
               if (legacyShadowPipeline == null) {
                  legacyShadowPipeline = BerylBridge.Shared.buildLegacyShadow(vertexFormat, normalAt, swayAt);
                  if (legacyShadowPipeline == null) {
                     fail(true, null);
                  }
               }

               return legacyShadowPipeline;
            } else {
               return null;
            }
         } catch (Throwable e) {
            legacyShadowPipeline = null;
            fail(true, e);
            return null;
         }
      } else {
         return null;
      }
   }

   private static void unlight() throws ReflectiveOperationException {
      for (Object pipeline : UNDER.keySet()) {
         BerylBridge.Names.RESET.invoke(pipeline);
      }

      UNDER.clear();
   }

   static {
      for (int i = 0; i < CURVED.length; i++) {
         CURVED[i] = (int)Math.round(Math.pow(i / 255.0, 0.45454545454545453) * 255.0);
      }
   }

   private static final class Names {
      private static final String VULKAN = "net.vulkanmod.vulkan.shader.";
      static final Method USING_SHADERS;
      static final Method STAGE;
      static final Method[] OPTIONS;
      static final Method SRGB_COLOURS;
      static final Method GET_PIPELINE;
      static final Method REDIRECT;
      static final Method RESET;
      static final Method SCHEDULE_CLEAN_UP;
      private static Method blockId;
      private static boolean blockIdSought;
      private static final String[] DEFINES;

      static Method blockId(Object blockState) throws ReflectiveOperationException {
         if (!blockIdSought) {
            blockIdSought = true;

            for (Method method : Class.forName("net.beryl.render.ShaderRendererResources").getMethods()) {
               if (method.getName().equals("getBlockId") && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(blockState)) {
                  blockId = method;
               }
            }
         }

         return blockId;
      }

      static String stage() throws ReflectiveOperationException {
         return USING_SHADERS.invoke(null) ? String.valueOf(STAGE.invoke(null)) : null;
      }

      static String options() throws ReflectiveOperationException {
         StringBuilder options = new StringBuilder();

         for (Method option : OPTIONS) {
            options.append((char)(option.invoke(null) ? '1' : '0'));
         }

         return options.toString();
      }

      static Object buildLit(Object vertexFormat, int swaySize, int interactionSize) throws ReflectiveOperationException {
         String options = options();
         List<String> defines = new ArrayList<>();

         for (int i = 0; i < DEFINES.length; i++) {
            if (options.charAt(i) == '1') {
               defines.add(DEFINES[i]);
            }
         }

         boolean coloredShadows = options.charAt(0) == '1';
         Object path = shaderPath("terrain");
         String terrainVertex = load(path, "terrain.vsh", defines);
         String fragment = load(path, "terrain.fsh", defines);
         if (terrainVertex != null && fragment != null) {
            int free = coloredShadows ? 8 : 6;
            String vertex = BerylFoliageShader.vertex(terrainVertex, readSway(), free, BerylBridge.normalLocation, BerylBridge.swayLocation);
            if (vertex == null) {
               return null;
            }

            Class<?> configs = Class.forName("net.beryl.render.shader.BerylPipelineConfigs");
            Object config = Class.forName("net.vulkanmod.vulkan.shader.PipelineConfig").getMethod("builder").invoke(null);
            Method addBlock = config.getClass().getMethod("addUB", Class.forName("net.vulkanmod.vulkan.shader.PipelineConfig$UB"));
            addBlock.invoke(config, configs.getField("COMMON_UB0").get(null));
            addBlock.invoke(config, configs.getField("COMMON_UB1").get(null));
            addSwayBlocks(config, free, swaySize, interactionSize);
            Method addTexture = config.getClass().getMethod("addImageDescriptor", int.class, String.class, String.class, int.class);
            addTexture.invoke(config, 3, "sampler2D", "Sampler0", 0);
            addTexture.invoke(config, 4, "sampler2D", "LightTexture", 2);
            addTexture.invoke(config, 5, "sampler2D", "ShadowMap", 3);
            if (coloredShadows) {
               addTexture.invoke(config, 6, "sampler2D", "ShadowMap1", 4);
               addTexture.invoke(config, 7, "sampler2D", "ShadowColor", 5);
            }

            BerylBridge.litFreeBinding = free;
            return pipeline(vertexFormat, "mc2_foliage_beryl", config, vertex, fragment);
         } else {
            return null;
         }
      }

      static Object buildShadow(Object vertexFormat, int swaySize, int interactionSize) throws ReflectiveOperationException {
         Object path = shaderPath("shadow");
         String shadowVertex = load(path, "shadow.vsh", null);
         String fragment = load(path, "shadow.fsh", null);
         Class<?> loader = Class.forName("net.vulkanmod.render.shader.ShaderLoadUtil");
         Object json = loader.getMethod("getJsonConfig", String.class, String.class).invoke(null, path, "shadow");
         if (shadowVertex != null && fragment != null && json != null) {
            Class<?> configClass = Class.forName("net.vulkanmod.vulkan.shader.PipelineConfig");
            Object beryls = null;

            for (Method method : configClass.getMethods()) {
               if (method.getName().equals("fromJson") && method.getParameterCount() == 2) {
                  beryls = method.invoke(null, "shadow", json);
               }
            }

            if (beryls == null) {
               return null;
            }

            Class<?> block = Class.forName("net.vulkanmod.vulkan.shader.PipelineConfig$UB");
            Object config = configClass.getMethod("builder").invoke(null);
            Method addBlock = config.getClass().getMethod("addUB", block);
            int last = -1;
            boolean regionFree = false;

            for (Object one : (List)configClass.getField("ubs").get(beryls)) {
               int binding = block.getField("binding").getInt(one);
               if (((List)block.getField("uniforms").get(one)).isEmpty()) {
                  if (binding != 2) {
                     return null;
                  }

                  regionFree = true;
               } else {
                  addBlock.invoke(config, one);
                  last = Math.max(last, binding);
               }
            }

            for (Object texture : (List)configClass.getField("imageDescriptors").get(beryls)) {
               config.getClass().getMethod("addImageDescriptor", texture.getClass()).invoke(config, texture);
               last = Math.max(last, (Integer)texture.getClass().getMethod("binding").invoke(texture));
            }

            if (regionFree && last >= 2) {
               int free = last + 1;
               String vertex = BerylFoliageShader.shadowVertex(shadowVertex, readSway(), free, BerylBridge.normalLocation, BerylBridge.swayLocation);
               if (vertex == null) {
                  return null;
               }

               addSwayBlocks(config, free, swaySize, interactionSize);
               BerylBridge.shadowFreeBinding = free;
               return pipeline(vertexFormat, "mc2_foliage_beryl_shadow", config, vertex, fragment);
            } else {
               return null;
            }
         } else {
            return null;
         }
      }

      private static Object shaderPath(String folder) throws ReflectiveOperationException {
         String shaders = (String)Class.forName("net.beryl.render.util.SUtil").getField("SHADERS_PATH").get(null);
         return Class.forName("net.vulkanmod.render.shader.ShaderLoadUtil")
            .getMethod("resolveShaderPath", String.class, String.class)
            .invoke(null, shaders, folder);
      }

      private static String load(Object path, String name, List<String> defines) throws ReflectiveOperationException {
         return (String)Class.forName("net.vulkanmod.render.shader.ShaderLoadUtil")
            .getMethod("loadShader", String.class, String.class, List.class)
            .invoke(null, path, name, defines);
      }

      private static void addSwayBlocks(Object config, int free, int swaySize, int interactionSize) throws ReflectiveOperationException {
         Class<?> block = Class.forName("net.vulkanmod.vulkan.shader.PipelineConfig$UB");
         Method addBlock = config.getClass().getMethod("addUB", block);
         Method blockBuilder = block.getMethod("builder", int.class, int.class);
         int[][] sized = new int[][]{{2, 160}, {free, 56}, {free + 1, swaySize}, {free + 2, interactionSize}};

         for (int[] one : sized) {
            Object builder = blockBuilder.invoke(null, one[0], 1);
            builder.getClass().getMethod("setSize", int.class).invoke(builder, one[1]);
            addBlock.invoke(config, builder.getClass().getMethod("build").invoke(builder));
         }
      }

      private static Object pipeline(Object vertexFormat, String name, Object config, String vertex, String fragment) throws ReflectiveOperationException {
         Object built = config.getClass().getMethod("build").invoke(config);
         Class<?> builderClass = Class.forName("net.vulkanmod.vulkan.shader.Pipeline$Builder");
         Object builder = null;

         for (Constructor<?> constructor : builderClass.getConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 2 && parameters[1] == String.class) {
               builder = constructor.newInstance(vertexFormat, name);
            }
         }

         if (builder == null) {
            return null;
         }

         builderClass.getMethod("applyConfig", built.getClass()).invoke(builder, built);
         Class<?> kind = Class.forName("net.vulkanmod.vulkan.shader.SPIRVUtils$ShaderKind");
         Method setSource = builderClass.getMethod("setShaderSrc", kind, String.class);
         setSource.invoke(builder, enumValue(kind, "VERTEX_SHADER"), vertex);
         setSource.invoke(builder, enumValue(kind, "FRAGMENT_SHADER"), fragment);
         return builderClass.getMethod("createGraphicsPipeline").invoke(builder);
      }

      private static Object enumValue(Class<?> type, String name) {
         return Enum.valueOf(type, name);
      }

      private static String readSway() {
         String path = "/assets/mc2_interactivefoliage/shaders/include/sway.glsl";

         try (InputStream in = BerylBridge.class.getResourceAsStream(path)) {
            if (in == null) {
               throw new IllegalStateException("Missing " + path);
            } else {
               return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
         } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
         }
      }

      static {
         try {
            Class<?> rendering = Class.forName("net.beryl.render.RenderingPipeline");
            USING_SHADERS = rendering.getMethod("isUsingShaderPipeline");
            STAGE = rendering.getMethod("getRenderingStage");
            SRGB_COLOURS = rendering.getMethod("useSrgbColors");
            OPTIONS = new Method[]{
               rendering.getMethod("coloredShadows"), rendering.getMethod("texturedSun"), rendering.getMethod("wavingWater"), rendering.getMethod("SSREnabled")
            };
            Class<?> graphics = Class.forName("net.vulkanmod.vulkan.shader.GraphicsPipeline");
            GET_PIPELINE = Class.forName("net.vulkanmod.interfaces.shader.ExtendedRenderPipeline").getMethod("getPipeline");
            Class<?> redirecting = Class.forName("net.beryl.render.ShaderRenderPipeline");
            REDIRECT = redirecting.getMethod("redirectPipeline", graphics);
            RESET = redirecting.getMethod("resetPipeline");
            SCHEDULE_CLEAN_UP = Class.forName("net.vulkanmod.vulkan.shader.Pipeline").getMethod("scheduleCleanUp");
         } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
         }

         DEFINES = new String[]{"COLORED_SHADOWS", "TEXTURED_SUN", "WATER_WAVING", "SSR"};
      }
   }

   private static final class Shared {
      static final Method USING_SHADERS;
      static final Method STAGE;
      static final Method SRGB_COLOURS;
      static final Method[] OPTIONS;
      private static final String[] DEFINES = new String[]{"COLORED_SHADOWS", "TEXTURED_SUN", "WATER_WAVING"};
      private static Method blockId;
      private static boolean blockIdSought;

      static String options() throws ReflectiveOperationException {
         StringBuilder options = new StringBuilder();

         for (Method option : OPTIONS) {
            options.append((char)(option.invoke(null) ? '1' : '0'));
         }

         return options.toString();
      }

      static Method blockId(Object blockState) throws ReflectiveOperationException {
         if (!blockIdSought) {
            blockIdSought = true;

            for (Method method : Class.forName("net.beryl.render.ShaderRendererResources").getMethods()) {
               if (method.getName().equals("getBlockId") && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(blockState)) {
                  blockId = method;
               }
            }
         }

         return blockId;
      }

      static Object buildLegacyLit(Object vertexFormat, int normalAt, int swayAt, String options) throws ReflectiveOperationException {
         List<String> defines = new ArrayList<>();

         for (int i = 0; i < DEFINES.length; i++) {
            if (options.charAt(i) == '1') {
               defines.add(DEFINES[i]);
            }
         }

         boolean coloredShadows = options.charAt(0) == '1';
         Class<?> loader = Class.forName("net.vulkanmod.render.shader.ShaderLoadUtil");
         String shaders = (String)Class.forName("net.beryl.render.util.SUtil").getField("SHADERS_PATH").get(null);
         Object path = loader.getMethod("resolveShaderPath", String.class, String.class).invoke(null, shaders, "terrain");
         Method load = loader.getMethod("loadShader", String.class, String.class, List.class);
         String terrainVertex = (String)load.invoke(null, path, "terrain.vsh", defines);
         String fragment = (String)load.invoke(null, path, "terrain.fsh", defines);
         if (terrainVertex != null && fragment != null) {
            int free = coloredShadows ? 7 : 5;
            String vertex = BerylFoliageShader.legacyVertex(
               terrainVertex,
               VulkanLegacyDraw.swayDeclarations(free),
               "mc2_sway(Position + mc2_RegionOffset.xyz, mc2_RegionOffset.xyz, ivec3(mc2_CameraBlock.xyz), mc2_CameraOffset.xyz, mc2_GameTime, SwayCell, SwayWeights)",
               normalAt,
               swayAt,
               true
            );
            if (vertex == null) {
               return null;
            }

            Class<?> configs = Class.forName("net.beryl.render.shader.BerylPipelineConfigs");
            Object[] blocks = new Object[]{configs.getField("COMMON_UB0").get(null), configs.getField("COMMON_UB1").get(null)};
            Object[][] textures = coloredShadows
               ? new Object[][]{{2, "Sampler0", 0}, {3, "LightTexture", 2}, {4, "ShadowMap", 3}, {5, "ShadowMap1", 4}, {6, "ShadowColor", 5}}
               : new Object[][]{{2, "Sampler0", 0}, {3, "LightTexture", 2}, {4, "ShadowMap", 3}};
            return VulkanLegacyDraw.berylPipeline(vertexFormat, blocks, free, textures, vertex, fragment);
         } else {
            return null;
         }
      }

      static Object buildLegacyShadow(Object vertexFormat, int normalAt, int swayAt) throws ReflectiveOperationException {
         Class<?> loader = Class.forName("net.vulkanmod.render.shader.ShaderLoadUtil");
         String shaders = (String)Class.forName("net.beryl.render.util.SUtil").getField("SHADERS_PATH").get(null);
         Object path = loader.getMethod("resolveShaderPath", String.class, String.class).invoke(null, shaders, "shadow");
         Method load = loader.getMethod("loadShader", String.class, String.class, List.class);
         String shadowVertex = (String)load.invoke(null, path, "shadow.vsh", null);
         String fragment = (String)load.invoke(null, path, "shadow.fsh", null);
         if (shadowVertex != null && fragment != null) {
            int free = 4;
            String vertex = BerylFoliageShader.legacyVertex(
               shadowVertex,
               VulkanLegacyDraw.swayDeclarations(free),
               "mc2_sway(Position + mc2_RegionOffset.xyz, mc2_RegionOffset.xyz, ivec3(mc2_CameraBlock.xyz), mc2_CameraOffset.xyz, mc2_GameTime, SwayCell, SwayWeights)",
               normalAt,
               swayAt,
               false
            );
            if (vertex == null) {
               return null;
            }

            Object[] blocks = new Object[]{
               VulkanLegacyDraw.block(0, 1, new String[][]{{"mat4", "MVP"}, {"mat4", "ModelViewMat"}, {"mat4", "LightSpaceMat"}}),
               VulkanLegacyDraw.block(
                  1,
                  31,
                  new String[][]{{"vec4", "ColorModulator"}, {"vec4", "FogColor"}, {"float", "FogStart"}, {"float", "FogEnd"}, {"float", "ShadowDistortion"}}
               )
            };
            Object[][] textures = new Object[][]{{2, "Sampler0", 0}, {3, "Sampler2", 2}};
            return VulkanLegacyDraw.berylPipeline(vertexFormat, blocks, free, textures, vertex, fragment);
         } else {
            return null;
         }
      }

      static {
         try {
            Class<?> rendering = Class.forName("net.beryl.render.RenderingPipeline");
            USING_SHADERS = rendering.getMethod("isUsingShaderPipeline");
            STAGE = rendering.getMethod("getRenderingStage");
            SRGB_COLOURS = rendering.getMethod("useSrgbColors");
            OPTIONS = new Method[]{rendering.getMethod("coloredShadows"), rendering.getMethod("texturedSun"), rendering.getMethod("wavingWater")};
         } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
         }
      }
   }
}
