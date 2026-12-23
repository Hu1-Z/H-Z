package noppes.npcs.client.gui.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.entity.EntityNPCInterface;

public abstract class GuiNPCInterface2 extends GuiNPCInterface {
   private ResourceLocation background = ResourceLocation.tryParse("customnpcs:textures/gui/menubg.png");
   private GuiNpcMenu menu;

   public GuiNPCInterface2(EntityNPCInterface npc) {
      this(npc, -1);
   }

   public GuiNPCInterface2(EntityNPCInterface npc, int activeMenu) {
      super(npc);
      this.imageWidth = 420;
      this.imageHeight = 200;
      this.menu = new GuiNpcMenu(this, activeMenu, npc);
   }

   @Override
   public void init() {
      super.init();
      this.menu.initGui(this.guiLeft, this.guiTop, this.imageWidth);
   }

   @Override
   public boolean mouseClicked(double i, double j, int k) {
      return !this.hasSubGui() && this.menu.mouseClicked(i, j, k) ? true : super.mouseClicked(i, j, k);
   }

   @Override
   public abstract void save();

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      if (this.drawDefaultBackground) {
         this.renderBackground(graphics, mouseX, mouseY, partialTicks);
      }

      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, this.background);
      graphics.blit(this.background, this.guiLeft, this.guiTop, 0, 0, 200, 220);
      graphics.blit(this.background, this.guiLeft + this.imageWidth - 230, this.guiTop, 26, 0, 230, 220);
      int x = mouseX;
      int y = mouseY;
      if (this.hasSubGui()) {
         y = 0;
         x = 0;
      }

      this.menu.drawElements(graphics, this.getFontRenderer(), x, y, this.minecraft, partialTicks);
      boolean bo = this.drawDefaultBackground;
      this.drawDefaultBackground = false;
      super.render(graphics, mouseX, mouseY, partialTicks);
      this.drawDefaultBackground = bo;
   }
}
