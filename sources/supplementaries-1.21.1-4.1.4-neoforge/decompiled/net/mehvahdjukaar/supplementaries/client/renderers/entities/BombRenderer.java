package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import net.mehvahdjukaar.supplementaries.common.entities.BombEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class BombRenderer extends ImprovedThrownItemRenderer<BombEntity> {
   private static final float BABY_SCALE = 0.55F;

   public BombRenderer(Context context) {
      super(context, 1.0F);
   }

   protected float getScale(BombEntity entity) {
      return entity.getBombType() == BombEntity.BombType.BLUE_BABY ? 0.55F : this.scale;
   }
}
