package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.guapi.api.Color;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.Vault;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.StandardEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.VaultEntityListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.VaultItemListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.StandardEditorView;
import com.github.rinorsi.cadeditor.common.EditorType;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class StandardEditorController
   extends CategoryEntryScreenController<StandardEditorModel, StandardEditorView>
   implements EditorController<StandardEditorModel, StandardEditorView> {
   public StandardEditorController(StandardEditorModel model, StandardEditorView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      EditorController.super.bind();
      this.view.addOpenNBTEditorButton(() -> this.model.changeEditor(EditorType.NBT));
      this.view.addOpenSNBTEditorButton(() -> this.model.changeEditor(EditorType.SNBT));
      if (this.model.getContext().canSaveToVault()) {
         if (this.model instanceof ItemEditorModel itemModel) {
            this.view.addLoadVaultButton(() -> this.openItemVaultSelection(itemModel));
         } else if (this.model instanceof EntityEditorModel entityModel) {
            this.view.addLoadVaultButton(() -> this.openEntityVaultSelection(entityModel));
         }
      }

      if (this.model.getContext().getTag() == null) {
         this.view.getOpenNBTEditorButton().setDisable(true);
         this.view.getOpenSNBTEditorButton().setDisable(true);
      }

      this.view.getHeaderLabel().setLabel(this.model.getContext().getTargetName());
      this.view.getTextEditorButtons().visibleProperty().bind(this.model.activeTextEditorProperty().notNull());
      this.view.setTextEditorSupplier(this.model::getActiveTextEditor);
      this.model.activeTextEditorProperty().addListener(editor -> this.view.updateTextEditorToolbar(editor));
      this.view.updateTextEditorToolbar(this.model.getActiveTextEditor());
      this.view
         .getChooseCustomColorButton()
         .onAction(
            e -> {
               e.consume();
               if (this.model.getActiveTextEditor() != null
                  && this.model.getActiveTextEditor().supportsColorFormatting()
                  && this.model.getActiveTextEditor().supportsCustomColorPicker()) {
                  ModScreenHandler.openColorSelectionScreen(
                     ColorSelectionScreenModel.Target.TEXT, Color.fromHex(this.model.getTextEditorCustomColor()), this::updateCustomColor
                  );
               }
            }
         );
      this.model
         .textEditorCustomColor()
         .addListener(
            value -> {
               this.view.getCustomColorButton().setBackgroundColor(Color.fromHex(value));
               boolean show = value != null
                  && this.model.getActiveTextEditor() != null
                  && this.model.getActiveTextEditor().supportsColorFormatting()
                  && this.model.getActiveTextEditor().supportsCustomColorPicker();
               this.view.getCustomColorButton().setVisible(show);
            }
         );
      this.view.getCustomColorButton().onAction(e -> {
         e.consume();
         this.model.getActiveTextEditor().addColorFormatting(this.model.getTextEditorCustomColor());
      });
   }

   private void updateCustomColor(String hex) {
      if (this.model.getActiveTextEditor() != null
         && this.model.getActiveTextEditor().supportsColorFormatting()
         && this.model.getActiveTextEditor().supportsCustomColorPicker()) {
         this.model.setTextEditorCustomColor(hex);
         this.model.getActiveTextEditor().addColorFormatting(hex);
      }
   }

   private void openItemVaultSelection(ItemEditorModel itemModel) {
      List<VaultItemListSelectionElementModel> elements = new ArrayList<>();
      Map<String, ItemStack> stacksById = new LinkedHashMap<>();
      List<CompoundTag> storedItems = Vault.getInstance().getItems();

      for (int i = 0; i < storedItems.size(); i++) {
         ItemStack stack = ItemStack.parseOptional(ClientUtil.registryAccess(), storedItems.get(i));
         if (!stack.isEmpty()) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cadeditor", "editor_vault_item_" + i);
            elements.add(new VaultItemListSelectionElementModel(id, stack));
            stacksById.put(id.toString(), stack.copy());
         }
      }

      if (!elements.isEmpty()) {
         ModScreenHandler.openListSelectionScreen(ModTexts.VAULT, "vault_item_editor", elements, selectedId -> {
            ItemStack chosen = stacksById.get(selectedId);
            if (chosen != null) {
               itemModel.handleStackReplaced(chosen.copy());
            }
         });
      }
   }

   private void openEntityVaultSelection(EntityEditorModel entityModel) {
      List<VaultEntityListSelectionElementModel> elements = new ArrayList<>();
      Map<String, CompoundTag> entitiesById = new LinkedHashMap<>();
      List<CompoundTag> storedEntities = Vault.getInstance().getEntities();

      for (int i = 0; i < storedEntities.size(); i++) {
         CompoundTag tag = storedEntities.get(i);
         if (tag != null && !tag.isEmpty()) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cadeditor", "editor_vault_entity_" + i);
            elements.add(new VaultEntityListSelectionElementModel(id, tag));
            entitiesById.put(id.toString(), tag.copy());
         }
      }

      if (!elements.isEmpty()) {
         ModScreenHandler.openListSelectionScreen(ModTexts.VAULT, "vault_entity_editor", elements, selectedId -> {
            CompoundTag chosen = entitiesById.get(selectedId);
            if (chosen != null) {
               entityModel.handleEntityReplaced(chosen.copy());
            }
         });
      }
   }

   @Override
   public void updateDoneButton() {
      EditorController.super.updateDoneButton();
   }
}
