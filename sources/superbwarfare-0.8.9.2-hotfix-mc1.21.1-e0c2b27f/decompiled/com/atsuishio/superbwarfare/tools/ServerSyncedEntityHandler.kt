package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage
import java.util.ArrayList
import java.util.LinkedHashSet
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nServerSyncedEntityHandler.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ServerSyncedEntityHandler.kt\ncom/atsuishio/superbwarfare/tools/ServerSyncedEntityHandler\n+ 2 MapsJVM.kt\nkotlin/collections/MapsKt__MapsJVMKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,350:1\n72#2,2:351\n72#2,2:354\n72#2,2:360\n1#3:353\n1#3:356\n1#3:362\n774#4:357\n865#4,2:358\n774#4:363\n865#4,2:364\n*S KotlinDebug\n*F\n+ 1 ServerSyncedEntityHandler.kt\ncom/atsuishio/superbwarfare/tools/ServerSyncedEntityHandler\n*L\n112#1:351,2\n127#1:354,2\n201#1:360,2\n112#1:353\n127#1:356\n201#1:362\n195#1:357\n195#1:358,2\n331#1:363\n331#1:364,2\n*E\n"])
public object ServerSyncedEntityHandler {
   private const val BVR_BROADCAST_INTERVAL: Int = 3
   private final val entities: ConcurrentHashMap<String, ConcurrentHashMap<Int, com.atsuishio.superbwarfare.tools.ServerSyncedEntityHandler.Entry>> =
      ConcurrentHashMap()
      private final val pendingRemovals: ConcurrentHashMap<String, MutableSet<Pair<Int, ResourceLocation>>> = ConcurrentHashMap()

   @JvmOverloads
   @JvmStatic
   public fun register(entity: Entity, targetPos: Vec3? = null) {
      if (SyncConfig.SYNC_ENTITY_OVER_RANGE.get() as java.lang.Boolean) {
         val level: Level = entity.level()
         if (!level.isClientSide) {
            if (level.getServer() != null) {
               if (entity !is VehicleEntity && entity !is MissileProjectile && entity !is Player && entity !is LivingEntity) {
                  val var10000: EntityType = entity.getType()
                  if (!VehicleConfig.inScanList(var10000)) {
                     return
                  }
               }

               var var18: java.lang.String = level.dimension().location().toString()
               val now: Long = System.currentTimeMillis()
               val nbt: CompoundTag = BvrSyncExclusionKt.getBvrSyncNbt(entity)
               val td: Double = if (entity is VehicleEntity) (entity as VehicleEntity).computed().trackDistanceMultiply else 1.0
               val hag: Double = INSTANCE.computeHeightAboveGround(entity)
               val var10003: Int = entity.getId()
               val var10004: Vec3 = entity.position()
               val var10005: Vec3 = entity.getEyePosition()
               val var10006: Float = entity.getYRot()
               val var10007: Float = entity.getXRot()
               val var10008: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
               val entry: ServerSyncedEntityHandler.Entry = ServerSyncedEntityHandler.Entry(
                  entity, var10003, var10004, var10005, var10006, var10007, var10008, nbt, now, targetPos, td, hag
               )
               val `$this$getOrPut$iv`: ConcurrentMap = entities
               var18 = entities.get(var18)
               if (var18 == null) {
                  val `default$iv`: Any = ConcurrentHashMap()
                  var18 = (java.lang.String)`$this$getOrPut$iv`.putIfAbsent(var18, `default$iv`)
                  if (var18 == null) {
                     var18 = (java.lang.String)`default$iv`
                  }
               }

               (var18 as java.util.Map).put(entity.getId(), entry)
            }
         }
      }
   }

   @JvmStatic
   public fun unregister(entity: Entity) {
      if (!entity.level().isClientSide) {
         var var10000: java.lang.String = entity.level().dimension().location().toString()
         val var8: ConcurrentHashMap = entities.get(var10000)
         if (var8 != null) {
            val var9: ServerSyncedEntityHandler.Entry = var8.remove(entity.getId()) as ServerSyncedEntityHandler.Entry
         }

         val var10: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
         val `$this$getOrPut$iv`: ConcurrentMap = pendingRemovals
         var10000 = pendingRemovals.get(var10000)
         if (var10000 == null) {
            val `default$iv`: Any = ConcurrentHashMap.newKeySet()
            var10000 = (java.lang.String)`$this$getOrPut$iv`.putIfAbsent(var10000, `default$iv`)
            if (var10000 == null) {
               var10000 = (java.lang.String)`default$iv`
            }
         }

         (var10000 as java.util.Set).add(Pair(entity.getId(), var10))
      }
   }

   @JvmStatic
   public fun getEntries(dim: ResourceLocation): Collection<com.atsuishio.superbwarfare.tools.ServerSyncedEntityHandler.Entry> {
      val var10000: ConcurrentHashMap = entities.get(dim.toString())
      if (var10000 != null) {
         val var1: java.util.Collection = var10000.values()
         if (var1 != null) {
            return var1
         }
      }

      return CollectionsKt.emptyList()
   }

   private fun computeHeightAboveGround(entity: Entity): Double {
      val level: Level = entity.level()
      val blockX: Int = entity.getBlockX()
      val blockZ: Int = entity.getBlockZ()
      return if (!level.hasChunk(blockX shr 4, blockZ shr 4))
         0.0
         else
         RangesKt.coerceAtLeast(entity.getY() - (double)level.getHeight(Types.WORLD_SURFACE, blockX, blockZ), 0.0)
      }

   @JvmStatic
   public fun isUnderground(entity: Entity): Boolean {
      val level: Level = entity.level()
      val blockX: Int = entity.getBlockX()
      val blockZ: Int = entity.getBlockZ()
      return level.hasChunk(blockX shr 4, blockZ shr 4) && entity.getY() + entity.getBbHeight() < level.getHeight(Types.WORLD_SURFACE, blockX, blockZ)
   }

   @JvmStatic
   public fun cleanAll(server: MinecraftServer) {
      val now: Long = System.currentTimeMillis()

      for (dimLevel in server.getAllLevels()) {
         var var10000: java.lang.String = dimLevel.dimension().location().toString()
         val var26: ConcurrentHashMap = entities.get(var10000)
         if (var26 != null) {
            val expireTime: Int = SyncConfig.SERVER_SYNC_EXPIRE_TIME.get() as Int
            var10000 = var26.values()
            val entry: java.lang.Iterable = var10000 as java.lang.Iterable
            val var12: java.util.Collection = ArrayList()

            for (`element$iv$iv` in entry) {
               val entryx: ServerSyncedEntityHandler.Entry = `element$iv$iv` as ServerSyncedEntityHandler.Entry
               if ((
                     !(`element$iv$iv` as ServerSyncedEntityHandler.Entry).entityRef.isAlive()
                        || (`element$iv$iv` as ServerSyncedEntityHandler.Entry).entityRef.isRemoved()
                  )
                  && now - (`element$iv$iv` as ServerSyncedEntityHandler.Entry).timeStamp > expireTime.intValue()) {
                  var12.add(`element$iv$iv`)
               }
            }

            val toRemove: java.util.List = var12 as java.util.List
            if (!(var12 as java.util.List).isEmpty()) {
               var26.values().removeAll(CollectionsKt.toSet(toRemove))
               val var19: ConcurrentMap = pendingRemovals
               var10000 = pendingRemovals.get(var10000)
               if (var10000 == null) {
                  val var24: Any = ConcurrentHashMap.newKeySet()
                  var10000 = (java.lang.String)var19.putIfAbsent(var10000, var24)
                  if (var10000 == null) {
                     var10000 = (java.lang.String)var24
                  }
               }

               val var18: java.util.Set = var10000 as java.util.Set

               for (var22 in toRemove) {
                  var18.add(Pair(var22.entityId, var22.entityType))
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun tick(event: Post) {
      val server: MinecraftServer = event.getServer()
      val var10000: Int = server.getTickCount()
      val var10001: Any = SyncConfig.SERVER_SYNC_CLEAN_INTERVAL.get()
      if (var10000 % (var10001 as java.lang.Number).intValue() == 0) {
         cleanAll(server)
      }

      val shouldBroadcastUpdates: Boolean = server.getTickCount() % 3 == 0
      this.broadcastWorldRender(server, shouldBroadcastUpdates)
   }

   private fun broadcastWorldRender(server: MinecraftServer, includeUpdates: Boolean) {
      for (dimLevel in server.getAllLevels()) {
         val dim: ResourceLocation = dimLevel.dimension().location()
         val var10000: java.lang.String = dim.toString()
         val var41: ConcurrentHashMap = entities.get(var10000)
         if (var41 != null) {
            val dimEntries: ConcurrentHashMap = var41
            val removedList: java.util.List = ArrayList()
            val pending: java.util.Set = pendingRemovals.remove(var10000)
            if (pending != null) {
               for (players in pending) {
                  val deadIds: Int = (players.component1() as java.lang.Number).intValue()
                  val player: ResourceLocation = players.component2() as ResourceLocation
                  val var10005: Vec3 = Vec3.ZERO
                  removedList.add(
                     BeyondVisualEntitySyncMessage.SyncedEntity(deadIds, player, var10005, null, CompoundTag() as Tag, 0.0F, 0.0F, 0.0, true, 224, null)
                  )
               }
            }

            val var43: java.util.List
            if (includeUpdates) {
               val var29: java.util.List = ArrayList()
               val var31: java.util.List = ArrayList()

               for (var42 in var41.values()) {
                  val vehicle: ServerSyncedEntityHandler.Entry = var42 as ServerSyncedEntityHandler.Entry
                  val payload: Entity = (var42 as ServerSyncedEntityHandler.Entry).entityRef
                  if (!payload.isAlive() || payload.isRemoved()) {
                     var31.add(vehicle.entityId)
                     val var10003: Int = vehicle.entityId
                     val var10004: ResourceLocation = vehicle.entityType
                     val var46: Vec3 = Vec3.ZERO
                     removedList.add(
                        BeyondVisualEntitySyncMessage.SyncedEntity(var10003, var10004, var46, null, CompoundTag() as Tag, 0.0F, 0.0F, 0.0, true, 224, null)
                     )
                  } else if (payload is VehicleEntity || payload is MissileProjectile || payload is LivingEntity) {
                     var29.add(
                        BeyondVisualEntitySyncMessage.SyncedEntity(
                           vehicle.entityId,
                           vehicle.entityType,
                           vehicle.pos,
                           vehicle.targetPos,
                           vehicle.nbt as Tag,
                           vehicle.yRot,
                           vehicle.xRot,
                           vehicle.heightAboveGround,
                           false,
                           256,
                           null
                        )
                     )
                  }
               }

               val var34: java.util.Iterator = var31.iterator()

               while (var34.hasNext()) {
                  dimEntries.remove((var34.next() as java.lang.Number).intValue())
               }

               var43 = var29
            } else {
               var43 = CollectionsKt.emptyList()
            }

            val var28: java.util.List = var43
            if (!var43.isEmpty() || !removedList.isEmpty()) {
               val var30: java.util.List = dimLevel.players()
               if (!var30.isEmpty()) {
                  for (var35 in var30) {
                     val var37: Entity = var35.getVehicle()
                     val var44: java.util.List
                     if (var37 == null) {
                        if (removedList.isEmpty()) {
                           var44 = var28
                        } else if (var28.isEmpty()) {
                           var44 = removedList
                        } else {
                           val var39: ArrayList = ArrayList(var28.size() + removedList.size())
                           var39.addAll(var28)
                           var39.addAll(removedList)
                           var44 = var39
                        }
                     } else {
                        val ridingIds: java.util.Set = LinkedHashSet()

                        // $VF: Unable to resugar Kotlin loop from Java for loop
                        var currentRiding: Entity = var37
                        while (true) {
                           if (currentRiding != null) break
                           ridingIds.add(currentRiding.getId())

                           currentRiding = currentRiding.getVehicle()
                        }

                        val `$this$filterTo$iv$iv`: java.lang.Iterable = var28
                        val `destination$iv$iv`: java.util.Collection = ArrayList()

                        for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
                           if (!ridingIds.contains((`element$iv$iv` as BeyondVisualEntitySyncMessage.SyncedEntity).id)) {
                              `destination$iv$iv`.add(`element$iv$iv`)
                           }
                        }

                        val filtered: java.util.List = `destination$iv$iv` as java.util.List
                        if (removedList.isEmpty()) {
                           var44 = filtered
                        } else {
                           val var40: ArrayList = ArrayList(filtered.size() + removedList.size())
                           var40.addAll(filtered)
                           var40.addAll(removedList)
                           var44 = var40
                        }
                     }

                     if (!var44.isEmpty()) {
                        val var45: Player = var35 as Player
                        MinecraftUtil.sendPacketTo(var45, BeyondVisualEntitySyncMessage(dim, var44))
                     }
                  }
               }
            }
         }
      }
   }

   @JvmOverloads
   @JvmStatic
   fun register(entity: Entity) {
      register$default(entity, null, 2, null)
   }

   public data class Entry(entityRef: Entity,
      entityId: Int,
      pos: Vec3,
      eyePos: Vec3,
      yRot: Float,
      xRot: Float,
      entityType: ResourceLocation,
      nbt: CompoundTag,
      timeStamp: Long,
      targetPos: Vec3?,
      trackDistanceMultiply: Double,
      heightAboveGround: Double
   ) {
      public final val entityRef: Entity
      public final val entityId: Int
      public final val pos: Vec3
      public final val eyePos: Vec3
      public final val yRot: Float
      public final val xRot: Float
      public final val entityType: ResourceLocation
      public final val nbt: CompoundTag
      public final val timeStamp: Long
      public final val targetPos: Vec3?
      public final val trackDistanceMultiply: Double
      public final val heightAboveGround: Double

      init {
         this.entityRef = entityRef
         this.entityId = entityId
         this.pos = pos
         this.eyePos = eyePos
         this.yRot = yRot
         this.xRot = xRot
         this.entityType = entityType
         this.nbt = nbt
         this.timeStamp = timeStamp
         this.targetPos = targetPos
         this.trackDistanceMultiply = trackDistanceMultiply
         this.heightAboveGround = heightAboveGround
      }

      public operator fun component1(): Entity {
         return this.entityRef
      }

      public operator fun component2(): Int {
         return this.entityId
      }

      public operator fun component3(): Vec3 {
         return this.pos
      }

      public operator fun component4(): Vec3 {
         return this.eyePos
      }

      public operator fun component5(): Float {
         return this.yRot
      }

      public operator fun component6(): Float {
         return this.xRot
      }

      public operator fun component7(): ResourceLocation {
         return this.entityType
      }

      public operator fun component8(): CompoundTag {
         return this.nbt
      }

      public operator fun component9(): Long {
         return this.timeStamp
      }

      public operator fun component10(): Vec3? {
         return this.targetPos
      }

      public operator fun component11(): Double {
         return this.trackDistanceMultiply
      }

      public operator fun component12(): Double {
         return this.heightAboveGround
      }

      public fun copy(
         entityRef: Entity = this.entityRef,
         entityId: Int = this.entityId,
         pos: Vec3 = this.pos,
         eyePos: Vec3 = this.eyePos,
         yRot: Float = this.yRot,
         xRot: Float = this.xRot,
         entityType: ResourceLocation = this.entityType,
         nbt: CompoundTag = this.nbt,
         timeStamp: Long = this.timeStamp,
         targetPos: Vec3? = this.targetPos,
         trackDistanceMultiply: Double = this.trackDistanceMultiply,
         heightAboveGround: Double = this.heightAboveGround
      ): com.atsuishio.superbwarfare.tools.ServerSyncedEntityHandler.Entry {
         return ServerSyncedEntityHandler.Entry(
            entityRef, entityId, pos, eyePos, yRot, xRot, entityType, nbt, timeStamp, targetPos, trackDistanceMultiply, heightAboveGround
         )
      }

      public override fun toString(): String {
         return "Entry(entityRef=${this.entityRef}, entityId=${this.entityId}, pos=${this.pos}, eyePos=${this.eyePos}, yRot=${this.yRot}, xRot=${this.xRot}, entityType=${this.entityType}, nbt=${this.nbt}, timeStamp=${this.timeStamp}, targetPos=${this.targetPos}, trackDistanceMultiply=${this.trackDistanceMultiply}, heightAboveGround=${this.heightAboveGround})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        (
                                                                                 (
                                                                                          (this.entityRef.hashCode() * 31 + Integer.hashCode(this.entityId))
                                                                                                * 31
                                                                                             + this.pos.hashCode()
                                                                                       )
                                                                                       * 31
                                                                                    + this.eyePos.hashCode()
                                                                              )
                                                                              * 31
                                                                           + java.lang.Float.hashCode(this.yRot)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Float.hashCode(this.xRot)
                                                            )
                                                            * 31
                                                         + this.entityType.hashCode()
                                                   )
                                                   * 31
                                                + this.nbt.hashCode()
                                          )
                                          * 31
                                       + java.lang.Long.hashCode(this.timeStamp)
                                 )
                                 * 31
                              + (if (this.targetPos == null) 0 else this.targetPos.hashCode())
                        )
                        * 31
                     + java.lang.Double.hashCode(this.trackDistanceMultiply)
               )
               * 31
            + java.lang.Double.hashCode(this.heightAboveGround)
         }

      public override operator fun equals(other: Any?): Boolean {
         label88@
         if (this === other) {
            return true
         } else {
            return other is ServerSyncedEntityHandler.Entry
               && this.entityRef == (other as ServerSyncedEntityHandler.Entry).entityRef
               && this.entityId == (other as ServerSyncedEntityHandler.Entry).entityId
               && this.pos == (other as ServerSyncedEntityHandler.Entry).pos
               && this.eyePos == (other as ServerSyncedEntityHandler.Entry).eyePos
               && java.lang.Float.compare(this.yRot, (other as ServerSyncedEntityHandler.Entry).yRot) == 0
               && java.lang.Float.compare(this.xRot, (other as ServerSyncedEntityHandler.Entry).xRot) == 0
               && this.entityType == (other as ServerSyncedEntityHandler.Entry).entityType
               && this.nbt == (other as ServerSyncedEntityHandler.Entry).nbt
               && this.timeStamp == (other as ServerSyncedEntityHandler.Entry).timeStamp
               && this.targetPos == (other as ServerSyncedEntityHandler.Entry).targetPos
               && java.lang.Double.compare(this.trackDistanceMultiply, (other as ServerSyncedEntityHandler.Entry).trackDistanceMultiply) == 0
               && java.lang.Double.compare(this.heightAboveGround, (other as ServerSyncedEntityHandler.Entry).heightAboveGround) == 0
            }
      }
   }
}
