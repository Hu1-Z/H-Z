package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity

public object SilverBullet : AmmoPerk(AmmoPerk.Builder("silver_bullet", Perk.Type.AMMO).bypassArmorRate(0.05).damageRate(0.8).speedRate(1.1).rgb(87, 166, 219)) {
   public override fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      return if (target is LivingEntity && (target as LivingEntity).getType().is(EntityTypeTags.UNDEAD))
         damage * (1 + 0.5F * instance.level)
         else
         super.getModifiedDamage(damage, data, instance, target, source)
      }
}
