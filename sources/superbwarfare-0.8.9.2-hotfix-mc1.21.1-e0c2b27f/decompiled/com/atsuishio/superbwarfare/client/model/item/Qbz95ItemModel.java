package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.rifle.Qbz95Item;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Qbz95ItemModel extends CustomGunModel<Qbz95Item> {
   public static float rotXBipod = 0.0F;
   public static float lHandPosX = 0.0F;
   public static float lHandPosY = 0.0F;
   public static float lHandPosZ = 0.0F;
   public static float lHandRotX = 0.0F;
   public static float lHandRotY = 0.0F;
   public static float lHandRotZ = 0.0F;

   public void setCustomAnimations(Qbz95Item animatable, long instanceId, AnimationState<Qbz95Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone bolt = this.getAnimationProcessor().getBone("bolt2");
            GeoBone button = this.getAnimationProcessor().getBone("button");
            GeoBone button3 = this.getAnimationProcessor().getBone("button3");
            GeoBone button6 = this.getAnimationProcessor().getBone("button6");
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            double fp = ClientEventHandler.boltMove;
            GunData data = GunData.from(stack);
            int type = data.attachment.get(AttachmentType.SCOPE);

            float posYAlt = switch (type) {
               case 2 -> 0.85F;
               case 3 -> 0.9F;
               default -> 0.0F;
            };

            float posY = switch (type) {
               case 0 -> 0.535F;
               case 1 -> -0.155F;
               case 2 -> -0.975F + posYAlt;
               case 3 -> -0.64F + posYAlt;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 10.6F;
               case 1 -> 8.8F;
               case 2 -> 14.51F;
               case 3 -> 17.2F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.5F;
               case 1 -> 0.51F;
               case 2 -> 0.792F;
               case 3 -> 0.891F;
               default -> 0.0F;
            };
            gun.setPosX(3.71F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz) - posYAlt);
            gun.setPosZ(posZ * (float)zp + (float)(0.3F * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            button.setScaleY(1.0F - 0.85F * (float)zp);
            button3.setScaleX(1.0F - 0.5F * (float)zp);
            button6.setScaleX(1.0F - 0.8F * (float)zp);
            GeoBone shen;
            if (zt < 0.5) {
               shen = this.getAnimationProcessor().getBone("fireRootNormal");
            } else {
               shen = switch (type) {
                  case 0 -> this.getAnimationProcessor().getBone("fireRoot0");
                  case 1 -> this.getAnimationProcessor().getBone("fireRoot1");
                  case 2 -> this.getAnimationProcessor().getBone("fireRoot2");
                  case 3 -> this.getAnimationProcessor().getBone("fireRoot3");
                  default -> this.getAnimationProcessor().getBone("fireRootNormal");
               };
            }

            ClientEventHandler.handleShootAnimation(shen, 0.95F, -0.95F, 0.85F, 0.8F, 0.9F, 1.0F, 0.5F, 0.8F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            bolt.setPosZ(5.0F * (float)fp);
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            if (data.holdOpen.get()) {
               bolt.setPosZ(5.0F);
            }

            GeoBone flare = this.getAnimationProcessor().getBone("flare");
            flare.setPosZ(-2.0F);
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 6.0F, 0.0F, 0.0F, false);
            float numR = (float)(1.0 - 0.975 * zt);
            float numP = (float)(1.0 - 0.97 * zt);
            GeoBone leftHand = this.getAnimationProcessor().getBone("Lefthand");
            GeoBone anim = this.getAnimationProcessor().getBone("anim");
            boolean isZooming = zt > 0.0 && anim.getPosZ() == 0.0F;
            lHandPosX = Mth.lerp(1.5F * times, lHandPosX, isZooming ? 0.0F : leftHand.getPosX());
            lHandPosY = Mth.lerp(1.5F * times, lHandPosY, isZooming ? 0.0F : leftHand.getPosY());
            lHandPosZ = Mth.lerp(1.5F * times, lHandPosZ, isZooming ? 0.0F : leftHand.getPosZ());
            lHandRotX = Mth.lerp(1.5F * times, lHandRotX, isZooming ? -2.1F : leftHand.getRotX());
            lHandRotY = Mth.lerp(1.5F * times, lHandRotY, isZooming ? 0.2419F : leftHand.getRotY());
            lHandRotZ = Mth.lerp(1.5F * times, lHandRotZ, isZooming ? 2.9228F : leftHand.getRotZ());
            if (GunData.from(stack).reload.empty()) {
               leftHand.setPosX(lHandPosX);
               leftHand.setPosY(lHandPosY);
               leftHand.setPosZ(lHandPosZ);
               leftHand.setRotX(lHandRotX);
               leftHand.setRotY(lHandRotY);
               leftHand.setRotZ(lHandRotZ);
            }

            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
