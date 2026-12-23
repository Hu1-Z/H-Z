package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.network.server.SetPasscode;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public class SetPasscodeScreen extends Screen {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/blank.png");
   private int imageWidth = 176;
   private int imageHeight = 166;
   private int leftPos;
   private int topPos;
   private IPasscodeProtected passcodeProtected;
   private Component setup;
   private MutableComponent combined;
   private EditBox keycodeTextbox;
   private Button saveAndContinueButton;

   public SetPasscodeScreen(IPasscodeProtected passcodeProtected, Component title) {
      super(title);
      this.passcodeProtected = passcodeProtected;
      this.setup = Utils.localize("gui.securitycraft:passcode.setup");
      this.combined = title.plainCopy().append(Component.literal(" ")).append(this.setup);
   }

   public void init() {
      super.init();
      this.leftPos = (this.width - this.imageWidth) / 2;
      this.topPos = (this.height - this.imageHeight) / 2;
      this.saveAndContinueButton = (Button)this.addRenderableWidget(
         new Button(
            this.width / 2 - 48,
            this.height / 2 + 30 + 10,
            100,
            20,
            Utils.localize("gui.securitycraft:passcode.save"),
            this::saveAndContinueButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      this.saveAndContinueButton.active = false;
      this.keycodeTextbox = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.width / 2 - 37, this.height / 2 - 47, 77, 12, Component.empty()));
      this.keycodeTextbox.setMaxLength(Integer.MAX_VALUE);
      this.keycodeTextbox.setFilter(s -> s.matches("\\d*"));
      this.keycodeTextbox.setResponder(text -> this.saveAndContinueButton.active = !text.isEmpty());
      this.setInitialFocus(this.keycodeTextbox);
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.drawString(this.font, "CODE:", this.width / 2 - 67, this.height / 2 - 47 + 2, 4210752);
      if (this.font.width(this.combined) < this.imageWidth - 10) {
         guiGraphics.drawString(this.font, this.combined, this.width / 2 - this.font.width(this.combined) / 2, this.topPos + 6, 4210752, false);
      } else {
         guiGraphics.drawString(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, this.topPos + 6, 4210752, false);
         guiGraphics.drawString(this.font, this.setup, this.width / 2 - this.font.width(this.setup) / 2, this.topPos + 16, 4210752, false);
      }
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderTransparentBackground(guiGraphics);
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      }

      if (keyCode == 335 || keyCode == 257 && this.saveAndContinueButton.active) {
         this.saveAndContinueButtonClicked(this.saveAndContinueButton);
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void saveAndContinueButtonClicked(Button button) {
      if (this.passcodeProtected instanceof BlockEntity be) {
         PacketDistributor.sendToServer(new SetPasscode(be.getBlockPos(), this.keycodeTextbox.getValue()), new CustomPacketPayload[0]);
      } else if (this.passcodeProtected instanceof Entity entity) {
         PacketDistributor.sendToServer(new SetPasscode(entity.getId(), this.keycodeTextbox.getValue()), new CustomPacketPayload[0]);
      }

      Minecraft.getInstance().player.closeContainer();
   }
}
