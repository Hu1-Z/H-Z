package com.atsuishio.superbwarfare.api.event

import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.0")
public open class PreKillEvent private constructor(entity: LivingEntity, source: DamageSource, target: LivingEntity) : Event, ICancellableEvent {
   public final val entity: LivingEntity
   public final val source: DamageSource
   public final val target: LivingEntity

   init {
      this.entity = entity
      this.source = source
      this.target = target
   }

   public class Indicator(entity: LivingEntity, source: DamageSource, target: LivingEntity) : PreKillEvent(entity, source, target)

   public class SendKillMessage(entity: LivingEntity, source: DamageSource, target: LivingEntity) : PreKillEvent(entity, source, target)
}
