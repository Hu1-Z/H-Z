package com.yuushya.entity;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class ChairEntityRender extends EntityRenderer<ChairEntity> {
   public ChairEntityRender(Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(ChairEntity entity) {
      return null;
   }
}
