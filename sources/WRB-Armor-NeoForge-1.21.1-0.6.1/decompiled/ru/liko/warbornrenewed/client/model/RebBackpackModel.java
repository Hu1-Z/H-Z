package ru.liko.warbornrenewed.client.model;

import net.minecraft.resources.ResourceLocation;
import ru.liko.warbornrenewed.Warbornrenewed;
import ru.liko.warbornrenewed.content.item.RebBackpackItem;
import software.bernie.geckolib.model.GeoModel;

public class RebBackpackModel extends GeoModel<RebBackpackItem> {
   private static final ResourceLocation MODEL = Warbornrenewed.id("geo/reb-backpack.geo.json");
   private static final ResourceLocation ANIMATION = null;
   private final ResourceLocation texture;

   public RebBackpackModel(RebBackpackItem item) {
      this.texture = item.getTextureLocation();
   }

   public RebBackpackModel(String variantId) {
      this.texture = Warbornrenewed.id("textures/reb-backpack-" + variantId + ".png");
   }

   public ResourceLocation getModelResource(RebBackpackItem animatable) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(RebBackpackItem animatable) {
      return this.texture;
   }

   public ResourceLocation getAnimationResource(RebBackpackItem animatable) {
      return ANIMATION;
   }

   public static ResourceLocation getModelPath() {
      return MODEL;
   }
}
