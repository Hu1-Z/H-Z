package com.moulberry.axiom.editor.windows.operations;

import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.block_maps.BlockColourMap;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.widgets.PresetWidget;
import com.moulberry.axiom.editor.widgets.SelectBlockWidget;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.operations.AutoshadeOperation;
import com.moulberry.axiom.operations.AutoshadeShading;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.utils.BlockWithFloat;
import com.moulberry.axiom.utils.NbtHelper;
import com.moulberry.axiom.utils.RenderHelper;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.type.ImDouble;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.class_1297;
import net.minecraft.class_2246;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;

public class AutoshadeWindow {
   private static boolean sunShade = true;
   private static final int[] sunShadePositionType = new int[]{0};
   private static final List<ImDouble> customSunPositions = new ArrayList<>();
   private static final float[] sunYawRadians = new float[]{(float) (Math.PI / 4)};
   private static final float[] sunPitchRadians = new float[]{(float) (Math.PI / 4)};
   private static boolean ambientShade = true;
   private static final float[] globalIllumination = new float[]{0.5F};
   private static final float[] dither = new float[]{0.1F};
   private static int paletteFlags = BlockColourMap.FLAG_SOLID
      | BlockColourMap.FLAG_OPAQUE
      | BlockColourMap.FLAG_FULL_CUBE
      | BlockColourMap.FLAG_NO_TILE_ENTITIES;
   private static final int[] paletteMode = new int[]{0};
   private static final List<BlockWithFloat> blockPercentages = new ArrayList<>();
   private static final SelectBlockWidget selectBlockWidget = new SelectBlockWidget(false);
   private static final PresetWidget presetWidget = new PresetWidget(AutoshadeWindow::loadSettings, AutoshadeWindow::writeSettings, "autoshade");
   private static AxiomVertexData customSunVertices = new AxiomVertexData();
   private static class_243 customSunBasis = class_243.field_1353;
   private static boolean customSunVerticesDirty = true;

   public static void render() {
      if (EditorWindowType.AUTOSHADE.isOpen()) {
         if (EditorWindowType.AUTOSHADE.begin("###Autoshade", true)) {
            boolean changed = false;
            ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.window.autoshade.sun_shading"));
            if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.sun"), sunShade)) {
               sunShade = !sunShade;
               changed = true;
            }

            if (sunShade) {
               changed |= ImGuiHelper.combo("From", sunShadePositionType, new String[]{"Player Position", "Custom Positions", "Sun Angle"});
               if (sunShadePositionType[0] == 1) {
                  if (customSunPositions.isEmpty()) {
                     class_1297 camera = class_310.method_1551().field_1719;
                     if (camera != null) {
                        customSunPositions.add(new ImDouble(Math.round(camera.method_23317() * 10.0) / 10.0));
                        customSunPositions.add(new ImDouble(Math.round(camera.method_23318() * 10.0) / 10.0));
                        customSunPositions.add(new ImDouble(Math.round(camera.method_23321() * 10.0) / 10.0));
                        customSunPositions.add(new ImDouble(1.0));
                        customSunVerticesDirty = true;
                     }
                  }

                  if (ImGui.beginTable("##CustomSunPositionsTable", 5, 32768)) {
                     ImGui.tableNextColumn();
                     ImGui.textUnformatted("X");
                     ImGui.tableNextColumn();
                     ImGui.textUnformatted("Y");
                     ImGui.tableNextColumn();
                     ImGui.textUnformatted("Z");
                     ImGui.tableNextColumn();
                     ImGui.textUnformatted("Intensity");
                     ImGui.tableNextColumn();
                     int removeIndex = -1;

                     for (int i = 0; i < customSunPositions.size(); i += 4) {
                        ImGui.tableNextColumn();
                        ImGui.setNextItemWidth(-1.0F);
                        customSunVerticesDirty = customSunVerticesDirty
                           | ImGui.inputDouble("##CustomPosition" + i, customSunPositions.get(i), 0.0, 0.0, "%.2f", 0);
                        ImGui.tableNextColumn();
                        ImGui.setNextItemWidth(-1.0F);
                        customSunVerticesDirty = customSunVerticesDirty
                           | ImGui.inputDouble("##CustomPosition" + (i + 1), customSunPositions.get(i + 1), 0.0, 0.0, "%.2f", 0);
                        ImGui.tableNextColumn();
                        ImGui.setNextItemWidth(-1.0F);
                        customSunVerticesDirty = customSunVerticesDirty
                           | ImGui.inputDouble("##CustomPosition" + (i + 2), customSunPositions.get(i + 2), 0.0, 0.0, "%.2f", 0);
                        ImGui.tableNextColumn();
                        ImGui.setNextItemWidth(-1.0F);
                        customSunVerticesDirty = customSunVerticesDirty
                           | ImGui.inputDouble("##CustomPosition" + (i + 3), customSunPositions.get(i + 3), 0.0, 0.0, "%.2f", 0);
                        ImGui.tableNextColumn();
                        if (ImGui.button("X##Remove" + i)) {
                           removeIndex = i;
                        }
                     }

                     if (removeIndex >= 0) {
                        customSunPositions.remove(removeIndex);
                        customSunPositions.remove(removeIndex);
                        customSunPositions.remove(removeIndex);
                        customSunPositions.remove(removeIndex);
                        customSunVerticesDirty = true;
                     }

                     ImGui.endTable();
                  }

                  if (ImGui.button("Add Position")) {
                     class_1297 camera = class_310.method_1551().field_1719;
                     if (camera != null) {
                        customSunPositions.add(new ImDouble(Math.round(camera.method_23317() * 10.0) / 10.0));
                        customSunPositions.add(new ImDouble(Math.round(camera.method_23318() * 10.0) / 10.0));
                        customSunPositions.add(new ImDouble(Math.round(camera.method_23321() * 10.0) / 10.0));
                        customSunPositions.add(new ImDouble(1.0));
                        customSunVerticesDirty = true;
                     }
                  }
               } else if (sunShadePositionType[0] == 2) {
                  changed |= ImGui.sliderAngle(AxiomI18n.get("axiom.window.autoshade.sun_yaw"), sunYawRadians);
                  changed |= ImGui.sliderAngle(AxiomI18n.get("axiom.window.autoshade.sun_pitch"), sunPitchRadians);
               }
            }

            ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.window.autoshade.ambient_occlusion_shading"));
            if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.ambient_occlusion"), ambientShade)) {
               ambientShade = !ambientShade;
               changed = true;
            }

            if (paletteMode[0] == 0) {
               ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.window.autoshade.global_illumination"));
               changed |= ImGui.sliderFloat("##GlobalIllumination", globalIllumination, 0.0F, 1.0F);
            }

            ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.window.autoshade.dither"));
            changed |= ImGui.sliderFloat("##Dither", dither, 0.0F, 1.0F);
            ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.window.autoshade.palette_options"));
            ImGuiHelper.combo(
               AxiomI18n.get("axiom.window.autoshade.palette_type"),
               paletteMode,
               new String[]{AxiomI18n.get("axiom.window.autoshade.palette_type.automatic"), AxiomI18n.get("axiom.window.autoshade.palette_type.custom")}
            );
            if (paletteMode[0] == 0) {
               if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.palette_solid"), (paletteFlags & BlockColourMap.FLAG_SOLID) != 0)) {
                  paletteFlags = paletteFlags ^ BlockColourMap.FLAG_SOLID;
                  changed = true;
               }

               if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.palette_opaque"), (paletteFlags & BlockColourMap.FLAG_OPAQUE) != 0)) {
                  paletteFlags = paletteFlags ^ BlockColourMap.FLAG_OPAQUE;
                  changed = true;
               }

               if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.palette_full_cube"), (paletteFlags & BlockColourMap.FLAG_FULL_CUBE) != 0)) {
                  paletteFlags = paletteFlags ^ BlockColourMap.FLAG_FULL_CUBE;
                  changed = true;
               }

               if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.palette_same_texture"), (paletteFlags & BlockColourMap.FLAG_SAME_TEXTURE) != 0)) {
                  paletteFlags = paletteFlags ^ BlockColourMap.FLAG_SAME_TEXTURE;
                  changed = true;
               }

               if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.palette_no_ores"), (paletteFlags & BlockColourMap.FLAG_NO_ORES) != 0)) {
                  paletteFlags = paletteFlags ^ BlockColourMap.FLAG_NO_ORES;
                  changed = true;
               }

               if (ImGui.checkbox(
                  AxiomI18n.get("axiom.window.autoshade.palette_no_glazed_terracotta"), (paletteFlags & BlockColourMap.FLAG_NO_GLAZED_TERRACOTTA) != 0
               )) {
                  paletteFlags = paletteFlags ^ BlockColourMap.FLAG_NO_GLAZED_TERRACOTTA;
                  changed = true;
               }

               if (ImGui.checkbox(AxiomI18n.get("axiom.window.autoshade.palette_no_tile_entities"), (paletteFlags & BlockColourMap.FLAG_NO_TILE_ENTITIES) != 0)
                  )
                {
                  paletteFlags = paletteFlags ^ BlockColourMap.FLAG_NO_TILE_ENTITIES;
                  changed = true;
               }
            } else {
               changed |= BlockWithFloat.renderList(blockPercentages, selectBlockWidget, BlockWithFloat.ExtraRenderType.PERCENTAGE, 1, true);
            }

            ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.widget.presets"));
            presetWidget.displayImgui(changed);
            ImGui.separator();
            boolean disable = Selection.getSelectionBuffer().isEmpty() || !sunShade && !ambientShade;
            if (disable) {
               ImGui.beginDisabled();
            }

            if (ImGui.button(AxiomI18n.get("axiom.editorui.window.autoshade.do_autoshade"))) {
               List<class_243> vectors = new ArrayList<>();
               List<AutoshadeShading.PositionWithIntensity> positions = new ArrayList<>();
               if (sunShadePositionType[0] == 0) {
                  class_1297 camera = class_310.method_1551().field_1719;
                  if (camera != null) {
                     positions.add(new AutoshadeShading.PositionWithIntensity(camera.method_23317(), camera.method_23318(), camera.method_23321(), 1.0));
                  }
               } else if (sunShadePositionType[0] == 1) {
                  for (int i = 0; i < customSunPositions.size(); i += 4) {
                     positions.add(
                        new AutoshadeShading.PositionWithIntensity(
                           customSunPositions.get(i).get(),
                           customSunPositions.get(i + 1).get(),
                           customSunPositions.get(i + 2).get(),
                           customSunPositions.get(i + 3).get()
                        )
                     );
                  }
               } else if (sunShadePositionType[0] == 2) {
                  float yawRadians = -sunYawRadians[0];
                  float pitchRadians = -sunPitchRadians[0];
                  float cosYaw = class_3532.method_15362(yawRadians);
                  float sinYaw = class_3532.method_15374(yawRadians);
                  float cosPitch = class_3532.method_15362(pitchRadians);
                  float sinPitch = class_3532.method_15374(pitchRadians);
                  vectors.add(new class_243(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch));
               }

               if (!vectors.isEmpty() || !positions.isEmpty()) {
                  List<BlockWithFloat> customPalette = paletteMode[0] == 0 ? null : blockPercentages;
                  float globalIlluminationFloat = paletteMode[0] == 0 ? globalIllumination[0] : 0.0F;
                  AutoshadeShading shading = new AutoshadeShading(vectors, positions);
                  AutoshadeOperation.autoshade(sunShade, ambientShade, shading, globalIlluminationFloat, dither[0], customPalette, paletteFlags);
               }
            }

            if (disable) {
               ImGui.endDisabled();
            }
         }

         EditorWindowType.AUTOSHADE.end();
      }
   }

   public static void renderWorld(AxiomWorldRenderContext rc) {
      if (EditorWindowType.AUTOSHADE.isOpen() && EditorUI.isActive() && !customSunPositions.isEmpty() && sunShadePositionType[0] == 1) {
         if (customSunVerticesDirty || customSunBasis.method_1025(rc.position()) > 65536.0) {
            class_243 b = rc.position();
            customSunBasis = b;
            customSunVertices.update(class_5596.field_27379, class_290.field_1576, builder -> {
               for (int i = 0; i < customSunPositions.size(); i += 4) {
                  float x = (float)(customSunPositions.get(i).get() - b.method_10216());
                  float y = (float)(customSunPositions.get(i + 1).get() - b.method_10214());
                  float z = (float)(customSunPositions.get(i + 2).get() - b.method_10215());
                  Shapes.shadedBoxTriangles(builder, x - 0.1F, y - 0.1F, z - 0.1F, x + 0.1F, y + 0.1F, z + 0.1F, -2130706688);
                  Shapes.shadedBoxTriangles(builder, x - 0.2F, y - 0.2F, z - 0.2F, x + 0.2F, y + 0.2F, z + 0.2F, -2130706688);
                  Shapes.shadedBoxTriangles(builder, x - 0.3F, y - 0.3F, z - 0.3F, x + 0.3F, y + 0.3F, z + 0.3F, 1090518784);
               }
            });
         }

         class_4587 matrices = rc.poseStack();
         matrices.method_22903();
         matrices.method_22904(customSunBasis.method_10216() - rc.x(), customSunBasis.method_10214() - rc.y(), customSunBasis.method_10215() - rc.z());
         RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_COLOR, null, customSunVertices.upload());
         RenderHelper.popModelViewStack();
         matrices.method_22909();
      }
   }

   private static void loadSettings(class_2487 tag) {
      sunShade = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "DoSunShading", true);
      sunYawRadians[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "SunYawRadians", (float) (Math.PI / 4));
      sunPitchRadians[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "SunPitchRadians", (float) (Math.PI / 4));
      ambientShade = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "DoAmbientShading", true);
      globalIllumination[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "GlobalIllumination", 0.5F);
      dither[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "Dither", 0.5F);
      paletteFlags = VersionUtilsNbt.helperCompoundTagGetIntOr(
         tag, "PaletteFlags", BlockColourMap.FLAG_SOLID | BlockColourMap.FLAG_OPAQUE | BlockColourMap.FLAG_FULL_CUBE | BlockColourMap.FLAG_NO_TILE_ENTITIES
      );
      paletteMode[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "PaletteMode", 0);
      blockPercentages.clear();

      for (class_2520 blockPercentageTag : NbtHelper.getList(tag, "BlockPercentages", 10)) {
         class_2487 blockPercentage = (class_2487)blockPercentageTag;
         String block = VersionUtilsNbt.helperCompoundTagGetString(blockPercentage, "Block").get();
         float percentage = VersionUtilsNbt.helperCompoundTagGetFloat(blockPercentage, "Percentage").get();
         blockPercentages.add(
            new BlockWithFloat(
               Objects.requireNonNullElse(ServerCustomBlocks.deserialize(block), (CustomBlockState)class_2246.field_10340.method_9564()),
               new float[]{percentage},
               null
            )
         );
      }

      if (blockPercentages.isEmpty()) {
         BlockWithFloat.addNew(blockPercentages, (CustomBlockState)class_2246.field_37576.method_9564());
         BlockWithFloat.addNew(blockPercentages, (CustomBlockState)class_2246.field_28888.method_9564());
         BlockWithFloat.addNew(blockPercentages, (CustomBlockState)class_2246.field_27165.method_9564());
         BlockWithFloat.addNew(blockPercentages, (CustomBlockState)class_2246.field_10115.method_9564());
      }
   }

   private static void writeSettings(class_2487 tag) {
      tag.method_10556("DoSunShading", sunShade);
      tag.method_10548("SunYawRadians", sunYawRadians[0]);
      tag.method_10548("SunPitchRadians", sunPitchRadians[0]);
      tag.method_10556("DoAmbientShading", ambientShade);
      tag.method_10548("GlobalIllumination", globalIllumination[0]);
      tag.method_10548("Dither", dither[0]);
      tag.method_10569("PaletteFlags", paletteFlags);
      tag.method_10569("PaletteMode", paletteMode[0]);
      class_2499 blockPercentagesList = new class_2499();

      for (BlockWithFloat blockWithFloat : blockPercentages) {
         class_2487 blockWithFloatTag = new class_2487();
         blockWithFloatTag.method_10582("Block", ServerCustomBlocks.serialize(blockWithFloat.blockState()));
         blockWithFloatTag.method_10548("Percentage", blockWithFloat.percentage()[0]);
         blockPercentagesList.add(blockWithFloatTag);
      }

      tag.method_10566("BlockPercentages", blockPercentagesList);
   }

   static {
      blockPercentages.add(new BlockWithFloat((CustomBlockState)class_2246.field_37576.method_9564(), new float[]{25.0F}, null));
      blockPercentages.add(new BlockWithFloat((CustomBlockState)class_2246.field_28888.method_9564(), new float[]{25.0F}, null));
      blockPercentages.add(new BlockWithFloat((CustomBlockState)class_2246.field_27165.method_9564(), new float[]{25.0F}, null));
      blockPercentages.add(new BlockWithFloat((CustomBlockState)class_2246.field_10115.method_9564(), new float[]{25.0F}, null));
   }
}
