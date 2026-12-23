package com.github.rinorsi.cadeditor.client.screen.controller.entry.vault;

import com.github.franckyi.guapi.api.Guapi;
import com.github.rinorsi.cadeditor.client.ClientContext;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.logic.ClientVaultActionLogic;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.vault.VaultItemEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.vault.VaultItemEntryView;
import com.github.rinorsi.cadeditor.common.CommonUtil;
import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.item.ItemStack;

public class VaultItemEntryController extends EntryController<VaultItemEntryModel, VaultItemEntryView> {
   public VaultItemEntryController(VaultItemEntryModel model, VaultItemEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getItemView().itemProperty().bind(this.model.itemStackProperty());
      this.view.getLabel().labelProperty().bind(this.model.itemStackProperty().map(ItemStack::getHoverName));
      this.view.getButtonBox().getChildren().remove(this.view.getResetButton());
      this.view.getGiveItemButton().setDisable(!Minecraft.getInstance().player.isCreative() && !ClientContext.isModInstalledOnServer());
      this.view.getGiveItemButton().onAction(() -> {
         int slot = ClientUtil.findSlot(this.model.getItemStack());
         if (Minecraft.getInstance().player.isCreative()) {
            Minecraft.getInstance().player.connection.send(new ServerboundSetCreativeModeSlotPacket(slot, this.model.getItemStack()));
            CommonUtil.showVaultItemGiveSuccess(Minecraft.getInstance().player);
         } else {
            if (!ClientContext.isModInstalledOnServer()) {
               return;
            }

            ClientVaultActionLogic.giveVaultItem(slot, this.model.getItemStack());
         }

         Guapi.getScreenHandler().hideScene();
      });
      this.view.getOpenEditorButton().onAction(() -> this.openEditor(EditorType.STANDARD));
      this.view.getOpenNBTEditorButton().onAction(() -> this.openEditor(EditorType.NBT));
      this.view.getOpenSNBTEditorButton().onAction(() -> this.openEditor(EditorType.SNBT));
   }

   private void openEditor(EditorType editorType) {
      ModScreenHandler.openEditor(
         editorType, new ItemEditorContext(this.model.getItemStack(), null, false, context -> this.model.setItemStack(context.getItemStack()))
      );
   }
}
