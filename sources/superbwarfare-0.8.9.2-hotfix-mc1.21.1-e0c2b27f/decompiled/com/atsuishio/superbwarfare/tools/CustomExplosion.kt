package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.compat.sable.SableCompatHandler
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.weapon.BeastItem
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage
import com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.ArrayList
import java.util.HashSet
import java.util.Optional
import java.util.function.Supplier
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.item.PrimedTnt
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.ExplosionDamageCalculator
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.Explosion.BlockInteraction
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.CollisionContext
import net.neoforged.neoforge.event.EventHooks
import org.joml.Vector3d
import org.joml.Vector3dc

public open class CustomExplosion @JvmOverloads  public constructor(level: Level,
   entity: Entity?,
   source: DamageSource?,
   damageCalculator: ExplosionDamageCalculator?,
   damage: Float,
   x: Double,
   y: Double,
   z: Double,
   radius: Float,
   blockInteraction: BlockInteraction,
   smallParticle: ParticleOptions = ParticleTypes.EXPLOSION as ParticleOptions,
   bigParticle: ParticleOptions = ParticleTypes.EXPLOSION_EMITTER as ParticleOptions,
   sound: Holder<SoundEvent> = SoundEvents.GENERIC_EXPLODE as Holder
) : Explosion(level, entity, source, null, x, y, z, radius, false, blockInteraction, smallParticle, bigParticle, sound) {
   private final val level: Level
   private final val entity: Entity?
   public final val damage: Float
   public final val x: Double
   public final val y: Double
   public final val z: Double
   public final val radius: Float
   public final val damageSource: DamageSource
   private final val damageCalculator: ExplosionDamageCalculator
   private final var fireTime: Int
   private final var beast: Boolean

   init {
      this.level = level
      this.entity = entity
      this.damage = damage
      this.x = x
      this.y = y
      this.z = z
      this.radius = radius
      var var10001: DamageSource = source
      if (source == null) {
         var10001 = this.level.damageSources().explosion(this)
      }

      this.damageSource = var10001
      var var17: ExplosionDamageCalculator = damageCalculator
      if (damageCalculator == null) {
         var17 = ExplosionDamageCalculator()
      }

      this.damageCalculator = var17
   }

   public constructor(pLevel: Level,
      pSource: Entity?,
      damage: Float,
      pToBlowX: Double,
      pToBlowY: Double,
      pToBlowZ: Double,
      pRadius: Float,
      pBlockInteraction: BlockInteraction
   ) : this(pLevel, pSource, null, null, damage, pToBlowX, pToBlowY, pToBlowZ, pRadius, pBlockInteraction, null, null, null, 7168, null)
   public constructor(pLevel: Level,
      pSource: Entity?,
      source: DamageSource?,
      damage: Float,
      pToBlowX: Double,
      pToBlowY: Double,
      pToBlowZ: Double,
      pRadius: Float,
      pBlockInteraction: BlockInteraction
   ) : this(pLevel, pSource, source, null, damage, pToBlowX, pToBlowY, pToBlowZ, pRadius, pBlockInteraction, null, null, null, 7168, null) {
      ShakeClientMessage.Companion
         .sendToNearbyPlayers(
            this.level,
            pToBlowX,
            pToBlowY,
            pToBlowZ,
            (double)((float)4 * RangesKt.coerceAtMost(this.radius, 50.0F)),
            (double)20 + 0.2 * (double)RangesKt.coerceAtMost(this.radius, 50.0F),
            (double)50 + 0.5 * (double)RangesKt.coerceAtMost(this.radius, 50.0F)
         )
      }

   public constructor(pLevel: Level,
      pSource: Entity?,
      source: DamageSource?,
      damage: Float,
      pToBlowX: Double,
      pToBlowY: Double,
      pToBlowZ: Double,
      pRadius: Float
   ) : this(pLevel, pSource, source, null, damage, pToBlowX, pToBlowY, pToBlowZ, pRadius, BlockInteraction.KEEP, null, null, null, 7168, null) {
      ShakeClientMessage.Companion
         .sendToNearbyPlayers(
            this.level,
            pToBlowX,
            pToBlowY,
            pToBlowZ,
            (double)RangesKt.coerceAtMost(this.radius, 50.0F),
            (double)5 + 0.2 * (double)RangesKt.coerceAtMost(this.radius, 50.0F),
            (double)2 + 0.02 * (double)RangesKt.coerceAtMost(this.radius, 50.0F)
         )
      }

   public fun setFireTime(fireTime: Int): CustomExplosion {
      this.fireTime = fireTime
      return this
   }

   public fun setBeast(flag: Boolean): CustomExplosion {
      this.beast = flag
      return this
   }

   public open fun explode() {
      this.level.gameEvent(this.entity, GameEvent.EXPLODE as Holder, Vec3(this.x, this.y, this.z))
      if (ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean && this.interactsWithBlocks()) {
         this.explodeBlocks()
      }

      this.damageEntities()
   }

   public open fun explodeBlocks() {
      val center: Vec3 = Vec3(this.x, this.y, this.z)
      val random: RandomSource = this.level.random
      val tierDecrease: Double = 2.0
      val minTierSize: Double = 2.0
      val tierBoundaries: java.util.List = CollectionsKt.mutableListOf(arrayOf(0.0))
      var var34: Double = 0.0

      // $VF: Unable to resugar Kotlin loop from Java for loop
      var currentSize: Double = 25.0
      while (true) {
         if (var34 < this.radius * 2.0) break
         var34 += currentSize
         tierBoundaries.add(var34)

         currentSize = RangesKt.coerceAtLeast(currentSize - tierDecrease, minTierSize)
      }

      val aabb: AABB = AABB(
         this.x - 0.6 * this.radius,
         this.y - 0.3 * this.radius,
         this.z - 0.6 * this.radius,
         this.x + 0.6 * this.radius,
         this.y + 0.3 * this.radius,
         this.z + 0.6 * this.radius
      )
      val minPos: BlockPos = BlockPos((int)Math.floor(aabb.minX), (int)Math.floor(aabb.minY), (int)Math.floor(aabb.minZ))
      val maxPos: BlockPos = BlockPos((int)Math.floor(aabb.maxX), (int)Math.floor(aabb.maxY), (int)Math.floor(aabb.maxZ))
      val maxFlattenedRadius: Double = (0.4 * this.radius + 0.5 * this.radius * 0.2) * 1.2F
      val numRays: Int = 32 + random.nextInt(17)
      val flattenedCoreRadius: Float = 0.4F * this.radius * 1.2F
      val beltHalfHeight: Int = RangesKt.coerceAtLeast((int)((double)this.radius * 0.34), 1)
      val beltYMin: Int = (int)(Math.floor(center.y) - beltHalfHeight)
      val beltYMax: Int = (int)(Math.floor(center.y) + beltHalfHeight)
      val numTiers: Int = tierBoundaries.size() - 1

      repeat(numTiers) { tier ->
         val task: Runnable = { 
            val candidates: HashSet = HashSet()
            BlockPos.betweenClosedStream(`$minPos`, `$maxPos`).forEach({ p0: Any ->
               `$tmp0`(p0)
            })

            repeat(`$numRays`) { qualified ->
               val angle: Double = (Math.PI * 2) * qualified / `$numRays` + (`$random`.nextDouble() - 0.5) * 0.25
               val effectiveRadius: Float = `$flattenedCoreRadius` * (1.0F + `$random`.nextFloat() * 1.1F)
               val dx: Double = Math.cos(angle)
               val dy: Double = Math.sin(angle)

               // $VF: Unable to resugar Kotlin loop from Java for loop
               run label95@{
                  var flattenedDistSqr: Float = RangesKt.coerceAtLeast(`$flattenedCoreRadius` * 0.35F, (float)`$minDist`)
                  while (true) {
                     if (flattenedDistSqr < effectiveRadius && flattenedDistSqr < `$maxDist`) break
                     val distanceSqr: Int = (int)Math.floor(`$center`.x + dx * (double)flattenedDistSqr)
                     val force: Int = (int)Math.floor(`$center`.z + dy * (double)flattenedDistSqr)
                     var flattenedRadius: Int = `$beltYMin`
                     if (`$beltYMin` <= `$beltYMax`) {
                        while (true) {
                           val blockpos: BlockPos = BlockPos(distanceSqr, flattenedRadius, force)
                           if (`this$0`.level.isInWorldBounds(blockpos) && !candidates.contains(blockpos)) {
                              val blockState: Float = (float)(blockpos.getCenter().x - `$center`.x)
                              val resistance: Float = (float)(blockpos.getCenter().y - `$center`.y)
                              val fdz: Float = (float)(blockpos.getCenter().z - `$center`.z)
                              if (!(blockState * blockState + fdz * fdz + resistance * resistance * 3.0F > effectiveRadius * effectiveRadius)) {
                                 candidates.add(blockpos.immutable())
                              }
                           }

                           if (flattenedRadius == `$beltYMax`) {
                              continue@label95
                           }

                           flattenedRadius++
                        }
                     }

                     flattenedDistSqr += 1.2F
                  }
               }
            }

            val var33: java.util.List = ArrayList()
            var var10000: BlockPos = candidates.iterator()
            val var34: java.util.Iterator = var10000

            while (var34.hasNext()) {
               var10000 = (BlockPos)var34.next()
               val blockposx: BlockPos = var10000
               var var35: Double = 0.4 * `this$0`.radius
               val dxx: Float = (float)(blockposx.getCenter().x - `$center`.x)
               val var36: Float = (float)(blockposx.getCenter().y - `$center`.y)
               val dz: Float = (float)(blockposx.getCenter().z - `$center`.z)
               val var37: Float = dxx * dxx + dz * dz + var36 * var36 * 3.0F
               val var38: Float = dxx * dxx + var36 * var36 + dz * dz
               var var39: Float = `this$0`.radius * (0.25F + `$random`.nextFloat() * 0.15F) * 0.02F * `this$0`.damage
               if (var38 > `this$0`.radius * `this$0`.radius * 0.15) {
                  var35 += (`$random`.nextDouble() - 0.5) * `this$0`.radius * 0.2
               }

               val var41: Double = var35 * 1.2F
               if (!(var37 > var35 * 1.2F * (var35 * 1.2F))) {
                  val var42: BlockState = `this$0`.level.getBlockState(blockposx)
                  var var43: Float = var42.getBlock().defaultDestroyTime()
                  if (var42.getSoundType() === SoundType.METAL
                     || var42.getSoundType() === SoundType.COPPER
                     || var42.getSoundType() === SoundType.NETHERITE_BLOCK) {
                     var43 *= 3.0F
                  }

                  var39 = var39 * (float)RangesKt.coerceIn((double)1.0F - (double)var37 / (var41 * var41), 0.0, 1.0)
                  if (var43 != -1.0F
                     && var39 > var43
                     && `this$0`.damageCalculator.shouldBlockExplode(`this$0`, `this$0`.level as BlockGetter, blockposx, var42, var39)) {
                     `this$0`.getToBlow().add(blockposx.immutable())
                     val var10001: BlockPos = blockposx.immutable()
                     var33.add(var10001)
                  }
               }
            }

            `this$0`.processBlockList(var33)
            `this$0`.getToBlow().clear()
         }
         if (tier <= 0) {
            task.run()
         } else {
            Mod.Companion.queueServerWork(tier, task)
         }
      }

      if (SableCompatHandler.hasMod()) {
         SableCompatHandler.processExplosionOnSubLevels(this.level, Vec3(this.x, this.y, this.z), this.radius, this.damage, this, this.damageCalculator)
      }
   }

   public open fun damageEntities() {
      val diameter: Float = this.radius * 2.0F
      val list: java.util.List = this.level
         .getEntities(
            this.entity,
            AABB(
               (double)Mth.floor(this.x - (double)(this.radius * 2.0F) - (double)1),
               (double)Mth.floor(this.y - (double)diameter - (double)1),
               (double)Mth.floor(this.z - (double)diameter - (double)1),
               (double)Mth.floor(this.x + (double)diameter + (double)1),
               (double)Mth.floor(this.y + (double)diameter + (double)1),
               (double)Mth.floor(this.z + (double)diameter + (double)1)
            )
         )
         EventHooks.onExplosionDetonate(this.level, this, list, (double)diameter)
      val position: Vec3 = Vec3(this.x, this.y, this.z)
      var hit: Boolean = false

      for (entity in list) {
         if (!entity.ignoreExplosion(this)) {
            val distanceRate: Double = Math.sqrt(entity.distanceToSqr(position)) / diameter
            if (distanceRate <= 1.0) {
               val xDistance: Double = entity.getX() - this.x
               val yDistance: Double = (if (entity is PrimedTnt) (entity as PrimedTnt).getY() else entity.getEyeY()) - this.y
               val zDistance: Double = entity.getZ() - this.z
               val distance: Double = Math.sqrt(xDistance * xDistance + yDistance * yDistance + zDistance * zDistance)
               if (distance != 0.0 && entity !is VehicleEntity) {
                  val var10000: Double = Explosion.getSeenPercent(position, entity)
                  val var10002: Any = ExplosionConfig.EXPLOSION_PENETRATION_RATIO.get()
                  val damagePercent: Double = (1 - distanceRate)
                     * RangesKt.coerceIn(var10000, 0.01 * (var10002 as java.lang.Number).doubleValue(), java.lang.Double.POSITIVE_INFINITY)
                     val damageFinal: Double = (damagePercent * damagePercent + damagePercent) / 2 * this.damage
                  val shockwaveDelay: Int = RangesKt.coerceAtMost((int)(distance / (double)340 * (double)20), 100)
                  if (entity is LivingEntity) {
                     hit = true
                  }

                  val var44: Pair
                  if (entity is LivingEntity) {
                     var applyShockwaveDamage: Double = damageFinal * 0.015
                     val blockpos: BlockPos = BlockPos.containing(position.x, position.y, position.z)
                     val optional: Optional = this.damageCalculator
                        .getBlockExplosionResistance(
                           this, this.level as BlockGetter, blockpos, this.level.getBlockState(blockpos), this.level.getFluidState(blockpos)
                        )
                        if (optional.isPresent()) {
                        applyShockwaveDamage -= ((optional.get() as java.lang.Number).floatValue() + 0.3F) * 0.3F
                     }

                     var44 = TuplesKt.to(applyShockwaveDamage, position.vectorTo((entity as LivingEntity).getBoundingBox().getCenter()).normalize())
                  } else {
                     var44 = null
                  }

                  val var43: Runnable = { 
                     if (!`$entity`.isRemoved()) {
                        DamageHandlerKt.forceHurt(`$entity`, `$capturedDamageSource`, (float)`$capturedDamageFinal`)
                        if (`this$0`.beast && !(`$entity` == `this$0`.damageSource.getEntity())) {
                           val var10000: BeastItem.Companion = BeastItem.Companion
                           val var10001: Entity = `this$0`.damageSource.getEntity()
                           var10000.beastKill(var10001, `$entity`)
                        }

                        if (`$knockbackForce` != null && `$entity` is LivingEntity) {
                           var force: Double = (`$knockbackForce`.component1() as java.lang.Number).doubleValue()
                           val vec31: Vec3 = `$knockbackForce`.component2() as Vec3
                           force = RangesKt.coerceAtLeast(force, 0.0)
                           if (force > 0.0) {
                              if (`$entity` is Player && !(`$entity` as Player).isCreative() && !(`$entity` as Player).isSpectator()) {
                                 (`$entity` as Player).setDeltaMovement((`$entity` as Player).getDeltaMovement().add(vec31.scale(force)))
                              } else {
                                 (`$entity` as LivingEntity).setDeltaMovement((`$entity` as LivingEntity).getDeltaMovement().add(vec31.scale(force)))
                              }
                           }
                        }

                        `$entity`.invulnerableTime = 1
                        if (`$capturedFireTime` > 0) {
                           `$entity`.setRemainingFireTicks(`$capturedFireTime`)
                        }
                     }
                  }
                  if (shockwaveDelay <= 0) {
                     var43.run()
                  } else {
                     Mod.Companion.queueServerWork(shockwaveDelay, var43)
                  }
               }
            }
         }
      }

      if (hit) {
         val var42: Entity = this.damageSource.getEntity()
         if (var42 is ServerPlayer) {
            val var45: ServerPlayer = var42 as ServerPlayer
            val var10001: Any = ModSounds.INDICATION.get()
            SoundTool.playLocalSound$default(var45, var10001 as SoundEvent, 0.0F, 0.0F, 12, null)
            MinecraftUtil.sendPacket(var42 as Player, ClientIndicatorMessage(0, 5))
         }
      }
   }

   public open fun finalizeExplosion(pSpawnParticles: Boolean) {
      if (this.level.isClientSide) {
         this.level
            .playLocalSound(
               this.x,
               this.y,
               this.z,
               SoundEvents.GENERIC_EXPLODE.value() as SoundEvent,
               SoundSource.BLOCKS,
               4.0F,
               (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F,
               false
            )
         }

      val flag: Boolean = this.interactsWithBlocks()
      if (pSpawnParticles) {
         if (!(this.radius < 2.0F) && flag) {
            this.level.addParticle(ParticleTypes.EXPLOSION_EMITTER as ParticleOptions, this.x, this.y, this.z, 1.0, 0.0, 0.0)
         } else {
            this.level.addParticle(ParticleTypes.EXPLOSION as ParticleOptions, this.x, this.y, this.z, 1.0, 0.0, 0.0)
         }
      }

      if (flag) {
         val blowList: java.util.List = this.getToBlow().stream().filter({ p0: Any ->
            `$tmp0`(p0)
         }).toList()
         this.processBlockList(blowList)
         if (SableCompatHandler.hasMod()) {
            SableCompatHandler.processExplosionOnSubLevels(this.level, Vec3(this.x, this.y, this.z), this.radius, this.damage, this, this.damageCalculator)
         }
      }
   }

   private fun processBlockList(blocks: Collection<BlockPos>) {
      val dropList: ArrayList = ArrayList()
      this.level.getProfiler().push("explosion_blocks")

      for (pair in blocks) {
         if (!this.level.getBlockState(pair).isAir()) {
            this.level.getBlockState(pair).onExplosionHit(this.level, pair.immutable(), this, { stack: ItemStack, pos: BlockPos ->
               val var10001: java.util.List = `$dropList`
               `this$0`.addOrAppendStack(var10001, stack, pos)
            })
         }
      }

      var var10000: Pair = dropList.iterator()
      val var7: java.util.Iterator = var10000

      while (var7.hasNext()) {
         var10000 = (Pair)var7.next()
         Block.popResource(this.level, var10000.getSecond() as BlockPos, var10000.getFirst() as ItemStack)
      }

      this.level.getProfiler().pop()
   }

   private fun addOrAppendStack(drops: MutableList<Pair<ItemStack, BlockPos>>, stack: ItemStack, pos: BlockPos) {
      var i: Int = 0

      for (var5 in drops.size()..i) {
         val pair: Pair = drops.get(i) as Pair
         val itemstack: ItemStack = pair.getFirst() as ItemStack
         if (ItemEntity.areMergable(itemstack, stack)) {
            drops.set(i, Pair(ItemEntity.merge(itemstack, stack, 16), pair.getSecond()))
            if (stack.isEmpty()) {
               return
            }
         }
      }

      drops.add(Pair(stack, pos))
   }

   @JvmOverloads
   open fun CustomExplosion(
      level: Level,
      entity: Entity?,
      source: DamageSource?,
      damageCalculator: ExplosionDamageCalculator?,
      damage: Float,
      x: Double,
      y: Double,
      z: Double,
      radius: Float,
      blockInteraction: BlockInteraction,
      smallParticle: ParticleOptions,
      bigParticle: ParticleOptions
   ) {
      this(level, entity, source, damageCalculator, damage, x, y, z, radius, blockInteraction, smallParticle, bigParticle, null, 4096, null)
   }

   @JvmOverloads
   open fun CustomExplosion(
      level: Level,
      entity: Entity?,
      source: DamageSource?,
      damageCalculator: ExplosionDamageCalculator?,
      damage: Float,
      x: Double,
      y: Double,
      z: Double,
      radius: Float,
      blockInteraction: BlockInteraction,
      smallParticle: ParticleOptions
   ) {
      this(level, entity, source, damageCalculator, damage, x, y, z, radius, blockInteraction, smallParticle, null, null, 6144, null)
   }

   @JvmOverloads
   open fun CustomExplosion(
      level: Level,
      entity: Entity?,
      source: DamageSource?,
      damageCalculator: ExplosionDamageCalculator?,
      damage: Float,
      x: Double,
      y: Double,
      z: Double,
      radius: Float,
      blockInteraction: BlockInteraction
   ) {
      this(level, entity, source, damageCalculator, damage, x, y, z, radius, blockInteraction, null, null, null, 7168, null)
   }

   public class Builder(directSource: Entity) {
      private final var directSource: Entity
      private final val level: Level
      private final var sourceEntity: Entity?
      private final var attackerEntity: Entity?
      private final var damage: Float
      private final var radius: Float
      private final var particleType: ParticleType?
      private final var destroyBlock: Boolean
      private final var fireTime: Int
      private final var damageSource: DamageSource?
      private final var particlePosition: Vec3?
      private final var beast: Boolean

      public final var position: Vec3
         internal set

      init {
         this.directSource = directSource
         val var10001: Level = this.directSource.level()
         this.level = var10001
         this.destroyBlock = true
         this.sourceEntity = this.directSource
         this.attackerEntity = this.directSource
         val var2: Vec3 = this.directSource.getBoundingBox().getCenter()
         this.position = var2
      }

      public fun directSource(directSource: Entity): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.directSource = directSource
         return this
      }

      public fun source(source: Entity?): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.sourceEntity = source
         return this
      }

      public fun attacker(attacker: Entity?): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.attackerEntity = attacker
         return this
      }

      public fun damage(damage: Float): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.damage = damage
         return this
      }

      public fun radius(radius: Float): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.radius = radius
         return this
      }

      public fun withParticleType(particleType: ParticleType?): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.particleType = particleType
         return this
      }

      public fun destroyBlock(destroyBlock: Boolean): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.destroyBlock = destroyBlock
         return this
      }

      public fun keepBlock(): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.destroyBlock = false
         return this
      }

      public fun fireTime(fireTime: Int): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.fireTime = fireTime
         return this
      }

      public fun damageSource(damageSource: DamageSource?): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.damageSource = damageSource
         return this
      }

      public fun position(position: Vec3): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.position = position
         return this
      }

      public fun particlePosition(particlePosition: Vec3?): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.particlePosition = particlePosition
         return this
      }

      public fun beast(flag: Boolean): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
         this.beast = flag
         return this
      }

      public fun explode() {
         if (!this.level.isClientSide) {
            val var10000: DamageSource
            if (this.damageSource != null) {
               var10000 = this.damageSource
            } else {
               val var5: RegistryAccess = this.level.registryAccess()
               var10000 = ModDamageTypes.causeCustomExplosionDamage(var5, this.sourceEntity, this.attackerEntity)
            }

            val interaction: Supplier = { 
               if (ExplosionConfig.EXPLOSION_DESTROY.get() && `this$0`.destroyBlock) BlockInteraction.DESTROY else BlockInteraction.KEEP
            }
            val var10002: Level = this.level
            val var10003: Entity = this.directSource
            val var10005: Float = this.damage
            val var10006: Double = this.position.x
            val var10007: Double = this.position.y
            val var10008: Double = this.position.z
            val var10009: Float = this.radius
            val var10010: Any = interaction.get()
            val customExplosion: CustomExplosion = CustomExplosion(
                  var10002, var10003, var10000, var10005, var10006, var10007, var10008, var10009, var10010 as BlockInteraction
               )
               .setFireTime(this.fireTime)
               .setBeast(this.beast)
               customExplosion.explode()
            EventHooks.onExplosionStart(this.directSource.level(), customExplosion)
            customExplosion.finalizeExplosion(false)
            var var6: ParticleTool.ParticleType = this.particleType
            if (this.particleType == null) {
               var6 = ParticleTool.particleTypeForRadius(this.radius)
            }

            val var10001: Level = this.directSource.level()
            val var7: Vec3
            if (this.particlePosition != null) {
               var7 = this.particlePosition
            } else {
               var7 = this.position
            }

            ParticleTool.spawnExplosionParticles(var6, var10001, var7)
         }
      }
   }

   public companion object {
      public fun getSeenPercentOptimized(level: Level, center: Vec3, entity: Entity): Float {
         return if (entity is OBBEntity && !(entity as OBBEntity).enableAABB())
            this.getSeenPercentForOBB(level, center, entity as OBBEntity)
            else
            Explosion.getSeenPercent(center, entity)
         }

      public fun getSeenPercentForOBB(level: Level, center: Vec3, obbEntity: OBBEntity): Float {
         var hits: Int = 0
         var total: Int = 0
         val tmp: Vector3d = Vector3d()

         for (obb in obbEntity.getOBBs()) {
            val axes: Array<Vector3d> = obb.getAxes()
            val e: Vector3d = obb.extents
            val c: Vector3d = obb.center

            repeat(2) { axisI ->
               val var13: java.util.Iterator = CollectionsKt.listOf(arrayOf(0.0, 1.0, -1.0)).iterator()

               while (var13.hasNext()) {
                  val var18: Double = (var13.next() as java.lang.Number).doubleValue()
                  if (var18 != 0.0 || axisI <= 0) {
                     val offset: Vector3d = axes[axisI].mul(var18 * e.get(axisI), tmp)
                     val var10000: OBB.Companion = OBB.Companion
                     val var10001: Vector3d = Vector3d(c as Vector3dc).add(offset as Vector3dc)
                     if (level.clip(
                           ClipContext(
                              center,
                              var10000.vector3dToVec3(var10001),
                              net.minecraft.world.level.ClipContext.Block.COLLIDER,
                              Fluid.NONE,
                              CollisionContext.empty()
                           )
                        )
                        .getType() === Type.MISS) {
                        hits++
                     }

                     total++
                  }
               }
            }
         }

         return if (total > 0) (float)hits / total else 0.0F
      }

      public fun addBlockDrops(pDropPositionArray: ObjectArrayList<Pair<ItemStack, BlockPos>>, pStack: ItemStack, pPos: BlockPos) {
         val i: Int = pDropPositionArray.size()

         repeat(i) { j ->
            val pair: Pair = pDropPositionArray.get(j) as Pair
            val itemstack: ItemStack = pair.getFirst() as ItemStack
            if (ItemEntity.areMergable(itemstack, pStack)) {
               pDropPositionArray.set(j, TuplesKt.to(ItemEntity.merge(itemstack, pStack, 16), pair.getSecond()))
               if (pStack.isEmpty()) {
                  return
               }
            }
         }

         pDropPositionArray.add(TuplesKt.to(pStack, pPos))
      }
   }
}
