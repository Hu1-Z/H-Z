package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.ProjectileImpactHooks;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public class ProjectileEntityMixin {
   @Inject(method = "onCollision", at = @At("HEAD"))
   private void swinginglanterns$trackProjectileLanternHit(HitResult hitResult, CallbackInfo ci) {
      Projectile self = (Projectile)this;
      ProjectileImpactHooks.trackProjectileCollision(self, hitResult);
   }
}
