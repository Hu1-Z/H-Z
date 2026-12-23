package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.sniper.MosinNagantItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class MosinNagantItemModel extends CustomGunModel<MosinNagantItem> {
   public void setCustomAnimations(MosinNagantItem animatable, long instanceId, AnimationState<MosinNagantItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            GeoBone pu = this.getAnimationProcessor().getBone("pu");
            GeoBone bone15 = this.getAnimationProcessor().getBone("bone15");
            GeoBone bone16 = this.getAnimationProcessor().getBone("bone16");
            GeoBone qiangshen = this.getAnimationProcessor().getBone("qiangshen");
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            gun.setPosX(2.105F * (float)zp);
            gun.setPosY(0.766F * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(12.95F * (float)zp + (float)(0.3F * zpz));
            gun.setScaleZ(1.0F - 0.9F * (float)zp);
            pu.setScaleZ(1.0F - 0.5F * (float)zp);
            bone16.setScaleZ(1.0F - 0.93F * (float)zp);
            bone15.setScaleX(1.0F - 0.2F * (float)zp);
            if (gun.getPosX() > 1.4) {
               qiangshen.setScaleX(0.0F);
               qiangshen.setScaleY(0.0F);
               qiangshen.setScaleZ(0.0F);
            } else {
               qiangshen.setScaleX(1.0F);
               qiangshen.setScaleY(1.0F);
               qiangshen.setScaleZ(1.0F);
            }

            ClientEventHandler.handleShootAnimation(shen, 0.5F, 2.0F, 3.0F, 2.5F, 0.3F, 0.5F, 0.4F, 0.45F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            GeoBone body = this.getAnimationProcessor().getBone("roll");
            float numR = (float)(1.0 - 0.97 * zt);
            float numP = (float)(1.0 - 0.81 * zt);
            GunData data = GunData.from(stack);
            if (data.reloading() || data.bolt.actionTimer.get() > 0) {
               main.setRotX(numR * main.getRotX());
               main.setRotY(numR * main.getRotY());
               main.setRotZ(numR * main.getRotZ());
               main.setPosX(numP * main.getPosX());
               main.setPosY(numP * main.getPosY());
               main.setPosZ(numP * main.getPosZ());
               body.setRotX(numR * body.getRotX());
               body.setRotY(numR * body.getRotY());
               body.setRotZ(numR * body.getRotZ());
               body.setPosX(numP * body.getPosX());
               body.setPosY(numP * body.getPosY());
               body.setPosZ(numP * body.getPosZ());
               camera.setRotX(numR * camera.getRotX());
               camera.setRotY(numR * camera.getRotY());
               camera.setRotZ(numR * camera.getRotZ());
            }

            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
