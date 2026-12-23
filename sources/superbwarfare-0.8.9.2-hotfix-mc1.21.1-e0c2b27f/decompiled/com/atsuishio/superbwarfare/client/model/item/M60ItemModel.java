package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.machinegun.M60Item;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class M60ItemModel extends CustomGunModel<M60Item> {
   public void setCustomAnimations(M60Item animatable, long instanceId, AnimationState<M60Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            GeoBone tiba = this.getAnimationProcessor().getBone("tiba");
            GeoBone b1 = this.getAnimationProcessor().getBone("b1");
            GeoBone b2 = this.getAnimationProcessor().getBone("b2");
            GeoBone b3 = this.getAnimationProcessor().getBone("b3");
            GeoBone b4 = this.getAnimationProcessor().getBone("b4");
            GeoBone b5 = this.getAnimationProcessor().getBone("b5");
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            if (ClientEventHandler.isProne(player)) {
               l.setRotX(1.5F);
               r.setRotX(1.5F);
            }

            GunData data = GunData.from(stack);
            int ammo = data.ammo.get();
            boolean flag = data.hideBulletChain.get();
            if (ammo < 5 && flag) {
               b5.setScaleX(0.0F);
               b5.setScaleY(0.0F);
               b5.setScaleZ(0.0F);
            }

            if (ammo < 4 && flag) {
               b4.setScaleX(0.0F);
               b4.setScaleY(0.0F);
               b4.setScaleZ(0.0F);
            }

            if (ammo < 3 && flag) {
               b3.setScaleX(0.0F);
               b3.setScaleY(0.0F);
               b3.setScaleZ(0.0F);
            }

            if (ammo < 2 && flag) {
               b2.setScaleX(0.0F);
               b2.setScaleY(0.0F);
               b2.setScaleZ(0.0F);
            }

            if (ammo < 1 && flag) {
               b1.setScaleX(0.0F);
               b1.setScaleY(0.0F);
               b1.setScaleZ(0.0F);
            }

            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            gun.setPosX(3.74F * (float)zp);
            gun.setPosY(-0.1F * (float)zp - (float)(0.1F * zpz));
            gun.setPosZ(3.24F * (float)zp + (float)(0.3F * zpz));
            gun.setRotZ(-0.087F * (float)zp + (float)(0.05F * zpz));
            ClientEventHandler.handleShootAnimation(shen, 0.7F, -0.4F, 1.5F, 1.1F, 1.0F, 1.0F, 0.7F, 0.7F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 3.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.88 * zt);
            float numP = (float)(1.0 - 0.28 * zt);
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.0F, 0.45F);
            GeoBone shell = this.getAnimationProcessor().getBone("shell");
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
               shell.setScaleX(0.0F);
               shell.setScaleY(0.0F);
               shell.setScaleZ(0.0F);
            } else {
               shell.setScaleX(1.0F);
               shell.setScaleY(1.0F);
               shell.setScaleZ(1.0F);
            }

            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
