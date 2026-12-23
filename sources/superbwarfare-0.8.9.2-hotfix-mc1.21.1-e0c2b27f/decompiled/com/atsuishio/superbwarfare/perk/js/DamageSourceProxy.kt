package com.atsuishio.superbwarfare.perk.js

import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile

public class DamageSourceProxy(source: DamageSource) {
   private final val source: DamageSource

   init {
      this.source = source
   }

   public fun isGunDamage(): Boolean {
      return DamageTypeTool.isGunDamage(this.source)
   }

   public fun isGunFireDamage(): Boolean {
      return DamageTypeTool.isGunFireDamage(this.source)
   }

   public fun isHeadshot(): Boolean {
      return this.source.is(ModDamageTypes.GUN_FIRE_HEADSHOT)
   }

   public fun isHeadshotDamage(): Boolean {
      return DamageTypeTool.isHeadshotDamage(this.source)
   }

   public fun isAbsoluteHeadshot(): Boolean {
      return this.source.is(ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE)
   }

   public fun isProjectile(): Boolean {
      return this.source.is(ModTags.DamageTypes.PROJECTILE)
   }

   public fun isProjectileAbsolute(): Boolean {
      return this.source.is(ModTags.DamageTypes.PROJECTILE_ABSOLUTE)
   }

   public fun getDirectEntity(): EntityProxy {
      return EntityProxy(this.source.getDirectEntity())
   }

   public fun getSourceEntity(): EntityProxy {
      return EntityProxy(this.source.getEntity())
   }

   public fun getEntity(): EntityProxy {
      return EntityProxy(this.source.getEntity())
   }

   public fun getAttackingPlayer(): EntityProxy {
      val sourceEntity: Entity = this.source.getEntity()
      var var10000: Player = sourceEntity as? Player
      if ((sourceEntity as? Player) == null) {
         if (sourceEntity is Projectile && (sourceEntity as Projectile).getOwner() is Player) {
            val var3: Entity = (sourceEntity as Projectile).getOwner()
            var10000 = var3 as Player
         } else {
            var10000 = null
         }
      }

      return EntityProxy(var10000 as Entity)
   }

   public fun getAttacker(): EntityProxy {
      val sourceEntity: Entity = this.source.getEntity()
      if (sourceEntity is LivingEntity) {
         return EntityProxy(sourceEntity)
      } else {
         val directEntity: Entity = this.source.getDirectEntity()
         if (directEntity is ProjectileEntity) {
            val owner: Entity = (directEntity as ProjectileEntity).getOwner()
            if (owner is OwnableEntity && (owner as OwnableEntity).getOwner() is ServerPlayer) {
               return EntityProxy((owner as OwnableEntity).getOwner() as Entity)
            }

            if (owner is LivingEntity) {
               return EntityProxy(owner)
            }
         }

         return EntityProxy(null)
      }
   }

   public fun isProjectileNotZoom(): Boolean {
      val direct: Entity = this.source.getDirectEntity()
      return direct is ProjectileEntity && !(direct as ProjectileEntity).isZoom()
   }

   public fun shouldHealTarget(target: EntityProxy): Boolean {
      val var10000: Entity = target.entity
      if (var10000 == null) {
         return false
      } else {
         val directEntity: Entity = this.source.getDirectEntity()
         val sourceEntity: Entity = this.source.getEntity()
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

            return attacker != null && (var10000.isAlliedTo(attacker as Entity) || attacker is OwnableEntity && attacker == var10000)
         } else {
            return false
         }
      }
   }
}
