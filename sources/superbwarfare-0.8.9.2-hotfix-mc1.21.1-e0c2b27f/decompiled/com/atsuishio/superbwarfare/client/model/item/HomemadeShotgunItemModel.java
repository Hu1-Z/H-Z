package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.shotgun.HomemadeShotgunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class HomemadeShotgunItemModel extends CustomGunModel<HomemadeShotgunItem> {
   public void setCustomAnimations(HomemadeShotgunItem animatable, long instanceId, AnimationState<HomemadeShotgunItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone fireRoot = this.getAnimationProcessor().getBone("fireRoot");
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            gun.setPosX(3.725F * (float)zp);
            gun.setPosY(1.5F * (float)zp - (float)(0.4F * zpz));
            gun.setPosZ(1.2F * (float)zp + (float)(0.3F * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            ClientEventHandler.handleShootAnimation(fireRoot, 1.25F, -2.0F, 2.5F, 4.5F, 1.3F, 1.0F, 0.2F, 0.55F);
            CrossHairOverlay.gunRot = fireRoot.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 1.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.42 * zt);
            float numP = (float)(1.0 - 0.48 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
