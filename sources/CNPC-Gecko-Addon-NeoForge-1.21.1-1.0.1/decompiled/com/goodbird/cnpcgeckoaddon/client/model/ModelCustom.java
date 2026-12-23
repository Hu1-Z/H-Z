package com.goodbird.cnpcgeckoaddon.client.model;

import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ModelCustom extends GeoModel<EntityCustomModel> {
   public ResourceLocation getAnimationResource(EntityCustomModel animatable) {
      return !GeckoLibCache.getBakedAnimations().containsKey(animatable.animResLoc)
         ? ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "animations/none.animations.json")
         : animatable.animResLoc;
   }

   public ResourceLocation getModelResource(EntityCustomModel animatable) {
      if (!GeckoLibCache.getBakedModels().containsKey(animatable.modelResLoc)) {
         return ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "geo/modelnotfound.geo.json");
      } else {
         return !GeckoLibCache.getBakedAnimations().containsKey(animatable.animResLoc)
            ? ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "geo/animfilenotfound.geo.json")
            : animatable.modelResLoc;
      }
   }

   public ResourceLocation getTextureResource(EntityCustomModel animatable) {
      if (!GeckoLibCache.getBakedModels().containsKey(animatable.modelResLoc)) {
         return ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "textures/model/alphabet.png");
      } else {
         return !GeckoLibCache.getBakedAnimations().containsKey(animatable.animResLoc)
            ? ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "textures/model/alphabet.png")
            : animatable.textureResLoc;
      }
   }

   public void setCustomAnimations(EntityCustomModel animatable, long instanceId, AnimationState<EntityCustomModel> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      GeoBone head = this.getAnimationProcessor().getBone(animatable.headBoneName);
      if (head != null) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         head.setRotX(entityData.headPitch() * (float) (Math.PI / 180.0));
         head.setRotY(entityData.netHeadYaw() * (float) (Math.PI / 180.0));
      }
   }
}
