package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.databindings.api.ObservableList;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.Vault;
import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ItemContainerSlotEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.VaultItemListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.ItemContainerSlotEntryView;
import com.github.rinorsi.cadeditor.common.EditorType;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemContainerSlotEntryController extends EntryController<ItemContainerSlotEntryModel, ItemContainerSlotEntryView> {
   public ItemContainerSlotEntryController(ItemContainerSlotEntryModel model, ItemContainerSlotEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.setListButtonsVisible(false);
      this.view.disableDeleteButton();
      this.view.getUpButton().setVisible(false);
      this.view.getDownButton().setVisible(false);
      this.view.getSlotLabel().setLabel(this.model.getSlotLabel());
      this.model.listIndexProperty().addListener(value -> this.view.getSlotLabel().setLabel(this.model.getSlotLabel()));
      this.view.getItemView().itemProperty().bind(this.model.itemStackProperty());
      this.model.itemStackProperty().addListener(stack -> this.updateItemName());
      this.updateItemName();
      this.view.getChooseItemButton().onAction(() -> this.openItemSelection(null));
      this.view.getLoadVaultButton().onAction(this::openVaultSelection);
      this.view.getOpenEditorButton().onAction(() -> this.openEditor(EditorType.STANDARD));
      this.view.getOpenSnbtEditorButton().onAction(() -> this.openEditor(EditorType.SNBT));
      this.view.getClearButton().onAction(() -> {
         this.model.setItemStack(ItemStack.EMPTY);
         this.updateItemName();
      });
   }

   private void updateItemName() {
      ItemStack stack = this.model.getItemStack();
      MutableComponent name = stack.isEmpty() ? Component.literal("-").withStyle(style -> style.withColor(10526880)) : stack.getHoverName().copy();
      if (!stack.isEmpty() && stack.getCount() > 1) {
         name.append(Component.literal(" x" + stack.getCount()).withStyle(ChatFormatting.DARK_GRAY));
      }

      this.view.getItemNameLabel().setLabel(name);
      this.updateItemTooltip(stack);
      this.view.getOpenSnbtEditorButton().setDisable(stack.isEmpty());
   }

   private void updateItemTooltip(ItemStack stack) {
      ObservableList<Component> tooltip = this.view.getItemNameLabel().getTooltip();
      tooltip.clear();
      if (stack.isEmpty()) {
         tooltip.add(ModTexts.choose(ModTexts.ITEM).copy().withStyle(ChatFormatting.GRAY));
      } else {
         ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
         tooltip.add(Component.literal(id.toString()).withStyle(ChatFormatting.DARK_GRAY));
         tooltip.add(
            ModTexts.COUNT
               .copy()
               .withStyle(ChatFormatting.GRAY)
               .append(Component.literal(": ").withStyle(ChatFormatting.DARK_GRAY))
               .append(Component.literal(String.valueOf(stack.getCount())).withStyle(ChatFormatting.GOLD))
         );
         tooltip.add(ModTexts.OPEN_SNBT_EDITOR.copy().withStyle(ChatFormatting.GRAY));
      }
   }

   private void openItemSelection(Runnable afterSelection) {
      ModScreenHandler.openListSelectionScreen(ModTexts.ITEM, "container_slot", ClientCache.getItemSelectionItems(), selection -> {
         if (selection != null && !selection.isEmpty()) {
            try {
               ResourceLocation id = ResourceLocation.parse(selection);
               Item item = (Item)BuiltInRegistries.ITEM.get(id);
               if (item != null) {
                  this.model.setItemStack(new ItemStack(item));
                  this.updateItemName();
                  if (afterSelection != null) {
                     afterSelection.run();
                  }
               }
            } catch (Exception var5) {
            }
         }
      });
   }

   private void openEditor(EditorType type) {
      this.ensureItemStack(() -> this.openEditorNow(type));
   }

   private void openEditorNow(EditorType type) {
      ItemStack initial = this.model.getItemStack().copy();
      ItemEditorContext context = new ItemEditorContext(initial, null, false, ctx -> {
         ItemStack result = ctx.getItemStack().copy();
         this.model.setItemStack(result);
         this.updateItemName();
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

   private void openVaultSelection() {
      List<CompoundTag> storedItems = Vault.getInstance().getItems();
      if (!storedItems.isEmpty()) {
         List<VaultItemListSelectionElementModel> elements = new ArrayList<>();
         Map<String, ItemStack> stacksById = new LinkedHashMap<>();

         for (int i = 0; i < storedItems.size(); i++) {
            ItemStack stack = ItemStack.parseOptional(ClientUtil.registryAccess(), storedItems.get(i));
            if (!stack.isEmpty()) {
               ResourceLocation id = ResourceLocation.withDefaultNamespace("inventory_vault_item_" + i);
               elements.add(new VaultItemListSelectionElementModel(id, stack));
               stacksById.put(id.toString(), stack.copy());
            }
         }

         if (!elements.isEmpty()) {
            ModScreenHandler.openListSelectionScreen(ModTexts.VAULT, "vault_inventory_slot", elements, selected -> {
               ItemStack chosen = stacksById.get(selected);
               if (chosen != null) {
                  this.model.setItemStack(chosen.copy());
                  this.updateItemName();
               }
            });
         }
      }
   }
}
