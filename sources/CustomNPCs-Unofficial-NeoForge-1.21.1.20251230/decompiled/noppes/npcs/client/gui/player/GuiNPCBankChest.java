package noppes.npcs.client.gui.player;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.client.CustomNpcResourceListener;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface;
import noppes.npcs.containers.ContainerNPCBankInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketBankUnlock;
import noppes.npcs.packets.server.SPacketBankUpgrade;
import noppes.npcs.packets.server.SPacketBanksSlotOpen;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.listeners.IGuiData;

public class GuiNPCBankChest extends GuiContainerNPCInterface<ContainerNPCBankInterface> implements IGuiData {
   private final ResourceLocation resource = new ResourceLocation("customnpcs", "textures/gui/bankchest.png");
   private ContainerNPCBankInterface container;
   private int availableSlots = 0;
   private int maxSlots = 1;
   private int unlockedSlots = 1;
   private ItemStack currency;

   public GuiNPCBankChest(ContainerNPCBankInterface container, Inventory inv, Component titleIn) {
      super(NoppesUtil.getLastNpc(), container, inv, titleIn);
      this.container = container;
      this.title = "";
      this.imageHeight = 235;
   }

   @Override
   public void init() {
      super.init();
      this.availableSlots = 0;
      if (this.maxSlots > 1) {
         for (int i = 0; i < this.maxSlots; i++) {
            GuiButtonNop button = new GuiButtonNop(
               this, i, this.guiLeft - 50, this.guiTop + 10 + i * 24, 50, 20, I18n.get("gui.tab", new Object[0]) + " " + (i + 1)
            );
            if (i > this.unlockedSlots) {
               button.setEnabled(false);
            }

            this.addButton(button);
            this.availableSlots++;
         }

         if (this.availableSlots == 1) {
            this.renderables.clear();
         }
      }

      if (!this.container.isAvailable()) {
         this.addButton(new GuiButtonNop(this, 8, this.guiLeft + 48, this.guiTop + 48, 80, 20, I18n.get("bank.unlock", new Object[0])));
      } else if (this.container.canBeUpgraded()) {
         this.addButton(new GuiButtonNop(this, 9, this.guiLeft + 48, this.guiTop + 48, 80, 20, I18n.get("bank.upgrade", new Object[0])));
      }

      if (this.maxSlots > 1) {
         this.getButton(this.container.slot).visible = false;
         this.getButton(this.container.slot).setEnabled(false);
      }
   }

   @Override
   public void buttonEvent(GuiButtonNop guibutton) {
      int id = guibutton.id;
      if (id < 6) {
         Packets.sendServer(new SPacketBanksSlotOpen(id, this.container.bankid));
      }

      if (id == 8) {
         Packets.sendServer(new SPacketBankUnlock());
      }

      if (id == 9) {
         Packets.sendServer(new SPacketBankUpgrade());
      }
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
      super.renderBg(graphics, partialTicks, x, y);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, this.resource);
      int l = (this.width - this.imageWidth) / 2;
      int i1 = (this.height - this.imageHeight) / 2;
      graphics.blit(this.resource, l, i1, 0, 0, this.imageWidth, 6);
      if (!this.container.isAvailable()) {
         graphics.blit(this.resource, l, i1 + 6, 0, 6, this.imageWidth, 64);
         graphics.blit(this.resource, l, i1 + 70, 0, 124, this.imageWidth, 98);
         int i = this.guiLeft + 30;
         int j = this.guiTop + 8;
         graphics.drawString(this.font, I18n.get("bank.unlockCosts", new Object[0]) + ":", i, j + 4, CustomNpcResourceListener.DefaultTextColor);
         this.drawItem(graphics, i + 90, j, this.currency, x, y);
      } else if (this.container.isUpgraded()) {
         graphics.blit(this.resource, l, i1 + 60, 0, 60, this.imageWidth, 162);
         graphics.blit(this.resource, l, i1 + 6, 0, 60, this.imageWidth, 64);
      } else if (this.container.canBeUpgraded()) {
         graphics.blit(this.resource, l, i1 + 6, 0, 6, this.imageWidth, 216);
         int i = this.guiLeft + 30;
         int j = this.guiTop + 8;
         graphics.drawString(this.font, I18n.get("bank.upgradeCosts", new Object[0]) + ":", i, j + 4, CustomNpcResourceListener.DefaultTextColor);
         this.drawItem(graphics, i + 90, j, this.currency, x, y);
      } else {
         graphics.blit(this.resource, l, i1 + 6, 0, 60, this.imageWidth, 162);
      }

      if (this.maxSlots > 1) {
         for (int ii = 0; ii < this.maxSlots && this.availableSlots != ii; ii++) {
            if (ii == this.container.slot) {
               graphics.drawString(this.font, "Tab " + (ii + 1), this.guiLeft - 40, this.guiTop + 16 + ii * 24, 16777215);
            }
         }
      }
   }

   private void drawItem(GuiGraphics graphics, int x, int y, ItemStack item, int mouseX, int mouseY) {
      if (!NoppesUtilServer.IsItemStackNull(item)) {
         graphics.renderItem(item, x, y);
         graphics.renderItemDecorations(this.font, item, x, y);
         if (this.isHovering(x - this.guiLeft, y - this.guiTop, 16, 16, mouseX, mouseY)) {
            graphics.renderTooltip(this.font, item, mouseX, mouseY);
         }
      }
   }

   @Override
   public void save() {
   }

   @Override
   public void setGuiData(CompoundTag compound) {
      this.maxSlots = compound.getInt("MaxSlots");
      this.unlockedSlots = compound.getInt("UnlockedSlots");
      if (compound.contains("Currency")) {
         this.currency = ItemStack.parseOptional(this.player.registryAccess(), compound.getCompound("Currency"));
      } else {
         this.currency = ItemStack.EMPTY;
      }

      if (this.container.currency != null) {
         this.container.currency.item = this.currency;
      }

      this.init();
   }
}
