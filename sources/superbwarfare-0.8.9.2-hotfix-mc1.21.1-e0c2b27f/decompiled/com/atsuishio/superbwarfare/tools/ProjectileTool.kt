package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.projectile.IBulletProperties
import com.atsuishio.superbwarfare.init.ModDamageTypes
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level.ExplosionInteraction
import net.minecraft.world.phys.Vec3

public object ProjectileTool {
   @JvmStatic
   public fun causeCustomExplode(projectile: Projectile, source: DamageSource?, target: Entity, damage: Float, radius: Float) {
      val explosion: CustomExplosion.Builder = CustomExplosion.Builder(projectile as Entity)
         .damageSource(source)
         .damage(damage)
         .radius(radius)
         .position(Vec3(target.getX(), target.getY() + 0.5 * (double)target.getBbHeight(), target.getZ()))
         .particlePosition(projectile.position().add(projectile.getDeltaMovement().scale(0.5)))
         if (projectile is IBulletProperties) {
         explosion.beast((projectile as IBulletProperties).isBeast())
      }

      explosion.explode()
      val pos: Vec3 = projectile.position().add(projectile.getDeltaMovement().scale(0.5))
      if (projectile.level() is ServerLevel) {
         projectile.level()
            .explode(
               if (source != null) source.getEntity() else null,
               pos.x,
               pos.y,
               pos.z,
               0.5F * radius,
               if (ExplosionConfig.EXPLOSION_DESTROY.get()) ExplosionInteraction.BLOCK else ExplosionInteraction.NONE
            )
         }

      projectile.discard()
   }

   @JvmStatic
   public fun causeCustomExplode(projectile: Projectile, target: Entity, damage: Float, radius: Float) {
      val var10001: RegistryAccess = projectile.level().registryAccess()
      causeCustomExplode(projectile, ModDamageTypes.causeCustomExplosionDamage(var10001, projectile as Entity, projectile.getOwner()), target, damage, radius)
   }

   @JvmStatic
   public fun causeCustomExplode(projectile: Projectile, damage: Float, radius: Float) {
      causeCustomExplode(projectile, projectile as Entity, damage, radius)
   }
}
