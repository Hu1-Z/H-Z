package com.atsuishio.superbwarfare.entity.vehicle.base

import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar
import software.bernie.geckolib.util.GeckoLibUtil

/** @deprecated */
@Deprecated(message = "Geckolib will be removed since 0.8.10, use Simple Bedrock Model instead")
public abstract class GeckoArtilleryEntity : ArtilleryEntity, GeoEntity {
   private final val cache: AnimatableInstanceCache

   open fun GeckoArtilleryEntity(pEntityType: EntityType<*>, pLevel: Level) {
      super(pEntityType, pLevel)
      val var10001: AnimatableInstanceCache = GeckoLibUtil.createInstanceCache(this as GeoAnimatable)
      this.cache = var10001
   }

   public open fun getAnimatableInstanceCache(): AnimatableInstanceCache {
      return this.cache
   }

   public open fun registerControllers(data: ControllerRegistrar) {
   }
}
