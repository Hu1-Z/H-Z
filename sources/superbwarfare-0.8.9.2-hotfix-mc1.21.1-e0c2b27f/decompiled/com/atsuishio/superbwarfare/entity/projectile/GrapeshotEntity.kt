package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.WaterSplashUtil
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

public open class GrapeshotEntity : FastThrowableProjectile {
   public constructor(type: EntityType<out GrapeshotEntity>, level: Level) : super(type, level) {
      this.noCulling = true
   }

   public constructor(entity: Entity?, level: Level, damage: Float)  {
      val var10001: Any = ModEntities.GRAPESHOT.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity, level)
      this.noCulling = true
      this.setDamageValue(damage)
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.LARGE_SHELL_GS.get()
      return var10000 as Item
   }

   public override fun canPassThroughFluid(): Boolean {
      return true
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
      entity.invulnerableTime = 0
      val headShotModifier: Float = if (isHeadshot) this.getHeadShot() else 1.0F
      if (damage > 0.0F) {
         val var10001: RegistryAccess = this.level().registryAccess()
         DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeGrapeShotHitDamage(var10001, this as Entity, this.getOwner()), damage * headShotModifier)
         entity.invulnerableTime = 0
      }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      val state: Level = this.level()
      val var10000: ServerLevel = state as? ServerLevel
      if ((state as? ServerLevel) != null) {
         val resultPos: BlockPos = result.getBlockPos()
         val var16: BlockState = var10000.getBlockState(resultPos)
         val event: SoundEvent = var16.getBlock().getSoundType(var16, var10000 as LevelReader, resultPos, this as Entity).getBreakSound()
         val volume: Float = Math.min(4.0F, (float)this.getDeltaMovement().length() / 4.0F + 0.5F)
         val location: Vec3 = result.getLocation()
         var10000.playSound(null, location.x, location.y, location.z, event, SoundSource.AMBIENT, volume, 1.0F)
         val face: Direction = result.getDirection()
         val dir: Vec3 = Vec3(face.getStepX(), face.getStepY(), face.getStepZ())
         this.summonVectorParticle(var10000, var16, location, dir)
         var10000.playSound(
            null, BlockPos((int)location.x, (int)location.y, (int)location.z), ModSounds.LAND.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F
         )
         super.afterHitBlock(result)
      }
   }

   public fun summonVectorParticle(serverLevel: ServerLevel, state: BlockState, pos: Vec3, dir: Vec3) {
      val particleData: BlockParticleOption = BlockParticleOption(ParticleTypes.BLOCK, state)

      repeat(6) { soundType ->
         val vec3: Vec3 = this.randomVec(dir, 40.0)
         ParticleTool.sendParticle(
            serverLevel,
            particleData as ParticleOptions,
            pos.x + 0.05 * (double)soundType * dir.x,
            pos.y + 0.05 * (double)soundType * dir.y,
            pos.z + 0.05 * (double)soundType * dir.z,
            0,
            vec3.x,
            vec3.y,
            vec3.z,
            10.0,
            true
         )
      }

      val var12: Byte = 2

      repeat(var12) { var14 ->
         val var10: Vec3 = this.randomVec(dir, 20.0)
         val var10001: SimpleParticleType = ParticleTypes.SMOKE
         ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 0, var10.x, var10.y, var10.z, 0.05, true)
      }

      val var13: SoundType = state.getSoundType()
      if (var13 === SoundType.METAL
         || var13 === SoundType.ANVIL
         || var13 === SoundType.CHAIN
         || var13 === SoundType.COPPER
         || var13 === SoundType.NETHERITE_BLOCK) {
         serverLevel.playSound(null, pos.x, pos.y, pos.z, ModSounds.HIT.get() as SoundEvent, SoundSource.BLOCKS, 2.0F, 1.0F)
         val var15: Byte = 2

         repeat(var15) {
            val vec3x: Vec3 = this.randomVec(dir, 80.0)
            val var17: Any = ModParticleTypes.FIRE_STAR.get()
            ParticleTool.sendParticle(serverLevel, var17 as ParticleOptions, pos.x, pos.y, pos.z, 0, vec3x.x, vec3x.y, vec3x.z, 0.2 + 0.1 * Math.random(), true)
         }
      }
   }

   public override fun tick() {
      super.tick()
      if (!this.level().isClientSide()) {
         val startVec: Vec3 = this.position()
         val endVec: Vec3 = startVec.add(this.getDeltaMovement())
         val var10000: IAdvancedHitDetection.Companion = IAdvancedHitDetection.Companion
         val var10001: Level = this.level()
         val fluidResult: BlockHitResult = var10000.rayTraceBlocks(
            var10001, ClipContext(startVec, endVec, Block.COLLIDER, Fluid.ANY, this as Entity), { it: BlockState ->
               false
            }
         )
         val var4: Vec3 = fluidResult.getLocation()
         this.onHitWater(var4, fluidResult)
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(0.96, 0.96, 0.96))
   }

   protected fun onHitWater(location: Vec3, result: BlockHitResult) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         WaterSplashUtil.handleFluidImpact(level as ServerLevel, this as Projectile, location, result, this.getDamageValue(), true)
      }
   }

   public fun randomVec(vec3: Vec3, spread: Double): Vec3 {
      val var10000: VectorTool = VectorTool.INSTANCE
      val var10001: RandomSource = this.random
      return var10000.randomSpreadVec(var10001, vec3, spread)
   }

   public override fun isFastMoving(): Boolean {
      return false
   }
}
