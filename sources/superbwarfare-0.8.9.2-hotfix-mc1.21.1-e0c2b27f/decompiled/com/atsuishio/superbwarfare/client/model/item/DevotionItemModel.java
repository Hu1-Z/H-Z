package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.machinegun.DevotionItem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class DevotionItemModel extends CustomGunModel<DevotionItem> {
   public ResourceLocation getAnimationResource(DevotionItem animatable) {
      return Mod.loc("animations/devotion.animation.json");
   }

   public ResourceLocation getModelResource(DevotionItem animatable) {
      return Mod.loc("geo/devotion.geo.json");
   }

   public ResourceLocation getTextureResource(DevotionItem animatable) {
      return Mod.loc("textures/item/devotion.png");
   }

   public ResourceLocation getLODModelResource(DevotionItem animatable) {
      return Mod.loc("geo/lod/devotion.geo.json");
   }

   public ResourceLocation getLODTextureResource(DevotionItem animatable) {
      return Mod.loc("textures/item/lod/devotion.png");
   }

   public void setCustomAnimations(DevotionItem animatable, long instanceId, AnimationState<DevotionItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            GeoBone bolt = this.getAnimationProcessor().getBone("bolt2");
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            double fp = ClientEventHandler.boltMove;
            gun.setPosX(2.17F * (float)zp);
            gun.setPosY(0.17F * (float)zp - (float)(0.5 * zpz));
            gun.setPosZ(8.8F * (float)zp + (float)(0.6F * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            gun.setScaleZ(1.0F - 0.7F * (float)zp);
            GeoBone shen = this.getAnimationProcessor().getBone("shen");
            ClientEventHandler.handleShootAnimation(shen, 1.0F, -1.0F, 1.0F, 0.6F, 1.0F, 1.0F, 0.7F, 0.8F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            bolt.setPosZ(-2.0F * (float)fp);
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            if (ClientEventHandler.isProne(player)) {
               l.setRotX(1.5F);
               r.setRotX(1.5F);
            }

            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.82 * zt);
            float numP = (float)(1.0 - 0.78 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.0F, 0.55F);
         }
      }
   }
}
