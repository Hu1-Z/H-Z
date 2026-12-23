package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.SpriteView;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.ToggleButton;
import com.github.franckyi.guapi.api.node.builder.HBoxBuilder;
import com.github.franckyi.guapi.api.util.Predicates;
import com.github.rinorsi.cadeditor.client.screen.view.entry.SelectionEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class PotionEffectEntryView extends SelectionEntryView {
   private TextField amplifierField;
   private TextField durationField;
   private CheckBox ambientBox;
   private CheckBox showParticlesBox;
   private CheckBox showIconBox;
   private ToggleButton durationUnitToggle;
   private SpriteView previewSpriteView;
   private Label previewLabel;
   private HBox previewBox;

   @Override
   public void build() {
      super.build();
      this.getTextField().setPlaceholder(ModTexts.EFFECT);
      this.previewBox = GuapiHelper.hBox(preview -> {
         preview.add(this.previewSpriteView = GuapiHelper.spriteView(sprite -> sprite.imageWidth(18).imageHeight(18)));
         preview.add(this.previewLabel = GuapiHelper.label().prefHeight(16));
         preview.align(GuapiHelper.CENTER_LEFT).spacing(4);
      });
      this.setPreview(this.previewBox);
      this.setPreviewVisible(false);
   }

   @Override
   protected Node createLabeledContent() {
      return GuapiHelper.vBox(
         root -> {
            root.add(super.createLabeledContent());
            root.add(
               GuapiHelper.hBox(
                  bottom -> {
                     this.addExtraBottomInputsBeforeAmplifier(bottom);
                     bottom.add(
                        this.amplifierField = GuapiHelper.textField()
                           .prefHeight(16)
                           .validator(Predicates.range(0, Integer.MAX_VALUE))
                           .tooltip(ModTexts.AMPLIFIER),
                        1
                     );
                     bottom.add(
                        this.durationField = GuapiHelper.textField()
                           .prefHeight(16)
                           .validator(Predicates.range(1, Integer.MAX_VALUE))
                           .tooltip(ModTexts.DURATION),
                        1
                     );
                     this.addExtraBottomInputsBeforeUnitToggle(bottom);
                     bottom.add(this.durationUnitToggle = GuapiHelper.toggleButton(ModTexts.TICKS).prefHeight(16).prefWidth(44));
                     this.addExtraBottomInputs(bottom);
                     bottom.add(GuapiHelper.hBox(boxes -> {
                        boxes.add(this.ambientBox = GuapiHelper.checkBox().tooltip(ModTexts.AMBIENT));
                        boxes.add(this.showParticlesBox = GuapiHelper.checkBox().tooltip(ModTexts.SHOW_PARTICLES));
                        boxes.add(this.showIconBox = GuapiHelper.checkBox().tooltip(ModTexts.SHOW_ICON));
                        boxes.spacing(5);
                     }));
                     bottom.spacing(5);
                  }
               )
            );
            root.spacing(5).fillWidth();
         }
      );
   }

   protected void addExtraBottomInputsBeforeAmplifier(HBoxBuilder bottom) {
   }

   protected void addExtraBottomInputsBeforeUnitToggle(HBoxBuilder bottom) {
   }

   protected void addExtraBottomInputs(HBoxBuilder bottom) {
   }

   public TextField getAmplifierField() {
      return this.amplifierField;
   }

   public TextField getDurationField() {
      return this.durationField;
   }

   public CheckBox getAmbientBox() {
      return this.ambientBox;
   }

   public CheckBox getShowParticlesBox() {
      return this.showParticlesBox;
   }

   public CheckBox getShowIconBox() {
      return this.showIconBox;
   }

   public ToggleButton getDurationUnitToggle() {
      return this.durationUnitToggle;
   }

   public SpriteView getPreviewSpriteView() {
      return this.previewSpriteView;
   }

   public Label getPreviewLabel() {
      return this.previewLabel;
   }

   public HBox getPreviewBox() {
      return this.previewBox;
   }
}
