package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.mixin.ExplosionAccess;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Explosion.class)
public abstract class ExplosionMixin implements ExplosionAccess {
   @Shadow
   @Final
   private float radius;

   @Unique
   @Override
   public float superbwarfare$getRadius() {
      return this.radius;
   }
}
