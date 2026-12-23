package com.railwayteam.railways.content.switches;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.mixin.client.AccessorControlsHandler;
import com.railwayteam.railways.registry.CRGuiTextures;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsHandler;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import org.jetbrains.annotations.Nullable;

public class TrainHUDSwitchExtension {
   @Nullable
   public static TrackSwitchBlock.SwitchState switchState;
   public static boolean isAutomaticSwitch = false;
   public static boolean isWrong = false;
   public static boolean isLocked = false;
   static LerpedFloat switchProgress = LerpedFloat.linear();

   public static void tick() {
      if (AccessorControlsHandler.getEntityRef().get() == null) {
         switchState = null;
      }

      switchProgress.chase(switchState != null ? 1.0 : 0.0, 0.5, Chaser.EXP);
      switchProgress.tickChaser();
   }

   private static Carriage getCarriage() {
      return ControlsHandler.getContraption() instanceof CarriageContraptionEntity cce ? cce.getCarriage() : null;
   }

   public static void renderOverlay(GuiGraphics graphics, float partialTicks, int width, int height) {
      Minecraft mc = Minecraft.getInstance();
      if (!mc.options.hideGui && mc.gameMode.getPlayerMode() != GameType.SPECTATOR) {
         if (ControlsHandler.getContraption() instanceof CarriageContraptionEntity cce) {
            Carriage carriage = cce.getCarriage();
            if (carriage != null) {
               Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
               if (cameraEntity != null) {
                  BlockPos localPos = ControlsHandler.getControlsPos();
                  if (localPos != null) {
                     PoseStack poseStack = graphics.pose();
                     poseStack.pushPose();
                     poseStack.translate(width / 2 - 91, height - 29, 0.0F);
                     if (switchProgress.getValue(partialTicks) > 0.0F) {
                        CRGuiTextures bg = isAutomaticSwitch ? CRGuiTextures.TRAIN_HUD_SWITCH_BRASS : CRGuiTextures.TRAIN_HUD_SWITCH_ANDESITE;
                        bg.bind();
                        graphics.blit(
                           bg.location,
                           131,
                           (int)(-16.0F * switchProgress.getValue(partialTicks) - 0.5),
                           0,
                           bg.startX,
                           bg.startY,
                           bg.width,
                           (int)(bg.height * switchProgress.getValue(partialTicks) + 0.5),
                           256,
                           256
                        );
                     }

                     if (switchProgress.getValue(partialTicks) > 0.99 && switchState != null) {
                        switch (switchState) {
                           case NORMAL:
                              CRGuiTextures.getForSwitch(switchState, isWrong).render(graphics, 152, -13);
                              break;
                           case REVERSE_LEFT:
                              CRGuiTextures.getForSwitch(switchState, isWrong).render(graphics, 142, -13);
                              break;
                           case REVERSE_RIGHT:
                              CRGuiTextures.getForSwitch(switchState, isWrong).render(graphics, 162, -13);
                        }

                        if (isLocked) {
                           CRGuiTextures.TRAIN_HUD_SWITCH_LOCKED.render(graphics, 134, -13);
                        }
                     }

                     poseStack.popPose();
                  }
               }
            }
         }
      }
   }
}
