package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter
import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.HitboxHelper
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.atsuishio.superbwarfare.world.phys.EntityResult
import java.util.ArrayDeque
import java.util.ArrayList
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Predicate
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.Position
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.core.Direction.Axis
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import org.jetbrains.annotations.NotNull
import org.joml.Vector3d

public interface IAdvancedHitDetection {
   @JvmStatic
   IAdvancedHitDetection.Companion Companion = IAdvancedHitDetection.Companion.$$INSTANCE;

   public open fun findEntitiesOnPath(startVec: Vec3, endVec: Vec3): MutableList<EntityResult> {
   }

   public open fun getHitResult(entity: Entity, startVec: Vec3, endVec: Vec3): EntityResult? {
   }

   public abstract fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
   }

   public open fun performAddEffect(entity: Entity, damage: Float, isHeadshot: Boolean) {
   }

   public open fun performOnHit(entity: Entity, damage: Float, headshot: Boolean, knockback: Double) {
   }

   public open fun recordHitScore(direction: Direction, hitVec: Vec3) {
   }

   public companion object {
      @JvmField
      @NotNull
      public final val PROJECTILE_TARGETS: Predicate<Entity?>

      public fun clipObb(projectile: Entity, entity: Entity, startVec: Vec3, endVec: Vec3): Vec3? {
         if (entity is OBBEntity && !(entity as OBBEntity).enableAABB()) {
            var closestDistSqr: Double = java.lang.Double.MAX_VALUE
            var closestHitPos: Vec3 = null
            var closestHitPart: OBB.Part = null
            var collisionHitPos: Vec3 = null
            var collisionDistSqr: Double = java.lang.Double.MAX_VALUE

            for (obb in (entity as OBBEntity).getOBBs()) {
               val var10000: Vector3d = obb.clip(OBB.Companion.vec3ToVector3d(startVec), OBB.Companion.vec3ToVector3d(endVec)).orElse(null)
               if (var10000 != null) {
                  val hitPos: Vec3 = OBB.Companion.vector3dToVec3(var10000)
                  val distSqr: Double = startVec.distanceToSqr(hitPos)
                  if (obb.part === OBB.Part.COLLISION) {
                     if (distSqr < collisionDistSqr) {
                        collisionDistSqr = distSqr
                        collisionHitPos = hitPos
                     }
                  } else if (distSqr < closestDistSqr) {
                     closestDistSqr = distSqr
                     closestHitPos = hitPos
                     closestHitPart = obb.part
                  }
               }
            }

            if (closestHitPos != null) {
               val var18: OBBHitter = OBBHitter.Companion.getInstance(projectile)
               var18.sbw$setCurrentHitPart(closestHitPart)
               return closestHitPos
            } else {
               return collisionHitPos
            }
         } else {
            return null
         }
      }

      public fun getRings(direction: Direction, hitVec: Vec3): Int {
         val x: Double = Math.abs(Mth.frac(hitVec.x) - 0.5)
         val y: Double = Math.abs(Mth.frac(hitVec.y) - 0.5)
         val z: Double = Math.abs(Mth.frac(hitVec.z) - 0.5)
         val axis: Axis = direction.getAxis()
         return Math.max(
            1,
            (int)Math.ceil(
               10.0
                  * RangesKt.coerceIn(
                     (0.5 - (if (axis === Axis.Y) Math.max(x, z) else (if (axis === Axis.Z) Math.max(x, y) else Math.max(y, z)))) / 0.5, 0.0, 1.0
                  )
            )
         )
      }

      public fun rayTraceBlocks(world: Level, context: ClipContext, ignorePredicate: Predicate<BlockState>): BlockHitResult {
         return this.rayTraceVanillaBlocks(world, context, ignorePredicate)
      }

      public fun rayTraceBlocksWithFluid(world: Level, context: ClipContext, ignorePredicate: Predicate<BlockState>): Pair<BlockHitResult, BlockHitResult> {
         val blockStateGetter: IAdvancedHitDetection.Companion.CachedBlockStateGetter = IAdvancedHitDetection.Companion.CachedBlockStateGetter(world)
         val blockHit: ObjectRef = ObjectRef()
         val fluidAnyHit: ObjectRef = ObjectRef()
         val vanillaResult: Pair = this.performRayTrace(
            context,
            lambda_0@{ rayTraceContext: ClipContext, blockPos: BlockPos ->
               val clipResult: IAdvancedHitDetection.Companion.BlockClipResult = $$INSTANCE.clipAt(
                  `$world`, `$blockStateGetter`, rayTraceContext, blockPos, `$ignorePredicate`
               )
               if (`$blockHit`.element == null && clipResult.blockHit != null) {
                  `$blockHit`.element = clipResult.blockHit
               }

               if (`$fluidAnyHit`.element == null) {
                  val var10001: IAdvancedHitDetection.Companion = $$INSTANCE
                  val var10002: Vec3 = rayTraceContext.getFrom()
                  `$fluidAnyHit`.element = var10001.chooseClosest(var10002, clipResult.blockHit, clipResult.fluidHit)
               }

               if (`$blockHit`.element != null && `$fluidAnyHit`.element != null) {
                  val var8: Any = `$blockHit`.element
                  val var10003: Any = `$fluidAnyHit`.element
                  return@lambda_0 Pair(var8, var10003)
               } else {
                  return@lambda_0 null
               }
            },
            { rayTraceContext: ClipContext ->
               val var10000: Pair = Pair
               var var10002: BlockHitResult = `$blockHit`.element as BlockHitResult
               if (`$blockHit`.element as BlockHitResult == null) {
                  var10002 = $$INSTANCE.missResult(rayTraceContext)
               }

               var var10003: BlockHitResult = `$fluidAnyHit`.element as BlockHitResult
               if (`$fluidAnyHit`.element as BlockHitResult == null) {
                  var10003 = $$INSTANCE.missResult(rayTraceContext)
               }

               var10000./* $VF: Unable to resugar constructor */<init>(var10002, var10003)
               var10000
            }
         )
         return Pair(
            this.applyShipHit(context, vanillaResult.getFirst() as BlockHitResult, null),
            this.applyShipHit(context, vanillaResult.getSecond() as BlockHitResult, null)
         )
      }

      private fun rayTraceVanillaBlocks(world: Level, context: ClipContext, ignorePredicate: Predicate<BlockState>): BlockHitResult {
         return this.performRayTrace(
            context,
            { rayTraceContext: ClipContext, blockPos: BlockPos ->
               val clipResult: IAdvancedHitDetection.Companion.BlockClipResult = $$INSTANCE.clipAt(
                  `$world`, `$blockStateGetter`, rayTraceContext, blockPos, `$ignorePredicate`
               )
               val var10000: IAdvancedHitDetection.Companion = $$INSTANCE
               val var10001: Vec3 = rayTraceContext.getFrom()
               var10000.chooseClosest(var10001, clipResult.blockHit, clipResult.fluidHit)
            },
            { rayTraceContext: ClipContext ->
               $$INSTANCE.missResult(rayTraceContext)
            }
         )
      }

      private fun clipAt(
         world: Level,
         blockStateGetter: com.atsuishio.superbwarfare.entity.projectile.IAdvancedHitDetection.Companion.CachedBlockStateGetter,
         rayTraceContext: ClipContext,
         blockPos: BlockPos,
         ignorePredicate: Predicate<BlockState>
      ): com.atsuishio.superbwarfare.entity.projectile.IAdvancedHitDetection.Companion.BlockClipResult {
         val blockState: BlockState = blockStateGetter.get(blockPos)
         if (ignorePredicate.test(blockState)) {
            return IAdvancedHitDetection.Companion.BlockClipResult(null, null)
         } else {
            val startVec: Vec3 = rayTraceContext.getFrom()
            val endVec: Vec3 = rayTraceContext.getTo()
            val blockResult: BlockHitResult = world.clipWithInteractionOverride(
               startVec, endVec, blockPos, rayTraceContext.getBlockShape(blockState, world as BlockGetter, blockPos), blockState
            )
            val fluidState: FluidState = blockState.getFluidState()
            return IAdvancedHitDetection.Companion.BlockClipResult(
               blockResult,
               if (fluidState.isEmpty()) null else rayTraceContext.getFluidShape(fluidState, world as BlockGetter, blockPos).clip(startVec, endVec, blockPos)
            )
         }
      }

      private fun chooseClosest(from: Vec3, blockResult: BlockHitResult?, fluidResult: BlockHitResult?): BlockHitResult? {
         if (blockResult == null) {
            return fluidResult
         } else if (fluidResult == null) {
            return blockResult
         } else {
            return if (from.distanceToSqr(blockResult.getLocation()) <= from.distanceToSqr(fluidResult.getLocation())) blockResult else fluidResult
         }
      }

      private fun missResult(rayTraceContext: ClipContext): BlockHitResult {
         val vec3: Vec3 = rayTraceContext.getFrom().subtract(rayTraceContext.getTo())
         val var10000: BlockHitResult = BlockHitResult.miss(
            rayTraceContext.getTo(), Direction.getNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(rayTraceContext.getTo() as Position)
         )
         return var10000
      }

      private fun applyShipHit(context: ClipContext, vanillaHit: BlockHitResult, shipHit: Pair<Vec3, BlockPos>?): BlockHitResult {
         if (shipHit == null) {
            return vanillaHit
         } else {
            val shipHitPos: Vec3 = shipHit.component1() as Vec3
            if (context.getFrom().distanceToSqr(shipHitPos)
               < (if (vanillaHit.getType() != Type.MISS) context.getFrom().distanceToSqr(vanillaHit.getLocation()) else java.lang.Double.MAX_VALUE)) {
               val dir: Vec3 = context.getFrom().subtract(shipHitPos)
               return BlockHitResult(shipHitPos, Direction.getNearest(dir.x, dir.y, dir.z), BlockPos.containing(context.getFrom() as Position), false)
            } else {
               return vanillaHit
            }
         }
      }

      public fun <T> performRayTrace(context: ClipContext, hitFunction: BiFunction<ClipContext, BlockPos, T?>, function: Function<ClipContext, T>): T {
         val startVec: Vec3 = context.getFrom()
         val endVec: Vec3 = context.getTo()
         if (!(startVec == endVec)) {
            val startX: Double = Mth.lerp(-1.0E-7, endVec.x, startVec.x)
            val startY: Double = Mth.lerp(-1.0E-7, endVec.y, startVec.y)
            val startZ: Double = Mth.lerp(-1.0E-7, endVec.z, startVec.z)
            val endX: Double = Mth.lerp(-1.0E-7, startVec.x, endVec.x)
            val endY: Double = Mth.lerp(-1.0E-7, startVec.y, endVec.y)
            val endZ: Double = Mth.lerp(-1.0E-7, startVec.z, endVec.z)
            var blockX: Int = Mth.floor(endX)
            var blockY: Int = Mth.floor(endY)
            var blockZ: Int = Mth.floor(endZ)
            val mutablePos: MutableBlockPos = MutableBlockPos(blockX, blockY, blockZ)
            val t: Any = hitFunction.apply(context, mutablePos)
            if (t != null) {
               return (T)t
            }

            val deltaX: Double = startX - endX
            val deltaY: Double = startY - endY
            val deltaZ: Double = startZ - endZ
            val signX: Int = Mth.sign(deltaX)
            val signY: Int = Mth.sign(deltaY)
            val signZ: Int = Mth.sign(deltaZ)
            val d9: Double = if (signX == 0) java.lang.Double.MAX_VALUE else signX / deltaX
            val d10: Double = if (signY == 0) java.lang.Double.MAX_VALUE else signY / deltaY
            val d11: Double = if (signZ == 0) java.lang.Double.MAX_VALUE else signZ / deltaZ
            var d12: Double = d9 * (if (signX > 0) 1 - Mth.frac(endX) else Mth.frac(endX))
            var d13: Double = d10 * (if (signY > 0) 1 - Mth.frac(endY) else Mth.frac(endY))
            var d14: Double = d11 * (if (signZ > 0) 1 - Mth.frac(endZ) else Mth.frac(endZ))

            while (d12 <= 1.0 || d13 <= 1.0 || d14 <= 1.0) {
               if (d12 < d13) {
                  if (d12 < d14) {
                     blockX += signX
                     d12 += d9
                  } else {
                     blockZ += signZ
                     d14 += d11
                  }
               } else if (d13 < d14) {
                  blockY += signY
                  d13 += d10
               } else {
                  blockZ += signZ
                  d14 += d11
               }

               val t1: Any = hitFunction.apply(context, mutablePos.set(blockX, blockY, blockZ))
               if (t1 != null) {
                  return (T)t1
               }
            }
         }

         return (T)function.apply(context)
      }

      private class BlockClipResult(blockHit: BlockHitResult?, fluidHit: BlockHitResult?) {
         public final val blockHit: BlockHitResult?
         public final val fluidHit: BlockHitResult?

         init {
            this.blockHit = blockHit
            this.fluidHit = fluidHit
         }
      }

      private class CachedBlockStateGetter(world: Level) {
         private final val world: Level
         private final var chunkX: Int
         private final var chunkZ: Int
         private final var chunk: LevelChunk?

         init {
            this.world = world
            this.chunkX = Integer.MIN_VALUE
            this.chunkZ = Integer.MIN_VALUE
         }

         public fun get(blockPos: BlockPos): BlockState {
            if (this.world.isOutsideBuildHeight(blockPos)) {
               val var5: BlockState = Blocks.VOID_AIR.defaultBlockState()
               return var5
            } else {
               val x: Int = blockPos.getX() shr 4
               val z: Int = blockPos.getZ() shr 4
               if (x != this.chunkX || z != this.chunkZ || this.chunk == null) {
                  this.chunkX = x
                  this.chunkZ = z
                  this.chunk = this.world.getChunk(x, z)
               }

               val var10000: LevelChunk = this.chunk
               val var4: BlockState = var10000.getBlockState(blockPos)
               return var4
            }
         }
      }
   }

   // $VF: Class flags could not be determined
   @SourceDebugExtension(["SMAP\nIAdvancedHitDetection.kt\nKotlin\n*S Kotlin\n*F\n+ 1 IAdvancedHitDetection.kt\ncom/atsuishio/superbwarfare/entity/projectile/IAdvancedHitDetection$DefaultImpls\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,589:1\n1869#2,2:590\n*S KotlinDebug\n*F\n+ 1 IAdvancedHitDetection.kt\ncom/atsuishio/superbwarfare/entity/projectile/IAdvancedHitDetection$DefaultImpls\n*L\n204#1:590,2\n*E\n"])
   internal class DefaultImpls {
      @JvmStatic
      fun findEntitiesOnPath(`$this`: IAdvancedHitDetection, startVec: Vec3, endVec: Vec3): MutableList<EntityResult> {
         if (`$this` !is Projectile) {
            ArrayList() as java.util.List
         } else {
            val hitEntities: java.util.List = ArrayList()

            for (entity in (`$this` as Entity)
               .level()
               .getEntities(
                  `$this` as Entity,
                  (`$this` as Entity).getBoundingBox().expandTowards((`$this` as Entity).getDeltaMovement()).inflate(1.0),
                  IAdvancedHitDetection.PROJECTILE_TARGETS
               )) {
               if (!(entity == (`$this` as Projectile).getOwner())) {
                  if ((`$this` as Projectile).getOwner() != null) {
                     var var10001: Entity = (`$this` as Projectile).getOwner()
                     if (entity == var10001.getVehicle()) {
                        continue
                     }

                     val var10000: Entity = entity.getRootVehicle()
                     var10001 = (`$this` as Projectile).getOwner()
                     if (var10000 === var10001.getRootVehicle()) {
                        continue
                     }
                  }

                  if ((entity !is TargetEntity || ((entity as TargetEntity).getEntityData().get(TargetEntity.DOWN_TIME) as java.lang.Number).intValue() <= 0)
                     && (
                        entity !is DPSGeneratorEntity
                           || ((entity as DPSGeneratorEntity).getEntityData().get(DPSGeneratorEntity.DOWN_TIME) as java.lang.Number).intValue() <= 0
                     )) {
                     val var8: EntityResult = `$this`.getHitResult(entity, startVec, endVec)
                     if (var8 != null) {
                        hitEntities.add(var8)
                     }
                  }
               }
            }

            hitEntities
         }
      }

      @JvmStatic
      fun getHitResult(`$this`: IAdvancedHitDetection, entity: Entity, startVec: Vec3, endVec: Vec3): EntityResult? {
         if (`$this` !is Projectile) {
            null
         } else {
            val expandHeight: Double = if (entity is Player && !(entity as Player).isCrouching()) 0.0625 else 0.0
            var hitPos: Vec3 = null
            if (entity is OBBEntity && !(entity as OBBEntity).enableAABB()) {
               var var23: Double = java.lang.Double.MAX_VALUE
               var var26: Vec3 = null
               var var29: OBB.Part = null
               var bodyHeight: Vec3 = null
               var collisionDistSqr: Double = java.lang.Double.MAX_VALUE

               for (level in (entity as OBBEntity).getOBBs()) {
                  val var10000: Vector3d = level.clip(VectorToolKt.toVector3d(startVec), VectorToolKt.toVector3d(endVec)).orElse(null)
                  if (var10000 != null) {
                     val vec: Vec3 = VectorToolKt.toVec3(var10000)
                     val distSqr: Double = startVec.distanceToSqr(vec)
                     if (level.part === OBB.Part.COLLISION) {
                        if (distSqr < collisionDistSqr) {
                           collisionDistSqr = distSqr
                           bodyHeight = vec
                        }
                     } else if (distSqr < var23) {
                        var23 = distSqr
                        var26 = vec
                        var29 = level.part
                     }
                  }
               }

               if (var26 != null) {
                  hitPos = var26
                  val var32: OBBHitter = OBBHitter.Companion.getInstance(`$this` as Entity)
                  var32.sbw$setCurrentHitPart(var29)
                  val var33: Level = (`$this` as Entity).level()
                  if (var33 is ServerLevel) {
                     (var33 as ServerLevel)
                        .playSound(null, BlockPos.containing(var26 as Position), ModSounds.HIT.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
                     }
               } else if (bodyHeight != null) {
                  hitPos = bodyHeight
               }
            } else {
               var hitBoxPos: AABB = entity.getBoundingBox()
               var headshot: Vec3 = Vec3(entity.getX() - entity.xOld, entity.getY() - entity.yOld, entity.getZ() - entity.zOld)
               val legShot: Entity = (`$this` as Projectile).getOwner()
               if (entity is ServerPlayer && legShot is ServerPlayer) {
                  val eyeHeight: Int = Mth.floor((double)latency / 1000.0 * 20.0 + 0.5)
                  hitBoxPos = HitboxHelper.getBoundingBox(entity as Player, eyeHeight)
                  headshot = HitboxHelper.getVelocity(entity as Player, eyeHeight)
               }

               hitBoxPos = hitBoxPos.expandTowards(0.0, expandHeight, 0.0).expandTowards(headshot.x, headshot.y, headshot.z)
               if (entity is ServerPlayer) {
                  if ((entity as ServerPlayer).getVehicle() != null) {
                     hitBoxPos = hitBoxPos.move(headshot.multiply(3.0 / (double)2, 3.0 / (double)2, 3.0 / (double)2))
                  }

                  hitBoxPos = hitBoxPos.move(headshot.multiply(3.0, 3.0, 3.0))
               }

               if (entity.getVehicle() != null) {
                  hitBoxPos = hitBoxPos.move(headshot.multiply(-2.5, -2.5, -2.5))
               }

               hitPos = hitBoxPos.move(headshot.multiply(-5.0, -5.0, -5.0)).clip(startVec, endVec).orElse(null) as Vec3
            }

            if (hitPos == null) {
               null
            } else {
               val var24: Vec3 = hitPos.subtract(entity.position())
               var var25: Boolean = false
               var var27: Boolean = false
               val var30: Float = entity.getEyeHeight()
               val var31: Float = entity.getBbHeight()
               if (var30 - 0.25 < var24.y && var24.y < var30 + 0.3 && entity is LivingEntity) {
                  var25 = true
               }

               if (var24.y < 0.33 * var31 && entity is LivingEntity) {
                  var27 = true
               }

               EntityResult(entity, hitPos, var25, var27)
            }
         }
      }

      @JvmStatic
      fun performAddEffect(`$this`: IAdvancedHitDetection, entity: Entity, damage: Float, isHeadshot: Boolean) {
         if (`$this` is IBulletProperties) {
            if (!entity.level().isClientSide) {
               if (!(`$this` as IBulletProperties).getEffects().isEmpty() && entity is LivingEntity) {
                  for (`element$iv` in (`$this` as IBulletProperties).getEffects()) {
                     (entity as LivingEntity).addEffect(`element$iv` as MobEffectInstance)
                  }
               }
            }
         }
      }

      @JvmStatic
      fun performOnHit(`$this`: IAdvancedHitDetection, entity: Entity, damage: Float, headshot: Boolean, knockback: Double) {
         if (`$this` is IBulletProperties) {
            if (`$this` is Projectile) {
               if (entity is LivingEntity) {
                  if ((`$this` as IBulletProperties).isForceKnockback()) {
                     entity.addDeltaMovement((`$this` as Entity).getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(knockback))
                     `$this`.performDamage(entity, damage, headshot)
                  } else {
                     val var7: ICustomKnockback = ICustomKnockback.Companion.getInstance(entity as LivingEntity)
                     var7.superbWarfare$setKnockbackStrength(knockback)
                     `$this`.performDamage(entity, damage, headshot)
                     var7.superbWarfare$resetKnockbackStrength()
                  }

                  `$this`.performAddEffect(entity, damage, headshot)
               } else {
                  `$this`.performDamage(entity, damage, headshot)
               }
            }
         }
      }

      @JvmStatic
      fun recordHitScore(`$this`: IAdvancedHitDetection, direction: Direction, hitVec: Vec3) {
         if (`$this` is Projectile) {
            val distance: Entity = (`$this` as Projectile).getOwner()
            val var10000: Player = distance as? Player
            if ((distance as? Player) != null) {
               val score: Int = IAdvancedHitDetection.Companion.getRings(direction, hitVec)
               val var11: Double = var10000.position().distanceTo(hitVec)
               var10000.displayClientMessage(
                  Component.literal(java.lang.String.valueOf(score))
                     .append(Component.translatable("tips.superbwarfare.shoot.rings") as Component)
                     .append(Component.literal(" ${FormatTool.format1D(var11, "m")}") as Component) as Component,
                  false
               )
               if (var10000 is ServerPlayer) {
                  MinecraftUtil.sendPacketTo(
                     var10000,
                     ClientboundSoundPacket(
                        if (score == 10) Holder.direct(ModSounds.HEADSHOT.get()) else Holder.direct(ModSounds.INDICATION.get()),
                        SoundSource.PLAYERS,
                        (var10000 as ServerPlayer).getX(),
                        (var10000 as ServerPlayer).getY(),
                        (var10000 as ServerPlayer).getZ(),
                        1.0F,
                        1.0F,
                        var10000.level().random.nextLong()
                     ) as Packet<*>
                  )
                  MinecraftUtil.sendPacketTo(var10000, ClientIndicatorMessage(if (score == 10) 1 else 0, 5))
               }

               val var12: ItemStack = var10000.getOffhandItem()
               if (var12.is(ModItems.TRANSCRIPT.get() as Item)) {
                  val size: Int = 10
                  var scores: java.util.List = var12.get(ModDataComponents.TRANSCRIPT_SCORE as Supplier) as java.util.List
                  if (scores == null) {
                     scores = ArrayList()
                  }

                  val queue: ArrayDeque = ArrayDeque(scores)
                  queue.offer(com.mojang.datafixers.util.Pair(score, var11))

                  while (queue.size() > size) {
                     queue.poll()
                  }

                  var12.set(ModDataComponents.TRANSCRIPT_SCORE as Supplier, CollectionsKt.toList(queue))
               }
            }
         }
      }
   }
}
