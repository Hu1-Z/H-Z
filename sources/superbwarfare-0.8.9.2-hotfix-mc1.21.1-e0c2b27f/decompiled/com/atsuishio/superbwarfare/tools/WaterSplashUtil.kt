package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.client.particle.CustomFlareOption
import com.atsuishio.superbwarfare.init.ModSounds
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nWaterSplashUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 WaterSplashUtil.kt\ncom/atsuishio/superbwarfare/tools/WaterSplashUtil\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,602:1\n1#2:603\n*E\n"])
public object WaterSplashUtil {
   private const val POWER_DAMAGE_SCALE: Float = 30.0F
   private const val POWER_MIN: Float = 0.1F
   private const val POWER_MAX: Float = 1.0F
   private const val FOAM_THRESHOLD: Float = 0.15F
   private const val FLASH_THRESHOLD: Float = 0.7F
   private const val COLUMN_THRESHOLD: Float = 0.6F
   private const val MIST_THRESHOLD: Float = 0.3F
   private final val WATER_ENTRY_DAMPING: Vec3 = Vec3(0.1, 0.1, 0.1)

   @JvmStatic
   public fun handleFluidImpact(
      level: ServerLevel,
      projectile: Projectile,
      location: Vec3,
      result: BlockHitResult,
      damage: Float,
      discardOnWater: Boolean = false
   ): Boolean {
      val face: Direction = result.getDirection()
      val state: BlockState = level.getBlockState(result.getBlockPos())
      val dir: Vec3 = Vec3((double)face.getStepX(), (double)face.getStepY(), (double)face.getStepZ())
         .add(projectile.getDeltaMovement().normalize().scale(-0.1))
         val var10000: Boolean
      if (state.getBlock() === Blocks.WATER && !projectile.isInWater()) {
         val var11: WaterSplashUtil = INSTANCE
         var11.spawnWaterSplash(level, projectile, location, dir, damage)
         if (discardOnWater) {
            projectile.discard()
         } else {
            projectile.setDeltaMovement(projectile.getDeltaMovement().multiply(WATER_ENTRY_DAMPING))
            INSTANCE.spawnUnderwaterBubbles(level, projectile, location)
         }

         var10000 = true
      } else if (state.getBlock() === Blocks.LAVA && !projectile.isInLava()) {
         val var10: WaterSplashUtil = INSTANCE
         var10.spawnLavaSplash(level, location, dir, state)
         projectile.discard()
         var10000 = true
      } else {
         var10000 = false
      }

      return var10000
   }

   private fun spawnWaterSplash(level: ServerLevel, projectile: Projectile, location: Vec3, dir: Vec3, damage: Float) {
      val rng: RandomSource = level.random
      val power: Float = RangesKt.coerceIn(damage / 30.0F, 0.1F, 1.0F)
      this.spawnFoamLayer(level, location, power)
      this.spawnDropLayer(level, location, power)
      if (power >= 0.7F) {
         this.spawnSurfaceFlash(level, location, power)
      }

      if (power >= 0.6F) {
         this.spawnColumnLayer(level, location, power)
      }

      this.spawnRingLayers(level, location, power)
      if (power >= 0.3F) {
         this.spawnVariedMist(level, location, power)
      }

      if (power > 0.3F) {
         val var10001: SimpleParticleType = ParticleTypes.RAIN
         ParticleTool.sendParticle(
            level,
            var10001 as ParticleOptions,
            location.x,
            location.y + 0.25,
            location.z,
            RangesKt.coerceIn((int)(power * (float)6), 0, 6),
            0.1 + 0.3 * (double)power,
            0.15,
            0.1 + 0.3 * (double)power,
            0.05,
            true
         )
      }

      this.playWaterSound(level, location, power)
   }

   private fun spawnFoamLayer(level: ServerLevel, location: Vec3, power: Float) {
      if (!(power < 0.15F)) {
         val rng: RandomSource = level.random
         val foamCount: Int = RangesKt.coerceIn((int)(power * (float)7), 1, 7)

         repeat(foamCount) { var6 ->
            val foam: CustomCloudOption = CustomCloudOption(
               0.88F + 0.08F * rng.nextFloat(),
               0.93F + 0.05F * rng.nextFloat(),
               0.98F,
               RangesKt.coerceAtLeast(15 + (int)((float)20 * power * rng.nextFloat()), 8),
               (0.06F + 0.1F * power) * (0.4F + 0.6F * rng.nextFloat()),
               0.0F,
               false,
               false
            )
            val angle: Double = rng.nextDouble() * 2.0 * Math.PI
            val lateralMag: Double = (0.03 + 0.07 * power) * rng.nextDouble()
            ParticleTool.sendParticle(
               level,
               foam,
               location.x + rng.triangle(0.0, 0.08 * (double)power),
               location.y + 0.01,
               location.z + rng.triangle(0.0, 0.08 * (double)power),
               0,
               Math.cos(angle) * lateralMag,
               0.005 + 0.01 * rng.nextDouble(),
               Math.sin(angle) * lateralMag,
               1.0,
               true
            )
         }
      }
   }

   private fun spawnDropLayer(level: ServerLevel, location: Vec3, power: Float) {
      val rng: RandomSource = level.random
      val dropCount: Int = RangesKt.coerceIn((int)((float)3 + power * (float)11), 3, 14)

      repeat(dropCount) { var6 ->
         val azimuth: Double = rng.nextDouble() * 2.0 * Math.PI
         val elevation: Double = Math.sqrt(rng.nextDouble()) * 1.208304866765305
         val lateralSpeed: Double = (0.15 + 0.45 * power) * (0.4 + 0.6 * rng.nextDouble())
         val verticalSpeed: Double = (0.15 + 0.65 * power) * (0.5 + 0.5 * rng.nextDouble())
         val vx: Double = Math.cos(azimuth) * lateralSpeed * Math.cos(elevation)
         val vy: Double = verticalSpeed * Math.sin(elevation)
         val vz: Double = Math.sin(azimuth) * lateralSpeed * Math.cos(elevation)
         val var10001: SimpleParticleType = ParticleTypes.SPLASH
         ParticleTool.sendParticle(
            level,
            var10001 as ParticleOptions,
            location.x + rng.triangle(0.0, 0.04),
            location.y + 0.05,
            location.z + rng.triangle(0.0, 0.04),
            0,
            vx,
            vy,
            vz,
            1.0,
            true
         )
      }
   }

   private fun spawnSurfaceFlash(level: ServerLevel, location: Vec3, power: Float) {
      val rng: RandomSource = level.random
      ParticleTool.sendParticle(
         level,
         CustomFlareOption(
            0.8F + 0.15F * level.random.nextFloat(), 0.88F + 0.1F * rng.nextFloat(), 1.0F, 8, 0.6F, 2, 0.012F, 0.04F + 0.06F * (power - 0.7F) / 0.3F
         ),
         location.x + rng.triangle(0.0, 0.06),
         location.y + 0.02,
         location.z + rng.triangle(0.0, 0.06),
         0,
         rng.triangle(0.0, 0.005),
         0.005,
         rng.triangle(0.0, 0.005),
         1.0,
         true
      )
   }

   private fun spawnColumnLayer(level: ServerLevel, location: Vec3, power: Float) {
      val rng: RandomSource = level.random
      val columnPower: Float = RangesKt.coerceIn((power - 0.6F) / 0.39999998F, 0.0F, 1.0F)
      val columnDrops: Int = RangesKt.coerceIn((int)((float)2 + columnPower * (float)8), 2, 10)

      repeat(columnDrops) { puffSize ->
         val azimuth: Double = rng.nextDouble() * 2.0 * Math.PI
         val lateralDrift: Double = (0.02 + 0.06 * columnPower) * rng.nextDouble()
         val vy: Double = 0.4 + 0.7 * columnPower + rng.nextDouble() * 0.2
         val var10001: SimpleParticleType = ParticleTypes.SPLASH
         ParticleTool.sendParticle(
            level,
            var10001 as ParticleOptions,
            location.x + rng.triangle(0.0, 0.03),
            location.y + 0.08,
            location.z + rng.triangle(0.0, 0.03),
            0,
            Math.cos(azimuth) * lateralDrift,
            vy,
            Math.sin(azimuth) * lateralDrift,
            1.0,
            true
         )
      }

      ParticleTool.sendParticle(
         level,
         CustomCloudOption(0.83F, 0.91F, 0.98F, (int)((float)70 + (float)80 * columnPower), 0.45F + 0.7F * columnPower, -0.005F, false, false),
         location.x + rng.triangle(0.0, 0.05),
         location.y + 0.12,
         location.z + rng.triangle(0.0, 0.05),
         0,
         rng.triangle(0.0, 0.012),
         0.12 + 0.18 * (double)columnPower,
         rng.triangle(0.0, 0.012),
         1.0,
         true
      )
   }

   private fun spawnRingLayers(level: ServerLevel, location: Vec3, power: Float) {
      val rng: RandomSource = level.random
      val ringLayers: Int = RangesKt.coerceIn((int)((float)1 + power * (float)2), 1, 3)
      val basePoints: Int = RangesKt.coerceIn((int)((float)8 + power * (float)16), 8, 24)

      repeat(ringLayers) { layer ->
         val speed: Double = 0.06 + 0.18 * power * (1.0F - (float)layer / ringLayers)
         val ringParticle: CustomCloudOption = CustomCloudOption(
            1.0F, 1.0F, 1.0F, (int)(80 + 100 * power * (1.0F + layer * 0.3F)), (0.1F + 0.42F * power) * (1.0F - layer * 0.2F), -0.002F, false, false
         )
         val points: Int = RangesKt.coerceAtLeast(basePoints - layer * 4, 6)
         val angleStep: Double = (Math.PI * 2) / points

         repeat(points) { var17 ->
            val angle: Double = angleStep * var17
            val speedJitter: Double = speed * (0.85 + 0.3 * rng.nextDouble())
            ParticleTool.sendParticle(
               level,
               ringParticle,
               location.x + rng.triangle(0.0, 0.015 * (double)power),
               location.y + 0.02,
               location.z + rng.triangle(0.0, 0.015 * (double)power),
               0,
               Math.cos(angle) * speedJitter,
               0.0,
               Math.sin(angle) * speedJitter,
               1.0,
               true
            )
         }
      }
   }

   private fun spawnVariedMist(level: ServerLevel, location: Vec3, power: Float) {
      if (!(power < 0.3F)) {
         val rng: RandomSource = level.random
         val mistCount: Int = RangesKt.coerceIn((int)((float)1 + power * (float)6), 1, 7)

         repeat(mistCount) { var6 ->
            val itx: Float = rng.nextFloat()
            val mistSize: Float = RangesKt.coerceIn((0.1F + 0.8F * power) * (0.15F + 0.85F * (1.0F - itx * itx)), 0.08F, 1.1F)
            val mistParticle: CustomCloudOption = CustomCloudOption(
               0.8F + 0.12F * rng.nextFloat(),
               0.87F + 0.09F * rng.nextFloat(),
               0.93F + 0.06F * rng.nextFloat(),
               RangesKt.coerceAtLeast(55 + (int)((float)130 * power * (0.6F + 0.8F * mistSize / (0.1F + 0.8F * power))), 30),
               mistSize,
               -0.003F,
               false,
               false
            )
            val spreadRadius: Double = 0.08 + 0.18 * power * (0.3 + 0.7 * mistSize)
            val angle: Double = rng.nextDouble() * 2.0 * Math.PI
            val radialOffset: Double = spreadRadius * rng.nextDouble()
            ParticleTool.sendParticle(
               level,
               mistParticle,
               location.x + Math.cos(angle) * radialOffset,
               location.y + 0.05 + rng.nextDouble() * 0.18 * (double)power,
               location.z + Math.sin(angle) * radialOffset,
               0,
               rng.triangle(0.0, 0.008 + 0.01 * (double)power),
               0.006 + 0.025 * (double)power * rng.nextDouble(),
               rng.triangle(0.0, 0.008 + 0.01 * (double)power),
               1.0,
               true
            )
         }
      }
   }

   private fun spawnUnderwaterBubbles(level: ServerLevel, projectile: Projectile, location: Vec3) {
      val movementLength: Double = projectile.getDeltaMovement().length()

      // $VF: Unable to resugar Kotlin loop from Java for loop
      var i: Double = 0.0
      while (true) {
         if (i < movementLength) break
         val p: Vec3 = location.add(projectile.getDeltaMovement().normalize().scale(i))
         val var10001: SimpleParticleType = ParticleTypes.BUBBLE_COLUMN_UP
         ParticleTool.sendParticle(level, var10001 as ParticleOptions, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.001, false)

         i++
      }
   }

   private fun spawnLavaSplash(level: ServerLevel, location: Vec3, dir: Vec3, state: BlockState) {
      val rng: RandomSource = level.random
      val particleData: BlockParticleOption = BlockParticleOption(ParticleTypes.BLOCK, state)

      repeat(6) { i ->
         val var10000: VectorTool = VectorTool.INSTANCE
         val spreadDir: Vec3 = var10000.randomSpreadVec(rng, dir, 20.0)
         ParticleTool.sendParticle(
            level,
            particleData as ParticleOptions,
            location.x + 0.1 * (double)i * dir.x,
            location.y + 0.1 * (double)i * dir.y,
            location.z + 0.1 * (double)i * dir.z,
            0,
            spreadDir.x,
            spreadDir.y,
            spreadDir.z,
            10.0,
            true
         )
      }

      val var10001: SimpleParticleType = ParticleTypes.LAVA
      ParticleTool.sendParticle(level, var10001 as ParticleOptions, location.x, location.y, location.z, 4, 0.0, 0.0, 0.0, 0.6, true)
      level.playSound(null, BlockPos((int)location.x, (int)location.y, (int)location.z), SoundEvents.LAVA_POP, SoundSource.BLOCKS, 1.0F, 1.0F)
   }

   private fun playWaterSound(level: ServerLevel, location: Vec3, power: Float) {
      level.playSound(
         null,
         BlockPos((int)location.x, (int)location.y, (int)location.z),
         ModSounds.HIT_WATER.get() as SoundEvent,
         SoundSource.BLOCKS,
         0.25F + 0.75F * power,
         1.3F - 0.4F * power
      )
   }
}
