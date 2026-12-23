package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity

public object FieldDoctor : Perk("field_doctor", Perk.Type.FUNCTIONAL) {
   public override fun onHurtEntity(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      super.onHurtEntity(damage, data, instance, target, source)
      if (this.trigger(target, source)) {
         if (target is LivingEntity) {
            (target as LivingEntity).heal(damage * RangesKt.coerceAtMost(1.0F, 0.25F + 0.05F * (float)instance.level))
         }
      }
   }

   public fun trigger(target: Entity?, source: DamageSource): Boolean {
      if (target == null) {
         return false
      } else {
         val directEntity: Entity = source.getDirectEntity()
         val sourceEntity: Entity = source.getEntity()
         if (directEntity is ProjectileEntity && !(directEntity as ProjectileEntity).isZoom()) {
            var attacker: LivingEntity = null
            if (sourceEntity is LivingEntity) {
               attacker = sourceEntity as LivingEntity
            }

            val owner: Entity = (directEntity as ProjectileEntity).getOwner()
            if (owner is OwnableEntity && (owner as OwnableEntity).getOwner() is ServerPlayer) {
               attacker = (owner as OwnableEntity).getOwner()
            } else if (owner is LivingEntity) {
               attacker = owner as LivingEntity
            }

            return attacker != null && (target.isAlliedTo(attacker as Entity) || attacker is OwnableEntity && attacker == target)
         } else {
            return false
         }
      }
   }
}
