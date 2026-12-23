package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.animal.Pig
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class Agm65Entity(type: EntityType<out Agm65Entity>, level: Level) : MissileProjectile(type, level), BasicGeoProjectileEntity {
   init {
      this.setDamageValue(1100.0F)
      this.setExplosionDamageValue(180.0F)
      this.setExplosionRadiusValue(12.0F)
      this.setDistracted(false)
      this.setDurability(25)
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.LARGE_ANTI_GROUND_MISSILE.get()
      return var10000 as Item
   }

   public override fun tick() {
      super.tick()
      this.hugeMissileTrail()
      val var10000: Level = this.level()
      val entity: Entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID())
      var toVec: Vec3 = this.getLookAngle()
      val level: Level = this.level()
      if (this.getGuideType() == 0) {
         if (!(this.getTargetUUID() == "none")) {
            if (entity != null && level is ServerLevel) {
               val var17: java.util.List = entity.getPassengers()
               if ((!var17.isEmpty() || entity is VehicleEntity) && entity.tickCount % (int)Math.max(0.04 * (double)this.distanceTo(entity), 2.0) == 0) {
                  (level as ServerLevel)
                     .playSound(
                        null,
                        entity.getOnPos(),
                        if (entity is Pig) SoundEvents.PIG_HURT else ModSounds.MISSILE_WARNING.get() as SoundEvent,
                        SoundSource.PLAYERS,
                        2.0F,
                        1.0F
                     )
                  }

               val lostTarget: Double = entity.position().vectorTo(this.position()).horizontalDistance()
               val targetPos: Vec3 = Vec3(
                  entity.getX(),
                  entity.getY() + (if (entity is EnderDragon) -2 else 0) + (if (lostTarget > 30.0) 0.4 * (lostTarget - 30) else 0.0),
                  entity.getZ()
               )
               this.setTargetPos(targetPos)
               val var18: Vec3 = this.position()
               val var10002: Vec3 = entity.getDeltaMovement()
               toVec = RangeTool.calculateFiringSolution(var18, targetPos, var10002, this.getDeltaMovement().length(), 0.0)
            }
         } else {
            this.setLostTargetTick(this.getLostTargetTick() + 1)
         }
      } else if (level is ServerLevel && this.getTargetPos() != null) {
         val var19: Vec3 = this.getTargetPos()
         val var10: Double = var19.vectorTo(this.position()).horizontalDistance()
         val var15: Double = if (var10 > 30.0) 0.4 * (var10 - 30) else 0.0
         val var20: Vec3 = this.getTargetPos()
         val var16: Vec3 = var20.add(0.0, var15, 0.0)
         val var21: Vec3 = this.position()
         val var26: Vec3 = Vec3.ZERO
         toVec = RangeTool.calculateFiringSolution(var21, var16, var26, this.getDeltaMovement().length(), 0.0)
      }

      if (this.getTargetPos() == null) {
         this.setLostTargetTick(this.getLostTargetTick() + 1)
      }

      if (this.tickCount > 8) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.05).add(this.getLookAngle().scale(8.0)))
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.85, 0.85, 0.85))
         val var22: Vec3 = this.getLookAngle()
         if (!(VectorTool.calculateAngle(var22, toVec) > 90.0) || this.tickCount <= 40) {
            this.turn(toVec, RangesKt.coerceIn((float)(this.tickCount - 8) * 0.5F, 0.0F, 15.0F))
         } else {
            this.setLostTargetTick(this.getLostTargetTick() + 1)
         }
      } else {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.06, 0.0))
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (this.tickCount == 8) {
         level.playSound(null, BlockPos.containing(this.position() as Position), ModSounds.MISSILE_START.get() as SoundEvent, SoundSource.PLAYERS, 4.0F, 1.0F)
         if (level is ServerLevel) {
            val var23: ServerLevel = level as ServerLevel
            var var10001: SimpleParticleType = ParticleTypes.CLOUD
            ParticleTool.sendParticle(var23, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 15, 0.8, 0.8, 0.8, 0.01, true)
            val var24: ServerLevel = level as ServerLevel
            var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE
            ParticleTool.sendParticle(var24, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 10, 0.8, 0.8, 0.8, 0.01, true)
         }
      }
   }

   public override fun getCustomGravity(): Float {
      return if (this.tickCount < 8) 0.15F else super.getCustomGravity()
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.7F
   }

   public open val maxHealth: Float
      public open get() {
         return 70.0F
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
}
