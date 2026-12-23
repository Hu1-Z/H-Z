package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.databindings.api.event.ObservableListChangeEvent;
import com.github.franckyi.databindings.api.event.ObservableListChangeListener;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.UpdateLogScreenModel;
import com.github.rinorsi.cadeditor.client.screen.view.UpdateLogScreenView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.client.Minecraft;

public class UpdateLogScreenController extends AbstractController<UpdateLogScreenModel, UpdateLogScreenView> {
   private static final int DETAIL_LIST_CELL_PADDING = 8;
   private final ObservableListChangeListener<UpdateLogScreenModel.SectionLine> lineListener = this::refreshDetailList;

   public UpdateLogScreenController(UpdateLogScreenModel model, UpdateLogScreenView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.view.getIntroLabel().setLabel(GuapiHelper.EMPTY_TEXT);
      this.view.getDoneButton().setLabel(ModTexts.CLOSE);
      this.view.getCancelButton().setVisible(false);
      this.view.getDoneButton().onAction(Guapi.getScreenHandler()::hideScene);
      this.view.getMarkReadButton().onAction(() -> {
         this.model.markSelectedAsRead();
         this.updateMarkReadState();
      });
      this.view.getMarkAllReadButton().onAction(() -> {
         this.model.markAllAsRead();
         this.updateMarkReadState();
      });
      this.view.getCopyButton().onAction(() -> {
         String payload = this.model.buildClipboardText();
         if (!payload.isEmpty()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(payload);
            ClientUtil.showMessage(ModTexts.Messages.successCopyClipboard(ModTexts.UPDATE_LOG.getString()));
         }
      });
      this.view.resetVersionIndicators();
      this.view.getVersionList().getItems().setAll(this.model.getVersions());
      this.model.getVersions().addListener(event -> {
         this.view.resetVersionIndicators();
         this.view.getVersionList().getItems().setAll(this.model.getVersions());
      });
      if (!this.model.getVersions().isEmpty()) {
         this.view.getVersionList().setFocusedElement(this.model.getVersions().get(0));
         this.model.select(this.model.getVersions().get(0));
      }

      this.view.getVersionList().focusedElementProperty().addListener((oldValue, newValue) -> {
         if (newValue != null) {
            this.model.select(newValue);
         }
      });
      this.model.selectedVersionProperty().addListener((oldValue, newValue) -> {
         this.view.renderEntry(newValue);
         this.updateMarkReadState();
      });
      this.refreshDetailList(null);
      this.model.getDisplayedLines().addListener(this.lineListener);
      this.updateMarkReadState();
      this.view.getDetailList().widthProperty().addListener((oldValue, newValue) -> this.updateWrapWidth(newValue));
      this.updateWrapWidth(this.view.getDetailList().getWidth());
   }

   private void refreshDetailList(ObservableListChangeEvent<? extends UpdateLogScreenModel.SectionLine> event) {
      this.view.getDetailList().getItems().setAll(this.model.getDisplayedLines());
   }

   private void updateWrapWidth(Integer width) {
      if (width != null) {
         int padding = this.view.getDetailList().getPadding().getHorizontal();
         int available = Math.max(0, width - padding - 8);
         this.model.setWrapWidth(available);
      }
   }

   private void updateMarkReadState() {
      boolean canMark = this.model.canMarkSelectedAsRead();
      this.view.getMarkReadButton().setDisable(!canMark);
      this.view.getMarkAllReadButton().setDisable(!this.model.canMarkAllAsRead());
      boolean showBadge = this.model.hasUnread()
         && this.model.getSelectedVersion() != null
         && this.model.getSelectedVersion().version().equals(this.model.getLatestVersion());
      this.view.setUnreadBadgeVisible(showBadge);
      this.view.updateUnreadState(this.model.hasUnread(), this.model.getLatestVersion());
   }
}
