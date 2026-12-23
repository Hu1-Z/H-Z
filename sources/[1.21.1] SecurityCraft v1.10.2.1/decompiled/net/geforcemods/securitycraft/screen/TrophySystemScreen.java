package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity;
import net.geforcemods.securitycraft.inventory.TrophySystemMenu;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.screen.components.ToggleScrollList;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;

public class TrophySystemScreen extends AbstractContainerScreen<TrophySystemMenu> {
   private static final ResourceLocation GUI_TEXTURE = SecurityCraft.resLoc("textures/gui/container/trophy_system.png");
   private static final ResourceLocation LENS_SLOT = SecurityCraft.resLoc("slot/lens");
   public final Component scrollListTitle;
   public final Component smartModuleTooltip;
   private final boolean hasSmartModule;
   private final boolean hasRedstoneModule;
   private final TrophySystemBlockEntity be;
   private ToggleScrollList<EntityType<?>> scrollList;

   public TrophySystemScreen(TrophySystemMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageHeight = 248;
      this.be = menu.be;
      this.hasSmartModule = this.be.isModuleEnabled(ModuleType.SMART);
      this.hasRedstoneModule = this.be.isModuleEnabled(ModuleType.REDSTONE);
      this.scrollListTitle = Utils.localize("gui.securitycraft:trophy_system.targetableProjectiles");
      this.smartModuleTooltip = this.hasSmartModule
         ? Utils.localize("gui.securitycraft:trophy_system.toggle")
         : Utils.localize("gui.securitycraft:trophy_system.moduleRequired");
   }

   protected void init() {
      super.init();
      this.inventoryLabelY = this.imageHeight - 94;
      this.titleLabelX = this.imageWidth / 2 - this.font.width(this.title) / 2;
      this.scrollList = (ToggleScrollList<EntityType<?>>)this.addRenderableWidget(
         new ToggleScrollList<EntityType<?>>(
            this.be, this.hasSmartModule, this.hasRedstoneModule, this.minecraft, this.imageWidth - 24, 106, this.topPos + 40, this.leftPos + 12
         )
      );
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.minecraft.player.isSpectator() ? false : super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      return this.scrollList != null && this.scrollList.mouseDragged(mouseX, mouseY, button, dragX, dragY)
         ? true
         : super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
      guiGraphics.blit(GUI_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      if (this.be.getLensContainer().getItem(0).isEmpty()) {
         guiGraphics.blitSprite(LENS_SLOT, this.leftPos + 154, this.topPos + 6, 16, 16);
      }
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
      ClientUtils.renderModuleInfo(
         guiGraphics, this.font, ModuleType.SMART, this.smartModuleTooltip, this.hasSmartModule, this.leftPos + 5, this.topPos + 5, mouseX, mouseY
      );
   }

   public void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      super.renderLabels(guiGraphics, mouseX, mouseY);
      guiGraphics.drawString(this.font, this.scrollListTitle, this.imageWidth / 2 - this.font.width(this.scrollListTitle) / 2, 31, 4210752, false);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
