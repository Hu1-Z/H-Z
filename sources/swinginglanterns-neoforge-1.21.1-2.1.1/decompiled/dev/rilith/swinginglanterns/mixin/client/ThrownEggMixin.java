package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.ProjectileImpactHooks;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownEgg.class)
public class ThrownEggMixin {
   @Inject(method = "onCollision", at = @At("HEAD"))
   private void swinginglanterns$trackEggLanternHit(HitResult hitResult, CallbackInfo ci) {
      ThrownEgg self = (ThrownEgg)this;
      ProjectileImpactHooks.trackProjectileCollision(self, hitResult);
   }
}
