package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.machinegun.M2HBItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class M2HBItemModel extends CustomGunModel<M2HBItem> {
   public void setCustomAnimations(M2HBItem animatable, long instanceId, AnimationState<M2HBItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone b1 = this.getAnimationProcessor().getBone("b1");
            GeoBone b2 = this.getAnimationProcessor().getBone("b2");
            GeoBone b3 = this.getAnimationProcessor().getBone("b3");
            GeoBone b4 = this.getAnimationProcessor().getBone("b4");
            GeoBone b5 = this.getAnimationProcessor().getBone("b5");
            int ammo = GunData.from(stack).ammo.get();
            boolean flag = GunData.from(stack).hideBulletChain.get();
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

            GeoBone shen = this.getAnimationProcessor().getBone("fireRootNormal");
            ClientEventHandler.handleShootAnimation(shen, 1.25F, 1.7F, 2.0F, 1.5F, 1.3F, 1.0F, 0.0F, 0.55F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 4.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.0F, 0.45F);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
