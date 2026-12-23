package net.luckystudio.cozyhome.entity.custom;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SeatRenderer extends EntityRenderer<SeatEntity> {
   public SeatRenderer(Context ctx) {
      super(ctx);
   }

   public ResourceLocation getTexture(SeatEntity entity) {
      return null;
   }
}
