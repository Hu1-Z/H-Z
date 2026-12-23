package net.conczin.immersive_furniture.client.gui.widgets;

import java.util.List;
import java.util.function.Consumer;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.client.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.util.FastColor.ARGB32;

public class HSVColorPicker extends AbstractWidget {
   private final ColorSliderWidget hueSlider;
   private final ColorSliderWidget saturationSlider;
   private final ColorSliderWidget valueSlider;
   private int color;
   private float hue;
   private float saturation;
   private float value;
   private final Consumer<Integer> callback;

   public HSVColorPicker(int x, int y, int width, int height, int color, Consumer<Integer> callback) {
      super(x, y, width, height, Component.literal(""));
      this.color = color;
      float[] hsv = Utils.rgbToHsv(color);
      this.hue = hsv[0];
      this.saturation = hsv[1];
      this.value = hsv[2];
      this.callback = callback;
      int sliderHeight = (height - 6) / 3;
      this.hueSlider = new TexturedColorSliderWidget(x, y + 1, width, sliderHeight, this.hue / 360.0F, Common.locate("textures/gui/hue.png"), v -> {
         this.hue = v.floatValue() * 360.0F;
         this.update();
      });
      this.saturationSlider = new ColorSliderWidget(x, y + 3 + sliderHeight, width, sliderHeight, this.saturation, v -> {
         this.saturation = v.floatValue();
         this.update();
      });
      this.valueSlider = new ColorSliderWidget(x, y + 5 + 2 * sliderHeight, width, sliderHeight, this.value, v -> {
         this.value = v.floatValue();
         this.update();
      });
      this.update();
   }

   private void update() {
      this.color = Utils.hsvToRgb(this.hue, this.saturation, this.value);
      this.saturationSlider.setColor(-16777216 + Utils.hsvToRgb(this.hue, 0.0F, 1.0F), -16777216 + Utils.hsvToRgb(this.hue, 1.0F, 1.0F));
      this.valueSlider.setColor(-16777216, -16777216 + Utils.hsvToRgb(this.hue, 1.0F, 1.0F));
      this.callback.accept(ARGB32.color(255, ABGR32.red(this.color), ABGR32.green(this.color), ABGR32.blue(this.color)));
   }

   protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
   }

   protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return false;
   }

   public List<AbstractWidget> getWidgets() {
      return List.of(this, this.hueSlider, this.saturationSlider, this.valueSlider);
   }
}
