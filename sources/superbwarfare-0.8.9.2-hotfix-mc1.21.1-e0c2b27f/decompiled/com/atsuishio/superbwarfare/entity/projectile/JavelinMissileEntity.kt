package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.RegistryAccess
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.animal.Pig
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

public open class JavelinMissileEntity : MissileProjectile, BasicGeoProjectileEntity {
   public final var isTop: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(TOP, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(TOP, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `isTop$delegate`(var0: JavelinMissileEntity) {
      TOP
   }

   public constructor(type: EntityType<out JavelinMissileEntity>, level: Level) : super(type, level)
   public constructor(entity: Entity?, level: Level, damage: Float, explosionDamage: Float, explosionRadius: Float, guideType: Int, targetPos: Vec3?)  {
      val var10001: Any = ModEntities.JAVELIN_MISSILE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity, level)
      this.setDamageValue(damage)
      this.setExplosionDamageValue(explosionDamage)
      this.setExplosionRadiusValue(explosionRadius)
      this.setGuideType(guideType)
      this.setDurability(50)
      if (targetPos != null) {
         this.setTargetPos(targetPos)
      }
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.JAVELIN_MISSILE.get()
      return var10000 as Item
   }

   public fun setAttackMode(mode: Boolean) {
      this.isTop = mode
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(TOP, false)
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
      entity.invulnerableTime = 0
      val headShotModifier: Float = if (isHeadshot) this.getHeadShot() else 1.0F
      if (damage > 0.0F) {
         val var5: DamageSource
         if (isHeadshot) {
            val var10001: RegistryAccess = this.level().registryAccess()
            var5 = ModDamageTypes.causeProjectileHitHeadshotDamage(var10001, this as Entity, this.getOwner())
         } else {
            val var6: RegistryAccess = this.level().registryAccess()
            var5 = ModDamageTypes.causeProjectileHitDamage(var6, this as Entity, this.getOwner())
         }

         DamageHandlerKt.forceHurt(entity, var5, damage * headShotModifier * (if (this.isTop) 1.25F else 1.0F))
         entity.invulnerableTime = 0
      }
   }

   public override fun tick() {
      super.tick()
      this.mediumTrail()
      val var10000: Level = this.level()
      val entity: Entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID())
      if (this.getGuideType() != 0 && this.getTargetUUID() == "none") {
         if (this.getGuideType() == 1 && this.getTargetPos() != null) {
            val var21: Vec3 = this.getTargetPos()
            val var12: Double = var21.vectorTo(this.position()).horizontalDistance()
            val height: Double = if (var12 > 30.0) 0.2 * (var12 - 30) else 0.0
            val var22: Vec3 = this.position()
            var var10001: Vec3 = this.getTargetPos()
            val dir: Boolean = var22.vectorTo(var10001).horizontalDistanceSqr() < 900.0
            val var23: Vec3 = this.getEyePosition()
            var10001 = this.getTargetPos()
            val var13: Vec3 = var23.vectorTo(var10001.add(0.0, height, 0.0)).normalize()
            if (this.tickCount > 3) {
               if (this.isTop) {
                  if (!dir) {
                     val var10002: Vec3 = this.getTargetPos()
                     val var28: Double = var10002.x
                     val var10003: Vec3 = this.getTargetPos()
                     val var29: Double = var10003.y + RangesKt.coerceIn(5 * this.tickCount, 0, 90)
                     val var10004: Vec3 = this.getTargetPos()
                     val var17: Vec3 = this.getEyePosition().vectorTo(Vec3(var28, var29, var10004.z)).normalize()
                     this.turn(var17, 6.0F)
                  } else {
                     val var24: Double = this.getY()
                     var10001 = this.getTargetPos()
                     if (!(var24 < var10001.y)) {
                        this.turn(var13, 180.0F)
                        this.setDeltaMovement(this.getDeltaMovement().scale(0.1).add(this.getLookAngle().scale(8.0)))
                     }
                  }
               } else {
                  val var25: Vec3 = this.getDeltaMovement()
                  if (!(VectorToolKt.angleTo(var25, var13) > 80.0)) {
                     this.turn(var13, 6.0F)
                  }
               }
            }
         }
      } else if (entity != null) {
         val dis: Boolean = this.position().vectorTo(entity.position()).horizontalDistanceSqr() < 900.0
         val disx: Double = entity.position().vectorTo(this.position()).horizontalDistance()
         val toVec: Vec3 = Vec3(
            entity.getX(),
            entity.getY() + 0.5F * entity.getBbHeight() + (if (entity is EnderDragon) -3 else 0) + (if (disx > 30.0) 0.2 * (disx - 30) else 0.0),
            entity.getZ()
         )
         val toTopVec: Vec3 = this.position().vectorTo(toVec.add(Vec3(entity.getDeltaMovement().x, 0.0, entity.getDeltaMovement().z))).normalize()
         if ((!entity.getPassengers().isEmpty() || entity is VehicleEntity)
            && entity.tickCount % (int)Math.max(0.04 * (double)this.distanceTo(entity), 2.0) == 0) {
            entity.level()
               .playSound(
                  null,
                  entity.getOnPos(),
                  if (entity is Pig) SoundEvents.PIG_HURT else ModSounds.MISSILE_WARNING.get() as SoundEvent,
                  SoundSource.PLAYERS,
                  2.0F,
                  1.0F
               )
            }

         if (this.tickCount > 3) {
            if (this.isTop) {
               if (!dis) {
                  val toTopVecx: Vec3 = this.position()
                     .vectorTo(Vec3(toVec.x, toVec.y + (double)RangesKt.coerceIn(6 * this.tickCount, 0, 90), toVec.z))
                     .normalize()
                     this.turn(toTopVecx, 6.0F)
               } else if (!(this.getY() < entity.getY())) {
                  this.turn(toTopVec, 180.0F)
                  this.setDeltaMovement(this.getDeltaMovement().scale(0.1).add(this.getLookAngle().scale(8.0)))
               }
            } else {
               val var20: Vec3 = this.getLookAngle()
               if (!(VectorTool.calculateAngle(var20, toTopVec) > 80.0)) {
                  this.turn(toTopVec, 6.0F)
               }
            }
         }
      }

      if (this.tickCount > 3) {
         this.setDeltaMovement(this.getDeltaMovement().add(this.getLookAngle()))
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.8, 0.8))
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.4F
   }

   /** @deprecated */
   @Deprecated(message = "Model location is auto loaded now")
   override fun getModel(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getModel(this)
   }

   /** @deprecated */
   @Deprecated(message = "Animation location is auto loaded now")
   override fun getAnimation(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getAnimation(this)
   }

   override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this)
   }

   override fun getEmissiveTexture(): ResourceLocation? {
      BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this)
   }

   override fun getHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this)
   }

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(JavelinMissileEntity.class, EntityDataSerializers.BOOLEAN)
      TOP = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val TOP: EntityDataAccessor<Boolean>
   }
}
