package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk

public object HEBullet : AmmoPerk(AmmoPerk.Builder("he_bullet", Perk.Type.AMMO).bypassArmorRate(-0.3).damageRate(0.5).speedRate(0.85).slug().rgb(240, 20, 10)) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(
         GunProp.EXPLOSION_DAMAGE,
         0.9 * modifier.get(GunProp.DAMAGE).doubleValue() * (double)2 * ((double)1 + 0.1 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE))
      )
      modifier.set(GunProp.EXPLOSION_RADIUS, 1.7 + 0.3 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE))
   }
}
