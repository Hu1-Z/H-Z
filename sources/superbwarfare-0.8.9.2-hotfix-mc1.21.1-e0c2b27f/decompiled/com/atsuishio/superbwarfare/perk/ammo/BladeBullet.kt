package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance

public object BladeBullet : AmmoPerk(
      AmmoPerk.Builder("blade_bullet", Perk.Type.AMMO).damageRate(0.6).speedRate(0.8).rgb(180, 75, 136).mobEffect(ModMobEffects.TRAUMA)
   ) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(
         GunProp.BYPASSES_ARMOR,
         modifier.get(GunProp.BYPASSES_ARMOR).doubleValue()
            - RangesKt.coerceAtLeast(0.0, (double)1 - 0.05 * (double)((modifier.data as GunData).perk.getLevel(INSTANCE) - 1))
      )
   }

   public override fun getEffectAmplifier(instance: PerkInstance): Int {
      return instance.level / 2
   }
}
