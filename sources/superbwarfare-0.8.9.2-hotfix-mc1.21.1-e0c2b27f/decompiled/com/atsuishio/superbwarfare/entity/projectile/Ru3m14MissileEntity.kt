package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.ParticleTool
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
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class Ru3m14MissileEntity(type: EntityType<out Ru3m14MissileEntity>, level: Level) : MissileProjectile(type, level), BasicGeoProjectileEntity {
   public final val anim: BasicProjectileAnimationInstance<*>? =
      if (this.level().isClientSide) BasicProjectileAnimationInstance(this as Entity, false, 2, null) else null

   public final var distance: Double
      internal set

   init {
      this.setDamageValue(3000.0F)
      this.setExplosionDamageValue(1400.0F)
      this.setExplosionRadiusValue(36.0F)
   }

   public override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      return this.anim
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE.get()
      return var10000 as Item
   }

   public override fun tick() {
      super.tick()
      val level: Level = this.level()
      var toVec: Vec3 = this.getLookAngle()
      if (this.getTargetPos() != null && level is ServerLevel) {
         val var10000: Vec3 = this.getTargetPos()
         val f: Double = var10000.vectorTo(this.position()).horizontalDistance()
         if (this.tickCount == 1) {
            this.distance = this.position().vectorTo(var10000).horizontalDistance()
         }

         toVec = if (this.tickCount <= 10)
            this.position().vectorTo(var10000)
            else
            (
               if (f < 1400.0)
                  this.position().vectorTo(var10000)
                  else
                  (
                     if (this.getY() < 1024.0)
                        this.position()
                           .vectorTo(var10000)
                           .multiply(1.0, 0.0, 1.0)
                           .normalize()
                           .scale(RangesKt.coerceAtMost(f * 0.1, 4096.0))
                           .add(this.position().vectorTo(Vec3(this.getX(), 1024.0, this.getZ())))
                        else
                        this.position().vectorTo(Vec3(var10000.x, 1024.0, var10000.z))
                  )
            )
         }

      if (this.getTargetPos() == null && this.tickCount > 200 && this.level() is ServerLevel) {
         this.discard()
         val var10001: Vec3 = this.position()
         this.causeExplode(var10001)
      }

      if (2 <= this.tickCount && this.tickCount < 11 && !(toVec == this.getLookAngle())) {
         this.turnYaw(toVec, 10.0F)
      }

      if (this.tickCount > 10) {
         this.hugeMissileTrail()
         if (level is ServerLevel) {
            var var17: Vec3 = this.getLookAngle()
            val var11: Boolean = VectorTool.calculateAngle(var17, toVec) > 90.0 && this.tickCount > 100
            this.setDeltaMovement(this.getDeltaMovement().add(this.getLookAngle().scale(Mth.clamp(0.06 * (double)(this.tickCount - 10), 0.15, 2.0))))
            val var13: Double = RangesKt.coerceAtMost(0.85 + this.getY() * 7.5E-5, 0.92)
            this.setDeltaMovement(this.getDeltaMovement().multiply(var13, var13, var13))
            if (!var11) {
               val var19: Double
               if (this.getTargetPos() != null) {
                  var17 = this.getTargetPos()
                  var19 = var17.vectorTo(this.position()).horizontalDistance()
               } else {
                  var19 = java.lang.Double.MAX_VALUE
               }

               if (this.getTargetPos() != null) {
                  if (var19 < 1024.0 && this.distance > 2048.0) {
                     var17 = this.position()
                     val var24: Vec3 = this.getTargetPos()
                     toVec = var17.vectorTo(var24)
                     this.setDeltaMovement(this.getDeltaMovement().multiply(1.01, 1.01, 1.01).add(toVec.normalize().scale(2.0)))
                     this.turn(toVec, 90.0F)
                  }

                  if (var19 < 256.0 && this.tickCount > 15) {
                     var17 = this.position()
                     val var25: Vec3 = this.getTargetPos()
                     toVec = var17.vectorTo(var25)
                     this.turn(toVec, 4.0F)
                  }
               }

               this.turn(toVec, RangesKt.coerceIn((float)(this.tickCount - 10) * 0.15F, 0.0F, 36.0F))
            } else {
               this.setLostTargetTick(this.getLostTargetTick() + 1)
            }
         }
      } else {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.1, 0.0))
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (this.tickCount == 8) {
         level.playSound(null, BlockPos.containing(this.position() as Position), ModSounds.MISSILE_START.get() as SoundEvent, SoundSource.PLAYERS, 4.0F, 1.0F)
         if (level is ServerLevel) {
            var var22: ServerLevel = level as ServerLevel
            var var26: SimpleParticleType = ParticleTypes.CLOUD
            ParticleTool.sendParticle(var22, var26 as ParticleOptions, this.xo, this.yo, this.zo, 15, 0.8, 0.8, 0.8, 0.01, true)
            var22 = level as ServerLevel
            var26 = ParticleTypes.CAMPFIRE_COSY_SMOKE
            ParticleTool.sendParticle(var22, var26 as ParticleOptions, this.xo, this.yo, this.zo, 10, 0.8, 0.8, 0.8, 0.01, true)
         }
      }
   }

   public override fun getCustomGravity(): Float {
      return if (this.tickCount < 8) 0.1F else super.getCustomGravity()
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public open val maxHealth: Float
      public open get() {
         return 200.0F
      }


   public override fun getFlareHiddenTicks(): Int {
      return 9
   }

   public override fun getNoHitTicks(): Int {
      return 9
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

   override fun getEmissiveTexture(): ResourceLocation? {
      BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this)
   }

   override fun getHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
