package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.Perk

public object HighImpactReserves : Perk("high_impact_reserves", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      val rate: Double = (double)(modifier.data as GunData).ammo.get() / RangesKt.coerceAtLeast(1, modifier.get(GunProp.MAGAZINE).intValue())
      val level: Short = (modifier.data as GunData).perk.getLevel(this)
      val limit: Double = 0.5 + (level - 1) * 0.02
      if (rate <= 0.5 + (level - 1) * 0.02) {
         modifier.set(
            GunProp.DAMAGE,
            modifier.get(GunProp.DAMAGE).doubleValue()
               * (
                  (double)1
                     + ((double)1 - rate / limit) * (0.25 + (double)(level - 1) / 19.0 * (1.5 - 0.25) - (0.12 + (double)(level - 1) / 19.0 * (0.75 - 0.12)))
                     + (0.12 + (double)(level - 1) / 19.0 * (0.75 - 0.12))
               )
         )
      }

      super.modifyProperty(modifier)
   }
}
