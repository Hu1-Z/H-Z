package net.geforcemods.securitycraft.screen;

import net.geforcemods.securitycraft.blockentities.ReinforcedLecternBlockEntity;
import net.geforcemods.securitycraft.inventory.ReinforcedLecternMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LecternMenu;

public class ReinforcedLecternScreen extends LecternScreen {
   private final ReinforcedLecternBlockEntity be;
   private final boolean canTurnPage;

   public ReinforcedLecternScreen(LecternMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.be = ((ReinforcedLecternMenu)this.getMenu()).be;
      this.canTurnPage = this.be.isOwnedBy(Minecraft.getInstance().player) || !this.be.isPageLocked();
   }

   protected void createMenuControls() {
      if (this.be.isOwnedBy(Minecraft.getInstance().player)) {
         super.createMenuControls();
      } else {
         this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(this.width / 2 - 100, 196, 200, 20).build());
      }
   }

   public void updateButtonVisibility() {
      super.updateButtonVisibility();
      this.forwardButton.visible = this.forwardButton.visible & this.canTurnPage;
      this.backButton.visible = this.backButton.visible & this.canTurnPage;
   }

   protected void pageForward() {
      if (this.canTurnPage) {
         super.pageForward();
      }
   }

   protected void pageBack() {
      if (this.canTurnPage) {
         super.pageBack();
      }
   }
}
