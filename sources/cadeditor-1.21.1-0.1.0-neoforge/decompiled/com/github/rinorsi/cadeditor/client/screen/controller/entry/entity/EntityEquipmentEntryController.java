package com.github.rinorsi.cadeditor.client.screen.controller.entry.entity;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.Vault;
import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.EntityEquipmentEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.VaultItemListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.entity.EntityEquipmentEntryView;
import com.github.rinorsi.cadeditor.common.EditorType;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class EntityEquipmentEntryController extends EntryController<EntityEquipmentEntryModel, EntityEquipmentEntryView> {
   private boolean placeholder;

   public EntityEquipmentEntryController(EntityEquipmentEntryModel model, EntityEquipmentEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.setListButtonsVisible(false);
      this.view.disableDeleteButton();
      this.view.getUpButton().setVisible(false);
      this.view.getDownButton().setVisible(false);
      this.view.getChooseItemButton().onAction(() -> this.openItemSelection(null));
      this.view.getLoadVaultButton().onAction(this::openVaultSelection);
      this.view.getChooseItemButton().setDisable(false);
      this.view.getSlotLabel().setLabel(this.model.getSlotLabel());
      this.view.getItemView().itemProperty().bind(this.model.itemStackProperty());
      this.model.itemStackProperty().addListener(stack -> this.updateItemName());
      this.updateItemName();
      this.view.getDropChanceField().setValidator(this.model::isDropChanceTextValid);
      this.view.getDropChanceField().setText(this.model.formatDropChance());
      this.view.getDropChanceField().textProperty().addListener(value -> {
         if (!this.view.getDropChanceField().isValid()) {
            this.model.setValid(false);
         } else {
            if (!Objects.equals(value, this.model.formatDropChance())) {
               this.model.setDropChanceFromText(value);
            }
         }
      });
      this.model.dropChanceProperty().addListener(value -> {
         String formatted = this.model.formatDropChance();
         if (!Objects.equals(formatted, this.view.getDropChanceField().getText())) {
            this.view.getDropChanceField().setText(formatted);
         }
      });
      this.view.getDropChanceField().validProperty().addListener(this.model::setValid);
      this.view.getDropChanceField().onKeyPress(event -> {
         if (!event.isConsumed()) {
            int key = event.getKeyCode();
            if (key == 265 || key == 264) {
               String text = this.view.getDropChanceField().getText();
               if (this.model.isDropChanceTextValid(text)) {
                  float current = Float.parseFloat(text);
                  float step = 0.05F;
                  if (event.isShiftKeyDown()) {
                     step = 0.1F;
                  } else if (event.isControlKeyDown()) {
                     step = 0.01F;
                  }

                  if (key == 264) {
                     step = -step;
                  }

                  float next = Math.max(0.0F, Math.min(1.0F, current + step));
                  if (!(Math.abs(next - current) < 1.0E-4F)) {
                     this.model.setDropChance(next);
                     event.consume();
                  }
               }
            }
         }
      });
      this.view.getOpenEditorButton().onAction(() -> this.openEditor(EditorType.STANDARD));
      this.view.getOpenSnbtEditorButton().onAction(() -> this.openEditor(EditorType.SNBT));
      this.view.getClearButton().onAction(() -> {
         this.placeholder = false;
         this.model.setItemStack(ItemStack.EMPTY);
      });
   }

   private void updateItemName() {
      ItemStack stack = this.model.getItemStack();
      Component name = stack.isEmpty() ? Component.literal("-").withStyle(style -> style.withColor(10526880)) : stack.getHoverName().copy();
      this.view.getItemNameLabel().setLabel(name);
      boolean empty = stack.isEmpty();
      this.view.getOpenSnbtEditorButton().setDisable(empty);
   }

   private void openEditor(EditorType type) {
      if (this.model.getItemStack().isEmpty()) {
         this.placeholder = true;
         this.model.setItemStack(new ItemStack(Items.STICK));
         this.openEditorNow(type);
      } else {
         this.placeholder = false;
         this.ensureItemStack(() -> this.openEditorNow(type));
      }
   }

   private void openEditorNow(EditorType type) {
      ItemStack initial = this.model.getItemStack().copy();
      ItemEditorContext context = new ItemEditorContext(initial, null, false, ctx -> {
         ItemStack result = ctx.getItemStack().copy();
         this.model.setItemStack(result);
         if (this.placeholder) {
            if (result.is(Items.STICK)) {
               this.model.setItemStack(ItemStack.EMPTY);
            }

            this.placeholder = false;
         }

         this.placeholder = false;
      });
      ModScreenHandler.openEditor(type, context);
   }

   private void ensureItemStack(Runnable onReady) {
      if (!this.model.getItemStack().isEmpty()) {
         onReady.run();
      } else {
         this.openItemSelection(onReady);
      }
   }

   private void openItemSelection(Runnable afterSelection) {
      ModScreenHandler.openListSelectionScreen(ModTexts.ITEM, "equipment", ClientCache.getItemSelectionItems(), selection -> {
         if (selection != null && !selection.isEmpty()) {
            try {
               ResourceLocation id = ResourceLocation.parse(selection);
               Item item = (Item)BuiltInRegistries.ITEM.get(id);
               if (item != null) {
                  this.model.setItemStack(new ItemStack(item));
                  this.placeholder = false;
                  if (afterSelection != null) {
                     afterSelection.run();
                  }
               }
            } catch (Exception var5) {
            }
         }
      });
   }

   private void openVaultSelection() {
      List<VaultItemListSelectionElementModel> elements = new ArrayList<>();
      Map<String, ItemStack> stacksById = new LinkedHashMap<>();
      List<CompoundTag> storedItems = Vault.getInstance().getItems();

      for (int i = 0; i < storedItems.size(); i++) {
         ItemStack stack = ItemStack.parseOptional(ClientUtil.registryAccess(), storedItems.get(i));
         if (!stack.isEmpty()) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cadeditor", "equipment_vault_item_" + i);
            elements.add(new VaultItemListSelectionElementModel(id, stack));
            stacksById.put(id.toString(), stack.copy());
         }
      }

      if (!elements.isEmpty()) {
         ModScreenHandler.openListSelectionScreen(ModTexts.VAULT, "vault_item_equipment", elements, selectedId -> {
            ItemStack chosen = stacksById.get(selectedId);
            if (chosen != null) {
               this.model.setItemStack(chosen.copy());
               this.placeholder = false;
            }
         });
      }
   }
}
