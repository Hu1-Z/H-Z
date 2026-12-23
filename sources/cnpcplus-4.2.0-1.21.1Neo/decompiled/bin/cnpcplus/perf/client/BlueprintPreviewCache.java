package bin.cnpcplus.perf.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;
import noppes.npcs.blocks.tiles.TileBuilder;
import noppes.npcs.schematics.SchematicWrapper;
import org.apache.logging.log4j.LogManager;

public final class BlueprintPreviewCache {
   public static final int RENDER_LIMIT = 100000;
   private static final int BATCH_BLOCKS = 2048;
   private static final int BUILDER_CAPACITY = 65536;
   private static final List<BlueprintPreviewCache.Batch> BATCHES = new ArrayList<>();
   private static final Map<RenderType, BufferBuilder> PENDING = new IdentityHashMap<>();
   private static final AtomicLong REVISION = new AtomicLong();
   private static Object world;
   private static Object schema;
   private static Object wrapper;
   private static String shape;
   private static long revision;
   private static long lastDrawNanos;
   private static int nextIndex;
   private static int pendingBlocks;
   private static boolean complete;

   private BlueprintPreviewCache() {
   }

   public static void changed() {
      REVISION.incrementAndGet();
   }

   public static void render(PoseStack pose, TileBuilder tile, SchematicWrapper schem) {
      RenderResourceCaches.flushReset();
      String want = schem.schema.getName()
         + "|"
         + schem.size
         + "|"
         + schem.schema.getWidth()
         + "|"
         + schem.schema.getHeight()
         + "|"
         + schem.schema.getLength()
         + "|"
         + tile.rotation
         + "|"
         + tile.getBlockPos().asLong();
      long currentRevision = REVISION.get();
      if (world != Minecraft.getInstance().level || schema != schem.schema || wrapper != schem || !want.equals(shape) || revision != currentRevision) {
         discard();
         world = Minecraft.getInstance().level;
         schema = schem.schema;
         wrapper = schem;
         shape = want;
         revision = currentRevision;
      }

      lastDrawNanos = System.nanoTime();
      if (!complete) {
         bakeSome(tile, schem);
      }

      pose.pushPose();

      try {
         pose.translate(1.0F, tile.yOffest, 1.0F);
         drawBatches(pose);
         drawSelectionBox(pose, tile, schem);
      } finally {
         pose.popPose();
      }
   }

   private static void bakeSome(TileBuilder tile, SchematicWrapper schem) {
      int limit = Math.min(schem.size, 100000);
      if (schem.schema.getWidth() > 0 && schem.schema.getLength() > 0) {
         FrameWorkBudget budget = new FrameWorkBudget(RenderResourceCaches.blueprintBudgetNanos, RenderResourceCaches.blueprintMaxBlocks, System::nanoTime);
         BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
         PoseStack local = new PoseStack();

         while (nextIndex < limit && budget.mayContinue()) {
            BlockState state;
            try {
               state = schem.schema.getBlockState(nextIndex);
            } catch (IndexOutOfBoundsException e) {
               complete = true;
               break;
            }

            int i = nextIndex++;
            pendingBlocks++;
            budget.completedBlock();
            if (state != null && state.getRenderShape() == RenderShape.MODEL) {
               appendBlock(dispatcher, local, tile, schem, state, i);
            }

            if (pendingBlocks >= 2048) {
               uploadPending();
            }
         }

         if (nextIndex >= limit) {
            complete = true;
         }

         if (complete) {
            uploadPending();
         }
      } else {
         complete = true;
      }
   }

   private static void appendBlock(BlockRenderDispatcher dispatcher, PoseStack local, TileBuilder tile, SchematicWrapper schem, BlockState state, int i) {
      int width = schem.schema.getWidth();
      int length = schem.schema.getLength();
      int x = i % width;
      int z = i / width % length;
      int y = i / width / length;
      BlockPos rotated = schem.rotatePos(x, y, z, tile.rotation);
      BlockState finalState = schem.rotationState(state, tile.rotation);
      RenderType type = ItemBlockRenderTypes.getRenderType(finalState, false);
      BufferBuilder builder = PENDING.computeIfAbsent(type, key -> new BufferBuilder(new ByteBufferBuilder(65536), key.mode(), key.format()));
      local.pushPose();

      try {
         local.translate(rotated.getX(), rotated.getY(), rotated.getZ());
         dispatcher.getModelRenderer()
            .renderModel(
               local.last(),
               builder,
               finalState,
               dispatcher.getBlockModel(finalState),
               1.0F,
               1.0F,
               1.0F,
               15728880,
               OverlayTexture.NO_OVERLAY,
               ModelData.EMPTY,
               type
            );
      } finally {
         local.popPose();
      }
   }

   private static MeshData finishQuietly(BufferBuilder builder) {
      try {
         return builder.build();
      } catch (IllegalStateException e) {
         return null;
      }
   }

   private static void uploadPending() {
      try {
         for (Entry<RenderType, BufferBuilder> entry : PENDING.entrySet()) {
            MeshData mesh = finishQuietly(entry.getValue());
            if (mesh != null) {
               VertexBuffer vbo = null;
               boolean uploaded = false;
               boolean handedToUpload = false;

               try {
                  vbo = new VertexBuffer(Usage.STATIC);
                  vbo.bind();
                  if (vbo.isInvalid()) {
                     throw new IllegalStateException("Invalid preview buffer");
                  }

                  handedToUpload = true;
                  vbo.upload(mesh);
                  BATCHES.add(new BlueprintPreviewCache.Batch(entry.getKey(), vbo));
                  uploaded = true;
               } finally {
                  if (!handedToUpload) {
                     mesh.close();
                  }

                  if (!uploaded && vbo != null) {
                     vbo.close();
                  }
               }
            }
         }
      } finally {
         Iterator var8 = PENDING.values().iterator();

         while (true) {
            if (!var8.hasNext()) {
               PENDING.clear();
               pendingBlocks = 0;
               VertexBuffer.unbind();
            } else {
               BufferBuilder builder = (BufferBuilder)var8.next();
               MeshData remaining = finishQuietly(builder);
               if (remaining != null) {
                  remaining.close();
               }
            }
         }
      }
   }

   private static void drawBatches(PoseStack pose) {
      try {
         for (BlueprintPreviewCache.Batch batch : BATCHES) {
            batch.type.setupRenderState();

            try {
               ShaderInstance shader = RenderSystem.getShader();
               if (shader != null) {
                  batch.vbo.bind();
                  batch.vbo.drawWithShader(pose.last().pose(), RenderSystem.getProjectionMatrix(), shader);
               }
            } finally {
               batch.type.clearRenderState();
            }
         }
      } finally {
         VertexBuffer.unbind();
      }
   }

   private static void drawSelectionBox(PoseStack pose, TileBuilder tile, SchematicWrapper schem) {
      BlockPos size = tile.rotation % 2 == 0
         ? new BlockPos(schem.schema.getWidth(), schem.schema.getHeight(), schem.schema.getLength())
         : new BlockPos(schem.schema.getLength(), schem.schema.getHeight(), schem.schema.getWidth());
      pose.pushPose();

      try {
         pose.translate(0.001F, 0.001F, 0.001F);
         LevelRenderer.renderLineBox(
            pose,
            Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderType.lines()),
            new AABB(0.0, 0.0, 0.0, size.getX(), size.getY(), size.getZ()),
            1.0F,
            0.0F,
            0.0F,
            1.0F
         );
      } finally {
         pose.popPose();
      }
   }

   public static void discard() {
      for (BlueprintPreviewCache.Batch batch : BATCHES) {
         try {
            batch.vbo.close();
         } catch (RuntimeException e) {
            LogManager.getLogger("CNPCOptimization").warn("Close preview buffer failed", e);
         }
      }

      BATCHES.clear();

      for (BufferBuilder builder : PENDING.values()) {
         MeshData rendered = finishQuietly(builder);
         if (rendered != null) {
            rendered.close();
         }
      }

      PENDING.clear();
      pendingBlocks = 0;
      wrapper = null;
      schema = null;
      world = null;
      shape = null;
      nextIndex = 0;
      complete = false;
   }

   public static boolean hasCache() {
      return shape != null;
   }

   public static long sinceLastDraw() {
      return System.nanoTime() - lastDrawNanos;
   }

   private record Batch(RenderType type, VertexBuffer vbo) {
   }
}
