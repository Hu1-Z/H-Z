package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.machinegun.MinigunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class MinigunItemModel extends CustomGunModel<MinigunItem> {
   private static float rotZ = 0.0F;

   public void setCustomAnimations(MinigunItem animatable, long instanceId, AnimationState<MinigunItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("barrel");
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            GunData data = GunData.from(stack);
            int rpm = data.get(GunProp.RPM);
            float heat = (float)data.heat.get();

            for (int i = 1; i <= 6; i++) {
               GeoBone bone = this.getAnimationProcessor().getBone("barrel" + i + "_illuminated");
               bone.setScaleZ(heat / 2.0F);
            }

            rotZ = rotZ + times * -0.14F * (rpm / 1200.0F) * ClientEventHandler.holdingFireKeyTicks;
            gun.setRotZ(rotZ);
            ClientEventHandler.handleShootAnimation(shen, 1.0F, -0.4F, 1.2F, 1.3F, 1.0F, 1.0F, 0.0F, 0.7F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 7.0F, 1.0F, 3.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
