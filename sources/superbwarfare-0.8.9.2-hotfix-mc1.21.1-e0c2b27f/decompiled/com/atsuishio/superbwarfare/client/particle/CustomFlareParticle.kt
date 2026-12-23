package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.client.renderer.ModParticleRenderTypes
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.level.LightLayer
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class CustomFlareParticle protected constructor(world: ClientLevel,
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
   size: Float,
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

   public final var targetR: Float
      internal set

   public final var targetG: Float
      internal set

   public final var targetB: Float
      internal set

   init {
      this.spriteSet = spriteSet
      this.setSize(0.45F, 0.45F)
      this.quadSize *= size * 14
      this.lifetime = Math.max(1, life + this.random.nextInt(1))
      this.gravity = -0.05F
      this.hasPhysics = false
      this.xd = vx * 0.6
      this.yd = vy * 0.6
      this.zd = vz * 0.6
      this.setSpriteFromAge(this.spriteSet)
      this.targetR = rCol
      this.targetG = gCol
      this.targetB = bCol
      this.rCol = 1.0F
      this.gCol = 1.0F
      this.bCol = 1.0F
      this.roll = (float)Math.random() * 0.03141593F
      this.fade = fade
      this.animationSpeed = animationSpeed
      this.sizeAdd = sizeAdd
   }

   public open fun getLightColor(partialTick: Float): Int {
      val blockPos: BlockPos = BlockPos.containing(this.x, this.y, this.z)
      val var7: Int
      val var8: Int
      if (this.level.getChunk(blockPos) != null && this.y <= this.level.getMaxBuildHeight()) {
         var7 = this.level.getBrightness(LightLayer.BLOCK, blockPos)
         var8 = this.level.getBrightness(LightLayer.SKY, blockPos)
      } else {
         var7 = 0
         var8 = 15
      }

      return RangesKt.coerceIn((int)Mth.lerp(this.alpha, (float)var7, 15.0F), 0, 15) shl 4 or RangesKt.coerceIn(
         (int)Mth.lerp(this.alpha, (float)var8, 15.0F), 0, 15
      ) shl 20
   }

   public open fun getRenderType(): ParticleRenderType {
      return ModParticleRenderTypes.INSTANCE.PARTICLE_SHEET_SOFT_TRANSLUCENT
   }

   public open fun tick() {
      super.tick()
      if (!this.removed) {
         this.setSprite(this.spriteSet.get(RangesKt.coerceIn(this.age / this.animationSpeed % 12 + 1, 0, 12), 12))
      }

      this.quadSize = this.quadSize + this.sizeAdd
      this.alpha = this.alpha * this.fade
      this.rCol = Mth.lerp(0.1F, this.rCol, this.targetR)
      this.gCol = Mth.lerp(0.15F, this.gCol, this.targetG)
      this.bCol = Mth.lerp(0.2F, this.bCol, this.targetB)
      if (this.y > this.level.getMaxBuildHeight() * 2) {
         this.remove()
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider(spriteSet: SpriteSet) : ParticleProvider<CustomFlareOption> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         pType: CustomFlareOption,
         pLevel: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return CustomFlareParticle(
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
            pType.size,
            pType.animationSpeed,
            pType.sizeAdd
         ) as Particle
      }
   }
}
