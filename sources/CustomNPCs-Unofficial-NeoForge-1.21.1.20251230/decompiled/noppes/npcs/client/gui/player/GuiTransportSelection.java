package noppes.npcs.client.gui.player;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.Vector;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketPlayerTransport;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.listeners.IScrollData;
import noppes.npcs.shared.client.gui.listeners.ITopButtonListener;

public class GuiTransportSelection extends GuiNPCInterface implements ITopButtonListener, IScrollData {
   private final ResourceLocation resource = new ResourceLocation("customnpcs", "textures/gui/smallbg.png");
   protected int imageWidth = 176;
   protected int guiLeft;
   protected int guiTop;
   private GuiCustomScrollNop scroll;

   public GuiTransportSelection(EntityNPCInterface npc) {
      super(npc);
      this.drawDefaultBackground = false;
      this.title = "";
   }

   @Override
   public void init() {
      super.init();
      this.guiLeft = (this.width - this.imageWidth) / 2;
      this.guiTop = (this.height - 222) / 2;
      String name = "";
      this.addLabel(new GuiLabel(0, name, this.guiLeft + (this.imageWidth - this.font.width(name)) / 2, this.guiTop + 10));
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + 10, this.guiTop + 192, 156, 20, I18n.get("transporter.travel", new Object[0])));
      if (this.scroll == null) {
         this.scroll = new GuiCustomScrollNop(this, 0);
      }

      this.scroll.setSize(156, 165);
      this.scroll.guiLeft = this.guiLeft + 10;
      this.scroll.guiTop = this.guiTop + 20;
      this.addScroll(this.scroll);
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.renderBackground(graphics, mouseX, mouseY, partialTicks);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, this.resource);
      graphics.blit(this.resource, this.guiLeft, this.guiTop, 0, 0, 176, 222);
      super.render(graphics, mouseX, mouseY, partialTicks);
   }

   @Override
   public void buttonEvent(GuiButtonNop guibutton) {
      GuiButtonNop button = guibutton;
      String sel = this.scroll.getSelected();
      if (button.id == 0 && sel != null) {
         Packets.sendServer(new SPacketPlayerTransport(sel));
         this.close();
      }
   }

   @Override
   public boolean mouseClicked(double i, double j, int k) {
      super.mouseClicked(i, j, k);
      this.scroll.mouseClicked(i, j, k);
      return true;
   }

   @Override
   public void save() {
   }

   @Override
   public void setData(Vector<String> list, Map<String, Integer> data) {
      this.scroll.setList(list);
   }

   @Override
   public void setSelected(String selected) {
   }
}
