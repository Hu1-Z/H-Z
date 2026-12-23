package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.FireMode;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.handgun.Glock18Item;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Glock18ItemModel extends CustomGunModel<Glock18Item> {
   public void setCustomAnimations(Glock18Item animatable, long instanceId, AnimationState<Glock18Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone bullet = this.getAnimationProcessor().getBone("bullet");
            GeoBone switch_ = this.getAnimationProcessor().getBone("kuaimanji");
            GunData data = GunData.from(stack);
            FireMode mode = data.selectedFireModeInfo().mode;
            if (mode == FireMode.SEMI) {
               switch_.setRotX(0.61086524F);
            }

            if (mode == FireMode.AUTO) {
               switch_.setRotX(0.0F);
            }

            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            gun.setPosX(1.23F * (float)zp);
            gun.setPosY(1.43F * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(7.0F * (float)zp + (float)(0.3F * zpz));
            gun.setScaleZ(1.0F - 0.55F * (float)zp);
            GeoBone body = this.getAnimationProcessor().getBone("gun");
            ClientEventHandler.handleShootAnimation(body, 1.25F, -2.0F, 1.35F, 2.5F, 1.3F, 1.0F, 0.2F, 1.2F);
            CrossHairOverlay.gunRot = body.getRotZ();
            GeoBone huatao = this.getAnimationProcessor().getBone("huatao");
            huatao.setPosZ(1.5F * (float)ClientEventHandler.boltMove);
            if (data.holdOpen.get()) {
               huatao.setPosZ(1.5F);
            }

            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 4.0F, 2.0F, 3.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.12 * zt);
            float numP = (float)(1.0 - 0.68 * zt);
            if (data.reload.time() > 0) {
               main.setRotX(numR * main.getRotX());
               main.setRotY(numR * main.getRotY());
               main.setRotZ(numR * main.getRotZ());
               main.setPosX(numP * main.getPosX());
               main.setPosY(numP * main.getPosY());
               main.setPosZ(numP * main.getPosZ());
               camera.setRotX(numR * camera.getRotX());
               camera.setRotY(numR * camera.getRotY());
               camera.setRotZ(numR * camera.getRotZ());
            }

            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 0.7F, 1.0F);
            GeoBone shell = this.getAnimationProcessor().getBone("shell");
            GeoBone barrel = this.getAnimationProcessor().getBone("guan");
            if (data.holdOpen.get()) {
               barrel.setRotX(0.06981317F);
               bullet.setScaleX(0.0F);
               bullet.setScaleY(0.0F);
               bullet.setScaleZ(0.0F);
               shell.setScaleX(0.0F);
               shell.setScaleY(0.0F);
               shell.setScaleZ(0.0F);
            } else {
               barrel.setRotX(0.0F);
               bullet.setScaleX(1.0F);
               bullet.setScaleY(1.0F);
               bullet.setScaleZ(1.0F);
               shell.setScaleX(1.0F);
               shell.setScaleY(1.0F);
               shell.setScaleZ(1.0F);
            }
         }
      }
   }
}
