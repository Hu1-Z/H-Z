package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.projectile.TaserBulletEntity
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.world.entity.Entity

public object VoltOverload : Perk("volt_overload", Perk.Type.DAMAGE) {
   public override fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
      if (entity is TaserBulletEntity) {
         (entity as TaserBulletEntity).volt = instance.level
      }
   }
}
