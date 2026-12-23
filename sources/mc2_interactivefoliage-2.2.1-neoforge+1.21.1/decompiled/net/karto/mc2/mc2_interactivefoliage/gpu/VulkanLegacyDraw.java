package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.LongBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Supplier;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;

final class VulkanLegacyDraw {
   private static final String VULKAN = "net.vulkanmod.vulkan.";
   private static final int VERTEX_STAGE = 1;
   private static final int FRAGMENT_STAGE = 16;
   private static final int TRIANGLES = 4;
   private static final int BLOCK_BITS = 1048575;
   private static final ByteBuffer VECTORS = ByteBuffer.allocateDirect(80).order(ByteOrder.nativeOrder());
   private static final int REGION_OFFSET = 0;
   private static final int CAMERA_BLOCK = 16;
   private static final int CAMERA_OFFSET = 32;
   private static final int SWAY_EDGE = 48;
   private static final int WEATHER = 64;
   private static float swayIntensity;
   private static float calmSway;
   private static float gameTime;
   private static float alphaCutout;
   private static ByteBuffer cells;
   private static Object pipeline;
   private static Object drawn;
   private static Object format;
   private static int normalAt;
   private static int swayAt;
   private static boolean failed;
   private static final LongBuffer BUFFER = MemoryUtil.memAllocLong(1);
   private static final LongBuffer OFFSET = MemoryUtil.memAllocLong(1);

   private VulkanLegacyDraw() {
   }

   static boolean ready(Object vertexFormat, int normalLocation, int swayLocation, ByteBuffer cellData) {
      if (failed) {
         return false;
      }

      if (pipeline != null) {
         return true;
      }

      try {
         cells = cellData;
         format = vertexFormat;
         normalAt = normalLocation;
         swayAt = swayLocation;
         VulkanLegacyDraw.Names.registerSuppliers();
         pipeline = VulkanLegacyDraw.Names.build(vertexFormat, swayLocation);
         return true;
      } catch (Throwable e) {
         failed = true;
         ModTemplate.LOGGER.warn("The GPU foliage renderer can't draw through VulkanMod; foliage is left to its chunk meshes", e);
         return false;
      }
   }

   static boolean built() {
      return pipeline != null && !failed;
   }

   static boolean failed() {
      return failed;
   }

   static boolean begin(
      Matrix4f modelView,
      Matrix4f projection,
      int cameraBlockX,
      int cameraBlockY,
      int cameraBlockZ,
      float cameraOffsetX,
      float cameraOffsetY,
      float cameraOffsetZ,
      float time,
      float intensity,
      float calm,
      float edgeX,
      float edgeY,
      float edgeZ,
      float edgeW,
      float weatherX,
      float weatherY,
      float weatherZ,
      float weatherW
   ) {
      put(16, cameraBlockX & 1048575, cameraBlockY & 1048575, cameraBlockZ & 1048575, 0.0F);
      put(32, cameraOffsetX, cameraOffsetY, cameraOffsetZ, 0.0F);
      put(48, edgeX, edgeY, edgeZ, edgeW);
      put(64, weatherX, weatherY, weatherZ, weatherW);
      swayIntensity = intensity;
      calmSway = calm;
      gameTime = time;
      if (modelView == null) {
         drawn = BerylBridge.legacyShadow(format, normalAt, swayAt);
         return drawn != null;
      }

      Object beryls = BerylBridge.legacyLit(format, normalAt, swayAt);
      drawn = beryls != null ? beryls : pipeline;

      try {
         matrices(modelView, projection);
         VulkanLegacyDraw.Names.SET_TOPOLOGY.invoke(null, 4);
      } catch (Throwable e) {
         fail(e);
      }

      return !failed;
   }

   static void cutout(float below) {
      alphaCutout = below;
   }

   static void region(Object vertexBuffer, float x, float y, float z, int longestRunVertices) {
      if (!failed) {
         put(0, x, y, z, 0.0F);

         try {
            Object renderer = VulkanLegacyDraw.Names.RENDERER.invoke(null);
            VulkanLegacyDraw.Names.BIND_PIPELINE.invoke(renderer, drawn);
            VulkanLegacyDraw.Names.BIND_TEXTURES.invoke(null, drawn);
            VulkanLegacyDraw.Names.BIND_UNIFORMS.invoke(renderer, drawn);
            Object buffer = VulkanLegacyDraw.Names.vulkanBuffer(vertexBuffer);
            Object commands = VulkanLegacyDraw.Names.COMMANDS.invoke(null);
            BUFFER.put(0, (Long)VulkanLegacyDraw.Names.BUFFER_ID.invoke(buffer));
            OFFSET.put(0, (Long)VulkanLegacyDraw.Names.BUFFER_OFFSET.invoke(buffer));
            VulkanLegacyDraw.Names.BIND_VERTICES.invoke(null, commands, 0, BUFFER, OFFSET);
            Object drawer = VulkanLegacyDraw.Names.DRAWER.invoke(null);
            Object quads = VulkanLegacyDraw.Names.QUAD_INDICES.invoke(drawer);
            VulkanLegacyDraw.Names.CHECK_CAPACITY.invoke(quads, longestRunVertices);
            Object indices = VulkanLegacyDraw.Names.INDEX_BUFFER.invoke(quads);
            int indexType = VulkanLegacyDraw.Names.INDEX_TYPE_VALUE.getInt(VulkanLegacyDraw.Names.INDEX_TYPE.get(indices));
            VulkanLegacyDraw.Names.BIND_INDICES.invoke(drawer, commands, indices, indexType);
         } catch (Throwable e) {
            fail(e);
         }
      }
   }

   static void run(int firstVertex, int indexCount) {
      if (!failed) {
         try {
            VulkanLegacyDraw.Names.DRAW_INDEXED.invoke(null, VulkanLegacyDraw.Names.COMMANDS.invoke(null), indexCount, 1, 0, firstVertex, 0);
         } catch (Throwable e) {
            fail(e);
         }
      }
   }

   static void end(Matrix4f modelView, Matrix4f projection) {
      try {
         matrices(modelView, projection);
      } catch (Throwable e) {
         fail(e);
      }
   }

   static Object berylPipeline(Object vertexFormat, Object[] berylBlocks, int firstFreeBinding, Object[][] textures, String vertex, String fragment) throws ReflectiveOperationException {
      Object[] blocks = new Object[berylBlocks.length + 2];
      System.arraycopy(berylBlocks, 0, blocks, 0, berylBlocks.length);
      blocks[berylBlocks.length] = VulkanLegacyDraw.Names.block(firstFreeBinding, 1, VulkanFoliageShader.SWAY_FIELDS);
      blocks[berylBlocks.length + 1] = VulkanLegacyDraw.Names.block(firstFreeBinding + 1, 1, VulkanFoliageShader.cellFields());
      return VulkanLegacyDraw.Names.pipeline(vertexFormat, "mc2_foliage_beryl", blocks, textures, vertex, fragment);
   }

   static Object block(int binding, int stage, String[][] fields) throws ReflectiveOperationException {
      return VulkanLegacyDraw.Names.block(binding, stage, fields);
   }

   static String swayDeclarations(int firstFreeBinding) {
      return VulkanFoliageShader.swayDeclarations(
         VulkanLegacyDraw.Names.readSway(), "MC2FoliageSway", VulkanFoliageShader.SWAY_FIELDS, firstFreeBinding, firstFreeBinding + 1
      );
   }

   private static void matrices(Matrix4f modelView, Matrix4f projection) throws ReflectiveOperationException {
      VulkanLegacyDraw.Names.APPLY_MODEL_VIEW.invoke(null, modelView);
      VulkanLegacyDraw.Names.APPLY_PROJECTION.invoke(null, projection);
      VulkanLegacyDraw.Names.APPLY_MVP.invoke(null, modelView, projection);
   }

   private static void put(int at, float x, float y, float z, float w) {
      VECTORS.putFloat(at, x).putFloat(at + 4, y).putFloat(at + 8, z).putFloat(at + 12, w);
   }

   private static void fail(Throwable cause) {
      if (!failed) {
         failed = true;
         ModTemplate.LOGGER.warn("The GPU foliage renderer can't draw through VulkanMod; foliage is left to its chunk meshes", cause);
      }
   }

   private static final class Names {
      static final Method RENDERER;
      static final Method DRAWER;
      static final Method COMMANDS;
      static final Method BIND_PIPELINE;
      static final Method BIND_UNIFORMS;
      static final Method BIND_TEXTURES;
      static final Method APPLY_MVP;
      static final Method APPLY_MODEL_VIEW;
      static final Method APPLY_PROJECTION;
      static final Method SET_TOPOLOGY;
      static final Method QUAD_INDICES;
      static final Method CHECK_CAPACITY;
      static final Method INDEX_BUFFER;
      static final Field INDEX_TYPE;
      static final Field INDEX_TYPE_VALUE;
      static final Method BIND_INDICES;
      static final Method BUFFER_ID;
      static final Method BUFFER_OFFSET;
      static final Method BIND_VERTICES;
      static final Method DRAW_INDEXED;
      static final Class<?> VBO;
      static final Class<?> VERTEX_BUFFER;
      private static Field vboOfVertexBuffer;
      private static Field bufferOfVbo;

      static Object vulkanBuffer(Object vertexBuffer) throws ReflectiveOperationException {
         if (vboOfVertexBuffer == null) {
            vboOfVertexBuffer = fieldOf(vertexBuffer.getClass(), VBO);
            bufferOfVbo = fieldOf(VBO, VERTEX_BUFFER);
         }

         return bufferOfVbo.get(vboOfVertexBuffer.get(vertexBuffer));
      }

      private static Field fieldOf(Class<?> owner, Class<?> type) throws NoSuchFieldException {
         for (Field field : owner.getDeclaredFields()) {
            if (field.getType() == type) {
               field.setAccessible(true);
               return field;
            }
         }

         throw new NoSuchFieldException(type.getName() + " in " + owner.getName());
      }

      static void registerSuppliers() throws ReflectiveOperationException {
         Class<?> uniforms = Class.forName("net.vulkanmod.vulkan.shader.Uniforms");
         Method mapped = Class.forName("net.vulkanmod.vulkan.util.MappedBuffer").getMethod("createFromBuffer", ByteBuffer.class);
         Map vectors = (Map)uniforms.getField("vec4f_uniformMap").get(null);
         Map matrices = (Map)uniforms.getField("mat4f_uniformMap").get(null);
         Map floats = (Map)uniforms.getField("vec1f_uniformMap").get(null);
         Map integers = (Map)uniforms.getField("vec1i_uniformMap").get(null);
         vectors.put("mc2_RegionOffset", fixed(mapped, VulkanLegacyDraw.VECTORS, 0, 16));
         vectors.put("mc2_CameraBlock", fixed(mapped, VulkanLegacyDraw.VECTORS, 16, 16));
         vectors.put("mc2_CameraOffset", fixed(mapped, VulkanLegacyDraw.VECTORS, 32, 16));
         vectors.put("mc2_SwayEdge", fixed(mapped, VulkanLegacyDraw.VECTORS, 48, 16));
         vectors.put("mc2_Weather", fixed(mapped, VulkanLegacyDraw.VECTORS, 64, 16));
         floats.put("mc2_GameTime", () -> VulkanLegacyDraw.gameTime);
         floats.put("mc2_SwayIntensity", () -> VulkanLegacyDraw.swayIntensity);
         floats.put("mc2_CalmSway", () -> VulkanLegacyDraw.calmSway);
         floats.put("mc2_AlphaCutout", () -> VulkanLegacyDraw.alphaCutout);
         ByteBuffer data = VulkanLegacyDraw.cells;
         integers.put("mc2_CellCount", () -> data.getInt(0));
         vectors.put("mc2_CellBoundsMin", fixed(mapped, data, 16, 16));
         vectors.put("mc2_CellBoundsMax", fixed(mapped, data, 32, 16));
         int positions = 48;
         int forces = positions + 2048;

         for (int i = 0; i < 32; i++) {
            matrices.put("mc2_CellPosition" + i, fixed(mapped, data, positions + i * 64, 64));
            matrices.put("mc2_CellForce" + i, fixed(mapped, data, forces + i * 64, 64));
         }
      }

      private static Supplier<Object> fixed(Method mapped, ByteBuffer data, int at, int bytes) throws ReflectiveOperationException {
         Object view = mapped.invoke(null, data.slice(at, bytes).order(ByteOrder.nativeOrder()));
         return () -> view;
      }

      static Object build(Object vertexFormat, int swayLocation) throws ReflectiveOperationException {
         Object[] blocks = new Object[]{
            block(0, 1, VulkanFoliageShader.VERTEX_FIELDS), block(1, 1, VulkanFoliageShader.cellFields()), block(2, 16, VulkanFoliageShader.FRAGMENT_FIELDS)
         };
         Object[][] textures = new Object[][]{{3, "Sampler0", 0}, {4, "Sampler2", 2}};
         return pipeline(vertexFormat, "mc2_foliage", blocks, textures, VulkanFoliageShader.vertex(readSway(), swayLocation), VulkanFoliageShader.fragment());
      }

      static Object pipeline(Object vertexFormat, String name, Object[] blocks, Object[][] textures, String vertex, String fragment) throws ReflectiveOperationException {
         String shader = "net.vulkanmod.vulkan.shader.";
         Object config = Class.forName(shader + "PipelineConfig").getMethod("builder").invoke(null);
         Method addBlock = config.getClass().getMethod("addUB", Class.forName(shader + "PipelineConfig$UB"));

         for (Object block : blocks) {
            addBlock.invoke(config, block);
         }

         Method addTexture = config.getClass().getMethod("addImageDescriptor", int.class, String.class, String.class, int.class);

         for (Object[] texture : textures) {
            addTexture.invoke(config, texture[0], "sampler2D", texture[1], texture[2]);
         }

         Object built = config.getClass().getMethod("build").invoke(config);
         Class<?> builderClass = Class.forName(shader + "Pipeline$Builder");
         Object builder = null;

         for (Constructor<?> constructor : builderClass.getConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 2 && parameters[1] == String.class) {
               builder = constructor.newInstance(vertexFormat, name);
            }
         }

         if (builder == null) {
            throw new NoSuchMethodException("Pipeline.Builder(VertexFormat, String)");
         }

         builderClass.getMethod("applyConfig", built.getClass()).invoke(builder, built);
         Class<?> kind = Class.forName(shader + "SPIRVUtils$ShaderKind");
         Method setSource = builderClass.getMethod("setShaderSrc", kind, String.class);
         setSource.invoke(builder, enumValue(kind, "VERTEX_SHADER"), vertex);
         setSource.invoke(builder, enumValue(kind, "FRAGMENT_SHADER"), fragment);
         return builderClass.getMethod("createGraphicsPipeline").invoke(builder);
      }

      static Object block(int binding, int stage, String[][] fields) throws ReflectiveOperationException {
         Class<?> block = Class.forName("net.vulkanmod.vulkan.shader.PipelineConfig$UB");
         Object builder = block.getMethod("builder", int.class, int.class).invoke(null, binding, stage);
         Method add = builder.getClass().getMethod("addUniform", String.class, String.class);

         for (String[] field : fields) {
            add.invoke(builder, field[0], field[1]);
         }

         return builder.getClass().getMethod("build").invoke(builder);
      }

      private static Object enumValue(Class<?> type, String name) {
         return Enum.valueOf(type, name);
      }

      static String readSway() {
         String path = "/assets/mc2_interactivefoliage/shaders/include/sway.glsl";

         try (InputStream in = VulkanLegacyDraw.class.getResourceAsStream(path)) {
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
            Class<?> renderer = Class.forName("net.vulkanmod.vulkan.Renderer");
            Class<?> drawer = Class.forName("net.vulkanmod.vulkan.Drawer");
            Class<?> graphics = Class.forName("net.vulkanmod.vulkan.shader.GraphicsPipeline");
            Class<?> anyPipeline = Class.forName("net.vulkanmod.vulkan.shader.Pipeline");
            Class<?> system = Class.forName("net.vulkanmod.vulkan.VRenderSystem");
            Class<?> buffer = Class.forName("net.vulkanmod.vulkan.memory.buffer.Buffer");
            Class<?> indexBuffer = Class.forName("net.vulkanmod.vulkan.memory.buffer.IndexBuffer");
            Class<?> quads = Class.forName("net.vulkanmod.vulkan.memory.buffer.index.AutoIndexBuffer");
            Class<?> commands = Class.forName("org.lwjgl.vulkan.VkCommandBuffer");
            Class<?> vulkan = Class.forName("org.lwjgl.vulkan.VK10");
            RENDERER = renderer.getMethod("getInstance");
            DRAWER = renderer.getMethod("getDrawer");
            COMMANDS = renderer.getMethod("getCommandBuffer");
            BIND_PIPELINE = renderer.getMethod("bindGraphicsPipeline", graphics);
            BIND_UNIFORMS = renderer.getMethod("uploadAndBindUBOs", anyPipeline);
            BIND_TEXTURES = Class.forName("net.vulkanmod.vulkan.texture.VTextureSelector").getMethod("bindShaderTextures", anyPipeline);
            APPLY_MVP = system.getMethod("applyMVP", Matrix4f.class, Matrix4f.class);
            APPLY_MODEL_VIEW = system.getMethod("applyModelViewMatrix", Matrix4f.class);
            APPLY_PROJECTION = system.getMethod("applyProjectionMatrix", Matrix4f.class);
            SET_TOPOLOGY = system.getMethod("setPrimitiveTopologyGL", int.class);
            QUAD_INDICES = drawer.getMethod("getQuadsIndexBuffer");
            CHECK_CAPACITY = quads.getMethod("checkCapacity", int.class);
            INDEX_BUFFER = quads.getMethod("getIndexBuffer");
            INDEX_TYPE = indexBuffer.getField("indexType");
            INDEX_TYPE_VALUE = INDEX_TYPE.getType().getDeclaredField("value");
            INDEX_TYPE_VALUE.setAccessible(true);
            BIND_INDICES = drawer.getMethod("bindIndexBuffer", commands, buffer, int.class);
            BUFFER_ID = buffer.getMethod("getId");
            BUFFER_OFFSET = buffer.getMethod("getOffset");
            BIND_VERTICES = vulkan.getMethod("vkCmdBindVertexBuffers", commands, int.class, LongBuffer.class, LongBuffer.class);
            DRAW_INDEXED = vulkan.getMethod("vkCmdDrawIndexed", commands, int.class, int.class, int.class, int.class, int.class);
            VBO = Class.forName("net.vulkanmod.render.VBO");
            VERTEX_BUFFER = Class.forName("net.vulkanmod.vulkan.memory.buffer.VertexBuffer");
         } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
         }
      }
   }
}
