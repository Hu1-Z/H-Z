package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.projectile.BasicGeoProjectileEntity
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

public class BasicProjectileContext<T extends Entity & BasicGeoProjectileEntity>(entity: Any, location: ResourceLocation, loop: Boolean) : BasicEntityContext(
      (T)entity, location
   ) {
   public final val loop: Boolean

   init {
      this.loop = loop
   }

   public override fun init(location: ResourceLocation) {
      val ani: java.util.List = ProjectileModelReloadListener.INSTANCE.getAnimation(location)

      for (entry in ani) {
         this.getAnimations().put(entry.getName(), entry)
      }
   }
}
