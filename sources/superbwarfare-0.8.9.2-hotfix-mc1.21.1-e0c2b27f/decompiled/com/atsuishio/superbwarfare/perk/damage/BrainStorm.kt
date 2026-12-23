package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.Perk

public object BrainStorm : Perk("brain_storm", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(GunProp.HEADSHOT, modifier.get(GunProp.HEADSHOT).doubleValue() + 0.25 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE))
   }
}
