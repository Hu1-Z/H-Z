package com.atsuishio.superbwarfare.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockAndTintGetter
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class CustomCloudParticle protected constructor(world: ClientLevel,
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
   size: Float,
   gravity: Float,
   cooldown: Boolean,
   light: Boolean
) : TextureSheetParticle(world, x, y, z) {
   private final val spriteSet: SpriteSet

   protected final var cooldown: Boolean
      internal set

   protected final var light: Boolean
      internal set

   init {
      this.spriteSet = spriteSet
      this.setSize(0.4F, 0.4F)
      this.quadSize *= size
      this.lifetime = Math.max(1, life + (this.random.nextInt(life) - (int)(0.1 * (double)life)))
      this.gravity = gravity
      this.hasPhysics = false
      this.xd = vx
      this.yd = vy
      this.zd = vz
      this.setSpriteFromAge(this.spriteSet)
      this.rCol = rCol
      this.gCol = gCol
      this.bCol = bCol
      this.cooldown = cooldown
      this.light = light
   }

   public open fun getLightColor(partialTick: Float): Int {
      val blockpos: BlockPos = BlockPos.containing(this.x, this.y + (double)1, this.z)
      return if (this.light) 15728880 else (if (this.level.isLoaded(blockpos)) LevelRenderer.getLightColor(this.level as BlockAndTintGetter, blockpos) else 0)
   }

   public open fun getRenderType(): ParticleRenderType {
      val var10000: ParticleRenderType
      if (this.light) {
         var10000 = ParticleRenderType.PARTICLE_SHEET_LIT
      } else {
         var10000 = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT
      }

      return var10000
   }

   public open fun tick() {
      super.tick()
      if (this.cooldown) {
         this.rCol *= 0.985F
         this.gCol *= 0.985F
         this.bCol *= 0.985F
      }

      if (!this.removed) {
         this.setSprite(this.spriteSet.get(Math.min(this.age / 8 + 1, 8), 8))
      }

      if (this.age++ < this.lifetime && !(this.alpha <= 0.0F)) {
         this.alpha = 1 - (float)this.age / this.lifetime
      } else {
         this.remove()
      }

      this.xd *= 0.85
      this.yd *= 0.85
      this.zd *= 0.85
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider(spriteSet: SpriteSet) : ParticleProvider<CustomCloudOption> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         pType: CustomCloudOption,
         pLevel: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return CustomCloudParticle(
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
            pType.size,
            pType.gravity,
            pType.cooldown,
            pType.light
         ) as Particle
      }
   }
}
