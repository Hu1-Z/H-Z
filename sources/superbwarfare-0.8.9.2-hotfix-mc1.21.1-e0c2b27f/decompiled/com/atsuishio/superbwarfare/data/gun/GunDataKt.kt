package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.item.gun.GunItem
import net.minecraft.world.item.ItemStack

public fun ItemStack.isGunItem(): Boolean {
   return `$this$isGunItem`.getItem() is GunItem
}

public fun ItemStack.toGunData(): GunData? {
   return if (isGunItem(`$this$toGunData`)) GunData.Companion.from$default(GunData.Companion, `$this$toGunData`, null, 2, null) else null
}
