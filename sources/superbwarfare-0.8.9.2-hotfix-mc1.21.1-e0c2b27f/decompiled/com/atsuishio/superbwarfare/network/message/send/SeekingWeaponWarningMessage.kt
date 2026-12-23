package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.animal.Pig
import net.minecraft.world.level.Level
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class SeekingWeaponWarningMessage(lockOn: Boolean, uuid: UUID) : ServerPacketPayload {
   public final val lockOn: Boolean
   public final val uuid: UUID

   init {
      this.lockOn = lockOn
      this.uuid = uuid
   }

   public override fun IPayloadContext.handler() {
      val var10000: Level = this.sender(`$this$handler`).level()
      val var4: Entity = EntityFindUtil.findEntity(var10000, this.uuid.toString())
      if (var4 != null) {
         var4.level()
            .playSound(
               null,
               var4.getOnPos(),
               if (var4 is Pig)
                  SoundEvents.PIG_HURT
                  else
                  (if (this.lockOn) ModSounds.LOCKED_WARNING.get() as SoundEvent else ModSounds.LOCKING_WARNING.get() as SoundEvent),
               SoundSource.PLAYERS,
               2.0F,
               1.0F
            )
         }
   }

   public operator fun component1(): Boolean {
      return this.lockOn
   }

   public operator fun component2(): UUID {
      return this.uuid
   }

   public fun copy(lockOn: Boolean = this.lockOn, uuid: UUID = this.uuid): SeekingWeaponWarningMessage {
      return SeekingWeaponWarningMessage(lockOn, uuid)
   }

   public override fun toString(): String {
      return "SeekingWeaponWarningMessage(lockOn=${this.lockOn}, uuid=${this.uuid})"
   }

   public override fun hashCode(): Int {
      return java.lang.Boolean.hashCode(this.lockOn) * 31 + this.uuid.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is SeekingWeaponWarningMessage
            && this.lockOn == (other as SeekingWeaponWarningMessage).lockOn
            && this.uuid == (other as SeekingWeaponWarningMessage).uuid
         }
   }

   public companion object {
      public fun serializer(): KSerializer<SeekingWeaponWarningMessage> {
         return SeekingWeaponWarningMessage.$serializer.INSTANCE as KSerializer<SeekingWeaponWarningMessage>
      }
   }
}
