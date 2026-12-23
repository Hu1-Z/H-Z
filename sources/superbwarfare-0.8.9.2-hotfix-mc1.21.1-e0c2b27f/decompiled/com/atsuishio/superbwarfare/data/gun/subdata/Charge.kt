package com.atsuishio.superbwarfare.data.gun.subdata

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.value.Starter
import com.atsuishio.superbwarfare.data.gun.value.Timer
import org.jetbrains.annotations.NotNull

public class Charge(data: GunData) {
   @JvmField
   @NotNull
   public final val timer: Timer

   @JvmField
   @NotNull
   public final val starter: Starter

   init {
      this.timer = Timer(data.data(), "Charge")
      this.starter = Starter(data.data(), "Charge")
   }

   public fun time(): Int {
      return this.timer.get()
   }
}
