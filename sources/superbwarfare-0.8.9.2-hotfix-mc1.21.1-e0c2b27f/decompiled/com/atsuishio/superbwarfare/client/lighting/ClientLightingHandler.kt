package com.atsuishio.superbwarfare.client.lighting

import com.atsuishio.superbwarfare.entity.projectile.IBulletProperties
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object ClientLightingHandler {
   @JvmStatic
   public fun handleProjectileTick(entity: Entity) {
      ProjectileLightHelper.emitTrailLight(entity)
   }

   @JvmStatic
   public fun handleProjectileAdded(entity: Entity) {
      val owner: Entity = if ((entity as? Projectile) != null) (entity as? Projectile).getOwner() else null
      if (owner != Minecraft.getInstance().player && owner is LivingEntity) {
         val launchFlash: MuzzleFlashHelper.FlashParams = MuzzleFlashHelper.calculateFromOwner(owner as LivingEntity)
         if (launchFlash != null) {
            val direction: Vec3 = if ((entity as Projectile).getDeltaMovement().lengthSqr() > 1.0E-6)
               (entity as Projectile).getDeltaMovement()
               else
               (owner as LivingEntity).getLookAngle()
               val var10000: Vec3 = entity.position()
            MuzzleFlashHelper.spawnFlashCone(var10000, direction, launchFlash)
         }
      }

      val var5: MuzzleFlashHelper.FlashParams = ProjectileLightHelper.getLaunchFlash(entity)
      if (var5 != null) {
         var var9: Vec3
         if (entity.getDeltaMovement().lengthSqr() > 1.0E-6) {
            var9 = entity.getDeltaMovement()
         } else {
            run label64@{
               val var7: Projectile = entity as? Projectile
               if ((entity as? Projectile) != null) {
                  val var8: Entity = var7.getOwner()
                  if (var8 != null) {
                     var9 = var8.getLookAngle()
                     if (var9 != null) {
                        return@label64
                     }
                  }
               }

               var9 = entity.getDeltaMovement()
            }
         }

         val var10: Vec3 = entity.position()
         MuzzleFlashHelper.spawnFlashCone(var10, var9, var5)
      }
   }

   @JvmStatic
   public fun handleProjectileRemoved(entity: Entity) {
      val var10000: BlockPos = entity.blockPosition()
      LightPositionRegistry.removeAround(var10000, 2)
      val radius: Float = INSTANCE.getExplosionRadius(entity)
      if (radius > 0.0F) {
         val var2: Level = entity.level()
         val var10001: Vec3 = entity.position()
         ProjectileLightHelper.emitExplosionFlashDirect(var2, var10001, radius)
      }
   }

   private fun getExplosionRadius(entity: Entity): Float {
      return if ((entity as? IBulletProperties) != null) (entity as? IBulletProperties).getExplosionRadius() else 0.0F
   }
}
