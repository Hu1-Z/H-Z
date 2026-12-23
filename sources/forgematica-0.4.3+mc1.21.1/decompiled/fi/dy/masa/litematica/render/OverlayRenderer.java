package fi.dy.masa.litematica.render;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.compat.jade.JadeCompat;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.config.Hotkeys;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.data.EntitiesDataStorage;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicVerificationResult;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.schematic.projects.SchematicProject;
import fi.dy.masa.litematica.schematic.verifier.SchematicVerifier;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.litematica.selection.SelectionManager;
import fi.dy.masa.litematica.util.BlockInfoAlignment;
import fi.dy.masa.litematica.util.InventoryUtils;
import fi.dy.masa.litematica.util.ItemUtils;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.litematica.util.RayTraceUtils;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.malilib.config.HudAlignment;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.util.Color4f;
import fi.dy.masa.malilib.util.EntityUtils;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.WorldUtils;
import fi.dy.masa.malilib.util.game.BlockUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix4f;

public class OverlayRenderer {
   private static final OverlayRenderer INSTANCE = new OverlayRenderer();
   public static final int[] KELLY_COLORS = new int[]{
      16757504,
      8404597,
      16738304,
      10927575,
      12648480,
      13541986,
      8482918,
      32052,
      16152206,
      21386,
      16743004,
      5453690,
      16748032,
      11741265,
      16041984,
      8329229,
      9677312,
      5845781,
      15809043,
      2305046
   };
   private final Minecraft mc;
   private final Map<SchematicPlacement, ImmutableMap<String, Box>> placements = new HashMap<>();
   private Color4f colorPos1 = new Color4f(1.0F, 0.0625F, 0.0625F);
   private Color4f colorPos2 = new Color4f(0.0625F, 0.0625F, 1.0F);
   private Color4f colorOverlapping = new Color4f(1.0F, 0.0625F, 1.0F);
   private Color4f colorX = new Color4f(1.0F, 0.25F, 0.25F);
   private Color4f colorY = new Color4f(0.25F, 1.0F, 0.25F);
   private Color4f colorZ = new Color4f(0.25F, 0.25F, 1.0F);
   private Color4f colorArea = new Color4f(1.0F, 1.0F, 1.0F);
   private Color4f colorBoxPlacementSelected = new Color4f(0.08627451F, 1.0F, 1.0F);
   private Color4f colorSelectedCorner = new Color4f(0.0F, 1.0F, 1.0F);
   private Color4f colorAreaOrigin = new Color4f(1.0F, 0.5647059F, 0.0627451F);
   private long infoUpdateTime;
   private List<String> blockInfoLines = new ArrayList<>();
   private int blockInfoX;
   private int blockInfoY;

   private OverlayRenderer() {
      this.mc = Minecraft.getInstance();
   }

   public static OverlayRenderer getInstance() {
      return INSTANCE;
   }

   public void updatePlacementCache() {
      this.placements.clear();

      for (SchematicPlacement placement : DataManager.getSchematicPlacementManager().getAllSchematicsPlacements()) {
         if (placement.isEnabled()) {
            this.placements.put(placement, placement.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED));
         }
      }
   }

   public void renderBoxes(Matrix4f posMatrix, Matrix4f projMatrix, ProfilerFiller profiler) {
      profiler.push("render");
      SelectionManager sm = DataManager.getSelectionManager();
      AreaSelection currentSelection = sm.getCurrentSelection();
      boolean renderAreas = currentSelection != null && Configs.Visuals.ENABLE_AREA_SELECTION_RENDERING.getBooleanValue();
      boolean renderPlacements = !this.placements.isEmpty() && Configs.Visuals.ENABLE_PLACEMENT_BOXES_RENDERING.getBooleanValue();
      boolean isProjectMode = DataManager.getSchematicProjectsManager().hasProjectOpen();
      float expand = 0.001F;
      float lineWidthBlockBox = 2.0F;
      float lineWidthArea = isProjectMode ? 3.0F : 1.5F;
      if (renderAreas || renderPlacements || isProjectMode) {
         fi.dy.masa.malilib.render.RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
         fi.dy.masa.malilib.render.RenderUtils.setupBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         profiler.popPush("render_areas");
         if (renderAreas) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-1.2F, -0.2F);
            profiler.push("selection_boxes");
            Box currentBox = currentSelection.getSelectedSubRegionBox();

            for (Box box : currentSelection.getAllSubRegionBoxes()) {
               OverlayRenderer.BoxType type = box == currentBox ? OverlayRenderer.BoxType.AREA_SELECTED : OverlayRenderer.BoxType.AREA_UNSELECTED;
               this.renderSelectionBox(box, type, expand, lineWidthBlockBox, lineWidthArea, null, posMatrix);
            }

            BlockPos origin = currentSelection.getExplicitOrigin();
            if (origin != null) {
               profiler.popPush("area_sides");
               if (currentSelection.isOriginSelected()) {
                  Color4f colorTmp = Color4f.fromColor(this.colorAreaOrigin, 0.4F);
                  RenderUtils.renderAreaSides(origin, origin, colorTmp, posMatrix, this.mc);
               }

               profiler.popPush("block_outlines");
               Color4f color = currentSelection.isOriginSelected() ? this.colorSelectedCorner : this.colorAreaOrigin;
               RenderUtils.renderBlockOutline(origin, expand, lineWidthBlockBox, color, this.mc);
            }

            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
            profiler.pop();
         }

         profiler.popPush("render_placements");
         if (renderPlacements) {
            SchematicPlacementManager spm = DataManager.getSchematicPlacementManager();
            SchematicPlacement currentPlacement = spm.getSelectedSchematicPlacement();
            profiler.push("placement");

            for (Entry<SchematicPlacement, ImmutableMap<String, Box>> entry : this.placements.entrySet()) {
               SchematicPlacement schematicPlacement = entry.getKey();
               ImmutableMap<String, Box> boxMap = entry.getValue();
               boolean origin = schematicPlacement.getSelectedSubRegionPlacement() == null;
               UnmodifiableIterator color = boxMap.entrySet().iterator();

               while (color.hasNext()) {
                  Entry<String, Box> entryBox = (Entry<String, Box>)color.next();
                  String boxName = entryBox.getKey();
                  boolean boxSelected = schematicPlacement == currentPlacement && (origin || boxName.equals(schematicPlacement.getSelectedSubRegionName()));
                  OverlayRenderer.BoxType type = boxSelected ? OverlayRenderer.BoxType.PLACEMENT_SELECTED : OverlayRenderer.BoxType.PLACEMENT_UNSELECTED;
                  this.renderSelectionBox(entryBox.getValue(), type, expand, 1.0F, 1.0F, schematicPlacement, posMatrix);
               }

               profiler.popPush("block_outlines");
               Color4f colorx = schematicPlacement == currentPlacement && origin ? this.colorSelectedCorner : schematicPlacement.getBoxesBBColor();
               RenderUtils.renderBlockOutline(schematicPlacement.getOrigin(), expand, lineWidthBlockBox, colorx, this.mc);
               profiler.popPush("area_sides");
               if (Configs.Visuals.RENDER_PLACEMENT_ENCLOSING_BOX.getBooleanValue()) {
                  Box box = schematicPlacement.getEclosingBox();
                  if (schematicPlacement.shouldRenderEnclosingBox() && box != null) {
                     RenderUtils.renderAreaOutline(box.getPos1(), box.getPos2(), 1.0F, colorx, colorx, colorx, this.mc);
                     if (Configs.Visuals.RENDER_PLACEMENT_ENCLOSING_BOX_SIDES.getBooleanValue()) {
                        float alpha = (float)Configs.Visuals.PLACEMENT_BOX_SIDE_ALPHA.getDoubleValue();
                        Color4f var33 = new Color4f(colorx.r, colorx.g, colorx.b, alpha);
                        RenderUtils.renderAreaSides(box.getPos1(), box.getPos2(), var33, posMatrix, this.mc);
                     }
                  }
               }
            }

            profiler.pop();
         }

         profiler.popPush("render_projects");
         if (isProjectMode) {
            SchematicProject project = DataManager.getSchematicProjectsManager().getCurrentProject();
            if (project != null) {
               RenderUtils.renderBlockOutline(project.getOrigin(), expand, 4.0F, this.colorOverlapping, this.mc);
            }
         }

         RenderSystem.depthMask(true);
      }

      profiler.pop();
   }

   public void renderSelectionBox(
      Box box,
      OverlayRenderer.BoxType boxType,
      float expand,
      float lineWidthBlockBox,
      float lineWidthArea,
      @Nullable SchematicPlacement placement,
      Matrix4f matrix4f
   ) {
      BlockPos pos1 = box.getPos1();
      BlockPos pos2 = box.getPos2();
      if (pos1 != null || pos2 != null) {
         Color4f colorX;
         Color4f colorY;
         Color4f colorZ;
         switch (boxType) {
            case AREA_SELECTED:
               colorX = this.colorX;
               colorY = this.colorY;
               colorZ = this.colorZ;
               break;
            case AREA_UNSELECTED:
               colorX = this.colorArea;
               colorY = this.colorArea;
               colorZ = this.colorArea;
               break;
            case PLACEMENT_SELECTED:
               colorX = this.colorBoxPlacementSelected;
               colorY = this.colorBoxPlacementSelected;
               colorZ = this.colorBoxPlacementSelected;
               break;
            case PLACEMENT_UNSELECTED:
               Color4f color = placement.getBoxesBBColor();
               colorX = color;
               colorY = color;
               colorZ = color;
               break;
            default:
               return;
         }

         Color4f color1;
         Color4f color2;
         Color4f sideColor;
         if (boxType == OverlayRenderer.BoxType.PLACEMENT_SELECTED) {
            color1 = this.colorBoxPlacementSelected;
            color2 = color1;
            float alpha = (float)Configs.Visuals.PLACEMENT_BOX_SIDE_ALPHA.getDoubleValue();
            sideColor = new Color4f(color1.r, color1.g, color1.b, alpha);
         } else if (boxType == OverlayRenderer.BoxType.PLACEMENT_UNSELECTED) {
            color1 = placement.getBoxesBBColor();
            color2 = color1;
            float alpha = (float)Configs.Visuals.PLACEMENT_BOX_SIDE_ALPHA.getDoubleValue();
            sideColor = new Color4f(color1.r, color1.g, color1.b, alpha);
         } else {
            color1 = box.getSelectedCorner() == PositionUtils.Corner.CORNER_1 ? this.colorSelectedCorner : this.colorPos1;
            color2 = box.getSelectedCorner() == PositionUtils.Corner.CORNER_2 ? this.colorSelectedCorner : this.colorPos2;
            sideColor = Color4f.fromColor(Configs.Colors.AREA_SELECTION_BOX_SIDE_COLOR.getIntegerValue());
         }

         if (pos1 != null && pos2 != null) {
            if (!pos1.equals(pos2)) {
               RenderUtils.renderAreaOutlineNoCorners(pos1, pos2, lineWidthArea, colorX, colorY, colorZ, this.mc);
               if ((boxType == OverlayRenderer.BoxType.AREA_SELECTED || boxType == OverlayRenderer.BoxType.AREA_UNSELECTED)
                     && Configs.Visuals.RENDER_AREA_SELECTION_BOX_SIDES.getBooleanValue()
                  || (boxType == OverlayRenderer.BoxType.PLACEMENT_SELECTED || boxType == OverlayRenderer.BoxType.PLACEMENT_UNSELECTED)
                     && Configs.Visuals.RENDER_PLACEMENT_BOX_SIDES.getBooleanValue()) {
                  RenderUtils.renderAreaSides(pos1, pos2, sideColor, matrix4f, this.mc);
               }

               if (box.getSelectedCorner() == PositionUtils.Corner.CORNER_1) {
                  Color4f color = Color4f.fromColor(this.colorPos1, 0.4F);
                  RenderUtils.renderAreaSides(pos1, pos1, color, matrix4f, this.mc);
               } else if (box.getSelectedCorner() == PositionUtils.Corner.CORNER_2) {
                  Color4f color = Color4f.fromColor(this.colorPos2, 0.4F);
                  RenderUtils.renderAreaSides(pos2, pos2, color, matrix4f, this.mc);
               }

               RenderUtils.renderBlockOutline(pos1, expand, lineWidthBlockBox, color1, this.mc);
               RenderUtils.renderBlockOutline(pos2, expand, lineWidthBlockBox, color2, this.mc);
            } else {
               RenderUtils.renderBlockOutlineOverlapping(pos1, expand, lineWidthBlockBox, color1, color2, this.colorOverlapping, matrix4f, this.mc);
            }
         } else {
            if (pos1 != null) {
               RenderUtils.renderBlockOutline(pos1, expand, lineWidthBlockBox, color1, this.mc);
            }

            if (pos2 != null) {
               RenderUtils.renderBlockOutline(pos2, expand, lineWidthBlockBox, color2, this.mc);
            }
         }
      }
   }

   public void renderSchematicVerifierMismatches(Matrix4f posMatrix, Matrix4f projMatrix, ProfilerFiller profiler) {
      profiler.push("render_mismatches");
      SchematicPlacement placement = DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();
      if (placement != null && placement.hasVerifier()) {
         SchematicVerifier verifier = placement.getSchematicVerifier();
         List<SchematicVerifier.MismatchRenderPos> list = verifier.getSelectedMismatchPositionsForRender();
         if (!list.isEmpty()) {
            Entity entity = EntityUtils.getCameraEntity();
            List<BlockPos> posList = verifier.getSelectedMismatchBlockPositionsForRender();
            BlockHitResult trace = RayTraceUtils.traceToPositions(posList, entity, 128.0);
            BlockPos posLook = trace != null && trace.getType() == Type.BLOCK ? trace.getBlockPos() : null;
            this.renderSchematicMismatches(list, posLook, posMatrix, profiler);
         }
      }

      profiler.pop();
   }

   private void renderSchematicMismatches(
      List<SchematicVerifier.MismatchRenderPos> posList, @Nullable BlockPos lookPos, Matrix4f matrix4f, ProfilerFiller profiler
   ) {
      profiler.push("batched_lines");
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.lineWidth(2.0F);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
      RenderUtils.startDrawingLines();
      SchematicVerifier.MismatchRenderPos lookedEntry = null;
      SchematicVerifier.MismatchRenderPos prevEntry = null;
      boolean connections = Configs.Visuals.RENDER_ERROR_MARKER_CONNECTIONS.getBooleanValue();

      for (SchematicVerifier.MismatchRenderPos entry : posList) {
         Color4f color = entry.type.getColor();
         if (!entry.pos.equals(lookPos)) {
            RenderUtils.drawBlockBoundingBoxOutlinesBatchedLines(entry.pos, color, 0.002, buffer, this.mc);
         } else {
            lookedEntry = entry;
         }

         if (connections && prevEntry != null) {
            RenderUtils.drawConnectingLineBatchedLines(prevEntry.pos, entry.pos, false, color, buffer, this.mc);
         }

         prevEntry = entry;
      }

      if (lookedEntry != null) {
         if (connections && prevEntry != null) {
            RenderUtils.drawConnectingLineBatchedLines(prevEntry.pos, lookedEntry.pos, false, lookedEntry.type.getColor(), buffer, this.mc);
         }

         try {
            MeshData meshData = buffer.buildOrThrow();
            BufferUploader.drawWithShader(meshData);
            meshData.close();
         } catch (Exception e) {
            Litematica.LOGGER.error("renderSchematicMismatches: Failed to draw Schematic Mismatches (Step 1) (Error: {})", e.getLocalizedMessage());
         }

         profiler.popPush("outlines");
         buffer = tessellator.begin(Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
         RenderUtils.startDrawingLines();
         RenderSystem.lineWidth(6.0F);
         RenderUtils.drawBlockBoundingBoxOutlinesBatchedLines(lookPos, lookedEntry.type.getColor(), 0.002, buffer, this.mc);
      }

      try {
         MeshData meshData = buffer.buildOrThrow();
         BufferUploader.drawWithShader(meshData);
         meshData.close();
      } catch (Exception e) {
         Litematica.LOGGER.error("renderSchematicMismatches: Failed to draw Schematic Mismatches (Step 2) (Error: {})", e.getLocalizedMessage());
      }

      profiler.popPush("sides");
      if (Configs.Visuals.RENDER_ERROR_MARKER_SIDES.getBooleanValue()) {
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         float alpha = (float)Configs.InfoOverlays.VERIFIER_ERROR_HILIGHT_ALPHA.getDoubleValue();

         for (SchematicVerifier.MismatchRenderPos entry : posList) {
            Color4f color = entry.type.getColor();
            color = new Color4f(color.r, color.g, color.b, alpha);
            RenderUtils.renderAreaSidesBatched(entry.pos, entry.pos, color, 0.002, buffer, this.mc);
         }

         try {
            MeshData meshData = buffer.buildOrThrow();
            BufferUploader.drawWithShader(meshData);
            meshData.close();
         } catch (Exception e) {
            Litematica.LOGGER.error("renderSchematicMismatches: Failed to draw Schematic Mismatches (Step 3) (Error: {})", e.getLocalizedMessage());
         }

         RenderSystem.disableBlend();
      }

      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      profiler.pop();
   }

   public void renderHoverInfo(Minecraft mc, GuiGraphics drawContext, ProfilerFiller profiler) {
      profiler.push("render_hover_info");
      if (mc.level != null && mc.player != null) {
         boolean infoOverlayKeyActive = Hotkeys.RENDER_INFO_OVERLAY.getKeybind().isKeybindHeld();
         boolean verifierOverlayRendered = false;
         profiler.popPush("render_verifier_overlay");
         if (infoOverlayKeyActive && Configs.InfoOverlays.VERIFIER_OVERLAY_ENABLED.getBooleanValue()) {
            verifierOverlayRendered = this.renderVerifierOverlay(mc, drawContext);
         }

         boolean renderBlockInfoLines = Configs.InfoOverlays.BLOCK_INFO_LINES_ENABLED.getBooleanValue();
         boolean renderBlockInfoOverlay = !verifierOverlayRendered && infoOverlayKeyActive && Configs.InfoOverlays.BLOCK_INFO_OVERLAY_ENABLED.getBooleanValue();
         RayTraceUtils.RayTraceWrapper traceWrapper = null;
         profiler.popPush("generic_trace");
         if (renderBlockInfoLines || renderBlockInfoOverlay) {
            Entity entity = EntityUtils.getCameraEntity();
            boolean targetFluids = Configs.InfoOverlays.INFO_OVERLAYS_TARGET_FLUIDS.getBooleanValue();
            traceWrapper = RayTraceUtils.getGenericTrace(mc.level, entity, 10.0, true, targetFluids, false);
         }

         if (traceWrapper != null
            && (
               traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.VANILLA_BLOCK
                  || traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.SCHEMATIC_BLOCK
            )) {
            profiler.popPush("render_block_lines");
            if (renderBlockInfoLines) {
               this.renderBlockInfoLines(traceWrapper, mc, drawContext);
            }

            profiler.popPush("render_block_overlay");
            if (renderBlockInfoOverlay) {
               this.renderBlockInfoOverlay(traceWrapper, mc, drawContext);
            }
         }
      }

      profiler.pop();
   }

   private void renderBlockInfoLines(RayTraceUtils.RayTraceWrapper traceWrapper, Minecraft mc, GuiGraphics drawContext) {
      long currentTime = System.currentTimeMillis();
      if (currentTime - this.infoUpdateTime >= 50L) {
         this.updateBlockInfoLines(traceWrapper, mc);
         this.infoUpdateTime = currentTime;
      }

      int x = Configs.InfoOverlays.BLOCK_INFO_LINES_OFFSET_X.getIntegerValue();
      int y = Configs.InfoOverlays.BLOCK_INFO_LINES_OFFSET_Y.getIntegerValue();
      double fontScale = Configs.InfoOverlays.BLOCK_INFO_LINES_FONT_SCALE.getDoubleValue();
      int textColor = -1;
      int bgColor = -1605349296;
      HudAlignment alignment = (HudAlignment)Configs.InfoOverlays.BLOCK_INFO_LINES_ALIGNMENT.getOptionListValue();
      boolean useBackground = true;
      boolean useShadow = false;
      fi.dy.masa.malilib.render.RenderUtils.renderText(
         x, y, fontScale, textColor, bgColor, alignment, useBackground, useShadow, this.blockInfoLines, drawContext
      );
   }

   private boolean renderVerifierOverlay(Minecraft mc, GuiGraphics drawContext) {
      SchematicPlacement placement = DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();
      if (placement != null && placement.hasVerifier()) {
         Entity entity = EntityUtils.getCameraEntity();
         SchematicVerifier verifier = placement.getSchematicVerifier();
         List<BlockPos> posList = verifier.getSelectedMismatchBlockPositionsForRender();
         BlockHitResult trace = RayTraceUtils.traceToPositions(posList, entity, 128.0);
         if (trace != null && trace.getType() == Type.BLOCK) {
            Level worldSchematic = SchematicWorldHandler.getSchematicWorld();
            BlockPos pos = trace.getBlockPos();
            if (!DataManager.getInstance().hasIntegratedServer()) {
               EntitiesDataStorage.getInstance().requestBlockEntity(mc.level, pos);
            }

            SchematicVerifier.BlockMismatch mismatch = verifier.getMismatchForPosition(pos);
            if (mismatch != null && worldSchematic != null) {
               WidgetSchematicVerificationResult.BlockMismatchInfo info = new WidgetSchematicVerificationResult.BlockMismatchInfo(
                  mismatch.stateExpected, mismatch.stateFound
               );
               BlockInfoAlignment align = (BlockInfoAlignment)Configs.InfoOverlays.BLOCK_INFO_OVERLAY_ALIGNMENT.getOptionListValue();
               int offY = Configs.InfoOverlays.BLOCK_INFO_OVERLAY_OFFSET_Y.getIntegerValue();
               int invHeight = RenderUtils.renderInventoryOverlays(align, offY, worldSchematic, mc.level, pos, mc, drawContext);
               this.getOverlayPosition(align, info.getTotalWidth(), info.getTotalHeight(), offY, invHeight, mc);
               info.render(this.blockInfoX, this.blockInfoY, mc, drawContext);
               return true;
            }
         }
      }

      return false;
   }

   private void renderBlockInfoOverlay(RayTraceUtils.RayTraceWrapper traceWrapper, Minecraft mc, GuiGraphics drawContext) {
      BlockState air = Blocks.AIR.defaultBlockState();
      BlockState voidAir = Blocks.VOID_AIR.defaultBlockState();
      Level worldSchematic = SchematicWorldHandler.getSchematicWorld();
      Level worldClient = WorldUtils.getBestWorld(mc);
      BlockPos pos = traceWrapper.getBlockHitResult().getBlockPos();
      if (mc.level != null && worldClient != null && worldSchematic != null) {
         BlockState stateClient = mc.level.getBlockState(pos);
         BlockState stateSchematic = worldSchematic.getBlockState(pos);
         boolean hasInvClient = InventoryUtils.getTargetInventory(worldClient, pos) != null;
         boolean hasInvSchematic = InventoryUtils.getTargetInventory(worldSchematic, pos) != null;
         int invHeight = 0;
         int offY = Configs.InfoOverlays.BLOCK_INFO_OVERLAY_OFFSET_Y.getIntegerValue();
         BlockInfoAlignment align = (BlockInfoAlignment)Configs.InfoOverlays.BLOCK_INFO_OVERLAY_ALIGNMENT.getOptionListValue();
         ItemUtils.setItemForBlock(worldSchematic, pos, stateSchematic);
         ItemUtils.setItemForBlock(mc.level, pos, stateClient);
         if (hasInvClient && hasInvSchematic) {
            invHeight = RenderUtils.renderInventoryOverlays(align, offY, worldSchematic, worldClient, pos, mc, drawContext);
         } else if (hasInvClient) {
            invHeight = RenderUtils.renderInventoryOverlay(align, LeftRight.RIGHT, offY, worldClient, pos, mc, drawContext);
         } else if (hasInvSchematic) {
            invHeight = RenderUtils.renderInventoryOverlay(align, LeftRight.LEFT, offY, worldSchematic, pos, mc, drawContext);
         }

         if (stateSchematic != stateClient && stateClient != air && stateSchematic != air && stateSchematic != voidAir) {
            WidgetSchematicVerificationResult.BlockMismatchInfo info = new WidgetSchematicVerificationResult.BlockMismatchInfo(stateSchematic, stateClient);
            this.getOverlayPosition(align, info.getTotalWidth(), info.getTotalHeight(), offY, invHeight, mc);
            info.render(this.blockInfoX, this.blockInfoY, mc, drawContext);
         } else if (traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.VANILLA_BLOCK) {
            BlockInfo info = new BlockInfo(stateClient, "litematica.gui.label.block_info.state_client");
            this.getOverlayPosition(align, info.getTotalWidth(), info.getTotalHeight(), offY, invHeight, mc);
            info.render(this.blockInfoX, this.blockInfoY, mc, drawContext);
         } else if (traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.SCHEMATIC_BLOCK) {
            BlockInfo info = new BlockInfo(stateSchematic, "litematica.gui.label.block_info.state_schematic");
            this.getOverlayPosition(align, info.getTotalWidth(), info.getTotalHeight(), offY, invHeight, mc);
            info.render(this.blockInfoX, this.blockInfoY, mc, drawContext);
         }
      }
   }

   public void requestBlockEntityAt(Level world, BlockPos pos) {
      if (!(world instanceof ServerLevel)) {
         EntitiesDataStorage.getInstance().requestBlockEntity(world, pos);
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() instanceof ChestBlock) {
            ChestType type = (ChestType)state.getValue(ChestBlock.TYPE);
            if (type != ChestType.SINGLE) {
               BlockPos posAdj = pos.relative(ChestBlock.getConnectedDirection(state));
               EntitiesDataStorage.getInstance().requestBlockEntity(world, posAdj);
            }
         }
      }
   }

   protected void getOverlayPosition(BlockInfoAlignment align, int width, int height, int offY, int invHeight, Minecraft mc) {
      switch (align) {
         case CENTER:
            this.blockInfoX = GuiUtils.getScaledWindowWidth() / 2 - width / 2;
            this.blockInfoY = GuiUtils.getScaledWindowHeight() / 2 + offY;
            break;
         case TOP_CENTER:
            this.blockInfoX = GuiUtils.getScaledWindowWidth() / 2 - width / 2;
            this.blockInfoY = invHeight + offY + (invHeight > 0 ? offY : 0);
            if (JadeCompat.hasJade()) {
               this.blockInfoY = this.blockInfoY + JadeCompat.getJadeShift();
            }
      }
   }

   private void updateBlockInfoLines(RayTraceUtils.RayTraceWrapper traceWrapper, Minecraft mc) {
      this.blockInfoLines.clear();
      BlockPos pos = traceWrapper.getBlockHitResult().getBlockPos();
      BlockState stateClient = mc.level.getBlockState(pos);
      BlockState voidAir = Blocks.VOID_AIR.defaultBlockState();
      Level worldSchematic = SchematicWorldHandler.getSchematicWorld();
      BlockState stateSchematic = worldSchematic.getBlockState(pos);
      String ul = GuiBase.TXT_UNDERLINE;
      if (stateSchematic != stateClient && !stateClient.isAir() && !stateSchematic.isAir() && stateSchematic != voidAir) {
         this.blockInfoLines.add(ul + "Schematic:");
         this.addBlockInfoLines(stateSchematic);
         this.blockInfoLines.add("");
         this.blockInfoLines.add(ul + "Client:");
         this.addBlockInfoLines(stateClient);
      } else if (traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.SCHEMATIC_BLOCK) {
         this.blockInfoLines.add(ul + "Schematic:");
         this.addBlockInfoLines(stateSchematic);
      }
   }

   private void addBlockInfoLines(BlockState state) {
      this.blockInfoLines.add(String.valueOf(BuiltInRegistries.BLOCK.getKey(state.getBlock())));
      this.blockInfoLines.addAll(BlockUtils.getFormattedBlockStateProperties(state));
   }

   public void renderSchematicRebuildTargetingOverlay(Matrix4f posMatrix, Matrix4f projMatrix, ProfilerFiller profiler) {
      profiler.push("rebuild_trace");
      RayTraceUtils.RayTraceWrapper traceWrapper = null;
      Color4f color = null;
      boolean direction = false;
      Entity entity = EntityUtils.getCameraEntity();
      if (Hotkeys.SCHEMATIC_EDIT_BREAK_ALL.getKeybind().isKeybindHeld()) {
         traceWrapper = RayTraceUtils.getGenericTrace(this.mc.level, entity, 20.0);
         color = Configs.Colors.REBUILD_BREAK_OVERLAY_COLOR.getColor();
      } else if (Hotkeys.SCHEMATIC_EDIT_BREAK_ALL_EXCEPT.getKeybind().isKeybindHeld()) {
         traceWrapper = RayTraceUtils.getGenericTrace(this.mc.level, entity, 20.0);
         color = Configs.Colors.REBUILD_BREAK_EXCEPT_OVERLAY_COLOR.getColor();
      } else if (Hotkeys.SCHEMATIC_EDIT_BREAK_DIRECTION.getKeybind().isKeybindHeld()) {
         traceWrapper = RayTraceUtils.getGenericTrace(this.mc.level, entity, 20.0);
         color = Configs.Colors.REBUILD_BREAK_OVERLAY_COLOR.getColor();
         direction = true;
      } else if (Hotkeys.SCHEMATIC_EDIT_REPLACE_ALL.getKeybind().isKeybindHeld()) {
         traceWrapper = RayTraceUtils.getGenericTrace(this.mc.level, entity, 20.0);
         color = Configs.Colors.REBUILD_REPLACE_OVERLAY_COLOR.getColor();
      } else if (Hotkeys.SCHEMATIC_EDIT_REPLACE_BLOCK.getKeybind().isKeybindHeld()) {
         traceWrapper = RayTraceUtils.getGenericTrace(this.mc.level, entity, 20.0);
         color = Configs.Colors.REBUILD_REPLACE_OVERLAY_COLOR.getColor();
      } else if (Hotkeys.SCHEMATIC_EDIT_REPLACE_DIRECTION.getKeybind().isKeybindHeld()) {
         traceWrapper = RayTraceUtils.getGenericTrace(this.mc.level, entity, 20.0);
         color = Configs.Colors.REBUILD_REPLACE_OVERLAY_COLOR.getColor();
         direction = true;
      }

      profiler.popPush("render_target_overlay");
      if (traceWrapper != null && traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.SCHEMATIC_BLOCK) {
         BlockHitResult trace = traceWrapper.getBlockHitResult();
         BlockPos pos = trace.getBlockPos();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         fi.dy.masa.malilib.render.RenderUtils.setupBlend();
         RenderSystem.enablePolygonOffset();
         RenderSystem.polygonOffset(-0.8F, -1.8F);
         if (direction) {
            fi.dy.masa.malilib.render.RenderUtils.renderBlockTargetingOverlay(entity, pos, trace.getDirection(), trace.getLocation(), color, posMatrix, this.mc);
         } else {
            fi.dy.masa.malilib.render.RenderUtils.renderBlockTargetingOverlaySimple(entity, pos, trace.getDirection(), color, posMatrix, this.mc);
         }

         RenderSystem.disablePolygonOffset();
         RenderSystem.disableBlend();
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
      }

      profiler.pop();
   }

   public void renderPreviewFrame(Minecraft mc, GuiGraphics drawContext, ProfilerFiller profiler) {
      profiler.push("render_preview_frame");
      int width = GuiUtils.getScaledWindowWidth();
      int height = GuiUtils.getScaledWindowHeight();
      int x = width >= height ? (width - height) / 2 : 0;
      int y = height >= width ? (height - width) / 2 : 0;
      int longerSide = Math.min(width, height);
      fi.dy.masa.malilib.render.RenderUtils.drawOutline(x, y, longerSide, longerSide, 2, -1);
      profiler.pop();
   }

   private enum BoxType {
      AREA_SELECTED,
      AREA_UNSELECTED,
      PLACEMENT_SELECTED,
      PLACEMENT_UNSELECTED;
   }
}
