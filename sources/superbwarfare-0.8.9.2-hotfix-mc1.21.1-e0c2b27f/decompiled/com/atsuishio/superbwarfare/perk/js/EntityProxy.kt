package com.atsuishio.superbwarfare.perk.js

import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.TraceTool
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nEntityProxy.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EntityProxy.kt\ncom/atsuishio/superbwarfare/perk/js/EntityProxy\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,139:1\n774#2:140\n865#2,2:141\n1869#2,2:143\n*S KotlinDebug\n*F\n+ 1 EntityProxy.kt\ncom/atsuishio/superbwarfare/perk/js/EntityProxy\n*L\n71#1:140\n71#1:141,2\n72#1:143,2\n*E\n"])
public class EntityProxy(entity: Entity?) {
   public final val entity: Entity?

   init {
      this.entity = entity
   }

   public fun isNull(): Boolean {
      return this.entity == null
   }

   public fun isPlayer(): Boolean {
      return this.entity is Player
   }

   public fun isLivingEntity(): Boolean {
      return this.entity is LivingEntity
   }

   public fun isProjectile(): Boolean {
      return this.entity is ProjectileEntity
   }

   public fun isZoom(): Boolean {
      val var1: Entity = this.entity
      return (this.entity as? ProjectileEntity) != null && (this.entity as? ProjectileEntity).isZoom()
   }

   public fun isCreative(): Boolean {
      val var1: Entity = this.entity
      return (this.entity as? Player) != null && (this.entity as? Player).isCreative()
   }

   public fun hasCreativeAmmoBox(): Boolean {
      return InventoryTool.hasCreativeAmmoBox(this.entity)
   }

   public fun getHealth(): Float {
      val var1: Entity = this.entity
      return if ((this.entity as? LivingEntity) != null) (this.entity as? LivingEntity).getHealth() else 0.0F
   }

   public fun getMaxHealth(): Float {
      val var1: Entity = this.entity
      return if ((this.entity as? LivingEntity) != null) (this.entity as? LivingEntity).getMaxHealth() else 0.0F
   }

   public fun heal(amount: Float) {
      val var2: Entity = this.entity
      val var10000: LivingEntity = this.entity as? LivingEntity
      if ((this.entity as? LivingEntity) != null) {
         var10000.heal(amount)
      }
   }

   public fun getAbsorption(): Float {
      val var1: Entity = this.entity
      return if ((this.entity as? LivingEntity) != null) (this.entity as? LivingEntity).getAbsorptionAmount() else 0.0F
   }

   public fun setAbsorption(amount: Float) {
      val var3: Entity = this.entity
      val var10000: LivingEntity = this.entity as? LivingEntity
      if ((this.entity as? LivingEntity) != null) {
         var10000.setAbsorptionAmount(amount)
      }
   }

   public fun absorbExtraHealth(healAmount: Float, absorptionRate: Float) {
      val var5: Entity = this.entity
      val var10000: LivingEntity = this.entity as? LivingEntity
      if ((this.entity as? LivingEntity) != null) {
         val absorption: Float = healAmount - var10000.getMaxHealth() + var10000.getHealth()
         if (absorption > 0.0F) {
            var10000.setAbsorptionAmount(absorption * absorptionRate)
         }
      }
   }

   public fun healNearbyAllies(range: Double, amount: Float) {
      val `$i$f$forEach`: Entity = this.entity
      val var10000: LivingEntity = this.entity as? LivingEntity
      if ((this.entity as? LivingEntity) != null) {
         val e: LivingEntity = var10000
         val var21: java.util.List = var10000.level().getEntitiesOfClass(Player.class, var10000.getBoundingBox().inflate(range))
         val `$this$filterTo$iv$iv`: java.lang.Iterable = var21
         val `element$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
            if ((`element$iv$iv` as Player).isAlliedTo(e as Entity) || e is OwnableEntity && (e as OwnableEntity).getOwner() == `element$iv$iv` as Player) {
               `element$iv`.add(`element$iv$iv`)
            }
         }

         for (var18 in `element$iv` as java.util.List) {
            (var18 as Player).heal(amount)
         }
      }
   }

   public fun isAlliedTo(other: EntityProxy): Boolean {
      val var4: Entity = this.entity
      val var10000: LivingEntity = this.entity as? LivingEntity
      label28@
      if ((this.entity as? LivingEntity) == null) {
         return false
      } else {
         val var5: Entity = other.entity
         return (other.entity as? LivingEntity) != null && (other.entity as? LivingEntity).isAlliedTo(var10000 as Entity)
      }
   }

   public fun findLookingEntity(maxDistance: Double): EntityProxy {
      return EntityProxy(TraceTool.findLookingEntity(this.entity, maxDistance))
   }

   public fun isSameAs(other: EntityProxy): Boolean {
      return this.entity != null && this.entity == other.entity
   }

   public fun isOwnableAndEquals(target: EntityProxy): Boolean {
      return this.entity is OwnableEntity && this.entity == target.entity
   }

   public fun getBypassArmorRate(): Double {
      val var1: Entity = this.entity
      return if ((this.entity as? ProjectileEntity) != null) (this.entity as? ProjectileEntity).getBypassArmorRate() else 0.0
   }

   public fun createExplosion(damage: Number, radius: Number, attackerProxy: EntityProxy, keepBlocks: Boolean, fireTime: Number) {
      if (this.entity != null) {
         if (attackerProxy.entity != null) {
            val attacker: Entity = attackerProxy.entity
            val builder: CustomExplosion.Builder = CustomExplosion.Builder(this.entity)
               .damage(damage.floatValue())
               .radius(radius.floatValue())
               .directSource(attacker)
               .source(null)
               .fireTime(fireTime.intValue())
               if (keepBlocks) {
               builder.keepBlock()
            }

            builder.explode()
         }
      }
   }

   public fun push(x: Double, y: Double, z: Double) {
      if (this.entity != null) {
         val e: Entity = this.entity
         if (this.entity is ServerPlayer) {
            val newMotion: Vec3 = (this.entity as ServerPlayer).getDeltaMovement().add(x, y, z)
            val var10000: Player = e as Player
            val var10003: Int = (e as ServerPlayer).getId()
            MinecraftUtil.sendPacketTo(var10000, ClientMotionSyncMessage(var10003, newMotion))
         } else {
            this.entity.setDeltaMovement(this.entity.getDeltaMovement().add(x, y, z))
            e.hurtMarked = true
         }
      }
   }

   public fun pushForward(strength: Double) {
      val var5: Entity = this.entity
      val var10000: LivingEntity = this.entity as? LivingEntity
      if ((this.entity as? LivingEntity) != null) {
         val look: Vec3 = var10000.getLookAngle()
         this.push(look.x * strength, look.y * strength, look.z * strength)
      }
   }
}
