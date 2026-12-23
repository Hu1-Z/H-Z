package com.github.rinorsi.cadeditor.client.screen.view.selection.color;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.Slider;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.rinorsi.cadeditor.client.screen.view.ScreenView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;

public abstract class ColorSelectionScreenView extends ScreenView {
   private Slider redSlider;
   private Slider greenSlider;
   private Slider blueSlider;
   private TextField hexField;
   private HBox exampleBox;

   @Override
   protected MutableComponent getHeaderLabelText() {
      return ModTexts.title(ModTexts.choose(ModTexts.CUSTOM_COLOR));
   }

   @Override
   protected Node createEditor() {
      return GuapiHelper.hBox(editor -> {
         editor.add(GuapiHelper.vBox(), 1);
         editor.add(GuapiHelper.vBox(center -> {
            center.add(GuapiHelper.vBox(rgb -> {
               rgb.add(GuapiHelper.hBox(labels -> {
                  labels.add(GuapiHelper.label(ModTexts.RED_COLOR), 1);
                  labels.add(GuapiHelper.label(ModTexts.GREEN_COLOR), 1);
                  labels.add(GuapiHelper.label(ModTexts.BLUE_COLOR), 1);
                  labels.spacing(4);
               }));
               rgb.add(GuapiHelper.hBox(fields -> {
                  fields.add(this.redSlider = this.colorSlider(), 1);
                  fields.add(this.greenSlider = this.colorSlider(), 1);
                  fields.add(this.blueSlider = this.colorSlider(), 1);
                  fields.spacing(4);
               }));
               rgb.fillWidth().spacing(4);
            }));
            center.add(GuapiHelper.vBox(hex -> {
               hex.add(GuapiHelper.hBox(labels -> {
                  labels.add(GuapiHelper.label(ModTexts.Literal.HEX), 1);
                  labels.add(GuapiHelper.hBox(), 1);
                  labels.add(GuapiHelper.hBox(), 1);
                  labels.spacing(4);
               }));
               hex.add(GuapiHelper.hBox(fields -> {
                  fields.add(this.hexField = GuapiHelper.textField().prefHeight(16), 1);
                  fields.add(this.createExample(), 1);
                  fields.add(this.exampleBox = GuapiHelper.hBox().prefHeight(16), 1);
                  fields.spacing(4).align(GuapiHelper.CENTER);
               }));
               hex.fillWidth().spacing(4);
            }));
            center.fillWidth().spacing(10).align(GuapiHelper.CENTER);
         }), 4);
         editor.add(GuapiHelper.vBox(), 1);
         editor.fillHeight();
      });
   }

   private Slider colorSlider() {
      return GuapiHelper.slider(0.0, 0.0, 255.0, 1.0);
   }

   protected abstract Node createExample();

   public Slider getRedSlider() {
      return this.redSlider;
   }

   public Slider getGreenSlider() {
      return this.greenSlider;
   }

   public Slider getBlueSlider() {
      return this.blueSlider;
   }

   public TextField getHexField() {
      return this.hexField;
   }

   public HBox getExampleBox() {
      return this.exampleBox;
   }
}
