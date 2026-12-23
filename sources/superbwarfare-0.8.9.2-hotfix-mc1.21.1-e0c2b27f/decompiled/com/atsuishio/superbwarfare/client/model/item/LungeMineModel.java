package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.LungeMine;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public class LungeMineModel extends GeoModel<LungeMine> {
   public ResourceLocation getAnimationResource(LungeMine animatable) {
      return Mod.loc("animations/lunge_mine.animation.json");
   }

   public ResourceLocation getModelResource(LungeMine animatable) {
      return Mod.loc("geo/lunge_mine.geo.json");
   }

   public ResourceLocation getTextureResource(LungeMine animatable) {
      return Mod.loc("textures/item/lunge_mine.png");
   }

   public void setCustomAnimations(LungeMine animatable, long instanceId, AnimationState animationState) {
      GeoBone camera = this.getAnimationProcessor().getBone("camera");
      ClientEventHandler.handleReloadShake(
         (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
      );
   }
}
