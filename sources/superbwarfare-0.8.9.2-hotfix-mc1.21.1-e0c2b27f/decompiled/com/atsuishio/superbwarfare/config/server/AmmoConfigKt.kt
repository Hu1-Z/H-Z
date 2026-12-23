package com.atsuishio.superbwarfare.config.server

import com.atsuishio.superbwarfare.data.gun.Ammo
import net.neoforged.neoforge.common.ModConfigSpec.IntValue

public fun Ammo.limit(): Int {
   var var10000: Any = AmmoConfig.INSTANCE.AMMO_LIMIT.get(`$this$limit`)
   var10000 = (var10000 as IntValue).get()
   return (var10000 as java.lang.Number).intValue()
}

public fun Ammo.ammoBoxLimit(): Int {
   var var10000: Any = AmmoConfig.INSTANCE.AMMO_BOX_LIMIT.get(`$this$ammoBoxLimit`)
   var10000 = (var10000 as IntValue).get()
   return (var10000 as java.lang.Number).intValue()
}
