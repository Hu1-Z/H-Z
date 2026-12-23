package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity

public object GutshotStraight : Perk("gutshot_straight", Perk.Type.DAMAGE) {
   public override fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      val entity: Entity = source.getDirectEntity()
      return if (DamageTypeTool.isGunFireDamage(source) && entity is ProjectileEntity && (entity as ProjectileEntity).isZoom())
         damage * (1.15F + 0.05F * instance.level)
         else
         super.getModifiedDamage(damage, data, instance, target, source)
      }
}
