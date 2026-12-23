package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.rifle.SksItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class SksItemModel extends CustomGunModel<SksItem> {
   public void setCustomAnimations(SksItem animatable, long instanceId, AnimationState<SksItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shuan = this.getAnimationProcessor().getBone("bolt2");
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            double fp = ClientEventHandler.boltMove;
            gun.setPosX(1.53F * (float)zp);
            gun.setPosY(0.34F * (float)zp - (float)(0.6F * zpz));
            gun.setPosZ(2.5F * (float)zp + (float)(0.5 * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            GunData data = GunData.from(stack);
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            ClientEventHandler.handleShootAnimation(shen, 1.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.5F, 0.8F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            shuan.setPosZ(3.0F * (float)fp);
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.92 * zt);
            float numP = (float)(1.0 - 0.88 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 0.7F, 1.2F);
            GeoBone shell = this.getAnimationProcessor().getBone("shell");
            if (data.holdOpen.get()) {
               shell.setScaleX(0.0F);
               shell.setScaleY(0.0F);
               shell.setScaleZ(0.0F);
               shuan.setPosZ(2.5F);
            } else {
               shell.setScaleX(1.0F);
               shell.setScaleY(1.0F);
               shell.setScaleZ(1.0F);
            }
         }
      }
   }
}
