package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance

public object TurboCharger : Perk("turbo_charger", Perk.Type.FUNCTIONAL) {
   public override fun getModifiedCustomRPM(rpm: Int, data: GunData, instance: PerkInstance): Int {
      return RangesKt.coerceAtMost(rpm + 5 + 3 * instance.level, 1200)
   }
}
