package com.atsuishio.superbwarfare.api.event

import com.atsuishio.superbwarfare.data.gun.GunData
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.Event
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.0")
public open class ReloadEvent private constructor(entity: Entity?, data: GunData) : Event {
   public final val entity: Entity?
   public final val data: GunData
   public final val stack: ItemStack

   init {
      this.entity = entity
      this.data = data
      this.stack = this.data.stack
   }

   public class Post(shooter: Entity?, data: GunData) : ReloadEvent(shooter, data)

   public class Pre(shooter: Entity?, data: GunData) : ReloadEvent(shooter, data)
}
