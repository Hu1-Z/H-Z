package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.living.TargetEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

public class TargetContext(entity: TargetEntity) : BasicEntityContext(entity as Entity, ANIM) {
   public fun isDown(): Boolean {
      return (this.getEntity() as TargetEntity).downTime > 0
   }

   public companion object {
      public final val ANIM: ResourceLocation
   }
}
