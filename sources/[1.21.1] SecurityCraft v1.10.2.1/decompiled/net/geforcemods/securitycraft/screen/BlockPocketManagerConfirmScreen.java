package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.BlockPocketManagerBlockEntity;
import net.geforcemods.securitycraft.network.server.ToggleBlockPocketManager;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

public class BlockPocketManagerConfirmScreen extends Screen {
   private static final ResourceLocation GUI_TEXTURE = SecurityCraft.resLoc("textures/gui/container/block_pocket_manager_confirm.png");
   private final BlockPocketManagerBlockEntity be;
   private int imageWidth = 226;
   private int imageHeight = 60;
   private int leftPos;
   private int topPos;

   public BlockPocketManagerConfirmScreen(BlockPocketManagerBlockEntity be) {
      super(Utils.localize("gui.securitycraft:blockPocketManager.confirmDisassembly"));
      this.be = be;
   }

   protected void init() {
      super.init();
      this.leftPos = (this.width - this.imageWidth) / 2;
      this.topPos = (this.height - this.imageHeight) / 2;
      int buttonX = this.leftPos + 10;
      int buttonY = this.topPos + 30;
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.securitycraft:blockPocketManager.cancel"), b -> Minecraft.getInstance().popGuiLayer())
            .pos(buttonX, buttonY)
            .size(98, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.securitycraft:blockPocketManager.confirm"), this::confirmDisassemblyButtonClicked)
            .pos(buttonX + 106, buttonY)
            .size(98, 20)
            .build()
      );
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.drawString(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, this.topPos + 6, 4210752, false);
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float a) {
      guiGraphics.blit(GUI_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public void confirmDisassemblyButtonClicked(Button button) {
      PacketDistributor.sendToServer(
         new ToggleBlockPocketManager(this.be.getBlockPos(), this.be.getSize(), ToggleBlockPocketManager.Action.DISASSEMBLE), new CustomPacketPayload[0]
      );
      Minecraft.getInstance().player.closeContainer();
   }

   public boolean isPauseScreen() {
      return false;
   }
}
