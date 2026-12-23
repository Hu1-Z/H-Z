package com.goodbird.cnpcgeckoaddon.client.model;

import com.goodbird.cnpcgeckoaddon.tile.TileEntityCustomModel;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;

public class TileModelCustom extends GeoModel<TileEntityCustomModel> {
   public ResourceLocation getAnimationResource(TileEntityCustomModel animatable) {
      return !GeckoLibCache.getBakedAnimations().containsKey(animatable.animResLoc)
         ? ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "animations/none.animations.json")
         : animatable.animResLoc;
   }

   public ResourceLocation getModelResource(TileEntityCustomModel animatable) {
      if (!GeckoLibCache.getBakedModels().containsKey(animatable.modelResLoc)) {
         return ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "geo/modelnotfound.geo.json");
      } else {
         return !GeckoLibCache.getBakedAnimations().containsKey(animatable.animResLoc)
            ? ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "geo/animfilenotfound.geo.json")
            : animatable.modelResLoc;
      }
   }

   public ResourceLocation getTextureResource(TileEntityCustomModel animatable) {
      if (!GeckoLibCache.getBakedModels().containsKey(animatable.modelResLoc)) {
         return ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "textures/model/alphabet.png");
      } else {
         return !GeckoLibCache.getBakedAnimations().containsKey(animatable.animResLoc)
            ? ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "textures/model/alphabet.png")
            : animatable.textureResLoc;
      }
   }
}
