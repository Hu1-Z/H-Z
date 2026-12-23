package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.smg.Mp5Item;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Mp5ItemModel extends CustomGunModel<Mp5Item> {
   public void setCustomAnimations(Mp5Item animatable, long instanceId, AnimationState<Mp5Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);

            float posY = switch (type) {
               case 1 -> 0.37F;
               case 2 -> -0.62F;
               default -> 1.07F;
            };

            float scaleZ = switch (type) {
               case 0, 1 -> 0.3F;
               case 2 -> 0.8F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 4.0F;
               case 1 -> 5.1F;
               case 2 -> 8.0F;
               default -> 0.0F;
            };
            gun.setPosX(2.71F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.3F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            scope2.setScaleZ(1.0F - 0.8F * (float)zp);
            GeoBone shen;
            if (zt < 0.5) {
               shen = this.getAnimationProcessor().getBone("fireRootNormal");
            } else {
               shen = switch (type) {
                  case 0 -> this.getAnimationProcessor().getBone("fireRoot0");
                  case 1 -> this.getAnimationProcessor().getBone("fireRoot1");
                  case 2 -> this.getAnimationProcessor().getBone("fireRoot2");
                  default -> this.getAnimationProcessor().getBone("fireRootNormal");
               };
            }

            ClientEventHandler.handleShootAnimation(shen, 0.45F, -0.95F, 0.85F, 0.8F, 0.5F, 0.3F, 0.5F, 0.85F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.92 * zt);
            float numP = (float)(1.0 - 0.88 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.2F, 0.45F);
         }
      }
   }
}
