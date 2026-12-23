package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.living.SenpaiEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

public class SenpaiContext(entity: SenpaiEntity) : BasicEntityContext(entity as Entity, ANIM) {
   public fun isRunner(): Boolean {
      return (this.getEntity() as SenpaiEntity).runner
   }

   public fun isMoving(): Boolean {
      val velocity: Vec3 = this.getEntity().getDeltaMovement()
      return (float)(Math.abs(velocity.x) + Math.abs(velocity.z)) / 2.0F > 0.015F
   }

   public companion object {
      public final val ANIM: ResourceLocation
   }
}
