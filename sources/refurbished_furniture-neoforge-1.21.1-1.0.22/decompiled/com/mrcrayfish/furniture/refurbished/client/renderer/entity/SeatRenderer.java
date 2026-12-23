package com.mrcrayfish.furniture.refurbished.client.renderer.entity;

import com.mrcrayfish.furniture.refurbished.entity.Seat;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SeatRenderer extends EntityRenderer<Seat> {
   public SeatRenderer(Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(Seat seat) {
      return null;
   }
}
