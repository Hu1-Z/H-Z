package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult

public open class GunGrenadeEntity : FastThrowableProjectile, BasicGeoProjectileEntity {
   public constructor(type: EntityType<out GunGrenadeEntity>, world: Level) : super(type, world)
   public constructor(entity: Entity?, level: Level, damage: Float, explosionDamage: Float, explosionRadius: Float)  {
      val var10001: Any = ModEntities.GUN_GRENADE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity, level)
      this.setDamageValue(damage)
      this.setExplosionDamageValue(explosionDamage)
      this.setExplosionRadiusValue(explosionRadius)
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.GRENADE_40MM.get()
      return var10000 as Item
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      if (this.tickCount > 0) {
         super.afterHitEntity(result)
      }

      this.discard()
   }

   public override fun tick() {
      super.tick()
      this.shellTrail()
   }

   public override fun isFastMoving(): Boolean {
      return false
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
