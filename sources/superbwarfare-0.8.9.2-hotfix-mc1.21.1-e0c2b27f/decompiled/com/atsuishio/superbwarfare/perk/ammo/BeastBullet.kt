package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.projectile.IBulletProperties
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.world.entity.Entity

public object BeastBullet : AmmoPerk(AmmoPerk.Builder("beast_bullet", Perk.Type.AMMO).bypassArmorRate(0.0).rgb(134, 65, 14)) {
   public override fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
      super.modifyProjectile(data, instance, entity)
      if (entity is IBulletProperties) {
         (entity as IBulletProperties).setBeast(true)
      }
   }
}
