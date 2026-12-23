package com.concorddeco.client;

import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.platform.Ids;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class AnimatedBlockModel extends GeoModel<AnimatedBlockEntity> {
   private final ResourceLocation model;
   private final ResourceLocation texture;
   private final ResourceLocation animation;
   private final DecoBlock.GeoRender render;

   public AnimatedBlockModel(DecoBlock definition) {
      this.model = Ids.of("concord_deco", "geo/block/" + definition.path() + ".geo.json");
      this.texture = Ids.of("concord_deco", "textures/block/" + definition.path() + ".png");
      this.animation = Ids.of("concord_deco", "animations/" + definition.path() + ".animation.json");
      this.render = definition.animation().render();
   }

   public ResourceLocation getModelResource(AnimatedBlockEntity animatable) {
      return this.model;
   }

   public ResourceLocation getTextureResource(AnimatedBlockEntity animatable) {
      return this.texture;
   }

   public ResourceLocation getAnimationResource(AnimatedBlockEntity animatable) {
      return this.animation;
   }

   public void setCustomAnimations(AnimatedBlockEntity animatable, long instanceId, AnimationState<AnimatedBlockEntity> animationState) {
      animatable.poseBones(this.getAnimationProcessor()::getBone, animationState.getPartialTick());
   }

   public RenderType getRenderType(AnimatedBlockEntity animatable, ResourceLocation texture) {
      return switch (this.render) {
         case CUTOUT -> RenderType.entityCutout(texture);
         case CUTOUT_NO_CULL -> RenderType.entityCutoutNoCull(texture);
         case TRANSLUCENT -> RenderType.entityTranslucent(texture);
         case TRANSLUCENT_CULL -> RenderType.entityTranslucentCull(texture);
      };
   }
}
