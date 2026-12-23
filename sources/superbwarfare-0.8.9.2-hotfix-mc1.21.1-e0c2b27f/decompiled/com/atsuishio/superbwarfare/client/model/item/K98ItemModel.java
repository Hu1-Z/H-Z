package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.sniper.K98Item;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class K98ItemModel extends CustomGunModel<K98Item> {
   public void setCustomAnimations(K98Item animatable, long instanceId, AnimationState<K98Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            GeoBone clip = this.getAnimationProcessor().getBone("mag");
            GunData data = GunData.from(stack);
            if (data.reload.prepareTimer.get() > 11 && data.currentAvailableShots(player) == 1) {
               clip.setScaleX(0.0F);
               clip.setScaleY(0.0F);
               clip.setScaleZ(0.0F);
            } else {
               clip.setScaleX(1.0F);
               clip.setScaleY(1.0F);
               clip.setScaleZ(1.0F);
            }

            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            gun.setPosX(2.11F * (float)zp);
            gun.setPosY(1.52F * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(10.0F * (float)zp + (float)(0.3F * zpz));
            gun.setScaleZ(1.0F - 0.7F * (float)zp);
            ClientEventHandler.handleShootAnimation(shen, 0.5F, 2.0F, 3.0F, 2.5F, 0.3F, 0.5F, 0.4F, 0.45F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            GeoBone body = this.getAnimationProcessor().getBone("roll");
            float numR = (float)(1.0 - 0.52 * zt);
            float numP = (float)(1.0 - 0.58 * zt);
            if (data.reload.time() > 0 || data.reloading()) {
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
