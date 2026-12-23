package fr.madu59.fwa.rendering.blockentity.sign;

import fr.madu59.fwa.api.animations.HangingSwing;

public interface SignRenderStateExt {
   void fwa$setSwing(HangingSwing var1);

   HangingSwing fwa$getSwing();

   int fwa$getDirection();

   void fwa$setDirection(int var1);
}
