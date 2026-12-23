package com.atsuishio.superbwarfare.api.event

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.neoforged.bus.api.Event
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.9")
public open class ShootEvent private constructor(parameters: ShootParameters) : Event {
   public final val parameters: ShootParameters
   public final val shooter: Entity?
   public final val level: ServerLevel
   public final val data: GunData
   public final val spread: Double
   public final val zoom: Boolean

   init {
      this.parameters = parameters
      this.shooter = this.parameters.shooter
      this.level = this.parameters.level
      this.data = this.parameters.data
      this.spread = this.parameters.spread
      this.zoom = this.parameters.zoom
   }

   public class Post(parameters: ShootParameters) : ShootEvent(parameters)

   public class Pre(parameters: ShootParameters) : ShootEvent(parameters)
}
