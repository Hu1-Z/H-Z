package com.moulberry.axiom.tools.noise_painter;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.brush_shapes.BrushShape;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.widgets.BrushWidget;
import com.moulberry.axiom.editor.widgets.PresetWidget;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.noise.NoiseInterface;
import com.moulberry.axiom.pather.async.AsyncToolPathProvider;
import com.moulberry.axiom.pather.async.AsyncToolPather;
import com.moulberry.axiom.pather.async.AsyncToolPatherUnique;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.BlockManipulation;
import com.moulberry.axiom.utils.RegionHelper;
import java.text.NumberFormat;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class NoisePainterTool implements Tool {
   private final ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
   private boolean painting = false;
   private AsyncToolPathProvider pathProvider = null;
   private final BrushWidget brushWidget = new BrushWidget();
   private final PresetWidget presetWidget = new PresetWidget(this, "noise_painter");
   private final NoiseState noiseState = new NoiseState();

   @Override
   public void reset() {
      this.painting = false;
      this.chunkedBlockRegion.clear();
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
            AsyncToolPather pather = this.createToolPather(this.brushWidget.getBrushShape());
            if (pather == null) {
               return UserAction.ActionResult.NOT_HANDLED;
            }

            this.painting = true;
            this.pathProvider = new AsyncToolPathProvider(pather);
            return UserAction.ActionResult.USED_STOP;
         case ESCAPE:
            if (this.painting) {
               this.reset();
               return UserAction.ActionResult.USED_STOP;
            }
         default:
            return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      if (!this.painting) {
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
         this.pathProvider.finish();
         String countString = NumberFormat.getInstance().format(this.chunkedBlockRegion.count());
         String historyDescription = AxiomI18n.get("axiom.history_description.painted", countString);
         RegionHelper.pushBlockRegionChange(this.chunkedBlockRegion, historyDescription);
         this.reset();
      } else {
         class_638 level = class_310.method_1551().field_1687;
         if (level == null) {
            return;
         }

         Selection.render(rc, true);
         this.pathProvider.update();
         float opacity = (float)Math.sin(rc.nanos() / 1000000.0 / 50.0 / 8.0);
         this.chunkedBlockRegion.render(rc, class_243.field_1353, 0.75F + opacity * 0.25F, 0.3F - opacity * 0.2F);
      }
   }

   private AsyncToolPather createToolPather(BrushShape brushShape) {
      class_638 level = class_310.method_1551().field_1687;
      if (level == null) {
         return null;
      }

      MaskElement solidDestMask = MaskManager.createSolidDestMask();
      MaskContext maskContext = new MaskContext(level);
      class_2339 mutableBlockPos = new class_2339();
      NoiseInterface noiseInterface = this.noiseState.createScaledNoiseInterface();
      this.noiseState.fullySampleFrequencies();
      List<NoiseState.CalculatedBlockThreshold> thresholdInformation = this.noiseState.calculateBlockThresholds();
      if (thresholdInformation.isEmpty()) {
         return null;
      }

      boolean copyProperties = this.noiseState.isCopyProperties();
      boolean typeReplace = this.noiseState.isTypeReplace();
      boolean maskSurface = this.noiseState.isMaskSurface();
      return new AsyncToolPatherUnique(
         brushShape,
         (x, y, z) -> {
            maskContext.setPosition(x, y, z);
            if (solidDestMask.test(maskContext)) {
               if (!maskSurface || !maskContext.allNeighborsHaveCollision()) {
                  float noise = noiseInterface.evaluate(x + 0.5, y + 0.5, z + 0.5);

                  for (NoiseState.CalculatedBlockThreshold information : thresholdInformation) {
                     if (noise <= information.threshold()) {
                        BlockManipulation.setWithCopyPropertiesAndTypeReplace(
                           this.chunkedBlockRegion,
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
         }
      );
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.generic.brush"));
      boolean settingsChanged = this.brushWidget.displayImgui();
      settingsChanged |= this.noiseState.displayImguiOptions();
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.widget.presets"));
      this.presetWidget.displayImgui(settingsChanged);
      this.noiseState.displayNoisePreviews();
   }

   @Override
   public String listenForEsc() {
      return !this.painting ? null : AxiomI18n.get("axiom.widget.cancel");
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
      return AxiomI18n.get("axiom.tool.noise_painter");
   }

   @Override
   public void writeSettings(class_2487 tag) {
      this.brushWidget.writeSettings(tag);
      this.noiseState.writeSettings(tag);
   }

   @Override
   public void loadSettings(class_2487 tag) {
      this.brushWidget.loadSettings(tag);
      this.noiseState.loadSettings(tag);
   }

   @Override
   public boolean showToolSmoothing() {
      return true;
   }

   @Override
   public char iconChar() {
      return '\ue90f';
   }

   @Override
   public String keybindId() {
      return "noise_painter";
   }

   @Override
   public int defaultKeybind() {
      return 560;
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_NOISEPAINTER, AxiomPermission.BUILD_SECTION);
   }
}
