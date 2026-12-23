package com.atsuishio.superbwarfare.data.gun.subdata

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.value.BooleanValue
import com.atsuishio.superbwarfare.data.gun.value.Timer
import org.jetbrains.annotations.NotNull

public class Bolt(data: GunData) {
   @JvmField
   @NotNull
   public final val needed: BooleanValue

   @JvmField
   @NotNull
   public final val actionTimer: Timer

   init {
      this.needed = BooleanValue(data.data(), "NeedBoltAction", false, null, 8, null)
      this.actionTimer = Timer(data.data(), "BoltActionTime")
   }
}
