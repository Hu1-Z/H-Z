package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.Perk

public object BackpackLinkedMagazine : Perk("backpack_linked_magazine", Perk.Type.FUNCTIONAL) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(GunProp.MAGAZINE, 0)
      modifier.set(
         GunProp.HEAT_PER_SHOOT, modifier.get(GunProp.HEAT_PER_SHOOT).doubleValue() + (double)(20 - (modifier.data as GunData).perk.getLevel(INSTANCE)) * 0.15
      )
   }
}
