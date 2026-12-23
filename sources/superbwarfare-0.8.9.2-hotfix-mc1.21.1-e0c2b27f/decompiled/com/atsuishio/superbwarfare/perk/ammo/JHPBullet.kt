package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes

public object JHPBullet : AmmoPerk(AmmoPerk.Builder("jhp_bullet", Perk.Type.AMMO).bypassArmorRate(-0.2).damageRate(1.1).speedRate(0.95).slug().rgb(230, 131, 65)) {
   public override fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      return damage
         * (1.0F + 0.15F * instance.level)
         * (
            (float)(
                  400
                     / (
                        Math.pow(
                              RangesKt.coerceAtLeast(
                                 (if (target is LivingEntity) (target as LivingEntity).getAttributeValue(Attributes.ARMOR) else 0.0) - 5.0, 0.0
                              ),
                              4.0
                           )
                           + 400
                     )
               )
               + 0.2F
         )
      }
}
