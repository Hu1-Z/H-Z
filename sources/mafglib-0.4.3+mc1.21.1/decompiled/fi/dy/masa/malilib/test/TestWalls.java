package fi.dy.masa.malilib.test;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.Color4f;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

@Experimental
public class TestWalls implements AutoCloseable {
   public static final TestWalls INSTANCE = new TestWalls();
   protected final Tesselator TESSELLATOR_1 = new Tesselator(2097152);
   protected final Tesselator TESSELLATOR_2 = new Tesselator(2097152);
   protected BufferBuilder BUFFER_1;
   protected BufferBuilder BUFFER_2;
   protected VertexBuffer VERTEX_1;
   protected VertexBuffer VERTEX_2;
   protected boolean renderThrough;
   protected boolean useCulling;
   protected float glLineWidth;
   private List<AABB> boxes;
   private BlockPos center;
   protected BlockPos lastUpdatePos;
   private Vec3 updateCameraPos;
   private boolean hasData;
   private final boolean needsUpdate;
   private final int updateDistance = 48;

   public TestWalls() {
      this.renderThrough = false;
      this.useCulling = false;
      this.glLineWidth = 3.0F;
      this.lastUpdatePos = null;
      this.updateCameraPos = Vec3.ZERO;
      this.hasData = false;
      this.needsUpdate = true;
      this.boxes = new ArrayList<>();
      this.center = null;
   }

   public Vec3 getUpdatePosition() {
      return this.updateCameraPos;
   }

   public void setUpdatePosition(Vec3 cameraPosition) {
      this.updateCameraPos = cameraPosition;
   }

   public boolean needsUpdate(Entity cameraEntity, Minecraft mc) {
      return this.needsUpdate
         || this.lastUpdatePos == null
         || Math.abs(cameraEntity.getX() - this.lastUpdatePos.getX()) > 48.0
         || Math.abs(cameraEntity.getZ() - this.lastUpdatePos.getZ()) > 48.0
         || Math.abs(cameraEntity.getY() - this.lastUpdatePos.getY()) > 48.0;
   }

   public void update(Camera camera, Entity entity, Minecraft mc) {
      Color4f color = MaLiLibConfigs.Test.TEST_CONFIG_COLOR.getColor();
      if (mc.level != null && mc.player != null) {
         int radius = MaLiLibConfigs.Test.TEST_CONFIG_INTEGER.getIntegerValue();
         Vec3 vec = camera.getPosition();
         BlockPos pos = camera.getBlockPosition();
         BlockPos testPos = pos.offset(2, 0, 2);
         Pair<BlockPos, BlockPos> corners = TestUtils.getSpawnChunkCorners(testPos, radius, mc.level);
         this.boxes = TestUtils.calculateBoxes((BlockPos)corners.getLeft(), (BlockPos)corners.getRight());
         if (!this.boxes.isEmpty()) {
            this.center = testPos;
            this.hasData = true;
         } else {
            this.center = null;
            this.hasData = false;
         }

         this.setUpdatePosition(vec);
      }
   }

   public void render(Camera camera, Matrix4f matrix4f, Matrix4f projMatrix, Minecraft mc, ProfilerFiller profiler) {
      profiler.push("render_test_walls");
      if (this.hasData && !this.boxes.isEmpty() && this.center != null) {
         this.renderQuads(camera, mc, profiler);
         this.renderOutlines(camera, mc, profiler);
         this.draw(camera.getPosition(), matrix4f, projMatrix, mc, profiler);
         this.boxes.clear();
         this.center = null;
         this.hasData = false;
      }

      profiler.pop();
   }

   private void renderQuads(Camera camera, Minecraft mc, ProfilerFiller profiler) {
      if (mc.level != null && mc.player != null && this.hasData && !this.boxes.isEmpty()) {
         if (this.VERTEX_1 == null || this.VERTEX_1.isInvalid()) {
            this.VERTEX_1 = new VertexBuffer(Usage.STATIC);
         }

         profiler.push("quads");
         Color4f quadsColor = MaLiLibConfigs.Test.TEST_CONFIG_COLOR.getColor();
         Vec3 cameraPos = camera.getPosition();
         this.BUFFER_1 = this.TESSELLATOR_1.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         RenderUtils.drawBlockBoundingBoxSidesBatchedQuads(this.center, cameraPos, quadsColor, 0.001, this.BUFFER_1);

         for (AABB entry : this.boxes) {
            TestUtils.renderWallQuads(entry, cameraPos, quadsColor, this.BUFFER_1);
         }

         this.uploadData(this.BUFFER_1, this.VERTEX_1);
         profiler.pop();
      }
   }

   private void renderOutlines(Camera camera, Minecraft mc, ProfilerFiller profiler) {
      if (mc.level != null && mc.player != null && this.hasData && !this.boxes.isEmpty()) {
         if (this.VERTEX_2 == null || this.VERTEX_2.isInvalid()) {
            this.VERTEX_2 = new VertexBuffer(Usage.STATIC);
         }

         profiler.push("outlines");
         Color4f linesColor = Color4f.WHITE;
         Vec3 cameraPos = camera.getPosition();
         this.BUFFER_2 = this.TESSELLATOR_2.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
         RenderUtils.drawBlockBoundingBoxOutlinesBatchedLines(this.center, cameraPos, linesColor, 0.001, this.BUFFER_2);

         for (AABB entry : this.boxes) {
            TestUtils.renderWallOutlines(entry, 16.0, 16.0, true, cameraPos, linesColor, this.BUFFER_2);
         }

         this.uploadData(this.BUFFER_2, this.VERTEX_2);
         profiler.pop();
      }
   }

   private void uploadData(BufferBuilder bufferBuilder, VertexBuffer vertexBuffer) {
      if (!vertexBuffer.isInvalid()) {
         try {
            MeshData builtBuffer = bufferBuilder.build();
            if (builtBuffer != null) {
               this.hasData = true;
               vertexBuffer.bind();
               vertexBuffer.upload(builtBuffer);
               VertexBuffer.unbind();
               builtBuffer.close();
            }
         } catch (Exception var5) {
         }
      }
   }

   protected void preRender() {
      if (this.renderThrough) {
         RenderSystem.disableDepthTest();
      } else {
         RenderSystem.enableDepthTest();
         RenderSystem.depthFunc(515);
      }

      if (this.useCulling) {
         RenderSystem.enableCull();
      } else {
         RenderSystem.disableCull();
      }

      RenderSystem.depthMask(false);
      RenderSystem.lineWidth(this.glLineWidth);
      RenderSystem.polygonOffset(-3.0F, -3.0F);
      RenderSystem.enablePolygonOffset();
      RenderUtils.setupBlend();
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   protected void postRender() {
      if (this.renderThrough) {
         RenderSystem.enableDepthTest();
      }

      if (!this.useCulling) {
         RenderSystem.enableCull();
      }

      RenderSystem.polygonOffset(0.0F, 0.0F);
      RenderSystem.disablePolygonOffset();
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
      RenderSystem.depthMask(true);
   }

   public void draw(Vec3 cameraPos, Matrix4f matrix4f, Matrix4f projMatrix, Minecraft mc, ProfilerFiller profiler) {
      profiler.push(() -> "TestWalls#draw()");
      this.preRender();
      Matrix4fStack matrix4fstack = RenderSystem.getModelViewStack();
      Vec3 updatePos = this.getUpdatePosition();
      matrix4fstack.pushMatrix();
      matrix4fstack.translate((float)(updatePos.x - cameraPos.x), (float)(updatePos.y - cameraPos.y), (float)(updatePos.z - cameraPos.z));
      this.drawData(matrix4f, projMatrix);
      matrix4fstack.popMatrix();
      this.postRender();
      profiler.pop();
   }

   private void drawData(Matrix4f matrix4f, Matrix4f projMatrix) {
      if (this.hasData) {
         this.preRender();
         this.drawInternal(matrix4f, projMatrix, this.VERTEX_1, GameRenderer::getPositionColorShader);
         this.drawInternal(matrix4f, projMatrix, this.VERTEX_2, GameRenderer::getPositionColorShader);
         this.postRender();
      }
   }

   private void drawInternal(Matrix4f matrix4f, Matrix4f projMatrix, VertexBuffer vertexBuffer, Supplier<ShaderInstance> shader) {
      if (this.hasData) {
         RenderSystem.setShader(shader);
         vertexBuffer.bind();
         vertexBuffer.drawWithShader(matrix4f, projMatrix, shader.get());
         VertexBuffer.unbind();
      }
   }

   public void clear() {
      this.lastUpdatePos = BlockPos.ZERO;
      this.hasData = false;
      this.boxes.clear();
      this.VERTEX_1.close();
      this.VERTEX_2.close();
      this.TESSELLATOR_1.clear();
      this.TESSELLATOR_2.clear();
   }

   @Override
   public void close() {
      this.clear();
   }
}
