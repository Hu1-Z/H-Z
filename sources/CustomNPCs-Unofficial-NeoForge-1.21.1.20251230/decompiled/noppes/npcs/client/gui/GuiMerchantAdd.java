package noppes.npcs.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.containers.ContainerMerchantAdd;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiWrapper;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;

@OnlyIn(Dist.CLIENT)
public class GuiMerchantAdd extends AbstractContainerScreen<ContainerMerchantAdd> implements IGuiInterface {
   public GuiMerchantAdd(ContainerMerchantAdd container, Inventory inv, Component titleIn) {
      super(container, inv, titleIn);
   }

   protected void renderBg(GuiGraphics p_283065_, float p_97788_, int p_97789_, int p_97790_) {
   }

   @Override
   public void buttonEvent(GuiButtonNop button) {
   }

   @Override
   public void save() {
   }

   @Override
   public boolean hasSubGui() {
      return false;
   }

   @Override
   public Screen getSubGui() {
      return null;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   @Override
   public Screen getParent() {
      return null;
   }

   @Override
   public void elementClicked() {
   }

   @Override
   public void subGuiClosed(Screen subgui) {
   }

   @Override
   public GuiWrapper getWrapper() {
      return null;
   }

   @Override
   public void initGui() {
      this.init();
   }
}
