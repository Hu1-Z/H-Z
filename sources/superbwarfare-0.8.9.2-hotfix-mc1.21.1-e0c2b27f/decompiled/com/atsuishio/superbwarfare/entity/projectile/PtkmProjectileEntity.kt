package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.RangeTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

public open class PtkmProjectileEntity : FastThrowableProjectile, BasicGeoProjectileEntity {
   private final var shootTime: Int = 3
   private final var target: Entity?

   public constructor(type: EntityType<out PtkmProjectileEntity>, level: Level) : super(type, level) {
      this.setDamageValue((float)(ExplosionConfig.PTKM_1R_PROJECTILE_HIT_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionDamageValue((float)(ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
   }

   public constructor(entity: LivingEntity?, level: Level)  {
      val var10001: Any = ModEntities.PTKM_PROJECTILE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity as Entity, level)
      this.shootTime = 3
      this.setDamageValue((float)(ExplosionConfig.PTKM_1R_PROJECTILE_HIT_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionDamageValue((float)(ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.PTKM_1R.get()
      return var10000 as Item
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
      entity.invulnerableTime = 0
      val headShotModifier: Float = if (isHeadshot) this.getHeadShot() else 1.0F
      if (damage > 0.0F) {
         val finalDamage: Float = damage * headShotModifier * (if (this.target != null && this.tickCount > this.shootTime) 1.0F else 0.04F)
         val var6: DamageSource
         if (isHeadshot) {
            val var10001: RegistryAccess = this.level().registryAccess()
            var6 = ModDamageTypes.causeProjectileHitHeadshotDamage(var10001, this as Entity, this.getOwner())
         } else {
            val var7: RegistryAccess = this.level().registryAccess()
            var6 = ModDamageTypes.causeProjectileHitDamage(var7, this as Entity, this.getOwner())
         }

         DamageHandlerKt.forceHurt(entity, var6, finalDamage)
         entity.invulnerableTime = 0
      }
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      if (this.level() is ServerLevel) {
         val var10001: Vec3 = result.getLocation()
         this.explode(var10001)
         this.discard()
      }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      if (this.level() is ServerLevel) {
         val var10001: Vec3 = result.getLocation()
         this.explode(var10001)
         this.discard()
      }
   }

   public override fun tick() {
      super.tick()
      this.largeTrail()
      if (this.target != null) {
         if (this.tickCount == this.shootTime) {
            val var10000: Entity = this.target
            val targetVel: Vec3 = var10000.getDeltaMovement()
            val var8: Vec3 = this.position()
            var var10001: Entity = this.target
            val var18: Vec3 = var10001.getBoundingBox().getCenter()
            this.setDeltaMovement(RangeTool.calculateFiringSolution(var8, var18, targetVel, 15.0, 0.05).scale(15.0))
            val level: Level = this.level()
            if (level is ServerLevel) {
               (level as ServerLevel)
                  .playSound(
                     null, BlockPos.containing(this.position() as Position), ModSounds.EXPLOSION_AIR.get() as SoundEvent, SoundSource.BLOCKS, 8.0F, 1.0F
                  )
                  val var19: Vec3 = this.position()
               ParticleTool.spawnSmallExplosionParticles(level, var19)
               val var9: ServerLevel = level as ServerLevel
               val var20: SimpleParticleType = ParticleTypes.LARGE_SMOKE
               ParticleTool.sendParticle(
                  var9, var20 as ParticleOptions, this.position().x, this.position().y, this.position().z, 40, 0.5, 0.25, 0.5, 0.01, true
               )
               val var10: ServerLevel = level as ServerLevel
               val var21: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
               ParticleTool.sendParticle(
                  var10, var21 as ParticleOptions, this.position().x, this.position().y, this.position().z, 30, 0.5, 0.25, 0.5, 0.005, true
               )
               val var11: PtkmProjectileEntity.Companion = Companion
               var10001 = this as Entity
               var var10004: ServerLevel = level as ServerLevel
               var var10005: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
               var11.spawnDirectionalParticles(var10001, 55, 3.25, var10004, var10005)
               val var12: PtkmProjectileEntity.Companion = Companion
               var10001 = this as Entity
               var10004 = level as ServerLevel
               var10005 = ParticleTypes.CAMPFIRE_COSY_SMOKE
               var12.spawnDirectionalParticles(var10001, 50, 3.0, var10004, var10005)
               val var13: PtkmProjectileEntity.Companion = Companion
               var10001 = this as Entity
               var10004 = level as ServerLevel
               var10005 = ParticleTypes.CAMPFIRE_COSY_SMOKE
               var13.spawnDirectionalParticles(var10001, 45, 2.75, var10004, var10005)
               val var14: PtkmProjectileEntity.Companion = Companion
               var10001 = this as Entity
               var10004 = level as ServerLevel
               var10005 = ParticleTypes.CAMPFIRE_COSY_SMOKE
               var14.spawnDirectionalParticles(var10001, 40, 2.5, var10004, var10005)
               var count: Int = 8
               var i: Float = 0.0F

               while (true) {
                  val var10002: Entity = this.target
                  if (!(i < this.distanceTo(var10002))) {
                     // $VF: Unable to resugar Kotlin loop from Java for loop
                     var j: Float = 0.0F
                     while (true) {
                        if (j < 16.0F) break
                        val var17: ServerLevel = level as ServerLevel
                        val var30: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
                        ParticleTool.sendParticle(
                           var17,
                           var30 as ParticleOptions,
                           this.position().x + (double)j * this.getDeltaMovement().scale(-1.0).normalize().x,
                           this.position().y + (double)j * this.getDeltaMovement().scale(-1.0).normalize().y,
                           this.position().z + (double)j * this.getDeltaMovement().scale(-1.0).normalize().z,
                           RangesKt.coerceIn(--count, 2, 8),
                           0.25,
                           0.25,
                           0.25,
                           0.0025,
                           true
                        )

                        j += 0.5F
                     }
                     break
                  }

                  val var15: ServerLevel = level as ServerLevel
                  val var26: SimpleParticleType = ParticleTypes.CLOUD
                  ParticleTool.sendParticle(
                     var15,
                     var26 as ParticleOptions,
                     this.position().x + (double)i * this.getDeltaMovement().normalize().x,
                     this.position().y + (double)i * this.getDeltaMovement().normalize().y,
                     this.position().z + (double)i * this.getDeltaMovement().normalize().z,
                     RangesKt.coerceIn(--count, 2, 8),
                     0.25,
                     0.25,
                     0.25,
                     0.0025,
                     true
                  )
                  val var16: ServerLevel = level as ServerLevel
                  val var28: SimpleParticleType = ParticleTypes.FLAME
                  ParticleTool.sendParticle(
                     var16,
                     var28 as ParticleOptions,
                     this.position().x + (double)i * this.getDeltaMovement().normalize().x,
                     this.position().y + (double)i * this.getDeltaMovement().normalize().y,
                     this.position().z + (double)i * this.getDeltaMovement().normalize().z,
                     RangesKt.coerceIn(--count, 2, 8),
                     0.25,
                     0.25,
                     0.25,
                     0.0025,
                     true
                  )
                  i += 0.5F
               }
            }
         }
      } else if (this.tickCount > 100) {
         val var32: Vec3 = this.position()
         this.explode(var32)
      }
   }

   public fun explode(pos: Vec3) {
      val var10000: CustomExplosion.Builder = CustomExplosion.Builder(this as Entity)
      val var10001: RegistryAccess = this.level().registryAccess()
      var10000.damageSource(ModDamageTypes.causeCustomExplosionDamage(var10001, this as Entity, this.getOwner()))
         .damage(this.getExplosionDamageValue())
         .radius(this.getExplosionRadiusValue())
         .position(pos)
         .particlePosition(pos)
         .beast(this.isBeast())
         .explode()
      }

   public fun setShootTime(time: Int) {
      this.shootTime = time
   }

   public fun setTarget(entity: Entity?) {
      this.target = entity
   }

   public override fun largeTrail() {
      val level: Level = this.level()
      if (level.isClientSide && this.tickCount > 0) {
         val l: Int = level.getMinBuildHeight()
         val var3: Int = level.getMaxBuildHeight() * 2
         val i: Int = (int)this.getY()
         if (l <= i && i <= var3) {
            val var10: Double = this.getDeltaMovement().length()
            var var11: Double = 0.0

            while (var11 < var10) {
               val pos: Vec3 = Vec3(this.xo, this.yo, this.zo).add(this.getDeltaMovement().normalize().scale(-var11))
               this.level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE as ParticleOptions, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0)
               var11 += 1.0
            }
         }
      }
   }

   public override fun isFastMoving(): Boolean {
      return false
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

   public companion object {
      public fun spawnDirectionalParticles(projectile: Entity, count: Int, radius: Double, level: ServerLevel, particle: SimpleParticleType) {
         val direction: Vec3 = projectile.getDeltaMovement().normalize()
         val position: Vec3 = projectile.position()
         val u: Vec3 = this.getRandomPerpendicular(direction).normalize()
         val v: Vec3 = direction.cross(u).normalize()
         this.spawnCircularParticles(level, position, u, v, count, radius, particle)
      }

      private fun getRandomPerpendicular(dir: Vec3): Vec3 {
         val candidate1: Vec3 = Vec3(dir.y, -dir.x, 0.0)
         return if (candidate1.lengthSqr() > 1.0E-4) candidate1 else Vec3(0.0, dir.z, -dir.y)
      }

      private fun spawnCircularParticles(level: ServerLevel, center: Vec3, u: Vec3, v: Vec3, count: Int, radius: Double, particle: SimpleParticleType) {
         repeat(count) { i ->
            val pos: Vec3 = center.add(
               radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.x + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.x),
               radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.y + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.y),
               radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.z + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.z)
            )
            this.spawnParticle(level, pos, particle)
         }
      }

      private fun spawnParticle(level: ServerLevel, pos: Vec3, particle: SimpleParticleType) {
         ParticleTool.sendParticle(level, particle as ParticleOptions, pos.x, pos.y, pos.z, 1, 0.02, 0.02, 0.02, 1.0E-4, true)
      }
   }
}
