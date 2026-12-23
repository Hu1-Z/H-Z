package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.Vault;
import com.github.rinorsi.cadeditor.client.context.EntityEditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntityEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.VaultEntityListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntityEntryView;
import com.github.rinorsi.cadeditor.common.EditorType;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

public class EntityEntryController extends ValueEntryController<EntityEntryModel, EntityEntryView> {
   private static final MutableComponent EMPTY_ENTITY_LABEL = GuapiHelper.text("-").withStyle(ChatFormatting.DARK_GRAY);

   public EntityEntryController(EntityEntryModel model, EntityEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getEntityField().setPlaceholder(ModTexts.ENTITY);
      this.view.getEntityField().setValidator(value -> value != null && !value.isEmpty() ? ClientUtil.parseResourceLocation(value) != null : false);
      this.view.getEntityField().getSuggestions().setAll(ClientCache.getEntitySuggestions());
      this.view.getEntityField().textProperty().addListener(this::onEntityChanged);
      this.model.entityIdProperty().addListener(value -> {
         String text = this.view.getEntityField().getText();
         if (!Objects.equals(text, value)) {
            this.view.getEntityField().setText(value);
         }
      });
      this.model.entityTypeProperty().addListener(type -> this.updateEntityPreview());
      String initial = this.model.getEntityId();
      this.view.getEntityField().setText(initial == null ? "" : initial);
      this.view.getEntityField().validProperty().addListener(valid -> {
         if (!valid) {
            this.model.setValid(false);
            this.view.getEntityField().getTooltip().setAll(ModTexts.Messages.errorNoTargetFound(ModTexts.ENTITY));
         } else {
            this.view.getEntityField().getTooltip().clear();
         }

         this.updateEntityPreview();
      });
      this.view.getSelectEntityButton().getTooltip().add(ModTexts.choose(ModTexts.ENTITY));
      this.view.getSelectEntityButton().onAction(this::openSelectionScreen);
      this.view.getLoadVaultButton().onAction(this::openVaultSelection);
      this.view.getOpenEditorButton().onAction(() -> this.openEditor(EditorType.STANDARD));
      this.view.getOpenNbtEditorButton().onAction(() -> this.openEditor(EditorType.NBT));
      this.view.getOpenSnbtEditorButton().onAction(() -> this.openEditor(EditorType.SNBT));
      this.updateEntityPreview();
   }

   private void onEntityChanged(String value) {
      if (this.view.getEntityField().isValid()) {
         this.model.setEntityId(value);
      } else {
         this.model.setValid(false);
      }
   }

   private void updateEntityPreview() {
      EntityType<?> entityType = this.model.getEntityType();
      if (entityType != null) {
         this.view.getEntityNameLabel().setLabel(entityType.getDescription().copy().withStyle(ChatFormatting.GRAY));
         this.view.getEntityIconView().setItem(this.createIcon(entityType));
      } else {
         this.view.getEntityNameLabel().setLabel(EMPTY_ENTITY_LABEL);
         this.view.getEntityIconView().setItem(ItemStack.EMPTY);
      }
   }

   private ItemStack createIcon(EntityType<?> type) {
      SpawnEggItem egg = SpawnEggItem.byId(type);
      return egg != null ? new ItemStack(egg) : ItemStack.EMPTY;
   }

   private void openSelectionScreen() {
      String current = this.view.getEntityField().getText();
      ResourceLocation location = ClientUtil.parseResourceLocation(current);
      String normalized = location != null ? location.toString() : current;
      ModScreenHandler.openListSelectionScreen(ModTexts.ENTITY, normalized, ClientCache.getEntitySelectionItems(), this.model::setEntityId);
   }

   private void openVaultSelection() {
      List<VaultEntityListSelectionElementModel> elements = new ArrayList<>();
      Map<String, CompoundTag> entitiesById = new LinkedHashMap<>();
      List<CompoundTag> storedEntities = Vault.getInstance().getEntities();

      for (int i = 0; i < storedEntities.size(); i++) {
         CompoundTag tag = storedEntities.get(i);
         if (tag != null && !tag.isEmpty()) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cadeditor", "entity_entry_vault_entity_" + i);
            elements.add(new VaultEntityListSelectionElementModel(id, tag));
            entitiesById.put(id.toString(), tag.copy());
         }
      }

      if (!elements.isEmpty()) {
         ModScreenHandler.openListSelectionScreen(ModTexts.VAULT, "vault_entity_entry", elements, selectedId -> {
            CompoundTag chosen = entitiesById.get(selectedId);
            if (chosen != null) {
               this.model.setValue(chosen.copy());
            }
         });
      }
   }

   private void openEditor(EditorType editorType) {
      ModScreenHandler.openEditor(editorType, new EntityEditorContext(this.model.copyValue(), null, false, context -> this.model.setValue(context.getTag())));
   }
}
