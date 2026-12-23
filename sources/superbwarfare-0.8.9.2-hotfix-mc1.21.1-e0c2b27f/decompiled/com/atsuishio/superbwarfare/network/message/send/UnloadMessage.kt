package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.SoundTool
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

public object UnloadMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() is GunItem) {
         val var10000: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
         data.withdrawAmmo(player as Entity)
         data.save()
         val var10001: Any = ModSounds.EDIT.get()
         SoundTool.playLocalSound(player, var10001 as SoundEvent, 1.0F, 1.0F)
      }
   }
}
