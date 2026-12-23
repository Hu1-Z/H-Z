package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3

public open class SwarmDroneEntity(type: EntityType<out SwarmDroneEntity>, level: Level) : MissileProjectile(type, level), BasicGeoProjectileEntity {
   public final val anim: BasicProjectileAnimationInstance<*>? =
      if (this.level().isClientSide) BasicProjectileAnimationInstance(this as Entity, true) else null

   public final var randomFloat: Float
      internal set

   init {
      this.noCulling = true
      this.setExplosionDamageValue(80.0F)
      this.setExplosionRadiusValue(5.0F)
      this.randomFloat = this.random.nextFloat()
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.SWARM_DRONE.get()
      return var10000 as Item
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
   }

   public override fun tick() {
      super.tick()
      val var10000: Level = this.level()
      val entity: Entity = EntityFindUtil.findEntity(var10000, this.entityData.get(MissileProjectile.TARGET_UUID) as java.lang.String)
      if (this.tickCount == 1) {
         val owner: Level = this.level()
         if (owner is ServerLevel) {
            val var17: ServerLevel = owner as ServerLevel
            var var10001: SimpleParticleType = ParticleTypes.CLOUD
            ParticleTool.sendParticle(var17, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 15, 0.8, 0.8, 0.8, 0.01, true)
            val var18: ServerLevel = owner as ServerLevel
            var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE
            ParticleTool.sendParticle(var18, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 10, 0.8, 0.8, 0.8, 0.01, true)
         }
      }

      val var13: Entity = this.getOwner()
      if (this.tickCount > 10 && var13 != null) {
         val var14: Vec3
         if (this.getGuideType() == 0 && entity != null) {
            var14 = entity.getEyePosition().add(Vec3(entity.getDeltaMovement().x, 0.0, entity.getDeltaMovement().z))
            this.setTargetPos(var14)
         } else if (this.getTargetPos() != null) {
            var14 = this.getTargetPos()
         } else {
            var14 = var13.level()
               .clip(ClipContext(var13.getEyePosition(), var13.getEyePosition().add(var13.getLookAngle().scale(512.0)), Block.OUTLINE, Fluid.ANY, var13))
               .getLocation()
            }

         if (this.tickCount % 5 == 0) {
            this.randomFloat = 2 * (this.random.nextFloat() - 0.5F)
         }

         val var16: Double = this.position().vectorTo(var13.position()).horizontalDistance()
         val dis2: Double = this.position().distanceToSqr(var14)
         val randomPos: Double = (float)Math.cos(
               (double)((float)RangesKt.coerceIn(var16 / var13.position().vectorTo(var14).horizontalDistance(), 0.0, 1.0) * 1.5F * (float) Math.PI)
            )
            * var16
            * 4
            * this.randomFloat
            val toVec: Vec3 = this.position()
            .vectorTo(var14)
            .add(
               Vec3(-randomPos, (double)Math.abs((float)randomPos) * 0.02, randomPos)
                  .scale((double)1 - Mth.clamp(0.02 * (double)(this.tickCount - 20), 0.0, 1.0))
            )
            .normalize()
            this.turn(toVec, 90.0F)
         this.setDeltaMovement(this.getDeltaMovement().add(this.position().vectorTo(var14).normalize().scale(0.1)))
         if (dis2 < 1.0) {
            if (this.level() is ServerLevel) {
               val var20: Vec3 = this.position()
               this.causeExplode(var20)
            }

            this.discard()
         }

         this.setDeltaMovement(this.getDeltaMovement().multiply(0.55, 0.55, 0.55))
      } else {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.97, 0.97, 0.97))
      }

      if (this.tickCount > 13) {
         this.setDeltaMovement(this.getDeltaMovement().add(this.getLookAngle()))
      }
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.DRONE_ENGINE.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.6F
   }

   public open val maxHealth: Float
      public open get() {
         return 4.0F
      }


   public fun setRotate(vec3: Vec3) {
      val d0: Double = vec3.horizontalDistance()
      this.setYRot((float)(-Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
      this.setXRot((float)(-Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
      this.yRotO = this.getYRot()
      this.xRotO = this.getXRot()
   }

   public override fun shoot(pX: Double, pY: Double, pZ: Double, pVelocity: Float, pInaccuracy: Float) {
      this.setDeltaMovement(
         Vec3(pX, pY, pZ)
            .normalize()
            .add(
               this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
               this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
               this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy)
            )
            .scale((double)pVelocity)
      )
   }

   public override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      return this.anim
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

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
