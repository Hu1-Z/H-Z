package net.mcreator.createstuffadditions.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import net.mcreator.createstuffadditions.world.inventory.BrassDroneGUIMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class BrassDroneGUIScreen extends AbstractContainerScreen<BrassDroneGUIMenu> {
   private static final HashMap<String, Object> guistate = BrassDroneGUIMenu.guistate;
   private final Level world;
   private final Player entity;
   private static final ResourceLocation TEXTURE = ResourceLocation.parse("create_sa:textures/screens/brass_drone_gui.png");

   public BrassDroneGUIScreen(BrassDroneGUIMenu menu, Inventory inventory, Component text) {
      super(menu, inventory, text);
      this.world = inventory.player.level();
      this.entity = inventory.player;
      this.imageWidth = 176;
      this.imageHeight = 132;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.renderBackground(graphics, mouseX, mouseY, partialTicks);
      super.render(graphics, mouseX, mouseY, partialTicks);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int gx, int gy) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      graphics.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
      RenderSystem.disableBlend();
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (key == 256) {
         this.minecraft.player.closeContainer();
         return true;
      } else {
         return super.keyPressed(key, scanCode, modifiers);
      }
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, Component.translatable("gui.create_sa.brass_drone_gui.label_inventory"), 8, 40, -12632257, false);
      graphics.drawString(this.font, Component.translatable("gui.create_sa.brass_drone_gui.label_drone_module"), 8, 4, -12378112, false);
   }

   public void init() {
      super.init();
   }
}
