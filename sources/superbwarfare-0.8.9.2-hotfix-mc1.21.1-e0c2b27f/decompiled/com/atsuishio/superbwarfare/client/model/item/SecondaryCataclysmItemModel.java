package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.launcher.SecondaryCataclysmItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class SecondaryCataclysmItemModel extends CustomGunModel<SecondaryCataclysmItem> {
   public void setCustomAnimations(SecondaryCataclysmItem animatable, long instanceId, AnimationState<SecondaryCataclysmItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            double fp = ClientEventHandler.boltMove;
            gun.setPosX(0.9F * (float)zp);
            gun.setPosY(0.15F * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(6.0F * (float)zp + (float)(0.3F * zpz));
            gun.setScaleZ(1.0F - 0.35F * (float)zp);
            ClientEventHandler.handleShootAnimation(shen, 1.25F, 1.7F, 2.0F, 2.5F, 1.3F, 1.0F, 0.4F, 0.55F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            GeoBone bolt = this.getAnimationProcessor().getBone("bolt");
            GeoBone lun = this.getAnimationProcessor().getBone("lun");
            bolt.setPosZ(6.0F * (float)fp);
            lun.setRotZ(45.0F * (float)Mth.clamp(ClientEventHandler.firePosTimer, 0.0, 1.0) * (float) (Math.PI / 180.0));
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.12 * zt);
            float numP = (float)(1.0 - 0.68 * zt);
            GunData data = GunData.from(stack);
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
         }
      }
   }
}
