package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.client.particle.BulletDecalParticle
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareParticle
import com.atsuishio.superbwarfare.client.particle.CustomCloudParticle
import com.atsuishio.superbwarfare.client.particle.CustomFlareParticle
import com.atsuishio.superbwarfare.client.particle.CustomSmokeParticle
import com.atsuishio.superbwarfare.client.particle.ExplosionDebrisParticle
import com.atsuishio.superbwarfare.client.particle.FireStarParticle
import com.atsuishio.superbwarfare.client.particle.RisingSmokeParticle
import com.atsuishio.superbwarfare.client.particle.WhiteStarParticle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.ParticleType
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent

@EventBusSubscriber([Dist.CLIENT])
public object ModParticles {
   @SubscribeEvent
   public fun registerParticles(event: RegisterParticleProvidersEvent) {
      event.registerSpriteSet(ModParticleTypes.FIRE_STAR.get() as ParticleType, { it: SpriteSet ->
         val var10000: FireStarParticle.Companion = FireStarParticle.Companion
         var10000.provider(it) as ParticleProvider
      })
      event.registerSpriteSet(ModParticleTypes.EXPLOSION_DEBRIS.get() as ParticleType, { it: SpriteSet ->
         ExplosionDebrisParticle.Provider(it) as ParticleProvider
      })
      event.registerSpriteSet(ModParticleTypes.WHITE_STAR.get() as ParticleType, { it: SpriteSet ->
         val var10000: WhiteStarParticle.Companion = WhiteStarParticle.Companion
         var10000.provider(it) as ParticleProvider
      })
      event.registerSpriteSet(ModParticleTypes.RISING_SMOKE.get() as ParticleType, { it: SpriteSet ->
         val var10000: RisingSmokeParticle.Companion = RisingSmokeParticle.Companion
         var10000.provider(it) as ParticleProvider
      })
      event.registerSpecial(ModParticleTypes.BULLET_DECAL.get() as ParticleType, BulletDecalParticle.Provider())
      event.registerSpriteSet(ModParticleTypes.CUSTOM_CLOUD.get() as ParticleType, { it: SpriteSet ->
         CustomCloudParticle.Provider(it) as ParticleProvider
      })
      event.registerSpriteSet(ModParticleTypes.CUSTOM_SMOKE.get() as ParticleType, { it: SpriteSet ->
         CustomSmokeParticle.Provider(it) as ParticleProvider
      })
      event.registerSpriteSet(ModParticleTypes.CANNON_MUZZLE_FLARE.get() as ParticleType, { it: SpriteSet ->
         CannonMuzzleFlareParticle.Provider(it) as ParticleProvider
      })
      event.registerSpriteSet(ModParticleTypes.CUSTOM_FLARE.get() as ParticleType, { it: SpriteSet ->
         CustomFlareParticle.Provider(it) as ParticleProvider
      })
   }
}
