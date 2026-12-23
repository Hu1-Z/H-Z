package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

public object DoubleJumpMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      player.level()
         .playSound(
            null, BlockPos.containing(player.getX(), player.getY(), player.getZ()), ModSounds.DOUBLE_JUMP.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F
         )
         val vehicle: Entity = player.getRootVehicle()
      if (vehicle != player) {
         vehicle.setDeltaMovement(Vec3(vehicle.getLookAngle().x, 0.8, vehicle.getLookAngle().z))
      }
   }
}
