package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.screen.model.SNBTEditorModel;
import com.github.rinorsi.cadeditor.client.screen.view.SNBTEditorView;
import com.github.rinorsi.cadeditor.client.screen.widget.SyntaxHighlightingTextArea;
import com.github.rinorsi.cadeditor.common.EditorType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Objects;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import net.minecraft.nbt.TagParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SNBTEditorController extends AbstractController<SNBTEditorModel, SNBTEditorView> implements EditorController<SNBTEditorModel, SNBTEditorView> {
   private static final Logger LOGGER = LogManager.getLogger();

   public SNBTEditorController(SNBTEditorModel model, SNBTEditorView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      EditorController.super.bind();
      this.view.addOpenEditorButton(() -> this.model.changeEditor(EditorType.STANDARD));
      this.view.addOpenNBTEditorButton(() -> this.model.changeEditor(EditorType.NBT));
      this.view.getTextArea().textProperty().bindBidirectional(this.model.valueProperty());
      ((SyntaxHighlightingTextArea)this.view.getTextArea()).errorCursorProperty().bind(this.model.errorCursorProperty());
      this.view.getTextArea().setValidator(s -> {
         try {
            return TagParser.parseTag(s) != null;
         } catch (CommandSyntaxException e) {
            return false;
         }
      });
      this.view.getPreviewTree().rootItemProperty().bind(this.model.previewRootProperty());
      this.view.getPreviewTree().visibleProperty().bind(this.model.validProperty());
      this.view.getPreviewStatus().visibleProperty().bind(this.model.validProperty().not());
      this.view.getPreviewToggle().disableProperty().bind(this.model.previewRootProperty().mapToBoolean(Objects::isNull));
      this.model.previewRootProperty().addListener(root -> {
         if (root == null && this.view.getPreviewToggle().isActive()) {
            this.view.getPreviewToggle().setActive(false);
            this.view.refreshPreviewPane();
         }
      });
      this.view.getFormatButton().disableProperty().bind(this.view.getTextArea().validProperty().not());
      this.view.getFormatButton().onAction(this::format);
      this.view.getDoneButton().onAction(this.model::update);
      this.view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
   }

   private void format() {
      SnbtPrinterTagVisitor formatter = new SnbtPrinterTagVisitor("  ", 0, new ArrayList());

      try {
         this.model.setValue(formatter.visit(TagParser.parseTag(this.view.getTextArea().getText())));
      } catch (CommandSyntaxException e) {
         LOGGER.error("无法解析 NBT 标签", e);
      }
   }
}
