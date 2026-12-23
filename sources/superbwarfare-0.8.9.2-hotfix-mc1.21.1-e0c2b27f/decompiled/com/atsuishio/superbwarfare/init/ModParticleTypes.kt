package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.client.particle.BulletDecalOption
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.client.particle.CustomFlareOption
import com.atsuishio.superbwarfare.client.particle.CustomSmokeOption
import com.atsuishio.superbwarfare.client.particle.ExplosionDebrisOption
import com.mojang.serialization.MapCodec
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModParticleTypes {
   public final val REGISTRY: DeferredRegister<ParticleType<*>>

   @JvmField
   @NotNull
   public final val FIRE_STAR: DeferredHolder<ParticleType<*>, out SimpleParticleType> = registerSimpleParticle$default(INSTANCE, "fire_star", false, 2, null)

   @JvmField
   @NotNull
   public final val EXPLOSION_DEBRIS: DeferredHolder<ParticleType<*>, ParticleType<ExplosionDebrisOption>>

   @JvmField
   @NotNull
   public final val WHITE_STAR: DeferredHolder<ParticleType<*>, out SimpleParticleType> =
      registerSimpleParticle$default(INSTANCE, "white_star", false, 2, null)

   @JvmField
   @NotNull
   public final val RISING_SMOKE: DeferredHolder<ParticleType<*>, out SimpleParticleType> =
      registerSimpleParticle$default(INSTANCE, "rising_smoke", false, 2, null)

   @JvmField
   @NotNull
   public final val BULLET_DECAL: DeferredHolder<ParticleType<*>, ParticleType<BulletDecalOption>>

   @JvmField
   @NotNull
   public final val CUSTOM_SMOKE: DeferredHolder<ParticleType<*>, ParticleType<CustomSmokeOption>>

   @JvmField
   @NotNull
   public final val CANNON_MUZZLE_FLARE: DeferredHolder<ParticleType<*>, ParticleType<CannonMuzzleFlareOption>>

   @JvmField
   @NotNull
   public final val CUSTOM_FLARE: DeferredHolder<ParticleType<*>, ParticleType<CustomFlareOption>>

   @JvmField
   @NotNull
   public final val CUSTOM_CLOUD: DeferredHolder<ParticleType<*>, ParticleType<CustomCloudOption>>

   public fun <T : ParticleOptions> createOptions(codec: MapCodec<T>, overrideLimiter: Boolean, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>): ParticleType<
         T
      > {
      return object : ParticleType<Any> {
         public open fun codec(): MapCodec<Any> {
            return codec
         }

         public open fun streamCodec(): StreamCodec<in RegistryFriendlyByteBuf, Any> {
            return streamCodec
         }
      }
   }

   public fun registerSimpleParticle(name: String, limit: Boolean = true): DeferredHolder<ParticleType<*>, out SimpleParticleType> {
      val var10000: DeferredHolder = REGISTRY.register(name, { 
         SimpleParticleType(`$limit`)
      })
      return var10000
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "superbwarfare")
      REGISTRY = var10000
      val var0: DeferredHolder = REGISTRY.register("explosion_debris", { 
         INSTANCE.createOptions(ExplosionDebrisOption.Companion.CODEC, true, ExplosionDebrisOption.Companion.STREAM_CODEC)
      })
      EXPLOSION_DEBRIS = var0
      val var1: DeferredHolder = REGISTRY.register("bullet_decal", { 
         INSTANCE.createOptions(BulletDecalOption.Companion.CODEC, true, BulletDecalOption.Companion.STREAM_CODEC)
      })
      BULLET_DECAL = var1
      val var2: DeferredHolder = REGISTRY.register("custom_smoke", { 
         INSTANCE.createOptions(CODEC, true, CustomSmokeOption.Companion.STREAM_CODEC)
      })
      CUSTOM_SMOKE = var2
      val var3: DeferredHolder = REGISTRY.register("cannon_muzzle_flare", { 
         INSTANCE.createOptions(CODEC, true, CannonMuzzleFlareOption.Companion.STREAM_CODEC)
      })
      CANNON_MUZZLE_FLARE = var3
      val var4: DeferredHolder = REGISTRY.register("custom_flare", { 
         INSTANCE.createOptions(CODEC, true, CustomFlareOption.Companion.STREAM_CODEC)
      })
      CUSTOM_FLARE = var4
      val var5: DeferredHolder = REGISTRY.register("custom_cloud", { 
         INSTANCE.createOptions(CODEC, true, CustomCloudOption.Companion.STREAM_CODEC)
      })
      CUSTOM_CLOUD = var5
   }
}
