package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.geforcemods.securitycraft.components.NamedPositions;
import net.geforcemods.securitycraft.misc.CameraRedstoneModuleState;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.screen.components.SmallButton;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CameraSelectScreen extends Screen {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/blank.png");
   private final List<NamedPositions.Entry> cameras;
   protected final boolean readOnly;
   private final Button[] cameraButtons = new Button[10];
   private final CameraRedstoneModuleState[] redstoneModuleStates = new CameraRedstoneModuleState[10];
   private int xSize = 176;
   private int ySize = 166;
   private int leftPos;
   private int topPos;
   private int page;

   public CameraSelectScreen(List<NamedPositions.Entry> cameras, boolean readOnly) {
      this(cameras, readOnly, 1);
   }

   public CameraSelectScreen(List<NamedPositions.Entry> cameras, boolean readOnly, int page) {
      super(Utils.localize("gui.securitycraft:monitor.selectCameras"));
      this.cameras = cameras;
      this.readOnly = readOnly;
      this.page = page;
   }

   public void init() {
      super.init();
      this.leftPos = (this.width - this.xSize) / 2;
      this.topPos = (this.height - this.ySize) / 2;
      Button prevPageButton = (Button)this.addRenderableWidget(new Button(this.width / 2 - 25, this.height / 2 + 57, 20, 20, Component.literal("<"), b -> {
         this.page--;
         this.rebuildWidgets();
      }, Button.DEFAULT_NARRATION));
      Button nextPageButton = (Button)this.addRenderableWidget(new Button(this.width / 2 + 5, this.height / 2 + 57, 20, 20, Component.literal(">"), b -> {
         this.page++;
         this.rebuildWidgets();
      }, Button.DEFAULT_NARRATION));
      Level level = Minecraft.getInstance().level;
      LocalPlayer player = Minecraft.getInstance().player;

      for (int i = 0; i < 10; i++) {
         int buttonId = i + 1;
         int camID = buttonId + (this.page - 1) * 10;
         int x = this.leftPos + 18 + i % 5 * 30;
         int y = this.topPos + 30 + i / 5 * 55;
         int aboveCameraButton = y - 8;
         NamedPositions.Entry view = this.cameras.get(camID - 1);
         Button cameraButton = (Button)this.addRenderableWidget(
            new Button(x, y, 20, 20, Component.empty(), button -> this.cameraButtonClicked(button, view.globalPos()), Button.DEFAULT_NARRATION)
         );
         if (!this.readOnly) {
            ((SmallButton)this.addRenderableWidget(
                  SmallButton.createWithX(x + 19, aboveCameraButton, button -> this.unbindButtonClicked(button, view.globalPos(), camID))
               ))
               .active = view != null;
         }

         this.cameraButtons[i] = cameraButton;
         cameraButton.setMessage(cameraButton.getMessage().plainCopy().append(Component.literal(camID + "")));
         this.redstoneModuleStates[i] = null;
         if (view != null) {
            GlobalPos globalPos = view.globalPos();
            BlockPos pos = globalPos.pos();
            SecurityCameraBlockEntity cameraBe = level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity cameraEntity ? cameraEntity : null;
            String cameraName = view.name().orElse(null);
            if (cameraBe != null) {
               BlockState state = level.getBlockState(pos);
               if (cameraBe.isDisabled() || cameraBe.isShutDown()) {
                  cameraButton.setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:scManual.disabled")));
                  cameraButton.active = false;
               } else if (cameraName == null && cameraBe.hasCustomName()) {
                  cameraName = cameraBe.getCustomName().getString();
               }

               if (state.getSignal(level, pos, (Direction)state.getValue(SecurityCameraBlock.FACING)) == 0) {
                  if (cameraBe.isModuleEnabled(ModuleType.REDSTONE)) {
                     this.redstoneModuleStates[i] = CameraRedstoneModuleState.DEACTIVATED;
                  }
               } else {
                  this.redstoneModuleStates[i] = CameraRedstoneModuleState.ACTIVATED;
               }
            }

            if (cameraButton.active && cameraName != null) {
               cameraButton.setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:monitor.cameraName", cameraName)));
            }

            if (player.isCreative()) {
               Button tpButton = (Button)this.addRenderableWidget(
                  SmallButton.create(
                     x,
                     aboveCameraButton,
                     Component.empty(),
                     b -> {
                        player.connection
                           .sendUnsignedCommand(
                              String.format("execute in %s run tp %s %s %s", globalPos.dimension().location(), pos.getX(), pos.getY(), pos.getZ())
                           );
                        this.minecraft.setScreen(null);
                     }
                  )
               );
               tpButton.setTooltip(Tooltip.create(Component.translatable("chat.coordinates.tooltip")));
            }
         } else {
            cameraButton.active = false;
         }
      }

      prevPageButton.active = this.page != 1;
      nextPageButton.active = this.page != 3;
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);

      for (int i = 0; i < 10; i++) {
         Button button = this.cameraButtons[i];
         CameraRedstoneModuleState redstoneModuleState = this.redstoneModuleStates[i];
         if (redstoneModuleState != null) {
            redstoneModuleState.render(guiGraphics, button.getX() + 4, button.getY() + 25);
         }
      }

      guiGraphics.drawString(this.font, this.title, this.leftPos + this.xSize / 2 - this.font.width(this.title) / 2, this.topPos + 6, 4210752, false);
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderTransparentBackground(guiGraphics);
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.xSize, this.ySize);
   }

   private void cameraButtonClicked(Button button, GlobalPos camera) {
      if (camera != null) {
         if (this.minecraft.level.getBlockEntity(camera.pos()) instanceof SecurityCameraBlockEntity cameraEntity
            && (cameraEntity.isDisabled() || cameraEntity.isShutDown())) {
            button.active = false;
            return;
         }

         this.viewCamera(camera);
      }
   }

   protected void viewCamera(GlobalPos cameraPos) {
      Minecraft.getInstance().player.closeContainer();
   }

   private void unbindButtonClicked(Button button, GlobalPos camera, int camID) {
      if (camera != null) {
         int i = (camID - 1) % 10;
         Button cameraButton = this.cameraButtons[i];
         this.unbindCamera(camera);
         button.active = false;
         cameraButton.active = false;
         cameraButton.setTooltip(null);
         this.redstoneModuleStates[i] = null;
      }
   }

   protected void unbindCamera(GlobalPos cameraPos) {
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
