package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.SeekTool.Builder##Lambda_18_383
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.google.common.collect.ImmutableList
import java.util.ArrayList
import java.util.function.BiPredicate
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.BooleanRef
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.TraceableEntity
import net.minecraft.world.entity.decoration.HangingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.level.entity.LevelEntityGetter
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.neoforge.common.util.TriPredicate
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nSeekTool.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SeekTool.kt\ncom/atsuishio/superbwarfare/tools/SeekTool\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,542:1\n1761#2,3:543\n*S KotlinDebug\n*F\n+ 1 SeekTool.kt\ncom/atsuishio/superbwarfare/tools/SeekTool\n*L\n176#1:543,3\n*E\n"])
public object SeekTool {
   @JvmField
   @NotNull
   public final val IS_ALIVE: Predicate<Entity?> = { it: Entity ->
      it != null && it.isAlive()
   }

   @JvmField
   @NotNull
   public final val NOT_SPECTATOR: Predicate<Entity?> = { e: Entity ->
      e == null || e !is Player || !(e as Player).isSpectator()
   }

   @JvmField
   @NotNull
   public final val IN_BLACKLIST: Predicate<Entity?> = lambda_2@{ it: Entity ->
      if (it != null) {
         val var10000: EntityType = it.getType()
         if (var10000 != null) {
            return@lambda_2 var10000.is(ModTags.EntityTypes.SEEK_BLACKLIST)
         }
      }

      return@lambda_2 false
   }

   @JvmField
   @NotNull
   public final val BASIC_TYPE_FILTER: Predicate<Entity?> = { e: Entity ->
      e != null && e !is HangingEntity && e !is Display && (e !is Projectile || (e as Projectile).getType().is(ModTags.EntityTypes.DESTROYABLE_PROJECTILE))
   }

   @JvmField
   @NotNull
   public final val BASIC_FILTER: Predicate<Entity?> = IS_ALIVE and NOT_SPECTATOR and BASIC_TYPE_FILTER and SeekToolKt.not(IN_BLACKLIST)

   @JvmField
   @NotNull
   public final val IS_INVULNERABLE: Predicate<Entity?> = { e: Entity ->
      e != null && (e.isInvulnerable() || e is Player && ((e as Player).isCreative() || (e as Player).isSpectator()))
   }

   @JvmField
   @NotNull
   public final val NOT_PLAYER: Predicate<Entity?> = { it: Entity ->
      it == null || it !is Player
   }

   @JvmField
   @NotNull
   public final val ON_GROUND: Predicate<Entity?> = { it: Entity ->
      it != null && ON_GROUND_HEIGHT.test(it, 0.0)
   }

   @JvmField
   @NotNull
   public final val NOT_IN_SMOKE: Predicate<Entity?> = { e: Entity ->
      e != null && e.level().getEntities(EntityTypeTest.forClass(Entity.class), e.getBoundingBox().inflate(8.0), { p0: Any ->
         `$tmp0`(p0)
      }).isEmpty()
   }

   @JvmField
   @NotNull
   public final val NOT_IN_SMOKE_WITH_RANGE: BiPredicate<Entity?, Double> = { e: Entity, range: java.lang.Double ->
      e != null && e.level().getEntities(EntityTypeTest.forClass(Entity.class), e.getBoundingBox().inflate(range), { p0: Any ->
         `$tmp0`(p0)
      }).isEmpty()
   }

   @JvmField
   @NotNull
   public final val ON_GROUND_HEIGHT: BiPredicate<Entity?, Double> = lambda_15@{ entity: Entity, height: java.lang.Double ->
      if (entity == null) {
         return@lambda_15 false
      } else {
         val level: Level = entity.level()
         val y: Double = entity.getY()
         val minY: Int = level.getMinBuildHeight()
         val maxY: Int = level.getMaxBuildHeight()
         if (!(y < minY) && !(y > maxY)) {
            val onGround: BooleanRef = BooleanRef()
            BlockPos.betweenClosedStream(entity.getBoundingBox().expandTowards(0.0, -height, 0.0)).forEach({ p0: Any ->
               `$tmp0`(p0)
            })
            return@lambda_15 entity.onGround() || entity.isInWater() || onGround.element
         } else {
            return@lambda_15 false
         }
      }
   }

   @JvmField
   @NotNull
   public final val IN_HEIGHT_RANGE: TriPredicate<Entity?, Double, Double> = lambda_16@{ entity: Entity, min: java.lang.Double, max: java.lang.Double ->
      if (entity == null) {
         return@lambda_16 true
      } else {
         val level: Level = entity.level()
         val pos: BlockPos = entity.getOnPos()
         val y: Int = pos.getY()
         val minY: Int = level.getMinBuildHeight()
         val maxY: Int = level.getMaxBuildHeight()
         if (minY > y || y > maxY) {
            return@lambda_16 true
         } else if (level.isClientSide && level.getEntity(entity.getId()) == null) {
            val var15: ClientSyncedEntityHandler.ClientSyncedEntity = ClientSyncedEntityHandler.getSyncedEntry(level, entity.getId())
            if (var15 != null && var15.heightAboveGround >= 0.0) {
               val var9: Double = min
               val var11: Double = max
               val var13: Double = var15.heightAboveGround
               return@lambda_16 var9 <= var13 && var13 <= var11
            } else {
               return@lambda_16 true
            }
         } else {
            var height: Int = 0

            do {
               height++
               if (minY > height || height > maxY) {
                  return@lambda_16 false
               }
            } while (level.getBlockState(pos.offset(0, -height, 0)).isAir())

            return@lambda_16 height >= min && height <= max
         }
      }
   }

   @JvmField
   @NotNull
   public final val IN_SAME_TEAM: BiPredicate<Entity?, Entity?> =
      { self: Entity, target: Entity ->
         self != null
            && target != null
            && (self === target || target.getTeam() != null && !TDMSavedData.Companion.enabledTDM(target) && target.getTeam() == self.getTeam())
         }

   @JvmField
   @NotNull
   public final val IS_FRIENDLY_DRONE: BiPredicate<Entity?, Entity?> =
      lambda_18@{ self: Entity, target: Entity ->
         if (self is Player && target != null) {
            val stack: ItemStack = (self as Player).getMainHandItem()
            var myDrone: DroneEntity = null
            val tag: CompoundTag = NBTTool.getTag(stack)
            if (stack.is(ModItems.MONITOR.get() as Item) && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               val var10000: Level = (self as Player).level()
               val var10001: java.lang.String = tag.getString("LinkedDrone")
               myDrone = EntityFindUtil.findDrone(var10000, var10001)
            }

            return@lambda_18 target is DroneEntity
               && target != myDrone
               && (target as DroneEntity).getController() != null
               && IN_SAME_TEAM.test(target, (target as DroneEntity).getController())
            } else {
            return@lambda_18 false
         }
      }

   @JvmField
   @NotNull
   public final val IS_FRIENDLY: BiPredicate<Entity?, Entity?> = lambda_20@{ self: Entity, target: Entity ->
      if (target == null) {
         return@lambda_20 false
      } else if (IN_SAME_TEAM.test(self, target)) {
         return@lambda_20 true
      } else if (target is OwnableEntity && (target as OwnableEntity).getOwner() != null && IN_SAME_TEAM.test(self, (target as OwnableEntity).getOwner())) {
         return@lambda_20 true
      } else if (IS_FRIENDLY_DRONE.test(self, target)) {
         return@lambda_20 true
      } else {
         val var10000: ImmutableList = target.passengers
         val lastDriver: java.lang.Iterable = var10000 as java.lang.Iterable
         var var9: Boolean
         if (var10000 as java.lang.Iterable is java.util.Collection && ((var10000 as java.lang.Iterable) as java.util.Collection).isEmpty()) {
            var9 = false
         } else {
            val var4: java.util.Iterator = lastDriver.iterator()

            while (true) {
               if (!var4.hasNext()) {
                  var9 = false
                  break
               }

               if (IN_SAME_TEAM.test(self, var4.next() as Entity)) {
                  var9 = true
                  break
               }
            }
         }

         if (var9) {
            return@lambda_20 true
         } else {
            if (target is VehicleEntity) {
               val var10: Level = (target as VehicleEntity).level()
               val var8: Entity = EntityFindUtil.findEntity(var10, (target as VehicleEntity).lastDriverUUID)
               if (var8 != null && IN_SAME_TEAM.test(self, var8)) {
                  return@lambda_20 true
               }
            }

            return@lambda_20 false
         }
      }
   }

   @JvmField
   @NotNull
   public final val IS_OWNER: BiPredicate<Entity?, Entity?> =
      { self: Entity, target: Entity ->
         if (target is TraceableEntity)
            (target as TraceableEntity).getOwner() === self
            else
            target is OwnableEntity && (target as OwnableEntity).getOwner() === self
         }

   @JvmField
   @NotNull
   public final val IS_NOT_OWNER: BiPredicate<Entity?, Entity?> =
      { self: Entity, target: Entity ->
         if (target is TraceableEntity)
            (target as TraceableEntity).getOwner() != self
            else
            target !is OwnableEntity || (target as OwnableEntity).getOwner() != self
         }

   @JvmStatic
   public fun calculateAngle(entityA: Entity, entityB: Entity): Double {
      val start: Vec3 = Vec3(entityA.getX() - entityB.getX(), entityA.getY() - entityB.getY(), entityA.getZ() - entityB.getZ())
      val var10001: Vec3 = entityB.getLookAngle()
      return VectorTool.calculateAngle(start, var10001)
   }

   @JvmStatic
   public fun calculateAngle(pos: Vec3?, vec3: Vec3?, entityA: Entity): Double {
      if (pos != null && vec3 != null) {
         val var10000: Vec3 = pos.vectorTo(entityA.position())
         return VectorTool.calculateAngle(var10000, vec3)
      } else {
         return java.lang.Double.MAX_VALUE
      }
   }

   @JvmStatic
   public fun getEntitiesWithinRange(pos: BlockPos?, level: Level, range: Double): List<Entity> {
      if (pos == null) {
         return CollectionsKt.emptyList()
      } else {
         val var10000: LevelEntityGetter = EntityFindUtil.getEntities(level)
         if (var10000 == null) {
            return CollectionsKt.emptyList()
         } else {
            val var5: java.lang.Iterable = var10000.getAll()
            return SequencesKt.toList(
               SequencesKt.filter(
                  CollectionsKt.asSequence(var5),
                  { e: Entity ->
                     e.distanceToSqr((double)`$pos`.getX(), (double)`$pos`.getY(), (double)`$pos`.getZ()) <= `$range` * `$range`
                        && BASIC_FILTER.test(e)
                        && NOT_IN_SMOKE.test(e)
                        && !e.getType().is(ModTags.EntityTypes.DECOY)
                     }
               )
            )
         }
      }
   }

   public fun seekQuery(entity: Entity, excludeSelf: Boolean = true, block: (com.atsuishio.superbwarfare.tools.SeekTool.Builder) -> Unit): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
      val var4: SeekTool.Builder = SeekTool.Builder(entity, excludeSelf)
      block(var4)
      return var4
   }

   @JvmStatic
   public fun seekEntity(entity: Entity, range: Double, angle: Double): Entity? {
      return SeekTool.Builder(entity, false, 2, null).withinRange(range).withinAngle(angle).baseFilter().smokeFilter().noVehicle().noClip().buildWithClosest()
   }

   @JvmStatic
   public fun seekLivingEntity(entity: Entity, range: Double, angle: Double): Entity? {
      return SeekTool.Builder(entity, false, 2, null)
         .withinRange(range)
         .withinAngle(angle)
         .baseFilter()
         .smokeFilter()
         .noVehicle()
         .notFriendly()
         .isNotOwner()
         .noClip()
         .buildWithClosest()
      }

   @JvmStatic
   public fun seekLivingEntities(entity: Entity, seekRange: Double, seekAngle: Double): List<Entity> {
      return SeekTool.Builder(entity, false, 2, null)
         .withinRange(seekRange)
         .withinAngle(seekAngle)
         .baseFilter()
         .smokeFilter()
         .noVehicle()
         .notFriendly()
         .noClip()
         .build()
      }

   @JvmStatic
   public fun seekLivingEntitiesThroughWall(entity: Entity, range: Double, angle: Double): List<Entity> {
      return SeekTool.Builder(entity, false, 2, null).withinRange(range).withinAngle(angle).baseFilter().noVehicle().notFriendly().build()
   }

   @JvmStatic
   public fun seekEntityThroughWall(entity: Entity, range: Double, angle: Double): Entity? {
      return SeekTool.Builder(entity, false, 2, null).withinRange(range).withinAngle(angle).baseFilter().noVehicle().notFriendly().buildWithClosest()
   }

   @SourceDebugExtension(["SMAP\nSeekTool.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SeekTool.kt\ncom/atsuishio/superbwarfare/tools/SeekTool$Builder\n+ 2 _Sequences.kt\nkotlin/sequences/SequencesKt___SequencesKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,542:1\n1923#2,14:543\n1923#2,14:557\n1923#2,14:571\n1740#3,3:585\n*S KotlinDebug\n*F\n+ 1 SeekTool.kt\ncom/atsuishio/superbwarfare/tools/SeekTool$Builder\n*L\n266#1:543,14\n270#1:557,14\n276#1:571,14\n256#1:585,3\n*E\n"])
   public class Builder @JvmOverloads  public constructor(entity: Entity, excludeSelf: Boolean = true) {
      private final val entity: Entity
      private final val filters: MutableList<Predicate<Entity>>
      private final var canGuidedByRadarFlag: Boolean

      init {
         this.entity = entity
         this.filters = ArrayList<>()
         if (excludeSelf) {
            this.filters.add({ it: Entity ->
               it != `this$0`.entity
            })
         }
      }

      private fun entitySource(): Sequence<Entity> {
         var var5: Sequence
         run label31@{
            val var10000: Level = this.entity.level()
            val var3: LevelEntityGetter = EntityFindUtil.getEntities(var10000)
            if (var3 != null) {
               val var4: java.lang.Iterable = var3.getAll()
               if (var4 != null) {
                  var5 = CollectionsKt.asSequence(var4)
                  if (var5 != null) {
                     return@label31
                  }
               }
            }

            var5 = SequencesKt.sequenceOf(arrayOfNulls(0))
         }

         if (this.entity.level().isClientSide && this.canGuidedByRadarFlag) {
            val var6: Level = this.entity.level()
            val synced: java.util.List = ClientSyncedEntityHandler.getSyncedHostileEntities(var6)
            return if (synced.isEmpty()) var5 else SequencesKt.plus(var5, CollectionsKt.asSequence(synced))
         } else {
            return var5
         }
      }

      private fun evaluate(): Sequence<Entity> {
         return SequencesKt.filter(this.entitySource(), { e: Entity ->
            val `$this$all$iv`: java.lang.Iterable = `this$0`.filters
            var var10000: Boolean
            if (`this$0`.filters is java.util.Collection && `this$0`.filters.isEmpty()) {
               var10000 = true
            } else {
               val var4: java.util.Iterator = `$this$all$iv`.iterator()

               while (true) {
                  if (!var4.hasNext()) {
                     var10000 = true
                     break
                  }

                  if (!(var4.next() as Predicate).test(e)) {
                     var10000 = false
                     break
                  }
               }
            }

            var10000
         })
      }

      public fun build(): List<Entity> {
         return SequencesKt.toList(this.evaluate())
      }

      public fun buildSeekWeapon(canGuidedByRadar: Boolean): List<Entity> {
         this.canGuidedByRadarFlag = canGuidedByRadar
         return SequencesKt.toList(this.evaluate())
      }

      public fun buildWithClosest(): Entity? {
         val `iterator$iv`: java.util.Iterator = this.evaluate().iterator()
         val var10000: Any
         if (!`iterator$iv`.hasNext()) {
            var10000 = null
         } else {
            var `minElem$iv`: Any = `iterator$iv`.next()
            if (!`iterator$iv`.hasNext()) {
               var10000 = `minElem$iv`
            } else {
               var var11: Double = SeekTool.calculateAngle(`minElem$iv` as Entity, this.entity)

               do {
                  val var12: Any = `iterator$iv`.next()
                  val var13: Double = SeekTool.calculateAngle(var12 as Entity, this.entity)
                  if (java.lang.Double.compare(var11, var13) > 0) {
                     `minElem$iv` = var12
                     var11 = var13
                  }
               } while (`iterator$iv`.hasNext())

               var10000 = `minElem$iv`
            }
         }

         return var10000 as Entity
      }

      public fun buildWithClosestSeekWeapon(canGuidedByRadar: Boolean): Entity? {
         this.canGuidedByRadarFlag = canGuidedByRadar
         val `iterator$iv`: java.util.Iterator = this.evaluate().iterator()
         val var10000: Any
         if (!`iterator$iv`.hasNext()) {
            var10000 = null
         } else {
            var `minElem$iv`: Any = `iterator$iv`.next()
            if (!`iterator$iv`.hasNext()) {
               var10000 = `minElem$iv`
            } else {
               var var12: Double = SeekTool.calculateAngle(`minElem$iv` as Entity, this.entity)

               do {
                  val var13: Any = `iterator$iv`.next()
                  val var14: Double = SeekTool.calculateAngle(var13 as Entity, this.entity)
                  if (java.lang.Double.compare(var12, var14) > 0) {
                     `minElem$iv` = var13
                     var12 = var14
                  }
               } while (`iterator$iv`.hasNext())

               var10000 = `minElem$iv`
            }
         }

         return var10000 as Entity
      }

      public fun buildWithClosest(pos: Vec3?, vec3: Vec3?, canGuidedByRadar: Boolean): Entity? {
         this.canGuidedByRadarFlag = canGuidedByRadar
         if (pos != null && vec3 != null) {
            val `iterator$iv`: java.util.Iterator = this.evaluate().iterator()
            val var10000: Any
            if (!`iterator$iv`.hasNext()) {
               var10000 = null
            } else {
               var `minElem$iv`: Any = `iterator$iv`.next()
               if (!`iterator$iv`.hasNext()) {
                  var10000 = `minElem$iv`
               } else {
                  var var14: Double = SeekTool.calculateAngle(pos, vec3, `minElem$iv` as Entity)

                  do {
                     val var15: Any = `iterator$iv`.next()
                     val var16: Double = SeekTool.calculateAngle(pos, vec3, var15 as Entity)
                     if (java.lang.Double.compare(var14, var16) > 0) {
                        `minElem$iv` = var15
                        var14 = var16
                     }
                  } while (`iterator$iv`.hasNext())

                  var10000 = `minElem$iv`
               }
            }

            return var10000 as Entity
         } else {
            return null
         }
      }

      public fun notItsVehicle(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            it.getVehicle() != `$this_apply`.entity
         })
         return this
      }

      public fun withinRange(range: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters
            .add(
               lambda_9_lambda_8@{ e: Entity ->
                  val var10000: Level = `$this_apply`.entity.level()
                  val synced: java.util.List = ClientSyncedEntityHandler.getSyncedHostileEntities(var10000)
                  if (synced.isEmpty()
                     || !`$this_apply`.entity.level().isClientSide
                     || `$this_apply`.entity !is Player
                     || `$this_apply`.entity.level().getEntity(e.getId()) != null && !synced.contains(e)) {
                     val var5: SeekTool.Builder.Companion = Companion
                     val var10002: Vec3 = `$this_apply`.entity.getEyePosition()
                     return@lambda_9_lambda_8 var5.distanceCheck(e, var10002, `$range`)
                  } else {
                     return@lambda_9_lambda_8 true
                  }
               }
            )
            return this
      }

      public fun withinRangeSeekWeapon(range: Double, maxGuidedRange: Double, affectedByStealthTarget: Boolean, canGuidedByRadar: Boolean): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters
            .add(
               lambda_11_lambda_10@{ e: Entity ->
                  if (`$canGuidedByRadar`) {
                     val var10000: Level = `$this_apply`.entity.level()
                     val synced: java.util.List = ClientSyncedEntityHandler.getSyncedHostileEntities(var10000)
                     if (!synced.isEmpty()
                        && `$this_apply`.entity.level().isClientSide
                        && `$this_apply`.entity is Player
                        && (`$this_apply`.entity.level().getEntity(e.getId()) == null || synced.contains(e))) {
                        return@lambda_11_lambda_10 e.position().distanceToSqr((`$this_apply`.entity as Player).getEyePosition())
                           <= `$maxGuidedRange` * `$maxGuidedRange`
                        }
                  }

                  if (e is VehicleEntity && `$affectedByStealthTarget`) {
                     val var9: SeekTool.Builder.Companion = Companion
                     val var10002: Vec3 = `$this_apply`.entity.getEyePosition()
                     return@lambda_11_lambda_10 var9.distanceCheck(e, var10002, `$range`)
                  } else {
                     return@lambda_11_lambda_10 e.position().distanceToSqr(`$this_apply`.entity.getEyePosition()) <= `$range` * `$range`
                  }
               }
            )
            return this
      }

      public fun withinRange(vec3: Vec3?, range: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         val `$this$withinRange_u24lambda_u2413`: SeekTool.Builder = this
         if (vec3 != null) {
            `$this$withinRange_u24lambda_u2413`.filters.add({ it: Entity ->
               Companion.distanceCheck(it, `$vec3`, `$range`)
            })
         }

         return this
      }

      public fun overRange(range: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ e: Entity ->
            var var9: Double
            run label29@{
               val var10000: VehicleEntity = e as? VehicleEntity
               if ((e as? VehicleEntity) != null) {
                  val var8: DefaultVehicleData = var10000.computed()
                  if (var8 != null) {
                     var9 = var8.trackDistanceMultiply
                     return@label29
                  }
               }

               var9 = 1.0
            }

            e.position().distanceToSqr(`$this_apply`.entity.getEyePosition()) > `$range` * var9 * (`$range` * var9)
         })
         return this
      }

      public fun sameTeam(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.IN_SAME_TEAM.test(`$this_apply`.entity, it)
         })
         return this
      }

      public fun differentTeam(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            !SeekTool.IN_SAME_TEAM.test(`$this_apply`.entity, it)
         })
         return this
      }

      public fun friendly(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.IS_FRIENDLY.test(`$this_apply`.entity, it)
         })
         return this
      }

      public fun notFriendly(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            !SeekTool.IS_FRIENDLY.test(`$this_apply`.entity, it)
         })
         return this
      }

      public fun notPlayer(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.NOT_PLAYER.test(it)
         })
         return this
      }

      public fun blackList(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.IN_BLACKLIST.test(it)
         })
         return this
      }

      public fun smokeFilter(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.NOT_IN_SMOKE.test(it)
         })
         return this
      }

      public fun baseFilter(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.BASIC_FILTER.test(it)
         })
         return this
      }

      public fun onGround(height: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.ON_GROUND_HEIGHT.test(it, `$height`)
         })
         return this
      }

      public fun withinAngle(angle: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.calculateAngle(it, `$this_apply`.entity) < `$angle`
         })
         return this
      }

      public fun withinAngle(pos: Vec3?, vec3: Vec3?, angle: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         val `$this$withinAngle_u24lambda_u2437`: SeekTool.Builder = this
         if (pos != null && vec3 != null) {
            `$this$withinAngle_u24lambda_u2437`.filters.add({ it: Entity ->
               SeekTool.calculateAngle(`$pos`, `$vec3`, it) < `$angle`
            })
         }

         return this
      }

      public fun `is`(clazz: Class<out Entity>): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add(clazz.com/atsuishio/superbwarfare/tools/SeekTool$Builder##Lambda_18_383(clazz))
         return this
      }

      public fun isNot(clazz: Class<out Entity>): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            !`$clazz`.isInstance(it)
         })
         return this
      }

      public fun `is`(tagKey: TagKey<EntityType<*>>): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            it.getType().is(`$tagKey`)
         })
         return this
      }

      public fun isNot(tagKey: TagKey<EntityType<*>>): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            !it.getType().is(`$tagKey`)
         })
         return this
      }

      public fun isOwner(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.IS_OWNER.test(`$this_apply`.entity, it)
         })
         return this
      }

      public fun isNotOwner(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.IS_NOT_OWNER.test(`$this_apply`.entity, it)
         })
         return this
      }

      public fun isNotMyOwner(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.IS_NOT_OWNER.test(it, `$this_apply`.entity)
         })
         return this
      }

      public fun noClip(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters
            .add(
               { e: Entity ->
                  `$this_apply`.entity
                        .level()
                        .clip(ClipContext(`$this_apply`.entity.getEyePosition(), e.getEyePosition(), Block.COLLIDER, Fluid.NONE, `$this_apply`.entity))
                        .getType()
                     != Type.BLOCK
                  }
            )
            return this
      }

      public fun vehicleNoClip(entity: Entity?): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         val `$this$vehicleNoClip_u24lambda_u2454`: SeekTool.Builder = this
         if (entity != null) {
            `$this$vehicleNoClip_u24lambda_u2454`.filters
               .add(
                  { var2: Entity ->
                     val self: Entity = `$this_apply`.entity
                     `$this_apply`.entity is VehicleEntity
                        && `$this_apply`.entity
                              .level()
                              .clip(
                                 ClipContext(
                                    (self as VehicleEntity).getZoomPos(`$entity`, 1.0F),
                                    (self as VehicleEntity).getZoomPos(`$entity`, 1.0F),
                                    Block.COLLIDER,
                                    Fluid.NONE,
                                    self
                                 )
                              )
                              .getType()
                           != Type.BLOCK
                        }
               )
            }

         return this
      }

      public fun hasVehicle(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            it.getVehicle() != null
         })
         return this
      }

      public fun noVehicle(): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            it.getVehicle() == null
         })
         return this
      }

      public fun sizeBiggerThan(size: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            it.getBoundingBox().getSize() >= `$size`
         })
         return this
      }

      public fun sizeGreaterThan(size: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         return this.sizeBiggerThan(size)
      }

      public fun custom(predicate: Predicate<Entity>): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add(predicate)
         return this
      }

      public fun custom(predicate: BiPredicate<Entity, Entity>): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            `$predicate`.test(`$this_apply`.entity, it)
         })
         return this
      }

      public fun heightRange(min: Double, max: Double): com.atsuishio.superbwarfare.tools.SeekTool.Builder {
         this.filters.add({ it: Entity ->
            SeekTool.IN_HEIGHT_RANGE.test(it, `$min`, `$max`)
         })
         return this
      }

      @JvmOverloads
      fun Builder(entity: Entity) {
         this(entity, false, 2, null)
      }

      public companion object {
         private fun distanceCheck(e: Entity, from: Vec3, range: Double): Boolean {
            var var10: Double
            run label29@{
               val var10000: VehicleEntity = e as? VehicleEntity
               if ((e as? VehicleEntity) != null) {
                  val var9: DefaultVehicleData = var10000.computed()
                  if (var9 != null) {
                     var10 = var9.trackDistanceMultiply
                     return@label29
                  }
               }

               var10 = 1.0
            }

            return e.position().distanceToSqr(from) <= range * var10 * (range * var10)
         }
      }
   }
}
