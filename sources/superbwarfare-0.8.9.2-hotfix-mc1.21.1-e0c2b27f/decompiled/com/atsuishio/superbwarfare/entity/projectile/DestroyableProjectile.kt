package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

public abstract class DestroyableProjectile : FastThrowableProjectile {
   open fun DestroyableProjectile(pEntityType: EntityType<out ThrowableItemProjectile>, pLevel: Level) {
      super(pEntityType, pLevel)
   }

   open fun DestroyableProjectile(pEntityType: EntityType<out ThrowableItemProjectile>, pShooter: Entity?, pLevel: Level) {
      super(pEntityType, pLevel)
      this.setOwner(pShooter)
      if (pShooter != null) {
         this.setPos(pShooter.getX(), pShooter.getEyeY() - 0.1, pShooter.getZ())
      }
   }

   public final var health: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(HEALTH, this, $$delegatedProperties[0]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(HEALTH, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getHealth$delegate`(var0: DestroyableProjectile) {
      HEALTH
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      val entity: Entity = source.getDirectEntity()
      if (entity is DestroyableProjectile && this.getClass() == entity.getClass() && this.getOwner() == (entity as DestroyableProjectile).getOwner()) {
         return false
      } else {
         this.health = this.health - DAMAGE_MODIFIER.compute(this as Entity, source, amount)
         return super.hurt(source, amount)
      }
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(HEALTH, this.maxHealth)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("Health")) {
         this.health = compound.getFloat("Health")
      }
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putFloat("Health", this.health)
   }

   public open val maxHealth: Float
      public open get() {
         return 30.0F
      }


   public override fun tick() {
      super.tick()
      if (this.health <= 0.0F) {
         if (!this.level().isClientSide) {
            val var10001: Vec3 = this.position()
            this.causeExplode(var10001)
         }

         this.discard()
      }
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(DestroyableProjectile.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val HEALTH: EntityDataAccessor<Float>

      private final val DAMAGE_MODIFIER: DamageModifier
   }
}
