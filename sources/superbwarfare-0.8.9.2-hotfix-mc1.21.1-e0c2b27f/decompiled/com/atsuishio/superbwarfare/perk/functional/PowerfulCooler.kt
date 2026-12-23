package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.Perk

public object PowerfulCooler : Perk("powerful_cooler", Perk.Type.FUNCTIONAL) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(
         GunProp.NATURAL_COOLDOWN,
         modifier.get(GunProp.NATURAL_COOLDOWN).doubleValue() * ((double)1 + 0.05 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE))
      )
      modifier.set(
         GunProp.HEAT_PER_SHOOT,
         modifier.get(GunProp.HEAT_PER_SHOOT).doubleValue() * ((double)1 - 0.02 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE))
      )
   }
}
