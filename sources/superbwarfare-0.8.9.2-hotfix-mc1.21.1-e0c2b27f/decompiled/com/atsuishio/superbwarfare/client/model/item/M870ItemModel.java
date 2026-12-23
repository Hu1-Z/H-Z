package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.shotgun.M870Item;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class M870ItemModel extends CustomGunModel<M870Item> {
   public void setCustomAnimations(M870Item animatable, long instanceId, AnimationState<M870Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);

            float posY = switch (type) {
               case 1 -> -0.1F;
               default -> 1.12F;
            };
            gun.setPosX(1.7F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(1.5F * (float)zp + (float)(0.9F * zpz));
            gun.setRotZ((float)(0.02F * zpz));
            gun.setScaleZ(1.0F - 0.2F * (float)zp);
            ClientEventHandler.handleShootAnimation(shen, 0.5F, 2.0F, 3.0F, 2.5F, 0.3F, 0.5F, 0.4F, 0.45F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), -2.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("main");
            float numR = (float)(1.0 - 0.72 * zt);
            float numP = (float)(1.0 - 0.82 * zt);
            if (GunData.from(stack).reloading()) {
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
         }
      }
   }
}
