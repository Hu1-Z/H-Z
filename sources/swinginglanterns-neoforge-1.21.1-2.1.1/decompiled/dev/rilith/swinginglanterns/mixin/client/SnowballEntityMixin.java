package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.ProjectileImpactHooks;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Snowball.class)
public class SnowballEntityMixin {
   @Inject(method = "onCollision", at = @At("HEAD"))
   private void swinginglanterns$trackSnowballLanternHit(HitResult hitResult, CallbackInfo ci) {
      Snowball self = (Snowball)this;
      ProjectileImpactHooks.trackProjectileCollision(self, hitResult);
   }
}
