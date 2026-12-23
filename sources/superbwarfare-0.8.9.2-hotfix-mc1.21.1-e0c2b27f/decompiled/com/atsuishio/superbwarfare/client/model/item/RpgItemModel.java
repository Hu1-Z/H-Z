package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.launcher.RpgItem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class RpgItemModel extends CustomGunModel<RpgItem> {
   public ResourceLocation getAnimationResource(RpgItem animatable) {
      return Mod.loc("animations/rpg.animation.json");
   }

   public ResourceLocation getModelResource(RpgItem animatable) {
      return Mod.loc("geo/rpg.geo.json");
   }

   public ResourceLocation getTextureResource(RpgItem animatable) {
      return Mod.loc("textures/item/rpg.png");
   }

   public ResourceLocation getLODModelResource(RpgItem animatable) {
      return Mod.loc("geo/lod/rpg.geo.json");
   }

   public ResourceLocation getLODTextureResource(RpgItem animatable) {
      return Mod.loc("textures/item/lod/rpg.png");
   }

   public void setCustomAnimations(RpgItem animatable, long instanceId, AnimationState<RpgItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone shen = this.getAnimationProcessor().getBone("rpg");
            GeoBone hammer = this.getAnimationProcessor().getBone("hammer");
            GunData data = GunData.from(stack);
            if (data.closeHammer.get()) {
               hammer.setRotX((float) (-Math.PI / 2));
            }

            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            ClientEventHandler.handleShootAnimation(shen, 1.0F, -0.4F, 1.2F, 1.3F, 1.0F, 1.0F, 0.5F, 0.7F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            gun.setPosX(0.91F * (float)zp);
            gun.setPosY(-0.04F * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(2.0F * (float)zp + (float)(0.15F * zpz));
            gun.setRotZ(0.45F * (float)zp + (float)(0.02F * zpz));
            gun.setScaleZ(1.0F - 0.5F * (float)zp);
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, true);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.82 * zt);
            float numP = (float)(1.0 - 0.78 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}
