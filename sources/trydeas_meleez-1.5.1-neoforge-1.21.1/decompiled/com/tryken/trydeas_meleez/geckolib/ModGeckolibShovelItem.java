package com.tryken.trydeas_meleez.geckolib;

import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ModGeckolibShovelItem extends ShovelItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public final String modelResource;
   public final String textureResource;
   public final String animationResource;
   private final GeoModel<ModGeckolibShovelItem> geoModel;

   public ModGeckolibShovelItem(Tier pTier, float attackDamage, float attackSpeed, Properties pProperties, String model, String texture, String animation) {
      super(pTier, pProperties.attributes(ShovelItem.createAttributes(pTier, attackDamage, attackSpeed)));
      this.modelResource = model;
      this.textureResource = texture;
      this.animationResource = animation;
      this.geoModel = new GeoModel<ModGeckolibShovelItem>() {
         public ResourceLocation getModelResource(ModGeckolibShovelItem animatable) {
            return ResourceLocation.parse(animatable.modelResource);
         }

         public ResourceLocation getTextureResource(ModGeckolibShovelItem animatable) {
            return ResourceLocation.parse(animatable.textureResource);
         }

         public ResourceLocation getAnimationResource(ModGeckolibShovelItem animatable) {
            return ResourceLocation.parse(animatable.animationResource);
         }
      };
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   public void registerControllers(ControllerRegistrar controllers) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(new GeoRenderProvider() {
         private GeoItemRenderer<ModGeckolibShovelItem> renderer;

         public GeoItemRenderer<ModGeckolibShovelItem> getGeoItemRenderer() {
            if (this.renderer == null) {
               this.renderer = new GeoItemRenderer(ModGeckolibShovelItem.this.geoModel);
            }

            return this.renderer;
         }
      });
   }
}
