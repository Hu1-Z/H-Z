package com.atsuishio.superbwarfare.client.particle

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3f

public class BulletDecalParticle @JvmOverloads  public constructor(level: ClientLevel,
   x: Double,
   y: Double,
   z: Double,
   direction: Direction,
   pos: BlockPos,
   rCol: Float = 0.0F,
   gCol: Float = 0.0F,
   bCol: Float = 0.0F
) : TextureSheetParticle(level, x, y, z) {
   private final val direction: Direction
   private final val pos: BlockPos
   private final var uOffset: Int
   private final var vOffset: Int
   private final var textureDensity: Float

   init {
      val var10001: TextureAtlasSprite = this.getSprite(pos)
      this.setSprite(var10001)
      this.direction = direction
      this.pos = pos
      this.lifetime = 200
      this.hasPhysics = false
      this.gravity = 0.0F
      this.quadSize = 0.05F
      if (this.shouldRemove()) {
         this.remove()
      }

      this.rCol = rCol
      this.gCol = gCol
      this.bCol = bCol
      this.alpha = 0.9F
   }

   protected open fun setSprite(sprite: TextureAtlasSprite) {
      super.setSprite(sprite)
      this.uOffset = this.random.nextInt(16)
      this.vOffset = this.random.nextInt(16)
      this.textureDensity = (sprite.getU1() - sprite.getU0()) / 16.0F
   }

   private fun getSprite(pos: BlockPos): TextureAtlasSprite? {
      val clientLevel: ClientLevel = clientLevel
      return if (clientLevel != null)
         mc.getBlockRenderer().getBlockModelShaper().getTexture(clientLevel.getBlockState(pos), clientLevel as Level, pos)
         else
         mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(MissingTextureAtlasSprite.getLocation()) as TextureAtlasSprite
      }

   protected open fun getU0(): Float {
      return this.sprite.getU0() + this.uOffset * this.textureDensity
   }

   protected open fun getV0(): Float {
      return this.sprite.getV0() + this.vOffset * this.textureDensity
   }

   protected open fun getU1(): Float {
      return this.getU0() + this.textureDensity
   }

   protected open fun getV1(): Float {
      return this.getV0() + this.textureDensity
   }

   public open fun tick() {
      super.tick()
      if (this.shouldRemove()) {
         this.remove()
      }
   }

   public open fun render(buffer: VertexConsumer, renderInfo: Camera, partialTicks: Float) {
      val view: Vec3 = renderInfo.getPosition()
      val particleX: Float = (float)(Mth.lerp((double)partialTicks, this.xo, this.x) - view.x())
      val particleY: Float = (float)(Mth.lerp((double)partialTicks, this.yo, this.y) - view.y())
      val particleZ: Float = (float)(Mth.lerp((double)partialTicks, this.zo, this.z) - view.z())
      val quaternion: Quaternionf = this.direction.getRotation()
      val points: Array<Vector3f> = arrayOf(
         Vector3f(-1.0F, 0.01F, -1.0F),
         Vector3f(-1.0F, 0.01F, 1.0F),
         Vector3f(1.0F, 0.01F, 1.0F),
         Vector3f(1.0F, 0.01F, -1.0F)
      )
      val var25: Float = this.getQuadSize(partialTicks)

      repeat(3) { u0 ->
         val u1: Vector3f = points[u0]
         points[u0].rotate(quaternion as Quaternionfc)
         u1.mul(var25)
         u1.add(particleX, particleY, particleZ)
      }

      val var26: Float = this.getU0()
      val var27: Float = this.getU1()
      val v0: Float = this.getV0()
      val v1: Float = this.getV1()
      val light: Int = Math.max(15 - this.age / 2, 0)
      val colorPercent: Float = light / 15.0F
      val red: Float = this.rCol * (light / 15.0F)
      val green: Float = this.gCol * (light / 15.0F)
      val blue: Float = this.bCol * colorPercent
      val threshold: Double = 0.98 * this.lifetime
      val alphaFade: Float = this.alpha * (1.0F - (float)(Math.max((double)this.age - 0.98 * (double)this.lifetime, 0.0) / (this.lifetime - threshold)))
      buffer.addVertex(points[0].x(), points[0].y(), points[0].z()).setUv(var27, v1).setColor(red, green, blue, alphaFade).setLight(15728880)
      buffer.addVertex(points[1].x(), points[1].y(), points[1].z()).setUv(var27, v0).setColor(red, green, blue, alphaFade).setLight(15728880)
      buffer.addVertex(points[2].x(), points[2].y(), points[2].z()).setUv(var26, v0).setColor(red, green, blue, alphaFade).setLight(15728880)
      buffer.addVertex(points[3].x(), points[3].y(), points[3].z()).setUv(var26, v1).setColor(red, green, blue, alphaFade).setLight(15728880)
   }

   private fun shouldRemove(): Boolean {
      val blockState: BlockState = this.level.getBlockState(this.pos)
      label23@
      if (blockState.isAir()) {
         return true
      } else {
         val shape: VoxelShape = blockState.getCollisionShape(this.level as BlockGetter, this.pos)
         return shape.isEmpty()
            || !shape.bounds().move(this.pos).intersects(this.x - 0.1, this.y - 0.1, this.z - 0.1, this.x + 0.1, this.y + 0.1, this.z + 0.1)
         }
   }

   public open fun getRenderType(): ParticleRenderType {
      val var10000: ParticleRenderType = ParticleRenderType.TERRAIN_SHEET
      return var10000
   }

   @JvmOverloads
   fun BulletDecalParticle(level: ClientLevel, x: Double, y: Double, z: Double, direction: Direction, pos: BlockPos, rCol: Float, gCol: Float) {
      this(level, x, y, z, direction, pos, rCol, gCol, 0.0F, 256, null)
   }

   @JvmOverloads
   fun BulletDecalParticle(level: ClientLevel, x: Double, y: Double, z: Double, direction: Direction, pos: BlockPos, rCol: Float) {
      this(level, x, y, z, direction, pos, rCol, 0.0F, 0.0F, 384, null)
   }

   @JvmOverloads
   fun BulletDecalParticle(level: ClientLevel, x: Double, y: Double, z: Double, direction: Direction, pos: BlockPos) {
      this(level, x, y, z, direction, pos, 0.0F, 0.0F, 0.0F, 448, null)
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider : ParticleProvider<BulletDecalOption> {
      public open fun createParticle(
         option: BulletDecalOption,
         level: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return BulletDecalParticle(level, x, y, z, option.direction, option.pos, option.red, option.green, option.blue) as Particle
      }
   }
}
