package com.moulberry.axiom.tools.floodfill;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.magic_select.MagicSelectionTask;
import com.moulberry.axiom.utils.IntWrapper;
import com.moulberry.axiom.utils.RenderHelper;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_modification.HistoryEntry;
import imgui.moulberry92.ImGui;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongList;
import java.text.NumberFormat;
import java.util.EnumSet;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3612;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_293.class_5596;

public class FloodfillTool implements Tool {
   private final ChunkedBooleanRegion region = new ChunkedBooleanRegion();
   private LongList leakPath = null;
   private AxiomVertexData leakPathVertices = null;
   private final ChunkedBooleanRegion noLeakEnclosedAreaPreview = new ChunkedBooleanRegion();
   private class_2338 justAppliedBlockPos = null;
   private final int[] limit = new int[]{100000};
   private boolean propagateUp = false;
   private boolean propagateDown = true;
   private boolean propagateHorizontal = true;
   private boolean propagateCorners = false;
   private boolean detectLeaks = false;
   private Future<FloodfillTask> livePreviewFuture = null;
   private class_2338 lastPreviewOriginPos = null;
   private int livePreviewCalculatedLimit = -1;

   @Override
   public void reset() {
      this.region.clear();
      this.lastPreviewOriginPos = null;
      this.livePreviewCalculatedLimit = -1;
      if (this.livePreviewFuture != null) {
         this.livePreviewFuture.cancel(true);
         this.livePreviewFuture = null;
      }
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case RIGHT_MOUSE:
            this.rightClick();
            return UserAction.ActionResult.USED_STOP;
         case DELETE:
            this.clearShownLeakPath();
            return UserAction.ActionResult.USED_CONT;
         default:
            return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   public void rightClick() {
      RayCaster.RaycastResult result = Tool.raycastBlock();
      if (result != null) {
         class_2338 offset = result.getBlockPos().method_10093(result.getDirection());
         if (this.detectLeaks) {
            this.detectLeaks(offset);
         } else if (!offset.equals(this.justAppliedBlockPos)) {
            this.justAppliedBlockPos = offset;
            class_2680 activeBlock = Tool.getActiveBlock();
            boolean isWater = activeBlock == class_2246.field_10382.method_9564();
            FloodfillTask task;
            if (isWater) {
               task = new FloodfillWaterTask(new PositionSet(), class_310.method_1551().field_1687, offset, this.getPropagationFlags());
            } else {
               task = new FloodfillTask(new PositionSet(), class_310.method_1551().field_1687, offset, this.getPropagationFlags());
            }

            task.fill(this.limit[0]);
            PositionSet positionSet = task.positionSet;
            if (positionSet.count() > 0) {
               class_638 world = class_310.method_1551().field_1687;
               if (world != null) {
                  BlockBuffer setOperation = new BlockBuffer();
                  BlockBuffer previousBlocksForUndo = new BlockBuffer();
                  IntWrapper count = new IntWrapper();
                  positionSet.forEachChunk(
                     (cx, cy, cz, data) -> {
                        if (cy >= world.method_32891() && cy <= world.method_31597() - 1) {
                           class_2818 chunk = (class_2818)world.method_8402(cx, cz, class_2806.field_12803, false);
                           if (chunk != null) {
                              class_2826 section = chunk.method_38259(world.method_31603(cy));
                              class_2841<class_2680> container = section.method_12265();
                              int wcx = cx * 16;
                              int wcy = cy * 16;
                              int wcz = cz * 16;
                              int index = 0;

                              for (int z = 0; z < 16; z++) {
                                 for (int y = 0; y < 16; y++) {
                                    short line = data[index++];
                                    if (line != 0) {
                                       for (int x = 0; x < 16; x++) {
                                          if ((line & 1 << x) != 0) {
                                             class_2680 oldBlock = (class_2680)container.method_12321(x, y, z);
                                             if (oldBlock.method_26204() != class_2246.field_10243
                                                && (!isWater || !oldBlock.method_26227().method_39360(class_3612.field_15910))) {
                                                class_2680 to;
                                                if (isWater && oldBlock.method_28498(class_2741.field_12508)) {
                                                   to = (class_2680)oldBlock.method_11657(class_2741.field_12508, true);
                                                } else {
                                                   to = activeBlock;
                                                }

                                                if (to != oldBlock) {
                                                   count.value++;
                                                   setOperation.set(wcx + x, wcy + y, wcz + z, to);
                                                   previousBlocksForUndo.set(wcx + x, wcy + y, wcz + z, oldBlock);
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  );
                  if (count.value != 0) {
                     String countString = NumberFormat.getInstance().format(count.value);
                     String historyDescription = AxiomI18n.get("axiom.history_description.floodfilled", countString);
                     Dispatcher.push(new HistoryEntry<>(setOperation, previousBlocksForUndo, offset, historyDescription, 0));
                  }
               }
            }
         }
      }
   }

   private void detectLeaks(class_2338 start) {
      this.clearShownLeakPath();
      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         FloodfillDetectLeakTask task = new FloodfillDetectLeakTask(level, start, this.getPropagationFlags());
         class_2338 end = task.run();
         if (end == null) {
            ScreenRenderHook.setOverlayText(class_2561.method_43470("No leak detected, area is fully enclosed"));
            this.noLeakEnclosedAreaPreview.clear();
            task.positionSet.forEach(this.noLeakEnclosedAreaPreview::add);
         } else {
            this.leakPath = task.retracePath(end);
            if (this.leakPath != null && !this.leakPath.isEmpty()) {
               ScreenRenderHook.setOverlayText(class_2561.method_43470("Leak found, path shown"));
            } else {
               ScreenRenderHook.setOverlayText(class_2561.method_43470("Leak found, but path couldn't be retraced"));
               this.clearShownLeakPath();
            }
         }
      }
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      if (this.leakPath != null && !this.leakPath.isEmpty()) {
         long origin = this.leakPath.getLong(0);
         int originX = class_2338.method_10061(origin);
         int originY = class_2338.method_10071(origin);
         int originZ = class_2338.method_10083(origin);
         if (this.leakPathVertices == null) {
            this.leakPathVertices = new AxiomVertexData();
            this.leakPathVertices.update(class_5596.field_27377, class_290.field_29337, consumer -> {
               int lastX = 0;
               int lastY = 0;
               int lastZ = 0;
               Shapes.lineBox(consumer, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, RenderHelper.baseLineWidth);
               LongIterator iterator = this.leakPath.longIterator();
               iterator.nextLong();

               while (iterator.hasNext()) {
                  long pos = iterator.nextLong();
                  int x = class_2338.method_10061(pos) - originX;
                  int y = class_2338.method_10071(pos) - originY;
                  int z = class_2338.method_10083(pos) - originZ;
                  Shapes.line(consumer, 1.0F, 1.0F, 1.0F, lastX + 0.5F, lastY + 0.5F, lastZ + 0.5F, x + 0.5F, y + 0.5F, z + 0.5F);
                  lastX = x;
                  lastY = y;
                  lastZ = z;
               }

               Shapes.lineBox(consumer, lastX, lastY, lastZ, lastX + 1, lastY + 1, lastZ + 1, RenderHelper.baseLineWidth);
            });
         }

         class_4587 poseStack = rc.poseStack();
         poseStack.method_22903();
         poseStack.method_22904(originX - rc.x(), originY - rc.y(), originZ - rc.z());
         RenderHelper.pushModelViewMatrix(poseStack.method_23760().method_23761());
         AxiomRenderer.setShaderColour(1.0F, 0.1F, 0.1F, 1.0F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.leakPathVertices.upload());
         AxiomRenderer.setShaderColour(1.0F, 0.1F, 0.1F, 0.35F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, this.leakPathVertices.upload());
         AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.popModelViewStack();
         poseStack.method_22909();
      }

      if (this.detectLeaks) {
         this.noLeakEnclosedAreaPreview.render(rc, class_243.field_1353, 1);
      }

      if (Tool.getLookDirection() == null) {
         Selection.render(rc, false);
      } else {
         Selection.render(rc, true);
         if (!this.detectLeaks) {
            if (this.livePreviewFuture != null && this.livePreviewFuture.isDone()) {
               try {
                  FloodfillTask task = this.livePreviewFuture.get();
                  this.region.clear();
                  task.positionSet.forEach(this.region::add);
               } catch (InterruptedException | ExecutionException e) {
                  throw new RuntimeException(e);
               }

               this.livePreviewFuture = null;
            }

            if (this.livePreviewFuture == null) {
               RayCaster.RaycastResult result = Tool.raycastBlock();
               if (result == null) {
                  return;
               }

               class_2338 offset = result.getBlockPos().method_10093(result.getDirection());
               if (offset.equals(this.justAppliedBlockPos)) {
                  return;
               }

               this.justAppliedBlockPos = null;
               int previewLimit = this.limit[0];
               if (!offset.equals(this.lastPreviewOriginPos) || this.livePreviewCalculatedLimit != previewLimit) {
                  this.lastPreviewOriginPos = offset;
                  this.livePreviewCalculatedLimit = previewLimit;
                  FloodfillTask task;
                  if (Tool.getActiveBlock() == class_2246.field_10382.method_9564()) {
                     task = new FloodfillWaterTask(new PositionSet(), class_310.method_1551().field_1687, offset, this.getPropagationFlags());
                  } else {
                     task = new FloodfillTask(new PositionSet(), class_310.method_1551().field_1687, offset, this.getPropagationFlags());
                  }

                  this.livePreviewFuture = Tool.sharedPoolThreadExecutor.submit(() -> {
                     task.fill(previewLimit);
                     return task;
                  });
               }
            }

            this.region.render(rc, class_243.field_1353, 1);
         }
      }
   }

   private int getPropagationFlags() {
      int flags = 0;
      if (this.propagateUp) {
         flags |= MagicSelectionTask.PROPAGATION_FLAG_UP;
      }

      if (this.propagateDown) {
         flags |= MagicSelectionTask.PROPAGATION_FLAG_DOWN;
      }

      if (this.propagateHorizontal) {
         flags |= MagicSelectionTask.PROPAGATION_FLAG_HORIZONTAL;
      }

      if (this.propagateCorners) {
         flags |= MagicSelectionTask.PROPAGATION_FLAG_CORNERS;
      }

      return flags;
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.floodfill"));
      if (!this.detectLeaks) {
         ImGui.sliderInt(AxiomI18n.get("axiom.tool.generic.limit"), this.limit, 2, 10000000, 32);
      }

      if (ImGui.checkbox("Up", this.propagateUp)) {
         this.propagateUp = !this.propagateUp;
      }

      ImGui.sameLine();
      if (ImGui.checkbox("Down", this.propagateDown)) {
         this.propagateDown = !this.propagateDown;
      }

      if (ImGui.checkbox("Horizontal", this.propagateHorizontal)) {
         this.propagateHorizontal = !this.propagateHorizontal;
      }

      if (!this.propagateHorizontal) {
         this.propagateCorners = false;
      } else {
         ImGui.sameLine();
         if (ImGui.checkbox("Corners", this.propagateCorners)) {
            this.propagateCorners = !this.propagateCorners;
         }
      }

      ImGui.separator();
      if (ImGui.checkbox("Detect Leaks", this.detectLeaks)) {
         this.detectLeaks = !this.detectLeaks;
         this.clearShownLeakPath();
      }

      ImGui.sameLine();
      ImGuiHelper.helpMarker(
         "Instead of placing blocks, will show the shortest path leading to the edge of the world. Useful for finding gaps inside a build leading to the outside"
      );
      if ((this.leakPath != null || this.noLeakEnclosedAreaPreview.count() > 0) && ImGui.button("Clear Leak Path")) {
         this.clearShownLeakPath();
      }
   }

   private void clearShownLeakPath() {
      this.noLeakEnclosedAreaPreview.clear();
      this.leakPath = null;
      if (this.leakPathVertices != null) {
         this.leakPathVertices.close();
         this.leakPathVertices = null;
      }
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.floodfill");
   }

   @Override
   public void writeSettings(class_2487 tag) {
      tag.method_10569("Limit", this.limit[0]);
   }

   @Override
   public void loadSettings(class_2487 tag) {
      this.limit[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Limit", 100000);
   }

   @Override
   public char iconChar() {
      return '\ue919';
   }

   @Override
   public String keybindId() {
      return "floodfill";
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_FLOODFILL, AxiomPermission.BUILD_SECTION);
   }
}
