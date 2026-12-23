package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.particle.CustomSmokeOption
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.ParticleTool
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class SmokeDecoyEntity : Entity {
   public final var life: Int = 400
      internal set

   public final var igniteTime: Int = 4
      internal set

   public final var releaseSmoke: Boolean = true
      internal set

   public final var red: Float = 1.0F
      private set

   public final var green: Float = 1.0F
      private set

   public final var blue: Float = 1.0F
      private set

   public constructor(type: EntityType<out SmokeDecoyEntity>, level: Level) : super(type, level)
   public constructor(type: EntityType<out SmokeDecoyEntity>, level: Level, release: Boolean) : super(type, level) {
      this.releaseSmoke = release
   }

   public constructor(level: Level) : super(ModEntities.SMOKE_DECOY.get() as EntityType, level)
   protected open fun readAdditionalSaveData(compoundTag: CompoundTag) {
      if (compoundTag.contains("IgniteTime")) {
         this.igniteTime = compoundTag.getInt("IgniteTime")
      }

      if (compoundTag.contains("Life")) {
         this.life = compoundTag.getInt("Life")
      }

      if (compoundTag.contains("ReleaseSmoke")) {
         this.releaseSmoke = compoundTag.getBoolean("ReleaseSmoke")
      }

      if (compoundTag.contains("RColor")) {
         this.red = compoundTag.getFloat("RColor")
      }

      if (compoundTag.contains("GColor")) {
         this.green = compoundTag.getFloat("GColor")
      }

      if (compoundTag.contains("BColor")) {
         this.blue = compoundTag.getFloat("BColor")
      }
   }

   protected open fun addAdditionalSaveData(compoundTag: CompoundTag) {
      compoundTag.putInt("IgniteTime", this.igniteTime)
      compoundTag.putInt("Life", this.life)
      compoundTag.putBoolean("Release", this.releaseSmoke)
      compoundTag.putFloat("RColor", this.red)
      compoundTag.putFloat("GColor", this.green)
      compoundTag.putFloat("BColor", this.blue)
   }

   public fun setColor(r: Float, g: Float, b: Float): SmokeDecoyEntity {
      this.red = r
      this.green = g
      this.blue = b
      return this
   }

   protected open fun defineSynchedData(builder: Builder) {
   }

   public open fun tick() {
      super.tick()
      this.move(MoverType.SELF, this.getDeltaMovement())
      if (this.tickCount == this.igniteTime) {
         if (this.releaseSmoke) {
            val level: Level = this.level()
            if (level is ServerLevel) {
               ParticleTool.sendParticle(
                  level as ServerLevel, CustomSmokeOption(this.red, this.green, this.blue), this.xo, this.yo, this.zo, 50, 0.0, 0.0, 0.0, 0.07, true
               )
               var var10000: ServerLevel = level as ServerLevel
               var var10001: ParticleOptions = ParticleTypes.LARGE_SMOKE
               ParticleTool.sendParticle(var10000, var10001, this.xo, this.yo, this.zo, 10, 1.0, 1.0, 1.0, 0.1, true)
               var10000 = level as ServerLevel
               var10001 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
               ParticleTool.sendParticle(var10000, var10001, this.xo, this.yo, this.zo, 30, 0.0, 0.0, 0.0, 0.2, true)
            }

            level.playSound(null, this, ModSounds.SMOKE_FIRE.get() as SoundEvent, this.getSoundSource(), 2.0F, this.random.nextFloat() * 0.05F + (float)1)
         }

         this.setDeltaMovement(Vec3.ZERO)
      }

      if (this.tickCount > this.life) {
         this.discard()
      }
   }

   public fun decoyShoot(entity: Entity, shootVec: Vec3, pVelocity: Float, pInaccuracy: Float) {
      val vec3: Vec3 = shootVec.normalize()
         .add(
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy)
         )
         .scale((double)pVelocity)
         this.setDeltaMovement(entity.getDeltaMovement().scale(0.75).add(vec3))
      val d0: Double = vec3.horizontalDistance()
      this.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
      this.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
      this.yRotO = this.getYRot()
      this.xRotO = this.getXRot()
   }
}
