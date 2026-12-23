package com.vinlanx.explosionoverhaul;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class VinlanxTheLightModel<T extends GeoAnimatable> extends GeoModel<T> {
   private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "geo/vinlanxthelight.geo.json");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "textures/block/vinlanxthelight.png");
   private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "animations/vinlanxthelight.animation.json");

   public ResourceLocation getModelResource(T animatable) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(T animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(T animatable) {
      return ANIMATION;
   }
}
