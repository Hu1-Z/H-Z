package noppes.npcs.client.gui.custom;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.api.wrapper.gui.CustomGuiTexturedRectWrapper;
import noppes.npcs.api.wrapper.gui.CustomGuiWrapper;
import noppes.npcs.client.gui.custom.components.CustomGuiTexturedRect;
import noppes.npcs.client.gui.custom.interfaces.IGuiComponent;
import noppes.npcs.client.gui.util.GuiTooltipUtils;
import noppes.npcs.containers.ContainerCustomGui;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketCustomGuiSubGuiClosed;
import noppes.npcs.shared.client.gui.listeners.IGuiData;
import org.joml.Matrix4fStack;

public class GuiCustom extends AbstractContainerScreen<ContainerCustomGui> implements IGuiData {
   protected CustomGuiTexturedRect background;
   public CustomGuiWrapper guiWrapper;
   public List<Component> hoverText;
   protected GuiCustomComponents components = new GuiCustomComponents();
   protected GuiCustomScrollingPanel scrollingPanel = new GuiCustomScrollingPanel();
   public GuiCustom subgui = null;
   public GuiCustom parent = null;
   public Inventory inv;
   public GuiCustom.InitCallback initCallback;

   public GuiCustom(ContainerCustomGui container, Inventory inv, Component titleIn) {
      super(container, inv, titleIn);
      this.inv = inv;
   }

   public void init() {
      super.init();
      if (this.guiWrapper != null) {
         this.scrollingPanel.setComponents(this, this.guiWrapper.getScrollingPanel());
         this.components.setComponents(this, this.guiWrapper);
      }

      if (this.initCallback != null) {
         this.initCallback.init();
      }

      if (this.subgui != null) {
         this.subgui.init();
      }
   }

   public void containerTick() {
      if (this.subgui != null) {
         this.subgui.containerTick();
      } else {
         this.components.containerTick();
         this.scrollingPanel.containerTick();
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.hoverText = null;
      PoseStack matrixStack = graphics.pose();
      this.renderBackground(graphics, mouseX, mouseY, partialTicks);
      Matrix4fStack posestack = RenderSystem.getModelViewStack();
      posestack.pushMatrix();
      posestack.translate(this.leftPos, this.topPos, 0.0F);
      RenderSystem.applyModelViewMatrix();
      matrixStack.pushPose();
      if (this.background != null) {
         this.background.onRender(graphics, mouseX, mouseY, partialTicks);
      }

      this.components.render(graphics, mouseX - this.leftPos, mouseY - this.topPos, partialTicks);
      this.scrollingPanel.render(graphics, mouseX - this.leftPos, mouseY - this.topPos, partialTicks);
      if (this.hoverText != null && !this.hoverText.isEmpty() && this.subgui == null) {
         GuiTooltipUtils.renderTooltip(graphics, this.font, this.hoverText, Optional.empty(), mouseX - this.leftPos, mouseY - this.topPos);
      }

      posestack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      super.render(graphics, mouseX, mouseY, partialTicks);
      if (this.subgui == null) {
         this.renderTooltip(graphics, mouseX, mouseY);
      }

      matrixStack.popPose();
      if (this.subgui != null) {
         matrixStack.pushPose();
         posestack.pushMatrix();
         posestack.translate(0.0F, 0.0F, 40.0F);
         RenderSystem.applyModelViewMatrix();
         matrixStack.translate(0.0F, 0.0F, 40.0F);
         this.subgui.render(graphics, mouseX, mouseY, partialTicks);
         matrixStack.popPose();
         posestack.popMatrix();
         RenderSystem.applyModelViewMatrix();
      }
   }

   protected void renderBg(GuiGraphics p_283065_, float p_97788_, int p_97789_, int p_97790_) {
   }

   protected void renderLabels(GuiGraphics p_281635_, int p_282681_, int p_283686_) {
   }

   public boolean charTyped(char typedChar, int keyCode) {
      if (this.subgui != null) {
         return this.subgui.charTyped(typedChar, keyCode);
      } else if (this.components.charTyped(typedChar, keyCode)) {
         return true;
      } else {
         return this.scrollingPanel.charTyped(typedChar, keyCode) ? true : super.charTyped(typedChar, keyCode);
      }
   }

   public boolean keyPressed(int key, int p_keyPressed_2_, int p_keyPressed_3_) {
      if (this.subgui != null) {
         return this.subgui.keyPressed(key, p_keyPressed_2_, p_keyPressed_3_);
      } else if (this.components.keyPressed(key, p_keyPressed_2_, p_keyPressed_3_)) {
         return true;
      } else {
         return this.scrollingPanel.keyPressed(key, p_keyPressed_2_, p_keyPressed_3_) ? true : super.keyPressed(key, p_keyPressed_2_, p_keyPressed_3_);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (this.subgui != null) {
         return this.subgui.mouseClicked(mouseX, mouseY, mouseButton);
      } else if (this.components.mouseClicked(mouseX - this.leftPos, mouseY - this.topPos, mouseButton)) {
         return true;
      } else {
         return this.scrollingPanel.mouseClicked(mouseX - this.leftPos, mouseY - this.topPos, mouseButton)
            ? true
            : super.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double mouseScrolled, double arg4) {
      if (this.subgui != null) {
         return this.subgui.mouseScrolled(mouseX, mouseY, mouseScrolled, arg4);
      } else {
         return super.mouseScrolled(mouseX, mouseY, mouseScrolled, arg4)
            ? true
            : this.scrollingPanel.mouseScrolled(mouseX - this.leftPos, mouseY - this.topPos, mouseScrolled);
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double dx, double dy) {
      if (this.subgui != null) {
         return this.subgui.mouseDragged(mouseX, mouseY, mouseButton, dx, dy);
      } else if (this.components.mouseDragged(mouseX - this.leftPos, mouseY - this.topPos, mouseButton, dx, dy)) {
         return true;
      } else {
         return this.scrollingPanel.mouseDragged(mouseX - this.leftPos, mouseY - this.topPos, mouseButton, dx, dy)
            ? true
            : super.mouseDragged(mouseX, mouseY, mouseButton, dx, dy);
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
      if (this.subgui != null) {
         return this.subgui.mouseReleased(mouseX, mouseY, mouseButton);
      } else if (this.components.mouseReleased(mouseX - this.leftPos, mouseY - this.topPos, mouseButton)) {
         return true;
      } else {
         return this.scrollingPanel.mouseReleased(mouseX - this.leftPos, mouseY - this.topPos, mouseButton)
            ? true
            : super.mouseReleased(mouseX, mouseY, mouseButton);
      }
   }

   public boolean isPauseScreen() {
      return this.guiWrapper != null ? this.guiWrapper.getDoesPauseGame() : true;
   }

   public void onClose() {
      if (this.subgui == null) {
         if (this.parent == null) {
            super.onClose();
         } else {
            Packets.sendServer(new SPacketCustomGuiSubGuiClosed());
            this.parent.subgui = null;
         }
      } else {
         this.subgui.onClose();
      }
   }

   @Override
   public void setGuiData(CompoundTag compound) {
      this.setGuiWrapper((CustomGuiWrapper)new CustomGuiWrapper((IPlayer)NpcAPI.Instance().getIEntity(Minecraft.getInstance().player)).fromNBT(compound));
      this.init();
   }

   public void resize(Minecraft minecraft, int width, int height) {
      super.resize(minecraft, width, height);
      if (this.subgui != null) {
         this.subgui.resize(minecraft, width, height);
      }
   }

   public void setGuiWrapper(CustomGuiWrapper guiWrapper) {
      this.guiWrapper = guiWrapper;
      this.imageWidth = guiWrapper.getWidth();
      this.imageHeight = guiWrapper.getHeight();
      this.background = new CustomGuiTexturedRect(this, (CustomGuiTexturedRectWrapper)guiWrapper.getBackgroundRect());
      if (guiWrapper.hasSubGui()) {
         if (this.subgui == null) {
            this.subgui = new GuiCustom((ContainerCustomGui)this.menu, Minecraft.getInstance().player.getInventory(), Component.empty());
            this.subgui.init(this.minecraft, this.width, this.height);
         }

         this.subgui.parent = this;
         this.subgui.setGuiWrapper(guiWrapper.getSubGui());
      } else {
         ((ContainerCustomGui)this.menu).setGui(guiWrapper, Minecraft.getInstance().player);
         this.subgui = null;
         if (this.parent == null) {
            this.init();
         }
      }
   }

   public IGuiComponent getComponent(UUID id) {
      Optional<IGuiComponent> c = this.components
         .components
         .values()
         .stream()
         .filter(t -> t.component() != null && t.component().getUniqueID().equals(id))
         .findFirst();
      if (c.isPresent()) {
         return c.get();
      } else {
         c = this.scrollingPanel.components.values().stream().filter(t -> t.component() != null && t.component().getUniqueID().equals(id)).findFirst();
         if (c.isPresent()) {
            return c.get();
         } else {
            return this.subgui != null ? this.subgui.getComponent(id) : null;
         }
      }
   }

   public int getTotalGuiLeft() {
      return this.parent != null ? this.parent.getTotalGuiLeft() + this.leftPos : this.leftPos;
   }

   public int getTotalGuiTop() {
      return this.parent != null ? this.parent.getTotalGuiTop() + this.topPos : this.topPos;
   }

   public void add(IGuiComponent component) {
      this.components.components.put(component.getID(), component);
   }

   public void addPanel(IGuiComponent component) {
      this.scrollingPanel.components.put(component.getID(), component);
   }

   public interface InitCallback {
      void init();
   }
}
