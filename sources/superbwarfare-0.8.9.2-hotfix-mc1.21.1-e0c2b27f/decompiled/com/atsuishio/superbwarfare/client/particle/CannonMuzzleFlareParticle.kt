package com.atsuishio.superbwarfare.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.util.Mth
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class CannonMuzzleFlareParticle protected constructor(world: ClientLevel,
   x: Double,
   y: Double,
   z: Double,
   vx: Double,
   vy: Double,
   vz: Double,
   spriteSet: SpriteSet,
   rCol: Float,
   gCol: Float,
   bCol: Float,
   life: Int,
   fade: Float,
   animationSpeed: Int,
   sizeAdd: Float
) : TextureSheetParticle(world, x, y, z) {
   private final val spriteSet: SpriteSet

   public final var fade: Float
      internal set

   public final var animationSpeed: Int
      internal set

   public final var sizeAdd: Float
      internal set

   init {
      this.spriteSet = spriteSet
      this.setSize(0.35F, 0.35F)
      this.quadSize *= 11.0F
      this.lifetime = Math.max(1, life + this.random.nextInt(1))
      this.gravity = -0.05F
      this.hasPhysics = false
      this.xd = vx * 0.6
      this.yd = vy * 0.6
      this.zd = vz * 0.6
      this.setSpriteFromAge(this.spriteSet)
      this.rCol = rCol
      this.gCol = gCol
      this.bCol = bCol
      this.roll = (float)Math.random() * 0.03141593F
      this.fade = fade
      this.animationSpeed = animationSpeed
      this.sizeAdd = sizeAdd
   }

   public open fun getLightColor(partialTick: Float): Int {
      return 15728880
   }

   public open fun getRenderType(): ParticleRenderType {
      val var10000: ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT
      return var10000
   }

   public open fun tick() {
      super.tick()
      if (!this.removed) {
         this.setSprite(this.spriteSet.get(Mth.clamp(this.age / this.animationSpeed % 12 + 1, 0, 12), 12))
      }

      this.quadSize = this.quadSize + this.sizeAdd
      this.alpha = this.alpha * this.fade
      this.rCol *= 0.93F
      this.gCol *= 0.93F
      this.bCol *= 0.93F
   }

   @OnlyIn(Dist.CLIENT)
   @JvmRecord
   public data class Provider(spriteSet: SpriteSet) : Record, ParticleProvider<CannonMuzzleFlareOption> {
      public final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         pType: CannonMuzzleFlareOption,
         pLevel: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return CannonMuzzleFlareParticle(
            pLevel,
            x,
            y,
            z,
            xSpeed,
            ySpeed,
            zSpeed,
            this.spriteSet,
            pType.red,
            pType.green,
            pType.blue,
            pType.life,
            pType.fade,
            pType.animationSpeed,
            pType.sizeAdd
         ) as Particle
      }

      public operator fun component1(): SpriteSet {
         return this.spriteSet
      }

      public fun copy(spriteSet: SpriteSet = this.spriteSet): com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareParticle.Provider {
         return CannonMuzzleFlareParticle.Provider(spriteSet)
      }

      public override fun toString(): String {
         return "Provider(spriteSet=${this.spriteSet})"
      }

      public override fun hashCode(): Int {
         return this.spriteSet.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label22@
         if (this === other) {
            return true
         } else {
            return other is CannonMuzzleFlareParticle.Provider && this.spriteSet == (other as CannonMuzzleFlareParticle.Provider).spriteSet
         }
      }
   }
}
