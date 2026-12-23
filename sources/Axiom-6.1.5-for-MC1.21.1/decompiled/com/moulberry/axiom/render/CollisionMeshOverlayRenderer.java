package com.moulberry.axiom.render;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.core_rendering.AxiomBufferUsage;
import com.moulberry.axiom.core_rendering.AxiomDraw;
import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.utils.AxiomVertexFormats;
import com.moulberry.axiom.utils.FramebufferUtils;
import com.moulberry.axiom.utils.RenderHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.minecraft.class_1087;
import net.minecraft.class_1921;
import net.minecraft.class_1923;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2464;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_276;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_287;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4696;
import net.minecraft.class_5819;
import net.minecraft.class_638;
import net.minecraft.class_776;
import net.minecraft.class_777;
import net.minecraft.class_9801;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_259.class_260;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public enum CollisionMeshOverlayRenderer {
   INSTANCE;

   private final Long2ObjectMap<AxiomDrawBuffer> chunkDataMap = new Long2ObjectOpenHashMap();
   private final LongSet tickDirtyChunkSet = new LongOpenHashSet();
   private final LongSet forgetChunkSet = new LongOpenHashSet();
   private boolean clearChunkData = false;
   private class_276 renderTarget;
   private static final int QUEUE_SIZE = 16;
   private final LongSet buildingChunkList = new LongOpenHashSet();
   private final LongSet ignoreBuiltChunkSet = new LongOpenHashSet();
   private final ArrayBlockingQueue<CollisionMeshOverlayRenderer.BuildTask> buildTasks = new ArrayBlockingQueue<>(16);
   private final ArrayBlockingQueue<CollisionMeshOverlayRenderer.BuildResult> buildResults = new ArrayBlockingQueue<>(16);
   private final AtomicBoolean startedMesherThread = new AtomicBoolean(false);
   private static final Object2BooleanMap<class_2680> SHOULD_RENDER_COLLISION_MESH = new Object2BooleanOpenHashMap();

   private void startCollisionMesherIfNeeded() {
      if (this.startedMesherThread.compareAndSet(false, true)) {
         Thread thread = new Thread(() -> {
            try {
               while (true) {
                  CollisionMeshOverlayRenderer.BuildTask task = INSTANCE.buildTasks.take();
                  VertexConsumerProvider bufferBuilder = VertexConsumerProvider.owned(256);
                  renderChunk(task.sections, task.chunkX, task.chunkZ, task.minY, bufferBuilder);
                  INSTANCE.buildResults.put(new CollisionMeshOverlayRenderer.BuildResult(bufferBuilder, task.chunkX, task.chunkZ));
               }
            } catch (Throwable t) {
               t.printStackTrace();
            }
         });
         thread.setDaemon(true);
         thread.setName("Axiom Collision Mesher");
         thread.start();
      }
   }

   public void render(AxiomWorldRenderContext rc) {
      if (this.clearChunkData) {
         this.clearChunkData = false;
         this.chunkDataMap.values().forEach(AxiomDrawBuffer::close);
         this.chunkDataMap.clear();

         CollisionMeshOverlayRenderer.BuildTask buildTask;
         while ((buildTask = this.buildTasks.poll()) != null) {
            this.buildingChunkList.remove(class_1923.method_8331(buildTask.chunkX, buildTask.chunkZ));
         }

         CollisionMeshOverlayRenderer.BuildResult buildResult;
         while ((buildResult = this.buildResults.poll()) != null) {
            this.buildingChunkList.remove(class_1923.method_8331(buildResult.chunkX, buildResult.chunkZ));
            buildResult.bufferBuilder.close();
         }

         this.ignoreBuiltChunkSet.addAll(this.buildingChunkList);
         this.buildingChunkList.clear();
      }

      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         if (Axiom.configuration.blockAttributes.showCollisionMesh) {
            this.uploadDirty();
            float offsetY = level.method_31607();
            int mainWidth = RenderHelper.getMainRenderTarget().field_1482;
            int mainHeight = RenderHelper.getMainRenderTarget().field_1481;
            this.renderTarget = FramebufferUtils.resizeOrCreateFramebuffer(this.renderTarget, mainWidth, mainHeight);
            FramebufferUtils.clear(this.renderTarget, 0);
            FramebufferUtils.copyDepth(RenderHelper.getMainRenderTarget(), this.renderTarget);
            List<AxiomDraw> axiomDraws = new ArrayList<>();
            Matrix4f modelViewMatrix = rc.poseStack().method_23760().method_23761();
            ObjectIterator var8 = this.chunkDataMap.long2ObjectEntrySet().iterator();

            while (var8.hasNext()) {
               Entry<AxiomDrawBuffer> entry = (Entry<AxiomDrawBuffer>)var8.next();
               Matrix4f translated = new Matrix4f(modelViewMatrix);
               int offsetX = class_1923.method_8325(entry.getLongKey()) * 16;
               int offsetZ = class_1923.method_8332(entry.getLongKey()) * 16;
               translated.translate((float)(offsetX - rc.x()), (float)(offsetY - rc.y()), (float)(offsetZ - rc.z()));
               axiomDraws.add(new AxiomDraw((AxiomDrawBuffer)entry.getValue(), translated, null, null));
            }

            AxiomRenderer.renderPipeline(AxiomRenderPipelines.COLLISION_MESH_OVERLAY_PIPELINE, this.renderTarget, axiomDraws);
            FramebufferUtils.blitToMainBlend(this.renderTarget);
         }
      }
   }

   public void uploadDirty() {
      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         if (!this.forgetChunkSet.isEmpty()) {
            LongSet removeBuilding = new LongOpenHashSet();
            LongIterator longIterator = this.forgetChunkSet.longIterator();

            while (longIterator.hasNext()) {
               long pos = longIterator.nextLong();
               AxiomDrawBuffer vertexBuffer = (AxiomDrawBuffer)this.chunkDataMap.remove(pos);
               if (vertexBuffer != null) {
                  vertexBuffer.close();
               }

               if (this.buildingChunkList.remove(pos)) {
                  removeBuilding.add(pos);
               }
            }

            this.forgetChunkSet.clear();
            this.buildTasks.removeIf(buildTask -> removeBuilding.remove(class_1923.method_8331(buildTask.chunkX, buildTask.chunkZ)));
            this.buildResults.removeIf(buildResultx -> {
               if (removeBuilding.remove(class_1923.method_8331(buildResultx.chunkX, buildResultx.chunkZ))) {
                  buildResultx.bufferBuilder.close();
                  return true;
               } else {
                  return false;
               }
            });
            this.ignoreBuiltChunkSet.addAll(removeBuilding);
         }

         CollisionMeshOverlayRenderer.BuildResult buildResult;
         while ((buildResult = this.buildResults.poll()) != null) {
            long pos = class_1923.method_8331(buildResult.chunkX, buildResult.chunkZ);
            if (!this.ignoreBuiltChunkSet.remove(pos)) {
               class_9801 result = buildResult.bufferBuilder.build();
               if (result != null) {
                  AxiomDrawBuffer vertexBuffer = (AxiomDrawBuffer)this.chunkDataMap
                     .computeIfAbsent(pos, k -> new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE));
                  vertexBuffer.upload(result);
               } else {
                  AxiomDrawBuffer vertexBuffer = (AxiomDrawBuffer)this.chunkDataMap.remove(pos);
                  if (vertexBuffer != null) {
                     vertexBuffer.close();
                  }
               }
            }

            this.buildingChunkList.remove(pos);
            buildResult.bufferBuilder.close();
         }

         if (!this.tickDirtyChunkSet.isEmpty()) {
            this.startCollisionMesherIfNeeded();
            LongIterator longIterator = this.tickDirtyChunkSet.longIterator();

            while (longIterator.hasNext()) {
               long pos = longIterator.nextLong();
               if (this.buildTasks.size() == 16) {
                  break;
               }

               if (!this.buildingChunkList.contains(pos) && !this.ignoreBuiltChunkSet.contains(pos)) {
                  longIterator.remove();
                  int chunkX = class_1923.method_8325(pos);
                  int chunkZ = class_1923.method_8332(pos);
                  class_2818 chunk = (class_2818)level.method_8402(chunkX, chunkZ, class_2806.field_12803, false);
                  if (chunk != null) {
                     List<class_2841<class_2680>> sections = new ArrayList<>();
                     int sectionsCount = chunk.method_32890();

                     for (int y = 0; y < sectionsCount; y++) {
                        class_2826 section = chunk.method_38259(y);
                        if (section.method_38292()) {
                           sections.add(null);
                        } else {
                           sections.add(section.method_12265().method_39957());
                        }
                     }

                     this.buildTasks.add(new CollisionMeshOverlayRenderer.BuildTask(sections, chunkX, chunkZ, level.method_31607()));
                  }
               }
            }
         }
      }
   }

   private static void buildBox(class_287 bufferBuilder, float x1, float y1, float z1, float x2, float y2, float z2) {
      float widthX = 1.0F / Math.abs(x2 - x1);
      float widthY = 1.0F / Math.abs(y2 - y1);
      float widthZ = 1.0F / Math.abs(z2 - z1);
      bufferBuilder.method_22912(x1, y1, z1).method_22913(-widthY, -widthZ);
      bufferBuilder.method_22912(x1, y1, z2).method_22913(-widthY, widthZ);
      bufferBuilder.method_22912(x1, y2, z2).method_22913(widthY, widthZ);
      bufferBuilder.method_22912(x1, y2, z1).method_22913(widthY, -widthZ);
      bufferBuilder.method_22912(x2, y2, z1).method_22913(widthY, -widthZ);
      bufferBuilder.method_22912(x2, y2, z2).method_22913(widthY, widthZ);
      bufferBuilder.method_22912(x2, y1, z2).method_22913(-widthY, widthZ);
      bufferBuilder.method_22912(x2, y1, z1).method_22913(-widthY, -widthZ);
      bufferBuilder.method_22912(x1, y2, z1).method_22913(-widthX, -widthZ);
      bufferBuilder.method_22912(x1, y2, z2).method_22913(-widthX, widthZ);
      bufferBuilder.method_22912(x2, y2, z2).method_22913(widthX, widthZ);
      bufferBuilder.method_22912(x2, y2, z1).method_22913(widthX, -widthZ);
      bufferBuilder.method_22912(x2, y1, z1).method_22913(widthX, -widthZ);
      bufferBuilder.method_22912(x2, y1, z2).method_22913(widthX, widthZ);
      bufferBuilder.method_22912(x1, y1, z2).method_22913(-widthX, widthZ);
      bufferBuilder.method_22912(x1, y1, z1).method_22913(-widthX, -widthZ);
      bufferBuilder.method_22912(x1, y1, z2).method_22913(-widthY, -widthX);
      bufferBuilder.method_22912(x2, y1, z2).method_22913(-widthY, widthX);
      bufferBuilder.method_22912(x2, y2, z2).method_22913(widthY, widthX);
      bufferBuilder.method_22912(x1, y2, z2).method_22913(widthY, -widthX);
      bufferBuilder.method_22912(x1, y2, z1).method_22913(widthY, -widthX);
      bufferBuilder.method_22912(x2, y2, z1).method_22913(widthY, widthX);
      bufferBuilder.method_22912(x2, y1, z1).method_22913(-widthY, widthX);
      bufferBuilder.method_22912(x1, y1, z1).method_22913(-widthY, -widthX);
   }

   private static void renderChunk(List<class_2841<class_2680>> sections, int chunkX, int chunkZ, int minY, VertexConsumerProvider provider) {
      CollisionMeshOverlayRenderer.BoxConsumer consumer = new CollisionMeshOverlayRenderer.BoxConsumer();
      consumer.bufferBuilder = provider.begin(class_5596.field_27382, AxiomVertexFormats.COLLISION_MESH_VERTEX_FORMAT);
      class_2339 mutableBlockPos = new class_2339();
      class_776 renderManager = class_310.method_1551().method_1541();
      class_2350[] directions = class_2350.values();

      for (int x = 0; x < 16; x++) {
         consumer.x = x;

         for (int z = 0; z < 16; z++) {
            consumer.z = z;

            for (int sectionIndex = 0; sectionIndex < sections.size(); sectionIndex++) {
               class_2841<class_2680> container = sections.get(sectionIndex);
               if (container != null) {
                  for (int y = 0; y < 16; y++) {
                     class_2680 blockState = (class_2680)container.method_12321(x, y, z);
                     if (!blockState.method_26215()) {
                        boolean shouldRender = SHOULD_RENDER_COLLISION_MESH.computeIfAbsent(
                           blockState,
                           blockState1 -> {
                              class_265 collisionx = blockState.method_26220(class_2682.field_12294, mutableBlockPos);
                              boolean allSolid = class_4696.method_23679(blockState) == class_1921.method_23577();
                              if (collisionx == class_259.method_1077() && blockState.method_26217() == class_2464.field_11458 && allSolid) {
                                 return false;
                              }

                              if (collisionx != class_259.method_1073() && !collisionx.method_1110()) {
                                 class_1087 bakedModel = renderManager.method_3349(blockState);
                                 Vector3f minModel = new Vector3f(Float.POSITIVE_INFINITY);
                                 Vector3f maxModel = new Vector3f(Float.NEGATIVE_INFINITY);
                                 Consumer<Vector3f> positionConsumer = vector3f -> {
                                    minModel.min(vector3f);
                                    maxModel.max(vector3f);
                                 };
                                 class_5819 rand = class_5819.method_43049(42L);

                                 for (class_2350 direction : directions) {
                                    for (class_777 quad : bakedModel.method_4707(blockState, direction, rand)) {
                                       int[] vertices = quad.method_3357();

                                       for (int i = 0; i < 4; i++) {
                                          positionConsumer.accept(
                                             new Vector3f(
                                                Float.intBitsToFloat(vertices[8 * i]),
                                                Float.intBitsToFloat(vertices[8 * i + 1]),
                                                Float.intBitsToFloat(vertices[8 * i + 2])
                                             )
                                          );
                                       }
                                    }
                                 }

                                 class_238 bounds = collisionx.method_1107();
                                 return !class_3532.method_20390(bounds.field_1323, minModel.x)
                                    || !class_3532.method_20390(bounds.field_1322, minModel.y)
                                    || !class_3532.method_20390(bounds.field_1321, minModel.z)
                                    || !class_3532.method_20390(bounds.field_1320, maxModel.x)
                                    || !class_3532.method_20390(bounds.field_1325, maxModel.y)
                                    || !class_3532.method_20390(bounds.field_1324, maxModel.z);
                              } else {
                                 return false;
                              }
                           }
                        );
                        if (shouldRender) {
                           mutableBlockPos.method_10103(chunkX * 16 + x, minY + sectionIndex * 16 + y, chunkZ * 16 + z);
                           class_265 collision = blockState.method_26220(class_2682.field_12294, mutableBlockPos);
                           consumer.y = y + sectionIndex * 16;
                           collision.method_1089(consumer);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void clear() {
      this.tickDirtyChunkSet.clear();
      this.forgetChunkSet.clear();
      this.clearChunkData = true;
   }

   public void markDirty(int chunkX, int chunkZ) {
      long pos = class_1923.method_8331(chunkX, chunkZ);
      this.tickDirtyChunkSet.add(pos);
   }

   public void forgetChunk(int chunkX, int chunkZ) {
      long pos = class_1923.method_8331(chunkX, chunkZ);
      this.forgetChunkSet.add(pos);
      this.tickDirtyChunkSet.remove(pos);
   }

   public static void clearBlockStateShouldRenderCache() {
      SHOULD_RENDER_COLLISION_MESH.clear();
   }

   private static class BoxConsumer implements class_260 {
      public class_287 bufferBuilder;
      public int x;
      public int y;
      public int z;

      public void consume(double x1, double y1, double z1, double x2, double y2, double z2) {
         CollisionMeshOverlayRenderer.buildBox(
            this.bufferBuilder, this.x + (float)x1, this.y + (float)y1, this.z + (float)z1, this.x + (float)x2, this.y + (float)y2, this.z + (float)z2
         );
      }
   }

   private static final class BuildResult {
      private final VertexConsumerProvider bufferBuilder;
      private final int chunkX;
      private final int chunkZ;

      private BuildResult(VertexConsumerProvider bufferBuilder, int chunkX, int chunkZ) {
         this.bufferBuilder = bufferBuilder;
         this.chunkX = chunkX;
         this.chunkZ = chunkZ;
      }
   }

   private static final class BuildTask {
      private final List<class_2841<class_2680>> sections;
      private final int chunkX;
      private final int chunkZ;
      private final int minY;

      private BuildTask(List<class_2841<class_2680>> sections, int chunkX, int chunkZ, int minY) {
         this.sections = sections;
         this.chunkX = chunkX;
         this.chunkZ = chunkZ;
         this.minY = minY;
      }
   }
}
