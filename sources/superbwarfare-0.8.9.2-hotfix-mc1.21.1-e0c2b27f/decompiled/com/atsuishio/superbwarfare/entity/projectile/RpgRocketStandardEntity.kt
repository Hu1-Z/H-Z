package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult

public open class RpgRocketStandardEntity : FastThrowableProjectile, BasicGeoProjectileEntity {
   public constructor(type: EntityType<out RpgRocketStandardEntity>, level: Level) : super(type, level) {
      this.setDurability(50)
      this.setGravityValue(0.015F)
      this.setDamageValue(340.0F)
      this.setExplosionDamageValue(80.0F)
      this.setExplosionRadiusValue(5.0F)
   }

   public constructor(pEntityType: EntityType<out RpgRocketStandardEntity>,
      pX: Double,
      pY: Double,
      pZ: Double,
      pLevel: Level,
      damage: Float,
      explosionDamage: Float,
      explosionRadius: Float
   ) : super(pEntityType, pX, pY, pZ, pLevel) {
      this.setDurability(50)
      this.setGravityValue(0.015F)
      this.setDamageValue(damage)
      this.setExplosionDamageValue(explosionDamage)
      this.setExplosionRadiusValue(explosionRadius)
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      if (this.level() is ServerLevel) {
         this.destroyBlock(result)
      }
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.RPG_ROCKET_STANDARD.get()
      return var10000 as Item
   }

   public override fun tick() {
      super.tick()
      this.mediumTrail()
      if (this.tickCount == 3) {
         val level: Level = this.level()
         if (level is ServerLevel) {
            var var10000: ServerLevel = level as ServerLevel
            var var10001: SimpleParticleType = ParticleTypes.CLOUD
            ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 15, 0.8, 0.8, 0.8, 0.01, true)
            var10000 = level as ServerLevel
            var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE
            ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 10, 0.8, 0.8, 0.8, 0.01, true)
         }
      }

      if (this.tickCount > 2) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.03, 1.03, 1.03))
      }
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.2F
   }

   public override fun getHiddenTicks(): Int {
      return 1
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

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
