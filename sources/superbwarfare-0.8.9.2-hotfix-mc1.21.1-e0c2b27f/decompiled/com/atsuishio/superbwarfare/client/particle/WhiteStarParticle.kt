package com.atsuishio.superbwarfare.client.particle

import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.core.particles.SimpleParticleType
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class WhiteStarParticle protected constructor(world: ClientLevel,
   x: Double,
   y: Double,
   z: Double,
   vx: Double,
   vy: Double,
   vz: Double,
   spriteSet: SpriteSet
) : TextureSheetParticle(world, x, y, z) {
   init {
      this.setSize(0.6F, 0.6F)
      this.quadSize *= 0.9F
      this.lifetime = Math.max(1, 40 + (this.random.nextInt(40) - 20))
      this.gravity = 0.0F
      this.hasPhysics = true
      this.xd = vx * 0.95
      this.yd = vy * 0.95
      this.zd = vz * 0.95
      this.setSpriteFromAge(spriteSet)
   }

   public open fun getLightColor(partialTick: Float): Int {
      return 15728880
   }

   public open fun getRenderType(): ParticleRenderType {
      val var10000: ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_LIT
      return var10000
   }

   public open fun tick() {
      super.tick()
      this.quadSize *= 0.95F
   }

   public companion object {
      public fun provider(spriteSet: SpriteSet): com.atsuishio.superbwarfare.client.particle.WhiteStarParticle.WhiteStarParticleProvider {
         return WhiteStarParticle.WhiteStarParticleProvider(spriteSet)
      }
   }

   public class WhiteStarParticleProvider(spriteSet: SpriteSet) : ParticleProvider<SimpleParticleType> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      @ParametersAreNonnullByDefault
      public open fun createParticle(
         typeIn: SimpleParticleType,
         worldIn: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return WhiteStarParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet) as Particle
      }
   }
}
