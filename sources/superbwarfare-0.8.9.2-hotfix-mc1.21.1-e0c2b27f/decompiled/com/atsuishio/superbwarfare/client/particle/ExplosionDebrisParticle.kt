package com.atsuishio.superbwarfare.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class ExplosionDebrisParticle protected constructor(world: ClientLevel,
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

   public final var life: Int
      internal set

   public final var size: Float
      internal set

   init {
      this.spriteSet = spriteSet
      this.setSize(0.35F, 0.35F)
      this.quadSize *= 0.75F
      this.lifetime = Math.max(1, life + this.random.nextInt(1))
      this.gravity = 1.0F
      this.hasPhysics = true
      this.xd = vx
      this.yd = vy
      this.zd = vz
      this.setSpriteFromAge(this.spriteSet)
      this.targetR = rCol
      this.targetG = gCol
      this.targetB = bCol
      this.rCol = 1.0F
      this.gCol = 1.0F
      this.bCol = 1.0F
      this.fade = fade
      this.animationSpeed = animationSpeed
      this.sizeAdd = sizeAdd
      this.life = life
      this.size = size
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
         this.setSprite(this.spriteSet.get(this.age / 2 % 8 + 1, 8))
      }

      if (this.onGround) {
         this.remove()
      } else {
         this.targetR *= 0.92F
         this.targetG *= 0.92F
         this.targetB *= 0.92F
         this.fade *= 0.994F
         this.size *= 0.99F
         this.quadSize *= 0.99F
         val velocity: Vec3 = Vec3(this.xd, this.yd, this.zd)
         val l: Double = velocity.length()

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var i: Double = 0.0
         while (true) {
            if (i < l) break
            val pos: Vec3 = Vec3(this.xo, this.yo + (double)(this.bbHeight / (float)2), this.zo).add(velocity.normalize().scale(-i))
            val offset: Float = 2 * (this.random.nextFloat() - 0.5F)
            this.level
               .addParticle(
                  CustomFlareOption(this.targetR, this.targetG, this.targetB, this.life, this.fade, this.animationSpeed, this.sizeAdd, this.size),
                  pos.x + (double)offset * 0.05,
                  pos.y + (double)offset * 0.05,
                  pos.z + (double)offset * 0.05,
                  0.0,
                  0.0,
                  0.0
               )

            i += this.size * 3
         }

         this.xd *= 0.96
         this.yd *= 0.96
         this.zd *= 0.99
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider(spriteSet: SpriteSet) : ParticleProvider<ExplosionDebrisOption> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         pType: ExplosionDebrisOption,
         pLevel: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return ExplosionDebrisParticle(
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
