package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.client.sound.VehicleSoundInstance
import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.BeyondVisualEntitySyncMessage.SyncedEntity
import com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo
import com.google.gson.JsonElement
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nClientSyncedEntityHandler.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ClientSyncedEntityHandler.kt\ncom/atsuishio/superbwarfare/client/ClientSyncedEntityHandler\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 4 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 5 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 6 MapsJVM.kt\nkotlin/collections/MapsKt__MapsJVMKt\n*L\n1#1,365:1\n1563#2:366\n1634#2,3:367\n488#3,7:370\n488#3,7:381\n488#3,7:392\n488#3,7:404\n488#3,7:415\n488#3,7:426\n126#4:377\n153#4,3:378\n126#4:388\n153#4,3:389\n126#4:399\n153#4,3:400\n126#4:411\n153#4,3:412\n126#4:422\n153#4,3:423\n1#5:403\n1#5:435\n72#6,2:433\n*S KotlinDebug\n*F\n+ 1 ClientSyncedEntityHandler.kt\ncom/atsuishio/superbwarfare/client/ClientSyncedEntityHandler\n*L\n116#1:366\n116#1:367,3\n140#1:370,7\n152#1:381,7\n164#1:392,7\n290#1:404,7\n299#1:415,7\n362#1:426,7\n141#1:377\n141#1:378,3\n153#1:388\n153#1:389,3\n165#1:399\n165#1:400,3\n290#1:411\n290#1:412,3\n299#1:422\n299#1:423,3\n79#1:435\n79#1:433,2\n*E\n"])
public object ClientSyncedEntityHandler {
   @JvmField
   @NotNull
   public final val FRIENDLY_IDS: ConcurrentHashMap<String, ConcurrentHashMap<Int, Long>> = ConcurrentHashMap()

   @JvmField
   @NotNull
   public final val HOSTILE_IDS: ConcurrentHashMap<String, ConcurrentHashMap<Int, Long>> = ConcurrentHashMap()

   @JvmField
   @NotNull
   public final val NEUTRAL_IDS: ConcurrentHashMap<String, ConcurrentHashMap<Int, Long>> = ConcurrentHashMap()

   @JvmField
   @NotNull
   public final val SYNCED_WORLD_RENDER: ConcurrentHashMap<
      com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedKey,
      com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedEntity
   > = ConcurrentHashMap()

   @JvmField
   @NotNull
   public final val SYNCED_PLAYERS: ConcurrentHashMap<
      com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedPlayerKey,
      com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedPlayer
   > = ConcurrentHashMap()

   @JvmField
   @NotNull
   public final val SYNCED_RADARS: ConcurrentHashMap<
      com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedKey,
      com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedRadar
   > = ConcurrentHashMap()

   private final val phantomEngineSounds: ConcurrentHashMap<Int, VehicleSoundInstance> = ConcurrentHashMap()
   private final val phantomStukaSounds: ConcurrentHashMap<Int, VehicleSoundInstance> = ConcurrentHashMap()

   @JvmStatic
   public fun syncEntityRelations(dim: ResourceLocation, friendly: List<Int>, hostile: List<Int>, neutral: List<Int>) {
      val var10000: java.lang.String = dim.toString()
      val now: Long = System.currentTimeMillis()
      syncEntityRelations$addTo(var10000, now, FRIENDLY_IDS, friendly)
      syncEntityRelations$addTo(var10000, now, HOSTILE_IDS, hostile)
      syncEntityRelations$addTo(var10000, now, NEUTRAL_IDS, neutral)
   }

   @JvmStatic
   public fun syncPlayerInfo(dim: ResourceLocation, list: List<SyncedPlayerInfo>) {
      if (mc.level != null) {
         val time: Long = System.currentTimeMillis()

         for (info in list) {
            SYNCED_PLAYERS.put(
               ClientSyncedEntityHandler.SyncedPlayerKey(dim, info.uuid),
               ClientSyncedEntityHandler.ClientSyncedPlayer(time, info.uuid, info.pos, info.name, info.onVehicle, info.isDriver, info.relation, info.entityId)
            )
         }
      }
   }

   @JvmStatic
   public fun clean() {
      val tick: Long = System.currentTimeMillis()
      val expire: Int = SyncConfig.CLIENT_SYNC_EXPIRE_TIME.get() as Int
      SYNCED_WORLD_RENDER.values().removeIf({ p0: Any ->
         `$tmp0`(p0)
      })
      SYNCED_PLAYERS.values().removeIf({ p0: Any ->
         `$tmp0`(p0)
      })
      SYNCED_RADARS.values().removeIf({ p0: Any ->
         `$tmp0`(p0)
      })

      for (var17 in CollectionsKt.listOf(arrayOf(FRIENDLY_IDS, HOSTILE_IDS, NEUTRAL_IDS))) {
         val `$i$f$map`: java.util.Iterator = var17.entrySet().iterator()

         while (`$i$f$map`.hasNext()) {
            ((`$i$f$map`.next() as Entry).getValue() as ConcurrentHashMap).values().removeIf({ p0: Any ->
               `$tmp0`(p0)
            })
         }

         var17.values().removeIf({ p0: Any ->
            `$tmp0`(p0)
         })
      }

      val var10000: java.util.Set = SYNCED_WORLD_RENDER.keySet()
      val `$this$mapTo$iv$iv`: java.lang.Iterable = var10000
      val var20: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var10000, 10))

      for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
         var20.add((`item$iv$iv` as ClientSyncedEntityHandler.SyncedKey).id)
      }

      val var16: java.util.Set = CollectionsKt.toSet(var20 as java.util.List)
      phantomEngineSounds.entrySet().removeIf({ p0: Any ->
         `$tmp0`(p0)
      })
      phantomStukaSounds.entrySet().removeIf({ p0: Any ->
         `$tmp0`(p0)
      })
   }

   @JvmStatic
   public fun getSyncedFriendlyEntities(level: Level): List<Entity> {
      val dim: ResourceLocation = level.dimension().location()
      val var10000: ConcurrentHashMap = FRIENDLY_IDS.get(dim.toString())
      if (var10000 == null) {
         return CollectionsKt.emptyList()
      } else {
         val ids: ConcurrentHashMap = var10000
         val `$this$map$iv`: java.util.Map = SYNCED_WORLD_RENDER
         val `$this$mapTo$iv$iv`: LinkedHashMap = LinkedHashMap()

         for (`$i$f$mapTo` in `$this$map$iv`.entrySet()) {
            val it: ClientSyncedEntityHandler.SyncedKey = `$i$f$mapTo`.getKey() as ClientSyncedEntityHandler.SyncedKey
            if (it.dim == dim && ids.containsKey(it.id)) {
               `$this$mapTo$iv$iv`.put(`$i$f$mapTo`.getKey(), `$i$f$mapTo`.getValue())
            }
         }

         val var15: java.util.Map = `$this$mapTo$iv$iv`
         val var16: java.util.Collection = ArrayList(`$this$mapTo$iv$iv`.size())

         for (var19 in var15.entrySet()) {
            var16.add((var19.getValue() as ClientSyncedEntityHandler.ClientSyncedEntity).entity)
         }

         return var16 as MutableList<Entity>
      }
   }

   @JvmStatic
   public fun getSyncedHostileEntities(level: Level): List<Entity> {
      val dim: ResourceLocation = level.dimension().location()
      val var10000: ConcurrentHashMap = HOSTILE_IDS.get(dim.toString())
      if (var10000 == null) {
         return CollectionsKt.emptyList()
      } else {
         val ids: ConcurrentHashMap = var10000
         val `$this$map$iv`: java.util.Map = SYNCED_WORLD_RENDER
         val `$this$mapTo$iv$iv`: LinkedHashMap = LinkedHashMap()

         for (`$i$f$mapTo` in `$this$map$iv`.entrySet()) {
            val it: ClientSyncedEntityHandler.SyncedKey = `$i$f$mapTo`.getKey() as ClientSyncedEntityHandler.SyncedKey
            if (it.dim == dim && ids.containsKey(it.id)) {
               `$this$mapTo$iv$iv`.put(`$i$f$mapTo`.getKey(), `$i$f$mapTo`.getValue())
            }
         }

         val var15: java.util.Map = `$this$mapTo$iv$iv`
         val var16: java.util.Collection = ArrayList(`$this$mapTo$iv$iv`.size())

         for (var19 in var15.entrySet()) {
            var16.add((var19.getValue() as ClientSyncedEntityHandler.ClientSyncedEntity).entity)
         }

         return var16 as MutableList<Entity>
      }
   }

   @JvmStatic
   public fun getSyncedNeutralEntities(level: Level): List<Entity> {
      val dim: ResourceLocation = level.dimension().location()
      val var10000: ConcurrentHashMap = NEUTRAL_IDS.get(dim.toString())
      if (var10000 == null) {
         return CollectionsKt.emptyList()
      } else {
         val ids: ConcurrentHashMap = var10000
         val `$this$map$iv`: java.util.Map = SYNCED_WORLD_RENDER
         val `$this$mapTo$iv$iv`: LinkedHashMap = LinkedHashMap()

         for (`$i$f$mapTo` in `$this$map$iv`.entrySet()) {
            val it: ClientSyncedEntityHandler.SyncedKey = `$i$f$mapTo`.getKey() as ClientSyncedEntityHandler.SyncedKey
            if (it.dim == dim && ids.containsKey(it.id)) {
               `$this$mapTo$iv$iv`.put(`$i$f$mapTo`.getKey(), `$i$f$mapTo`.getValue())
            }
         }

         val var15: java.util.Map = `$this$mapTo$iv$iv`
         val var16: java.util.Collection = ArrayList(`$this$mapTo$iv$iv`.size())

         for (var19 in var15.entrySet()) {
            var16.add((var19.getValue() as ClientSyncedEntityHandler.ClientSyncedEntity).entity)
         }

         return var16 as MutableList<Entity>
      }
   }

   @JvmStatic
   public fun syncWorldRender(dim: ResourceLocation, list: List<SyncedEntity>) {
      val var10000: ClientLevel = mc.level
      if (var10000 != null) {
         val level: ClientLevel = var10000
         val time: Long = System.currentTimeMillis()

         for (syncedEntity in list) {
            val key: ClientSyncedEntityHandler.SyncedKey = ClientSyncedEntityHandler.SyncedKey(dim, syncedEntity.id)
            if (syncedEntity.removed) {
               SYNCED_WORLD_RENDER.remove(key)
               val var43: VehicleSoundInstance = phantomEngineSounds.remove(syncedEntity.id)
               if (var43 != null) {
                  mc.getSoundManager().stop(var43 as SoundInstance)
               }

               val itx: VehicleSoundInstance = phantomStukaSounds.remove(syncedEntity.id)
               if (itx != null) {
                  mc.getSoundManager().stop(itx as SoundInstance)
               }
            } else {
               val realEntityExists: Boolean = level.getEntity(syncedEntity.id) != null
               val existedEntry: ClientSyncedEntityHandler.ClientSyncedEntity = SYNCED_WORLD_RENDER.get(key)
               val var35: Vec3
               if (existedEntry != null) {
                  val entity: Double = RangesKt.coerceAtLeast((double)(time - existedEntry.timeStamp) / 50.0, 0.5)
                  var35 = Vec3(
                     (syncedEntity.pos.x - existedEntry.entity.getX()) / entity,
                     (syncedEntity.pos.y - existedEntry.entity.getY()) / entity,
                     (syncedEntity.pos.z - existedEntry.entity.getZ()) / entity
                  )
               } else {
                  var35 = Vec3.ZERO
               }

               val var22: Entity
               if (existedEntry != null) {
                  var22 = existedEntry.entity
                  val gunAmmoTag: Tag = syncedEntity.tag
                  val tag: CompoundTag = gunAmmoTag as? CompoundTag
                  if ((gunAmmoTag as? CompoundTag) != null) {
                     var22.load(tag)
                  }
               } else {
                  val var36: Any = BuiltInRegistries.ENTITY_TYPE.get(syncedEntity.type)
                  val var37: Entity = (var36 as EntityType).create(level as Level)
                  if (var37 == null) {
                     continue
                  }

                  var22 = var37
                  val var15: Tag = syncedEntity.tag
                  val var38: CompoundTag = var15 as? CompoundTag
                  if ((var15 as? CompoundTag) == null) {
                     continue
                  }

                  var37.load(var38)
                  var37.setId(syncedEntity.id)
               }

               var22.setPos(syncedEntity.pos)
               var22.setXRot(syncedEntity.xRot)
               var22.setYRot(syncedEntity.yRot)
               if (var22 is VehicleEntity) {
                  val var28: Tag = syncedEntity.tag
                  val var29: CompoundTag = if ((var28 as? CompoundTag) != null) (var28 as? CompoundTag).getCompound("GunAmmo") else null
                  if (var29 != null && !var29.isEmpty()) {
                     for (var32 in var29.getAllKeys()) {
                        val var39: GunData = (var22 as VehicleEntity).gunDataMap.get(var32)
                        if (var39 != null) {
                           val shots: Int = var29.getInt(var32)
                           val ammoCost: Int = var39.get(GunProp.AMMO_COST_PER_SHOOT).intValue()
                           if (ammoCost > 0) {
                              if (var39.useBackpackAmmo()) {
                                 var39.virtualAmmo.set(shots * ammoCost)
                              } else {
                                 var39.ammo.set(shots * ammoCost)
                              }
                           }
                        }
                     }
                  }
               }

               val var40: java.util.Map = SYNCED_WORLD_RENDER
               val var10006: Vec3 = syncedEntity.targetPos
               val var10007: Double = syncedEntity.heightAboveGround
               var40.put(key, ClientSyncedEntityHandler.ClientSyncedEntity(var22, time, var10006, var10007, var35, true))
               if (var22 is VehicleEntity) {
                  if (realEntityExists) {
                     val var41: VehicleSoundInstance = phantomEngineSounds.remove(syncedEntity.id)
                     if (var41 != null) {
                        mc.getSoundManager().stop(var41 as SoundInstance)
                     }

                     val itx: VehicleSoundInstance = phantomStukaSounds.remove(syncedEntity.id)
                     if (itx != null) {
                        mc.getSoundManager().stop(itx as SoundInstance)
                     }
                  } else {
                     INSTANCE.managePhantomEngineSound(var22 as VehicleEntity, syncedEntity.id)
                     INSTANCE.managePhantomStukaSound(var22 as VehicleEntity, syncedEntity.id)
                  }
               }
            }
         }
      }
   }

   private fun managePhantomEngineSound(vehicle: VehicleEntity, id: Int) {
      val existingSound: VehicleSoundInstance = phantomEngineSounds.get(id)
      val shouldPlay: Boolean = vehicle.engineRunning()
      if (shouldPlay && existingSound == null) {
         val sound: VehicleSoundInstance.EngineSound = VehicleSoundInstance.EngineSound(vehicle)
         phantomEngineSounds.put(id, sound)
         mc.getSoundManager().play(sound as SoundInstance)
      } else if (!shouldPlay && existingSound != null) {
         mc.getSoundManager().stop(existingSound as SoundInstance)
         phantomEngineSounds.remove(id)
      }
   }

   private fun managePhantomStukaSound(vehicle: VehicleEntity, id: Int) {
      val var10000: JsonElement = vehicle.computed().engineInfo.get("HasStukaSound")
      if (var10000 == null || !var10000.getAsBoolean()) {
         val var10: VehicleSoundInstance = phantomStukaSounds.remove(id)
         if (var10 != null) {
            mc.getSoundManager().stop(var10 as SoundInstance)
         }
      } else {
         val existingSound: VehicleSoundInstance = phantomStukaSounds.get(id)
         val shouldPlay: Boolean = vehicle.engineRunning() && vehicle.stuka()
         if (shouldPlay && existingSound == null) {
            val sound: VehicleSoundInstance.StukaSound = VehicleSoundInstance.StukaSound(vehicle)
            phantomStukaSounds.put(id, sound)
            mc.getSoundManager().play(sound as SoundInstance)
         } else if (!shouldPlay && existingSound != null) {
            mc.getSoundManager().stop(existingSound as SoundInstance)
            phantomStukaSounds.remove(id)
         }
      }
   }

   @JvmStatic
   public fun getSyncedWorldRenderEntities(level: Level): List<Entity> {
      val `$this$map$iv`: java.util.Map = SYNCED_WORLD_RENDER
      val `$this$mapTo$iv$iv`: LinkedHashMap = LinkedHashMap()

      for (`$i$f$mapTo` in `$this$map$iv`.entrySet()) {
         if ((`$i$f$mapTo`.getKey() as ClientSyncedEntityHandler.SyncedKey).dim == level.dimension().location()) {
            `$this$mapTo$iv$iv`.put(`$i$f$mapTo`.getKey(), `$i$f$mapTo`.getValue())
         }
      }

      val var13: java.util.Map = `$this$mapTo$iv$iv`
      val var14: java.util.Collection = ArrayList(`$this$mapTo$iv$iv`.size())

      for (var17 in var13.entrySet()) {
         var14.add((var17.getValue() as ClientSyncedEntityHandler.ClientSyncedEntity).entity)
      }

      return var14 as MutableList<Entity>
   }

   @JvmStatic
   public fun getWorldRenderEntry(level: Level, entityId: Int): com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedEntity? {
      val var10000: ConcurrentHashMap = SYNCED_WORLD_RENDER
      val var10003: ResourceLocation = level.dimension().location()
      return var10000.get(ClientSyncedEntityHandler.SyncedKey(var10003, entityId)) as ClientSyncedEntityHandler.ClientSyncedEntity
   }

   @JvmStatic
   public fun getSyncedPlayerInfo(level: Level): List<com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedPlayer> {
      val `$this$map$iv`: java.util.Map = SYNCED_PLAYERS
      val `$this$mapTo$iv$iv`: LinkedHashMap = LinkedHashMap()

      for (`$i$f$mapTo` in `$this$map$iv`.entrySet()) {
         if ((`$i$f$mapTo`.getKey() as ClientSyncedEntityHandler.SyncedPlayerKey).dim == level.dimension().location()) {
            `$this$mapTo$iv$iv`.put(`$i$f$mapTo`.getKey(), `$i$f$mapTo`.getValue())
         }
      }

      val var13: java.util.Map = `$this$mapTo$iv$iv`
      val var14: java.util.Collection = ArrayList(`$this$mapTo$iv$iv`.size())

      for (var17 in var13.entrySet()) {
         var14.add(var17.getValue() as ClientSyncedEntityHandler.ClientSyncedPlayer)
      }

      return var14 as MutableList<ClientSyncedEntityHandler.ClientSyncedPlayer>
   }

   @JvmStatic
   public fun getExtrapolatedPos(level: Level, entity: Entity): Vec3 {
      if (level.getEntity(entity.getId()) != null) {
         val var7: Vec3 = entity.position()
         return var7
      } else {
         val var10000: ClientSyncedEntityHandler.ClientSyncedEntity = getSyncedEntry(level, entity.getId())
         if (var10000 == null) {
            val var6: Vec3 = entity.position()
            return var6
         } else if (var10000.velocity.lengthSqr() <= 0.0) {
            val var5: Vec3 = entity.position()
            return var5
         } else {
            val elapsed: Double = RangesKt.coerceIn((double)(System.currentTimeMillis() - var10000.timeStamp) / 50.0, 0.0, 2.0)
            return Vec3(
               entity.getX() + var10000.velocity.x * elapsed, entity.getY() + var10000.velocity.y * elapsed, entity.getZ() + var10000.velocity.z * elapsed
            )
         }
      }
   }

   @JvmStatic
   public fun getSyncedEntry(level: Level, entityId: Int): com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedEntity? {
      val var10000: ConcurrentHashMap = SYNCED_WORLD_RENDER
      val var10003: ResourceLocation = level.dimension().location()
      return var10000.get(ClientSyncedEntityHandler.SyncedKey(var10003, entityId)) as ClientSyncedEntityHandler.ClientSyncedEntity
   }

   @JvmStatic
   public fun syncRadars(dim: ResourceLocation, radars: List<RadarSyncMessage.SyncedRadar>) {
      val time: Long = System.currentTimeMillis()

      for (r in radars) {
         SYNCED_RADARS.put(
            ClientSyncedEntityHandler.SyncedKey(dim, r.sourceId.hashCode()),
            ClientSyncedEntityHandler.SyncedRadar(r.pos, r.radius, r.sweepAngle, r.yRot, r.ownerName, r.showIcon, r.sourceId, time)
         )
      }
   }

   @JvmStatic
   public fun getSyncedRadars(level: Level): List<com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedRadar> {
      val `$this$filterKeys$iv`: java.util.Map = SYNCED_RADARS
      val `result$iv`: LinkedHashMap = LinkedHashMap()

      for (`entry$iv` in `$this$filterKeys$iv`.entrySet()) {
         if ((`entry$iv`.getKey() as ClientSyncedEntityHandler.SyncedKey).dim == level.dimension().location()) {
            `result$iv`.put(`entry$iv`.getKey(), `entry$iv`.getValue())
         }
      }

      return CollectionsKt.toList(`result$iv`.values())
   }

   @JvmStatic
   fun `syncEntityRelations$addTo`(
      dimStr: java.lang.String, now: Long, pool: ConcurrentHashMap<java.lang.String, ConcurrentHashMap<Integer, java.lang.Long>>, ids: MutableList<Int>
   ) {
      if (!ids.isEmpty()) {
         val `$this$getOrPut$iv`: ConcurrentMap = pool
         var var10000: Any = pool.get(dimStr)
         if (var10000 == null) {
            val `default$iv`: Any = ConcurrentHashMap()
            var10000 = `$this$getOrPut$iv`.putIfAbsent(dimStr, `default$iv`)
            if (var10000 == null) {
               var10000 = `default$iv`
            }
         }

         val map: ConcurrentHashMap = var10000 as ConcurrentHashMap
         val var11: java.util.Iterator = ids.iterator()

         while (var11.hasNext()) {
            val var13: Int = (var11.next() as java.lang.Number).intValue()
            val var14: java.lang.Long = now
            map.put(var13, var14)
         }
      }
   }

   public data class ClientSyncedEntity(entity: Entity,
      timeStamp: Long,
      targetPos: Vec3?,
      heightAboveGround: Double = -1.0,
      velocity: Vec3 = Vec3.ZERO,
      shouldWorldRender: Boolean = false
   ) {
      public final val entity: Entity
      public final val timeStamp: Long
      public final val targetPos: Vec3?
      public final val heightAboveGround: Double
      public final val velocity: Vec3
      public final val shouldWorldRender: Boolean

      init {
         this.entity = entity
         this.timeStamp = timeStamp
         this.targetPos = targetPos
         this.heightAboveGround = heightAboveGround
         this.velocity = velocity
         this.shouldWorldRender = shouldWorldRender
      }

      public operator fun component1(): Entity {
         return this.entity
      }

      public operator fun component2(): Long {
         return this.timeStamp
      }

      public operator fun component3(): Vec3? {
         return this.targetPos
      }

      public operator fun component4(): Double {
         return this.heightAboveGround
      }

      public operator fun component5(): Vec3 {
         return this.velocity
      }

      public operator fun component6(): Boolean {
         return this.shouldWorldRender
      }

      public fun copy(
         entity: Entity = this.entity,
         timeStamp: Long = this.timeStamp,
         targetPos: Vec3? = this.targetPos,
         heightAboveGround: Double = this.heightAboveGround,
         velocity: Vec3 = this.velocity,
         shouldWorldRender: Boolean = this.shouldWorldRender
      ): com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedEntity {
         return ClientSyncedEntityHandler.ClientSyncedEntity(entity, timeStamp, targetPos, heightAboveGround, velocity, shouldWorldRender)
      }

      public override fun toString(): String {
         return "ClientSyncedEntity(entity=${this.entity}, timeStamp=${this.timeStamp}, targetPos=${this.targetPos}, heightAboveGround=${this.heightAboveGround}, velocity=${this.velocity}, shouldWorldRender=${this.shouldWorldRender})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (this.entity.hashCode() * 31 + java.lang.Long.hashCode(this.timeStamp)) * 31
                                       + (if (this.targetPos == null) 0 else this.targetPos.hashCode())
                                 )
                                 * 31
                              + java.lang.Double.hashCode(this.heightAboveGround)
                        )
                        * 31
                     + this.velocity.hashCode()
               )
               * 31
            + java.lang.Boolean.hashCode(this.shouldWorldRender)
         }

      public override operator fun equals(other: Any?): Boolean {
         label52@
         if (this === other) {
            return true
         } else {
            return other is ClientSyncedEntityHandler.ClientSyncedEntity
               && this.entity == (other as ClientSyncedEntityHandler.ClientSyncedEntity).entity
               && this.timeStamp == (other as ClientSyncedEntityHandler.ClientSyncedEntity).timeStamp
               && this.targetPos == (other as ClientSyncedEntityHandler.ClientSyncedEntity).targetPos
               && java.lang.Double.compare(this.heightAboveGround, (other as ClientSyncedEntityHandler.ClientSyncedEntity).heightAboveGround) == 0
               && this.velocity == (other as ClientSyncedEntityHandler.ClientSyncedEntity).velocity
               && this.shouldWorldRender == (other as ClientSyncedEntityHandler.ClientSyncedEntity).shouldWorldRender
            }
      }
   }

   public data class ClientSyncedPlayer(timeStamp: Long,
      uuid: UUID,
      pos: Vec3,
      name: String,
      onVehicle: Boolean,
      isDriver: Boolean,
      relation: String = "friendly",
      entityId: Int = -1
   ) {
      public final val timeStamp: Long
      public final val uuid: UUID
      public final val pos: Vec3
      public final val name: String
      public final val onVehicle: Boolean
      public final val isDriver: Boolean
      public final val relation: String
      public final val entityId: Int

      init {
         this.timeStamp = timeStamp
         this.uuid = uuid
         this.pos = pos
         this.name = name
         this.onVehicle = onVehicle
         this.isDriver = isDriver
         this.relation = relation
         this.entityId = entityId
      }

      public operator fun component1(): Long {
         return this.timeStamp
      }

      public operator fun component2(): UUID {
         return this.uuid
      }

      public operator fun component3(): Vec3 {
         return this.pos
      }

      public operator fun component4(): String {
         return this.name
      }

      public operator fun component5(): Boolean {
         return this.onVehicle
      }

      public operator fun component6(): Boolean {
         return this.isDriver
      }

      public operator fun component7(): String {
         return this.relation
      }

      public operator fun component8(): Int {
         return this.entityId
      }

      public fun copy(
         timeStamp: Long = this.timeStamp,
         uuid: UUID = this.uuid,
         pos: Vec3 = this.pos,
         name: String = this.name,
         onVehicle: Boolean = this.onVehicle,
         isDriver: Boolean = this.isDriver,
         relation: String = this.relation,
         entityId: Int = this.entityId
      ): com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedPlayer {
         return ClientSyncedEntityHandler.ClientSyncedPlayer(timeStamp, uuid, pos, name, onVehicle, isDriver, relation, entityId)
      }

      public override fun toString(): String {
         return "ClientSyncedPlayer(timeStamp=${this.timeStamp}, uuid=${this.uuid}, pos=${this.pos}, name=${this.name}, onVehicle=${this.onVehicle}, isDriver=${this.isDriver}, relation=${this.relation}, entityId=${this.entityId})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             ((java.lang.Long.hashCode(this.timeStamp) * 31 + this.uuid.hashCode()) * 31 + this.pos.hashCode()) * 31
                                                + this.name.hashCode()
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.onVehicle)
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.isDriver)
                        )
                        * 31
                     + this.relation.hashCode()
               )
               * 31
            + Integer.hashCode(this.entityId)
         }

      public override operator fun equals(other: Any?): Boolean {
         label64@
         if (this === other) {
            return true
         } else {
            return other is ClientSyncedEntityHandler.ClientSyncedPlayer
               && this.timeStamp == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).timeStamp
               && this.uuid == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).uuid
               && this.pos == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).pos
               && this.name == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).name
               && this.onVehicle == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).onVehicle
               && this.isDriver == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).isDriver
               && this.relation == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).relation
               && this.entityId == (other as ClientSyncedEntityHandler.ClientSyncedPlayer).entityId
            }
      }
   }

   public data class SyncedKey(dim: ResourceLocation, id: Int) {
      public final val dim: ResourceLocation
      public final val id: Int

      init {
         this.dim = dim
         this.id = id
      }

      public operator fun component1(): ResourceLocation {
         return this.dim
      }

      public operator fun component2(): Int {
         return this.id
      }

      public fun copy(dim: ResourceLocation = this.dim, id: Int = this.id): com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedKey {
         return ClientSyncedEntityHandler.SyncedKey(dim, id)
      }

      public override fun toString(): String {
         return "SyncedKey(dim=${this.dim}, id=${this.id})"
      }

      public override fun hashCode(): Int {
         return this.dim.hashCode() * 31 + Integer.hashCode(this.id)
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is ClientSyncedEntityHandler.SyncedKey
               && this.dim == (other as ClientSyncedEntityHandler.SyncedKey).dim
               && this.id == (other as ClientSyncedEntityHandler.SyncedKey).id
            }
      }
   }

   public data class SyncedPlayerKey(dim: ResourceLocation, uuid: UUID) {
      public final val dim: ResourceLocation
      public final val uuid: UUID

      init {
         this.dim = dim
         this.uuid = uuid
      }

      public operator fun component1(): ResourceLocation {
         return this.dim
      }

      public operator fun component2(): UUID {
         return this.uuid
      }

      public fun copy(dim: ResourceLocation = this.dim, uuid: UUID = this.uuid): com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedPlayerKey {
         return ClientSyncedEntityHandler.SyncedPlayerKey(dim, uuid)
      }

      public override fun toString(): String {
         return "SyncedPlayerKey(dim=${this.dim}, uuid=${this.uuid})"
      }

      public override fun hashCode(): Int {
         return this.dim.hashCode() * 31 + this.uuid.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is ClientSyncedEntityHandler.SyncedPlayerKey
               && this.dim == (other as ClientSyncedEntityHandler.SyncedPlayerKey).dim
               && this.uuid == (other as ClientSyncedEntityHandler.SyncedPlayerKey).uuid
            }
      }
   }

   public data class SyncedRadar(pos: Vec3,
      radius: Double,
      sweepAngle: Double,
      yRot: Double,
      ownerName: String,
      showIcon: Boolean,
      sourceId: String,
      timeStamp: Long
   ) {
      public final val pos: Vec3
      public final val radius: Double
      public final val sweepAngle: Double
      public final val yRot: Double
      public final val ownerName: String
      public final val showIcon: Boolean
      public final val sourceId: String
      public final val timeStamp: Long

      init {
         this.pos = pos
         this.radius = radius
         this.sweepAngle = sweepAngle
         this.yRot = yRot
         this.ownerName = ownerName
         this.showIcon = showIcon
         this.sourceId = sourceId
         this.timeStamp = timeStamp
      }

      public operator fun component1(): Vec3 {
         return this.pos
      }

      public operator fun component2(): Double {
         return this.radius
      }

      public operator fun component3(): Double {
         return this.sweepAngle
      }

      public operator fun component4(): Double {
         return this.yRot
      }

      public operator fun component5(): String {
         return this.ownerName
      }

      public operator fun component6(): Boolean {
         return this.showIcon
      }

      public operator fun component7(): String {
         return this.sourceId
      }

      public operator fun component8(): Long {
         return this.timeStamp
      }

      public fun copy(
         pos: Vec3 = this.pos,
         radius: Double = this.radius,
         sweepAngle: Double = this.sweepAngle,
         yRot: Double = this.yRot,
         ownerName: String = this.ownerName,
         showIcon: Boolean = this.showIcon,
         sourceId: String = this.sourceId,
         timeStamp: Long = this.timeStamp
      ): com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.SyncedRadar {
         return ClientSyncedEntityHandler.SyncedRadar(pos, radius, sweepAngle, yRot, ownerName, showIcon, sourceId, timeStamp)
      }

      public override fun toString(): String {
         return "SyncedRadar(pos=${this.pos}, radius=${this.radius}, sweepAngle=${this.sweepAngle}, yRot=${this.yRot}, ownerName=${this.ownerName}, showIcon=${this.showIcon}, sourceId=${this.sourceId}, timeStamp=${this.timeStamp})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (this.pos.hashCode() * 31 + java.lang.Double.hashCode(this.radius)) * 31
                                                         + java.lang.Double.hashCode(this.sweepAngle)
                                                   )
                                                   * 31
                                                + java.lang.Double.hashCode(this.yRot)
                                          )
                                          * 31
                                       + this.ownerName.hashCode()
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.showIcon)
                        )
                        * 31
                     + this.sourceId.hashCode()
               )
               * 31
            + java.lang.Long.hashCode(this.timeStamp)
         }

      public override operator fun equals(other: Any?): Boolean {
         label64@
         if (this === other) {
            return true
         } else {
            return other is ClientSyncedEntityHandler.SyncedRadar
               && this.pos == (other as ClientSyncedEntityHandler.SyncedRadar).pos
               && java.lang.Double.compare(this.radius, (other as ClientSyncedEntityHandler.SyncedRadar).radius) == 0
               && java.lang.Double.compare(this.sweepAngle, (other as ClientSyncedEntityHandler.SyncedRadar).sweepAngle) == 0
               && java.lang.Double.compare(this.yRot, (other as ClientSyncedEntityHandler.SyncedRadar).yRot) == 0
               && this.ownerName == (other as ClientSyncedEntityHandler.SyncedRadar).ownerName
               && this.showIcon == (other as ClientSyncedEntityHandler.SyncedRadar).showIcon
               && this.sourceId == (other as ClientSyncedEntityHandler.SyncedRadar).sourceId
               && this.timeStamp == (other as ClientSyncedEntityHandler.SyncedRadar).timeStamp
            }
      }
   }
}
