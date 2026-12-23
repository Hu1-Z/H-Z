package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.SwingingLanternsWindCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "dev.rilith.swinginglanterns.client.render.LanternCollisionPhysics", remap = false)
public abstract class SwingingLanternsPhysicsWindLimitMixin {
   @ModifyConstant(method = {"setWindTarget", "beginXpbdStep"}, constant = @Constant(floatValue = 24.0F), require = 0, remap = false)
   private static float livingwind$windTiltMax(float original) {
      return SwingingLanternsWindCompat.extendsPhysicsWindRange() ? 34.0F : original;
   }

   @ModifyConstant(method = {"setWindTarget", "beginXpbdStep"}, constant = @Constant(floatValue = -24.0F), require = 0, remap = false)
   private static float livingwind$windTiltMin(float original) {
      return SwingingLanternsWindCompat.extendsPhysicsWindRange() ? -34.0F : original;
   }
}
