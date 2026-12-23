package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import net.minecraft.resources.ResourceLocation

public open class Ptkm1rContext(entity: Ptkm1rEntity) : BasicEntityContext(entity, ANIM) {
   public override fun init(location: ResourceLocation) {
      val ani: java.util.List = ProjectileModelReloadListener.INSTANCE.getAnimation(location)

      for (entry in ani) {
         this.getAnimations().put(entry.getName(), entry)
      }
   }

   public companion object {
      public final val ANIM: ResourceLocation
   }
}
