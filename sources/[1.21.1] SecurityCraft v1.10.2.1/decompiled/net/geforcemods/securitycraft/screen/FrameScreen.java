package net.geforcemods.securitycraft.screen;

import net.geforcemods.securitycraft.blockentities.FrameBlockEntity;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;

public class FrameScreen extends CameraSelectScreen {
   private final FrameBlockEntity be;

   public FrameScreen(boolean readOnly, FrameBlockEntity be) {
      super(be.getCameraPositions(), readOnly);
      this.be = be;
   }

   @Override
   public void init() {
      super.init();
      Button stopViewingButton = (Button)this.addRenderableWidget(
         new Button(this.width / 2 - 55, this.height / 2 + 57, 20, 20, Component.literal("x"), b -> this.viewCamera(null), Button.DEFAULT_NARRATION)
      );
      if (this.be.getCurrentCamera() == null) {
         stopViewingButton.active = false;
      } else {
         stopViewingButton.setTooltip(Tooltip.create(Component.translatable("gui.securitycraft:monitor.stopViewing")));
      }
   }

   @Override
   protected void viewCamera(GlobalPos cameraPos) {
      this.be.setCameraOnClientAndUpdate(cameraPos);
      super.viewCamera(cameraPos);
   }

   @Override
   protected void unbindCamera(GlobalPos cameraPos) {
      if (!this.readOnly) {
         this.be.removeCameraOnClient(cameraPos);
      }
   }
}
