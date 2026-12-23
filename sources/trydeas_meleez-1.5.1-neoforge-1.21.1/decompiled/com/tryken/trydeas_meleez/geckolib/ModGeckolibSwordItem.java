package com.tryken.trydeas_meleez.geckolib;

import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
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

public class ModGeckolibSwordItem extends SwordItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public final String modelResource;
   public final String textureResource;
   public final String animationResource;
   private final GeoModel<ModGeckolibSwordItem> geoModel;

   public ModGeckolibSwordItem(Tier pTier, int attackDamage, float attackSpeed, Properties pProperties, String model, String texture, String animation) {
      super(pTier, pProperties.attributes(SwordItem.createAttributes(pTier, attackDamage, attackSpeed)));
      this.modelResource = model;
      this.textureResource = texture;
      this.animationResource = animation;
      this.geoModel = new GeoModel<ModGeckolibSwordItem>() {
         public ResourceLocation getModelResource(ModGeckolibSwordItem animatable) {
            return ResourceLocation.parse(animatable.modelResource);
         }

         public ResourceLocation getTextureResource(ModGeckolibSwordItem animatable) {
            return ResourceLocation.parse(animatable.textureResource);
         }

         public ResourceLocation getAnimationResource(ModGeckolibSwordItem animatable) {
            return ResourceLocation.parse(animatable.animationResource);
         }
      };
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   public Component getName(ItemStack stack) {
      return WeaponRarityHelper.formatName(stack, super.getName(stack));
   }

   public void registerControllers(ControllerRegistrar controllers) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(new GeoRenderProvider() {
         private GeoItemRenderer<ModGeckolibSwordItem> renderer;

         public GeoItemRenderer<ModGeckolibSwordItem> getGeoItemRenderer() {
            if (this.renderer == null) {
               this.renderer = new GeoItemRenderer(ModGeckolibSwordItem.this.geoModel);
            }

            return this.renderer;
         }
      });
   }
}
