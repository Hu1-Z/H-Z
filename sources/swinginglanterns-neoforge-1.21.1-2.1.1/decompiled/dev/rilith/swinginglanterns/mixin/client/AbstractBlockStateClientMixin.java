package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.ProjectileImpactHooks;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockStateBase.class)
public class AbstractBlockStateClientMixin {
   @Inject(method = "onProjectileHit", at = @At("HEAD"))
   private void swinginglanterns$trackVanillaProjectileHitbox(Level world, BlockState state, BlockHitResult hit, Projectile projectile, CallbackInfo ci) {
      ProjectileImpactHooks.trackProjectileCollision(projectile, hit);
   }
}
