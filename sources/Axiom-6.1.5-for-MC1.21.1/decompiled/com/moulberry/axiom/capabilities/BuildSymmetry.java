package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.buildertools.MirrorBuilderTool;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2470;
import net.minecraft.class_2680;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;

public class BuildSymmetry {
   private static class_2338 symmetryPoint = null;
   private static boolean flipX = false;
   private static boolean flipY = false;
   private static boolean flipZ = false;
   private static boolean rotY = false;
   private static AxiomVertexData triangleVertexData = new AxiomVertexData();
   private static AxiomVertexData lineVertexData = new AxiomVertexData();
   private static BuildSymmetry.VertexDataArgs lastArgs = null;

   public static boolean isActive() {
      return symmetryPoint != null && BuilderToolManager.selectedToolIs(MirrorBuilderTool.class);
   }

   public static boolean isActiveAndHasModifier() {
      return isActive() && (flipX || flipY || flipZ || rotY);
   }

   public static void clear() {
      symmetryPoint = null;
      rotY = false;
      flipZ = false;
      flipY = false;
      flipX = false;
   }

   public static void setSymmetryPoint(class_243 vec) {
      symmetryPoint = new class_2338((int)Math.round(vec.field_1352 * 2.0), (int)Math.round(vec.field_1351 * 2.0), (int)Math.round(vec.field_1350 * 2.0));
   }

   @Nullable
   public static class_243 getSymmetryPoint() {
      return symmetryPoint == null
         ? null
         : new class_243(symmetryPoint.method_10263() * 0.5F, symmetryPoint.method_10264() * 0.5F, symmetryPoint.method_10260() * 0.5F);
   }

   public static boolean toggleRotY() {
      rotY = !rotY;
      return rotY;
   }

   public static boolean toggleFlipX() {
      flipX = !flipX;
      return flipX;
   }

   public static boolean toggleFlipY() {
      flipY = !flipY;
      return flipY;
   }

   public static boolean toggleFlipZ() {
      flipZ = !flipZ;
      return flipZ;
   }

   public static Map<class_2338, class_2680> applySymmetry(Map<class_2338, class_2680> original) {
      if (!isActiveAndHasModifier()) {
         return original;
      }

      Map<class_2338, class_2680> mirrored = new LinkedHashMap<>();
      boolean doFlipX = flipX;
      boolean doFlipY = flipY;
      boolean doFlipZ = flipZ;
      int symmX = symmetryPoint.method_10263();
      int symmY = symmetryPoint.method_10264();
      int symmZ = symmetryPoint.method_10260();
      if (rotY) {
         if (doFlipX && doFlipZ) {
            doFlipZ = false;
         }

         if ((symmX + symmZ & 1) != 0) {
            if (Math.abs(symmZ) > Math.abs(symmX)) {
               symmZ = (int)(symmZ - Math.signum(symmZ));
            } else if (symmX != 0) {
               symmX = (int)(symmX - Math.signum(symmX));
            }
         }

         for (Entry<class_2338, class_2680> entry : original.entrySet()) {
            class_2338 pos = entry.getKey();
            int x = pos.method_10263();
            int z = pos.method_10260();
            int newX = -Math.floorDiv(-(z * 2 - symmZ + symmX), 2);
            int newZ = Math.floorDiv(symmX + symmZ - x * 2 - 2, 2);
            if (newX != x || newZ != z) {
               if (entry.getValue().method_26215()) {
                  mirrored.put(new class_2338(newX, pos.method_10264(), newZ), class_2246.field_10124.method_9564());
               } else {
                  mirrored.putIfAbsent(new class_2338(newX, pos.method_10264(), newZ), BlockHelper.rotateY(entry.getValue(), class_2470.field_11465));
               }
            }

            newX = symmX - x - 1;
            newZ = symmZ - z - 1;
            if (newX != x || newZ != z) {
               if (entry.getValue().method_26215()) {
                  mirrored.put(new class_2338(newX, pos.method_10264(), newZ), class_2246.field_10124.method_9564());
               } else {
                  mirrored.putIfAbsent(new class_2338(newX, pos.method_10264(), newZ), BlockHelper.rotateY(entry.getValue(), class_2470.field_11464));
               }
            }

            newX = Math.floorDiv(symmZ + symmX - z * 2 - 2, 2);
            newZ = -Math.floorDiv(-(x * 2 - symmX + symmZ), 2);
            if (newX != x || newZ != z) {
               if (entry.getValue().method_26215()) {
                  mirrored.put(new class_2338(newX, pos.method_10264(), newZ), class_2246.field_10124.method_9564());
               } else {
                  mirrored.putIfAbsent(new class_2338(newX, pos.method_10264(), newZ), BlockHelper.rotateY(entry.getValue(), class_2470.field_11463));
               }
            }
         }
      }

      if (doFlipX) {
         if (!mirrored.isEmpty()) {
            mirrored.putAll(original);
            original = mirrored;
            mirrored = new LinkedHashMap<>();
         }

         for (Entry<class_2338, class_2680> entry : original.entrySet()) {
            class_2338 pos = entry.getKey();
            int x = pos.method_10263();
            int newX = symmX - x - 1;
            if (newX != x) {
               if (entry.getValue().method_26215()) {
                  mirrored.put(new class_2338(newX, pos.method_10264(), pos.method_10260()), class_2246.field_10124.method_9564());
               } else {
                  mirrored.putIfAbsent(new class_2338(newX, pos.method_10264(), pos.method_10260()), BlockHelper.flipX(entry.getValue()));
               }
            }
         }
      }

      if (doFlipZ) {
         if (!mirrored.isEmpty()) {
            mirrored.putAll(original);
            original = mirrored;
            mirrored = new LinkedHashMap<>();
         }

         for (Entry<class_2338, class_2680> entry : original.entrySet()) {
            class_2338 pos = entry.getKey();
            int z = pos.method_10260();
            int newZ = symmZ - z - 1;
            if (newZ != z) {
               if (entry.getValue().method_26215()) {
                  mirrored.put(new class_2338(pos.method_10263(), pos.method_10264(), newZ), class_2246.field_10124.method_9564());
               } else {
                  mirrored.putIfAbsent(new class_2338(pos.method_10263(), pos.method_10264(), newZ), BlockHelper.flipZ(entry.getValue()));
               }
            }
         }
      }

      if (doFlipY) {
         if (!mirrored.isEmpty()) {
            mirrored.putAll(original);
            original = mirrored;
            mirrored = new LinkedHashMap<>();
         }

         for (Entry<class_2338, class_2680> entry : original.entrySet()) {
            class_2338 pos = entry.getKey();
            int y = pos.method_10264();
            int newY = symmY - y - 1;
            if (newY != y) {
               if (entry.getValue().method_26215()) {
                  mirrored.put(new class_2338(pos.method_10263(), newY, pos.method_10260()), class_2246.field_10124.method_9564());
               } else {
                  mirrored.putIfAbsent(new class_2338(pos.method_10263(), newY, pos.method_10260()), BlockHelper.flipY(entry.getValue()));
               }
            }
         }
      }

      mirrored.putAll(original);
      return mirrored;
   }

   public static void renderWorld(AxiomWorldRenderContext rc) {
      if (symmetryPoint != null && isActive()) {
         class_746 player = class_310.method_1551().field_1724;
         if (player == null) {
            clear();
         } else {
            int symmetryRange = Axiom.configuration.builderTools.symmetryRange;
            if (player.method_5649(symmetryPoint.method_10263() * 0.5F, player.method_23318(), symmetryPoint.method_10260() * 0.5F)
               > symmetryRange * symmetryRange) {
               ChatUtils.warning("Build Symmetry disabled due to travelling more than " + symmetryRange + " blocks away");
               clear();
            } else if (!class_310.method_1551().field_1705.field_2035.field_1690.field_1842) {
               BuildSymmetry.VertexDataArgs args = new BuildSymmetry.VertexDataArgs(flipX, flipY, flipZ, rotY);
               if (!Objects.equals(lastArgs, args)) {
                  lastArgs = args;
                  triangleVertexData.update(class_5596.field_27379, class_290.field_1576, builder -> {
                     if (!flipX && !flipY && !flipZ && !rotY) {
                        Shapes.shadedBoxTriangles(builder, -0.1F, -0.1F, -0.1F, 0.1F, 0.1F, 0.1F, -6250336);
                     } else {
                        Shapes.shadedBoxTriangles(builder, -0.1F, -0.1F, -0.1F, 0.1F, 0.1F, 0.1F, -256);
                     }

                     if (flipX) {
                        class_243 base = new class_243(0.4F, 0.0, 0.0);
                        class_243 tip = new class_243(0.7F, 0.0, 0.0);
                        Shapes.shadedCone(builder, base, tip, 0, 0.2F, -65536);
                        base = new class_243(-0.4F, 0.0, 0.0);
                        tip = new class_243(-0.7F, 0.0, 0.0);
                        Shapes.shadedCone(builder, base, tip, 0, 0.2F, -65536);
                     }

                     if (flipY) {
                        class_243 base = new class_243(0.0, 0.4F, 0.0);
                        class_243 tip = new class_243(0.0, 0.7F, 0.0);
                        Shapes.shadedCone(builder, base, tip, 1, 0.2F, -16711936);
                        base = new class_243(0.0, -0.4F, 0.0);
                        tip = new class_243(0.0, -0.7F, 0.0);
                        Shapes.shadedCone(builder, base, tip, 1, 0.2F, -16711936);
                     }

                     if (flipZ) {
                        class_243 base = new class_243(0.0, 0.0, 0.4F);
                        class_243 tip = new class_243(0.0, 0.0, 0.7F);
                        Shapes.shadedCone(builder, base, tip, 2, 0.2F, -16776961);
                        base = new class_243(0.0, 0.0, -0.4F);
                        tip = new class_243(0.0, 0.0, -0.7F);
                        Shapes.shadedCone(builder, base, tip, 2, 0.2F, -16776961);
                     }
                  });
               }

               class_4587 matrices = rc.poseStack();
               matrices.method_22903();
               matrices.method_22904(
                  symmetryPoint.method_10263() * 0.5 - rc.x(), symmetryPoint.method_10264() * 0.5 - rc.y(), symmetryPoint.method_10260() * 0.5 - rc.z()
               );
               RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
               AxiomRenderer.setShaderColour(0.8F, 0.8F, 0.8F, 0.5F);
               AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_COLOR_IGNORE_DEPTH, null, triangleVertexData.upload());
               if (rotY) {
                  if (lineVertexData.isEmpty()) {
                     lineVertexData.update(
                        class_5596.field_27377,
                        class_290.field_29337,
                        builder -> {
                           float lastX = 0.0F;
                           float lastZ = 0.0F;

                           for (int i = 0; i <= 36; i++) {
                              double angle = Math.toRadians(i * 10);
                              double sin = Math.sin(angle);
                              double cos = Math.cos(angle);
                              float x = (float)sin * 0.35F;
                              float z = (float)cos * 0.35F;
                              if (i > 0) {
                                 float nx = x - lastX;
                                 float nz = z - lastZ;
                                 float norm = 1.0F / (float)Math.sqrt(nx * nx + nz * nz);
                                 nx *= norm;
                                 nz *= norm;
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(lastX, 0.0F, lastZ).method_39415(-16711936).method_22914(nx, 0.0F, nz), RenderHelper.baseLineWidth
                                 );
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(x, 0.0F, z).method_39415(-16711936).method_22914(nx, 0.0F, nz), RenderHelper.baseLineWidth
                                 );
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(lastX * 0.8F, 0.0F, lastZ * 0.8F).method_39415(-16711936).method_22914(nx, 0.0F, nz),
                                    RenderHelper.baseLineWidth
                                 );
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(x * 0.8F, 0.0F, z * 0.8F).method_39415(-16711936).method_22914(nx, 0.0F, nz),
                                    RenderHelper.baseLineWidth
                                 );
                              }

                              lastX = x;
                              lastZ = z;
                           }
                        }
                     );
                  }

                  AxiomRenderer.setShaderColour(0.8F, 0.8F, 0.8F, 0.5F);
                  AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, lineVertexData.upload());
                  AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
                  AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, lineVertexData.upload());
               }

               AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
               AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_COLOR, null, triangleVertexData.upload());
               RenderHelper.popModelViewStack();
               matrices.method_22909();
            }
         }
      }
   }

   private record VertexDataArgs(boolean flipX, boolean flipY, boolean flipZ, boolean rotY) {
   }
}
