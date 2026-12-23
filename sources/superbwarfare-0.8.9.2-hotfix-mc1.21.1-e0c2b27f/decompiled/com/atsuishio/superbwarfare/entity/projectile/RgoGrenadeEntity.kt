package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.ProjectileToolKt
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level

public open class RgoGrenadeEntity : FastThrowableProjectile, BasicGeoProjectileEntity {
   public constructor(type: EntityType<out RgoGrenadeEntity>, level: Level) : super(type, level) {
      this.setExplosionDamageValue((float)(ExplosionConfig.RGO_GRENADE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.RGO_GRENADE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
   }

   public constructor(type: EntityType<out RgoGrenadeEntity>, x: Double, y: Double, z: Double, level: Level) : super(type, x, y, z, level) {
      this.setExplosionDamageValue((float)(ExplosionConfig.RGO_GRENADE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.RGO_GRENADE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
   }

   public constructor(entity: LivingEntity?, level: Level)  {
      val var10001: Any = ModEntities.RGO_GRENADE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity as Entity, level)
      this.setExplosionDamageValue((float)(ExplosionConfig.RGO_GRENADE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
      this.setExplosionRadiusValue((float)(ExplosionConfig.RGO_GRENADE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
   }

   public constructor(entity: LivingEntity?, level: Level, life: Int) : this(entity, level) {
      this.setLifeValue(life)
   }

   public override fun canPassThroughFluid(): Boolean {
      return true
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.RGO_GRENADE.get()
      return var10000 as Item
   }

   public override fun performOnHit(entity: Entity, damage: Float, headshot: Boolean, knockback: Double) {
      ProjectileToolKt.customExplode(this as Projectile, this.getExplosionDamageValue(), this.getExplosionRadiusValue())
   }

   public override fun tick() {
      super.tick()
      val var2: Level = this.level()
      val var10000: ServerLevel = var2 as? ServerLevel
      if ((var2 as? ServerLevel) != null) {
         val var10001: SimpleParticleType = ParticleTypes.SMOKE
         ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, this.xo, this.yo, this.zo, 1, 0.0, 0.0, 0.0, 0.01, true)
      }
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
