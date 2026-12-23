package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.init.ModSounds
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult

public open class MelonBombEntity(type: EntityType<out MelonBombEntity>, level: Level) : DestroyableProjectile(type, level) {
   init {
      this.setExplosionRadiusValue(10.0F)
      this.setExplosionDamageValue(500.0F)
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Item = Items.MELON
      return var10000
   }

   public override fun canPassThroughFluid(): Boolean {
      return true
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      if (result.getEntity() !is MelonBombEntity) {
         val level: Level = this.level()
         if (level is ServerLevel
            && ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
            && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean
            && this.getExplosionDestroyValue()) {
            BlockPos.betweenClosedStream(AABB(result.getLocation(), result.getLocation()).inflate(5.0)).forEach({ p0: Any ->
               `$tmp0`(p0)
            })
         }

         super.afterHitEntity(result)
      }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      val level: Level = this.level()
      if (level is ServerLevel
         && ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
         && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean) {
         BlockPos.betweenClosedStream(AABB(result.getLocation(), result.getLocation()).inflate(5.0)).forEach({ p0: Any ->
            `$tmp0`(p0)
         })
      }

      super.afterHitBlock(result)
   }

   public open val maxHealth: Float
      public open get() {
         return 15.0F
      }


   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.SHELL_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.7F
   }
}
