package ru.liko.warbornrenewed.content.armorset;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class WarbornArmorModel extends GeoModel<WarbornArmorItem> {
   private final ArmorVisualSpec visuals;

   public WarbornArmorModel(ArmorVisualSpec visuals) {
      this.visuals = visuals;
   }

   @Nullable
   public ResourceLocation getAnimationResource(WarbornArmorItem animatable) {
      return this.visuals.animation();
   }

   public ResourceLocation getModelResource(WarbornArmorItem animatable) {
      return this.visuals.model();
   }

   public ResourceLocation getTextureResource(WarbornArmorItem animatable) {
      return this.visuals.texture();
   }
}
