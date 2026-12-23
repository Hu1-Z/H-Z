package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.launcher.JavelinItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class JavelinItemModel extends CustomGunModel<JavelinItem> {
   public void setCustomAnimations(JavelinItem animatable, long instanceId, AnimationState<JavelinItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            gun.setPosX(1.66F * (float)zp + (float)(0.2F * zpz));
            gun.setPosY(5.5F * (float)zp + (float)(0.8F * zpz));
            gun.setPosZ(15.9F * (float)zp);
            gun.setScaleZ(1.0F - 0.8F * (float)zp);
            gun.setRotZ(-0.08290314F * (float)zp + (float)(0.02F * zpz));
            ClientEventHandler.handleShootAnimation(shen, 1.25F, 1.7F, 2.0F, 2.5F, 1.3F, 1.0F, 0.4F, 0.55F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 4.0F, 0.0F, 2.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
