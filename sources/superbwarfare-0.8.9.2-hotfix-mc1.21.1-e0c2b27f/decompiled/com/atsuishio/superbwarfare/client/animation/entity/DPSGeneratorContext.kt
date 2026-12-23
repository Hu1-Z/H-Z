package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

public class DPSGeneratorContext(entity: DPSGeneratorEntity) : BasicEntityContext(entity as Entity, ANIM) {
   public fun isDown(): Boolean {
      return (this.getEntity() as DPSGeneratorEntity).downTime > 0
   }

   public companion object {
      public final val ANIM: ResourceLocation
   }
}
