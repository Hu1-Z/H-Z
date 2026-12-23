package com.moulberry.axiom.render.annotations;

import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.annotations.data.LinesOutlineAnnotationData;
import com.moulberry.axiom.annotations.data.OutlineAnnotationData;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.core_rendering.AxiomBufferUsage;
import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.ShaderManager;
import com.moulberry.axiom.render.VertexConsumerProvider;
import com.moulberry.axiom.utils.BooleanWrapper;
import com.moulberry.axiom.utils.IntWrapper;
import com.moulberry.axiom.utils.PositionUtils;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2464;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4076;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_638;
import net.minecraft.class_9801;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_259.class_260;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;

public class OutlineAnnotation implements Annotation {
   private final OutlineAnnotationData data;
   private AxiomDrawBuffer vertexBuffer = null;
   private final class_4076 minSectionPos;
   private final class_4076 maxSectionPos;
   private final class_2338 center;
   private boolean empty = false;
   private boolean fullyBuilt = false;
   private static final AxiomVertexData staticOutlineAnnotation = new AxiomVertexData();
   private static OutlineAnnotationData lastOutlineAnnotationData = null;
   private static final int SHADE_X = 178;
   private static final int SHADE_PLUS_Y = 255;
   private static final int SHADE_MINUS_Y = 153;
   private static final int SHADE_Z = 222;
   private static final int DIRECTION_MINUS_X = 1 << class_2350.field_11039.method_10146();
   private static final int DIRECTION_PLUS_X = 1 << class_2350.field_11034.method_10146();
   private static final int DIRECTION_MINUS_Y = 1 << class_2350.field_11033.method_10146();
   private static final int DIRECTION_PLUS_Y = 1 << class_2350.field_11036.method_10146();
   private static final int DIRECTION_MINUS_Z = 1 << class_2350.field_11043.method_10146();
   private static final int DIRECTION_PLUS_Z = 1 << class_2350.field_11035.method_10146();
   private static final class_2350[] DIRECTIONS = class_2350.values();

   public OutlineAnnotation(OutlineAnnotationData data) {
      this.data = data;
      IntWrapper minSectionX = new IntWrapper(Integer.MAX_VALUE);
      IntWrapper minSectionY = new IntWrapper(Integer.MAX_VALUE);
      IntWrapper minSectionZ = new IntWrapper(Integer.MAX_VALUE);
      IntWrapper maxSectionX = new IntWrapper(Integer.MIN_VALUE);
      IntWrapper maxSectionY = new IntWrapper(Integer.MIN_VALUE);
      IntWrapper maxSectionZ = new IntWrapper(Integer.MIN_VALUE);
      this.data.iteratePositions((x, y, z) -> {
         minSectionX.value = Math.min(minSectionX.value, x >> 4);
         minSectionY.value = Math.min(minSectionY.value, y >> 4);
         minSectionZ.value = Math.min(minSectionZ.value, z >> 4);
         maxSectionX.value = Math.max(maxSectionX.value, x >> 4);
         maxSectionY.value = Math.max(maxSectionY.value, y >> 4);
         maxSectionZ.value = Math.max(maxSectionZ.value, z >> 4);
      });
      this.minSectionPos = class_4076.method_18676(minSectionX.value, minSectionY.value, minSectionZ.value);
      this.maxSectionPos = class_4076.method_18676(maxSectionX.value, maxSectionY.value, maxSectionZ.value);
      this.center = new class_2338(
         minSectionX.value * 8 + maxSectionX.value * 8 + 8,
         minSectionY.value * 8 + maxSectionY.value * 8 + 8,
         minSectionZ.value * 8 + maxSectionZ.value * 8 + 8
      );
   }

   @Override
   public AnnotationData getData() {
      return this.data;
   }

   @Override
   public class_4076 getMinSectionY() {
      return this.minSectionPos;
   }

   @Override
   public class_4076 getMaxSection() {
      return this.maxSectionPos;
   }

   @Nullable
   @Override
   public Gizmo getGizmo() {
      return null;
   }

   @Override
   public boolean renderPost() {
      return true;
   }

   @Override
   public void render(AxiomWorldRenderContext rc, UUID uuid, class_276 renderTarget) {
      class_638 level = class_310.method_1551().field_1687;
      if (level != null && !this.empty) {
         if (this.vertexBuffer == null) {
            VertexConsumerProvider provider = VertexConsumerProvider.shared();
            class_287 bufferBuilder = provider.begin(class_5596.field_27382, class_290.field_1576);
            this.fullyBuilt = build(level, bufferBuilder, this.data, this.center.method_35830(-1));
            class_9801 meshData = bufferBuilder.method_60794();
            if (meshData == null) {
               this.empty = true;
               return;
            }

            this.vertexBuffer = new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE);
            this.vertexBuffer.upload(meshData);
         }

         class_4587 matrices = rc.poseStack();
         matrices.method_22903();
         matrices.method_22904(this.center.method_10263() - rc.x(), this.center.method_10264() - rc.y(), this.center.method_10260() - rc.z());
         RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
         int colour = this.data.getColour();
         float red = (colour >> 16 & 0xFF) / 255.0F;
         float green = (colour >> 8 & 0xFF) / 255.0F;
         float blue = (colour & 0xFF) / 255.0F;
         AxiomRenderer.setShaderColour(red, green, blue, 1.0F);
         class_276 selectionTarget = ShaderManager.getSelectionOutlineTarget(true);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.OUTLINE_WITH_DEPTH, selectionTarget, this.vertexBuffer);
         AxiomRenderer.setShaderColour(red, green, blue, 0.25F);
         AxiomRenderPipelines.POSITION_COLOR_POLYGON_OFFSET.render(renderTarget, this.vertexBuffer);
         AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.popModelViewStack();
         matrices.method_22909();
      }
   }

   public static void resetCachedStatic() {
      lastOutlineAnnotationData = null;
   }

   public static void drawStatic(AxiomWorldRenderContext rc, class_638 level, OutlineAnnotationData data) {
      if (!Objects.equals(lastOutlineAnnotationData, data)) {
         lastOutlineAnnotationData = data;
         staticOutlineAnnotation.update(class_5596.field_27382, class_290.field_1576, builder -> build(level, builder, data, data.start().method_35830(-1)));
      }

      class_2338 start = data.start();
      class_4587 matrices = rc.poseStack();
      matrices.method_22903();
      matrices.method_22904(start.method_10263() - rc.x(), start.method_10264() - rc.y(), start.method_10260() - rc.z());
      RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
      int colour = data.getColour();
      float red = (colour >> 16 & 0xFF) / 255.0F;
      float green = (colour >> 8 & 0xFF) / 255.0F;
      float blue = (colour & 0xFF) / 255.0F;
      AxiomRenderer.setShaderColour(red, green, blue, 1.0F);
      class_276 selectionTarget = ShaderManager.getSelectionOutlineTarget(true);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.OUTLINE_WITH_DEPTH, selectionTarget, staticOutlineAnnotation.upload());
      AxiomRenderer.setShaderColour(red, green, blue, 0.25F);
      AxiomRenderPipelines.POSITION_COLOR_POLYGON_OFFSET.render(staticOutlineAnnotation.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.popModelViewStack();
      matrices.method_22909();
   }

   private static void buildBox(class_4588 bufferBuilder, int allowedDirections, float x1, float y1, float z1, float x2, float y2, float z2) {
      if ((allowedDirections & DIRECTION_MINUS_X) != 0) {
         bufferBuilder.method_22912(x1, y1, z1).method_1336(178, 178, 178, 255);
         bufferBuilder.method_22912(x1, y1, z2).method_1336(178, 178, 178, 255);
         bufferBuilder.method_22912(x1, y2, z2).method_1336(178, 178, 178, 255);
         bufferBuilder.method_22912(x1, y2, z1).method_1336(178, 178, 178, 255);
      }

      if ((allowedDirections & DIRECTION_PLUS_X) != 0) {
         bufferBuilder.method_22912(x2, y2, z1).method_1336(178, 178, 178, 255);
         bufferBuilder.method_22912(x2, y2, z2).method_1336(178, 178, 178, 255);
         bufferBuilder.method_22912(x2, y1, z2).method_1336(178, 178, 178, 255);
         bufferBuilder.method_22912(x2, y1, z1).method_1336(178, 178, 178, 255);
      }

      if ((allowedDirections & DIRECTION_PLUS_Y) != 0) {
         bufferBuilder.method_22912(x1, y2, z1).method_1336(255, 255, 255, 255);
         bufferBuilder.method_22912(x1, y2, z2).method_1336(255, 255, 255, 255);
         bufferBuilder.method_22912(x2, y2, z2).method_1336(255, 255, 255, 255);
         bufferBuilder.method_22912(x2, y2, z1).method_1336(255, 255, 255, 255);
      }

      if ((allowedDirections & DIRECTION_MINUS_Y) != 0) {
         bufferBuilder.method_22912(x2, y1, z1).method_1336(153, 153, 153, 255);
         bufferBuilder.method_22912(x2, y1, z2).method_1336(153, 153, 153, 255);
         bufferBuilder.method_22912(x1, y1, z2).method_1336(153, 153, 153, 255);
         bufferBuilder.method_22912(x1, y1, z1).method_1336(153, 153, 153, 255);
      }

      if ((allowedDirections & DIRECTION_PLUS_Z) != 0) {
         bufferBuilder.method_22912(x1, y1, z2).method_1336(222, 222, 222, 255);
         bufferBuilder.method_22912(x2, y1, z2).method_1336(222, 222, 222, 255);
         bufferBuilder.method_22912(x2, y2, z2).method_1336(222, 222, 222, 255);
         bufferBuilder.method_22912(x1, y2, z2).method_1336(222, 222, 222, 255);
      }

      if ((allowedDirections & DIRECTION_MINUS_Z) != 0) {
         bufferBuilder.method_22912(x1, y2, z1).method_1336(222, 222, 222, 255);
         bufferBuilder.method_22912(x2, y2, z1).method_1336(222, 222, 222, 255);
         bufferBuilder.method_22912(x2, y1, z1).method_1336(222, 222, 222, 255);
         bufferBuilder.method_22912(x1, y1, z1).method_1336(222, 222, 222, 255);
      }
   }

   private static boolean build(class_638 level, class_4588 bufferBuilder, OutlineAnnotationData data, class_2338 offset) {
      BooleanWrapper fullyBuilt = new BooleanWrapper(true);
      class_2339 position = new class_2339();
      class_2339 neighborPosition = new class_2339();
      OutlineAnnotation.BoxConsumer boxConsumer = new OutlineAnnotation.BoxConsumer();
      boxConsumer.bufferBuilder = bufferBuilder;
      boxConsumer.offsetX = offset.method_10263();
      boxConsumer.offsetY = offset.method_10264();
      boxConsumer.offsetZ = offset.method_10260();
      List<OutlineAnnotation.BlockPosWithState> lastPositions = new ArrayList<>();
      PositionSet visited = new PositionSet();
      boolean allowAir = data instanceof LinesOutlineAnnotationData;
      data.iteratePositions(
         (x, y, z) -> {
            class_2680 newBlockState = level.method_8320(position.method_10103(x, y, z));
            class_265 newVoxelShape = newBlockState.method_26218(level, position);
            OutlineAnnotation.BlockPosWithState newState = new OutlineAnnotation.BlockPosWithState(
               x,
               y,
               z,
               newBlockState,
               newVoxelShape,
               newVoxelShape.method_1110() || newVoxelShape == class_259.method_1073() || newBlockState.method_26217() == class_2464.field_11455
            );
            if (lastPositions.isEmpty()) {
               lastPositions.add(newState);
            } else if (lastPositions.size() == 1) {
               OutlineAnnotation.BlockPosWithState lastxx = lastPositions.get(0);
               if (lastxx.blockState.method_26204() == class_2246.field_10243) {
                  fullyBuilt.value = false;
               }

               if (visited.add(lastxx.x, lastxx.y, lastxx.z)) {
                  class_2350 nextDirection;
                  if (lastxx.isEmptyVoxelShape) {
                     nextDirection = PositionUtils.directionFromDelta(x - lastxx.x, y - lastxx.y, z - lastxx.z);
                  } else {
                     nextDirection = allowAir && newState.isEmptyVoxelShape ? PositionUtils.directionFromDelta(x - lastxx.x, y - lastxx.y, z - lastxx.z) : null;
                  }

                  if (allowAir || !lastxx.blockState.method_26215()) {
                     lastxx.renderBlockFace(level, position, neighborPosition, boxConsumer, null, nextDirection);
                  }
               }

               lastPositions.add(newState);
            } else {
               OutlineAnnotation.BlockPosWithState lastLastx = lastPositions.get(0);
               OutlineAnnotation.BlockPosWithState lastx = lastPositions.get(1);
               lastPositions.remove(0);
               lastPositions.add(newState);
               if (lastx.blockState.method_26204() == class_2246.field_10243) {
                  fullyBuilt.value = false;
                  return;
               }

               if (visited.add(lastx.x, lastx.y, lastx.z)) {
                  class_2350 lastDirectionx;
                  class_2350 nextDirection;
                  if (lastx.isEmptyVoxelShape) {
                     lastDirectionx = PositionUtils.directionFromDelta(lastLastx.x - lastx.x, lastLastx.y - lastx.y, lastLastx.z - lastx.z);
                     nextDirection = PositionUtils.directionFromDelta(x - lastx.x, y - lastx.y, z - lastx.z);
                  } else {
                     lastDirectionx = allowAir && lastLastx.isEmptyVoxelShape
                        ? PositionUtils.directionFromDelta(lastLastx.x - lastx.x, lastLastx.y - lastx.y, lastLastx.z - lastx.z)
                        : null;
                     nextDirection = allowAir && newState.isEmptyVoxelShape ? PositionUtils.directionFromDelta(x - lastx.x, y - lastx.y, z - lastx.z) : null;
                  }

                  if (allowAir || !lastx.blockState.method_26215()) {
                     lastx.renderBlockFace(level, position, neighborPosition, boxConsumer, lastDirectionx, nextDirection);
                  }
               }
            }
         }
      );
      if (lastPositions.size() == 1) {
         OutlineAnnotation.BlockPosWithState last = lastPositions.get(0);
         if (last.blockState.method_26204() == class_2246.field_10243) {
            fullyBuilt.value = false;
         }

         if (visited.add(last.x, last.y, last.z) && (allowAir || !last.blockState.method_26215())) {
            last.renderBlockFace(level, position, neighborPosition, boxConsumer, null, null);
         }
      } else if (lastPositions.size() == 2) {
         OutlineAnnotation.BlockPosWithState lastLast = lastPositions.get(0);
         OutlineAnnotation.BlockPosWithState last = lastPositions.get(1);
         if (last.blockState.method_26204() == class_2246.field_10243) {
            fullyBuilt.value = false;
         }

         if (visited.add(last.x, last.y, last.z)) {
            class_2350 lastDirection;
            if (last.isEmptyVoxelShape) {
               lastDirection = PositionUtils.directionFromDelta(lastLast.x - last.x, lastLast.y - last.y, lastLast.z - last.z);
            } else {
               lastDirection = allowAir && lastLast.isEmptyVoxelShape
                  ? PositionUtils.directionFromDelta(lastLast.x - last.x, lastLast.y - last.y, lastLast.z - last.z)
                  : null;
            }

            if (allowAir || !last.blockState.method_26215()) {
               last.renderBlockFace(level, position, neighborPosition, boxConsumer, lastDirection, null);
            }
         }
      }

      return fullyBuilt.value;
   }

   @Override
   public void sectionChanged() {
      if (!this.fullyBuilt) {
         this.empty = false;
         this.close();
      }
   }

   @Override
   public void close() {
      if (this.vertexBuffer != null) {
         this.vertexBuffer.close();
         this.vertexBuffer = null;
      }
   }

   private record BlockPosWithState(int x, int y, int z, class_2680 blockState, class_265 shape, boolean isEmptyVoxelShape) {
      private void renderBlockFace(
         class_638 level,
         class_2339 position,
         class_2339 neighborPosition,
         OutlineAnnotation.BoxConsumer boxConsumer,
         class_2350 lastDirection,
         class_2350 nextDirection
      ) {
         if (this.isEmptyVoxelShape) {
            boxConsumer.allowedDirections = 63;
            if (lastDirection != null) {
               boxConsumer.allowedDirections = boxConsumer.allowedDirections & ~(1 << lastDirection.method_10146());
            }

            if (nextDirection != null) {
               boxConsumer.allowedDirections = boxConsumer.allowedDirections & ~(1 << nextDirection.method_10146());
            }

            boxConsumer.x = this.x;
            boxConsumer.y = this.y;
            boxConsumer.z = this.z;
            class_259.method_1077().method_1089(boxConsumer);
         } else {
            boxConsumer.allowedDirections = 0;
            position.method_10103(this.x, this.y, this.z);

            for (class_2350 direction : OutlineAnnotation.DIRECTIONS) {
               neighborPosition.method_25505(position, direction);
               if (direction != lastDirection
                  && direction != nextDirection
                  && VersionUtils.shouldRenderFace(this.blockState, level, position, direction, neighborPosition)) {
                  boxConsumer.allowedDirections = boxConsumer.allowedDirections | 1 << direction.method_10146();
               }
            }

            if (boxConsumer.allowedDirections != 0) {
               boxConsumer.x = this.x;
               boxConsumer.y = this.y;
               boxConsumer.z = this.z;
               this.shape.method_1089(boxConsumer);
            }
         }
      }
   }

   private static class BoxConsumer implements class_260 {
      public class_4588 bufferBuilder;
      public int x;
      public int y;
      public int z;
      public int offsetX;
      public int offsetY;
      public int offsetZ;
      public int allowedDirections = 0;

      public void consume(double x1, double y1, double z1, double x2, double y2, double z2) {
         if (x1 != 0.0) {
            this.allowedDirections = this.allowedDirections | OutlineAnnotation.DIRECTION_MINUS_X;
         }

         if (x2 != 1.0) {
            this.allowedDirections = this.allowedDirections | OutlineAnnotation.DIRECTION_PLUS_X;
         }

         if (y1 != 0.0) {
            this.allowedDirections = this.allowedDirections | OutlineAnnotation.DIRECTION_MINUS_Y;
         }

         if (y2 != 1.0) {
            this.allowedDirections = this.allowedDirections | OutlineAnnotation.DIRECTION_PLUS_Y;
         }

         if (z1 != 0.0) {
            this.allowedDirections = this.allowedDirections | OutlineAnnotation.DIRECTION_MINUS_Z;
         }

         if (z2 != 1.0) {
            this.allowedDirections = this.allowedDirections | OutlineAnnotation.DIRECTION_PLUS_Z;
         }

         int x = this.x + this.offsetX;
         int y = this.y + this.offsetY;
         int z = this.z + this.offsetZ;
         OutlineAnnotation.buildBox(
            this.bufferBuilder, this.allowedDirections, x + (float)x1, y + (float)y1, z + (float)z1, x + (float)x2, y + (float)y2, z + (float)z2
         );
      }
   }
}
