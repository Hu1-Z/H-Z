package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.OnOffSlider;
import com.mrcrayfish.furniture.refurbished.inventory.IBakingMenu;
import com.mrcrayfish.furniture.refurbished.inventory.IElectricityMenu;
import com.mrcrayfish.furniture.refurbished.inventory.IPowerSwitchMenu;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageTogglePower;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class AbstractStoveScreen<T extends AbstractContainerMenu & IElectricityMenu & IPowerSwitchMenu & IBakingMenu> extends ElectricityContainerScreen<T> {
   private static final ResourceLocation TEXTURE = Utils.resource("textures/gui/container/stove.png");
   protected OnOffSlider slider;

   public AbstractStoveScreen(T menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   protected void init() {
      super.init();
      this.initWidgets();
   }

   protected void initWidgets() {
      this.slider = (OnOffSlider)this.addRenderableWidget(
         new OnOffSlider(
            this.leftPos + this.imageWidth - 22 - 6,
            this.topPos + 5,
            Components.GUI_TOGGLE_POWER,
            btn -> Network.getPlay().sendToServer(new MessageTogglePower())
         )
      );
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.slider.setEnabled(((IPowerSwitchMenu)this.menu).isEnabled());
      super.render(graphics, mouseX, mouseY, partialTick);
      this.afterRender(graphics, mouseX, mouseY, partialTick);
   }

   protected void afterRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      super.renderBg(graphics, partialTick, mouseX, mouseY);
      graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      int offset = ((IElectricityMenu)this.menu).isPowered() && ((IPowerSwitchMenu)this.menu).isEnabled() ? (int)(Util.getMillis() / 100L) % 3 : 0;
      graphics.blit(TEXTURE, this.leftPos + 32, this.topPos + 23, 176, 16 + offset * 40, 40, 40);

      for (int i = 0; i < 3; i++) {
         int progress = ((IBakingMenu)this.menu).getBakingProgress(i);
         int totalProgress = ((IBakingMenu)this.menu).getTotalBakingProgress(i);
         if (totalProgress != 0) {
            int height = (int)Math.ceil(16.0F * ((float)progress / totalProgress));
            graphics.blit(TEXTURE, this.leftPos + 84 + i * 18, this.topPos + 36, 190, 0, 17, height);
         }
      }
   }
}
