package net.mehvahdjukaar.supplementaries.client.cannon;

import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.common.block.cannon.BallisticTrajectory;
import net.mehvahdjukaar.supplementaries.common.block.cannon.BallisticTrajectory3D;
import net.mehvahdjukaar.supplementaries.common.block.cannon.CannonUtils;
import net.mehvahdjukaar.supplementaries.common.block.cannon.ShootingMode;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.mehvahdjukaar.supplementaries.integration.SableCompatClient;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public class CannonController {
   @Nullable
   protected static BallisticTrajectory trajectory;
   protected static CannonBlockTile cannon;
   protected static HitResult hit;
   protected static ShootingMode shootingMode = ShootingMode.DOWN;
   protected static boolean showsTrajectory = true;
   private static CameraType lastCameraType;
   private static float yawIncrease;
   private static float pitchIncrease;
   private static boolean needsToUpdateServer;
   private static Vec3 lastCameraPos;
   private static float lastZoomOut = 0.0F;
   private static float lastCameraYaw = 0.0F;
   private static float lastCameraPitch = 0.0F;
   private static boolean turnedLastTick = false;
   private static boolean startedInside = false;
   private static boolean wasInside = false;

   public static void startControlling(CannonBlockTile cannon) {
      Minecraft mc = Minecraft.getInstance();
      if (CannonController.cannon == null) {
         CannonController.cannon = cannon;
         shootingMode = cannon.getBallisticData().drag() != 0.0F ? ShootingMode.DOWN : ShootingMode.STRAIGHT;
         lastCameraType = mc.options.getCameraType();
      }

      startedInside = cannon.isRider(mc.player);
      wasInside = startedInside;
      mc.options.setCameraType(startedInside ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK);
      MutableComponent message = Component.translatable(
         "message.supplementaries.cannon.maneuver", new Object[]{mc.options.keyShift.getTranslatedKeyMessage(), mc.options.keyAttack.getTranslatedKeyMessage()}
      );
      mc.gui.setOverlayMessage(message, false);
      mc.getNarrator().sayNow(message);
   }

   private static void stopControllingAndSync() {
      if (cannon != null) {
         LocalPlayer player = Minecraft.getInstance().player;
         cannon.syncToServer(false, true, player);
         stopControlling();
      }
   }

   public static void stopControlling() {
      if (cannon != null) {
         cannon = null;
         lastCameraYaw = 0.0F;
         lastCameraPitch = 0.0F;
         lastZoomOut = 0.0F;
         lastCameraPos = null;
         turnedLastTick = false;
         startedInside = false;
         wasInside = false;
         Options options = Minecraft.getInstance().options;
         if (lastCameraType != null && !options.getCameraType().isFirstPerson()) {
            options.setCameraType(lastCameraType);
         }
      }
   }

   public static boolean isActive() {
      return cannon != null;
   }

   public static boolean isInside() {
      LocalPlayer player = Minecraft.getInstance().player;
      return cannon != null && player != null && cannon.isRider(player);
   }

   public static boolean isFirstPersonAiming() {
      return isInside() && Minecraft.getInstance().options.getCameraType().isFirstPerson();
   }

   public static ShootingMode getShootingMode() {
      return isFirstPersonAiming() ? ShootingMode.STRAIGHT : shootingMode;
   }

   public static boolean hidesCannon(CannonBlockTile tile) {
      return cannon == tile && isFirstPersonAiming();
   }

   public static boolean setupCamera(Camera camera, BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick) {
      if (!isActive()) {
         return false;
      }

      if (lastCameraPos == null) {
         lastCameraPos = camera.getPosition();
         EntityAngles angles = EntityAngles.fromQuaternion(cannon.getWorldOrientation(partialTick));
         lastCameraYaw = angles.yaw();
         lastCameraPitch = angles.pitch();
      }

      float targetYRot = lastCameraYaw + yawIncrease;
      float targetXRot = Mth.clamp(lastCameraPitch + pitchIncrease, -90.0F, 90.0F);
      yawIncrease = 0.0F;
      pitchIncrease = 0.0F;
      boolean inside = isInside();
      Options options = Minecraft.getInstance().options;
      if (inside && options.getCameraType() == CameraType.THIRD_PERSON_FRONT) {
         options.setCameraType(CameraType.FIRST_PERSON);
      }

      boolean firstPerson = inside && options.getCameraType().isFirstPerson();
      if (firstPerson) {
         cannon.setWorldOrientation(EntityAngles.of(targetXRot, targetYRot).toQuaternion());
         cannon.snapToWantedRotationInstantly();
      }

      Vec3 centerCannonPos = SableCompatClient.projectOutOfSubLevel(
         cannon, firstPerson ? cannon.getMuzzlePosition(partialTick) : cannon.getGlobalPosition(partialTick), partialTick
      );
      Vec3 targetCameraPos = firstPerson ? centerCannonPos : centerCannonPos.add(0.0, 2.0, 0.0);
      camera.setPosition(targetCameraPos);
      camera.setRotation(targetYRot, targetXRot);
      lastCameraPos = camera.getPosition();
      lastCameraYaw = targetYRot;
      lastCameraPitch = targetXRot;
      lastZoomOut = camera.getMaxZoom(4.0F);
      if (!firstPerson) {
         float horizontalOffset = -1.0F;
         camera.move(-lastZoomOut, 0.0F, horizontalOffset);
      }

      if (firstPerson) {
         trajectory = null;
         turnedLastTick = false;
         return true;
      }

      if (!cannon.isFiring()) {
         Vec3 lookDir2 = new Vec3(camera.getLookVector());
         float maxRange = 128.0F;
         Vec3 actualCameraPos = camera.getPosition().add(lookDir2.normalize());
         Vec3 endPos = actualCameraPos.add(lookDir2.scale(maxRange));
         hit = SableCompatClient.clipIncludingSubLevels(level, entity, actualCameraPos, endPos, partialTick);
         Vec3 cannonPos = SableCompatClient.projectOutOfSubLevel(cannon, cannon.getGlobalPosition(partialTick), partialTick);
         BallisticTrajectory3D comp = CannonUtils.computeTrajectory(
            cannon, cannonPos, hit.getLocation(), shootingMode, inside ? BallisticData.PLAYER : cannon.getBallisticData()
         );
         if (comp != null) {
            trajectory = comp.trajectory();
            Quaternionf aim = EntityAngles.of(trajectory.pitch() * (180.0F / (float)Math.PI), comp.yaw() * (180.0F / (float)Math.PI)).toQuaternion();
            cannon.setWorldOrientation(SableCompatClient.rotateIntoSubLevel(cannon, aim, partialTick));
            if (turnedLastTick) {
               cannon.snapToWantedRotationInstantly();
            }

            turnedLastTick = true;
            return true;
         }
      }

      turnedLastTick = false;
      return true;
   }

   public static boolean onPlayerRotated(double yawAdd, double pitchAdd) {
      if (isActive()) {
         if (isFirstPersonAiming() && cannon.isFiring()) {
            return true;
         }

         float scale = 0.2F;
         yawIncrease += (float)(yawAdd * scale);
         pitchIncrease += (float)(pitchAdd * scale);
         if (yawAdd != 0.0 || pitchAdd != 0.0) {
            needsToUpdateServer = true;
         }

         if (cannon.shouldRotatePlayerFaceWhenManeuvering()) {
            LocalPlayer player = Minecraft.getInstance().player;
            float wantedYaw = (float)Mth.wrapDegrees(lastCameraYaw + yawAdd);
            float wantedPitch = (float)Mth.clamp(lastCameraPitch + pitchAdd, -90.0, 90.0);
            player.setYRot(wantedYaw);
            player.yRotO = wantedYaw;
            player.yBodyRot = wantedYaw;
            player.yBodyRotO = wantedYaw;
            player.yHeadRot = wantedYaw;
            player.yHeadRotO = wantedYaw;
            player.setXRot(wantedPitch);
            player.xRotO = wantedPitch;
         }

         return true;
      } else {
         return false;
      }
   }

   private static void onKeyJump() {
      if (trajectory != null && trajectory.gravity() != 0.0F) {
         shootingMode = shootingMode.cycle();
         needsToUpdateServer = true;
      }
   }

   private static void onKeyInventory() {
      cannon.sendOpenGuiRequest();
   }

   private static boolean onKeyShift() {
      if (isActive()) {
         stopControllingAndSync();
         return true;
      }

      LocalPlayer player = Minecraft.getInstance().player;
      CannonBlockTile ridden = CannonBlockTile.riddenBy(player);
      if (ridden == null) {
         return false;
      }

      ridden.syncToServer(false, true, player);
      return true;
   }

   public static boolean onMouseScrolled(double scrollDelta) {
      if (!isActive()) {
         return false;
      }

      if (scrollDelta != 0.0) {
         byte newPower = (byte)(1 + Math.floorMod((int)(cannon.getPowerLevel() - 1 + scrollDelta), 4));
         if (newPower != cannon.getPowerLevel()) {
            cannon.setFirePower(newPower);
            needsToUpdateServer = true;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 3.0F));
         }
      }

      return true;
   }

   public static boolean onPlayerAttack() {
      if (!isActive()) {
         return false;
      }

      if (cannon != null && cannon.readyToFire()) {
         LocalPlayer player = Minecraft.getInstance().player;
         cannon.syncToServer(true, false, player);
      }

      return true;
   }

   public static boolean onPlayerUse() {
      if (!isActive()) {
         return false;
      }

      showsTrajectory = !showsTrajectory;
      return true;
   }

   public static void onInputUpdate(Input input) {
      if (cannon.impedePlayerMovementWhenManeuvering()) {
         input.down = false;
         input.up = false;
         input.left = false;
         input.right = false;
         input.forwardImpulse = 0.0F;
         input.leftImpulse = 0.0F;
      }

      input.shiftKeyDown = false;
      input.jumping = false;
   }

   public static void onClientTick(Minecraft mc) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         if (isActive()) {
            boolean inside = isInside();
            if (wasInside && !inside) {
               stopControllingAndSync();
            } else {
               wasInside = inside;
               if (cannon.stillValid(player)) {
                  if (needsToUpdateServer) {
                     needsToUpdateServer = false;
                     cannon.syncToServer(false, false, player);
                  }
               } else {
                  stopControllingAndSync();
               }
            }
         }
      }
   }

   public static boolean onEarlyKeyPress(int key, int scanCode, int action, int modifiers) {
      if (action != 1) {
         return false;
      } else {
         Options options = Minecraft.getInstance().options;
         if (options.keyShift.matches(key, scanCode)) {
            return onKeyShift();
         } else if (!isActive()) {
            return false;
         } else if (key == 256) {
            stopControllingAndSync();
            return true;
         } else if (options.keyInventory.matches(key, scanCode)) {
            onKeyInventory();
            return true;
         } else if (options.keyJump.matches(key, scanCode)) {
            onKeyJump();
            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean cancelsXPBar() {
      return isActive() || Minecraft.getInstance().player.getVehicle() instanceof CannonBoatEntity;
   }

   public static boolean cancelsHotBar() {
      return isActive();
   }
}
