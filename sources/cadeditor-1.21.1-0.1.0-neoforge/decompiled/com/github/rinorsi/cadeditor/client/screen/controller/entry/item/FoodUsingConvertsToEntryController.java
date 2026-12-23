package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.Vault;
import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FoodUsingConvertsToEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.VaultItemListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.FoodUsingConvertsToEntryView;
import com.github.rinorsi.cadeditor.common.EditorType;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class FoodUsingConvertsToEntryController extends SelectionEntryController<FoodUsingConvertsToEntryModel, FoodUsingConvertsToEntryView> {
   public FoodUsingConvertsToEntryController(FoodUsingConvertsToEntryModel model, FoodUsingConvertsToEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getLoadVaultButton().onAction(this::openVaultSelection);
      this.view.getOpenEditorButton().onAction(() -> this.openEditor(EditorType.STANDARD));
      this.view.getOpenSnbtEditorButton().onAction(() -> this.openEditor(EditorType.SNBT));
      this.view.getItemPreview().itemProperty().bind(this.model.previewStackProperty());
      this.model.previewStackProperty().addListener(stack -> {
         boolean visible = stack != null && !stack.isEmpty();
         this.view.setPreviewVisible(visible);
         this.view.getOpenEditorButton().setDisable(!visible);
         this.view.getOpenSnbtEditorButton().setDisable(!visible);
      });
      this.view.setPreviewVisible(!this.model.getPreviewStack().isEmpty());
      this.view.getOpenEditorButton().setDisable(this.model.getPreviewStack().isEmpty());
      this.view.getOpenSnbtEditorButton().setDisable(this.model.getPreviewStack().isEmpty());
   }

   @Override
   protected void openSelectionScreen() {
      ModScreenHandler.openListSelectionScreen(
         this.model.getSelectionScreenTitle(),
         this.model.getValue().contains(":") ? this.model.getValue() : "minecraft:" + this.model.getValue(),
         this.model.getSelectionItems(),
         selection -> {
            if (selection != null && !selection.isEmpty()) {
               try {
                  ResourceLocation id = ResourceLocation.parse(selection);
                  Item item = (Item)BuiltInRegistries.ITEM.get(id);
                  if (item != null) {
                     this.model.useStack(new ItemStack(item));
                  }
               } catch (Exception var4) {
               }
            }
         }
      );
   }

   private void openVaultSelection() {
      List<VaultItemListSelectionElementModel> elements = new ArrayList<>();
      Map<String, ItemStack> stacksById = new LinkedHashMap<>();
      List<CompoundTag> storedItems = Vault.getInstance().getItems();

      for (int i = 0; i < storedItems.size(); i++) {
         ItemStack stack = ItemStack.parseOptional(ClientUtil.registryAccess(), storedItems.get(i));
         if (!stack.isEmpty()) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cadeditor", "food_convert_vault_item_" + i);
            elements.add(new VaultItemListSelectionElementModel(id, stack));
            stacksById.put(id.toString(), stack.copy());
         }
      }

      if (!elements.isEmpty()) {
         ModScreenHandler.openListSelectionScreen(ModTexts.VAULT, "vault_item_food_convert", elements, selectedId -> {
            ItemStack chosen = stacksById.get(selectedId);
            if (chosen != null) {
               this.model.useStack(chosen.copy());
            }
         });
      }
   }

   private void openEditor(EditorType type) {
      this.ensureStackReady(() -> this.openEditorNow(type));
   }

   private void ensureStackReady(Runnable action) {
      if (!this.model.getPreviewStack().isEmpty()) {
         action.run();
      } else {
         this.openSelectionScreenWithCallback(action);
      }
   }

   private void openSelectionScreenWithCallback(Runnable afterSelection) {
      ModScreenHandler.openListSelectionScreen(
         this.model.getSelectionScreenTitle(),
         this.model.getValue().contains(":") ? this.model.getValue() : "minecraft:" + this.model.getValue(),
         this.model.getSelectionItems(),
         selection -> {
            if (selection != null && !selection.isEmpty()) {
               try {
                  ResourceLocation id = ResourceLocation.parse(selection);
                  Item item = (Item)BuiltInRegistries.ITEM.get(id);
                  if (item != null) {
                     this.model.useStack(new ItemStack(item));
                     if (afterSelection != null) {
                        afterSelection.run();
                     }
                  }
               } catch (Exception var5) {
               }
            }
         }
      );
   }

   private void openEditorNow(EditorType type) {
      Optional<ItemStack> editable = this.model.getEditableStack();
      ItemStack stack = editable.<ItemStack>map(ItemStack::copy).orElse(ItemStack.EMPTY);
      if (!stack.isEmpty()) {
         ItemEditorContext context = new ItemEditorContext(stack, null, false, ctx -> {
            ItemStack result = ctx.getItemStack().copy();
            this.model.useStack(result);
         });
         ModScreenHandler.openEditor(type, context);
      }
   }
}
