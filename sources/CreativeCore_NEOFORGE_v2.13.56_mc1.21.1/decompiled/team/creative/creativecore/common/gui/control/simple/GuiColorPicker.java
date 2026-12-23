package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.control.parent.GuiColumn;
import team.creative.creativecore.common.gui.control.parent.GuiRow;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.extension.GuiExtensionCreator;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.util.mc.ColorUtils;
import team.creative.creativecore.common.util.type.Color;

public class GuiColorPicker extends GuiParent {
   protected GuiColoredSteppedSlider r;
   protected GuiColoredSteppedSlider g;
   protected GuiColoredSteppedSlider b;
   protected GuiColoredSteppedSlider a;
   protected GuiColorPicker.GuiHexButton hex;
   public Color color;

   public GuiColorPicker(String name, Color color, boolean hasAlpha, int alphaMin) {
      super(name);
      this.color = new Color(color);
      GuiRow row = new GuiRow();
      this.add(row);
      GuiColumn sliders = new GuiColumn(GuiFlow.STACK_Y);
      sliders.spacing = -1;
      row.addColumn(sliders);
      GuiParent red = new GuiParent(GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
      sliders.add(red);
      red.add(new GuiButtonHoldSlim("r-", x -> this.r.stepDown()).setTitle(Component.literal("<")));
      red.add(this.r = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider("r", this, ColorUtils.ColorPart.RED).setExpandableX());
      red.add(new GuiButtonHoldSlim("r+", x -> this.r.stepUp()).setTitle(Component.literal(">")));
      GuiParent green = new GuiParent(GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
      sliders.add(green);
      green.add(new GuiButtonHoldSlim("g-", x -> this.g.stepDown()).setTitle(Component.literal("<")));
      green.add(this.g = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider("g", this, ColorUtils.ColorPart.GREEN).setExpandableX());
      green.add(new GuiButtonHoldSlim("g+", x -> this.g.stepUp()).setTitle(Component.literal(">")));
      GuiParent blue = new GuiParent(GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
      sliders.add(blue);
      blue.add(new GuiButtonHoldSlim("b-", x -> this.b.stepDown()).setTitle(Component.literal("<")));
      blue.add(this.b = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider("b", this, ColorUtils.ColorPart.BLUE).setExpandableX());
      blue.add(new GuiButtonHoldSlim("b+", x -> this.b.stepUp()).setTitle(Component.literal(">")));
      if (hasAlpha) {
         GuiParent alpha = new GuiParent(GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
         sliders.add(alpha);
         alpha.add(new GuiButtonHoldSlim("a-", x -> this.a.stepDown()).setTitle(Component.literal("<")));
         alpha.add(this.a = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider("a", this, ColorUtils.ColorPart.ALPHA).setExpandableX());
         alpha.add(new GuiButtonHoldSlim("a+", x -> this.a.stepUp()).setTitle(Component.literal(">")));
      } else {
         this.color.setAlpha(255);
      }

      GuiColumn plate = new GuiColumn(30, GuiFlow.STACK_Y);
      plate.align = Align.CENTER;
      plate.valign = VAlign.CENTER;
      row.addColumn(plate);
      plate.add(new GuiColorPlate("plate", this.color).setDim(20, 20));
      plate.add(this.hex = new GuiColorPicker.GuiHexButton(name, hex -> {
         if (hex != this.color.toInt()) {
            this.r.setValueSilent(ColorUtils.red(hex));
            this.g.setValueSilent(ColorUtils.green(hex));
            this.b.setValueSilent(ColorUtils.blue(hex));
            this.onColorChanged(false);
         }
      }));
   }

   public void setColor(Color color) {
      this.r.setValueSilent(color.getRed());
      this.g.setValueSilent(color.getGreen());
      this.b.setValueSilent(color.getBlue());
      if (this.a != null) {
         this.a.setValueSilent(color.getAlpha());
      }

      this.onColorChanged(true);
   }

   public void onColorChanged(boolean notifyHex) {
      if (notifyHex) {
         this.hex.colorChanged();
      }

      this.raiseEvent(new GuiControlChangedEvent<>(this));
   }

   @Override
   public ControlFormatting getControlFormatting() {
      return ControlFormatting.TRANSPARENT;
   }

   public class GuiHexButton extends GuiButton {
      protected GuiExtensionCreator<GuiColorPicker.GuiHexButton, GuiParent> ex = new GuiExtensionCreator<>(this);
      protected Consumer<Integer> consumer;
      private boolean updateCall;

      public GuiHexButton(String name, Consumer<Integer> consumer) {
         super(name, null);
         this.pressed = x -> this.ex.toggle(this::createBox, GuiExtensionCreator.ExtensionDirection.RIGHT);
         this.consumer = consumer;
         this.setTitle(Component.literal("#"));
      }

      public void colorChanged() {
         if (this.ex.hasExtension()) {
            this.updateCall = true;
            this.ex.get().get("hex", GuiTextfield.class).setText(GuiColorPicker.this.color.hex());
         }
      }

      protected GuiParent createBox(GuiExtensionCreator<GuiButtonContext, GuiParent> creator) {
         GuiParent parent = new GuiParent();
         GuiTextfield text = new GuiTextfield("hex").setText(GuiColorPicker.this.color.hex()).setHexOnly().setMaxStringLength(6);
         parent.add(text.setDim(42, 8));
         parent.registerEventChanged(x -> {
            if (this.updateCall) {
               this.updateCall = false;
            } else {
               this.consumer.accept(ColorUtils.fromHex(text.getText()));
            }
         });
         return parent;
      }
   }
}
