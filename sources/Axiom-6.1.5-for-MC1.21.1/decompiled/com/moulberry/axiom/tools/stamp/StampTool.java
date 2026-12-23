package com.moulberry.axiom.tools.stamp;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.blueprint.Blueprint;
import com.moulberry.axiom.blueprint.BlueprintHeader;
import com.moulberry.axiom.blueprint.BlueprintIo;
import com.moulberry.axiom.clipboard.Clipboard;
import com.moulberry.axiom.clipboard.ClipboardObject;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.collections.Position2dSet;
import com.moulberry.axiom.collections.Position2dToIntMap;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.GenericRadiusAdjustment;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.widgets.PresetWidget;
import com.moulberry.axiom.editor.windows.clipboard.BlueprintBrowserWindow;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.mask.elements.ConstantMaskElement;
import com.moulberry.axiom.noise.WhiteNoise;
import com.moulberry.axiom.noise.generic.PositionalRandom;
import com.moulberry.axiom.pather.ToolPatherSurface;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.utils.NbtHelper;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import com.moulberry.axiom.world_modification.HistoryEntry;
import com.moulberry.axiomclientapi.pathers.BallShape;
import imgui.moulberry92.ImGui;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Predicate;
import net.minecraft.class_1011;
import net.minecraft.class_1923;
import net.minecraft.class_2335;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2352;
import org.jetbrains.annotations.Nullable;

public class StampTool implements Tool {
   private final List<StampPlacement> brushPlacements = new ArrayList<>();
   private final List<IntermediatePlacement> intermediatePlacements = new ArrayList<>();
   private final ChunkedBooleanRegion previewFailingDestinationMask = new ChunkedBooleanRegion();
   private final ChunkedBooleanRegion previewFailingDestinationMaskForSinglePlacement = new ChunkedBooleanRegion();
   private final Map<ChunkedBlockRegion, List<class_243>> renderMap = new IdentityHashMap<>();
   private StampPlacement cachedSinglePlacementPreview = null;
   private class_2338 cachedSinglePlacementPreviewLocation = null;
   private final ChunkedBooleanRegion previewSphere = new ChunkedBooleanRegion();
   private final ChunkedBooleanRegion stampBlocksPreview = new ChunkedBooleanRegion();
   private int oldRadius = -1;
   private int oldBrushShape = -1;
   private boolean usingTool = false;
   private ToolPatherSurface toolPather = null;
   private class_243 lastPlayerPos = class_243.field_1353;
   private boolean updateRenderMap = false;
   private final Position2dToIntMap heightMap = new Position2dToIntMap(Integer.MIN_VALUE);
   private Future<StampTool.AsyncComputationResult> asyncComputationFuture = null;
   private boolean heightMapDirty = false;
   private boolean selectedGizmo = false;
   private final int[] brushShape = new int[]{0};
   private final int[] radius = new int[]{4};
   private final GenericRadiusAdjustment radiusAdjustment = new GenericRadiusAdjustment(64);
   private final int[] placeMode = new int[]{0};
   private final int[] stampDirection = new int[]{0};
   private final float[] baseChance = new float[]{1.0F};
   private final int[] minSpacingPercentage = new int[]{100};
   private final int[] maskMode = new int[]{0};
   private boolean randomYaw = true;
   private boolean randomXZFlip = true;
   private boolean keepExisting = false;
   private boolean extendFoundationToGround = false;
   private boolean applyGravity = false;
   private final List<ClipboardObject> blueprints = new ArrayList<>();
   private final List<TransformedBlockRegions> transformedBlueprints = new ArrayList<>();
   private final List<StampBlueprintConfig> blueprintSettings = new ArrayList<>();
   private final Map<String, class_2338> savedOffsets = new HashMap<>();
   private class_2350 currentDirection = class_2350.field_11036;
   private final PresetWidget presetWidget = new PresetWidget(this, "stamp");
   private boolean settingsChanged = false;

   @Override
   public void reset() {
      this.partialReset();
      this.renderMap.clear();
      this.previewFailingDestinationMask.clear();
      this.intermediatePlacements.clear();
      this.selectedGizmo = false;
   }

   @Override
   public void toolDeselected() {
      BlueprintBrowserWindow.resetCallback();
   }

   private void partialReset() {
      this.usingTool = false;
      this.brushPlacements.clear();
      this.stampBlocksPreview.clear();
      this.cachedSinglePlacementPreview = null;
      this.previewFailingDestinationMaskForSinglePlacement.clear();
      if (this.asyncComputationFuture != null) {
         this.asyncComputationFuture.cancel(true);
         this.asyncComputationFuture = null;
      }

      this.heightMap.clear();
      this.heightMapDirty = false;
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case RIGHT_MOUSE:
            this.partialReset();
            switch (this.stampDirection[0]) {
               case 0:
                  this.currentDirection = class_2350.field_11036;
                  break;
               case 1:
                  this.currentDirection = class_2350.field_11033;
                  break;
               case 2:
                  this.currentDirection = class_2350.field_11043;
                  break;
               case 3:
                  this.currentDirection = class_2350.field_11034;
                  break;
               case 4:
                  this.currentDirection = class_2350.field_11035;
                  break;
               case 5:
                  this.currentDirection = class_2350.field_11039;
            }

            if (!this.blueprints.isEmpty()) {
               MaskElement mask;
               if (this.maskMode[0] != 1) {
                  mask = MaskManager.getSourceMask();
               } else {
                  mask = new ConstantMaskElement(true);
               }

               if (this.isSinglePlacement()) {
                  RayCaster.RaycastResult raycastResult = Tool.raycastBlock(false, false, Tool.defaultIncludeFluids());
                  if (raycastResult != null) {
                     class_2338 hovered = raycastResult.blockPos();
                     MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
                     maskContext.setPosition(hovered.method_10263(), hovered.method_10264(), hovered.method_10260());
                     if (mask.test(maskContext)) {
                        class_2338 offset = hovered.method_10093(raycastResult.direction());
                        StampPlacement placement = this.createSinglePlacement(
                           offset.method_10263(), offset.method_10264(), offset.method_10260(), raycastResult.direction()
                        );
                        if (placement != null) {
                           if (this.isImmediatePlacement()) {
                              this.brushPlacements.add(placement);
                              this.doPlacement();
                           } else {
                              Gizmo gizmo = new Gizmo(new class_2338(placement.baseX(), placement.baseY(), placement.baseZ()));
                              gizmo.enableAxes = false;
                              gizmo.enableRotation = true;
                              gizmo.yAxisRotationOnly = true;
                              this.intermediatePlacements.add(new IntermediatePlacement(gizmo, placement));
                              this.partialReset();
                              this.updateClosestGizmos(class_310.method_1551().field_1724.method_33571());
                              this.updateRenderMap = true;
                           }
                        }
                     }
                  }
               } else {
                  this.usingTool = true;
                  this.toolPather = new ToolPatherSurface(this.radius[0], BallShape.getByIndex(this.brushShape[0]), mask, this.currentDirection);
               }
            }

            for (IntermediatePlacement intermediate : this.intermediatePlacements) {
               intermediate.gizmo.enableAxes = false;
            }

            this.selectedGizmo = false;
            return UserAction.ActionResult.USED_STOP;
         case LEFT_MOUSE:
            for (IntermediatePlacement intermediate : this.intermediatePlacements) {
               if (intermediate.gizmo.enableAxes && intermediate.gizmo.leftClick()) {
                  this.selectedGizmo = true;
                  return UserAction.ActionResult.USED_STOP;
               }
            }

            Gizmo disableExcept = null;

            for (IntermediatePlacement intermediate : this.intermediatePlacements) {
               if (!intermediate.gizmo.enableAxes && intermediate.gizmo.leftClick()) {
                  this.selectedGizmo = true;
                  disableExcept = intermediate.gizmo;
                  break;
               }
            }

            if (disableExcept != null) {
               for (IntermediatePlacement intermediate : this.intermediatePlacements) {
                  if (intermediate.gizmo != disableExcept) {
                     intermediate.gizmo.enableAxes = false;
                  }
               }

               return UserAction.ActionResult.USED_STOP;
            }

            if (!EditorUI.isCtrlOrCmdDown()) {
               for (IntermediatePlacement intermediate : this.intermediatePlacements) {
                  intermediate.gizmo.enableAxes = false;
               }

               this.selectedGizmo = false;
            }

            return UserAction.ActionResult.NOT_HANDLED;
         case ENTER:
            if (!this.brushPlacements.isEmpty() || !this.intermediatePlacements.isEmpty()) {
               this.doPlacement();
            }
            break;
         case REDO:
            if (this.usingTool || !this.intermediatePlacements.isEmpty()) {
               return UserAction.ActionResult.USED_STOP;
            }
            break;
         case ESCAPE:
            boolean disabled = false;
            this.updateRenderMap = true;

            for (IntermediatePlacement intermediatePlacement : this.intermediatePlacements) {
               if (intermediatePlacement.gizmo.enableAxes) {
                  intermediatePlacement.gizmo.enableAxes = false;
                  disabled = true;
               }
            }

            this.selectedGizmo = false;
            if (disabled) {
               return UserAction.ActionResult.USED_STOP;
            }

            if (this.usingTool) {
               this.partialReset();
               this.updateRenderMap();
               return UserAction.ActionResult.USED_STOP;
            }

            if (!this.intermediatePlacements.isEmpty()) {
               this.reset();
               return UserAction.ActionResult.USED_STOP;
            }
            break;
         case DELETE:
         case UNDO:
            this.updateRenderMap = true;
            boolean removed = false;
            int i = 0;

            for (; i < this.intermediatePlacements.size(); i++) {
               if (this.intermediatePlacements.get(i).gizmo.enableAxes) {
                  this.intermediatePlacements.remove(i);
                  i--;
                  removed = true;
               }
            }

            this.selectedGizmo = false;
            if (removed) {
               return UserAction.ActionResult.USED_STOP;
            }

            if (this.usingTool || !this.intermediatePlacements.isEmpty()) {
               this.reset();
               return UserAction.ActionResult.USED_STOP;
            }
      }

      return UserAction.ActionResult.NOT_HANDLED;
   }

   private void doPlacement() {
      ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
      Long2ObjectMap<CompressedBlockEntity> blockEntities = new Long2ObjectOpenHashMap();
      MaskElement mask;
      if (this.maskMode[0] != 0) {
         mask = MaskManager.getDestMask();
      } else {
         mask = new ConstantMaskElement(true);
      }

      MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
      if (this.extendFoundationToGround) {
         for (StampPlacement placement : this.brushPlacements) {
            placement.pasteIntoExtendToGround(chunkedBlockRegion, blockEntities, maskContext, mask, this.keepExisting);
         }

         for (IntermediatePlacement intermediate : this.intermediatePlacements) {
            intermediate.placement.pasteIntoExtendToGround(chunkedBlockRegion, blockEntities, maskContext, mask, this.keepExisting);
         }
      } else if (this.applyGravity) {
         for (StampPlacement placement : this.brushPlacements) {
            placement.pasteIntoApplyGravity(chunkedBlockRegion, blockEntities, class_310.method_1551().field_1687, maskContext, mask, this.keepExisting);
         }

         for (IntermediatePlacement intermediate : this.intermediatePlacements) {
            intermediate.placement
               .pasteIntoApplyGravity(chunkedBlockRegion, blockEntities, class_310.method_1551().field_1687, maskContext, mask, this.keepExisting);
         }
      } else {
         for (StampPlacement placement : this.brushPlacements) {
            placement.pasteInto(chunkedBlockRegion, blockEntities, maskContext, mask, this.keepExisting);
         }

         for (IntermediatePlacement intermediate : this.intermediatePlacements) {
            intermediate.placement.pasteInto(chunkedBlockRegion, blockEntities, maskContext, mask, this.keepExisting);
         }
      }

      int modifiers = this.keepExisting ? HistoryEntry.MODIFIER_KEEP_EXISTING : 0;
      String countString = NumberFormat.getInstance().format(chunkedBlockRegion.count());
      String historyDescription = AxiomI18n.get("axiom.history_description.placed", countString);
      RegionHelper.pushBlockRegionChange(chunkedBlockRegion, blockEntities, historyDescription, modifiers);
      this.reset();
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      if (this.blueprints.isEmpty() && this.intermediatePlacements.isEmpty()) {
         Selection.render(rc, true);
      } else {
         class_243 lookDirection = Tool.getLookDirection();
         boolean isLeftDown = Tool.isMouseDown(0);
         boolean isCtrlDown = EditorUI.isCtrlOrCmdDown();
         boolean showGizmo = !isCtrlDown;
         boolean renderGizmos = showGizmo;
         boolean gizmoHovered = false;
         boolean placementMoved = false;
         class_243 playerPos = class_310.method_1551().field_1724.method_33571();
         if (playerPos.method_1025(this.lastPlayerPos) > 1.0) {
            this.lastPlayerPos = playerPos;
            this.updateClosestGizmos(playerPos);
         }

         int maxPlacements = Math.min(64, this.intermediatePlacements.size());

         for (int i = 0; i < maxPlacements; i++) {
            IntermediatePlacement intermediate = this.intermediatePlacements.get(i);
            Gizmo gizmo = intermediate.gizmo;
            class_2338 previousTarget = gizmo.getTargetPosition();
            gizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, showGizmo);
            if (gizmo.enableAxes) {
               gizmo.setAxisDirections(
                  rc.x() > gizmo.getTargetPosition().method_10263(),
                  rc.y() > gizmo.getTargetPosition().method_10264(),
                  rc.z() > gizmo.getTargetPosition().method_10260()
               );
               gizmoHovered = true;
               this.selectedGizmo = true;
               if (!gizmo.isGrabbed()) {
                  Gizmo.GizmoRotation gizmoRotation = gizmo.popRotation();
                  if (gizmoRotation != null) {
                     int rotations = Math.round((float)Math.toDegrees(gizmoRotation.radians()) / 90.0F);
                     if (rotations != 0) {
                        intermediate.placement = intermediate.placement.rotate(rotations);
                        placementMoved = true;
                     }
                  }
               }
            }

            if (gizmo.isGrabbed()) {
               renderGizmos = true;
            }

            if (gizmo.isHovered()) {
               gizmoHovered = true;
            }

            class_2338 newTarget = gizmo.getTargetPosition();
            if (!newTarget.equals(previousTarget)) {
               intermediate.placement = intermediate.placement.withBasePosition(newTarget.method_10263(), newTarget.method_10264(), newTarget.method_10260());
               placementMoved = true;
            }
         }

         float opacity = (float)Math.sin(rc.nanos() / 1000000.0 / 50.0 / 8.0);
         if (!this.usingTool) {
            RayCaster.RaycastResult result = Tool.raycastBlock(false, false, Tool.defaultIncludeFluids());
            if (result == null) {
               Selection.render(rc, !this.intermediatePlacements.isEmpty());
            } else {
               Selection.render(rc, true);
               if (!gizmoHovered) {
                  if (this.isSinglePlacement()) {
                     MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
                     MaskElement sourceMask = null;
                     if (this.maskMode[0] != 1) {
                        sourceMask = MaskManager.getSourceMask();
                     }

                     class_2338 hovered = result.blockPos();
                     maskContext.setPosition(hovered.method_10263(), hovered.method_10264(), hovered.method_10260());
                     if (sourceMask == null || sourceMask.test(maskContext)) {
                        class_2338 offset = hovered.method_10093(result.direction());
                        StampPlacement placement;
                        if (this.cachedSinglePlacementPreview != null && Objects.equals(this.cachedSinglePlacementPreviewLocation, offset)) {
                           placement = this.cachedSinglePlacementPreview;
                        } else {
                           this.previewFailingDestinationMaskForSinglePlacement.clear();
                           placement = this.createSinglePlacement(offset.method_10263(), offset.method_10264(), offset.method_10260(), result.direction());
                           if (placement != null && this.maskMode[0] != 0) {
                              MaskElement destMask = MaskManager.getDestMask();
                              placement.applyFailingDestinationMaskPreview(this.previewFailingDestinationMaskForSinglePlacement, maskContext, destMask);
                           }

                           this.cachedSinglePlacementPreview = placement;
                           this.cachedSinglePlacementPreviewLocation = offset;
                        }

                        if (placement != null) {
                           Tool.renderRaycastOverlay(rc, result);
                           placement.blockRegion().render(rc, placement.getRenderOffset(), 0.35F, 0.15F - opacity * 0.1F);
                           if (this.maskMode[0] != 0) {
                              this.previewFailingDestinationMaskForSinglePlacement.render(rc, class_243.field_1353, 8);
                           }
                        }
                     }
                  } else {
                     int radius = this.radius[0];
                     int brushShape = this.brushShape[0];
                     if (this.oldRadius != radius || this.oldBrushShape != brushShape) {
                        this.oldRadius = radius;
                        this.oldBrushShape = brushShape;
                        this.previewSphere.clear();
                        BallShape.getByIndex(brushShape).fillRegion(this.previewSphere, radius);
                     }

                     this.previewSphere.render(rc, class_243.method_24954(result.getBlockPos()), 1);
                  }
               }
            }

            if (placementMoved || this.updateRenderMap) {
               this.updateRenderMap();
            }

            for (Entry<ChunkedBlockRegion, List<class_243>> entry : this.renderMap.entrySet()) {
               for (class_243 offset : entry.getValue()) {
                  entry.getKey().render(rc, offset, 1.0F, 0.15F - opacity * 0.1F);
               }
            }

            if (renderGizmos) {
               maxPlacements = Math.min(64, this.intermediatePlacements.size());

               for (int i = 0; i < maxPlacements; i++) {
                  IntermediatePlacement intermediate = this.intermediatePlacements.get(i);
                  intermediate.gizmo.render(rc, isCtrlDown);
               }
            }
         } else if (Tool.cancelUsing()) {
            this.partialReset();
            this.updateRenderMap();
         } else if (!Tool.isMouseDown(1)) {
            if (this.isImmediatePlacement()) {
               this.doPlacement();
            } else {
               for (StampPlacement placement : this.brushPlacements) {
                  Gizmo gizmo = new Gizmo(new class_2338(placement.baseX(), placement.baseY(), placement.baseZ()));
                  gizmo.enableAxes = false;
                  gizmo.enableRotation = true;
                  gizmo.yAxisRotationOnly = true;
                  this.intermediatePlacements.add(new IntermediatePlacement(gizmo, placement));
               }

               this.partialReset();
               this.updateClosestGizmos(class_310.method_1551().field_1724.method_33571());
            }
         } else {
            class_638 level = class_310.method_1551().field_1687;
            if (level == null) {
               return;
            }

            Selection.render(rc, true);
            WhiteNoise whiteNoise = new WhiteNoise(428362042);
            int surfaceDirection = this.currentDirection.method_10171() == class_2352.field_11060 ? -1 : 1;
            class_2335 axisCycle = class_2335.method_10057(this.currentDirection.method_10166(), class_2351.field_11052);
            this.heightMapDirty = this.heightMapDirty | this.toolPather.update((x, y, z) -> {
               this.stampBlocksPreview.add(x, y, z);
               if (this.baseChance[0] > 0.99 || whiteNoise.evaluate(x, z) < this.baseChance[0]) {
                  int a = axisCycle.method_10056(x, y, z, class_2351.field_11048);
                  int b = axisCycle.method_10056(x, y, z, class_2351.field_11052);
                  int c = axisCycle.method_10056(x, y, z, class_2351.field_11051);
                  this.heightMap.put(a, c, b + surfaceDirection);
               }
            });
            boolean changed = false;
            if (this.asyncComputationFuture != null) {
               if (this.asyncComputationFuture.isDone()) {
                  try {
                     StampTool.AsyncComputationResult result = this.asyncComputationFuture.get();
                     this.brushPlacements.clear();
                     this.brushPlacements.addAll(result.newBrushPlacements);
                     this.intermediatePlacements.removeIf(intermediatex -> {
                        StampPlacement placement = intermediatex.placement;
                        return result.spacingBlacklistSet.contains(placement.baseX(), placement.baseZ());
                     });
                     changed = true;
                  } catch (InterruptedException | ExecutionException e) {
                     throw new RuntimeException(e);
                  }

                  this.asyncComputationFuture = null;
               }
            } else if (this.heightMapDirty) {
               Position2dToIntMap heightMap = this.heightMap.copy();
               int minSpacingPercentage = this.minSpacingPercentage[0];
               List<StampBlueprintConfig> blueprintSettings = new ArrayList<>();

               for (StampBlueprintConfig blueprintSetting : this.blueprintSettings) {
                  blueprintSettings.add(blueprintSetting.copy());
               }

               this.updateTransformedBlueprintList();
               this.asyncComputationFuture = Tool.sharedSingleThreadExecutor
                  .submit(
                     () -> update(
                        heightMap,
                        blueprintSettings,
                        new ArrayList<>(this.transformedBlueprints),
                        minSpacingPercentage,
                        this.randomYaw,
                        this.randomXZFlip,
                        this.currentDirection
                     )
                  );
               this.heightMapDirty = false;
            }

            if (changed || placementMoved || this.updateRenderMap) {
               this.updateRenderMap();
            }

            for (Entry<ChunkedBlockRegion, List<class_243>> entry : this.renderMap.entrySet()) {
               for (class_243 offset : entry.getValue()) {
                  entry.getKey().render(rc, offset, 1.0F, 0.15F - opacity * 0.1F);
               }
            }

            if (this.maskMode[0] != 0) {
               this.previewFailingDestinationMask.render(rc, class_243.field_1353, 8);
            }

            this.stampBlocksPreview.render(rc, class_243.field_1353, 1);
            if (renderGizmos) {
               maxPlacements = Math.min(64, this.intermediatePlacements.size());

               for (int i = 0; i < maxPlacements; i++) {
                  IntermediatePlacement intermediate = this.intermediatePlacements.get(i);
                  intermediate.gizmo.render(rc, isCtrlDown);
               }
            }
         }
      }
   }

   private boolean isSinglePlacement() {
      return this.placeMode[0] == 2 || this.placeMode[0] == 3;
   }

   private boolean isImmediatePlacement() {
      return this.placeMode[0] == 0 || this.placeMode[0] == 2;
   }

   private void updateTransformedBlueprintList() {
      if (this.transformedBlueprints.size() < this.blueprints.size()) {
         for (int i = this.transformedBlueprints.size(); i < this.blueprints.size(); i++) {
            this.transformedBlueprints.add(new TransformedBlockRegions(this.blueprints.get(i).blockRegion(), this.blueprints.get(i).blockEntities()));
         }
      } else if (this.transformedBlueprints.size() > this.blueprints.size()) {
         int toRemove = this.transformedBlueprints.size() - this.blueprints.size();

         for (int i = 0; i < toRemove; i++) {
            this.transformedBlueprints.remove(this.transformedBlueprints.size() - 1);
         }
      }

      for (int i = 0; i < this.transformedBlueprints.size(); i++) {
         TransformedBlockRegions transformed = this.transformedBlueprints.get(i);
         ChunkedBlockRegion blockRegion = this.blueprints.get(i).blockRegion();
         if (transformed.getBlocks(0, false, false) != blockRegion) {
            this.transformedBlueprints.set(i, new TransformedBlockRegions(blockRegion, this.blueprints.get(i).blockEntities()));
         }
      }
   }

   private void updateClosestGizmos(class_243 playerPos) {
      this.intermediatePlacements
         .sort(Comparator.comparingDouble(intermediate -> intermediate.gizmo.enableAxes ? 0.0 : intermediate.gizmo.getTargetPosition().method_19770(playerPos)));
   }

   private void updateRenderMap() {
      this.updateRenderMap = false;
      this.renderMap.clear();
      this.previewFailingDestinationMask.clear();
      MaskContext maskContext = null;
      MaskElement destMask = null;
      if (this.maskMode[0] != 0) {
         maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
         destMask = MaskManager.getDestMask();
      }

      for (StampPlacement placement : this.brushPlacements) {
         this.renderMap.computeIfAbsent(placement.blockRegion(), k -> new ArrayList<>()).add(placement.getRenderOffset());
         if (destMask != null) {
            placement.applyFailingDestinationMaskPreview(this.previewFailingDestinationMask, maskContext, destMask);
         }
      }

      for (IntermediatePlacement intermediate : this.intermediatePlacements) {
         StampPlacement placement = intermediate.placement;
         this.renderMap.computeIfAbsent(placement.blockRegion(), k -> new ArrayList<>()).add(placement.getRenderOffset());
         if (destMask != null) {
            placement.applyFailingDestinationMaskPreview(this.previewFailingDestinationMask, maskContext, destMask);
         }
      }
   }

   private static StampTool.AsyncComputationResult update(
      Position2dToIntMap heightMap,
      List<StampBlueprintConfig> blueprintSettings,
      List<TransformedBlockRegions> transformedBlueprints,
      int minSpacingPercentage,
      boolean randomYaw,
      boolean randomXZFlip,
      class_2350 direction
   ) {
      class_2335 axisCycle = class_2335.method_10057(direction.method_10166(), class_2351.field_11052);
      class_2335 axisCycleInverse = axisCycle.method_10055();
      PositionalRandom positionalRandom = new PositionalRandom(0L, 0L);
      class_1923 chunkPos = heightMap.getLastChunk();
      int relA = chunkPos.field_9181 * 16 + 8;
      int relC = chunkPos.field_9180 * 16 + 8;
      LongList positions = new LongArrayList();
      heightMap.forEachEntry((ax, cx, bx) -> {
         positionalRandom.at(cx, ax, bx);
         int weight = positionalRandom.nextInt();
         long position = (weight & 4294967295L) << 32 | ((short)(ax - relA) & 65535L) << 16 | (short)(cx - relC) & 65535L;
         positions.add(position);
      });
      positions.unstableSort(null);
      Position2dSet spacingBlacklistSet = new Position2dSet();
      List<StampPlacement> newBrushPlacements = new ArrayList<>();
      float totalWeight = 0.0F;

      for (StampBlueprintConfig config : blueprintSettings) {
         totalWeight += config.chance()[0];
      }

      float invTotalWeight = 1.0F / totalWeight;

      for (int index = 0; index < positions.size(); index++) {
         long pos = positions.getLong(index);
         int a = (short)(pos >>> 16 & 65535L) + relA;
         int c = (short)(pos & 65535L) + relC;
         int b = heightMap.get(a, c);
         if (!spacingBlacklistSet.contains(a, c)) {
            positionalRandom.at(a, b, c);
            int blueprintIndex = -1;
            float blueprintFloat = positionalRandom.nextFloat();

            for (int i = 0; i < blueprintSettings.size(); i++) {
               StampBlueprintConfig config = blueprintSettings.get(i);
               blueprintFloat -= config.chance()[0] * invTotalWeight;
               if (blueprintFloat <= 0.0F) {
                  blueprintIndex = i;
                  break;
               }
            }

            if (blueprintIndex < 0) {
               blueprintIndex = blueprintSettings.size() - 1;
            }

            StampBlueprintConfig config = blueprintSettings.get(blueprintIndex);
            int rotation = randomYaw ? positionalRandom.nextInt(4) : 0;
            boolean flipX = randomXZFlip && positionalRandom.nextBoolean();
            boolean flipZ = !randomYaw && randomXZFlip && positionalRandom.nextBoolean();
            int x = axisCycleInverse.method_10056(a, b, c, class_2351.field_11048);
            int y = axisCycleInverse.method_10056(a, b, c, class_2351.field_11052);
            int z = axisCycleInverse.method_10056(a, b, c, class_2351.field_11051);
            TransformedBlockRegions transformed = transformedBlueprints.get(blueprintIndex);
            ChunkedBlockRegion blockRegion = transformed.getBlocks(rotation, flipX, flipZ);
            int[] offset = new int[]{0, 0, 0};
            if (config.automaticOffset()[0]) {
               class_2382 min = blockRegion.min();
               class_2382 max = blockRegion.max();
               if (min != null && max != null) {
                  switch (direction) {
                     case field_11036:
                        offset[1] = (min.method_10264() + max.method_10264()) / 2 - min.method_10264();
                        break;
                     case field_11033:
                        offset[1] = (min.method_10264() + max.method_10264()) / 2 - max.method_10264();
                        break;
                     case field_11043:
                        offset[2] = (min.method_10260() + max.method_10260()) / 2 - max.method_10260();
                        break;
                     case field_11035:
                        offset[2] = (min.method_10260() + max.method_10260()) / 2 - min.method_10260();
                        break;
                     case field_11034:
                        offset[0] = (min.method_10263() + max.method_10263()) / 2 - min.method_10263();
                        break;
                     case field_11039:
                        offset[0] = (min.method_10263() + max.method_10263()) / 2 - max.method_10263();
                  }
               }
            } else {
               offset = config.offset();
            }

            StampPlacement stampPlacement = new StampPlacement(
               blockRegion,
               transformed.getBlockEntities(rotation, flipX, flipZ),
               transformed,
               rotation,
               flipX,
               flipZ,
               x + offset[0],
               y + offset[1],
               z + offset[2],
               x,
               y,
               z
            );
            newBrushPlacements.add(stampPlacement);
            float minSpacingA = 0.0F;
            float minSpacingC = 0.0F;
            ChunkedBlockRegion region = stampPlacement.blockRegion();
            class_2338 regionMin = region.min();
            class_2338 regionMax = region.max();
            if (regionMin != null && regionMax != null) {
               class_2382 size = regionMax.method_10059(regionMin);
               int sizeA = axisCycle.method_10056(size.method_10263(), size.method_10264(), size.method_10260(), class_2351.field_11048) + 1;
               int sizeC = axisCycle.method_10056(size.method_10263(), size.method_10264(), size.method_10260(), class_2351.field_11051) + 1;
               minSpacingA = sizeA * minSpacingPercentage / 100.0F * 1.414F;
               minSpacingC = sizeC * minSpacingPercentage / 100.0F * 1.414F;
            }

            if (minSpacingA > 0.0F && minSpacingC > 0.0F) {
               int halfA = (int)Math.ceil(minSpacingA / 2.0F);
               int halfC = (int)Math.ceil(minSpacingC / 2.0F);

               for (int ao = -halfA; ao <= halfA; ao++) {
                  for (int co = -halfC; co <= halfC; co++) {
                     float ar = ao / (minSpacingA / 2.0F + 1.0F);
                     float cr = co / (minSpacingC / 2.0F + 1.0F);
                     if (ar * ar + cr * cr <= 1.0F) {
                        spacingBlacklistSet.add(a + ao, c + co);
                     }
                  }
               }
            }
         }
      }

      return new StampTool.AsyncComputationResult(spacingBlacklistSet, newBrushPlacements);
   }

   @Nullable
   private StampPlacement createSinglePlacement(int x, int y, int z, class_2350 direction) {
      if (this.blueprintSettings.isEmpty()) {
         return null;
      }

      this.updateTransformedBlueprintList();
      PositionalRandom positionalRandom = new PositionalRandom(0L, 0L);
      float totalWeight = 0.0F;

      for (StampBlueprintConfig config : this.blueprintSettings) {
         totalWeight += config.chance()[0];
      }

      float invTotalWeight = 1.0F / totalWeight;
      positionalRandom.at(x, y, z);
      int blueprintIndex = -1;
      float blueprintFloat = positionalRandom.nextFloat();

      for (int i = 0; i < this.blueprintSettings.size(); i++) {
         StampBlueprintConfig config = this.blueprintSettings.get(i);
         blueprintFloat -= config.chance()[0] * invTotalWeight;
         if (blueprintFloat <= 0.0F) {
            blueprintIndex = i;
            break;
         }
      }

      if (blueprintIndex < 0) {
         blueprintIndex = this.blueprintSettings.size() - 1;
      }

      StampBlueprintConfig config = this.blueprintSettings.get(blueprintIndex);
      int rotation = this.randomYaw ? positionalRandom.nextInt(4) : 0;
      boolean flipX = this.randomXZFlip && positionalRandom.nextBoolean();
      boolean flipZ = !this.randomYaw && this.randomXZFlip && positionalRandom.nextBoolean();
      TransformedBlockRegions transformed = this.transformedBlueprints.get(blueprintIndex);
      ChunkedBlockRegion blockRegion = transformed.getBlocks(rotation, flipX, flipZ);
      int[] offset = new int[]{0, 0, 0};
      if (config.automaticOffset()[0]) {
         class_2382 min = blockRegion.min();
         class_2382 max = blockRegion.max();
         if (min != null && max != null) {
            switch (direction) {
               case field_11036:
                  offset[1] = (min.method_10264() + max.method_10264()) / 2 - min.method_10264();
                  break;
               case field_11033:
                  offset[1] = (min.method_10264() + max.method_10264()) / 2 - max.method_10264();
                  break;
               case field_11043:
                  offset[2] = (min.method_10260() + max.method_10260()) / 2 - max.method_10260();
                  break;
               case field_11035:
                  offset[2] = (min.method_10260() + max.method_10260()) / 2 - min.method_10260();
                  break;
               case field_11034:
                  offset[0] = (min.method_10263() + max.method_10263()) / 2 - min.method_10263();
                  break;
               case field_11039:
                  offset[0] = (min.method_10263() + max.method_10263()) / 2 - max.method_10263();
            }
         }
      } else {
         offset = config.offset();
      }

      return new StampPlacement(
         blockRegion,
         transformed.getBlockEntities(rotation, flipX, flipZ),
         transformed,
         rotation,
         flipX,
         flipZ,
         x + offset[0],
         y + offset[1],
         z + offset[2],
         x,
         y,
         z
      );
   }

   @Override
   public void displayImguiOptions() {
      if (!this.blueprints.isEmpty()) {
         if (!this.isSinglePlacement()) {
            ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.generic.brush"));
            this.settingsChanged = this.settingsChanged
               | ImGuiHelper.combo(AxiomI18n.get("axiom.tool.generic.brush_shape"), this.brushShape, BallShape.getAllNames());
            this.settingsChanged = this.settingsChanged | ImGui.sliderInt(AxiomI18n.get("axiom.tool.generic.brush_radius"), this.radius, 0, 64);
         }

         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.stamp"));
         this.settingsChanged = this.settingsChanged
            | ImGuiHelper.combo(
               AxiomI18n.get("axiom.tool.stamp.place"),
               this.placeMode,
               new String[]{
                  AxiomI18n.get("axiom.tool.stamp.place_immediate"),
                  AxiomI18n.get("axiom.tool.stamp.place_deferred"),
                  "Single (Immediate)",
                  "Single (Deferred)"
               }
            );
         if (!this.isSinglePlacement()) {
            this.settingsChanged = this.settingsChanged
               | ImGuiHelper.combo(
                  AxiomI18n.get("axiom.tool.stamp.direction"), this.stampDirection, new String[]{"Top", "Bottom", "North", "East", "South", "West"}
               );
            this.settingsChanged = this.settingsChanged
               | ImGui.sliderFloat(AxiomI18n.get("axiom.tool.stamp.base_chance"), this.baseChance, 0.001F, 1.0F, "%.3f", 32);
            this.settingsChanged = this.settingsChanged
               | ImGui.sliderInt(AxiomI18n.get("axiom.tool.stamp.min_spacing"), this.minSpacingPercentage, 0, 800, "%d%%");
         }

         if (EditorWindowType.TOOL_MASKS.isOpen() || !Selection.getSelectionBuffer().isEmpty()) {
            ImGuiHelper.separatorWithText("Masking");
            ImGuiHelper.combo("Mask Mode", this.maskMode, new String[]{"Source", "Destination", "Source & Destination"});
            if (this.maskMode[0] == 0) {
               ImGuiHelper.tooltip(
                  "Mask/selection only affects where the blueprints can be positioned, e.g. masking 'block = grass_block' will make it so that the stamp tool can only place on grass blocks"
               );
            } else if (this.maskMode[0] == 1) {
               ImGuiHelper.tooltip("Mask/selection only affects final block placement");
            } else if (this.maskMode[0] == 2) {
               ImGuiHelper.tooltip("Mask/selection affects both blueprint positioning and final block placement");
            }
         }

         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.smooth.modifiers"));
         if (ImGui.checkbox(AxiomI18n.get("axiom.tool.stamp.random_yaw"), this.randomYaw)) {
            this.randomYaw = !this.randomYaw;
            this.settingsChanged = true;
         }

         if (ImGui.checkbox(AxiomI18n.get("axiom.tool.stamp.random_xz_flip"), this.randomXZFlip)) {
            this.randomXZFlip = !this.randomXZFlip;
            this.settingsChanged = true;
         }

         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.stamp.paste_options"));
         if (ImGui.checkbox(AxiomI18n.get("axiom.editorui.window.clipboard.placement_options.keep_existing"), this.keepExisting)) {
            this.keepExisting = !this.keepExisting;
            this.settingsChanged = true;
         }

         if (ImGui.checkbox(AxiomI18n.get("axiom.tool.stamp.extend_foundation_to_ground"), this.extendFoundationToGround)) {
            this.extendFoundationToGround = !this.extendFoundationToGround;
            this.settingsChanged = true;
         }

         ImGui.sameLine();
         ImGuiHelper.helpMarker(AxiomI18n.get("axiom.tool.stamp.extend_foundation_to_ground_tooltip"));
         if (!this.extendFoundationToGround && ImGui.checkbox("Apply Gravity", this.applyGravity)) {
            this.applyGravity = !this.applyGravity;
            this.settingsChanged = true;
         }
      }

      boolean canCreatePreset = AxiomClient.hasPermission(AxiomPermission.CAN_EXPORT_BLOCKS) && !this.blueprints.isEmpty();
      if (canCreatePreset || this.presetWidget.getPresetCount() > 0) {
         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.widget.presets"));
         this.presetWidget.displayImgui(this.settingsChanged, canCreatePreset);
      }

      if (this.settingsChanged) {
         this.cachedSinglePlacementPreview = null;
      }

      this.settingsChanged = false;
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.stamp.blueprints"));
      if (!AxiomClient.hasPermission(AxiomPermission.CAN_IMPORT_BLOCKS)) {
         ImGui.beginDisabled();
         ImGui.button(AxiomI18n.get("axiom.tool.stamp.add_blueprint"));
         ImGui.endDisabled();
         ImGuiHelper.tooltip("The server has disallowed the use of blueprints", 1024);
      } else if (ImGui.button(AxiomI18n.get("axiom.tool.stamp.add_blueprint"))) {
         Predicate<Blueprint> callback = blueprintx -> {
            if (ToolManager.isToolActive() && ToolManager.getCurrentTool() == this) {
               this.addBlueprint(new ClipboardObject.FromBlueprint(blueprintx));
               return true;
            } else {
               return false;
            }
         };
         BlueprintBrowserWindow.open(callback, true);
      }

      ImGui.sameLine();
      if (Clipboard.INSTANCE.isEmpty()) {
         ImGui.beginDisabled();
         ImGui.button("Add Clipboard");
         ImGui.endDisabled();
         ImGuiHelper.tooltip("Clipboard is empty", 1024);
      } else if (ImGui.button("Add Clipboard")) {
         this.addBlueprint(Clipboard.INSTANCE.getClipboard());
      }

      ImGui.sameLine();
      if (ImGui.button(AxiomI18n.get("axiom.editorui.window.clipboard.clear"))) {
         this.blueprints.clear();
         this.blueprintSettings.clear();
         this.settingsChanged = true;
      }

      int removeIndex = -1;

      for (int i = 0; i < Math.min(this.blueprintSettings.size(), this.blueprints.size()); i++) {
         ClipboardObject blueprint = this.blueprints.get(i);
         StampBlueprintConfig blueprintConfig = this.blueprintSettings.get(i);
         ImGui.pushStyleVar(11, 2.0F, 2.0F);
         ImGui.imageButton("##BlueprintThumbnail" + i, blueprint.thumbnailTextureId(), 64.0F, 64.0F, 0.0F, 1.0F, 1.0F, 0.0F);
         ImGui.popStyleVar();
         if (ImGui.isItemClicked(1)) {
            ImGui.openPopup("##EditBlueprint" + i);
         }

         if (ImGuiHelper.beginPopup("##EditBlueprint" + i)) {
            if (ImGui.menuItem(AxiomI18n.get("axiom.tool.path.remove"))) {
               removeIndex = i;
            }

            if (ImGui.menuItem("Rotate Clockwise (X)")) {
               this.blueprints.set(i, ClipboardObject.rotate(blueprint, class_2351.field_11048, -1));
            }

            if (ImGui.menuItem("Rotate Clockwise (Y)")) {
               this.blueprints.set(i, ClipboardObject.rotate(blueprint, class_2351.field_11052, -1));
            }

            if (ImGui.menuItem("Rotate Clockwise (Z)")) {
               this.blueprints.set(i, ClipboardObject.rotate(blueprint, class_2351.field_11051, -1));
            }

            if (ImGui.menuItem("Flip (X)")) {
               this.blueprints.set(i, ClipboardObject.flip(blueprint, class_2351.field_11048));
            }

            if (ImGui.menuItem("Flip (Y)")) {
               this.blueprints.set(i, ClipboardObject.flip(blueprint, class_2351.field_11052));
            }

            if (ImGui.menuItem("Flip (Z)")) {
               this.blueprints.set(i, ClipboardObject.flip(blueprint, class_2351.field_11051));
            }

            ImGui.endPopup();
         }

         ImGui.sameLine();
         ImGui.beginGroup();
         String name = blueprint.name();
         boolean blankName = name.isBlank();
         String displayName = !blankName ? name : AxiomI18n.get("axiom.editorui.window.blueprint_browser.unnamed_blueprint");
         String formattedCount = NumberFormat.getNumberInstance().format(blueprint.blockRegion().count());
         String blockCount = AxiomI18n.get("axiom.editorui.window.clipboard.n_blocks", formattedCount);
         ImGui.textUnformatted(displayName + " (" + blockCount + ")");
         if (blueprintConfig.automaticOffset()[0]) {
            if (ImGui.checkbox(AxiomI18n.get("axiom.tool.stamp.automatic_offset"), true)) {
               blueprintConfig.automaticOffset()[0] = false;
               class_2382 min = blueprint.blockRegion().min();
               class_2382 max = blueprint.blockRegion().max();
               if (min != null && max != null) {
                  Arrays.fill(blueprintConfig.offset(), 0);
                  switch (this.stampDirection[0]) {
                     case 0:
                        blueprintConfig.offset()[1] = (min.method_10264() + max.method_10264()) / 2 - min.method_10264();
                        break;
                     case 1:
                        blueprintConfig.offset()[1] = (min.method_10264() + max.method_10264()) / 2 - max.method_10264();
                        break;
                     case 2:
                        blueprintConfig.offset()[2] = (min.method_10260() + max.method_10260()) / 2 - max.method_10260();
                        break;
                     case 3:
                        blueprintConfig.offset()[0] = (min.method_10263() + max.method_10263()) / 2 - min.method_10263();
                        break;
                     case 4:
                        blueprintConfig.offset()[2] = (min.method_10260() + max.method_10260()) / 2 - min.method_10260();
                        break;
                     case 5:
                        blueprintConfig.offset()[0] = (min.method_10263() + max.method_10263()) / 2 - max.method_10263();
                  }
               }
            }
         } else if (ImGuiHelper.inputInt(AxiomI18n.get("axiom.tool.stamp.offset") + "##" + i, blueprintConfig.offset(), true)) {
            if (!blankName) {
               this.savedOffsets.put(name, new class_2338(blueprintConfig.offset()[0], blueprintConfig.offset()[1], blueprintConfig.offset()[2]));
            }

            this.settingsChanged = true;
         }

         ImGui.setNextItemWidth(ImGui.calcItemWidth() - (ImGui.getCursorPosX() - ImGui.getStyle().getWindowPaddingX()) * 2.0F / 3.0F);
         this.settingsChanged = this.settingsChanged
            | ImGui.sliderFloat(AxiomI18n.get("axiom.tool.stamp.chance") + "##" + i, blueprintConfig.chance(), 0.0F, 100.0F, "%.1f%%");
         ImGui.endGroup();
      }

      if (removeIndex >= 0) {
         this.blueprints.remove(removeIndex);
         this.blueprintSettings.remove(removeIndex);
         this.settingsChanged = true;
      }

      if (this.settingsChanged) {
         this.cachedSinglePlacementPreview = null;
      }
   }

   private void addBlueprint(ClipboardObject blueprint) {
      float total = 0.0F;

      for (StampBlueprintConfig config : this.blueprintSettings) {
         total += config.chance()[0];
      }

      float newChance;
      if (total < 100.0F) {
         newChance = 100.0F - total;
      } else {
         float factor = (float)this.blueprintSettings.size() / (this.blueprintSettings.size() + 1);

         for (StampBlueprintConfig config : this.blueprintSettings) {
            config.chance()[0] *= factor;
         }

         newChance = 100.0F / (this.blueprintSettings.size() + 1);
      }

      int[] offset = new int[3];
      boolean[] automaticOffset = new boolean[]{true};
      String name = blueprint.name();
      if (!name.isBlank() && this.savedOffsets.containsKey(name)) {
         class_2338 savedOffset = this.savedOffsets.get(name);
         offset[0] = savedOffset.method_10263();
         offset[1] = savedOffset.method_10264();
         offset[2] = savedOffset.method_10260();
         automaticOffset[0] = false;
      } else {
         class_2382 min = blueprint.blockRegion().min();
         class_2382 max = blueprint.blockRegion().max();
         if (min != null && max != null) {
            switch (this.stampDirection[0]) {
               case 0:
                  offset[1] = (min.method_10264() + max.method_10264()) / 2 - min.method_10264();
                  break;
               case 1:
                  offset[1] = (min.method_10264() + max.method_10264()) / 2 - max.method_10264();
                  break;
               case 2:
                  offset[2] = (min.method_10260() + max.method_10260()) / 2 - max.method_10260();
                  break;
               case 3:
                  offset[0] = (min.method_10263() + max.method_10263()) / 2 - min.method_10263();
                  break;
               case 4:
                  offset[2] = (min.method_10260() + max.method_10260()) / 2 - min.method_10260();
                  break;
               case 5:
                  offset[0] = (min.method_10263() + max.method_10263()) / 2 - max.method_10263();
            }
         }
      }

      this.blueprints.add(blueprint);
      this.blueprintSettings.add(new StampBlueprintConfig(automaticOffset, offset, new float[]{newChance}));
      this.settingsChanged = true;
   }

   @Override
   public String listenForEsc() {
      if (!this.intermediatePlacements.isEmpty() && this.selectedGizmo) {
         return "Deselect Gizmo";
      } else {
         return !this.usingTool && this.intermediatePlacements.isEmpty() ? null : AxiomI18n.get("axiom.widget.cancel");
      }
   }

   @Override
   public boolean initiateAdjustment() {
      return this.radiusAdjustment.initiateAdjustment(this.radius[0], -1);
   }

   @Override
   public class_241 renderAdjustment(float mouseX, float mouseY, class_241 mouseDelta) {
      GenericRadiusAdjustment.Result result = this.radiusAdjustment.renderAdjustment(mouseX, mouseY, mouseDelta);
      this.radius[0] = result.radius();
      return result.mouseDelta();
   }

   @Override
   public String listenForEnter() {
      return this.brushPlacements.isEmpty() && this.intermediatePlacements.isEmpty() ? null : AxiomI18n.get("axiom.widget.confirm");
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.stamp");
   }

   @Override
   public void writeSettings(class_2487 tag) {
      tag.method_10567("BrushShape", (byte)this.brushShape[0]);
      tag.method_10569("BrushRadius", this.radius[0]);
      tag.method_10569("PlaceMode", this.placeMode[0]);
      tag.method_10569("StampDirection", this.stampDirection[0]);
      tag.method_10548("BaseChance", this.baseChance[0]);
      tag.method_10569("MinSpacingPercentage", this.minSpacingPercentage[0]);
      tag.method_10556("RandomYaw", this.randomYaw);
      tag.method_10556("RandomXZFlip", this.randomXZFlip);
      tag.method_10569("MaskMode", this.maskMode[0]);
      class_2499 blueprintsTag = new class_2499();
      ByteArrayOutputStream baos = new ByteArrayOutputStream();

      for (int i = 0; i < this.blueprints.size(); i++) {
         baos.reset();
         ClipboardObject blueprint = this.blueprints.get(i);
         StampBlueprintConfig blueprintConfig = this.blueprintSettings.get(i);

         try {
            class_2487 stampBlueprint = new class_2487();
            class_1011 image;
            BlueprintHeader header;
            if (blueprint instanceof ClipboardObject.FromBlueprint fromBlueprint) {
               image = fromBlueprint.blueprint().thumbnail().getPixels();
               header = fromBlueprint.blueprint().header();
            } else {
               if (blueprint instanceof ClipboardObject.Anonymous anonymous) {
                  image = anonymous.texture == null ? null : anonymous.texture.method_4525();
               } else {
                  image = null;
               }

               header = new BlueprintHeader(
                  blueprint.name(), "", new ArrayList<>(), 0.0F, 0.0F, false, blueprint.blockRegion().count(), blueprint.containsAir()
               );
            }

            boolean closeNativeImage = false;
            if (image == null) {
               image = new class_1011(96, 96, true);
               closeNativeImage = true;
            }

            BlueprintIo.write(baos, header, image, blueprint.blockRegion(), new Long2ObjectOpenHashMap(), List.of());
            stampBlueprint.method_10570("Blueprint", baos.toByteArray());
            stampBlueprint.method_10556("AutomaticOffset", blueprintConfig.automaticOffset()[0]);
            stampBlueprint.method_10569("OffsetX", blueprintConfig.offset()[0]);
            stampBlueprint.method_10569("OffsetY", blueprintConfig.offset()[1]);
            stampBlueprint.method_10569("OffsetZ", blueprintConfig.offset()[2]);
            stampBlueprint.method_10548("Chance", blueprintConfig.chance()[0]);
            blueprintsTag.add(stampBlueprint);
            if (closeNativeImage) {
               image.close();
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      tag.method_10566("Blueprints", blueprintsTag);
   }

   public void clearBlueprints() {
      this.blueprints.clear();
      this.blueprintSettings.clear();
   }

   @Override
   public void loadSettings(class_2487 tag) {
      this.brushShape[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "BrushShape", 0);
      this.radius[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "BrushRadius", 4);
      this.placeMode[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "PlaceMode", 0);
      this.stampDirection[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "StampDirection", 0);
      this.baseChance[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "BaseChance", 1.0F);
      this.minSpacingPercentage[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "MinSpacingPercentage", 100);
      this.randomYaw = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "RandomYaw", true);
      this.randomXZFlip = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "RandomXZFlip", true);
      this.maskMode[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "MaskMode", 0);
      this.clearBlueprints();
      if (AxiomClient.hasPermission(AxiomPermission.CAN_IMPORT_BLOCKS)) {
         for (class_2520 blueprintTag : NbtHelper.getList(tag, "Blueprints", 10)) {
            class_2487 blueprint = (class_2487)blueprintTag;

            try {
               byte[] blueprintData = VersionUtilsNbt.helperCompoundTagGetByteArray(blueprint, "Blueprint").orElse(null);
               Blueprint fullBlueprint = BlueprintIo.readBlueprint(new ByteArrayInputStream(blueprintData));
               boolean[] automaticOffset = new boolean[]{VersionUtilsNbt.helperCompoundTagGetBooleanOr(blueprint, "AutomaticOffset", false)};
               int[] offset = new int[]{
                  VersionUtilsNbt.helperCompoundTagGetIntOr(blueprint, "OffsetX", 0),
                  VersionUtilsNbt.helperCompoundTagGetIntOr(blueprint, "OffsetY", 0),
                  VersionUtilsNbt.helperCompoundTagGetIntOr(blueprint, "OffsetZ", 0)
               };
               float chance = VersionUtilsNbt.helperCompoundTagGetFloatOr(blueprint, "Chance", 0.0F);
               this.blueprints.add(new ClipboardObject.FromBlueprint(fullBlueprint));
               this.blueprintSettings.add(new StampBlueprintConfig(automaticOffset, offset, new float[]{chance}));
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      }
   }

   @Override
   public char iconChar() {
      return '\ue91b';
   }

   @Override
   public String keybindId() {
      return "stamp";
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_STAMP, AxiomPermission.BUILD_SECTION);
   }

   record AsyncComputationResult(Position2dSet spacingBlacklistSet, List<StampPlacement> newBrushPlacements) {
   }
}
