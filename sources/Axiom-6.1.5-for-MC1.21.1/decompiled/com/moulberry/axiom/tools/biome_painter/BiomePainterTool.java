package com.moulberry.axiom.tools.biome_painter;

import com.moulberry.axiom.BiomeDataManager;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.brush_shapes.BrushShape;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.widgets.BrushWidget;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.pather.async.AsyncToolPathProvider;
import com.moulberry.axiom.pather.async.AsyncToolPather;
import com.moulberry.axiom.pather.async.AsyncToolPatherUnique;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.IntWrapper;
import com.moulberry.axiom.world_modification.BiomeBuffer;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_modification.HistoryEntry;
import imgui.moulberry92.ImGui;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_5321;
import net.minecraft.class_638;
import net.minecraft.class_6880.class_6883;

public class BiomePainterTool implements Tool {
   private final ChunkedBooleanRegion chunkedBooleanRegion = new ChunkedBooleanRegion();
   private boolean usingTool = false;
   private AsyncToolPathProvider pathProvider = null;
   private final BrushWidget brushWidget = new BrushWidget();
   private boolean biomeOverlay = true;
   private boolean fillVertically = false;
   private static final int[] selectedBiome = new int[]{0};
   private static final List<BiomePainterTool.BiomeWithIndex> filteredBiomes = new ArrayList<>();
   private static String biomeFilter = "";

   @Override
   public void reset() {
      this.usingTool = false;
      this.chunkedBooleanRegion.clear();
      if (this.pathProvider != null) {
         this.pathProvider.close();
         this.pathProvider = null;
      }
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case RIGHT_MOUSE:
            this.reset();
            this.usingTool = true;
            this.pathProvider = new AsyncToolPathProvider(this.createToolPather(this.brushWidget.getBrushShape()));
            return UserAction.ActionResult.USED_STOP;
         case ESCAPE:
            if (this.usingTool) {
               this.reset();
               return UserAction.ActionResult.USED_STOP;
            }
         default:
            return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      if (!this.usingTool) {
         RayCaster.RaycastResult result = Tool.raycastBlock();
         if (result == null) {
            Selection.render(rc, false);
            return;
         }

         Selection.render(rc, true);
         this.brushWidget.renderPreview(rc, class_243.method_24954(result.getBlockPos()), 3);
      } else if (Tool.cancelUsing()) {
         this.reset();
      } else if (!Tool.isMouseDown(1)) {
         class_638 level = class_310.method_1551().field_1687;
         if (level == null) {
            this.reset();
            return;
         }

         BiomeDataManager biomeDataManager = BiomeDataManager.get();
         if (biomeDataManager == null) {
            this.reset();
            return;
         }

         List<BiomeDataManager.BiomeDataEntry> biomes = biomeDataManager.biomes();
         if (selectedBiome[0] < 0 || selectedBiome[0] >= biomes.size()) {
            this.reset();
            return;
         }

         this.pathProvider.finish();
         class_5321<class_1959> biome = biomes.get(selectedBiome[0]).key();
         BiomeBuffer setOperation = new BiomeBuffer();
         BiomeBuffer previousBiomesForUndo = new BiomeBuffer();
         IntWrapper count = new IntWrapper();
         if (this.fillVertically) {
            PositionSet alreadyChecked = new PositionSet();
            this.chunkedBooleanRegion.forEach((x, y, z) -> {
               if (alreadyChecked.add(x, 0, z)) {
                  class_2818 chunk = (class_2818)level.method_8402(x >> 2, z >> 2, class_2806.field_12803, false);
                  if (chunk == null) {
                     return;
                  }

                  int sectionCount = chunk.method_32890();
                  int minSection = chunk.method_32891();

                  for (int i = 0; i < sectionCount; i++) {
                     class_2826 section = chunk.method_38259(i);

                     for (int ly = 0; ly < 4; ly++) {
                        if (section.method_38293(x & 3, ly, z & 3) instanceof class_6883<class_1959> reference) {
                           class_5321<class_1959> oldBiomeKey = reference.method_40237();
                           if (oldBiomeKey != biome) {
                              int by = (i + minSection << 2) + ly;
                              setOperation.set(x, by, z, biome);
                              previousBiomesForUndo.set(x, by, z, oldBiomeKey);
                              count.value++;
                           }
                        }
                     }
                  }
               }
            });
         } else {
            this.chunkedBooleanRegion.forEach((x, y, z) -> {
               class_2818 chunk = (class_2818)level.method_8402(x >> 2, z >> 2, class_2806.field_12803, false);
               if (chunk != null) {
                  int index = level.method_31603(y >> 2);
                  if (index >= 0 && index < level.method_32890()) {
                     class_2826 section = chunk.method_38259(index);
                     if (section.method_38293(x & 3, y & 3, z & 3) instanceof class_6883<class_1959> reference) {
                        class_5321<class_1959> oldBiomeKey = reference.method_40237();
                        if (oldBiomeKey != biome) {
                           setOperation.set(x, y, z, biome);
                           previousBiomesForUndo.set(x, y, z, oldBiomeKey);
                           count.value++;
                        }
                     }
                  }
               }
            });
         }

         class_2338 center = this.chunkedBooleanRegion.getCenter();
         center = new class_2338(center.method_10263() * 4 + 2, center.method_10264() * 4 + 2, center.method_10260() * 4 + 2);
         String countString = NumberFormat.getInstance().format(count.value * 4L * 4L * 4L);
         String historyDescription = AxiomI18n.get("axiom.history_description.biome_painted", countString);
         Dispatcher.push(new HistoryEntry<>(setOperation, previousBiomesForUndo, center, historyDescription, 0));
         this.reset();
      } else {
         class_638 level = class_310.method_1551().field_1687;
         if (level == null) {
            return;
         }

         Selection.render(rc, true);
         this.pathProvider.update();
         this.chunkedBooleanRegion.setScale(4.0F, 4.0F, 4.0F);
         this.chunkedBooleanRegion.render(rc, class_243.field_1353, 1);
      }
   }

   private AsyncToolPather createToolPather(BrushShape brushShape) {
      MaskElement maskElement = MaskManager.getDestMask();
      MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
      return new AsyncToolPatherUnique(brushShape, (x, y, z) -> {
         maskContext.setPosition(x, y, z);
         if (maskElement.test(maskContext)) {
            this.chunkedBooleanRegion.add(x >> 2, y >> 2, z >> 2);
         }
      });
   }

   public boolean shouldRenderBiomeOverlay() {
      return this.biomeOverlay;
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.generic.brush"));
      this.brushWidget.displayImgui();
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.biome_painter"));
      renderBiomeDropdown();
      if (ImGui.checkbox(AxiomI18n.get("axiom.tool.biome_painter.fill_vertically"), this.fillVertically)) {
         this.fillVertically = !this.fillVertically;
      }

      if (ImGui.checkbox(AxiomI18n.get("axiom.tool.biome_painter.visualize_biomes"), this.biomeOverlay)) {
         this.biomeOverlay = !this.biomeOverlay;
      }
   }

   private static void renderBiomeDropdown() {
      BiomeDataManager biomeDataManager = BiomeDataManager.get();
      if (biomeDataManager == null) {
         ImGui.textUnformatted(AxiomI18n.get("axiom.widget.error_biome_registry"));
      } else {
         if (biomeDataManager.justRefreshed()) {
            filteredBiomes.clear();
            biomeFilter = "";
         }

         List<BiomeDataManager.BiomeDataEntry> biomes = biomeDataManager.biomes();
         if (biomes.isEmpty()) {
            ImGui.textUnformatted(AxiomI18n.get("axiom.widget.error_biome_registry"));
         } else {
            if (selectedBiome[0] >= biomes.size()) {
               selectedBiome[0] = 0;
            }

            String currentBiome = biomes.get(selectedBiome[0]).prettyName();
            if (ImGui.beginCombo("##Biomes", biomeFilter.isEmpty() ? currentBiome : biomeFilter)) {
               ImGui.setNextFrameWantCaptureKeyboard(true);
               String biomeFilterOld = biomeFilter;
               biomeFilter = ImGuiHelper.modifyFromInput(biomeFilter);
               boolean enterPressed = ImGui.isKeyPressed(525);
               if (biomeFilter.isEmpty()) {
                  for (int i = 0; i < biomes.size(); i++) {
                     ImGui.pushID(i);
                     boolean selected = i == selectedBiome[0];
                     if (ImGui.selectable(biomes.get(i).prettyName(), selected) && !selected) {
                        selectedBiome[0] = i;
                     }

                     if (enterPressed && ImGui.isItemFocused()) {
                        selectedBiome[0] = i;
                        ImGui.popID();
                        ImGui.closeCurrentPopup();
                        ImGui.endCombo();
                        return;
                     }

                     if (selected) {
                        ImGui.setItemDefaultFocus();
                     }

                     ImGui.popID();
                  }

                  if (enterPressed) {
                     selectedBiome[0] = 0;
                     ImGui.closeCurrentPopup();
                  }
               } else {
                  if (!biomeFilter.equals(biomeFilterOld)) {
                     String filterLower = biomeFilter.toLowerCase(Locale.ROOT);
                     filteredBiomes.clear();

                     for (int i = 0; i < biomes.size(); i++) {
                        String biome = biomes.get(i).prettyName();
                        if (biome.toLowerCase(Locale.ROOT).contains(filterLower)) {
                           filteredBiomes.add(new BiomePainterTool.BiomeWithIndex(biome, i));
                        }
                     }
                  }

                  for (int i = 0; i < filteredBiomes.size(); i++) {
                     ImGui.pushID(i);
                     BiomePainterTool.BiomeWithIndex biomeWithIndex = filteredBiomes.get(i);
                     boolean selected = biomeWithIndex.index == selectedBiome[0];
                     if (ImGui.selectable(biomeWithIndex.prettyName, selected) && !selected) {
                        selectedBiome[0] = biomeWithIndex.index;
                     }

                     if (enterPressed && ImGui.isItemFocused()) {
                        selectedBiome[0] = biomeWithIndex.index;
                        ImGui.popID();
                        ImGui.closeCurrentPopup();
                        ImGui.endCombo();
                        return;
                     }

                     if (selected) {
                        ImGui.setItemDefaultFocus();
                     }

                     ImGui.popID();
                  }

                  if (enterPressed && !filteredBiomes.isEmpty()) {
                     selectedBiome[0] = filteredBiomes.get(0).index;
                     ImGui.closeCurrentPopup();
                  }
               }

               ImGui.endCombo();
            } else {
               biomeFilter = "";
            }
         }
      }
   }

   @Override
   public String listenForEsc() {
      return !this.usingTool ? null : AxiomI18n.get("axiom.widget.cancel");
   }

   @Override
   public boolean initiateAdjustment() {
      return this.brushWidget.initiateAdjustment();
   }

   @Override
   public class_241 renderAdjustment(float mouseX, float mouseY, class_241 mouseDelta) {
      return this.brushWidget.renderAdjustment(mouseX, mouseY, mouseDelta);
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.biome_painter");
   }

   @Override
   public void writeSettings(class_2487 tag) {
      tag.method_10556("FillVertically", this.fillVertically);
   }

   @Override
   public void loadSettings(class_2487 tag) {
      this.fillVertically = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "FillVertically", false);
   }

   @Override
   public char iconChar() {
      return '\ue914';
   }

   @Override
   public boolean showToolSmoothing() {
      return true;
   }

   @Override
   public String keybindId() {
      return "biome_painter";
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_BIOMEPAINTER, AxiomPermission.BUILD_SECTION);
   }

   private record BiomeWithIndex(String prettyName, int index) {
   }
}
