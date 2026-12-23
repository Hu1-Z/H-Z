package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk

public object PhosphorusFlameBullet : AmmoPerk(
      AmmoPerk.Builder("phosphorus_flame_bullet", Perk.Type.AMMO)
         .bypassArmorRate(0.0)
         .damageRate(0.8)
         .speedRate(0.9)
         .rgb(177, 193, 242)
         .mobEffect(ModMobEffects.PHOSPHORUS_FIRE)
         .hideParticle()
   )
