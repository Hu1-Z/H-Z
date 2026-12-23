package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.entity.PartEntity

public open class SuperStarProjectileEntity(type: EntityType<out SuperStarProjectileEntity>, world: Level) : FastThrowableProjectile(type, world) {
   private final var currentTarget: Entity?

   public final var tickO: Int
      internal set

   public final var tick: Int
      internal set

   init {
      this.noCulling = true
   }

   public override fun canPassThroughFluid(): Boolean {
      return true
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Item = Items.NETHER_STAR
      return var10000
   }

   public override fun onHitEntity(result: EntityHitResult) {
      val entity: Entity = result.getEntity()
      val var10001: Entity = this.getOwner()
      if (entity != (if (var10001 != null) var10001.getVehicle() else null)) {
         if (entity is PartEntity) {
            this.currentTarget = (entity as PartEntity).getParent()
         } else {
            this.currentTarget = entity
         }

         super.onHitEntity(result)
      }
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      if (result is ExtendedEntityRayTraceResult) {
         val var10001: Entity = (result as ExtendedEntityRayTraceResult).getEntity()
         this.hitAndSlash(var10001, (result as ExtendedEntityRayTraceResult).headshot)
      }
   }

   @JvmOverloads
   public open fun hitAndSlash(entity: Entity, headshot: Boolean = false) {
      val headShotModifier: Level = this.level()
      val var10000: ServerLevel = headShotModifier as? ServerLevel
      if ((headShotModifier as? ServerLevel) != null) {
         var var9: Vec3 = entity.position()
         if (entity is LivingEntity) {
            var9 = (entity as LivingEntity).getEyePosition()
         }

         val var10: PrismaticBoltEntity = PrismaticBoltEntity(var10000 as Level)
         var10.setPos(var9.x, var9.y, var9.z)
         var10000.addFreshEntity(var10)
         val var11: Float = if (headshot) this.getHeadShot() else 1.0F
         val var10001: RegistryAccess = var10000.registryAccess()
         DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeSuperStarHitDamage(var10001, this as Entity, this.getOwner()), this.getDamageValue() * var11)
         entity.invulnerableTime = 0
         Mod.Companion
            .queueServerWork(
               2,
               { 
                  val var10001: RegistryAccess = `$level`.registryAccess()
                  DamageHandlerKt.forceHurt(
                     `$entity`, ModDamageTypes.causeSuperStarSlashDamage(var10001, `this$0` as Entity, `this$0`.getOwner()), `this$0`.getExplosionDamageValue()
                  )
                  `$level`.playSound(null, `$entity`.getOnPos(), ModSounds.KNIFE_FLESH.get() as SoundEvent, SoundSource.PLAYERS, 2.0F, 1.0F)
                  `$entity`.invulnerableTime = 0
                  val player: Entity = `this$0`.getOwner()
                  if (player is ServerPlayer) {
                     `$level`.playSound(null, (player as ServerPlayer).blockPosition(), ModSounds.INDICATION.get() as SoundEvent, SoundSource.VOICE, 1.0F, 1.0F)
                     MinecraftUtil.sendPacket(player as Player, ClientIndicatorMessage(0, 5))
                  }
               }
            )
         }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      val resultPos: BlockPos = result.getBlockPos()
      val level: Level = this.level()
      val state: BlockState = level.getBlockState(resultPos)
      val event: SoundEvent = state.getBlock().getSoundType(state, level as LevelReader, resultPos, this as Entity).getBreakSound()
      val volume: Float = Math.min(4.0F, (float)this.getDeltaMovement().length() / 4.0F + 0.5F)
      val location: Vec3 = result.getLocation()
      level.playSound(null, location.x, location.y, location.z, event, SoundSource.AMBIENT, volume, 1.0F)
      if (level is ServerLevel) {
         val face: Direction = result.getDirection()
         val statex: BlockState = (level as ServerLevel).getBlockState(result.getBlockPos())
         val dir: Vec3 = Vec3(face.getStepX(), face.getStepY(), face.getStepZ())
         val var10001: ServerLevel = level as ServerLevel
         this.summonVectorParticle(var10001, statex, location, dir)
         this.discard()
         (level as ServerLevel)
            .playSound(null, BlockPos((int)location.x, (int)location.y, (int)location.z), ModSounds.LAND.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
         }
   }

   public open fun summonVectorParticle(serverLevel: ServerLevel, state: BlockState, pos: Vec3, dir: Vec3) {
      val soundType: Byte = 2

      repeat(soundType) { var6 ->
         val vec3: Vec3 = this.randomVec(dir, 80.0)
         val var10001: Any = ModParticleTypes.WHITE_STAR.get()
         ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 0, vec3.x, vec3.y, vec3.z, 0.2 + 0.1 * Math.random(), true)
      }

      val var10: SoundType = state.getSoundType(serverLevel as LevelReader, BlockPos.containing(pos.x, pos.y, pos.z), null)
      if (var10 === SoundType.METAL
         || var10 === SoundType.ANVIL
         || var10 === SoundType.CHAIN
         || var10 === SoundType.COPPER
         || var10 === SoundType.NETHERITE_BLOCK) {
         serverLevel.playSound(null, pos.x, pos.y, pos.z, ModSounds.HIT.get() as SoundEvent, SoundSource.BLOCKS, 2.0F, 1.0F)
      }
   }

   public open fun onHitWater(location: Vec3, result: BlockHitResult) {
      val face: Level = this.level()
      val var10000: ServerLevel = face as? ServerLevel
      if ((face as? ServerLevel) != null) {
         val serverLevel: ServerLevel = var10000
         val var20: Direction = result.getDirection()
         val state: BlockState = var10000.getBlockState(result.getBlockPos())
         val var21: Vec3 = Vec3(var20.getStepX(), var20.getStepY(), var20.getStepZ())
         val var10001: Vec3 = this.getDeltaMovement().normalize().scale(-0.1)
         val dir: Vec3 = VectorToolKt.plus(var21, var10001)
         if (state.getBlock() === Blocks.WATER && !this.isInWater()) {
            val particleData: CustomCloudOption = CustomCloudOption(1.0F, 1.0F, 1.0F, 80, 0.5F, 1.0F, false, false)
            val var15: Byte = 9

            repeat(var15) { var16 ->
               val vec3: Vec3 = this.randomVec(dir, 40.0)
               ParticleTool.sendParticle(
                  serverLevel,
                  particleData,
                  location.x + 0.12 * (double)var16 * dir.x,
                  location.y + 0.12 * (double)var16 * dir.y,
                  location.z + 0.12 * (double)var16 * dir.z,
                  0,
                  vec3.x,
                  vec3.y,
                  vec3.z,
                  15.0,
                  true
               )
            }

            ParticleTool.spawnBulletHitWaterParticles(serverLevel as Level, location)
            serverLevel.playSound(
               null, BlockPos((int)location.x, (int)location.y, (int)location.z), ModSounds.HIT_WATER.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F
            )
         }
      }
   }

   public fun randomVec(vec3: Vec3, spread: Double): Vec3 {
      val var10000: VectorTool = VectorTool.INSTANCE
      val var10001: RandomSource = this.random
      return var10000.randomSpreadVec(var10001, vec3, spread)
   }

   public override fun tick() {
      this.tickO = this.tick
      super.tick()
      val level: Int = this.tick++
      val var6: Level = this.level()
      if (!var6.isClientSide) {
         val vec3: Vec3 = this.position()
         val endVec: Vec3 = vec3.add(this.getDeltaMovement())
         val var10000: IAdvancedHitDetection.Companion = IAdvancedHitDetection.Companion
         val fluidResult: BlockHitResult = var10000.rayTraceBlocks(
            var6, ClipContext(vec3, endVec, Block.COLLIDER, Fluid.ANY, this as Entity), { var0: BlockState ->
               false
            }
         )
         val var10001: Vec3 = fluidResult.getLocation()
         this.onHitWater(var10001, fluidResult)
         val target: Entity = this.currentTarget
         if (this.currentTarget != null && this.getBoundingBox().intersects(target.getBoundingBox())) {
            hitAndSlash$default(this, target, false, 2, null)
         }
      } else if (this.tickCount > 1 && this.tickCount % 3 == 0) {
         val var8: Vec3 = this.getDeltaMovement()
         val var7: Vec3 = this.randomVec(var8, 30.0).normalize().scale(0.4 + 0.05 * Math.random())
         var6.addAlwaysVisibleParticle(ModParticleTypes.WHITE_STAR.get() as ParticleOptions, true, this.xo, this.yo, this.zo, var7.x, var7.y, var7.z)
      }
   }

   public fun getLerpTick(tickDelta: Float): Float {
      return Mth.lerp(tickDelta, (float)this.tickO, (float)this.tick)
   }

   public override fun isFastMoving(): Boolean {
      return false
   }

   public open fun isNoGravity(): Boolean {
      return true
   }

   @JvmOverloads
   fun hitAndSlash(entity: Entity) {
      hitAndSlash$default(this, entity, false, 2, null)
   }
}
