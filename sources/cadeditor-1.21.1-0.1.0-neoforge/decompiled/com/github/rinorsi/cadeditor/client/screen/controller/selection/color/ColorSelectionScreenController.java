package com.github.rinorsi.cadeditor.client.screen.controller.selection.color;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.view.selection.color.ColorSelectionScreenView;

public abstract class ColorSelectionScreenController<V extends ColorSelectionScreenView> extends AbstractController<ColorSelectionScreenModel, V> {
   protected ColorSelectionScreenController(ColorSelectionScreenModel model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.view.getRedSlider().valueProperty().bindBidirectional(this.model.redValueProperty());
      this.view.getGreenSlider().valueProperty().bindBidirectional(this.model.greenValueProperty());
      this.view.getBlueSlider().valueProperty().bindBidirectional(this.model.blueValueProperty());
      this.updateHexFromRGB();
      this.view.getHexField().textProperty().bindBidirectional(this.model.hexValueProperty());
      this.model.redValueProperty().addListener(() -> this.updateColor(true));
      this.model.greenValueProperty().addListener(() -> this.updateColor(true));
      this.model.blueValueProperty().addListener(() -> this.updateColor(true));
      this.model.hexValueProperty().addListener(() -> this.updateColor(false));
      this.view.getHexField().setValidator(this::validateHexString);
      this.view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
      this.view.getDoneButton().onAction(() -> {
         this.getModel().apply();
         Guapi.getScreenHandler().hideScene();
      });
   }

   private void updateColor(boolean rgbChanged) {
      this.view.getDoneButton().setDisable(!this.view.getHexField().isValid());
      if (rgbChanged) {
         this.updateHexFromRGB();
      } else if (this.view.getHexField().isValid()) {
         this.updateRGBFromHex();
      }
   }

   private void updateHexFromRGB() {
      int red = (int)this.view.getRedSlider().getValue();
      int green = (int)this.view.getGreenSlider().getValue();
      int blue = (int)this.view.getBlueSlider().getValue();
      this.model.setHexValue(String.format("#%02x%02x%02x", red, green, blue));
      this.updateExample();
   }

   private void updateRGBFromHex() {
      String hex = this.view.getHexField().getText().substring(1);
      this.model.setRedValue(Integer.valueOf(hex.substring(0, 2), 16).intValue());
      this.model.setGreenValue(Integer.valueOf(hex.substring(2, 4), 16).intValue());
      this.model.setBlueValue(Integer.valueOf(hex.substring(4, 6), 16).intValue());
      this.updateExample();
   }

   protected void updateExample() {
      this.view
         .getExampleBox()
         .setBackgroundColor(Color.fromRGB((int)this.model.getRedValue(), (int)this.model.getGreenValue(), (int)this.model.getBlueValue()));
   }

   private boolean validateHexString(String s) {
      try {
         if (s.length() == 7 && s.startsWith("#")) {
            Integer.parseInt(s.substring(1), 16);
            return true;
         } else {
            return false;
         }
      } catch (Exception e) {
         return false;
      }
   }
}
