package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.guapi.api.mvc.Controller;
import com.github.rinorsi.cadeditor.client.screen.model.EditorModel;
import com.github.rinorsi.cadeditor.client.screen.view.ScreenView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.network.chat.Component;

public interface EditorController<M extends EditorModel, V extends ScreenView> extends Controller<M, V> {
   @Override
   default void bind() {
      this.getModel().validProperty().addListener(this::updateDoneButton);
      this.getView().getSaveButton().setVisible(true);
      this.getView().getSaveButton().onAction(this.getModel()::save);
      this.getView().addCopyCommandButton(this.getModel().getContext().getCommandTooltip(), this.getModel().getContext().getCommandName());
      this.getView().getCopyCommandButton().setActive(this.getModel().getContext().isCopyCommand());
      this.getView().getCopyCommandButton().activeProperty().addListener(this.getModel().getContext()::setCopyCommand);
      this.getView().getCopyCommandButton().activeProperty().addListener(this::updateDoneButton);
      if (this.getModel().getContext().canSaveToVault()) {
         this.getView().addSaveVaultButton(this.getModel().getContext().getTargetName());
         this.getView().getSaveVaultButton().setActive(this.getModel().getContext().isSaveToVault());
         this.getView().getSaveVaultButton().activeProperty().addListener(this.getModel().getContext()::setSaveToVault);
         this.getView().getSaveVaultButton().activeProperty().addListener(this::updateDoneButton);
      }

      this.updateDoneButton();
   }

   default void updateDoneButton() {
      if (this.getModel().getContext().hasPermission()) {
         this.getView().getDoneButton().setDisable(!this.getModel().isValid());
         this.getView().getSaveButton().setDisable(!this.getModel().isValid());
         if (this.getModel().isValid()) {
            this.getView().getDoneButton().getTooltip().clear();
            this.getView().getSaveButton().getTooltip().clear();
         } else {
            this.getView().getDoneButton().getTooltip().setAll(ModTexts.FIX_ERRORS);
            this.getView().getSaveButton().getTooltip().setAll(ModTexts.FIX_ERRORS);
         }
      } else {
         boolean disable = true;
         Component tooltip = null;
         Component label;
         if (!this.getModel().getContext().isSaveToVault() && !this.getModel().getContext().isCopyCommand()) {
            label = ModTexts.DONE;
            tooltip = this.getModel().getContext().getErrorTooltip();
         } else {
            label = this.getModel().getContext().isSaveToVault() ? ModTexts.SAVE_VAULT_GREEN : ModTexts.COPY_COMMAND_GREEN;
            if (this.getModel().isValid()) {
               disable = false;
            } else {
               tooltip = ModTexts.FIX_ERRORS;
            }
         }

         this.getView().getDoneButton().setDisable(disable);
         this.getView().getDoneButton().setLabel(label);
         this.getView().getSaveButton().setDisable(true);
         if (tooltip == null) {
            this.getView().getSaveButton().getTooltip().clear();
         } else {
            this.getView().getSaveButton().getTooltip().setAll(tooltip);
         }

         if (tooltip == null) {
            this.getView().getDoneButton().getTooltip().clear();
         } else {
            this.getView().getDoneButton().getTooltip().setAll(tooltip);
         }
      }
   }
}
