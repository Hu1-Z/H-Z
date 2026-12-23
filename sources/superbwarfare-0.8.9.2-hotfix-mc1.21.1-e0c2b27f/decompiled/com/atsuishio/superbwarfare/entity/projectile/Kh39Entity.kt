package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public open class Kh39Entity(type: EntityType<out Kh39Entity>, level: Level) : Agm65Entity(type, level), BasicGeoProjectileEntity {
   public final val anim: BasicProjectileAnimationInstance<*>? =
      if (this.level().isClientSide) BasicProjectileAnimationInstance(this as Entity, false, 2, null) else null

   public override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      return this.anim
   }
}
