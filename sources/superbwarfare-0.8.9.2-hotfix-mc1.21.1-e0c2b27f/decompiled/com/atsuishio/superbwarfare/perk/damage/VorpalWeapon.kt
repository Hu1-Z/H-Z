package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity

public object VorpalWeapon : Perk("vorpal_weapon", Perk.Type.DAMAGE) {
   public override fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      return if (DamageTypeTool.isGunDamage(source) && target is LivingEntity && (target as LivingEntity).getHealth() >= 100.0F)
         (float)(damage + (target as LivingEntity).getHealth() * 2.0E-5F * Math.pow((double)instance.level, (double)2))
         else
         super.getModifiedDamage(damage, data, instance, target, source)
      }
}
