package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.client.particle.CustomFlareOption
import com.atsuishio.superbwarfare.client.particle.ExplosionDebrisOption
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ExplosionParticleMessage
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage
import com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType##Lambda_0_150
import com.google.gson.annotations.SerializedName
import kotlin.enums.EnumEntries
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public object ParticleTool {
   @JvmStatic
   public fun <T : ParticleOptions> sendParticle(
      level: ServerLevel,
      particle: T,
      x: Double,
      y: Double,
      z: Double,
      count: Int,
      xOffset: Double,
      yOffset: Double,
      zOffset: Double,
      speed: Double,
      force: Boolean
   ) {
      for (serverPlayer in level.players()) {
         sendParticle(level, particle, x, y, z, count, xOffset, yOffset, zOffset, speed, force, serverPlayer)
      }
   }

   @JvmStatic
   public fun <T : ParticleOptions> sendParticle(
      level: ServerLevel,
      particle: T,
      x: Double,
      y: Double,
      z: Double,
      count: Int,
      xOffset: Double,
      yOffset: Double,
      zOffset: Double,
      speed: Double,
      force: Boolean,
      viewer: ServerPlayer
   ) {
      level.sendParticles(viewer, particle, force, x, y, z, count, xOffset, yOffset, zOffset, speed)
   }

   @JvmStatic
   public fun spawnExplosionParticles(type: com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType?, level: Level, pos: Vec3) {
      var typex: ParticleTool.ParticleType = type
      if (type == null) {
         typex = ParticleTool.ParticleType.MINI
      }

      if (level is ServerLevel) {
         INSTANCE.playExplosionSounds(typex, level as ServerLevel, pos)
         INSTANCE.playExplosionShake(typex, level as ServerLevel, pos)
         ExplosionParticleMessage.Companion.sendToNearbyPlayers(level as ServerLevel, typex, pos)
      } else {
         spawnExplosionParticlesClient(typex, level, pos)
      }
   }

   @JvmStatic
   public fun spawnExplosionParticlesClient(type: com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType, level: Level, pos: Vec3) {
      when (ParticleTool.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
         1 -> INSTANCE.spawnMiniExplosionParticlesInternal(level, pos)
         2 -> INSTANCE.spawnSmallExplosionParticlesInternal(level, pos)
         3 -> INSTANCE.spawnMediumExplosionParticlesInternal(level, pos)
         4 -> INSTANCE.spawnLargeExplosionParticlesInternal(level, pos)
         5 -> INSTANCE.spawnHugeExplosionParticlesInternal(level, pos)
         6 -> INSTANCE.spawnGiantExplosionParticlesInternal(level, pos)
         7 -> INSTANCE.spawnEpicExplosionParticlesInternal(level, pos)
         else -> throw NoWhenBranchMatchedException()
      }
   }

   private fun playExplosionSounds(type: com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType, level: ServerLevel, pos: Vec3) {
      when (ParticleTool.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
         1 -> level.playSound(
               null, BlockPos.containing(pos.x, pos.y + (double)1, pos.z), ModSounds.MINI_EXPLOSION.get() as SoundEvent, SoundSource.BLOCKS, 4.0F, 1.0F
            )
         2 -> {
            var var18: Any = ModSounds.EXPLOSION_CLOSE.get()
            SoundTool.playDistantSound(level, var18 as SoundEvent, pos, 2.0F, 1.0F, null)
            var18 = ModSounds.EXPLOSION_FAR.get()
            SoundTool.playDistantSound(level, var18 as SoundEvent, pos, 8.0F, 1.0F, null)
            var18 = ModSounds.EXPLOSION_VERY_FAR.get()
            SoundTool.playDistantSound(level, var18 as SoundEvent, pos, 32.0F, 1.0F, null)
         }
         3 -> {
            var var15: Any = ModSounds.EXPLOSION_CLOSE.get()
            SoundTool.playDistantSound(level, var15 as SoundEvent, pos, 4.0F, 1.0F, null)
            var15 = ModSounds.EXPLOSION_FAR.get()
            SoundTool.playDistantSound(level, var15 as SoundEvent, pos, 16.0F, 1.0F, null)
            var15 = ModSounds.EXPLOSION_VERY_FAR.get()
            SoundTool.playDistantSound(level, var15 as SoundEvent, pos, 32.0F, 1.0F, null)
         }
         4 -> {
            var var12: Any = ModSounds.HUGE_EXPLOSION_CLOSE.get()
            SoundTool.playDistantSound(level, var12 as SoundEvent, pos, 6.0F, 1.0F, null)
            var12 = ModSounds.HUGE_EXPLOSION_FAR.get()
            SoundTool.playDistantSound(level, var12 as SoundEvent, pos, 20.0F, 1.0F, null)
            var12 = ModSounds.HUGE_EXPLOSION_VERY_FAR.get()
            SoundTool.playDistantSound(level, var12 as SoundEvent, pos, 64.0F, 1.0F, null)
         }
         5 -> {
            var var9: Any = ModSounds.HUGE_EXPLOSION_CLOSE.get()
            SoundTool.playDistantSound(level, var9 as SoundEvent, pos, 8.0F, 1.0F, null)
            var9 = ModSounds.HUGE_EXPLOSION_FAR.get()
            SoundTool.playDistantSound(level, var9 as SoundEvent, pos, 24.0F, 1.0F, null)
            var9 = ModSounds.HUGE_EXPLOSION_VERY_FAR.get()
            SoundTool.playDistantSound(level, var9 as SoundEvent, pos, 128.0F, 1.0F, null)
         }
         6 -> {
            var var6: Any = ModSounds.HUGE_EXPLOSION_CLOSE.get()
            SoundTool.playDistantSound(level, var6 as SoundEvent, pos, 12.0F, 1.0F, null)
            var6 = ModSounds.HUGE_EXPLOSION_FAR.get()
            SoundTool.playDistantSound(level, var6 as SoundEvent, pos, 32.0F, 1.0F, null)
            var6 = ModSounds.HUGE_EXPLOSION_VERY_FAR.get()
            SoundTool.playDistantSound(level, var6 as SoundEvent, pos, 192.0F, 1.0F, null)
         }
         7 -> {
            var var10001: Any = ModSounds.EPIC_EXPLOSION_CLOSE.get()
            SoundTool.playDistantSound(level, var10001 as SoundEvent, pos, 24.0F, 1.0F, null)
            var10001 = ModSounds.EPIC_EXPLOSION_FAR.get()
            SoundTool.playDistantSound(level, var10001 as SoundEvent, pos, 38.0F, 1.0F, null)
            var10001 = ModSounds.EPIC_EXPLOSION_VERY_FAR.get()
            SoundTool.playDistantSound(level, var10001 as SoundEvent, pos, 132.0F, 1.0F, null)
         }
         else -> throw NoWhenBranchMatchedException()
      }
   }

   private fun playExplosionShake(type: com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType, level: ServerLevel, pos: Vec3) {
      when (ParticleTool.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
         5 -> ShakeClientMessage.Companion.sendToNearbyPlayers(level as Level, pos.x, pos.y, pos.z, 192.0, 30.0, 12.0)
         6 -> ShakeClientMessage.Companion.sendToNearbyPlayers(level as Level, pos.x, pos.y, pos.z, 384.0, 30.0, 16.0)
         7 -> ShakeClientMessage.Companion.sendToNearbyPlayers(level as Level, pos.x, pos.y, pos.z, 768.0, 54.0, 9.0)
         else -> {}
      }
   }

   private fun sendParticleClient(
      level: Level,
      particle: ParticleOptions,
      x: Double,
      y: Double,
      z: Double,
      count: Int,
      xDist: Double,
      yDist: Double,
      zDist: Double,
      maxSpeed: Double
   ) {
      val random: RandomSource = level.random

      repeat(count) { var19 ->
         level.addParticle(
            particle,
            true,
            x + random.nextGaussian() * xDist,
            y + random.nextGaussian() * yDist,
            z + random.nextGaussian() * zDist,
            random.nextGaussian() * maxSpeed,
            random.nextGaussian() * maxSpeed,
            random.nextGaussian() * maxSpeed
         )
      }
   }

   private fun sendDirectionalParticleClient(
      level: Level,
      particle: ParticleOptions,
      x: Double,
      y: Double,
      z: Double,
      xSpeed: Double,
      ySpeed: Double,
      zSpeed: Double
   ) {
      level.addParticle(particle, true, x, y, z, xSpeed, ySpeed, zSpeed)
   }

   @JvmStatic
   public fun spawnMiniExplosionParticles(level: Level, pos: Vec3) {
      spawnExplosionParticles(ParticleTool.ParticleType.MINI, level, pos)
   }

   @JvmStatic
   public fun spawnSmallExplosionParticles(level: Level, pos: Vec3) {
      spawnExplosionParticles(ParticleTool.ParticleType.SMALL, level, pos)
   }

   @JvmStatic
   public fun spawnMediumExplosionParticles(level: Level, pos: Vec3) {
      spawnExplosionParticles(ParticleTool.ParticleType.MEDIUM, level, pos)
   }

   @JvmStatic
   public fun spawnLargeExplosionParticles(level: Level, pos: Vec3) {
      spawnExplosionParticles(ParticleTool.ParticleType.LARGE, level, pos)
   }

   @JvmStatic
   public fun spawnHugeExplosionParticles(level: Level, pos: Vec3) {
      spawnExplosionParticles(ParticleTool.ParticleType.HUGE, level, pos)
   }

   @JvmStatic
   public fun spawnGiantExplosionParticles(level: Level, pos: Vec3) {
      spawnExplosionParticles(ParticleTool.ParticleType.GIANT, level, pos)
   }

   @JvmStatic
   public fun spawnEpicExplosionParticles(level: Level, pos: Vec3) {
      spawnExplosionParticles(ParticleTool.ParticleType.EPIC, level, pos)
   }

   private fun spawnMiniExplosionParticlesInternal(level: Level, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      var var10002: ParticleOptions = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002, x, y, z, 2, 0.1, 0.1, 0.1, 0.02)
      var10002 = ParticleTypes.EXPLOSION
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y, z, 2, 0.05, 0.05, 0.05, 1.0)
      var10002 = ParticleTypes.LARGE_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y, z, 1, 0.2, 0.2, 0.2, 0.02)
      var10002 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
      this.sendParticleClient(level, var10002, x, y, z, 7, 0.0, 0.0, 0.0, 0.4)
      val var12: SimpleParticleType = ParticleTypes.FLASH
      this.sendParticleClient(level, var12 as ParticleOptions, x, y, z, 1, 0.0, 0.0, 0.0, 20.0)
   }

   private fun spawnSmallExplosionParticlesInternal(level: Level, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      var var10002: ParticleOptions = ParticleTypes.EXPLOSION
      this.sendParticleClient(level, var10002, x, y, z, 2, 0.05, 0.05, 0.05, 1.0)
      var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y, z, 3, 0.1, 0.1, 0.1, 0.02)
      var10002 = ParticleTypes.LARGE_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y, z, 4, 0.2, 0.2, 0.2, 0.02)
      var10002 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
      this.sendParticleClient(level, var10002, x, y, z, 8, 0.0, 0.0, 0.0, 0.6)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 10, 0.25F, 1, 0.2F, 4.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
   }

   private fun spawnMediumExplosionParticlesInternal(level: Level, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      var var10002: ParticleOptions = ParticleTypes.EXPLOSION
      this.sendParticleClient(level, var10002, x, y + (double)1, z, 4, 1.0, 1.0, 1.0, 1.0)
      var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y + (double)1, z, 3, 0.2, 1.0, 0.2, 0.02)
      var10002 = ParticleTypes.LARGE_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y + (double)1, z, 6, 0.8, 1.0, 0.8, 0.02)
      var10002 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
      this.sendParticleClient(level, var10002, x, y + 0.2, z, 8, 0.0, 0.0, 0.0, 0.8)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 10, 0.25F, 1, 0.2F, 6.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 0.9F, 0.8F, 10, 0.25F, 1, 0.4F, 8.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(0.5F, 0.25F, 0.0F, 40, 0.85F, 1, 0.25F, 0.0F, 128, null), x, y + 0.5, z, 1, 0.75, 1.2, 0.75, 0.05)
      this.sendParticleClient(
         level,
         CustomFlareOption(0.667F, 0.631F, 0.592F, 40, 0.85F, (int)((double)8 + (double)16 * Math.random()), 0.002F, 0.6F + 0.8F * (float)Math.random()),
         x,
         y,
         z,
         16,
         2.4,
         0.05,
         2.4,
         0.02
      )
      this.sendParticleClient(
         level,
         ExplosionDebrisOption(0.5F, 0.2F, 0.0F, 12, 0.75F, (int)((double)8 + (double)8 * Math.random()), 0.01F, 0.1F),
         x,
         y + 0.5,
         z,
         8,
         0.0,
         0.0,
         0.0,
         0.8
      )
   }

   private fun spawnLargeExplosionParticlesInternal(level: Level, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      var var10002: ParticleOptions = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002, x, y + (double)1, z, 10, 0.5, 2.0, 0.5, 0.02)
      var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y + 0.25, z, 20, 5.0, 0.001, 5.0, 0.01)
      var10002 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
      this.sendParticleClient(level, var10002, x, y + 0.2, z, 20, 0.0, 0.0, 0.0, 1.2)
      val var14: SimpleParticleType = ParticleTypes.EXPLOSION
      this.sendParticleClient(level, var14 as ParticleOptions, x, y + (double)1, z, 10, 1.5, 1.5, 1.5, 1.0)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 10, 0.25F, 1, 0.3F, 8.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 0.9F, 0.8F, 10, 0.25F, 1, 0.6F, 12.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(0.6F, 0.58F, 0.57F, 40, 0.88F, 1, 0.2F, 0.0F, 128, null), x, y + (double)1, z, 4, 1.3, 1.7, 1.3, 0.05)
      this.sendParticleClient(level, CustomFlareOption(0.25F, 0.125F, 0.0F, 60, 0.88F, 3, 0.25F, 0.0F, 128, null), x, y + (double)1, z, 2, 1.3, 1.7, 1.3, 0.05)
      this.sendParticleClient(
         level,
         CustomFlareOption(0.667F, 0.631F, 0.592F, 50, 0.86F, (int)((double)8 + (double)16 * Math.random()), 0.003F, 0.6F + 0.8F * (float)Math.random()),
         x,
         y,
         z,
         30,
         3.2,
         0.05,
         3.2,
         0.04
      )
      this.sendParticleClient(
         level,
         ExplosionDebrisOption(0.5F, 0.43F, 0.16F, 60, 0.91F, (int)((double)8 + (double)8 * Math.random()), 0.014F, 0.13F),
         x,
         y + 0.5,
         z,
         26,
         0.0,
         0.0,
         0.0,
         0.8
      )

      repeat(149) { i ->
         val v: Vec3 = Vec3(1.0, 0.0, 0.0).yRot((float)((double)i * Math.random()))
         this.sendDirectionalParticleClient(level, CustomCloudOption(16777215, 3, 2.0F, 0.0F, false, false), x, y + 0.2, z, v.x * 12.0, v.y * 12.0, v.z * 12.0)
      }

      repeat(5) { var11 ->
         Mod.Companion
            .queueClientWork(
               var11,
               { 
                  INSTANCE.sendParticleClient(
                     `$level`,
                     CustomFlareOption(
                        0.5F - (float)`$i` / (float)10, 0.25F - (float)`$i` / (float)20, 0.0F, 8 * `$i`, 0.85F, 4, 0.25F, 0.7F + 0.08F * (float)`$i`
                     ),
                     `$x`,
                     `$y` + 1.3 + 0.8 * (double)`$i`,
                     `$z`,
                     `$i`,
                     1.1,
                     0.4,
                     1.1,
                     0.1
                  )
               }
            )
         }
   }

   private fun spawnHugeExplosionParticlesInternal(level: Level, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      var var10002: ParticleOptions = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002, x, y + (double)1, z, 10, 0.75, 2.2, 0.75, 0.02)
      var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y + 0.25, z, 10, 8.0, 0.001, 8.0, 0.01)
      var10002 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
      this.sendParticleClient(level, var10002, x, y + 0.2, z, 40, 0.0, 0.0, 0.0, 1.2)
      val var14: SimpleParticleType = ParticleTypes.EXPLOSION
      this.sendParticleClient(level, var14 as ParticleOptions, x, y + (double)1, z, 10, 2.5, 2.5, 2.5, 1.0)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 10, 0.5F, 2, 20.0F, 3.0F), x, y + (double)3, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 10, 0.25F, 1, 0.3F, 12.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 0.9F, 0.8F, 10, 0.25F, 1, 0.6F, 17.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(0.6F, 0.58F, 0.57F, 60, 0.9F, 1, 0.4F, 0.0F, 128, null), x, y + (double)1, z, 8, 1.3, 1.7, 1.3, 0.05)
      this.sendParticleClient(level, CustomFlareOption(0.25F, 0.125F, 0.0F, 80, 0.9F, 3, 0.5F, 0.0F, 128, null), x, y + (double)1, z, 4, 1.3, 1.7, 1.3, 0.05)
      this.sendParticleClient(
         level,
         CustomFlareOption(0.667F, 0.631F, 0.592F, 50, 0.86F, (int)((double)8 + (double)16 * Math.random()), 0.003F, 0.6F + 0.8F * (float)Math.random()),
         x,
         y,
         z,
         55,
         4.0,
         0.05,
         4.2,
         0.04
      )
      this.sendParticleClient(
         level,
         ExplosionDebrisOption(0.5F, 0.43F, 0.16F, 60, 0.91F, (int)((double)8 + (double)8 * Math.random()), 0.014F, 0.13F),
         x,
         y + 0.5,
         z,
         40,
         0.0,
         0.0,
         0.0,
         0.8
      )

      repeat(5) { i ->
         Mod.Companion
            .queueClientWork(
               i,
               { 
                  INSTANCE.sendParticleClient(
                     `$level`,
                     CustomFlareOption(
                        0.5F - (float)`$i` / (float)10, 0.25F - (float)`$i` / (float)20, 0.0F, 10 * `$i`, 0.9F, 4, 0.35F, (float)1 + 0.1F * (float)`$i`
                     ),
                     `$x`,
                     `$y` + (double)2 + 1.2 * (double)`$i`,
                     `$z`,
                     `$i`,
                     1.5,
                     0.5,
                     1.5,
                     0.1
                  )
               }
            )
         }

      repeat(149) { var11 ->
         val v: Vec3 = Vec3(1.0, 0.0, 0.0).yRot((float)((double)var11 * Math.random()))
         this.sendDirectionalParticleClient(level, CustomCloudOption(16777215, 3, 3.0F, 0.0F, false, false), x, y + 0.2, z, v.x * 16.0, v.y * 16.0, v.z * 16.0)
      }
   }

   private fun spawnGiantExplosionParticlesInternal(level: Level, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      var var10002: ParticleOptions = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002, x, y + (double)1, z, 20, 0.75, 2.2, 0.75, 0.02)
      var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.sendParticleClient(level, var10002 as ParticleOptions, x, y + 0.25, z, 20, 12.0, 0.001, 12.0, 0.01)
      var10002 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
      this.sendParticleClient(level, var10002, x, y + 0.2, z, 100, 0.0, 0.0, 0.0, 2.0)
      val var14: SimpleParticleType = ParticleTypes.EXPLOSION
      this.sendParticleClient(level, var14 as ParticleOptions, x, y + (double)1, z, 30, 5.0, 5.0, 5.0, 1.0)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 10, 0.5F, 2, 30.0F, 4.0F), x, y + (double)3, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 15, 0.4F, 1, 0.35F, 18.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(1.0F, 0.9F, 0.8F, 15, 0.4F, 1, 0.7F, 26.0F), x, y, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(level, CustomFlareOption(0.6F, 0.58F, 0.57F, 100, 0.89F, 1, 0.6F, 2.0F), x, y + (double)1, z, 20, 5.2, 1.5, 5.2, 0.05)
      this.sendParticleClient(level, CustomFlareOption(0.25F, 0.125F, 0.0F, 100, 0.89F, 2, 0.8F, 2.0F), x, y + (double)1, z, 12, 5.2, 1.5, 5.2, 0.05)
      this.sendParticleClient(
         level,
         CustomFlareOption(0.667F, 0.631F, 0.592F, 50, 0.86F, (int)((double)8 + (double)16 * Math.random()), 0.003F, 0.6F + 0.8F * (float)Math.random()),
         x,
         y,
         z,
         75,
         10.0,
         0.05,
         10.2,
         0.04
      )
      this.sendParticleClient(
         level,
         ExplosionDebrisOption(0.5F, 0.43F, 0.16F, 60, 0.91F, (int)((double)8 + (double)8 * Math.random()), 0.017F, 0.4F),
         x,
         y + 0.5,
         z,
         80,
         0.0,
         0.0,
         0.0,
         1.6
      )

      repeat(10) { i ->
         Mod.Companion
            .queueClientWork(
               i,
               { 
                  INSTANCE.sendParticleClient(
                     `$level`,
                     CustomFlareOption(
                        0.5F - (float)`$i` / (float)20,
                        0.25F - (float)`$i` / (float)40,
                        0.0F,
                        4 * `$i`,
                        0.87F,
                        2,
                        0.3F + 0.04F * (float)`$i`,
                        2.4F + 0.03F * (float)`$i` * (float)`$i`
                     ),
                     `$x`,
                     `$y` + (double)1 + 2.2 * (double)`$i` - 0.05 * (double)`$i` * (double)`$i`,
                     `$z`,
                     RangesKt.coerceAtMost(`$i`, 5),
                     (double)3 + 0.01 * (double)`$i` * (double)`$i`,
                     0.5,
                     (double)3 + 0.01 * (double)`$i` * (double)`$i`,
                     0.15
                  )
                  INSTANCE.sendParticleClient(
                     `$level`,
                     CustomFlareOption(
                        0.667F, 0.631F, 0.592F, 80, 0.93F, (int)((double)4 + (double)12 * Math.random()), 0.02F, 0.8F + 1.4F * (float)Math.random()
                     ),
                     `$x`,
                     `$y` - 0.5,
                     `$z`,
                     10 * `$i`,
                     (double)`$i` + (double)10,
                     0.05,
                     (double)`$i` + (double)10,
                     0.0
                  )
               }
            )
         }

      repeat(149) { var11 ->
         val v: Vec3 = Vec3(1.0, 0.0, 0.0).yRot((float)((double)var11 * Math.random()))
         this.sendDirectionalParticleClient(level, CustomCloudOption(16777215, 5, 6.0F, 0.0F, false, false), x, y + 0.2, z, v.x * 20.0, v.y * 20.0, v.z * 20.0)
      }
   }

   private fun spawnEpicExplosionParticlesInternal(level: Level, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      this.sendParticleClient(level, CustomFlareOption(1.0F, 1.0F, 1.0F, 50, 0.9F, 8, 80.0F, 60.0F), x, y + (double)3, z, 1, 0.0, 0.0, 0.0, 0.005)
      this.sendParticleClient(
         level,
         ExplosionDebrisOption(0.5F, 0.43F, 0.16F, 200, 0.96F, (int)((double)12 + (double)8 * Math.random()), 0.035F, 1.1F),
         x,
         y + 0.5,
         z,
         400,
         0.0,
         0.0,
         0.0,
         3.2
      )

      repeat(360) { i ->
         val v: Vec3 = Vec3(1.0, 0.0, 0.0).yRot((float)((double)i * Math.random()))
         this.sendDirectionalParticleClient(
            level, CustomCloudOption(1.0F, 1.0F, 1.0F, 45, 10.0F, 0.0F, false, false), x, y + (double)1, z, v.x * 24.0, v.y * 24.0, v.z * 24.0
         )
      }

      repeat(23) { var11 ->
         Mod.Companion
            .queueClientWork(
               var11,
               { 
                  if (`$i` < 6) {
                     INSTANCE.sendParticleClient(
                        `$level`, CustomFlareOption(1.0F, 1.0F, 1.0F, 20, 0.5F, 4, 0.4F, 45.0F), `$x`, `$y`, `$z`, 1, 2.0, 2.0, 2.0, 0.005
                     )
                     INSTANCE.sendParticleClient(
                        `$level`, CustomFlareOption(1.0F, 0.9F, 0.8F, 40, 0.87F, 12, 0.4F, 100.0F), `$x`, `$y` + (double)3, `$z`, 1, 2.0, 2.0, 2.0, 0.005
                     )
                  }

                  if (`$i` < 12) {
                     INSTANCE.sendParticleClient(
                        `$level`,
                        CustomFlareOption(0.6F - (float)`$i` / (float)24, 0.3F - (float)`$i` / (float)48, 0.0F, 200, 0.95F, 14, 0.075F, 1.5F),
                        `$x`,
                        `$y` + (double)(5 * `$i`),
                        `$z`,
                        12,
                        4.5 - 0.15 * (double)`$i`,
                        1.2,
                        4.5 - 0.15 * (double)`$i`,
                        0.005
                     )
                     INSTANCE.sendParticleClient(
                        `$level`,
                        CustomFlareOption(0.4F - (float)`$i` / (float)48, 0.2F - (float)`$i` / (float)96, 0.0F, 200, 0.95F, 14, 0.075F, 1.2F),
                        `$x`,
                        `$y` + 0.5,
                        `$z`,
                        12,
                        (double)6 + 1.2 * (double)`$i`,
                        0.7,
                        (double)6 + 1.2 * (double)`$i`,
                        0.005
                     )
                  }

                  if (8 <= `$i` && `$i` < 16) {
                     val k: Int = `$i` - 8
                     INSTANCE.sendParticleClient(
                        `$level`,
                        CustomFlareOption(0.25F, 0.125F, 0.0F, 200, 0.95F, 13, 0.025F, 4.5F),
                        `$x`,
                        `$y` + (double)50,
                        `$z`,
                        8 * (`$i` - 8),
                        (double)3 + 1.1 * (double)(`$i` - 8),
                        3.2 + 0.5 * (double)(`$i` - 8),
                        (double)3 + 1.1 * (double)(`$i` - 8),
                        0.005
                     )
                     INSTANCE.sendParticleClient(
                        `$level`,
                        CustomFlareOption(0.125F, 0.0625F, 0.0F, 200, 0.94F, 14, 0.007F, 4.5F),
                        `$x`,
                        `$y` + (double)54,
                        `$z`,
                        7 * k,
                        (double)3 + 1.2 * (double)k,
                        1.5 + 0.4 * (double)k,
                        (double)3 + 1.2 * (double)k,
                        0.005
                     )
                     INSTANCE.sendParticleClient(
                        `$level`,
                        CustomFlareOption(0.0625F, 0.03125F, 0.0F, 200, 0.93F, 15, 0.01F, 2.5F),
                        `$x`,
                        `$y` + (double)44,
                        `$z`,
                        6 * k,
                        (double)3 + 1.3 * (double)k,
                        1.3 + 0.3 * (double)k,
                        (double)3 + 1.3 * (double)k,
                        0.005
                     )
                  }

                  INSTANCE.sendParticleClient(
                     `$level`,
                     CustomFlareOption(
                        0.667F, 0.631F, 0.592F, 100, 0.95F, (int)((double)4 + (double)12 * Math.random()), 0.02F, 0.8F + 1.4F * (float)Math.random()
                     ),
                     `$x`,
                     `$y` - (double)1,
                     `$z`,
                     25 * `$i`,
                     (double)`$i` * (double)5,
                     0.05,
                     (double)`$i` * (double)5,
                     0.0
                  )
               }
            )
         }
   }

   @JvmStatic
   public fun spawnBulletHitWaterParticles(level: Level?, pos: Vec3) {
      val x: Double = pos.x
      val y: Double = pos.y
      val z: Double = pos.z
      if (level is ServerLevel) {
         repeat(59) { i ->
            val v: Vec3 = Vec3(1.0, 0.0, 0.0).yRot((float)((double)i * Math.random()))
            sendParticle(level as ServerLevel, CustomCloudOption(1.0F, 1.0F, 1.0F, 20, 0.3F, 0.0F, false, false), x, y, z, 0, v.x, v.y, v.z, 8.0, true)
         }

         Mod.Companion
            .queueServerWork(
               8,
               { 
                  repeat(44) { i ->
                     val v: Vec3 = Vec3(1.0, 0.0, 0.0).yRot((float)((double)i * Math.random()))
                     sendParticle(
                        `$level` as ServerLevel,
                        CustomCloudOption(1.0F, 1.0F, 1.0F, 17, 0.3F, 0.0F, false, false),
                        `$x`,
                        `$y`,
                        `$z`,
                        0,
                        v.x,
                        v.y,
                        v.z,
                        8.0,
                        true
                     )
                  }
               }
            )
            Mod.Companion
            .queueServerWork(
               14,
               { 
                  repeat(29) { i ->
                     val v: Vec3 = Vec3(1.0, 0.0, 0.0).yRot((float)((double)i * Math.random()))
                     sendParticle(
                        `$level` as ServerLevel,
                        CustomCloudOption(1.0F, 1.0F, 1.0F, 15, 0.3F, 0.0F, false, false),
                        `$x`,
                        `$y`,
                        `$z`,
                        0,
                        v.x,
                        v.y,
                        v.z,
                        4.0,
                        true
                     )
                  }
               }
            )
            var var10000: ServerLevel = level as ServerLevel
         var var10001: SimpleParticleType = ParticleTypes.CLOUD
         sendParticle(var10000, var10001 as ParticleOptions, x, y - 0.2, z, 3, 0.2, 0.0, 0.2, 0.002, false)
         var10000 = level as ServerLevel
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         sendParticle(var10000, var10001 as ParticleOptions, x, y - 0.5, z, 5, 0.4, 0.2, 0.4, 0.005, false)
      }
   }

   @JvmStatic
   public fun cannonHitParticles(serverLevel: ServerLevel, pos: Vec3) {
      var var10001: ParticleOptions = ParticleTypes.EXPLOSION
      sendParticle(serverLevel, var10001, pos.x, pos.y, pos.z, 2, 0.5, 0.5, 0.5, 1.0, true)
      var10001 = ParticleTypes.FLASH
      sendParticle(serverLevel, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 2, 0.2, 0.2, 0.2, 10.0, true)
      var10001 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
      sendParticle(serverLevel, var10001, pos.x, pos.y, pos.z, 15, 0.0, 0.0, 0.0, 1.5, true)
   }

   @JvmStatic
   public fun spawnMediumCannonMuzzleParticles(direct: Vec3, pos: Vec3, serverLevel: ServerLevel, entity: Entity?) {
      spawnDirectionalParticles(4, 0.1, serverLevel, CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.7F, 1, 0.2F), direct, pos, 0.3)
      spawnDirectionalParticles(3, 0.06, serverLevel, CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.72F, 1, 0.15F), direct, pos, 0.2)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 45, 0.88F, 2, 0.05F), direct, pos, 0.15)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.45F, 0.45F, 0.45F, 47, 0.9F, 2, 0.03F), direct, pos, 0.125)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.5F, 0.5F, 0.5F, 48, 0.92F, 2, 0.01F), direct, pos, 0.1)
   }

   @JvmStatic
   public fun spawnBigCannonMuzzleParticles(direct: Vec3, pos: Vec3, serverLevel: ServerLevel, entity: Entity?) {
      spawnDirectionalParticles(10, 0.1, serverLevel, CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.7F, 1, 2.2F), direct, pos, 1.0)
      spawnDirectionalParticles(8, 0.06, serverLevel, CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.72F, 1, 1.5F), direct, pos, 0.8)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 36, 0.84F, 2, 1.1F), direct, pos, 0.6)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 39, 0.87F, 2, 0.9F), direct, pos, 0.5)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 42, 0.87F, 2, 0.7F), direct, pos, 0.35)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 45, 0.88F, 2, 0.5F), direct, pos, 0.25)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.45F, 0.45F, 0.45F, 47, 0.9F, 2, 0.3F), direct, pos, 0.17)
      spawnDirectionalParticles(1, 0.0, serverLevel, CannonMuzzleFlareOption(0.5F, 0.5F, 0.5F, 48, 0.92F, 2, 0.1F), direct, pos, 0.1)
   }

   @JvmStatic
   public fun spawnDirectionalParticles(count: Int, radius: Double, level: ServerLevel, particle: ParticleOptions, direct: Vec3, pos: Vec3?, speed: Double) {
      if (pos != null) {
         val direction: Vec3 = direct.normalize()
         var var10000: ParticleTool = INSTANCE
         val u: Vec3 = var10000.getRandomPerpendicular(direction).normalize()
         val v: Vec3 = direction.cross(u).normalize()
         var10000 = INSTANCE
         var10000.spawnCircularParticles(level, pos, u, v, count, radius, particle, direct, speed)
      }
   }

   @JvmStatic
   public fun spawnDirectionalParticles(count: Int, radius: Double, level: Level, particle: ParticleOptions, direct: Vec3, pos: Vec3?, speed: Double) {
      if (pos != null) {
         val direction: Vec3 = direct.normalize()
         var var10000: ParticleTool = INSTANCE
         val u: Vec3 = var10000.getRandomPerpendicular(direction).normalize()
         val v: Vec3 = direction.cross(u).normalize()
         var10000 = INSTANCE
         var10000.spawnCircularParticles(level, pos, u, v, count, radius, particle, direct, speed)
      }
   }

   private fun getRandomPerpendicular(dir: Vec3): Vec3 {
      val candidate1: Vec3 = Vec3(dir.y, -dir.x, 0.0)
      return if (candidate1.lengthSqr() > 1.0E-4) candidate1 else Vec3(0.0, dir.z, -dir.y)
   }

   private fun spawnCircularParticles(
      level: ServerLevel,
      center: Vec3,
      u: Vec3,
      v: Vec3,
      count: Int,
      radius: Double,
      particle: ParticleOptions,
      direct: Vec3,
      speed: Double
   ) {
      repeat(count) { i ->
         val pos: Vec3 = center.add(
            radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.x + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.x),
            radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.y + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.y),
            radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.z + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.z)
         )
         this.spawnParticle(level, pos, particle, direct, center, speed)
      }
   }

   private fun spawnCircularParticles(
      level: Level,
      center: Vec3,
      u: Vec3,
      v: Vec3,
      count: Int,
      radius: Double,
      particle: ParticleOptions,
      direct: Vec3,
      speed: Double
   ) {
      repeat(count) { i ->
         val pos: Vec3 = center.add(
            radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.x + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.x),
            radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.y + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.y),
            radius * (Math.cos((Math.PI * 2) * (double)i / (double)count) * u.z + Math.sin((Math.PI * 2) * (double)i / (double)count) * v.z)
         )
         this.spawnParticle(level, pos, particle, direct, center, speed)
      }
   }

   private fun spawnParticle(level: ServerLevel, pos: Vec3, particle: ParticleOptions, direct: Vec3, originPos: Vec3, speed: Double) {
      val v0: Vec3 = originPos.vectorTo(pos).normalize().add(direct.scale(6.0))
      sendParticle(level, particle, pos.x, pos.y, pos.z, 0, v0.x, v0.y, v0.z, speed, true)
   }

   private fun spawnParticle(level: Level, pos: Vec3, particle: ParticleOptions, direct: Vec3, originPos: Vec3, speed: Double) {
      val v0: Vec3 = originPos.vectorTo(pos).normalize().add(direct.scale(6.0))
      sendParticle(level, particle, pos.x, pos.y, pos.z, v0.x, v0.y, v0.z, speed)
   }

   @JvmStatic
   public fun sendParticle(
      level: Level,
      particle: ParticleOptions,
      x: Double,
      y: Double,
      z: Double,
      xOffset: Double,
      yOffset: Double,
      zOffset: Double,
      speed: Double
   ) {
      val vec3: Vec3 = Vec3(xOffset, yOffset, zOffset).normalize().scale(speed * (0.75 + Math.random() * 0.5))
      level.addAlwaysVisibleParticle(particle, true, x, y, z, vec3.x, vec3.y, vec3.z)
   }

   @JvmStatic
   public fun spawnBarrelSmoke(count: Int, level: ServerLevel, v0: Vec3, pos: Vec3) {
      repeat(count) { var4 ->
         val var10001: Any = ModParticleTypes.RISING_SMOKE.get()
         sendParticle(level, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 0, v0.x, v0.y, v0.z, 0.22, true)
      }
   }

   @JvmStatic
   public fun particleTypeForRadius(radius: Float): com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType {
      return if (radius < 2.0)
         ParticleTool.ParticleType.MINI
         else
         (
            if (radius < 4.0)
               ParticleTool.ParticleType.SMALL
               else
               (
                  if (radius < 7.0)
                     ParticleTool.ParticleType.MEDIUM
                     else
                     (
                        if (radius < 10.0)
                           ParticleTool.ParticleType.LARGE
                           else
                           (
                              if (radius < 20.0)
                                 ParticleTool.ParticleType.HUGE
                                 else
                                 (if (radius < 30.0) ParticleTool.ParticleType.GIANT else ParticleTool.ParticleType.EPIC)
                           )
                     )
               )
         )
      }

   @Serializable
   public enum class ParticleType {
      @SerializedName("Mini")
      @SerialName("Mini")
      MINI,
      @SerializedName("Small")
      @SerialName("Small")
      SMALL,
      @SerializedName("Medium")
      @SerialName("Medium")
      MEDIUM,
      @SerializedName("Large")
      @SerialName("Large")
      LARGE,
      @SerializedName("Huge")
      @SerialName("Huge")
      HUGE,
      @SerializedName("Giant")
      @SerialName("Giant")
      GIANT,
      @SerializedName("Epic")
      @SerialName("Epic")
      EPIC;

      @JvmStatic
      private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ParticleType##Lambda_0_150());

      @JvmStatic
      fun getEntries(): EnumEntries<ParticleTool.ParticleType> {
         $ENTRIES
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType> {
            return this.get$cachedSerializer()
         }
      }
   }
}
