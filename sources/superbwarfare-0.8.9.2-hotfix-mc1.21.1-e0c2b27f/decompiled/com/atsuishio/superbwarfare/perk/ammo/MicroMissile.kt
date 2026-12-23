package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.world.entity.Entity

public object MicroMissile : AmmoPerk(AmmoPerk.Builder("micro_missile", Perk.Type.AMMO).speedRate(1.2)) {
   public override fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
      entity.setNoGravity(true)
   }

   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(
         GunProp.EXPLOSION_DAMAGE,
         modifier.get(GunProp.EXPLOSION_DAMAGE).doubleValue() * (0.8 + (double)(modifier.data as GunData).perk.getLevel(INSTANCE) * 0.1)
      )
      modifier.set(GunProp.EXPLOSION_RADIUS, modifier.get(GunProp.EXPLOSION_RADIUS).doubleValue() * 0.5)
      modifier.set(GunProp.GRAVITY, 0.0)
   }
}
