package com.moulberry.axiom.editor.windows.operations;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.noise.NoiseInterface;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.tools.noise_painter.NoiseState;
import com.moulberry.axiom.utils.BlockManipulation;
import com.moulberry.axiom.utils.RegionHelper;
import imgui.moulberry92.ImGui;
import java.text.NumberFormat;
import java.util.List;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class NoiseFillWindow {
   private static final NoiseState noiseState = new NoiseState();

   public static void render() {
      if (EditorWindowType.NOISE_FILL.isOpen()) {
         if (EditorWindowType.NOISE_FILL.begin("###Fill", true)) {
            boolean emptySelection = Selection.getSelectionBuffer().isEmpty();
            if (emptySelection) {
               ImGui.beginDisabled();
            }

            if (ImGui.button(AxiomI18n.get("axiom.editorui.window.noise_fill.apply_noise_to_selection"))) {
               applyNoiseToSelection();
            }

            if (emptySelection) {
               ImGui.endDisabled();
            }

            ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.editorui.window.noise_fill.noise_shape"));
            noiseState.displayImguiOptions();
         }

         EditorWindowType.NOISE_FILL.end();
      }
   }

   private static void applyNoiseToSelection() {
      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         MaskContext maskContext = new MaskContext(level);
         class_2339 mutableBlockPos = new class_2339();
         NoiseInterface noiseInterface = noiseState.createScaledNoiseInterface();
         noiseState.fullySampleFrequencies();
         List<NoiseState.CalculatedBlockThreshold> thresholdInformation = noiseState.calculateBlockThresholds();
         if (!thresholdInformation.isEmpty()) {
            boolean copyProperties = noiseState.isCopyProperties();
            boolean typeReplace = noiseState.isTypeReplace();
            boolean maskSurface = noiseState.isMaskSurface();
            ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
            Selection.getSelectionBuffer()
               .forEach(
                  (x, y, z) -> {
                     maskContext.setPosition(x, y, z);
                     if (!maskSurface || !maskContext.allNeighborsHaveCollision()) {
                        float noise = noiseInterface.evaluate(x + 0.5, y + 0.5, z + 0.5);

                        for (NoiseState.CalculatedBlockThreshold information : thresholdInformation) {
                           if (noise <= information.threshold()) {
                              BlockManipulation.setWithCopyPropertiesAndTypeReplace(
                                 chunkedBlockRegion,
                                 x,
                                 y,
                                 z,
                                 information.blockState(),
                                 typeReplace,
                                 copyProperties,
                                 information.randomizedProperties(),
                                 maskContext,
                                 mutableBlockPos
                              );
                              return;
                           }
                        }
                     }
                  }
               );
            String countString = NumberFormat.getInstance().format(chunkedBlockRegion.count());
            String historyDescription = AxiomI18n.get("axiom.history_description.painted", countString);
            RegionHelper.pushBlockRegionChange(chunkedBlockRegion, historyDescription);
         }
      }
   }
}
