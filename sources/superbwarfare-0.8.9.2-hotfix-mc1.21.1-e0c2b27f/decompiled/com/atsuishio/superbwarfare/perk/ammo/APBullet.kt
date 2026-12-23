package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk

public object APBullet : AmmoPerk(AmmoPerk.Builder("ap_bullet", Perk.Type.AMMO).bypassArmorRate(0.4).damageRate(0.9).speedRate(1.2).slug().rgb(230, 70, 35)) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(
         GunProp.BYPASSES_ARMOR,
         modifier.get(GunProp.BYPASSES_ARMOR).doubleValue()
            + RangesKt.coerceAtLeast(0.0, 0.05 * (double)((modifier.data as GunData).perk.getLevel(INSTANCE) - 1))
      )
   }
}
