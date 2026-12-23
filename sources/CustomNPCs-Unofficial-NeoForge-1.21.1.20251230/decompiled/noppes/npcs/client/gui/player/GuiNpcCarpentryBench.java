package noppes.npcs.client.gui.player;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import noppes.npcs.client.CustomNpcResourceListener;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface;
import noppes.npcs.containers.ContainerCarpentryBench;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;

public class GuiNpcCarpentryBench extends GuiContainerNPCInterface<ContainerCarpentryBench> {
   private final ResourceLocation resource = new ResourceLocation("customnpcs", "textures/gui/carpentry.png");
   private ContainerCarpentryBench container;
   private GuiButtonNop button;

   public GuiNpcCarpentryBench(ContainerCarpentryBench container, Inventory inv, Component titleIn) {
      super(null, container, inv, titleIn);
      this.container = container;
      this.title = "";
      this.imageHeight = 180;
   }

   @Override
   public void init() {
      super.init();
      this.addButton(this.button = new GuiButtonNop(this, 0, this.guiLeft + 158, this.guiTop + 4, 12, 20, "..."));
   }

   @Override
   public void buttonEvent(GuiButtonNop guibutton) {
      this.setScreen(new GuiRecipes());
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
      this.button.active = RecipeController.instance != null && !RecipeController.instance.anvilRecipes.isEmpty();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, this.resource);
      int l = (this.width - this.imageWidth) / 2;
      int i1 = (this.height - this.imageHeight) / 2;
      String title = I18n.get("block.customnpcs.npccarpentybench", new Object[0]);
      graphics.blit(this.resource, l, i1, 0, 0, this.imageWidth, this.imageHeight);
      graphics.drawString(this.font, title, this.guiLeft + 4, this.guiTop + 4, CustomNpcResourceListener.DefaultTextColor, false);
      graphics.drawString(
         this.font, I18n.get("container.inventory", new Object[0]), this.guiLeft + 4, this.guiTop + 87, CustomNpcResourceListener.DefaultTextColor, false
      );
   }

   @Override
   public void save() {
   }
}
