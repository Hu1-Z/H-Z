package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.sniper.SentinelItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class SentinelItemModel extends CustomGunModel<SentinelItem> {
   public void setCustomAnimations(SentinelItem animatable, long instanceId, AnimationState<SentinelItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            GeoBone scope = this.getAnimationProcessor().getBone("scope2");
            GeoBone ammo = this.getAnimationProcessor().getBone("ammobar");
            GeoBone cb = this.getAnimationProcessor().getBone("chamber2");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            gun.setPosX(2.928F * (float)zp);
            gun.setPosY(-0.062F * (float)zp - (float)(0.1F * zpz));
            gun.setPosZ(10.0F * (float)zp + (float)(0.3F * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            gun.setScaleZ(1.0F - 0.7F * (float)zp);
            scope.setScaleZ(1.0F - 0.8F * (float)zp);
            GunData data = GunData.from(stack);
            ClientEventHandler.handleShootAnimation(shen, 1.25F, 2.0F, 3.0F, 2.5F, 1.3F, 1.0F, 0.4F, 0.55F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            if (data.currentAvailableShots(player) <= 5) {
               ammo.setScaleX(data.currentAvailableShots(player) / 5.0F);
            }

            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.9 * zt);
            float numP = (float)(1.0 - 0.98 * zt);
            if (data.reload.time() > 0 || data.charging()) {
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
