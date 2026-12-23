package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.gun.GunResource
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nMinecraftUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil$queueClientWorkIfDelayed$1\n+ 2 ClientEventHandler.kt\ncom/atsuishio/superbwarfare/event/ClientEventHandler\n*L\n1#1,137:1\n1830#2,34:138\n*E\n"])
internal class `ClientEventHandler$playGunClientSounds$$inlined$queueClientWorkIfDelayed$1` : Runnable {
   fun `ClientEventHandler$playGunClientSounds$$inlined$queueClientWorkIfDelayed$1`(var1: ItemStack, var2: GunData, var3: Player, var4: Double) {
      this.$stack$inlined = var1
      this.$data$inlined = var2
      this.$player$inlined = var3
      this.$shooterHeight$inlined = var4
   }

   override final fun run() {
      if (GunResource.compute(this.$stack$inlined).ejectShell) {
         if (GunData.selectedAmmoConsumer$default(this.$data$inlined, null, 1, null).type === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
            val var10000: Ammo = GunData.selectedAmmoConsumer$default(this.$data$inlined, null, 1, null).playerAmmoType
            when (ClientEventHandler.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
               1 -> this.$player$inlined
                     .playSound(
                        ModSounds.SHELL_CASING_SHOTGUN.get() as SoundEvent,
                        (float)RangesKt.coerceAtLeast(0.75 - 0.12 * this.$shooterHeight$inlined, 0.0),
                        (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
                     )
                  2, 3 -> this.$player$inlined
                     .playSound(
                        ModSounds.SHELL_CASING_50CAL.get() as SoundEvent,
                        (float)RangesKt.coerceAtLeast((double)1 - 0.15 * this.$shooterHeight$inlined, 0.0),
                        (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
                     )
                  else -> this.$player$inlined
                     .playSound(
                        ModSounds.SHELL_CASING_NORMAL.get() as SoundEvent,
                        (float)RangesKt.coerceAtLeast(1.5 - 0.2 * this.$shooterHeight$inlined, 0.0),
                        (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
                     )
               }
         } else {
            this.$player$inlined
               .playSound(
                  ModSounds.SHELL_CASING_NORMAL.get() as SoundEvent,
                  (float)RangesKt.coerceAtLeast(1.5 - 0.2 * this.$shooterHeight$inlined, 0.0),
                  (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
               )
            }
      }
   }
}
