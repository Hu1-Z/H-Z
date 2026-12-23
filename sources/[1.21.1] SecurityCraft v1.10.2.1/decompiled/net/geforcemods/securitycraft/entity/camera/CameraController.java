package net.geforcemods.securitycraft.entity.camera;

import java.util.function.Consumer;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.geforcemods.securitycraft.misc.KeyBindings;
import net.geforcemods.securitycraft.misc.LayerToggleHandler;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.SCSounds;
import net.geforcemods.securitycraft.network.server.DismountCamera;
import net.geforcemods.securitycraft.network.server.SetCameraPowered;
import net.geforcemods.securitycraft.network.server.SetDefaultCameraViewingDirection;
import net.geforcemods.securitycraft.network.server.ToggleNightVision;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenshotEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = "securitycraft", value = Dist.CLIENT)
public class CameraController {
   public static CameraType previousCameraType;
   public static boolean resetOverlaysAfterDismount = false;
   private static final CameraController.ViewMovementKeyHandler[] MOVE_KEY_HANDLERS = (CameraController.ViewMovementKeyHandler[])Util.make(
      () -> {
         Minecraft mc = Minecraft.getInstance();
         return mc != null
            ? new CameraController.ViewMovementKeyHandler[]{
               new CameraController.ViewMovementKeyHandler(mc.options.keyUp, CameraController::moveViewUp),
               new CameraController.ViewMovementKeyHandler(mc.options.keyDown, CameraController::moveViewDown),
               new CameraController.ViewMovementKeyHandler(
                  mc.options.keyLeft, cam -> moveViewHorizontally(cam, cam.getYRot() - getMovementSpeed(cam) * cam.getZoomAmount())
               ),
               new CameraController.ViewMovementKeyHandler(
                  mc.options.keyRight, cam -> moveViewHorizontally(cam, cam.getYRot() + getMovementSpeed(cam) * cam.getZoomAmount())
               )
            }
            : new CameraController.ViewMovementKeyHandler[0];
      }
   );
   private static int screenshotSoundCooldown = 0;
   private static long lastCameraMountTimestamp = 0L;

   private CameraController() {
   }

   @SubscribeEvent
   public static void onClientTickPre(Pre event) {
      Entity cameraEntity = Minecraft.getInstance().cameraEntity;
      if (cameraEntity instanceof SecurityCamera) {
         Options options = Minecraft.getInstance().options;

         for (CameraController.ViewMovementKeyHandler handler : MOVE_KEY_HANDLERS) {
            handler.tickStart();
         }

         if (options.keyShift.isDown()) {
            dismount();
            options.keyShift.setDown(false);
         }
      }
   }

   @SubscribeEvent
   public static void onClientTickPost(Post event) {
      if (Minecraft.getInstance().cameraEntity instanceof SecurityCamera cam) {
         for (CameraController.ViewMovementKeyHandler handler : MOVE_KEY_HANDLERS) {
            handler.tickEnd(cam);
         }

         if (KeyBindings.cameraZoomIn.isDown()) {
            zoomIn(cam);
         } else if (KeyBindings.cameraZoomOut.isDown()) {
            zoomOut(cam);
         } else {
            cam.zooming = false;
         }

         KeyBindings.cameraEmitRedstone.tick(cam);
         KeyBindings.cameraActivateNightVision.tick(cam);
         KeyBindings.setDefaultViewingDirection.tick(cam);
         screenshotSoundCooldown--;
         LocalPlayer player = Minecraft.getInstance().player;
         double yRotChange = player.getYRot() - player.yRotLast;
         double xRotChange = player.getXRot() - player.xRotLast;
         if (yRotChange != 0.0 || xRotChange != 0.0) {
            player.connection.send(new Rot(player.getYRot(), player.getXRot(), player.onGround()));
         }
      }

      if (resetOverlaysAfterDismount) {
         resetOverlaysAfterDismount = false;
         LayerToggleHandler.disable(ClientHandler.CAMERA_LAYER);
         LayerToggleHandler.enable(VanillaGuiLayers.JUMP_METER);
         LayerToggleHandler.enable(VanillaGuiLayers.EXPERIENCE_BAR);
         LayerToggleHandler.enable(VanillaGuiLayers.EXPERIENCE_LEVEL);
         LayerToggleHandler.enable(VanillaGuiLayers.EFFECTS);
      }
   }

   @SubscribeEvent
   public static void onScreenshot(ScreenshotEvent event) {
      Player player = Minecraft.getInstance().player;
      if (PlayerUtils.isPlayerMountedOnCamera(player) && screenshotSoundCooldown <= 0) {
         screenshotSoundCooldown = 7;
         Minecraft.getInstance().level.playLocalSound(player.blockPosition(), SCSounds.CAMERASNAP.event, SoundSource.BLOCKS, 1.0F, 1.0F, true);
      }
   }

   private static void dismount() {
      PacketDistributor.sendToServer(new DismountCamera(), new CustomPacketPayload[0]);
   }

   public static void moveViewUp(SecurityCamera cam) {
      float next = cam.getXRot() - getMovementSpeed(cam) * cam.getZoomAmount();
      if (cam.isCameraDown()) {
         if (next > 40.0F) {
            cam.setRotation(cam.getYRot(), next);
         }
      } else if (next > -25.0F) {
         cam.setRotation(cam.getYRot(), next);
      }
   }

   public static void moveViewDown(SecurityCamera cam) {
      float next = cam.getXRot() + getMovementSpeed(cam) * cam.getZoomAmount();
      if (cam.isCameraDown()) {
         if (next < 90.0F) {
            cam.setRotation(cam.getYRot(), next);
         }
      } else if (next < 60.0F) {
         cam.setRotation(cam.getYRot(), next);
      }
   }

   public static void moveViewHorizontally(SecurityCamera cam, float next) {
      BlockState state = cam.level().getBlockState(cam.blockPosition());
      if (state.hasProperty(SecurityCameraBlock.FACING)) {
         float checkNext = next;
         if (checkNext < 0.0F) {
            checkNext += 360.0F;
         }
         boolean shouldSetRotation = switch ((Direction)state.getValue(SecurityCameraBlock.FACING)) {
            case NORTH -> {
               if (checkNext > 90.0F && checkNext < 270.0F) {
                  yield true;
               }

               yield false;
            }
            case SOUTH -> {
               if (!(checkNext > 270.0F) && !(checkNext < 90.0F)) {
                  yield false;
               }

               yield true;
            }
            case EAST -> {
               if (checkNext > 180.0F && checkNext < 360.0F) {
                  yield true;
               }

               yield false;
            }
            case WEST -> {
               if (checkNext > 0.0F && checkNext < 180.0F) {
                  yield true;
               }

               yield false;
            }
            case DOWN -> true;
            default -> false;
         };
         if (shouldSetRotation) {
            cam.setYRot(next);
         }
      }
   }

   public static void zoomIn(SecurityCamera cam) {
      if (!cam.zooming) {
         Minecraft.getInstance().level.playLocalSound(cam.blockPosition(), SCSounds.CAMERAZOOMIN.event, SoundSource.BLOCKS, 1.0F, 1.0F, true);
      }

      cam.zooming = true;
      cam.setZoomAmount(Math.max(cam.getZoomAmount() - 0.1F, 0.1F));
   }

   public static void zoomOut(SecurityCamera cam) {
      if (!cam.zooming) {
         Minecraft.getInstance().level.playLocalSound(cam.blockPosition(), SCSounds.CAMERAZOOMIN.event, SoundSource.BLOCKS, 1.0F, 1.0F, true);
      }

      cam.zooming = true;
      cam.setZoomAmount(Math.min(cam.getZoomAmount() + 0.1F, 1.4F));
   }

   public static void toggleRedstone(SecurityCamera cam) {
      BlockPos pos = cam.blockPosition();
      Level level = cam.level();
      if (level.getBlockEntity(pos) instanceof IModuleInventory be && be.isModuleEnabled(ModuleType.REDSTONE)) {
         PacketDistributor.sendToServer(
            new SetCameraPowered(pos, !(Boolean)level.getBlockState(pos).getValue(SecurityCameraBlock.POWERED)), new CustomPacketPayload[0]
         );
      }
   }

   public static void toggleNightVision(SecurityCamera cam) {
      if ((Boolean)ConfigHandler.SERVER.allowCameraNightVision.get()) {
         PacketDistributor.sendToServer(new ToggleNightVision(), new CustomPacketPayload[0]);
      }
   }

   public static void setDefaultViewingDirection(SecurityCamera cam) {
      PacketDistributor.sendToServer(
         new SetDefaultCameraViewingDirection(cam.getId(), cam.getXRot(), cam.getYRot(), cam.getZoomAmount()), new CustomPacketPayload[0]
      );
   }

   public static float getMovementSpeed(SecurityCamera cam) {
      SecurityCameraBlockEntity be = cam.getBlockEntity();
      return be != null ? (float)be.getMovementSpeed() : 0.0F;
   }

   public static void setCameraMountedTimestamp() {
      lastCameraMountTimestamp = System.currentTimeMillis();
   }

   public static long getMillisSinceLastMount() {
      return System.currentTimeMillis() - lastCameraMountTimestamp;
   }

   public static class ViewMovementKeyHandler {
      private final KeyMapping key;
      private final Consumer<SecurityCamera> action;
      private boolean wasPressed;

      public ViewMovementKeyHandler(KeyMapping key, Consumer<SecurityCamera> action) {
         this.key = key;
         this.action = action;
      }

      public void tickStart() {
         this.wasPressed = this.key.isDown();
         if (this.wasPressed) {
            this.key.setDown(false);
         }
      }

      public void tickEnd(SecurityCamera cam) {
         if (this.wasPressed) {
            this.action.accept(cam);
            this.key.setDown(true);
         }
      }
   }
}
