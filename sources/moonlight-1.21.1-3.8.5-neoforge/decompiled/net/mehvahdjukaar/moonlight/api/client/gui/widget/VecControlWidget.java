package net.mehvahdjukaar.moonlight.api.client.gui.widget;

import java.util.List;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.mehvahdjukaar.moonlight.api.util.TextHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class VecControlWidget extends CompositeWidget {
   private static final int INNER_GAP = 3;
   private final EditBox[] boxes;
   private final double boundLo;
   private final double boundHi;
   private final boolean integer;
   private final Consumer<double[]> onChange;

   public VecControlWidget(int width, int height, double[] values, double boundLo, double boundHi, boolean integer, Consumer<double[]> onChange) {
      super(0, 0, width, height, Component.empty());
      this.boundLo = boundLo;
      this.boundHi = boundHi;
      this.integer = integer;
      this.onChange = onChange;
      Font font = Minecraft.getInstance().font;
      int boxWidth = boxWidth(width, values.length);
      this.boxes = new EditBox[values.length];

      for (int i = 0; i < values.length; i++) {
         this.boxes[i] = this.makeBox(font, boxWidth, height, values[i]);
      }
   }

   private static int boxWidth(int width, int count) {
      return Math.max(1, (width - (count - 1) * 3) / count);
   }

   private EditBox makeBox(Font font, int width, int height, double value) {
      EditBox box = new EditBox(font, 0, 0, width, height, Component.empty());
      box.setMaxLength(32767);
      box.setValue(this.format(value));
      box.setResponder(s -> this.onEdited());
      return box;
   }

   public void setValues(double... values) {
      for (int i = 0; i < this.boxes.length; i++) {
         this.boxes[i].setValue(this.format(values[i]));
      }
   }

   private void onEdited() {
      double[] parsed = new double[this.boxes.length];
      boolean allValid = true;

      for (int i = 0; i < this.boxes.length; i++) {
         Double v = this.parse(this.boxes[i]);
         this.boxes[i].setTextColor(v != null ? 14737632 : ConfigGuiColors.ERROR);
         if (v == null) {
            allValid = false;
         } else {
            parsed[i] = v;
         }
      }

      if (allValid) {
         this.onChange.accept(parsed);
      }
   }

   private Double parse(EditBox box) {
      try {
         String t = box.getValue().trim();
         double v = this.integer ? Integer.parseInt(t) : Double.parseDouble(t);
         return !(v < this.boundLo) && !(v > this.boundHi) ? v : null;
      } catch (Exception e) {
         return null;
      }
   }

   private String format(double v) {
      return this.integer ? String.valueOf((long)v) : TextHelper.formatNumber(v);
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      int boxWidth = boxWidth(this.getWidth(), this.boxes.length);
      int x = this.getX();

      for (EditBox box : this.boxes) {
         box.setPosition(x, this.getY());
         box.setWidth(boxWidth);
         box.render(graphics, mouseX, mouseY, partialTick);
         x += boxWidth + 3;
      }
   }

   public List<? extends GuiEventListener> children() {
      return List.of(this.boxes);
   }

   protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
   }
}
