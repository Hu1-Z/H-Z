package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.special.BocekItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class BocekItemModel extends CustomGunModel<BocekItem> {
   public static float rightHandPosZ;

   public void setCustomAnimations(BocekItem animatable, long instanceId, AnimationState<BocekItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            GeoBone dRing = this.getAnimationProcessor().getBone("D_ring");
            GeoBone rightHand = this.getAnimationProcessor().getBone("safang");
            GeoBone leftHand = this.getAnimationProcessor().getBone("lh");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double pp = ClientEventHandler.bowPullPos;
            double pp2 = 1.0 - ClientEventHandler.bowPullPos;
            double zp = ClientEventHandler.zoomPos;
            double zp2 = 1.0 - ClientEventHandler.zoomPos;
            gun.setPosX((float)(0.2 * zp2 - 3.0 * pp2 * zp - 0.35 * pp + 0.35 * zp));
            gun.setPosY((float)(11.0 * zp + 3.0 * zp2 - 1.0 * pp2 * zp - 0.5 * zp));
            gun.setPosZ((float)(1.5 * zp + 2.0 * pp2));
            gun.setRotZ((float)((float) (-Math.PI / 4) * zp2 + -0.08726646F * pp2 * zp));
            gun.setScaleZ((float)(1.0 - 0.2F * zp));
            leftHand.setRotY((float)(0.3054326167330146 * pp));
            if (ClientEventHandler.bowPull) {
               rightHandPosZ = dRing.getPosZ();
            } else {
               rightHandPosZ = Mth.lerp(0.06F * times, rightHandPosZ, 0.0F);
            }

            GeoBone wing0 = this.getAnimationProcessor().getBone("wing0");
            GeoBone wing1 = this.getAnimationProcessor().getBone("wing1");
            GeoBone wing2 = this.getAnimationProcessor().getBone("wing2");
            GeoBone wing1Root = this.getAnimationProcessor().getBone("wing1Root");
            GeoBone wing2Root = this.getAnimationProcessor().getBone("wing2Root");
            float m = (float)Math.min(zp, pp);
            wingControl(wing0, m);
            wingControl(wing1, m);
            wingControl(wing2, m);
            wingControl(wing1Root, m);
            wingControl(wing2Root, m);
            GeoBone shake = this.getAnimationProcessor().getBone("shake");
            shake.setPosX((float)(shake.getPosX() * pp));
            shake.setPosY((float)(shake.getPosY() * pp));
            shake.setPosZ((float)(shake.getPosZ() * pp));
            rightHand.setPosZ(rightHandPosZ);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, true);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            ClientEventHandler.handleShootAnimation(shen, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);
         }
      }
   }

   public static void wingControl(GeoBone GeoBone, float m) {
      GeoBone.setRotX(GeoBone.getRotX() * m);
      GeoBone.setRotY(GeoBone.getRotY() * m);
      GeoBone.setRotZ(GeoBone.getRotZ() * m);
   }
}
