package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.util.Predicates;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.PotionEffectEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

public class PotionEffectEntryController extends SelectionEntryController<PotionEffectEntryModel, PotionEffectEntryView> {
   private final DecimalFormat secondsFormat = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

   public PotionEffectEntryController(PotionEffectEntryModel model, PotionEffectEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.updateAmplifierView();
      this.updateDurationView();
      this.view.getAmbientBox().checkedProperty().bindBidirectional(this.model.ambientProperty());
      this.view.getShowParticlesBox().checkedProperty().bindBidirectional(this.model.showParticlesProperty());
      this.view.getShowIconBox().checkedProperty().bindBidirectional(this.model.showIconProperty());
      this.view.getDurationUnitToggle().activeProperty().bindBidirectional(this.model.useSecondsProperty());
      this.view.getDurationUnitToggle().activeProperty().addListener(this::updateDurationUnit);
      this.view.getAmplifierField().textProperty().addListener(value -> {
         if (this.view.getAmplifierField().isValid()) {
            this.model.setAmplifier(Integer.parseInt(value));
         }
      });
      this.model.amplifierProperty().addListener(this::updateAmplifierView);
      this.view.getDurationField().textProperty().addListener(value -> {
         if (this.view.getDurationField().isValid()) {
            if (this.model.isUseSeconds()) {
               this.model.setDuration(this.secondsToTicks(Double.parseDouble(value)));
            } else {
               this.model.setDuration(Integer.parseInt(value));
            }
         }
      });
      this.model.durationProperty().addListener(this::updateDurationView);
      this.view.getAmplifierField().validProperty().addListener(this::updateValidity);
      this.view.getDurationField().validProperty().addListener(this::updateValidity);
      this.model.valueProperty().addListener(this::updatePreview);
      this.updateDurationUnit();
      this.updatePreview(this.model.getValue());
   }

   private void updateValidity() {
      this.model.setValid(this.view.getAmplifierField().isValid() && this.view.getDurationField().isValid());
   }

   private void updateAmplifierView() {
      this.view.getAmplifierField().setText(Integer.toString(this.model.getAmplifier()));
   }

   private void updateDurationView() {
      if (this.model.isUseSeconds()) {
         this.view.getDurationField().setText(this.secondsFormat.format(this.model.getDuration() / 20.0));
      } else {
         this.view.getDurationField().setText(Integer.toString(this.model.getDuration()));
      }
   }

   private void updateDurationUnit() {
      this.view.getDurationUnitToggle().setLabel(this.model.isUseSeconds() ? ModTexts.SECONDS : ModTexts.TICKS);
      this.updateDurationValidator();
      this.updateDurationView();
   }

   private void updateDurationValidator() {
      if (this.model.isUseSeconds()) {
         this.view.getDurationField().setValidator(value -> {
            try {
               return Double.parseDouble(value) > 0.0;
            } catch (NumberFormatException e) {
               return false;
            }
         });
      } else {
         this.view.getDurationField().setValidator(Predicates.range(1, Integer.MAX_VALUE));
      }
   }

   private int secondsToTicks(double seconds) {
      return Math.max(1, (int)Math.round(seconds * 20.0));
   }

   private void updatePreview(String value) {
      ResourceLocation id = this.parseResourceLocation(value);
      if (id == null) {
         this.view.setPreviewVisible(false);
      } else {
         ClientCache.findEffectSelectionItem(id).ifPresentOrElse(effect -> {
            this.view.getPreviewSpriteView().setSpriteFactory(effect.getSpriteFactory());
            this.view.getPreviewLabel().setLabel(GuapiHelper.translated(effect.getName()).withStyle(ChatFormatting.GRAY));
            this.view.setPreviewVisible(true);
         }, () -> this.view.setPreviewVisible(false));
      }
   }
}
