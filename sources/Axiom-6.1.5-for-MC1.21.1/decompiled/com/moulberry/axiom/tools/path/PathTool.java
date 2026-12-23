package com.moulberry.axiom.tools.path;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.block_maps.HDVoxelMap;
import com.moulberry.axiom.clipboard.Clipboard;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.collections.Position2FloatMap;
import com.moulberry.axiom.collections.Position2ObjectMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.widgets.PresetWidget;
import com.moulberry.axiom.editor.widgets.SelectBlockWidget;
import com.moulberry.axiom.gizmo.ExtrudedGizmo;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.mask.elements.ConstantMaskElement;
import com.moulberry.axiom.noise.WhiteNoise;
import com.moulberry.axiom.rasterization.Rasterization3D;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.modelling.GizmoList;
import com.moulberry.axiom.utils.BezierOperator;
import com.moulberry.axiom.utils.NbtHelper;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.utils.RenderHelper;
import com.moulberry.axiom.world_modification.HistoryBuffer;
import com.moulberry.axiom.world_modification.HistoryEntry;
import com.moulberry.axiom.world_modification.undo.CreatePathAdditionalUndoOperation;
import imgui.moulberry92.ImGui;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.floats.FloatOpenHashSet;
import it.unimi.dsi.fastutil.floats.FloatSet;
import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2404;
import net.minecraft.class_243;
import net.minecraft.class_2482;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2510;
import net.minecraft.class_2520;
import net.minecraft.class_2680;
import net.minecraft.class_2760;
import net.minecraft.class_2771;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public class PathTool implements Tool {
   private final ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
   private GizmoList gizmoList = new GizmoList();
   private final SelectBlockWidget selectBlockWidget = new SelectBlockWidget(false);
   private boolean cutout = false;
   private boolean recalculate = false;
   private class_2680 lastActiveBlock = null;
   private boolean maskWindowOpen = false;
   private ExtrudedGizmo extrudedGizmo = null;
   private final int[] curveType = new int[]{1};
   private boolean looped = false;
   private boolean useStairsAndSlabs = false;
   private final int[] shape = new int[]{0};
   private final int[] radius = new int[]{0};
   private final int[] endRadius = new int[]{0};
   private final int[] depth = new int[]{0};
   private final List<PointConfig> pointConfigs = new ArrayList<>();
   private boolean inverted = false;
   private final int[] slack = new int[]{20};
   private boolean keepExisting = false;
   private boolean extendToGround = false;
   private final PresetWidget presetWidget = new PresetWidget(this, "path");
   private static final int CURVE_TYPE_BRESENHAM = 0;
   private static final int CURVE_TYPE_DDA = 1;
   private static final int CURVE_TYPE_CATENARY = 2;
   private static final int CURVE_TYPE_CATMULLROM = 3;
   private static final int CURVE_TYPE_BEZIER = 4;
   private final AxiomVertexData pointLinesVertices = new AxiomVertexData();
   private int pointLinesLastActivePoint = -1;
   private class_2338 pointLinesLastRaycastPos = null;
   private class_243 pointLinesBasis = class_243.field_1353;

   @Override
   public void reset() {
      this.gizmoList = new GizmoList();
      this.pointConfigs.clear();
      this.chunkedBlockRegion.clear();
      this.recalculate = true;
      if (this.cutout) {
         ChunkRenderOverrider.release("Path Tool");
         this.cutout = false;
      }

      this.pointLinesVertices.clear();
   }

   public void restore(
      List<class_2338> positions,
      List<PointConfig> pointConfigs,
      int curveType,
      boolean looped,
      boolean useStairsAndSlabs,
      int shape,
      int radius,
      int endRadius,
      int depth,
      boolean inverted,
      int slack,
      boolean keepExisting,
      boolean extendToGround
   ) {
      this.reset();

      for (class_2338 position : positions) {
         this.gizmoList.addGizmo(class_243.method_24953(position));
      }

      for (PointConfig pointConfig : pointConfigs) {
         this.pointConfigs.add(new PointConfig(pointConfig));
      }

      this.curveType[0] = curveType;
      this.looped = looped;
      this.useStairsAndSlabs = useStairsAndSlabs;
      this.shape[0] = shape;
      this.radius[0] = radius;
      this.endRadius[0] = endRadius;
      this.depth[0] = depth;
      this.inverted = inverted;
      this.slack[0] = slack;
      this.keepExisting = keepExisting;
      this.extendToGround = extendToGround;
   }

   public void markDirty() {
      this.recalculate = true;
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case EXTRUDE:
            if (this.extrudedGizmo == null) {
               this.extrudedGizmo = this.gizmoList.extrude();
            }

            return UserAction.ActionResult.USED_STOP;
         case ENTER:
            if (this.extrudedGizmo != null) {
               this.finishExtrudeGizmo();
               return UserAction.ActionResult.USED_STOP;
            }

            if (this.gizmoList.isEmpty()) {
               return UserAction.ActionResult.NOT_HANDLED;
            }

            this.pastePath();
            this.gizmoList = new GizmoList();
            this.chunkedBlockRegion.clear();
            this.recalculate = true;
            if (this.cutout) {
               ChunkRenderOverrider.release("Path Tool");
               this.cutout = false;
            }

            return UserAction.ActionResult.USED_STOP;
         case RIGHT_MOUSE:
            if (this.extrudedGizmo != null) {
               this.finishExtrudeGizmo();
               return UserAction.ActionResult.USED_STOP;
            }

            RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
            if (result != null) {
               if (this.gizmoList.size() >= this.getPointLimit()) {
                  return UserAction.ActionResult.USED_STOP;
               }

               this.addPointConfigAtActiveIndex();
               this.recalculate = true;
               this.gizmoList.addGizmo(class_243.method_24953(result.getBlockPos()));
               this.ensurePointConfigsExist();
            }

            return UserAction.ActionResult.USED_STOP;
         case LEFT_MOUSE:
            if (this.extrudedGizmo != null) {
               this.finishExtrudeGizmo();
               return UserAction.ActionResult.USED_STOP;
            }

            if (this.gizmoList.leftClick()) {
               return UserAction.ActionResult.USED_STOP;
            }

            return UserAction.ActionResult.NOT_HANDLED;
         case ESCAPE:
            if (this.extrudedGizmo != null) {
               this.extrudedGizmo.close();
               this.extrudedGizmo = null;
               return UserAction.ActionResult.USED_STOP;
            }

            if (this.gizmoList.hasActiveGizmo()) {
               this.gizmoList.deselectActiveGizmo();
               return UserAction.ActionResult.USED_STOP;
            }
            break;
         case DELETE:
            if (this.extrudedGizmo != null) {
               this.extrudedGizmo.close();
               this.extrudedGizmo = null;
               return UserAction.ActionResult.USED_STOP;
            }

            if (this.gizmoList.isEmpty()) {
               this.reset();
            } else {
               this.gizmoList.delete();
            }

            this.recalculate = true;
            return UserAction.ActionResult.USED_STOP;
         case SCROLL:
            UserAction.ScrollAmount scrollAmount = (UserAction.ScrollAmount)object;
            if (this.gizmoList.handleScroll(scrollAmount.scrollX(), scrollAmount.scrollY())) {
               this.recalculate = true;
               return UserAction.ActionResult.USED_STOP;
            }
            break;
         case REDO:
            int oldSizex = this.gizmoList.size();
            if (this.gizmoList.redo()) {
               if (this.gizmoList.size() > oldSizex && this.gizmoList.hasActiveGizmo()) {
                  this.pointConfigs.add(this.gizmoList.getActiveGizmoIndex(), this.createDefaultPointConfig());
               }

               this.recalculate = true;
               return UserAction.ActionResult.USED_STOP;
            }
            break;
         case UNDO:
            int oldSize = this.gizmoList.size();
            if (this.gizmoList.undo()) {
               if (this.gizmoList.size() > oldSize && this.gizmoList.hasActiveGizmo()) {
                  this.pointConfigs.add(this.gizmoList.getActiveGizmoIndex(), this.createDefaultPointConfig());
               }

               this.recalculate = true;
               return UserAction.ActionResult.USED_STOP;
            }
      }

      return UserAction.ActionResult.NOT_HANDLED;
   }

   private void addPointConfigAtActiveIndex() {
      int index = this.gizmoList.getActiveGizmoIndex();
      if (index >= 0 && index < this.pointConfigs.size() - 1) {
         this.pointConfigs.add(index + 1, this.createDefaultPointConfig());
      } else {
         this.ensurePointConfigsExist();
      }
   }

   private void ensurePointConfigsExist() {
      while (this.pointConfigs.size() < this.gizmoList.size()) {
         this.pointConfigs.add(this.createDefaultPointConfig());
      }
   }

   private PointConfig createDefaultPointConfig() {
      return new PointConfig(false, false, (CustomBlockState)class_2246.field_10340.method_9564(), this.radius[0]);
   }

   private void pastePath() {
      this.recalculate();
      if (!this.chunkedBlockRegion.isEmpty()) {
         class_1937 level = class_310.method_1551().field_1687;
         if (this.extendToGround && level != null) {
            Position2ObjectMap<class_2680> newBlocks = new Position2ObjectMap<>(k -> new class_2680[4096]);
            class_2339 mutableBlockPos = new class_2339();
            class_2680 full;
            if (this.useStairsAndSlabs) {
               class_2680 activeBlock = Tool.getActiveBlock();
               HDVoxelMap.HDVoxelBaseBlocks blocks = HDVoxelMap.getAssociatedBlocks(activeBlock.method_26204());
               if (blocks == null) {
                  full = class_2246.field_10340.method_9564();
               } else {
                  full = blocks.full().method_9564();
               }
            } else {
               full = null;
            }

            this.chunkedBlockRegion.forEachEntry((x, y, z, block) -> {
               for (int yo = 1; yo < 256 && this.chunkedBlockRegion.getBlockStateOrAir(x, y - yo, z).method_26215(); yo++) {
                  if (this.useStairsAndSlabs && yo == 1) {
                     if (block.method_26204() instanceof class_2510 && block.method_11654(class_2510.field_11572) == class_2760.field_12619) {
                        newBlocks.put(x, y, z, full);
                     } else if (block.method_26204() instanceof class_2482 && block.method_11654(class_2482.field_11501) == class_2771.field_12679) {
                        newBlocks.put(x, y, z, full);
                     }

                     block = full;
                  }

                  class_2680 below = level.method_8320(mutableBlockPos.method_10103(x, y - yo, z));
                  if (below.method_26204() == class_2246.field_10243 || !below.method_45474()) {
                     break;
                  }

                  newBlocks.put(x, y - yo, z, block);
               }
            });
            newBlocks.forEachEntry(this.chunkedBlockRegion::addBlock);
         }

         int modifiers = this.keepExisting ? HistoryEntry.MODIFIER_KEEP_EXISTING : 0;
         String countString = NumberFormat.getInstance().format(this.chunkedBlockRegion.count());
         String historyDescription = AxiomI18n.get("axiom.history_description.placed", countString);
         List<class_2338> positions = new ArrayList<>();
         List<PointConfig> pointConfigs = new ArrayList<>();

         for (Gizmo gizmo : this.gizmoList.getGizmos()) {
            positions.add(gizmo.getTargetPosition());
         }

         for (PointConfig pointConfig : this.pointConfigs) {
            pointConfigs.add(new PointConfig(pointConfig));
         }

         CreatePathAdditionalUndoOperation operation = new CreatePathAdditionalUndoOperation(
            positions,
            pointConfigs,
            this.curveType[0],
            this.looped,
            this.useStairsAndSlabs,
            this.shape[0],
            this.radius[0],
            this.endRadius[0],
            this.depth[0],
            this.inverted,
            this.slack[0],
            this.keepExisting,
            this.extendToGround
         );
         RegionHelper.pushBlockRegionChange(this.chunkedBlockRegion, null, historyDescription, modifiers, operation);
      }
   }

   private void finishExtrudeGizmo() {
      if (this.gizmoList.size() < this.getPointLimit()) {
         this.addPointConfigAtActiveIndex();
         this.gizmoList.finishExtrude(this.extrudedGizmo, Tool.getLookDirection());
         this.recalculate = true;
         this.extrudedGizmo.close();
         this.extrudedGizmo = null;
         this.ensurePointConfigsExist();
      }
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      class_243 lookDirection = Tool.getLookDirection();
      Selection.render(rc, true);
      if (lookDirection != null && this.extrudedGizmo != null) {
         this.extrudedGizmo.render(rc, lookDirection);
      }

      this.recalculate = this.recalculate | this.gizmoList.updateGizmos(rc);
      if (!this.gizmoList.hasGrabbedGizmo() && this.extrudedGizmo == null && this.gizmoList.size() < this.getPointLimit()) {
         RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
         Tool.renderRaycastOverlay(rc, result);
      }

      if (Tool.getActiveBlock() != this.lastActiveBlock) {
         this.lastActiveBlock = Tool.getActiveBlock();
         this.recalculate = true;
      }

      boolean maskWindowOpen = EditorWindowType.TOOL_MASKS.isOpen();
      if (this.maskWindowOpen != maskWindowOpen) {
         this.maskWindowOpen = maskWindowOpen;
         this.recalculate = true;
      }

      boolean pointsDirty = this.recalculate;
      if (this.recalculate) {
         this.recalculate();
      }

      class_2338 raycastPos = null;
      if (this.gizmoList.hasActiveGizmo() && !this.gizmoList.hasGrabbedGizmo() && this.extrudedGizmo == null && this.gizmoList.size() < this.getPointLimit()) {
         RayCaster.RaycastResult raycastResult = Tool.raycastBlock();
         if (raycastResult != null) {
            raycastPos = raycastResult.blockPos();
         }
      }

      this.drawPoints(rc, raycastPos, pointsDirty);
      float opacity = (float)Math.sin(rc.nanos() / 1000000.0 / 50.0 / 8.0);
      this.chunkedBlockRegion.render(rc, class_243.field_1353, 0.75F + opacity * 0.25F, 0.3F - opacity * 0.2F);
      this.gizmoList.renderGizmos(rc);
   }

   private void drawPoints(AxiomWorldRenderContext rc, @Nullable class_2338 raycastPos, boolean dirty) {
      int activePoint = this.gizmoList.getActiveGizmoIndex();
      dirty |= !Objects.equals(this.pointLinesLastRaycastPos, raycastPos) || rc.position().method_1025(this.pointLinesBasis) > 65536.0;
      if (raycastPos != null) {
         dirty |= this.pointLinesLastActivePoint != activePoint;
      }

      if (this.pointLinesVertices.isEmpty() || dirty) {
         this.pointLinesLastRaycastPos = raycastPos == null ? null : raycastPos.method_10062();
         this.pointLinesLastActivePoint = activePoint;
         class_243 basis = rc.position();
         this.pointLinesBasis = basis;
         this.pointLinesVertices
            .update(
               class_5596.field_27377,
               class_290.field_29337,
               builder -> {
                  List<Gizmo> gizmos = this.gizmoList.getGizmos();

                  for (int i = 0; i < gizmos.size(); i++) {
                     class_243 from = gizmos.get(i).getInterpPosition();
                     if (raycastPos != null && i == activePoint) {
                        class_243 to = class_243.method_24953(raycastPos);
                        Shapes.line(
                           builder,
                           1.0F,
                           1.0F,
                           1.0F,
                           (float)(from.field_1352 - basis.field_1352),
                           (float)(from.field_1351 - basis.field_1351),
                           (float)(from.field_1350 - basis.field_1350),
                           (float)(to.field_1352 - basis.field_1352),
                           (float)(to.field_1351 - basis.field_1351),
                           (float)(to.field_1350 - basis.field_1350)
                        );
                        from = to;
                     }

                     if (i < gizmos.size() - 1) {
                        class_243 to = gizmos.get(i + 1).getInterpPosition();
                        Shapes.line(
                           builder,
                           1.0F,
                           1.0F,
                           1.0F,
                           (float)(from.field_1352 - basis.field_1352),
                           (float)(from.field_1351 - basis.field_1351),
                           (float)(from.field_1350 - basis.field_1350),
                           (float)(to.field_1352 - basis.field_1352),
                           (float)(to.field_1351 - basis.field_1351),
                           (float)(to.field_1350 - basis.field_1350)
                        );
                     }
                  }
               }
            );
      }

      class_4587 poseStack = rc.poseStack();
      poseStack.method_22903();
      poseStack.method_22904(this.pointLinesBasis.field_1352 - rc.x(), this.pointLinesBasis.field_1351 - rc.y(), this.pointLinesBasis.field_1350 - rc.z());
      RenderHelper.pushModelViewMatrix(poseStack.method_23760().method_23761());
      AxiomRenderer.setShaderColour(1.0F, 0.1F, 0.1F, 1.0F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.pointLinesVertices.upload());
      AxiomRenderer.setShaderColour(1.0F, 0.1F, 0.1F, 0.35F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, this.pointLinesVertices.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.popModelViewStack();
      poseStack.method_22909();
   }

   private int getPointLimit() {
      return this.curveType[0] == 4 ? 50 : 256;
   }

   private void recalculate() {
      this.ensurePointConfigsExist();
      this.recalculate = false;
      this.chunkedBlockRegion.clear();
      if (!this.gizmoList.isEmpty() && (this.shape[0] != 2 || !Clipboard.INSTANCE.isEmpty() && this.gizmoList.size() != 1)) {
         boolean useStairsAndSlabs = this.useStairsAndSlabs && this.shape[0] != 2;
         int scaleMult = useStairsAndSlabs ? 2 : 1;
         MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
         MaskElement destinationMask;
         if (useStairsAndSlabs) {
            MaskElement raw = MaskManager.getDestMask();
            if (raw instanceof ConstantMaskElement) {
               destinationMask = raw;
            } else {
               destinationMask = context -> {
                  context.setPosition(context.getX() / 2, context.getY() / 2, context.getZ() / 2);
                  return raw.test(context);
               };
            }
         } else {
            destinationMask = MaskManager.getDestMask();
         }

         ChunkedBlockRegion targetRegion = useStairsAndSlabs ? new ChunkedBlockRegion() {
            @Override
            public void addBlockWithoutDirty(int x, int y, int z, class_2680 block) {
               super.addBlockWithoutDirty(x, y, z, block);
               super.addBlockWithoutDirty(x, y, z + 1, block);
               super.addBlockWithoutDirty(x, y + 1, z, block);
               super.addBlockWithoutDirty(x, y + 1, z + 1, block);
               super.addBlockWithoutDirty(x + 1, y, z, block);
               super.addBlockWithoutDirty(x + 1, y, z + 1, block);
               super.addBlockWithoutDirty(x + 1, y + 1, z, block);
               super.addBlockWithoutDirty(x + 1, y + 1, z + 1, block);
            }
         } : this.chunkedBlockRegion;
         if (this.gizmoList.size() == 1) {
            Gizmo gizmo = this.gizmoList.getGizmos().get(0);
            PointConfig pointConfig = this.pointConfigs.get(0);
            class_2338 pos = gizmo.getTargetPosition().method_35830(scaleMult);
            class_2680 blockState;
            if (pointConfig.overrideBlock) {
               blockState = pointConfig.block.getVanillaState();
            } else {
               blockState = Tool.getActiveBlock();
            }

            int radius;
            if (this.curveType[0] == 0) {
               radius = 0;
            } else if (pointConfig.overrideRadius && this.shape[0] != 3) {
               radius = pointConfig.radius[0] * scaleMult;
            } else {
               radius = this.radius[0] * scaleMult;
            }

            if (this.shape[0] != 1) {
               int maxRadiusSq = radius * radius + radius;

               for (int xo = -radius; xo <= radius; xo++) {
                  for (int yo = -radius; yo <= radius; yo++) {
                     for (int zo = -radius; zo <= radius; zo++) {
                        maskContext.setPosition(pos.method_10263() + xo, pos.method_10264() + yo, pos.method_10260() + zo);
                        if (xo * xo + yo * yo + zo * zo <= maxRadiusSq && destinationMask.test(maskContext)) {
                           targetRegion.addBlockWithoutDirty(pos.method_10263() + xo, pos.method_10264() + yo, pos.method_10260() + zo, blockState);
                        }
                     }
                  }
               }
            } else {
               int depth = this.depth[0];

               for (int xo = -radius; xo <= radius; xo++) {
                  for (int yo = -depth; yo <= 0; yo++) {
                     for (int zo = -radius; zo <= radius; zo++) {
                        maskContext.setPosition(pos.method_10263() + xo, pos.method_10264() + yo, pos.method_10260() + zo);
                        if (destinationMask.test(maskContext)) {
                           targetRegion.addBlockWithoutDirty(pos.method_10263() + xo, pos.method_10264() + yo, pos.method_10260() + zo, blockState);
                        }
                     }
                  }
               }
            }

            if (useStairsAndSlabs) {
               if (this.cutout) {
                  ChunkRenderOverrider.release("Path Tool");
                  this.cutout = false;
               }

               HDVoxelMap.downsizePathTool(targetRegion, this.chunkedBlockRegion);
               this.chunkedBlockRegion.dirtyAll();
            } else {
               this.chunkedBlockRegion.dirtyAll();
               if (!blockState.method_26215() && !(blockState.method_26204() instanceof class_2404)) {
                  if (this.cutout) {
                     ChunkRenderOverrider.release("Path Tool");
                     this.cutout = false;
                  }
               } else {
                  if (!this.cutout) {
                     ChunkRenderOverrider.acquire("Path Tool");
                     this.cutout = true;
                  }

                  PositionSet positionSet = new PositionSet();
                  this.chunkedBlockRegion.forEachEntry((xx, yx, zx, b) -> positionSet.add(xx, yx, zx));
                  ChunkRenderOverrider.cutoutBoolean(positionSet, class_2338.field_10980);
               }
            }
         } else {
            boolean loop = this.gizmoList.size() >= 3 && this.looped;
            boolean forceDDA = this.gizmoList.size() < 3 && (this.curveType[0] == 3 || this.curveType[0] == 4);
            if (this.curveType[0] == 0) {
               class_2338 last = loop ? this.gizmoList.getGizmos().get(this.gizmoList.size() - 1).getTargetPosition().method_35830(scaleMult) : null;
               class_2680 blockState = Tool.getActiveBlock();

               for (Gizmo gizmo : this.gizmoList.getGizmos()) {
                  class_2338 pos = gizmo.getTargetPosition().method_35830(scaleMult);
                  if (last != null) {
                     Rasterization3D.bresenham(last, pos, (xx, yx, zx) -> {
                        maskContext.setPosition(xx, yx, zx);
                        if (destinationMask.test(maskContext)) {
                           targetRegion.addBlockWithoutDirty(xx, yx, zx, blockState);
                        }
                     });
                  }

                  last = pos;
               }

               if (useStairsAndSlabs) {
                  if (this.cutout) {
                     ChunkRenderOverrider.release("Path Tool");
                     this.cutout = false;
                  }

                  HDVoxelMap.downsizePathTool(targetRegion, this.chunkedBlockRegion);
                  this.chunkedBlockRegion.dirtyAll();
               } else {
                  this.chunkedBlockRegion.dirtyAll();
                  if (!blockState.method_26215() && !(blockState.method_26204() instanceof class_2404)) {
                     if (this.cutout) {
                        ChunkRenderOverrider.release("Path Tool");
                        this.cutout = false;
                     }
                  } else {
                     if (!this.cutout) {
                        ChunkRenderOverrider.acquire("Path Tool");
                        this.cutout = true;
                     }

                     PositionSet positionSet = new PositionSet();
                     this.chunkedBlockRegion.forEachEntry((xx, yx, zx, b) -> positionSet.add(xx, yx, zx));
                     ChunkRenderOverrider.cutoutBoolean(positionSet, class_2338.field_10980);
                  }
               }
            } else {
               Set<class_2680> blockSet = new HashSet<>();
               List<class_2680> blocks = new ArrayList<>();
               FloatSet radiusSet = new FloatOpenHashSet();
               FloatList radii = new FloatArrayList();
               List<class_2338> positions = new ArrayList<>();
               List<FloatUnaryOperator> easings = new ArrayList<>();
               FloatList angles = new FloatArrayList();
               FloatList lineAngles = new FloatArrayList();
               FloatList rollRotations = new FloatArrayList();

               for (int i = 0; i < this.gizmoList.size(); i++) {
                  Gizmo gizmo = this.gizmoList.getGizmos().get(i);
                  PointConfig pointConfig = this.pointConfigs.get(i);
                  class_2338 targetPos = gizmo.getTargetPosition().method_35830(scaleMult);
                  positions.add(targetPos);
                  if (pointConfig.overrideBlock) {
                     blockSet.add(pointConfig.block.getVanillaState());
                     blocks.add(pointConfig.block.getVanillaState());
                  } else {
                     blockSet.add(Tool.getActiveBlock());
                     blocks.add(Tool.getActiveBlock());
                  }

                  if (pointConfig.overrideRadius) {
                     radiusSet.add(pointConfig.radius[0] * scaleMult);
                     radii.add(pointConfig.radius[0] * scaleMult);
                  } else {
                     radiusSet.add(this.radius[0] * scaleMult);
                     radii.add(this.radius[0] * scaleMult);
                  }
                  FloatUnaryOperator easing = switch (pointConfig.easing[0]) {
                     case 1 -> {
                        switch (pointConfig.easingType[0]) {
                           case 1:
                              yield Easings.EASE_OUT_SLIGHT;
                           case 2:
                              yield Easings.EASE_IN_OUT_SLIGHT;
                           default:
                              yield Easings.EASE_IN_SLIGHT;
                        }
                     }
                     case 2 -> {
                        switch (pointConfig.easingType[0]) {
                           case 1:
                              yield Easings.EASE_OUT_QUAD;
                           case 2:
                              yield Easings.EASE_IN_OUT_QUAD;
                           default:
                              yield Easings.EASE_IN_QUAD;
                        }
                     }
                     case 3 -> {
                        switch (pointConfig.easingType[0]) {
                           case 1:
                              yield Easings.EASE_OUT_CUBIC;
                           case 2:
                              yield Easings.EASE_IN_OUT_CUBIC;
                           default:
                              yield Easings.EASE_IN_CUBIC;
                        }
                     }
                     case 4 -> {
                        switch (pointConfig.easingType[0]) {
                           case 1:
                              yield Easings.EASE_OUT_QUARTIC;
                           case 2:
                              yield Easings.EASE_IN_OUT_QUARTIC;
                           default:
                              yield Easings.EASE_IN_QUARTIC;
                        }
                     }
                     default -> Easings.LINEAR;
                  };
                  easings.add(easing);
                  rollRotations.add(pointConfig.rollRotation[0]);
                  float angleLeft = Float.NaN;
                  float angleRight = Float.NaN;
                  if (i < this.gizmoList.size() - 1 || loop) {
                     int j = i < this.gizmoList.size() - 1 ? i + 1 : 0;
                     class_2338 to = this.gizmoList.getGizmos().get(j).getTargetPosition().method_35830(scaleMult);
                     angleLeft = (float)Math.atan2(to.method_10263() - targetPos.method_10263(), to.method_10260() - targetPos.method_10260());
                     lineAngles.add(angleLeft);
                  }

                  if (i > 0 || loop) {
                     int j = i > 0 ? i - 1 : this.gizmoList.size() - 1;
                     class_2338 from = this.gizmoList.getGizmos().get(j).getTargetPosition().method_35830(scaleMult);
                     angleRight = (float)Math.atan2(targetPos.method_10263() - from.method_10263(), targetPos.method_10260() - from.method_10260());
                  }

                  if (Float.isNaN(angleLeft) && Float.isNaN(angleRight)) {
                     angles.add(0.0F);
                  } else if (Float.isNaN(angleLeft)) {
                     angles.add(angleRight);
                  } else if (Float.isNaN(angleRight)) {
                     angles.add(angleLeft);
                  } else {
                     float delta = angleLeft - angleRight;
                     delta = (float)(delta % (Math.PI * 2));
                     if (delta < -Math.PI) {
                        delta = (float)(delta + (Math.PI * 2));
                     }

                     if (delta > Math.PI) {
                        delta = (float)(delta - (Math.PI * 2));
                     }

                     angles.add(angleRight + delta / 2.0F);
                  }
               }

               if (useStairsAndSlabs) {
                  blockSet.clear();
                  blocks.clear();
                  blockSet.add(class_2246.field_10340.method_9564());
                  blocks.add(class_2246.field_10340.method_9564());
               }

               if (loop) {
                  positions.add(positions.get(0));
                  blocks.add(blocks.get(0));
                  radii.add(radii.getFloat(0));
                  easings.add(easings.get(0));
                  angles.add(angles.getFloat(0));
               }

               boolean constantBlockType = blockSet.size() == 1;
               boolean constantRadius = radiusSet.size() == 1;
               boolean zeroRadius = constantRadius && radii.getFloat(0) <= 0.0F;
               FloatUnaryOperator[] easingsArray = easings.toArray(new FloatUnaryOperator[0]);
               float[] anglesArray = angles.toFloatArray();
               float[] lineAnglesArray = lineAngles.toFloatArray();
               float[] rollRotationsArray = rollRotations.toFloatArray();
               PathRasterizer pathRasterizer;
               if (this.shape[0] == 2) {
                  pathRasterizer = new PathRasterizer.Custom(
                     easingsArray,
                     anglesArray,
                     lineAnglesArray,
                     new double[]{0.0},
                     new Position2FloatMap(Float.MAX_VALUE),
                     Clipboard.INSTANCE.getClipboard().blockRegion()
                  );
               } else if (this.shape[0] == 3) {
                  pathRasterizer = new PathRasterizer.Spike(
                     easingsArray,
                     this.radius[0] * scaleMult,
                     this.endRadius[0] * scaleMult,
                     blocks.toArray(new class_2680[0]),
                     new WhiteNoise(1705875030),
                     new Position2FloatMap(Float.MAX_VALUE)
                  );
               } else if (zeroRadius) {
                  if (constantBlockType) {
                     pathRasterizer = new PathRasterizer.ZeroRadiusConstantBlock(blocks.get(0));
                  } else {
                     pathRasterizer = new PathRasterizer.ZeroRadiusDynamicBlock(easingsArray, blocks.toArray(new class_2680[0]), new WhiteNoise(1705875030));
                  }
               } else if (constantRadius) {
                  if (constantBlockType) {
                     if (this.shape[0] != 1) {
                        pathRasterizer = new PathRasterizer.ConstantRadiusConstantBlock(radii.getFloat(0), blocks.get(0));
                     } else {
                        pathRasterizer = new PathRasterizer.FlatConstantRadiusConstantBlock(
                           easingsArray, anglesArray, lineAnglesArray, rollRotationsArray, radii.getFloat(0), this.depth[0] * scaleMult, blocks.get(0)
                        );
                     }
                  } else if (this.shape[0] != 1) {
                     pathRasterizer = new PathRasterizer.ConstantRadiusDynamicBlock(
                        easingsArray, radii.getFloat(0), blocks.toArray(new class_2680[0]), new WhiteNoise(1705875030), new Position2FloatMap(Float.MAX_VALUE)
                     );
                  } else {
                     pathRasterizer = new PathRasterizer.FlatConstantRadiusDynamicBlock(
                        easingsArray,
                        anglesArray,
                        lineAnglesArray,
                        rollRotationsArray,
                        radii.getFloat(0),
                        this.depth[0] * scaleMult,
                        blocks.toArray(new class_2680[0]),
                        new WhiteNoise(1705875030),
                        new Position2FloatMap(Float.MAX_VALUE)
                     );
                  }
               } else if (constantBlockType) {
                  if (this.shape[0] != 1) {
                     pathRasterizer = new PathRasterizer.DynamicRadiusConstantBlock(easingsArray, radii.toFloatArray(), blocks.get(0));
                  } else {
                     pathRasterizer = new PathRasterizer.FlatDynamicRadiusConstantBlock(
                        easingsArray, anglesArray, lineAnglesArray, rollRotationsArray, radii.toFloatArray(), this.depth[0] * scaleMult, blocks.get(0)
                     );
                  }
               } else if (this.shape[0] != 1) {
                  pathRasterizer = new PathRasterizer.DynamicRadiusDynamicBlock(
                     easingsArray, radii.toFloatArray(), blocks.toArray(new class_2680[0]), new WhiteNoise(1705875030), new Position2FloatMap(Float.MAX_VALUE)
                  );
               } else {
                  pathRasterizer = new PathRasterizer.FlatDynamicRadiusDynamicBlock(
                     easingsArray,
                     anglesArray,
                     lineAnglesArray,
                     rollRotationsArray,
                     radii.toFloatArray(),
                     this.depth[0] * scaleMult,
                     blocks.toArray(new class_2680[0]),
                     new WhiteNoise(1705875030),
                     new Position2FloatMap(Float.MAX_VALUE)
                  );
               }

               if (this.curveType[0] != 1 && !forceDDA) {
                  if (this.curveType[0] == 2) {
                     for (int i = 0; i < positions.size() - 1; i++) {
                        class_2338 fromBlock = positions.get(i);
                        class_2338 toBlock = positions.get(i + 1);
                        int fromX = fromBlock.method_10263();
                        int fromY = fromBlock.method_10264();
                        int fromZ = fromBlock.method_10260();
                        int toX = toBlock.method_10263();
                        int toY = toBlock.method_10264();
                        int toZ = toBlock.method_10260();
                        if (fromX == toX && fromZ == toZ) {
                           Vector3d from = new Vector3d(fromBlock.method_10263() + 0.5, fromBlock.method_10264() + 0.5, fromBlock.method_10260() + 0.5);
                           Vector3d to = new Vector3d(toBlock.method_10263() + 0.5, toBlock.method_10264() + 0.5, toBlock.method_10260() + 0.5);
                           pathRasterizer.rasterize(targetRegion, destinationMask, maskContext, from, to, i, 0.0F, 1.0F);
                        } else {
                           double dx = toX - fromX;
                           double dy = toY - fromY;
                           double dz = toZ - fromZ;
                           double dh = Math.sqrt(dx * dx + dz * dz);
                           double distanceSq = dx * dx + dy * dy + dz * dz;
                           double l = Math.sqrt(distanceSq) * (1.0 + this.slack[0] / 100.0);
                           double r = Math.sqrt(l * l - dy * dy) / dh;
                           if (r <= 1.0) {
                              Vector3d from = new Vector3d(fromBlock.method_10263() + 0.5, fromBlock.method_10264() + 0.5, fromBlock.method_10260() + 0.5);
                              Vector3d to = new Vector3d(toBlock.method_10263() + 0.5, toBlock.method_10264() + 0.5, toBlock.method_10260() + 0.5);
                              pathRasterizer.rasterize(targetRegion, destinationMask, maskContext, from, to, i, 0.0F, 1.0F);
                           } else {
                              double bigA = findBigA(r);
                              double a = dh / (2.0 * bigA);
                              double b = dh / 2.0 - a * atanh(dy / l);
                              double c = (toY + fromY) / 2.0 - l / (2.0 * Math.tanh(bigA));
                              int iterations = Math.max((int)Math.ceil(l / 2.0), 4) - 1;
                              Vector3d last = null;
                              double lastAmount = 0.0;

                              for (int j = 0; j <= iterations; j++) {
                                 double amount = (double)j / iterations;
                                 float y = (float)(a * Math.cosh((dh * amount - b) / a) + c);
                                 if (this.inverted) {
                                    amount = 1.0 - amount;
                                    y = fromY + toY - y;
                                 }

                                 float x = (float)(toX * amount + fromX * (1.0 - amount));
                                 float z = (float)(toZ * amount + fromZ * (1.0 - amount));
                                 Vector3d pos = new Vector3d(x + 0.5, y + 0.5, z + 0.5);
                                 if (last != null) {
                                    pathRasterizer.rasterize(
                                       targetRegion, destinationMask, maskContext, last, pos, i, (float)lastAmount, (float)(amount - lastAmount)
                                    );
                                 }

                                 last = pos;
                                 lastAmount = amount;
                              }
                           }
                        }
                     }
                  } else if (this.curveType[0] == 3) {
                     if (loop) {
                        positions.remove(positions.size() - 1);
                     }

                     List<Vector3f> positionsF = new ArrayList<>();

                     for (Gizmo gizmo : this.gizmoList.getGizmos()) {
                        class_2338 pos = gizmo.getTargetPosition();
                        positionsF.add(new Vector3f(pos.method_10263() + 0.5F, pos.method_10264() + 0.5F, pos.method_10260() + 0.5F).mul(scaleMult));
                     }

                     int size = positionsF.size();
                     int maxI = loop ? size : size - 1;

                     for (int i = 0; i < maxI; i++) {
                        int i0 = i - 1;
                        int i1 = i + 1;
                        int i2 = i + 2;
                        if (loop) {
                           i0 %= size;
                           i1 %= size;
                           i2 %= size;
                           if (i0 < 0) {
                              i0 += size;
                           }
                        } else {
                           if (i0 < 0) {
                              i0 = 0;
                           }

                           if (i1 >= size) {
                              i1 = size - 1;
                           }

                           if (i2 >= size) {
                              i2 = size - 1;
                           }
                        }

                        if (i != i1) {
                           float distance = positionsF.get(i).distance((Vector3fc)positionsF.get(i1));
                           int numPoints = Math.max(4, (int)Math.ceil(distance / 2.0F));
                           List<Vector4f> spline = CatmullRomSpline.createCatmullRomSplineWithPartial(
                              positionsF.get(i0), positionsF.get(i), positionsF.get(i1), positionsF.get(i2), numPoints, 0.0F
                           );

                           for (int k = 0; k < spline.size() - 1; k++) {
                              Vector4f item1 = spline.get(k);
                              Vector4f item2 = spline.get(k + 1);
                              Vector3d pos1 = new Vector3d(item1.x, item1.y, item1.z);
                              Vector3d pos2 = new Vector3d(item2.x, item2.y, item2.z);
                              pathRasterizer.rasterize(targetRegion, destinationMask, maskContext, pos1, pos2, i, item1.w, item2.w - item1.w);
                           }
                        }
                     }
                  } else if (this.curveType[0] == 4) {
                     float totalLength = 0.0F;
                     int count = loop ? this.gizmoList.size() + 1 : this.gizmoList.size();
                     BezierOperator[] factors = new BezierOperator[count];
                     class_2338 lastBlockPos = null;

                     for (int i = 0; i < this.gizmoList.size(); i++) {
                        class_2338 pos = this.gizmoList.getGizmos().get(i).getTargetPosition().method_35830(scaleMult);
                        if (lastBlockPos != null) {
                           totalLength = (float)(totalLength + Math.sqrt(pos.method_10262(lastBlockPos)));
                        }

                        factors[i] = new BezierOperator(i, count);
                        lastBlockPos = pos;
                     }

                     if (loop) {
                        factors[count - 1] = new BezierOperator(count - 1, count);
                     }

                     int iterations = Math.max((int)Math.ceil(totalLength / 2.0F), 4) - 1;
                     Vector3d last = null;
                     double lastAmount = 0.0;

                     for (int i = 0; i <= iterations; i++) {
                        double amount = (double)i / iterations;
                        double x = 0.0;
                        double y = 0.0;
                        double z = 0.0;

                        for (int j = 0; j < positions.size(); j++) {
                           class_2338 position = positions.get(j);
                           double factor = factors[j].applyAsDouble(amount);
                           x += factor * position.method_10263();
                           y += factor * position.method_10264();
                           z += factor * position.method_10260();
                        }

                        Vector3d pos = new Vector3d(x + 0.5, y + 0.5, z + 0.5);
                        if (last != null) {
                           double lastFull = lastAmount * (count - 1);
                           double lastPartial = lastFull % 1.0;
                           int lastIndex = (int)Math.floor(lastFull);
                           if (lastPartial == 0.0 && lastIndex > 0) {
                              lastPartial = 1.0;
                              lastIndex--;
                           }

                           double currFull = amount * (count - 1);
                           double currPartial = currFull % 1.0;
                           int currIndex = (int)Math.floor(currFull);
                           if (currPartial == 0.0 && currIndex > 0) {
                              currPartial = 1.0;
                              currIndex--;
                           }

                           if (lastIndex != currIndex) {
                              double to = 1.0 - lastPartial;
                              float mid = (float)(to / (to + currPartial));
                              double midX = last.x * (1.0F - mid) + pos.x * mid;
                              double midY = last.y * (1.0F - mid) + pos.y * mid;
                              double midZ = last.z * (1.0F - mid) + pos.z * mid;
                              Vector3d midVec = new Vector3d(midX, midY, midZ);
                              pathRasterizer.rasterize(targetRegion, destinationMask, maskContext, last, midVec, lastIndex, (float)lastPartial, (float)to);
                              pathRasterizer.rasterize(targetRegion, destinationMask, maskContext, midVec, pos, currIndex, 0.0F, (float)currPartial);
                           } else {
                              pathRasterizer.rasterize(
                                 targetRegion, destinationMask, maskContext, last, pos, currIndex, (float)lastPartial, (float)(currPartial - lastPartial)
                              );
                           }
                        }

                        last = pos;
                        lastAmount = amount;
                     }
                  }
               } else {
                  for (int i = 0; i < positions.size() - 1; i++) {
                     class_2338 fromBlock = positions.get(i);
                     class_2338 toBlock = positions.get(i + 1);
                     Vector3d from = new Vector3d(fromBlock.method_10263() + 0.5, fromBlock.method_10264() + 0.5, fromBlock.method_10260() + 0.5);
                     Vector3d to = new Vector3d(toBlock.method_10263() + 0.5, toBlock.method_10264() + 0.5, toBlock.method_10260() + 0.5);
                     pathRasterizer.rasterize(targetRegion, destinationMask, maskContext, from, to, i, 0.0F, 1.0F);
                  }
               }

               pathRasterizer.finish(targetRegion, destinationMask, maskContext);
               if (useStairsAndSlabs) {
                  if (this.cutout) {
                     ChunkRenderOverrider.release("Path Tool");
                     this.cutout = false;
                  }

                  HDVoxelMap.downsizePathTool(targetRegion, this.chunkedBlockRegion);
                  this.chunkedBlockRegion.dirtyAll();
               } else {
                  this.chunkedBlockRegion.dirtyAll();
                  boolean hasInvisible = false;
                  boolean hasVisible = false;

                  for (class_2680 blockState : blockSet) {
                     if (!blockState.method_26215() && !(blockState.method_26204() instanceof class_2404)) {
                        hasVisible = true;
                     } else {
                        hasInvisible = true;
                     }
                  }

                  if (hasInvisible) {
                     if (!this.cutout) {
                        ChunkRenderOverrider.acquire("Path Tool");
                        this.cutout = true;
                     }

                     PositionSet positionSet = new PositionSet();
                     if (hasVisible) {
                        this.chunkedBlockRegion.forEachEntry((xx, yx, zx, b) -> {
                           if (b.method_26215() || b.method_26204() instanceof class_2404) {
                              positionSet.add(xx, yx, zx);
                           }
                        });
                     } else {
                        this.chunkedBlockRegion.forEachEntry((xx, yx, zx, b) -> positionSet.add(xx, yx, zx));
                     }

                     ChunkRenderOverrider.cutoutBoolean(positionSet, class_2338.field_10980);
                  } else if (this.cutout) {
                     ChunkRenderOverrider.release("Path Tool");
                     this.cutout = false;
                  }
               }
            }
         }
      } else {
         if (this.cutout) {
            ChunkRenderOverrider.release("Path Tool");
            this.cutout = false;
         }
      }
   }

   private static double atanh(double v) {
      return 0.5 * Math.log((1.0 + v) / (1.0 - v));
   }

   private static double findBigA(double r) {
      double bigA;
      if (r < 3.0) {
         bigA = Math.sqrt(6.0 * (r - 1.0));
      } else {
         bigA = Math.log(2.0 * r) + Math.log(Math.log(2.0 * r));
      }

      for (int i = 0; i < 5; i++) {
         bigA -= (Math.sinh(bigA) - r * bigA) / (Math.cosh(bigA) - r);
      }

      return bigA;
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.path.curve_category"));
      boolean changed = ImGuiHelper.combo(
         AxiomI18n.get("axiom.tool.path.curve_type"),
         this.curveType,
         new String[]{
            AxiomI18n.get("axiom.tool.path.curve_bresenham"),
            AxiomI18n.get("axiom.tool.path.curve_dda"),
            AxiomI18n.get("axiom.tool.path.curve_catenary"),
            AxiomI18n.get("axiom.tool.path.curve_catmull_rom"),
            AxiomI18n.get("axiom.tool.path.curve_bezier")
         }
      );
      if (ImGui.checkbox(AxiomI18n.get("axiom.tool.path.looped"), this.looped)) {
         this.looped = !this.looped;
         changed = true;
      }

      class_2680 activeBlock = Tool.getActiveBlock();
      if (HDVoxelMap.getAssociatedBlocks(activeBlock.method_26204()) != null && this.shape[0] != 2) {
         if (ImGui.checkbox(AxiomI18n.get("axiom.tool.path.use_stairs_and_slabs"), this.useStairsAndSlabs)) {
            this.useStairsAndSlabs = !this.useStairsAndSlabs;
            changed = true;
         }
      } else if (this.useStairsAndSlabs) {
         this.useStairsAndSlabs = false;
         changed = true;
      }

      if (this.curveType[0] == 2) {
         if (ImGui.checkbox(AxiomI18n.get("axiom.tool.path.inverted"), this.inverted)) {
            this.inverted = !this.inverted;
            changed = true;
         }

         changed |= ImGui.sliderInt(AxiomI18n.get("axiom.tool.path.slack"), this.slack, 0, 200, "%d%%");
      }

      if (this.curveType[0] != 0) {
         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.generic.brush_shape"));
         changed |= ImGuiHelper.combo(
            AxiomI18n.get("axiom.tool.generic.brush_shape"),
            this.shape,
            new String[]{AxiomI18n.get("axiom.tool.shape.sphere"), AxiomI18n.get("axiom.tool.path.flat"), "Custom (Clipboard)", "Spike"}
         );
         switch (this.shape[0]) {
            case 0:
               changed |= ImGui.sliderInt(AxiomI18n.get("axiom.tool.path.radius"), this.radius, 0, 32);
               break;
            case 1:
               changed |= ImGui.sliderInt(AxiomI18n.get("axiom.tool.path.depth"), this.depth, 0, 32);
               changed |= ImGui.sliderInt(AxiomI18n.get("axiom.tool.path.radius"), this.radius, 0, 32);
            case 2:
            default:
               break;
            case 3:
               changed |= ImGui.sliderInt("Start Radius", this.radius, 0, 32);
               changed |= ImGui.sliderInt("End Radius", this.endRadius, 0, 32);
         }
      }

      int activePoint = this.gizmoList.getActiveGizmoIndex();
      if (activePoint >= 0 && activePoint < this.pointConfigs.size() && activePoint < this.gizmoList.size()) {
         PointConfig pointConfig = this.pointConfigs.get(activePoint);
         Gizmo gizmo = this.gizmoList.getGizmos().get(activePoint);
         class_2338 pos = gizmo.getTargetPosition();
         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.ruler.point_i", activePoint + 1));
         int[] positionInput = new int[]{pos.method_10263(), pos.method_10264(), pos.method_10260()};
         if (ImGuiHelper.inputInt(AxiomI18n.get("axiom.tool.box_select.position"), positionInput)) {
            gizmo.moveTo(new class_2338(positionInput[0], positionInput[1], positionInput[2]));
            changed = true;
         }

         if (this.curveType[0] != 0) {
            if (activePoint < this.gizmoList.size() - 1 || this.gizmoList.size() >= 3 && this.looped) {
               changed |= ImGuiHelper.combo(
                  AxiomI18n.get("axiom.tool.path.easing"),
                  pointConfig.easing,
                  new String[]{
                     AxiomI18n.get("axiom.tool.path.easing_linear"),
                     AxiomI18n.get("axiom.tool.path.easing_slight"),
                     AxiomI18n.get("axiom.tool.path.easing_quadratic"),
                     AxiomI18n.get("axiom.tool.path.easing_cubic"),
                     AxiomI18n.get("axiom.tool.path.easing_quartic")
                  }
               );
               if (pointConfig.easing[0] != 0) {
                  changed |= ImGuiHelper.combo(
                     AxiomI18n.get("axiom.tool.path.easing_type"),
                     pointConfig.easingType,
                     new String[]{
                        AxiomI18n.get("axiom.tool.path.easing_type_easein"),
                        AxiomI18n.get("axiom.tool.path.easing_type_easeout"),
                        AxiomI18n.get("axiom.tool.path.easing_type_easeinout")
                     }
                  );
               }
            }

            if (this.shape[0] != 2) {
               if (ImGui.checkbox(AxiomI18n.get("axiom.tool.path.override_block"), pointConfig.overrideBlock)) {
                  pointConfig.overrideBlock = !pointConfig.overrideBlock;
                  changed = true;
               }

               if (this.shape[0] != 3) {
                  ImGui.sameLine();
                  if (ImGui.checkbox(AxiomI18n.get("axiom.tool.path.override_radius"), pointConfig.overrideRadius)) {
                     pointConfig.overrideRadius = !pointConfig.overrideRadius;
                     changed = true;
                  }
               }

               if (pointConfig.overrideBlock) {
                  CustomBlockState newBlock = ImGuiHelper.blockStateWidget(this.selectBlockWidget, pointConfig.block, null, 0);
                  if (newBlock != pointConfig.block) {
                     pointConfig.block = newBlock;
                     changed = true;
                  }
               }

               if (pointConfig.overrideRadius) {
                  changed |= ImGui.sliderInt(AxiomI18n.get("axiom.tool.path.radius") + "##PointRadius", pointConfig.radius, 0, 32);
               }
            }

            if (this.shape[0] == 1) {
               changed |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.path.roll_rotation") + "##PointRoll", pointConfig.rollRotation, -180.0F, 180.0F);
            }
         }

         if (ImGui.button(AxiomI18n.get("axiom.tool.path.remove"))) {
            this.gizmoList.delete();
            changed = true;
         }
      }

      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.shape.paste_options"));
      if (ImGui.checkbox(AxiomI18n.get("axiom.editorui.window.clipboard.placement_options.keep_existing"), this.keepExisting)) {
         this.keepExisting = !this.keepExisting;
         changed = true;
      }

      ImGui.sameLine();
      if (ImGui.checkbox(AxiomI18n.get("axiom.tool.path.extend_to_ground"), this.extendToGround)) {
         this.extendToGround = !this.extendToGround;
         changed = true;
      }

      if (ImGui.button("Paste Copy")) {
         this.pastePath();
      }

      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.widget.presets"));
      this.presetWidget.displayImgui(changed);
      if (this.gizmoList.hasActiveGizmo()) {
         ImGui.separator();
         ImGui.textUnformatted(AxiomI18n.get("axiom.tool.shape.extrude_tip", Keybinds.EXTRUDE_POINT.longKeyIdentifier()));
      }

      this.recalculate |= changed;
   }

   @Override
   public String listenForEsc() {
      return this.gizmoList.hasActiveGizmo() ? AxiomI18n.get("axiom.tool.path.deselect_point_n", this.gizmoList.getActiveGizmoIndex() + 1) : null;
   }

   @Override
   public String listenForEnter() {
      return !this.chunkedBlockRegion.isEmpty() ? AxiomI18n.get("axiom.widget.confirm") : null;
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.path");
   }

   @Override
   public void writeSettings(class_2487 tag) {
      tag.method_10569("CurveType", this.curveType[0]);
      tag.method_10556("Looped", this.looped);
      tag.method_10569("Radius", this.radius[0]);
      tag.method_10569("EndRadius", this.endRadius[0]);
      tag.method_10556("CatenaryInverted", this.inverted);
      tag.method_10569("CatenarySlack", this.slack[0]);
      tag.method_10556("KeepExisting", this.keepExisting);
      tag.method_10556("ExtendToGround", this.extendToGround);
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         class_2338 pos = player.method_24515();
         tag.method_10569("PlayerPosX", pos.method_10263());
         tag.method_10569("PlayerPosY", pos.method_10264());
         tag.method_10569("PlayerPosZ", pos.method_10260());
      }

      class_2499 pathPointsTag = new class_2499();

      for (int i = 0; i < this.gizmoList.size(); i++) {
         class_2338 position = this.gizmoList.getGizmos().get(i).getTargetPosition();
         PointConfig pointConfig = this.pointConfigs.get(i);
         class_2487 pathPoint = new class_2487();
         pathPoint.method_10569("X", position.method_10263());
         pathPoint.method_10569("Y", position.method_10264());
         pathPoint.method_10569("Z", position.method_10260());
         pathPoint.method_10556("OverrideBlock", pointConfig.overrideBlock);
         pathPoint.method_10556("OverrideRadius", pointConfig.overrideRadius);
         if (pointConfig.overrideBlock) {
            pathPoint.method_10582("Block", ServerCustomBlocks.serialize(pointConfig.block));
         }

         if (pointConfig.overrideRadius) {
            pathPoint.method_10569("Radius", pointConfig.radius[0]);
         }

         pathPoint.method_10569("Easing", pointConfig.easing[0]);
         pathPoint.method_10569("EasingType", pointConfig.easingType[0]);
         pathPoint.method_10548("RollRotation", pointConfig.rollRotation[0]);
         pathPointsTag.add(pathPoint);
      }

      tag.method_10566("PathPoints", pathPointsTag);
   }

   @Override
   public void loadSettings(class_2487 tag) {
      this.curveType[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "CurveType", 1);
      this.looped = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "Looped", false);
      this.radius[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Radius", 0);
      this.endRadius[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "EndRadius", 0);
      this.inverted = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "CatenaryInverted", false);
      this.slack[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "CatenarySlack", 20);
      this.keepExisting = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "KeepExisting", false);
      this.extendToGround = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "ExtendToGround", false);
      class_2338 offset = class_2338.field_10980;
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         if (tag.method_10545("PlayerPosX")) {
            offset = new class_2338(
               player.method_31477() - VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "PlayerPosX", 0), offset.method_10264(), offset.method_10260()
            );
         }

         if (tag.method_10545("PlayerPosY")) {
            offset = new class_2338(
               offset.method_10263(), player.method_31478() - VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "PlayerPosY", 0), offset.method_10260()
            );
         }

         if (tag.method_10545("PlayerPosZ")) {
            offset = new class_2338(
               offset.method_10263(), offset.method_10264(), player.method_31479() - VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "PlayerPosZ", 0)
            );
         }
      }

      this.gizmoList = new GizmoList();
      this.pointConfigs.clear();

      for (class_2520 pathPointTag : NbtHelper.getList(tag, "PathPoints", 10)) {
         class_2487 pathPoint = (class_2487)pathPointTag;
         int x = VersionUtilsNbt.helperCompoundTagGetIntOr(pathPoint, "X", 0) + offset.method_10263();
         int y = VersionUtilsNbt.helperCompoundTagGetIntOr(pathPoint, "Y", 0) + offset.method_10264();
         int z = VersionUtilsNbt.helperCompoundTagGetIntOr(pathPoint, "Z", 0) + offset.method_10260();
         boolean overrideBlock = VersionUtilsNbt.helperCompoundTagGetBooleanOr(pathPoint, "OverrideBlock", false);
         boolean overrideRadius = VersionUtilsNbt.helperCompoundTagGetBooleanOr(pathPoint, "OverrideRadius", false);
         CustomBlockState customBlockState = (CustomBlockState)class_2246.field_10340.method_9564();
         if (overrideBlock) {
            String blockString = VersionUtilsNbt.helperCompoundTagGetStringOr(pathPoint, "Block", "");
            if (!blockString.isEmpty()) {
               customBlockState = Objects.requireNonNullElse(ServerCustomBlocks.deserialize(blockString), customBlockState);
            }
         }

         int radius = this.radius[0];
         if (overrideRadius) {
            radius = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Radius", radius);
         }

         int easing = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Easing", 0);
         int easingType = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "EasingType", 0);
         float rollRotation = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "RollRotation", 0.0F);
         this.gizmoList.addGizmo(class_243.method_24953(new class_2338(x, y, z)));
         this.pointConfigs.add(new PointConfig(overrideBlock, overrideRadius, customBlockState, radius, easing, easingType, rollRotation));
      }

      this.recalculate = true;
   }

   @Override
   public char iconChar() {
      return '\ue900';
   }

   @Override
   public String keybindId() {
      return "path";
   }

   @Override
   public HistoryBuffer<?> historyBuffer() {
      return this.gizmoList.getHistoryBuffer();
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_PATH, AxiomPermission.BUILD_SECTION);
   }
}
