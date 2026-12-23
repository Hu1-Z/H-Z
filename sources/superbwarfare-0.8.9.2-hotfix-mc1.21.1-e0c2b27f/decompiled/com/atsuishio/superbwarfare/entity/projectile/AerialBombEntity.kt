package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

public open class AerialBombEntity(type: EntityType<out AerialBombEntity>, level: Level) : DestroyableProjectile(type, level) {
   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.MEDIUM_AERIAL_BOMB.get()
      return var10000 as Item
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.SHELL_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.7F
   }

   public override fun canPassThroughFluid(): Boolean {
      return true
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      val entity: Entity = result.getEntity()
      val owner: Entity = this.getOwner()
      if (!(entity == owner) && (owner == null || !(entity == owner.getVehicle())) && entity !is AerialBombEntity) {
         if (this.level() is ServerLevel) {
            if (ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
               && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean
               && this.getExplosionDestroyValue()) {
               BlockPos.betweenClosedStream(AABB(result.getLocation(), result.getLocation()).inflate(5.0)).forEach({ p0: Any ->
                  `$tmp0`(p0)
               })
            }

            val var10001: Vec3 = result.getLocation()
            this.causeExplode(var10001)
            this.discard()
         }
      }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      if (this.level() is ServerLevel) {
         if (ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
            && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean
            && this.getExplosionDestroyValue()) {
            BlockPos.betweenClosedStream(AABB(result.getLocation(), result.getLocation()).inflate(5.0)).forEach({ p0: Any ->
               `$tmp0`(p0)
            })
         }

         val var10001: Vec3 = result.getLocation()
         this.causeExplode(var10001)
         this.discard()
      }
   }
}
