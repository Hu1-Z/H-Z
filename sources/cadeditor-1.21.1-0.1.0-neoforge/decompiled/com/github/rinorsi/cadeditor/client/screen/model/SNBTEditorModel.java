package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.databindings.api.StringProperty;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.context.EditorContext;
import com.github.rinorsi.cadeditor.common.ModTexts;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.TagParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SNBTEditorModel implements EditorModel {
   private static final Logger LOGGER = LogManager.getLogger();
   private final EditorContext<?> context;
   private final StringProperty valueProperty;
   private final ObservableBooleanValue validProperty;
   private final ObjectProperty<SNBTPreviewNode> previewRootProperty;
   private final IntegerProperty errorCursorProperty;

   public SNBTEditorModel(EditorContext<?> context) {
      this.context = context;
      this.valueProperty = StringProperty.create(context.getTag().toString());
      this.errorCursorProperty = IntegerProperty.create(-1);
      this.validProperty = this.valueProperty.mapToBoolean(value -> {
         try {
            TagParser.parseTag(value);
            this.errorCursorProperty.setValue(-1);
            return true;
         } catch (CommandSyntaxException e) {
            this.errorCursorProperty.setValue(e.getCursor());
            return false;
         }
      });
      this.previewRootProperty = ObjectProperty.create(SNBTPreviewNode.fromTag(context.getTag()));
      this.valueProperty.addListener(value -> this.refreshPreview());
   }

   public String getValue() {
      return this.valueProperty().getValue();
   }

   public StringProperty valueProperty() {
      return this.valueProperty;
   }

   public void setValue(String value) {
      this.valueProperty().setValue(value);
   }

   public ObjectProperty<SNBTPreviewNode> previewRootProperty() {
      return this.previewRootProperty;
   }

   public IntegerProperty errorCursorProperty() {
      return this.errorCursorProperty;
   }

   private void refreshPreview() {
      try {
         this.previewRootProperty().setValue(SNBTPreviewNode.fromTag(TagParser.parseTag(this.getValue())));
         this.errorCursorProperty.setValue(-1);
      } catch (CommandSyntaxException e) {
         this.previewRootProperty().setValue(null);
         this.errorCursorProperty.setValue(e.getCursor());
      }
   }

   @Override
   public void apply() {
      try {
         this.context.setTag(TagParser.parseTag(this.getValue()));
         this.errorCursorProperty.setValue(-1);
      } catch (CommandSyntaxException e) {
         LOGGER.error("Failed to parse SNBT payload", e);
         ClientUtil.showMessage(ModTexts.Messages.ERROR_GENERIC);
         this.errorCursorProperty.setValue(e.getCursor());
      }
   }

   @Override
   public EditorContext<?> getContext() {
      return this.context;
   }

   @Override
   public ObservableBooleanValue validProperty() {
      return this.validProperty;
   }
}
