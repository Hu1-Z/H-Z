package com.moulberry.axiom.tools.slope;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.core_rendering.AxiomBufferUsage;
import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.tutorial.Tutorial;
import com.moulberry.axiom.editor.widgets.FalloffWidget;
import com.moulberry.axiom.editor.widgets.PresetWidget;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.rasterization.Rasterization3D;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.VertexConsumerProvider;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.HeightmapApplier;
import com.moulberry.axiom.tools.SimpleRadiusAdjustment;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.ProjectedText;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.utils.RenderHelper;
import imgui.moulberry92.ImGui;
import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import java.text.NumberFormat;
import java.util.EnumSet;
import java.util.Objects;
import net.minecraft.class_2338;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_9801;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_293.class_5596;

public class SlopeTool implements Tool {
   private final ChunkedBooleanRegion previewRegion = new ChunkedBooleanRegion();
   private int lastPreviewRadius = -1;
   private int lastPreviewHeight = -1;
   private AxiomDrawBuffer gridBuffer = null;
   private final HeightmapApplier heightmapApplier = new HeightmapApplier();
   private boolean usingTool = false;
   private class_2338 lastPosition = null;
   private MaskElement cachedSourceMask = null;
   private MaskContext cachedMaskContext = null;
   private final float[] falloffLut = new float[1057];
   private int falloffLutSize = this.falloffLut.length;
   private class_2338 currentTargetPos = null;
   private class_2338 pendingTargetPos = null;
   private class_243 pendingTargetPosVec3 = null;
   private float coneSlope = 0.0F;
   private class_243 planeNormal = null;
   private double planarK = 0.0;
   private static final int MODE_RAISE = 0;
   private static final int MODE_LOWER = 1;
   private static final int MODE_BOTH_RAISE_LOWER = 2;
   private static final int SHAPE_PLANE = 0;
   private static final int SHAPE_CONE = 1;
   private final int[] radius = new int[]{8};
   private final int[] height = new int[]{63};
   private final float[] smoothing = new float[]{1.0F};
   private final int[] raiseLowerMode = new int[]{0};
   private int shape = 0;
   private final FalloffWidget falloffWidget = new FalloffWidget();
   private final PresetWidget presetWidget = new PresetWidget(this, "slope");
   private final AxiomVertexData targetTrianglePreviewData = new AxiomVertexData();
   private SlopeTool.TargetTrianglePreviewArgs lastArgs = null;
   private final float[] baseRadiusAdjustment = new float[]{0.0F};

   @Override
   public void reset() {
      if (this.usingTool) {
         this.usingTool = false;
         ChunkRenderOverrider.release("slope_tool");
      }

      this.cachedSourceMask = null;
      this.cachedMaskContext = null;
      this.previewRegion.clear();
      this.lastPreviewRadius = -1;
      this.lastPreviewHeight = -1;
      this.pendingTargetPos = null;
      this.pendingTargetPosVec3 = null;
      this.lastPosition = null;
      this.planeNormal = null;
      this.planarK = 0.0;
      this.coneSlope = 0.0F;
      this.heightmapApplier.reset(this.smoothing[0]);
      if (this.gridBuffer != null) {
         this.gridBuffer.close();
         this.gridBuffer = null;
      }

      this.targetTrianglePreviewData.clear();
   }

   @Override
   public void toolDeselected() {
      this.falloffWidget.unload();
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case ESCAPE:
         case DELETE:
            if (this.pendingTargetPos != null || this.usingTool) {
               this.reset();
               return UserAction.ActionResult.USED_STOP;
            }
         default:
            return UserAction.ActionResult.NOT_HANDLED;
         case RIGHT_MOUSE:
            RayCaster.RaycastResult result = Tool.raycastBlock(false, false, false);
            if (result == null) {
               return UserAction.ActionResult.USED_STOP;
            } else if (this.pendingTargetPos == null) {
               this.pendingTargetPos = result.blockPos();
               this.pendingTargetPosVec3 = result.worldPos();
               return UserAction.ActionResult.USED_STOP;
            } else {
               this.currentTargetPos = this.pendingTargetPos;
               this.reset();
               class_243 first = class_243.method_24953(this.currentTargetPos);
               class_243 second = class_243.method_24953(result.blockPos());
               if (this.shape == 0) {
                  if (first.method_1022(second) < 0.5) {
                     this.planeNormal = new class_243(0.0, 1.0, 0.0);
                  } else {
                     double dx = first.field_1352 - second.field_1352;
                     double dy = first.field_1351 - second.field_1351;
                     double dz = first.field_1350 - second.field_1350;
                     if (dy == 0.0) {
                        this.planeNormal = new class_243(0.0, 1.0, 0.0);
                     } else {
                        double horzDist = Math.sqrt(dx * dx + dz * dz);
                        this.planeNormal = new class_243(dx / horzDist, -1.0 / (dy / horzDist), dz / horzDist).method_1029();
                     }
                  }

                  this.planarK = -(
                     first.field_1352 * this.planeNormal.field_1352
                        + first.field_1351 * this.planeNormal.field_1351
                        + first.field_1350 * this.planeNormal.field_1350
                  );
               } else {
                  double dx = first.field_1352 - second.field_1352;
                  double dy = first.field_1351 - second.field_1351;
                  double dz = first.field_1350 - second.field_1350;
                  this.coneSlope = (float)(dy / Math.sqrt(dx * dx + dz * dz));
               }

               int radius = this.radius[0];
               this.falloffLutSize = Math.min(this.falloffLut.length, radius * radius + radius + 1);
               FloatUnaryOperator operator = this.falloffWidget.getFalloffFunction();

               for (int i = 0; i < this.falloffLutSize; i++) {
                  double distance = Math.sqrt(i) / Math.sqrt(this.falloffLutSize - 1);
                  this.falloffLut[i] = operator.apply((float)distance);
               }

               if (!this.usingTool) {
                  this.usingTool = true;
                  ChunkRenderOverrider.acquire("slope_tool");
               }

               return UserAction.ActionResult.USED_STOP;
            }
      }
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      Selection.render(rc, true);
      if (!this.usingTool) {
         RayCaster.RaycastResult result = Tool.raycastBlock(false, false, false);
         if (result == null) {
            return;
         }

         int radius = this.radius[0];
         int height = this.height[0];
         if (this.lastPreviewRadius != radius || this.lastPreviewHeight != height) {
            this.lastPreviewRadius = radius;
            this.lastPreviewHeight = height;
            this.previewRegion.clear();
            float maxRadiusSq = (radius + 0.5F) * (radius + 0.5F);

            for (int x = -radius; x <= radius; x++) {
               for (int z = -radius; z <= radius; z++) {
                  if (x * x + z * z < maxRadiusSq) {
                     for (int y = -height; y <= height; y++) {
                        this.previewRegion.add(x, y, z);
                     }
                  }
               }
            }
         }

         if (this.pendingTargetPos != null) {
            this.previewRegion.render(rc, class_243.method_24954(result.getBlockPos()), 2);
            this.renderTargetTrianglePreview(rc, result);
         } else {
            this.previewRegion.render(rc, class_243.method_24954(result.getBlockPos()), 3);
         }
      } else if (Tool.cancelUsing()) {
         this.reset();
      } else if (!Tool.isMouseDown(1)) {
         String countString = NumberFormat.getInstance().format(this.heightmapApplier.blockRegion.count());
         String historyDescription = AxiomI18n.get("axiom.history_description.slope_tool", countString);
         RegionHelper.pushBlockRegionChange(this.heightmapApplier.blockRegion, historyDescription);
         this.reset();
      } else {
         class_638 level = class_310.method_1551().field_1687;
         if (level == null) {
            return;
         }

         class_746 player = class_310.method_1551().field_1724;
         if (player == null) {
            return;
         }

         int radius = this.radius[0];
         int height = this.height[0];
         class_243 lookFrom = player.method_33571();
         class_243 look = Tool.getLookDirection();
         if (look != null) {
            double t;
            if (this.shape == 0) {
               float y0 = -(
                  (float)(
                     (lookFrom.field_1352 * this.planeNormal.field_1352 + lookFrom.field_1350 * this.planeNormal.field_1350 + this.planarK)
                        / this.planeNormal.field_1351
                  )
               );
               double denom = this.planeNormal.field_1352 * look.field_1352
                  + this.planeNormal.field_1351 * look.field_1351
                  + this.planeNormal.field_1350 * look.field_1350;
               if (Math.abs(denom) > 1.0E-5F) {
                  t = (y0 - lookFrom.field_1351) * this.planeNormal.field_1351 / denom;
               } else {
                  t = Double.NaN;
               }
            } else {
               class_243 from = lookFrom.method_1023(
                  this.currentTargetPos.method_10263() + 0.5F, this.currentTargetPos.method_10264() + 0.5F, this.currentTargetPos.method_10260() + 0.5F
               );
               double c = from.field_1351 * from.field_1351
                  - this.coneSlope * this.coneSlope * (from.field_1352 * from.field_1352 + from.field_1350 * from.field_1350);
               double b = 2.0 * look.field_1351 * from.field_1351
                  - this.coneSlope * this.coneSlope * (2.0 * look.field_1352 * from.field_1352 + 2.0 * look.field_1350 * from.field_1350);
               double a = look.field_1351 * look.field_1351
                  - this.coneSlope * this.coneSlope * (look.field_1352 * look.field_1352 + look.field_1350 * look.field_1350);
               if (Math.abs(a) < 1.0E-5) {
                  t = Double.NaN;
               } else {
                  double discrim = b * b - 4.0 * a * c;
                  if (Math.abs(discrim) < 1.0E-5) {
                     t = -b / (2.0 * a);
                     if (t < 0.0 || from.field_1351 + t * look.field_1351 < 0.0 == this.coneSlope < 0.0F) {
                        t = Double.NaN;
                     }
                  } else if (discrim < 0.0) {
                     t = Double.NaN;
                  } else {
                     double sqrt = Math.sqrt(discrim);
                     double t1 = (-b + sqrt) / (2.0 * a);
                     double t2 = (-b - sqrt) / (2.0 * a);
                     if (t1 < 0.0 || from.field_1351 + t1 * look.field_1351 < 0.0 == this.coneSlope < 0.0F) {
                        t1 = Double.NaN;
                     }

                     if (t2 < 0.0 || from.field_1351 + t2 * look.field_1351 < 0.0 == this.coneSlope < 0.0F) {
                        t2 = Double.NaN;
                     }

                     if (!Double.isFinite(t1)) {
                        t = t2;
                     } else if (!Double.isFinite(t2)) {
                        t = t1;
                     } else {
                        t = Math.min(t1, t2);
                     }
                  }
               }
            }

            if (t > 0.0 && t < 1024.0) {
               int intersectionX = (int)Math.round(lookFrom.field_1352 + t * look.field_1352);
               int intersectionY = (int)Math.round(lookFrom.field_1351 + t * look.field_1351);
               int intersectionZ = (int)Math.round(lookFrom.field_1350 + t * look.field_1350);
               if (this.lastPosition == null) {
                  this.apply(level, radius, height, intersectionX, intersectionY, intersectionZ);
                  this.lastPosition = new class_2338(intersectionX, intersectionY, intersectionZ);
               } else {
                  class_2338 newPosition = new class_2338(intersectionX, intersectionY, intersectionZ);
                  Rasterization3D.ddaSkipFrom(this.lastPosition, newPosition, (x, y, z) -> this.apply(level, radius, height, x, y, z));
                  this.lastPosition = newPosition;
               }
            } else {
               this.lastPosition = null;
            }
         }

         if (this.currentTargetPos != null) {
            if (this.gridBuffer == null) {
               this.renderGridBuffer();
            }

            class_4587 matrix = rc.poseStack();
            matrix.method_22903();
            matrix.method_22904(
               this.currentTargetPos.method_10263() - rc.x(), this.currentTargetPos.method_10264() - rc.y(), this.currentTargetPos.method_10260() - rc.z()
            );
            RenderHelper.pushModelViewMatrix(matrix.method_23760().method_23761());
            AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH.render(this.gridBuffer);
            RenderHelper.popModelViewStack();
            matrix.method_22909();
         }

         float opacity = (float)Math.sin(rc.nanos() / 1000000.0 / 50.0 / 8.0);
         this.heightmapApplier.update();
         this.heightmapApplier.blockRegion.render(rc, class_243.field_1353, 0.75F + opacity * 0.25F, 0.3F - opacity * 0.2F);
         this.heightmapApplier.removeRegion.render(rc, class_243.field_1353, 8);
      }
   }

   private void renderTargetTrianglePreview(AxiomWorldRenderContext rc, RayCaster.RaycastResult result) {
      class_243 from = this.pendingTargetPosVec3;
      class_243 to = result.worldPos();
      class_243 mid = from.method_35590(to, 0.5);
      from = from.method_1020(mid);
      to = to.method_1020(mid);
      SlopeTool.TargetTrianglePreviewArgs args = new SlopeTool.TargetTrianglePreviewArgs(from, to, RenderHelper.baseLineWidth);
      if (!Objects.equals(this.lastArgs, args)) {
         this.lastArgs = args;
         class_243 fromF = from;
         class_243 toF = to;
         this.targetTrianglePreviewData
            .update(
               class_5596.field_27377,
               class_290.field_29337,
               builder -> {
                  double dx = toF.field_1352 - fromF.field_1352;
                  double dy = toF.field_1351 - fromF.field_1351;
                  double dz = toF.field_1350 - fromF.field_1350;
                  double horzDist = Math.sqrt(dx * dx + dz * dz);
                  double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  float nx = (float)(dx / dist);
                  float ny = (float)(dy / dist);
                  float nz = (float)(dz / dist);
                  float nxh = (float)(dx / horzDist);
                  float nzh = (float)(dz / horzDist);
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912((float)fromF.field_1352, (float)fromF.field_1351, (float)fromF.field_1350)
                        .method_39415(-2147418368)
                        .method_22914(nx, ny, nz),
                     RenderHelper.baseLineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912((float)toF.field_1352, (float)toF.field_1351, (float)toF.field_1350)
                        .method_39415(-2147418368)
                        .method_22914(nx, ny, nz),
                     RenderHelper.baseLineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912((float)fromF.field_1352, (float)fromF.field_1351, (float)fromF.field_1350)
                        .method_39415(-2147418368)
                        .method_22914(0.0F, 1.0F, 0.0F),
                     RenderHelper.baseLineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912((float)fromF.field_1352, (float)toF.field_1351, (float)fromF.field_1350)
                        .method_39415(-2147418368)
                        .method_22914(0.0F, 1.0F, 0.0F),
                     RenderHelper.baseLineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912((float)fromF.field_1352, (float)toF.field_1351, (float)fromF.field_1350)
                        .method_39415(-2147418368)
                        .method_22914(nxh, 0.0F, nzh),
                     RenderHelper.baseLineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912((float)toF.field_1352, (float)toF.field_1351, (float)toF.field_1350)
                        .method_39415(-2147418368)
                        .method_22914(nxh, 0.0F, nzh),
                     RenderHelper.baseLineWidth
                  );
               }
            );
      }

      class_4587 matrix = rc.poseStack();
      matrix.method_22903();
      matrix.method_22904(mid.field_1352 - rc.x(), mid.field_1351 - rc.y(), mid.field_1350 - rc.z());
      RenderHelper.pushModelViewMatrix(matrix.method_23760().method_23761());
      AxiomRenderer.setLineWidthLegacy(RenderHelper.baseLineWidth);
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.targetTrianglePreviewData.upload());
      AxiomRenderer.setShaderColour(0.66F, 0.66F, 0.66F, 0.875F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, this.targetTrianglePreviewData.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.popModelViewStack();
      this.renderInfoText(rc, result, from, to);
      matrix.method_22909();
   }

   private void renderInfoText(AxiomWorldRenderContext rc, RayCaster.RaycastResult result, class_243 from, class_243 to) {
      int targetHeight = Math.abs(this.pendingTargetPos.method_10264() - result.getBlockPos().method_10264());
      if (targetHeight > 0) {
         ProjectedText.renderProjectedText(
            String.valueOf(targetHeight),
            rc.poseStack(),
            rc.projection(),
            (float)from.field_1352,
            (float)(from.field_1351 + to.field_1351) / 2.0F,
            (float)from.field_1350
         );
      }

      int dx = this.pendingTargetPos.method_10263() - result.getBlockPos().method_10263();
      int dz = this.pendingTargetPos.method_10260() - result.getBlockPos().method_10260();
      float targetHorizontalDistance = (float)Math.sqrt(dx * dx + dz * dz);
      if (targetHorizontalDistance > 0.0F) {
         ProjectedText.renderProjectedText(
            String.format("%.2f", targetHorizontalDistance),
            rc.poseStack(),
            rc.projection(),
            (float)(from.field_1352 + to.field_1352) / 2.0F,
            (float)to.field_1351,
            (float)(from.field_1350 + to.field_1350) / 2.0F
         );
      }

      float targetAngle = (float)Math.abs(Math.atan2(targetHeight, targetHorizontalDistance));
      ProjectedText.renderProjectedText(
         String.format("%.2f°", Math.toDegrees(targetAngle)),
         rc.poseStack(),
         rc.projection(),
         (float)(from.field_1352 + to.field_1352) / 2.0F,
         (float)(from.field_1351 + to.field_1351) / 2.0F,
         (float)(from.field_1350 + to.field_1350) / 2.0F
      );
   }

   private void renderGridBuffer() {
      if (this.gridBuffer == null) {
         this.gridBuffer = new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE);
      }

      VertexConsumerProvider provider = VertexConsumerProvider.shared();
      class_287 bufferBuilder = provider.begin(class_5596.field_27377, class_290.field_29337);
      int horzColour = -1438588720;
      int vertColour = -2147418368;
      if (this.shape == 0) {
         double angle = Math.atan2(this.planeNormal.field_1352, this.planeNormal.field_1350);

         for (int h = -256; h <= 256; h += 8) {
            float x1 = (float)(h * Math.sin(angle) - 256.0 * Math.cos(angle));
            float x2 = (float)(h * Math.sin(angle) + 256.0 * Math.cos(angle));
            float z1 = (float)(h * Math.cos(angle) + 256.0 * Math.sin(angle));
            float z2 = (float)(h * Math.cos(angle) - 256.0 * Math.sin(angle));
            x1 = (float)(x1 + (this.currentTargetPos.method_10263() + 0.5));
            x2 = (float)(x2 + (this.currentTargetPos.method_10263() + 0.5));
            z1 = (float)(z1 + (this.currentTargetPos.method_10260() + 0.5));
            z2 = (float)(z2 + (this.currentTargetPos.method_10260() + 0.5));
            float y1 = -(
                  (float)(((x1 + 0.5) * this.planeNormal.field_1352 + (z1 + 0.5) * this.planeNormal.field_1350 + this.planarK) / this.planeNormal.field_1351)
               )
               - this.currentTargetPos.method_10264();
            float y2 = -(
                  (float)(((x2 + 0.5) * this.planeNormal.field_1352 + (z2 + 0.5) * this.planeNormal.field_1350 + this.planarK) / this.planeNormal.field_1351)
               )
               - this.currentTargetPos.method_10264();
            x1 -= this.currentTargetPos.method_10263();
            x2 -= this.currentTargetPos.method_10263();
            z1 -= this.currentTargetPos.method_10260();
            z2 -= this.currentTargetPos.method_10260();
            float dx = x2 - x1;
            float dy = y2 - y1;
            float dz = z2 - z1;
            float distance = (float)Math.sqrt(dx * dx + dz * dz + dy * dy);
            float nx = dx / distance;
            float ny = dy / distance;
            float nz = dz / distance;
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1, y1, z1).method_39415(horzColour).method_22914(nx, ny, nz), RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.25F, y1 + dy * 0.25F, z1 + dz * 0.25F).method_39415(horzColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.25F, y1 + dy * 0.25F, z1 + dz * 0.25F).method_39415(horzColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.5F, y1 + dy * 0.5F, z1 + dz * 0.5F).method_39415(horzColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.5F, y1 + dy * 0.5F, z1 + dz * 0.5F).method_39415(horzColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.75F, y1 + dy * 0.75F, z1 + dz * 0.75F).method_39415(horzColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.75F, y1 + dy * 0.75F, z1 + dz * 0.75F).method_39415(horzColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x2, y2, z2).method_39415(horzColour).method_22914(nx, ny, nz), RenderHelper.baseLineWidth
            );
         }

         angle += Math.PI / 2;

         for (int v = -256; v <= 256; v += 8) {
            float x1 = (float)(v * Math.sin(angle) - 256.0 * Math.cos(angle));
            float x2 = (float)(v * Math.sin(angle) + 256.0 * Math.cos(angle));
            float z1 = (float)(v * Math.cos(angle) + 256.0 * Math.sin(angle));
            float z2 = (float)(v * Math.cos(angle) - 256.0 * Math.sin(angle));
            x1 = (float)(x1 + (this.currentTargetPos.method_10263() + 0.5));
            x2 = (float)(x2 + (this.currentTargetPos.method_10263() + 0.5));
            z1 = (float)(z1 + (this.currentTargetPos.method_10260() + 0.5));
            z2 = (float)(z2 + (this.currentTargetPos.method_10260() + 0.5));
            float y1 = -(
                  (float)(((x1 + 0.5) * this.planeNormal.field_1352 + (z1 + 0.5) * this.planeNormal.field_1350 + this.planarK) / this.planeNormal.field_1351)
               )
               - this.currentTargetPos.method_10264();
            float y2 = -(
                  (float)(((x2 + 0.5) * this.planeNormal.field_1352 + (z2 + 0.5) * this.planeNormal.field_1350 + this.planarK) / this.planeNormal.field_1351)
               )
               - this.currentTargetPos.method_10264();
            x1 -= this.currentTargetPos.method_10263();
            x2 -= this.currentTargetPos.method_10263();
            z1 -= this.currentTargetPos.method_10260();
            z2 -= this.currentTargetPos.method_10260();
            float dx = x2 - x1;
            float dy = y2 - y1;
            float dz = z2 - z1;
            float distance = (float)Math.sqrt(dx * dx + dz * dz + dy * dy);
            float nx = dx / distance;
            float ny = dy / distance;
            float nz = dz / distance;
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1, y1, z1).method_39415(vertColour).method_22914(nx, ny, nz), RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.25F, y1 + dy * 0.25F, z1 + dz * 0.25F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.25F, y1 + dy * 0.25F, z1 + dz * 0.25F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.5F, y1 + dy * 0.5F, z1 + dz * 0.5F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.5F, y1 + dy * 0.5F, z1 + dz * 0.5F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.75F, y1 + dy * 0.75F, z1 + dz * 0.75F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.75F, y1 + dy * 0.75F, z1 + dz * 0.75F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x2, y2, z2).method_39415(vertColour).method_22914(nx, ny, nz), RenderHelper.baseLineWidth
            );
         }
      } else {
         for (int angle = 0; angle < 360; angle += 8) {
            float sin = (float)Math.sin(Math.toRadians(angle));
            float cos = (float)Math.cos(Math.toRadians(angle));
            float sinPlus8 = (float)Math.sin(Math.toRadians(angle + 8));
            float cosPlus8 = (float)Math.cos(Math.toRadians(angle + 8));

            for (int v = 8; v <= 256; v += 8) {
               float y = 0.5F - this.coneSlope * v;
               float x1 = 0.5F + v * sin;
               float z1 = 0.5F + v * cos;
               float x2 = 0.5F + v * sinPlus8;
               float z2 = 0.5F + v * cosPlus8;
               float dx = x2 - x1;
               float dz = z2 - z1;
               float distance = (float)Math.sqrt(dx * dx + dz * dz);
               float nx = dx / distance;
               float nz = dz / distance;
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x1, y, z1).method_39415(horzColour).method_22914(nx, 0.0F, nz), RenderHelper.baseLineWidth
               );
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x1 + dx * 0.25F, y, z1 + dz * 0.25F).method_39415(horzColour).method_22914(nx, 0.0F, nz),
                  RenderHelper.baseLineWidth
               );
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x1 + dx * 0.25F, y, z1 + dz * 0.25F).method_39415(horzColour).method_22914(nx, 0.0F, nz),
                  RenderHelper.baseLineWidth
               );
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x1 + dx * 0.5F, y, z1 + dz * 0.5F).method_39415(horzColour).method_22914(nx, 0.0F, nz), RenderHelper.baseLineWidth
               );
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x1 + dx * 0.5F, y, z1 + dz * 0.5F).method_39415(horzColour).method_22914(nx, 0.0F, nz), RenderHelper.baseLineWidth
               );
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x1 + dx * 0.75F, y, z1 + dz * 0.75F).method_39415(horzColour).method_22914(nx, 0.0F, nz),
                  RenderHelper.baseLineWidth
               );
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x1 + dx * 0.75F, y, z1 + dz * 0.75F).method_39415(horzColour).method_22914(nx, 0.0F, nz),
                  RenderHelper.baseLineWidth
               );
               VersionUtilsClient.legacySetLineWidthIgnored(
                  bufferBuilder.method_22912(x2, y, z2).method_39415(horzColour).method_22914(nx, 0.0F, nz), RenderHelper.baseLineWidth
               );
            }

            float x1 = 0.5F;
            float y1 = 0.5F;
            float z1 = 0.5F;
            float x2 = x1 + 256.0F * sin;
            float y2 = y1 - this.coneSlope * 256.0F;
            float z2 = z1 + 256.0F * cos;
            float dx = x2 - x1;
            float dy = y2 - y1;
            float dz = z2 - z1;
            float distance = (float)Math.sqrt(dx * dx + dz * dz + dy * dy);
            float nx = dx / distance;
            float ny = dy / distance;
            float nz = dz / distance;
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1, y1, z1).method_39415(vertColour).method_22914(nx, ny, nz), RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.25F, y1 + dy * 0.25F, z1 + dz * 0.25F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.25F, y1 + dy * 0.25F, z1 + dz * 0.25F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.5F, y1 + dy * 0.5F, z1 + dz * 0.5F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.5F, y1 + dy * 0.5F, z1 + dz * 0.5F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.75F, y1 + dy * 0.75F, z1 + dz * 0.75F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x1 + dx * 0.75F, y1 + dy * 0.75F, z1 + dz * 0.75F).method_39415(vertColour).method_22914(nx, ny, nz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912(x2, y2, z2).method_39415(vertColour).method_22914(nx, ny, nz), RenderHelper.baseLineWidth
            );
         }
      }

      class_9801 meshData = bufferBuilder.method_60794();
      if (meshData != null) {
         this.gridBuffer.upload(meshData);
      }
   }

   private void apply(class_638 level, int maxRadius, int height, int x, int y, int z) {
      float maxRadiusSq = (maxRadius + 0.5F) * (maxRadius + 0.5F);
      float expandedMaxRadiusSq = (maxRadius + 1.5F) * (maxRadius + 1.5F);
      if (this.cachedSourceMask == null) {
         this.cachedSourceMask = MaskManager.getSourceMask();
         this.cachedMaskContext = new MaskContext(level);
      }

      for (int xo = -maxRadius - 1; xo <= maxRadius + 1; xo++) {
         label85:
         for (int zo = -maxRadius - 1; zo <= maxRadius + 1; zo++) {
            int radiusSq = xo * xo + zo * zo;
            if (radiusSq <= expandedMaxRadiusSq) {
               double desiredY;
               if (this.shape == 0) {
                  desiredY = -((x + xo + 0.5) * this.planeNormal.field_1352 + (z + zo + 0.5) * this.planeNormal.field_1350 + this.planarK)
                     / this.planeNormal.field_1351;
               } else {
                  int dx = x + xo - this.currentTargetPos.method_10263();
                  int dz = z + zo - this.currentTargetPos.method_10260();
                  desiredY = 0.5 + this.currentTargetPos.method_10264() - this.coneSlope * Math.sqrt(dx * dx + dz * dz);
               }

               int currentOriginalHeight = this.heightmapApplier.getOriginalY(x + xo, z + zo);
               if (currentOriginalHeight != Integer.MIN_VALUE) {
                  if (radiusSq <= maxRadiusSq) {
                     float falloff = this.falloffLut[radiusSq * (this.falloffLutSize - 1) / (maxRadius * maxRadius + maxRadius)];
                     int newY = (int)Math.floor((currentOriginalHeight + 0.5) * (1.0F - falloff) + desiredY * falloff);
                     if (this.raiseLowerMode[0] == 0) {
                        newY = Math.max(newY, currentOriginalHeight);
                     } else if (this.raiseLowerMode[0] == 1) {
                        newY = Math.min(newY, currentOriginalHeight);
                     }

                     int oldModifiedHeight = this.heightmapApplier.getModifiedY(x + xo, z + zo);
                     if (oldModifiedHeight == Integer.MIN_VALUE) {
                        this.heightmapApplier.setModifiedY(x + xo, z + zo, newY);
                     } else {
                        double newDesiredDelta = Math.abs(newY - desiredY);
                        double oldDesiredDelta = Math.abs(oldModifiedHeight - desiredY);
                        if (newDesiredDelta < oldDesiredDelta) {
                           this.heightmapApplier.setModifiedY(x + xo, z + zo, newY);
                        }
                     }
                  }
               } else {
                  int motionBlockingHeight = level.method_8624(class_2903.field_13197, x + xo, z + zo);
                  int startY = Math.min(motionBlockingHeight, y + height);

                  for (int h = startY; h >= y - height; h--) {
                     this.cachedMaskContext.setPosition(x + xo, h, z + zo);
                     if (this.cachedMaskContext.hasCollision()) {
                        if (radiusSq <= maxRadiusSq && this.cachedSourceMask.test(this.cachedMaskContext)) {
                           float falloff = this.falloffLut[radiusSq * (this.falloffLutSize - 1) / (maxRadius * maxRadius + maxRadius)];
                           int newY = (int)Math.floor((h + 0.5) * (1.0F - falloff) + desiredY * falloff);
                           if (this.raiseLowerMode[0] == 0) {
                              newY = Math.max(newY, h);
                           } else if (this.raiseLowerMode[0] == 1) {
                              newY = Math.min(newY, h);
                           }

                           this.heightmapApplier.setOriginalY(x + xo, z + zo, h);
                           this.heightmapApplier.setModifiedY(x + xo, z + zo, newY);
                           continue label85;
                        }

                        int oldModifiedY = this.heightmapApplier.getModifiedY(x + xo, z + zo);
                        if (oldModifiedY == Integer.MIN_VALUE || oldModifiedY > h) {
                           this.heightmapApplier.setModifiedY(x + xo, z + zo, h);
                        }
                        continue label85;
                     }
                  }

                  int temporaryHeight = Math.min(motionBlockingHeight, y - height - 1);
                  int oldModifiedY = this.heightmapApplier.getModifiedY(x + xo, z + zo);
                  if (oldModifiedY == Integer.MIN_VALUE || oldModifiedY > temporaryHeight) {
                     this.heightmapApplier.setModifiedY(x + xo, z + zo, temporaryHeight);
                  }
               }
            }
         }
      }
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.generic.brush"));
      boolean changed = ImGui.sliderInt(AxiomI18n.get("axiom.tool.generic.brush_radius"), this.radius, 1, 32);
      int[] modifiedHeight = new int[]{this.height[0] + 1};
      changed |= ImGui.sliderInt(AxiomI18n.get("axiom.tool.heightmap.y_limit"), modifiedHeight, 1, 64);
      this.height[0] = modifiedHeight[0] - 1;
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.slope"));
      changed |= ImGuiHelper.combo(
         AxiomI18n.get("axiom.tool.elevation.mode"),
         this.raiseLowerMode,
         new String[]{
            AxiomI18n.get("axiom.tool.elevation.raise"), AxiomI18n.get("axiom.tool.elevation.lower"), AxiomI18n.get("axiom.tool.elevation.raise_and_lower")
         }
      );
      changed |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.heightmap.smoothing"), this.smoothing, 0.0F, 1.0F);
      int newShape = -1;
      if (this.shape == 0) {
         ImGui.beginDisabled();
      }

      if (ImGui.button(AxiomI18n.get("axiom.tool.slope.shape_plane"))) {
         newShape = 0;
      }

      if (this.shape == 0) {
         ImGui.endDisabled();
      }

      ImGui.sameLine();
      if (this.shape == 1) {
         ImGui.beginDisabled();
      }

      if (ImGui.button(AxiomI18n.get("axiom.tool.slope.shape_cone"))) {
         newShape = 1;
      }

      if (this.shape == 1) {
         ImGui.endDisabled();
      }

      ImGui.sameLine();
      ImGui.textUnformatted(AxiomI18n.get("axiom.tool.slope.shape"));
      if (newShape != -1) {
         this.shape = newShape;
         changed = true;
      }

      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.heightmap.falloff"));
      changed |= this.falloffWidget.displayImgui();
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.widget.presets"));
      this.presetWidget.displayImgui(changed);
   }

   @Override
   public String listenForEsc() {
      return this.pendingTargetPos == null && !this.usingTool ? null : AxiomI18n.get("axiom.widget.cancel");
   }

   @Override
   public boolean initiateAdjustment() {
      return SimpleRadiusAdjustment.initiateAdjustment(this.radius, this.baseRadiusAdjustment);
   }

   @Override
   public class_241 renderAdjustment(float mouseX, float mouseY, class_241 mouseDelta) {
      return SimpleRadiusAdjustment.renderAdjustment(mouseX, mouseY, mouseDelta, 32, this.radius, this.baseRadiusAdjustment);
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.slope");
   }

   @Override
   public Tutorial getTutorial() {
      return Tutorial.SLOPE_TOOL;
   }

   @Override
   public void writeSettings(class_2487 tag) {
      this.falloffWidget.writeSettings(tag);
      tag.method_10569("BrushRadius", this.radius[0]);
      tag.method_10569("Height", this.height[0]);
      tag.method_10548("Smoothing", this.smoothing[0]);
      tag.method_10567("RaiseLowerMode", (byte)this.raiseLowerMode[0]);
      tag.method_10567("Shape", (byte)this.shape);
   }

   @Override
   public void loadSettings(class_2487 tag) {
      this.falloffWidget.loadSettings(tag);
      this.radius[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "BrushRadius", 8);
      this.height[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Height", 63);
      this.smoothing[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "Smoothing", 1.0F);
      this.raiseLowerMode[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "RaiseLowerMode", 0);
      this.shape = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Shape", 0);
   }

   @Override
   public char iconChar() {
      return '\ue918';
   }

   @Override
   public String keybindId() {
      return "slope";
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_SLOPE, AxiomPermission.BUILD_SECTION);
   }

   record TargetTrianglePreviewArgs(class_243 from, class_243 to, float lineWidth) {
   }
}
