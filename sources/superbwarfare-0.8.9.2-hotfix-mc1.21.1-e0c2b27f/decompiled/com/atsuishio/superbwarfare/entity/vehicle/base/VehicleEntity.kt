package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.annotation.ExcludeBvrSync
import com.atsuishio.superbwarfare.capability.energy.SyncedEntityEnergyStorage
import com.atsuishio.superbwarfare.capability.energy.VehicleEnergyStorage
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.client.lighting.VehicleLightingHandler
import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.compat.sable.SableCompatHandler
import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.DataLoader
import com.atsuishio.superbwarfare.data.ObjectToList
import com.atsuishio.superbwarfare.data.StringOrVec3
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.VehicleData
import com.atsuishio.superbwarfare.data.vehicle.VehiclePropertyModifier
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.DismountInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleContainerType
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.IBvrSyncableEntity
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter
import com.atsuishio.superbwarfare.entity.vehicle.BasicGeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.entity.vehicle.Tom6Entity
import com.atsuishio.superbwarfare.entity.vehicle.VehicleModelEntry
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleClientUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleDestroyUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEffectUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleLootUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMiscUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleWeaponUtils
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.event.GunEventHandler
import com.atsuishio.superbwarfare.init.ModCriteriaTriggers
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler
import com.atsuishio.superbwarfare.inventory.menu.HugeVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.LargeVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.MediumVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.MiniVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.SmallVehicleContainerMenu
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.atsuishio.superbwarfare.item.misc.VehicleKeyItem
import com.atsuishio.superbwarfare.mixins.EntityOnGroundAccessor
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.network.message.receive.ClientVehicleItemMessage
import com.atsuishio.superbwarfare.network.message.receive.EntityRelationSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.VehicleShootClientMessage
import com.atsuishio.superbwarfare.resource.model.VehicleLODModelReloadListener
import com.atsuishio.superbwarfare.resource.model.VehicleModelReloadListener
import com.atsuishio.superbwarfare.resource.vehicle.VehicleModelPojo
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.tools.BvrSyncExclusion
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandler
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.JsonUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.ProjectileCalculator
import com.atsuishio.superbwarfare.tools.RadarScanner
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.ServerSyncedEntityHandler
import com.atsuishio.superbwarfare.tools.SoundTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.google.common.collect.ImmutableList
import com.google.common.collect.UnmodifiableIterator
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.mojang.math.Axis
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import java.util.function.BiConsumer
import java.util.function.BiPredicate
import java.util.function.Consumer
import java.util.function.Function
import java.util.stream.Stream
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import net.minecraft.ChatFormatting
import net.minecraft.client.CameraType
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.NonNullList
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntArrayTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.TicketType
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.ContainerHelper
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.HasCustomInventoryScreen
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.Entity.MoveFunction
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.entity.vehicle.DismountHelper
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.NameTagItem
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.CollisionGetter
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.scores.PlayerTeam
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.common.util.FakePlayer
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Nullable
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector3f
import org.joml.Vector4d

@SourceDebugExtension(["SMAP\nVehicleEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 5 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,5380:1\n774#2:5381\n865#2,2:5382\n1869#2,2:5385\n1869#2:5387\n1870#2:5392\n1869#2:5393\n1870#2:5398\n1869#2:5399\n1870#2:5407\n1869#2,2:5408\n1617#2,9:5410\n1869#2:5419\n1870#2:5421\n1626#2:5422\n295#2,2:5423\n295#2,2:5425\n1617#2,9:5427\n1869#2:5436\n1870#2:5438\n1626#2:5439\n1#3:5384\n1#3:5420\n1#3:5437\n11591#4:5388\n11926#4,3:5389\n11581#4:5394\n11916#4,3:5395\n382#5,7:5400\n*S KotlinDebug\n*F\n+ 1 VehicleEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity\n*L\n710#1:5381\n710#1:5382,2\n919#1:5385,2\n1642#1:5387\n1642#1:5392\n1755#1:5393\n1755#1:5398\n3010#1:5399\n3010#1:5407\n3190#1:5408,2\n4875#1:5410,9\n4875#1:5419\n4875#1:5421\n4875#1:5422\n5007#1:5423,2\n5017#1:5425,2\n141#1:5427,9\n141#1:5436\n141#1:5438\n141#1:5439\n4875#1:5420\n141#1:5437\n1645#1:5388\n1645#1:5389,3\n1756#1:5394\n1756#1:5395,3\n3012#1:5400,7\n*E\n"])
public open class VehicleEntity(pEntityType: EntityType<*>, pLevel: Level) : Entity(pEntityType, pLevel),
   VehiclePropertyModifier,
   HasCustomInventoryScreen,
   OBBEntity,
   BasicGeoVehicleEntity,
   IBvrSyncableEntity,
   IEntityWithComplexSpawn {
   public final val anim: VehicleAnimationInstance<VehicleEntity>?

   private final val modelEntriesValue: List<VehicleModelEntry>
      private final get() {
         return this.modelEntriesValue$delegate.getValue() as MutableList<VehicleModelEntry>
      }


   private final var cachedEnvRate: Double
   private final var envRateCachedTick: Int
   private final var cachedCreativeAmmoBox: Boolean
   private final var creativeAmmoBoxCacheTick: Int
   private final var gunDataMapCache: Map<String, GunData>?
   private final var gunDataMapWeaponKeys: Set<String>?
   private final var inventoryDirty: Boolean
   private final var obbCache: MutableList<OBB>?
   private final var combinedAabbCache: AABB?
   private final var combinedAabbCacheTick: Int

   @JvmField
   @NotNull
   internal final var blockCollisionCoords: DoubleArray
      private set

   @JvmField
   internal final var blockCollisionCount: Int
      private set

   @JvmField
   internal final var blockCollisionCacheTick: Int
      private set

   @JvmField
   @Nullable
   internal final var vehicleDataStrong: VehicleData?
      private set

   private final var cachedObbOnGround: Boolean
   private final var obbOnGroundCacheTick: Int

   public open var obb: List<OBBInfo>
      protected open set(value) {
         this.obb = var1
      }


   public open var engineInfo: EngineInfo?
      internal final set

   protected final var interpolationSteps: Int
      internal set

   protected final var xO: Double
      internal set

   protected final var yO: Double
      internal set

   protected final var zO: Double
      internal set

   public open var roll: Float
      internal final set

   public open var prevRoll: Float
      internal final set

   public open var repairCoolDown: Int
      internal final set

   public open var hurtWarnCoolDown: Int
      internal final set

   public open var crash: Boolean
      internal final set

   public open var turretYRot: Float
      internal final set

   public open var turretXRot: Float
      internal final set

   public open var turretYRotO: Float
      internal final set

   public open var turretXRotO: Float
      internal final set

   public open var turretYRotLock: Float
      internal final set

   public open var gunYRot: Float
      internal final set

   public open var gunXRot: Float
      internal final set

   public open var gunYRotO: Float
      internal final set

   public open var gunXRotO: Float
      internal final set

   protected final var noPassengerTime: Int
      internal set

   public final var damageDebugResultReceiver: Player?
      internal set

   public open var lastTickSpeed: Double
      internal final set

   public open var lastTickVerticalSpeed: Double
      internal final set

   public open var collisionCoolDown: Int
      internal final set

   private final var wasEngineRunning: Boolean
   private final var wasHornWorking: Boolean
   private final var wasStuka: Boolean
   private final var wasHeliCrash: Boolean
   private final var wasVehicleSkip: Boolean
   private final val weaponFiringState: MutableMap<String, Boolean>

   public open var targetSpeed: Double
      internal final set

   public open var rudderRot: Float
      internal final set

   public open var rudderRotO: Float
      internal final set

   public open var leftWheelRot: Float
      internal final set

   public open var rightWheelRot: Float
      internal final set

   public open var leftWheelRotO: Float
      internal final set

   public open var rightWheelRotO: Float
      internal final set

   public open var leftTrackO: Float
      internal final set

   public open var rightTrackO: Float
      internal final set

   public open var leftTrack: Float
      internal final set

   public open var rightTrack: Float
      internal final set

   public open var recoilShake: Double
      internal final set

   public open var recoilShakeO: Double
      internal final set

   public open var flap1LRot: Float
      internal final set

   public open var flap1LRotO: Float
      internal final set

   public open var flap1RRot: Float
      internal final set

   public open var flap1RRotO: Float
      internal final set

   public open var flap1L2Rot: Float
      internal final set

   public open var flap1L2RotO: Float
      internal final set

   public open var flap1R2Rot: Float
      internal final set

   public open var flap1R2RotO: Float
      internal final set

   public open var flap2LRot: Float
      internal final set

   public open var flap2LRotO: Float
      internal final set

   public open var flap2RRot: Float
      internal final set

   public open var flap2RRotO: Float
      internal final set

   public open var flap3Rot: Float
      internal final set

   public open var flap3RotO: Float
      internal final set

   public open var gearRot: Float
      internal final set

   public open var engineStart: Boolean
      internal final set

   public open var engineStartOver: Boolean
      internal final set

   public open var holdTick: Int
      internal final set

   public open var holdPowerTick: Int
      internal final set

   public open var liftSpeed: Float
      internal final set

   public open var destroyRot: Float
      internal final set

   public open var jumpCoolDown: Int
      internal final set

   public open var deltaMovementO: Vec3
      internal final set

   public open var positionO: Vec3
      internal final set

   public open var absoluteSpeed: Double
      internal final set

   public open var absoluteSpeedO: Double
      internal final set

   public open var absoluteSpeedLerp: Double
      internal final set

   public final var pitchAngle: Float
      internal set

   public final var pitchVelocity: Float
      internal set

   public final var prevPitchAngle: Float
      internal set

   public final var rollAngle: Float
      internal set

   public final var rollVelocity: Float
      internal set

   public final var prevRollAngle: Float
      internal set

   public final var prevMotion: Vec3?
      internal set

   public final var fakePitchO: Float
      internal set

   public final var fakeRollO: Float
      internal set

   public final var fakePitch: Float
      internal set

   public final var fakeRoll: Float
      internal set

   public final var wasGearUp: Boolean
      internal set

   public open var lastDamageSource: DamageSource?
      public open get() {
         if (this.level().getGameTime() - this.lastDamageStamp > 40L) {
            this.lastDamageSource = null
         }

         return this.lastDamageSource
      }

      internal final set

   public open var lastDamageStamp: Long
      internal final set

   public final val inventory: VehicleContainerHandler

   public open var maxStackSize: Int
      internal final set

   private final val orderedPassengers: MutableList<Entity?>

   public open var entityIndexOverride: Function<Entity, Int>?
      internal final set

   private final var energyStorage: IEnergyStorage?

   public final var isInitialized: Boolean
      protected final set(value) {
         this.isInitialized = var1
      }


   protected final var positionTransform: HashMap<String, Function<Float, Matrix4d>>
      internal set

   protected final var vectorTransform: HashMap<String, Function<Float, Vec3>>
      internal set

   protected final var rotationTransform: HashMap<String, Function<Float, Quaterniond>>
      internal set

   public open var propellerRotO: Float
      internal final set

   init {
      this.anim = if (pLevel.isClientSide) VehicleAnimationInstance.Companion.create(this) else null
      this.modelEntriesValue$delegate = LazyKt.lazy(
         lambda_2@{ 
            if (!`this$0`.level().isClientSide) {
               return@lambda_2 CollectionsKt.emptyList()
            } else {
               val `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = VehicleResource.Companion.compute(`this$0`).getModels()
               val `destination$iv$iv`: java.util.Collection = ArrayList()

               for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
                  val pojo: VehicleModelPojo = `element$iv$iv$iv` as VehicleModelPojo
                  val var10000: Any
                  if ((`element$iv$iv$iv` as VehicleModelPojo).model == null) {
                     var10000 = null
                  } else if (pojo.texture == null) {
                     var10000 = null
                  } else {
                     val texture: ResourceLocation = pojo.texture
                     val distance: Int = pojo.distance
                     val bakedModel: BakedBedrockModel = if (pojo.distance > 0)
                        VehicleLODModelReloadListener.INSTANCE.getModel(pojo.model)
                        else
                        VehicleModelReloadListener.INSTANCE.getModel(pojo.model)
                        var10000 = if (bakedModel != null)
                        VehicleModelEntry(VehicleModelInstance(bakedModel), texture, pojo.emissiveTexture, distance)
                        else
                        null
                     }

                  if (var10000 != null) {
                     `destination$iv$iv`.add(var10000)
                  }
               }

               return@lambda_2 `destination$iv$iv` as java.util.List
            }
         }
      )
      this.cachedEnvRate = 1.0
      this.envRateCachedTick = -4
      this.creativeAmmoBoxCacheTick = Integer.MIN_VALUE
      this.combinedAabbCacheTick = -1
      this.blockCollisionCoords = DoubleArray(0)
      this.blockCollisionCacheTick = -1
      this.obbOnGroundCacheTick = Integer.MIN_VALUE
      this.obb = CollectionsKt.emptyList()
      this.repairCoolDown = this.maxRepairCoolDown()
      this.weaponFiringState = LinkedHashMap<>()
      var var10001: Vec3 = this.getDeltaMovement()
      this.deltaMovementO = var10001
      var10001 = Vec3.ZERO
      this.positionO = var10001
      this.inventory = VehicleContainerHandler(102, this)
      this.maxStackSize = 64
      this.orderedPassengers = this.generatePassengersList()
      this.positionTransform = HashMap<>()
      this.vectorTransform = HashMap<>()
      this.rotationTransform = HashMap<>()
      this.registerTransforms()
      this.initOBB()
      if (this.hasEnergyStorage()) {
         this.energyStorage = VehicleEnergyStorage(this) as IEnergyStorage
      }

      this.isInitialized = true
      this.health = this.getMaxHealth()
   }

   public override fun getAnimationInstance(): VehicleAnimationInstance<VehicleEntity>? {
      return this.anim
   }

   public override fun getModelEntries(): List<VehicleModelEntry> {
      return this.modelEntriesValue
   }

   public open var gunDataMap: Map<String, GunData>
      public open get() {
         if (this.gunDataMapCache != null && this.gunDataMapWeaponKeys != null) {
            val var10000: java.util.Map = this.gunDataMapCache
            return var10000
         } else {
            val weapons: java.util.Map = this.computed().weapons()
            val rawMap: java.util.Map = this.entityData.get(GUN_DATA_MAP) as java.util.Map
            val newMap: LinkedHashMap = LinkedHashMap()

            for (kv in weapons.entrySet()) {
               val existing: GunData = rawMap.get(kv.getKey()) as GunData
               if (existing != null) {
                  existing.updateDefaultDataSupplier({ 
                     `$kv`.getValue() as DefaultGunData
                  })
                  newMap.put(kv.getKey(), existing)
               } else {
                  newMap.put(kv.getKey(), GunData.Companion.from(ItemStack(ModItems.VEHICLE_GUN.get() as ItemLike), { 
                     `$kv`.getValue() as DefaultGunData
                  }))
               }
            }

            this.gunDataMapCache = newMap
            this.gunDataMapWeaponKeys = weapons.keySet()
            return newMap
         }
      }

      public open set(value) {
         this.entityData.set(GUN_DATA_MAP, MapsKt.toMap(value))
         this.gunDataMapCache = null
         this.gunDataMapWeaponKeys = null
      }


   public open fun getSeat(seatIndex: Int): SeatInfo? {
      return CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
   }

   public open fun getSeat(passenger: Entity?): SeatInfo? {
      return this.getSeat(this.getSeatIndex(passenger))
   }

   public open fun getGunData(seatIndex: Int): GunData? {
      val var10002: Int = CollectionsKt.getOrNull(this.selectedWeapon, seatIndex) as Int
      return if (var10002 != null) this.getGunData(seatIndex, var10002) else null
   }

   public open fun getGunData(seatIndex: Int, weaponIndex: Int): GunData? {
      val var10000: SeatInfo = this.getSeat(seatIndex)
      label16@
      if (var10000 == null) {
         return null
      } else {
         val var5: java.lang.String = CollectionsKt.getOrNull(var10000.weapons(), weaponIndex) as java.lang.String
         return if (var5 == null) null else this.getGunData(var5)
      }
   }

   public open fun getGunData(passenger: Entity?, weaponIndex: Int): GunData? {
      return this.getGunData(this.getSeatIndex(passenger), weaponIndex)
   }

   public open fun getGunData(passenger: Entity?): GunData? {
      return this.getGunData(passenger, this.getSelectedWeapon(this.getSeatIndex(passenger)))
   }

   public open fun getGunData(name: String): GunData? {
      return this.gunDataMap.get(name)
   }

   public open fun getGunName(seatIndex: Int): String? {
      if (seatIndex < 0) {
         return null
      } else {
         val var10000: SeatInfo = this.getSeat(seatIndex)
         if (var10000 == null) {
            return null
         } else {
            val var5: Int = CollectionsKt.getOrNull(this.selectedWeapon, seatIndex) as Int
            if (var5 != null) {
               val weaponIndex: Int = var5
               if (weaponIndex < 0) {
                  return null
               } else {
                  return if (weaponIndex >= var10000.weapons().size()) null else this.getGunName(seatIndex, weaponIndex)
               }
            } else {
               return null
            }
         }
      }
   }

   public open fun getGunName(seatIndex: Int, weaponIndex: Int): String? {
      val var10000: SeatInfo = this.getSeat(seatIndex)
      if (var10000 != null) {
         val var3: java.util.List = var10000.weapons()
         if (var3 != null) {
            return CollectionsKt.getOrNull(var3, weaponIndex) as java.lang.String
         }
      }

      return null
   }

   public open fun modifyGunData(seatIndex: Int, weaponIndex: Int, consumer: Consumer<GunData>) {
      this.modifyGunData(this.getGunName(seatIndex, weaponIndex), consumer)
   }

   public open fun modifyGunData(seatIndex: Int, consumer: Consumer<GunData>) {
      this.modifyGunData(this.getGunName(seatIndex), consumer)
   }

   public open fun modifyGunData(name: String?, consumer: Consumer<GunData>) {
      if (name != null) {
         val map: java.util.Map = this.gunDataMap
         val var10000: GunData = map.get(name) as GunData
         if (var10000 != null) {
            consumer.accept(var10000)
            var10000.save()
            this.entityData.set(GUN_DATA_MAP, map, true)
         }
      }
   }

   public open var loiterParams: Quaternionf
      public open get() {
         return EntityUtilKt.getValue(LOITER_PARAMS, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LOITER_PARAMS, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getLoiterParams$delegate`(var0: VehicleEntity) {
      LOITER_PARAMS
   }

   public open var loiterActive: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LOITER_ACTIVE, this, $$delegatedProperties[1])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LOITER_ACTIVE, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getLoiterActive$delegate`(var0: VehicleEntity) {
      LOITER_ACTIVE
   }

   public final var loiterCenterX: Double
      public final get() {
         return this.loiterParams.x()
      }

      public final set(v) {
         this.loiterParams = Quaternionf((float)v, this.loiterParams.y(), this.loiterParams.z(), this.loiterParams.w())
      }


   public final var loiterCenterY: Double
      public final get() {
         return this.loiterParams.y()
      }

      public final set(v) {
         this.loiterParams = Quaternionf(this.loiterParams.x(), (float)v, this.loiterParams.z(), this.loiterParams.w())
      }


   public final var loiterCenterZ: Double
      public final get() {
         return this.loiterParams.z()
      }

      public final set(v) {
         this.loiterParams = Quaternionf(this.loiterParams.x(), this.loiterParams.y(), (float)v, this.loiterParams.w())
      }


   public final var loiterRadius: Double
      public final get() {
         return this.loiterParams.w()
      }

      public final set(v) {
         this.loiterParams = Quaternionf(this.loiterParams.x(), this.loiterParams.y(), this.loiterParams.z(), (float)v)
      }


   public open var liftOffset: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(LIFT_OFFSET, this, $$delegatedProperties[2]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LIFT_OFFSET, this, $$delegatedProperties[2], var1)
      }


   @JvmStatic
   fun `getLiftOffset$delegate`(var0: VehicleEntity) {
      LIFT_OFFSET
   }

   private fun initOBB() {
      this.obbCache = null
      this.invalidateAABBCache()
      this.obb = CollectionsKt.toList((this.data().getDefault().copy() as DefaultVehicleData).obb)
   }

   public open fun onSyncedDataUpdated(key: EntityDataAccessor<*>) {
      super.onSyncedDataUpdated(key)
      if (key == OVERRIDE) {
         this.data().update()
      }

      if (key == GUN_DATA_MAP) {
         this.gunDataMapCache = null
         this.gunDataMapWeaponKeys = null
      }

      if (key == IS_WRECK && this.isWreck && this.level().isClientSide && this.tickCount > 1) {
         VehicleLightingHandler.emitVehicleExplosionLight$default(this, 0.0F, 2, null)
      }
   }

   public open fun processInput(keys: Short) {
      this.leftInputDown = (keys and 1) > 0
      this.rightInputDown = (keys and 2) > 0
      this.forwardInputDown = (keys and 4) > 0
      this.backInputDown = (keys and 8) > 0
      this.upInputDown = (keys and 16) > 0
      this.downInputDown = (keys and 32) > 0
      this.decoyInputDown = (keys and 64) > 0
      this.fireInputDown = (keys and 128) > 0
      this.sprintInputDown = (keys and 256) > 0
   }

   public open var forwardInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(FORWARD_INPUT_DOWN, this, $$delegatedProperties[3])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(FORWARD_INPUT_DOWN, this, $$delegatedProperties[3], var1)
      }


   @JvmStatic
   fun `forwardInputDown$delegate`(var0: VehicleEntity) {
      FORWARD_INPUT_DOWN
   }

   public open var backInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(BACK_INPUT_DOWN, this, $$delegatedProperties[4])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(BACK_INPUT_DOWN, this, $$delegatedProperties[4], var1)
      }


   @JvmStatic
   fun `backInputDown$delegate`(var0: VehicleEntity) {
      BACK_INPUT_DOWN
   }

   public open var leftInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LEFT_INPUT_DOWN, this, $$delegatedProperties[5])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LEFT_INPUT_DOWN, this, $$delegatedProperties[5], var1)
      }


   @JvmStatic
   fun `leftInputDown$delegate`(var0: VehicleEntity) {
      LEFT_INPUT_DOWN
   }

   public open var rightInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(RIGHT_INPUT_DOWN, this, $$delegatedProperties[6])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(RIGHT_INPUT_DOWN, this, $$delegatedProperties[6], var1)
      }


   @JvmStatic
   fun `rightInputDown$delegate`(var0: VehicleEntity) {
      RIGHT_INPUT_DOWN
   }

   public open var upInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(UP_INPUT_DOWN, this, $$delegatedProperties[7])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(UP_INPUT_DOWN, this, $$delegatedProperties[7], var1)
      }


   @JvmStatic
   fun `upInputDown$delegate`(var0: VehicleEntity) {
      UP_INPUT_DOWN
   }

   public open var downInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(DOWN_INPUT_DOWN, this, $$delegatedProperties[8])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DOWN_INPUT_DOWN, this, $$delegatedProperties[8], var1)
      }


   @JvmStatic
   fun `downInputDown$delegate`(var0: VehicleEntity) {
      DOWN_INPUT_DOWN
   }

   public open var fireInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(FIRE_INPUT_DOWN, this, $$delegatedProperties[9])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(FIRE_INPUT_DOWN, this, $$delegatedProperties[9], var1)
      }


   @JvmStatic
   fun `fireInputDown$delegate`(var0: VehicleEntity) {
      FIRE_INPUT_DOWN
   }

   public open var decoyInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(DECOY_INPUT_DOWN, this, $$delegatedProperties[10])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DECOY_INPUT_DOWN, this, $$delegatedProperties[10], var1)
      }


   @JvmStatic
   fun `decoyInputDown$delegate`(var0: VehicleEntity) {
      DECOY_INPUT_DOWN
   }

   public open var sprintInputDown: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(SPRINT_INPUT_DOWN, this, $$delegatedProperties[11])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SPRINT_INPUT_DOWN, this, $$delegatedProperties[11], var1)
      }


   @JvmStatic
   fun `sprintInputDown$delegate`(var0: VehicleEntity) {
      SPRINT_INPUT_DOWN
   }

   public open fun mouseInput(x: Double, y: Double) {
      this.mouseMoveSpeedX = (float)x
      this.mouseMoveSpeedY = (float)y
   }

   public open var mouseMoveSpeedX: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(MOUSE_SPEED_X, this, $$delegatedProperties[12]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(MOUSE_SPEED_X, this, $$delegatedProperties[12], var1)
      }


   @JvmStatic
   fun `getMouseMoveSpeedX$delegate`(var0: VehicleEntity) {
      MOUSE_SPEED_X
   }

   public open var mouseMoveSpeedY: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(MOUSE_SPEED_Y, this, $$delegatedProperties[13]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(MOUSE_SPEED_Y, this, $$delegatedProperties[13], var1)
      }


   @JvmStatic
   fun `getMouseMoveSpeedY$delegate`(var0: VehicleEntity) {
      MOUSE_SPEED_Y
   }

   public open var locked: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LOCKED, this, $$delegatedProperties[14])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LOCKED, this, $$delegatedProperties[14], var1)
      }


   @JvmStatic
   fun `getLocked$delegate`(var0: VehicleEntity) {
      LOCKED
   }

   public open fun getItems(): NonNullList<ItemStack> {
      return this.inventory.getItems()
   }

   protected fun resizeItems() {
      val newSize: Int = this.getContainerSize()
      val oldSize: Int = this.inventory.getSlots()
      if (newSize != oldSize) {
         val oldStacks: NonNullList = NonNullList.withSize(oldSize, ItemStack.EMPTY)

         repeat(oldSize) { i ->
            oldStacks.set(i, this.inventory.getStackInSlot(i))
         }

         this.inventory.setSize(newSize)
         var var6: Int = 0

         for (stack in Math.min(oldSize, newSize)..var6) {
            this.inventory.setStackInSlot(var6, oldStacks.get(var6) as ItemStack)
         }

         if (newSize < oldSize) {
            for (ix in newSize..oldSize) {
               val var10000: Any = oldStacks.get(ix)
               val var8: ItemStack = var10000 as ItemStack
               if (!(var10000 as ItemStack).isEmpty()) {
                  this.spawnAtLocation(var8, 0.5F)
               }
            }
         }
      }
   }

   public open fun getContainerSize(): Int {
      return this.computed().vehicleContainerType.size
   }

   public fun getItem(slot: Int): ItemStack {
      if (this.hasContainer() && slot < this.getContainerSize() && slot >= 0) {
         val var2: ItemStack = this.inventory.getStackInSlot(slot)
         return var2
      } else {
         val var10000: ItemStack = ItemStack.EMPTY
         return var10000
      }
   }

   public fun removeItem(slot: Int, pAmount: Int): ItemStack {
      if (this.hasContainer() && slot < this.getContainerSize() && slot >= 0) {
         val var3: ItemStack = this.inventory.extractItem(slot, pAmount, false)
         return var3
      } else {
         val var10000: ItemStack = ItemStack.EMPTY
         return var10000
      }
   }

   public fun setItem(slot: Int, pStack: ItemStack) {
      if (this.hasContainer() && slot < this.getContainerSize() && slot >= 0) {
         val limit: Int = Math.min(this.maxStackSize, pStack.getMaxStackSize())
         if (!pStack.isEmpty() && pStack.getCount() > limit) {
            Mod.LOGGER.warn("try inserting ItemStack {} exceeding the maximum stack size: {}, clamped to {}", pStack.getItem(), limit, limit)
            pStack.setCount(limit)
         }

         this.inventory.setStackInSlot(slot, pStack)
      }
   }

   public open fun setChanged() {
      if (!this.level().isClientSide) {
         this.inventoryDirty = true
         val var10000: Entity = this
         val var10003: Int = this.getId()
         val var10004: CompoundTag = this.inventory.serializeNBT(this.level().registryAccess() as Provider)
         MinecraftUtil.sendPacketToTrackingThis(var10000, ClientVehicleItemMessage(var10003, var10004 as Tag))
      }
   }

   public fun clearContent() {
      this.inventory.clear()
   }

   public open fun hasContainer(): Boolean {
      return this.getContainerSize() > 0
   }

   public open fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
      if (this.hasContainer() && slot < this.getContainerSize() && slot >= 0) {
         val currentStack: ItemStack = this.inventory.getStackInSlot(slot)
         if (!currentStack.isEmpty() && currentStack.getItem() != stack.getItem()) {
            return false
         } else {
            val combinedCount: Int = currentStack.getCount() + stack.getCount()
            return combinedCount <= this.maxStackSize && combinedCount <= stack.getMaxStackSize()
         }
      } else {
         return false
      }
   }

   public fun canTakeItem(slot: Int): Boolean {
      return this.hasContainer() && 0 <= slot && slot < this.getContainerSize()
   }

   public open fun remove(reason: RemovalReason) {
      if (!this.level().isClientSide) {
         ServerSyncedEntityHandler.unregister(this)
      }

      if (!this.level().isClientSide && reason != RemovalReason.DISCARDED && reason != RemovalReason.UNLOADED_WITH_PLAYER) {
         var i: Int = 0

         for (var3 in this.inventory.getSlots()..i) {
            val stack: ItemStack = this.inventory.getStackInSlot(i)
            if (!stack.isEmpty()) {
               this.spawnAtLocation(stack, 0.5F)
            }
         }
      }

      this.clearTowingInfo()
      this.vehicleDataStrong = null
      super.remove(reason)
   }

   public open fun clearTowingInfo() {
      if (!this.level().isClientSide) {
         for (uuid in CollectionsKt.toList(this.towingUUIDs)) {
            val var10000: Level = this.level()
            val tower: Entity = EntityFindUtil.findEntity(var10000, uuid)
            if (tower is VehicleEntity) {
               (tower as VehicleEntity).towedByUUID = ""
            } else {
               if (tower != null) {
                  val var16: CompoundTag = tower.getPersistentData()
                  if (var16 != null) {
                     var16.remove("TowedByUUID")
                  }
               }

               if (tower != null) {
                  val var17: CompoundTag = tower.getPersistentData()
                  if (var17 != null) {
                     var17.remove("TowedByShuttle")
                  }
               }
            }
         }

         this.towingUUIDs = ArrayList<>() as java.util.List
         val var18: VehicleEntity = this.towedByEntity
         if (var18 != null) {
            val `$this$filterTo$iv$iv`: java.lang.Iterable = var18.towingUUIDs
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
               if (!(`element$iv$iv` as java.lang.String == this.stringUUID)) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            var18.towingUUIDs = CollectionsKt.toMutableList(`destination$iv$iv` as java.util.List)
         }

         this.towedByUUID = ""
      }
   }

   public open fun openCustomInventoryScreen(player: Player) {
      if (player is ServerPlayer) {
         this.openMenu(player)
      }
   }

   public open fun hasMenu(): Boolean {
      return this.computed().vehicleContainerType.hasMenu()
   }

   public open fun openMenu(player: Player) {
      if (player is ServerPlayer) {
         (player as ServerPlayer).openMenu(SimpleMenuProvider({ containerId: Int, inv: Inventory, player: Player ->
            `this$0`.createMenu(containerId, inv, player)
         }, Component.translatable(this.getType().getDescriptionId()) as Component) as MenuProvider, { buf: RegistryFriendlyByteBuf ->
            buf.writeInt(`this$0`.getId())
         })
      }
   }

   public open fun createMenu(pContainerId: Int, pPlayerInventory: Inventory, pPlayer: Player): AbstractContainerMenu? {
      if (!pPlayer.isSpectator() && this.hasMenu()) {
         val type: VehicleContainerType = this.computed().vehicleContainerType
         if (!type.hasMenu()) {
            return null
         } else {
            var var10000: AbstractContainerMenu
            when (VehicleEntity.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
               1 -> var10000 = MiniVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
               2 -> var10000 = SmallVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
               3 -> var10000 = MediumVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
               4 -> var10000 = LargeVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
               5 -> var10000 = HugeVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
               else -> var10000 = null
            }

            return var10000
         }
      } else {
         return null
      }
   }

   private fun generatePassengersList(): MutableList<Entity?> {
      val var1: Int = this.maxPassengers
      val var2: ArrayList = ArrayList(var1)

      repeat(var1) { var3 ->
         var2.add(null)
      }

      return var2
   }

   protected fun initSeatData(targetSize: Int) {
      this.padList(this.orderedPassengers, targetSize, null, null)
   }

   protected fun <T> padList(list: MutableList<T?>, targetSize: Int, defaultValue: T?, onRemove: Consumer<T>?) {
      while (targetSize != list.size()) {
         if (targetSize > list.size()) {
            list.add(defaultValue)
         } else {
            val last: Any = list.removeLast()
            if (last != null && onRemove != null) {
               onRemove.accept(last)
            }
         }
      }
   }

   protected fun checkSeatsSize() {
      val targetSize: Int = this.computed().seats().size()
      if (targetSize != this.orderedPassengers.size()) {
         this.initSeatData(targetSize)
      }
   }

   public open fun getOrderedPassengers(): MutableList<Entity?> {
      this.checkSeatsSize()
      return this.orderedPassengers
   }

   protected open fun addPassenger(pPassenger: Entity) {
      if (pPassenger.getVehicle() != this) {
         throw IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)".toString())
      } else {
         var var6: Int
         run label63@{
            var indexOverride: Function
            run label62@{
               this.checkSeatsSize()
               indexOverride = this.entityIndexOverride
               if (indexOverride != null) {
                  val var10000: Int = indexOverride.apply(pPassenger) as Int
                  if (var10000 == null) {
                     return@label62
                  }

                  if (var10000 != -1) {
                     return@label62
                  }
               }

               var6 = 0
               val var9: java.util.Iterator = this.orderedPassengers.iterator()

               while (true) {
                  if (!var9.hasNext() || var9.next() as Entity == null) {
                     return@label63
                  }

                  var6++
               }
            }

            val var10: Any = indexOverride.apply(pPassenger)
            var6 = (var10 as java.lang.Number).intValue()
         }

         if (var6 < this.maxPassengers && var6 >= 0) {
            this.orderedPassengers.set(var6, pPassenger)
            pPassenger.getPersistentData().putInt("SBWSeatIndex", var6)
            this.passengers = ImmutableList.copyOf(this.orderedPassengers.stream().filter({ p0: Any ->
               `$tmp0`(p0)
            }).toList())
            this.gameEvent(GameEvent.ENTITY_MOUNT as Holder, pPassenger)
            this.setChanged()
            if (!this.level().isClientSide) {
               this.updateBackupAmmoCount()
            }
         }
      }
   }

   protected open fun removePassenger(pPassenger: Entity) {
      if (pPassenger.getVehicle() === this) {
         throw IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)".toString())
      } else {
         this.checkSeatsSize()
         val index: Int = this.getSeatIndex(pPassenger)
         if (index != -1) {
            this.orderedPassengers.set(index, null)
            this.passengers = ImmutableList.copyOf(this.orderedPassengers.stream().filter({ p0: Any ->
               `$tmp0`(p0)
            }).toList())
            pPassenger.boardingCooldown = 60
            this.gameEvent(GameEvent.ENTITY_DISMOUNT as Holder, pPassenger)
         }
      }
   }

   public open fun data(): VehicleData {
      var d: VehicleData = this.vehicleDataStrong
      if (this.vehicleDataStrong == null) {
         d = VehicleData.from(this)
         this.vehicleDataStrong = d
      }

      return d
   }

   public open fun computed(): DefaultVehicleData {
      val var10000: DefaultVehicleData = this.data().compute()
      return var10000
   }

   public open fun maxUpStep(): Float {
      return this.computed().upStep
   }

   public open fun getFirstPassenger(): Entity? {
      this.checkSeatsSize()
      return if (this.orderedPassengers.isEmpty()) null else CollectionsKt.firstOrNull(this.orderedPassengers) as Entity
   }

   public open fun getNthEntity(index: Int): Entity? {
      this.checkSeatsSize()
      return if (index < this.orderedPassengers.size() && index >= 0) this.orderedPassengers.get(index) else null
   }

   public open fun changeSeat(entity: Entity, index: Int): Boolean {
      if (index >= 0 && index < this.maxPassengers) {
         this.checkSeatsSize()
         if (this.orderedPassengers.get(index) != null) {
            return false
         } else if (!this.orderedPassengers.contains(entity)) {
            return false
         } else {
            this.orderedPassengers.set(this.orderedPassengers.indexOf(entity), null)
            this.orderedPassengers.set(index, entity)
            entity.getPersistentData().putInt("SBWSeatIndex", index)
            val level: Level = this.level()
            if (level is ServerLevel) {
               val var10000: java.util.List = (level as ServerLevel).getPlayers({ p0: Any ->
                  `$tmp0`(p0)
               })

               for (`element$iv` in var10000) {
                  val p: ServerPlayer = `element$iv` as ServerPlayer
                  p.connection.send(ClientboundSetPassengersPacket(this) as Packet)
               }
            }

            return true
         }
      } else {
         return false
      }
   }

   public open fun getSeatIndex(entity: Entity?): Int {
      this.checkSeatsSize()
      return this.orderedPassengers.indexOf(entity)
   }

   public open fun getTagSeatIndex(entity: Entity): Int {
      return entity.getPersistentData().getInt("SBWSeatIndex")
   }

   public open val thirdPersonCameraPosition: Vec3
      public open get() {
         val pos: Vec3 = this.computed().thirdPersonCameraPos
         return Vec3(pos.z + ClientMouseHandler.custom3pDistanceLerp, pos.y, pos.x)
      }


   public open fun getRoll(tickDelta: Float): Float {
      return Mth.lerp(tickDelta, this.prevRoll, this.roll)
   }

   public open fun getYaw(tickDelta: Float): Float {
      return Mth.lerp(tickDelta, this.yRotO, this.getYRot())
   }

   public open fun getPitch(tickDelta: Float): Float {
      return Mth.lerp(tickDelta, this.xRotO, this.getXRot())
   }

   public open fun setZRot(rot: Float) {
      this.roll = rot
   }

   public open fun turretTurnSound(diffX: Float, diffY: Float, pitch: Float) {
      if (this !is MortarEntity) {
         if (this.level().isClientSide && (org.joml.Math.abs(diffY) > 0.5 || org.joml.Math.abs(diffX) > 0.5)) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY() + (double)this.getBbHeight() * 0.5,
                  this.getZ(),
                  ModSounds.TURRET_TURN.get() as SoundEvent,
                  this.getSoundSource(),
                  (float)Math.min(0.15 * (double)Math.max(Mth.abs(diffX), Mth.abs(diffY)), 0.75),
                  this.random.nextFloat() * 0.05F + pitch,
                  false
               )
            }
      }
   }

   public open fun shouldSendHitParticles(): Boolean {
      return this.computed().sendHitParticles
   }

   public open fun shouldSendHitSounds(): Boolean {
      return true
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(OVERRIDE, "")
      builder.define(SKIN_ID, "")
      builder.define(HEALTH, this.getMaxHealth())
      builder.define(LAST_ATTACKER_UUID, "undefined")
      builder.define(LAST_DRIVER_UUID, "undefined")
      var var4: Int = 16
      val var5: EntityDataAccessor = DOG_TAG_ICON
      var var7: ArrayList = ArrayList(16)

      repeat(var4) { var8 ->
         val var13: Byte = 16
         val var14: ArrayList = ArrayList(16)

         repeat(var13) { var15 ->
            var14.add((short)-1)
         }

         var7.add(var14)
      }

      builder.define(var5, var7)
      builder.define(GUN_DATA_MAP, MapsKt.emptyMap())
      builder.define(AI_TURRET_TARGET_UUID, "undefined")
      builder.define(AI_PASSENGER_WEAPON_TARGET_UUID, "undefined")
      builder.define(DELTA_ROT, 0.0F)
      builder.define(MOUSE_SPEED_X, 0.0F)
      builder.define(MOUSE_SPEED_Y, 0.0F)
      builder.define(TURRET_HEALTH, this.getTurretMaxHealth())
      builder.define(L_WHEEL_HEALTH, this.getLeftWheelMaxHealth())
      builder.define(R_WHEEL_HEALTH, this.getRightWheelMaxHealth())
      builder.define(MAIN_ENGINE_HEALTH, this.getMainEngineMaxHealth())
      builder.define(SUB_ENGINE_HEALTH, this.getSubEngineMaxHealth())
      builder.define(TURRET_DAMAGED, false)
      builder.define(L_WHEEL_DAMAGED, false)
      builder.define(R_WHEEL_DAMAGED, false)
      builder.define(MAIN_ENGINE_DAMAGED, false)
      builder.define(SUB_ENGINE_DAMAGED, false)
      builder.define(CANNON_RECOIL_TIME, 0)
      builder.define(CANNON_RECOIL_FORCE, 0.0F)
      builder.define(POWER, 0.0F)
      builder.define(YAW_WHILE_SHOOT, 0.0F)
      builder.define(SERVER_YAW, this.getYRot())
      builder.define(SERVER_PITCH, this.getXRot())
      builder.define(DECOY_COUNT, 0)
      builder.define(DECOY_RELOAD_COOLDOWN, this.getDecoyReloadTime())
      builder.define(DECOY_ITEM_COUNT, 0)
      builder.define(SYNCHED_GEAR_ROT, 0.0F)
      builder.define(GEAR_UP, false)
      builder.define(FORWARD_INPUT_DOWN, false)
      builder.define(BACK_INPUT_DOWN, false)
      builder.define(LEFT_INPUT_DOWN, false)
      builder.define(RIGHT_INPUT_DOWN, false)
      builder.define(UP_INPUT_DOWN, false)
      builder.define(DOWN_INPUT_DOWN, false)
      builder.define(FIRE_INPUT_DOWN, false)
      builder.define(DECOY_INPUT_DOWN, false)
      builder.define(SPRINT_INPUT_DOWN, false)
      builder.define(PLANE_BREAK, 0.0F)
      val var10001: EntityDataAccessor = SELECTED_WEAPON
      var4 = this.maxPassengers
      var7 = ArrayList(var4)

      repeat(var4) { var24 ->
         var7.add(0)
      }

      builder.define(var10001, var7)
      builder.define(ENERGY, 0)
      builder.define(SYNCHED_PROPELLER_ROT, 0.0F)
      builder.define(PROPELLER_ROT, 0.0F)
      builder.define(HORN_VOLUME, 0.0F)
      builder.define(LASER_LENGTH, 0.0F)
      builder.define(LASER_SCALE, 0.0F)
      builder.define(LASER_SCALE_O, 0.0F)
      builder.define(CHARGE_PROGRESS, 0.0F)
      builder.define(LIFT_OFFSET, 0.0F)
      builder.define(IS_WRECK, false)
      builder.define(SYMPATHETIC_DETONATED, false)
      builder.define(TURRET_BURNED, false)
      builder.define(HOVER_MODE, false)
      builder.define(TURRET_BURN_TIMER, 0)
      builder.define(LOCKED, false)
      builder.define(LOITER_PARAMS, Quaternionf(0.0F, 318.0F, 0.0F, 400.0F))
      builder.define(LOITER_ACTIVE, false)
      builder.define(TOWING_UUIDS, CompoundTag())
      builder.define(TOWED_BY_UUID, "")
   }

   public open fun consumeEnergy(amount: Int) {
      if (!this.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to consume energy of vehicle {}, but it has no energy storage", this.getName())
      } else {
         if (this.level() is ServerLevel) {
            val var10000: IEnergyStorage = this.energyStorage
            var10000.extractEnergy(amount, false)
         }
      }
   }

   protected fun canConsume(amount: Int): Boolean {
      if (!this.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to check if can consume energy of vehicle {}, but it has no energy storage", this.getName())
         return false
      } else {
         return this.energy >= amount
      }
   }

   public open var energy: Int
      public open get() {
         if (!this.hasEnergyStorage()) {
            Mod.LOGGER.warn("Trying to get energy of vehicle {}, but it has no energy storage", this.getName())
            return Integer.MAX_VALUE
         } else {
            val var10000: IEnergyStorage = this.energyStorage
            return var10000.getEnergyStored()
         }
      }

      public open set(pEnergy) {
         if (!this.hasEnergyStorage()) {
            Mod.LOGGER.warn("Trying to set energy of vehicle {}, but it has no energy storage", this.getName())
         } else {
            val targetEnergy: Int = Mth.clamp(pEnergy, 0, this.maxEnergy)
            var var10001: IEnergyStorage = this.energyStorage
            if (targetEnergy > var10001.getEnergyStored()) {
               val var10000: IEnergyStorage = this.energyStorage
               val var10002: IEnergyStorage = this.energyStorage
               var10000.receiveEnergy(targetEnergy - var10002.getEnergyStored(), false)
            } else {
               val var3: IEnergyStorage = this.energyStorage
               var10001 = this.energyStorage
               var3.extractEnergy(var10001.getEnergyStored() - targetEnergy, false)
            }
         }
      }


   public open fun getEnergyStorage(): IEnergyStorage? {
      if (!this.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to get energy storage of vehicle {}, but it has no energy storage", this.getName())
      }

      return this.energyStorage
   }

   public open val maxEnergy: Int
      public open get() {
         val var10000: Int
         if (!this.hasEnergyStorage()) {
            Mod.LOGGER.warn("Trying to get max energy of vehicle {}, but it has no energy storage", this.getName())
            var10000 = Integer.MAX_VALUE
         } else {
            var10000 = this.computed().maxEnergy
         }

         return var10000
      }


   public open fun hasEnergyStorage(): Boolean {
      return this.computed().maxEnergy > 0
   }

   public open fun canShoot(living: LivingEntity?): Boolean {
      val gunData: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return gunData != null && gunData.canShoot(this.ammoSupplier)
   }

   public open fun vehicleWeaponRpm(living: LivingEntity?): Int {
      val data: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return if (data != null && data.get(GunProp.RPM).intValue() > 0) data.get(GunProp.RPM).intValue() else 60
   }

   public open fun vehicleWeaponRpm(seatIndex: Int): Int {
      val data: GunData = this.getGunData(seatIndex)
      return if (data != null && data.get(GunProp.RPM).intValue() > 0) data.get(GunProp.RPM).intValue() else 60
   }

   public open fun vehicleWeaponRpm(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 1 else RangesKt.coerceAtLeast(var10000.get(GunProp.RPM).intValue(), 1)
   }

   public open fun getWeaponHeat(living: LivingEntity?): Int {
      val var10000: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return if (var10000 == null) 0 else (int)org.joml.Math.round(var10000.heat.get())
   }

   public open fun getWeaponHeat(seatIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0 else (int)org.joml.Math.round(var10000.heat.get())
   }

   public open fun getWeaponHeat(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0 else (int)org.joml.Math.round(var10000.heat.get())
   }

   public open fun getWeaponHeat(seatIndex: Int, weaponIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex, weaponIndex)
      return if (var10000 == null) 0 else (int)org.joml.Math.round(var10000.heat.get())
   }

   public open fun getShootAnimationTimer(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0 else var10000.shootAnimationTimer.get()
   }

   public open fun getShootAnimationTimer(seatIndex: Int, weaponIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex, weaponIndex)
      return if (var10000 == null) 0 else var10000.shootAnimationTimer.get()
   }

   public open fun vehicleShoot(living: LivingEntity?, weaponName: String, targetPos: Vec3?) {
      if (!this.isWreck) {
         if (!this.level().isClientSide) {
            val gunData: GunData = this.getGunData(weaponName)
            val var10000: Mod.Companion = Mod.Companion
            var10000.queueServerWork(
               gunData.get(GunProp.SHOOT_DELAY_TIME).intValue(),
               { 
                  `this$0`.modifyGunData(
                     `$weaponName`,
                     { data: GunData ->
                        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
                        // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
                        //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
                        //   at java.base/java.util.stream.ReferencePipeline$7$1.accept(ReferencePipeline.java:273)
                        //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1708)
                        //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:509)
                        //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:499)
                        //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:575)
                        //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:260)
                        //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:616)
                        //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:622)
                        //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:627)
                        //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
                        //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
                        //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
                        //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
                     }
                  )
               }
            )
            this.afterShoot(gunData, this.getShootVec(weaponName, 1.0F))
            this.playShootSound3p(living, weaponName)
            if (living != null) {
               val shootPos: ShootPos = gunData.get(GunProp.SHOOT_POS)
               val size: Int = shootPos.positions.size()
               val index: Int = if (shootPos.boundUpWithAmmoAmount) Mth.clamp(gunData.ammo.get() - 1, 0, size) else gunData.fireIndex.get() % size
               val var10002: UUID = living.getUUID()
               val var10003: UUID = this.uuid
               MinecraftUtil.sendPacketToAll(VehicleShootClientMessage(var10002, var10003, index, weaponName))
            }
         }
      }
   }

   public open fun vehicleShoot(living: LivingEntity?, weaponName: String, uuid: UUID?, targetPos: Vec3?) {
      if (!this.isWreck) {
         val gunData: GunData = this.getGunData(weaponName)
         val var10000: Mod.Companion = Mod.Companion
         var10000.queueServerWork(
            gunData.get(GunProp.SHOOT_DELAY_TIME).intValue(),
            { 
               `this$0`.modifyGunData(
                  `$weaponName`,
                  { data: GunData ->
                     // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
                     // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
                     //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
                     //   at java.base/java.util.stream.ReferencePipeline$7$1.accept(ReferencePipeline.java:273)
                     //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1708)
                     //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:509)
                     //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:499)
                     //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:575)
                     //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:260)
                     //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:616)
                     //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:622)
                     //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:627)
                     //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
                  }
               )
            }
         )
         this.afterShoot(gunData, this.getShootVec(weaponName, 1.0F))
         this.playShootSound3p(living, weaponName)
         if (living != null) {
            val shootPos: ShootPos = gunData.get(GunProp.SHOOT_POS)
            val size: Int = shootPos.positions.size()
            val index: Int = if (shootPos.boundUpWithAmmoAmount) Mth.clamp(gunData.ammo.get() - 1, 0, size) else gunData.fireIndex.get() % size
            val var10002: UUID = living.getUUID()
            val var10003: UUID = this.uuid
            MinecraftUtil.sendPacketToAll(VehicleShootClientMessage(var10002, var10003, index, weaponName))
         }
      }
   }

   public open fun vehicleShoot(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?) {
      if (!this.isWreck) {
         val seatIndex: Int = this.getSeatIndex(living as Entity)
         val gunData: GunData = this.getGunData(seatIndex)
         val var10000: Mod.Companion = Mod.Companion
         var10000.queueServerWork(
            gunData.get(GunProp.SHOOT_DELAY_TIME).intValue(),
            { 
               `this$0`.modifyGunData(
                  `$seatIndex`,
                  { data: GunData ->
                     // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
                     // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
                     //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
                     //   at java.base/java.util.stream.ReferencePipeline$7$1.accept(ReferencePipeline.java:273)
                     //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1708)
                     //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:509)
                     //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:499)
                     //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:575)
                     //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:260)
                     //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:616)
                     //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:622)
                     //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:627)
                     //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
                  }
               )
            }
         )
         this.afterShoot(gunData, this.getShootVec(living as Entity, 1.0F))
         this.playShootSound3p(living, seatIndex)
         if (living != null) {
            val shootPos: ShootPos = gunData.get(GunProp.SHOOT_POS)
            val size: Int = shootPos.positions.size()
            val index: Int = if (shootPos.boundUpWithAmmoAmount) Mth.clamp(gunData.ammo.get() - 1, 0, size) else gunData.fireIndex.get() % size
            val var10: VehicleShootClientMessage = VehicleShootClientMessage
            val var10002: UUID = living.getUUID()
            val var10003: UUID = this.uuid
            var var10005: java.lang.String = this.getGunName(seatIndex)
            if (var10005 == null) {
               var10005 = ""
            }

            var10./* $VF: Unable to resugar constructor */<init>(var10002, var10003, index, var10005)
            MinecraftUtil.sendPacketToAll(var10)
         }
      }
   }

   public open fun afterShoot(gunData: GunData?, shootVec: Vec3) {
      if (gunData != null) {
         val recoilTime: Int = gunData.get(GunProp.RECOIL_TIME).intValue()
         if (recoilTime > 0) {
            if (recoilTime > this.cannonRecoilTime) {
               this.cannonRecoilTime = recoilTime
            }

            val var10000: Vec3 = this.getViewVector(1.0F)
            val angle: Float = (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(var10000) + VehicleVecUtils.getYRotFromVector(shootVec))
            val vo: Vec3 = Vec3(0.0, 0.0, 1.0)
            val v3: Vec3 = vo.yRot(this.yawWhileShoot * (float) (Math.PI / 180.0))
               .scale(0.3 * (double)this.cannonRecoilForce * (double)(this.cannonRecoilTime / recoilTime))
               .add(vo.yRot(angle * (float) (Math.PI / 180.0)).scale((double)gunData.get(GunProp.RECOIL_FORCE).floatValue()))
               val var10001: Double = -VehicleVecUtils.getYRotFromVector(vo)
            this.yawWhileShoot = (float)Mth.wrapDegrees(var10001 + VehicleVecUtils.getYRotFromVector(v3))
            this.cannonRecoilForce = (float)v3.length()
            gunData.shakePlayers(this)
         }
      }
   }

   public open fun playShootSound3p(living: LivingEntity?, weaponName: String) {
      val var10000: GunData = this.getGunData(weaponName)
      if (var10000 != null) {
         this.playShootSound3p(living, var10000, this.getShootPos(weaponName, 1.0F))
      }
   }

   public open fun playShootSound3p(living: LivingEntity?, seatIndex: Int) {
      val var10000: GunData = this.getGunData(seatIndex)
      if (var10000 != null) {
         this.playShootSound3p(living, var10000, this.getShootPos(living as Entity, 1.0F))
      }
   }

   public open fun playShootSound3p(living: LivingEntity?, gunData: GunData?, pos: Vec3?) {
      val pitch: Level = this.level()
      val var10000: ServerLevel = pitch as? ServerLevel
      if ((pitch as? ServerLevel) != null) {
         if (gunData != null) {
            val soundInfo: SoundInfo = gunData.get(GunProp.SOUND_INFO)
            val var16: Float = if (this.getWeaponHeat(living) <= 60) 1.0F else (float)(1 - 0.011 * Math.abs(60 - this.getWeaponHeat(living)))
            val var17: Entity
            if (living == null || living.getVehicle() === this && living.getVehicle() != null) {
               val soundRadius: GunData = this.getGunData(living as Entity)
               var17 = if (soundRadius != null && soundRadius == gunData) living as Entity else null
            } else {
               var17 = null
            }

            val var18: Double = gunData.get(GunProp.SOUND_RADIUS).doubleValue()
            if (soundInfo.fire3P != null) {
               if (pos != null) {
                  SoundTool.playDistantSound(var10000, soundInfo.fire3P, pos, (float)(var18 * (double)0.4F), var16, var17)
               }
            }

            if (soundInfo.fire3PFar != null) {
               if (pos != null) {
                  SoundTool.playDistantSound(var10000, soundInfo.fire3PFar, pos, (float)(var18 * (double)0.7F), var16, var17)
               }
            }

            val var19: SoundEvent = soundInfo.fire3PVeryFar
            if (var19 != null) {
               if (pos != null) {
                  SoundTool.playDistantSound(var10000, var19, pos, (float)var18, var16, var17)
               }
            }
         }
      }
   }

   public open fun getWeaponIndex(seatIndex: Int): Int {
      val var2: java.util.List = this.selectedWeapon
      return ((if (0 <= seatIndex && seatIndex < var2.size()) var2.get(seatIndex) else -1) as java.lang.Number).intValue()
   }

   public open fun hasWeapon(): Boolean {
      return this.computed().seats().stream().filter({ p0: Any ->
         `$tmp0`(p0)
      }).flatMap({ p0: Any ->
         `$tmp0`(p0) as Stream
      }).filter({ p0: Any ->
         `$tmp0`(p0)
      }).anyMatch({ p0: Any ->
         `$tmp0`(p0)
      })
   }

   public open fun hasWeapon(seatIndex: Int): Boolean {
      return seatIndex >= 0 && seatIndex < this.maxPassengers && this.getGunData(seatIndex) != null
   }

   public open fun setWeaponIndex(seatIndex: Int, selectedWeaponIndex: Int) {
      val var10000: Int = CollectionsKt.getOrNull(this.selectedWeapon, seatIndex) as Int
      if (var10000 != null) {
         val oldIndex: Int = var10000
         if (oldIndex != selectedWeaponIndex) {
            this.modifyGunData(seatIndex, oldIndex, { gunData: GunData ->
               if (gunData.get(GunProp.WITHDRAW_AMMO_WHEN_CHANGE_SLOT)) {
                  gunData.withdrawAmmo(`this$0`.ammoSupplier)
               }
            })
            val newList: java.util.List = CollectionsKt.toMutableList(this.selectedWeapon)
            newList.set(seatIndex, selectedWeaponIndex)
            this.selectedWeapon = newList
            if (!this.level().isClientSide) {
               this.updateBackupAmmoCount()
            }
         }
      }
   }

   public open fun changeWeapon(seatIndex: Int, value: Int, isScroll: Boolean) {
      if (seatIndex >= 0 && seatIndex < this.maxPassengers) {
         val weapons: java.util.List = this.computed().seats().get(seatIndex).weapons()
         if (!weapons.isEmpty()) {
            val count: Int = weapons.size()
            val currentIndex: Int = this.getWeaponIndex(seatIndex)
            val typeIndex: Int = Mth.clamp(if (isScroll) (value + currentIndex + count) % count else value, 0, count - 1)
            if (typeIndex != currentIndex) {
               val var10000: GunData = this.getGunData(weapons.get(typeIndex) as java.lang.String)
               if (var10000 != null) {
                  this.setWeaponIndex(seatIndex, typeIndex)
                  val sound: SoundEvent = (var10000.get(GunProp.SOUND_INFO) as SoundInfo).change
                  if (sound != null) {
                     this.level().playSound(null, this, sound, this.getSoundSource(), 1.0F, 1.0F)
                  }
               }
            }
         }
      }
   }

   public open fun writeSpawnData(buffer: RegistryFriendlyByteBuf) {
      buffer.writeFloat(this.turretYRot)
      buffer.writeFloat(this.turretXRot)
      buffer.writeFloat(this.gunYRot)
      buffer.writeFloat(this.gunXRot)
      buffer.writeFloat(this.turretYRotLock)
      buffer.writeFloat(this.synchedGearRot)
      buffer.writeBoolean(this.gearUp)
      buffer.writeBoolean(this.hoverMode)
      buffer.writeBoolean(this.loiterActive)
   }

   public open fun readSpawnData(additionalData: RegistryFriendlyByteBuf) {
      this.turretYRot = additionalData.readFloat()
      this.turretXRot = additionalData.readFloat()
      this.gunYRot = additionalData.readFloat()
      this.gunXRot = additionalData.readFloat()
      this.turretYRotLock = additionalData.readFloat()
      this.synchedGearRot = additionalData.readFloat()
      this.gearUp = additionalData.readBoolean()
      this.hoverMode = additionalData.readBoolean()
      this.loiterActive = additionalData.readBoolean()
      this.turretYRotO = this.turretYRot
      this.turretXRotO = this.turretXRot
      this.gunYRotO = this.gunYRot
      this.gunXRotO = this.gunXRot
   }

   protected open fun readAdditionalSaveData(compound: CompoundTag) {
      VehicleData.from(this).update()
      var var10001: java.lang.String = compound.getString("Override")
      this.override = var10001
      var10001 = compound.getString("SkinId")
      this.skinId = var10001
      val state: CompoundTag = compound.getCompound("WeaponState")
      val newMap: java.util.Map = LinkedHashMap()

      for (list in state.getAllKeys()) {
         val var29: CompoundTag = state.getCompound(list).copy()
         var29.putString("id", "superbwarfare:vehicle_gun")
         var29.putInt("count", 1)
         ItemStack.parse(this.level().registryAccess() as Provider, var29 as Tag).ifPresent({ p0: Any ->
            `$tmp0`(p0)
         })
      }

      this.gunDataMap = newMap
      this.health = if (compound.contains("Health")) compound.getFloat("Health") else this.getMaxHealth()
      this.turretHealth = if (compound.contains("TurretHealth")) compound.getFloat("TurretHealth") else this.getTurretMaxHealth()
      this.leftWheelHealth = if (compound.contains("LeftWheelHealth")) compound.getFloat("LeftWheelHealth") else this.getLeftWheelMaxHealth()
      this.rightWheelHealth = if (compound.contains("RightWheelHealth")) compound.getFloat("RightWheelHealth") else this.getRightWheelMaxHealth()
      this.mainEngineHealth = if (compound.contains("MainEngineHealth")) compound.getFloat("MainEngineHealth") else this.getMainEngineMaxHealth()
      this.subEngineHealth = if (compound.contains("SubEngineHealth")) compound.getFloat("SubEngineHealth") else this.getSubEngineMaxHealth()
      this.turretDamaged = compound.getBoolean("TurretDamaged")
      this.leftWheelDamaged = compound.getBoolean("LeftWheelDamaged")
      this.rightWheelDamaged = compound.getBoolean("RightWheelDamaged")
      this.mainEngineDamaged = compound.getBoolean("MainEngineDamaged")
      this.subEngineDamaged = compound.getBoolean("SubEngineDamaged")
      this.power = compound.getFloat("Power")
      this.decoyCount = compound.getInt("DecoyCount")
      this.decoyReloadCoolDown = compound.getInt("DecoyReloadCoolDown")
      this.synchedGearRot = compound.getFloat("GearRot")
      this.gearUp = compound.getBoolean("GearUp")
      this.propellerRot = compound.getFloat("PropellerRot")
      this.chargeProgress = compound.getFloat("ChargeProgress")
      var10001 = compound.getString("LastAttacker")
      this.lastAttackerUUID = var10001
      var10001 = compound.getString("LastDriver")
      this.lastDriverUUID = var10001
      val var27: Tag = compound.get("DogTagIcon")
      val var28: java.util.List = ArrayList()
      if (var27 is ListTag) {
         for (oldUuid in var27 as java.lang.Iterable) {
            val list: Tag = oldUuid as Tag
            val it: java.util.List = ArrayList()
            if (list is IntArrayTag) {
               val var51: IntArray = (list as IntArrayTag).getAsIntArray()
               val `destination$iv$iv`: java.util.Collection = ArrayList(var51.length)

               for (`item$iv$iv` in var51) {
                  `destination$iv$iv`.add((short)`item$iv$iv`)
               }

               it.addAll(`destination$iv$iv` as java.util.List)
            }

            var28.add(it)
         }
      }

      this.dogTagIcon = var28
      this.serverYaw = compound.getFloat("ServerYaw")
      this.serverPitch = compound.getFloat("ServerPitch")
      if (compound.contains("TurretYRot")) {
         this.turretYRot = compound.getFloat("TurretYRot")
         this.turretXRot = compound.getFloat("TurretXRot")
         this.gunYRot = compound.getFloat("GunYRot")
         this.gunXRot = compound.getFloat("GunXRot")
         this.turretYRotLock = compound.getFloat("TurretYRotLock")
         this.turretYRotO = this.turretYRot
         this.turretXRotO = this.turretXRot
         this.gunYRotO = this.gunYRot
         this.gunXRotO = this.gunXRot
      }

      if (compound.contains("HoverMode")) {
         this.hoverMode = compound.getBoolean("HoverMode")
      }

      this.isWreck = compound.getBoolean("IsWreck")
      this.sympatheticDetonated = compound.getBoolean("SympatheticDetonated")
      this.turretBurned = compound.getBoolean("TurretBurned")
      this.turretBurnTimer = compound.getInt("TurretBurnTimer")
      val var31: Tag = compound.get("SelectedWeapon")
      val var32: IntArray = if (var31 is IntArrayTag) (var31 as IntArrayTag).getAsIntArray() else IntArray(this.maxPassengers)
      var var10000: VehicleEntity = this
      val var52: java.util.List
      if (var32.length != this.maxPassengers) {
         val var33: Int = this.maxPassengers
         val var35: ArrayList = ArrayList(var33)

         repeat(var33) { var39 ->
            var35.add(0)
         }

         var52 = var35
         var10000 = this
      } else {
         var52 = ArraysKt.toMutableList(var32)
      }

      var10000.selectedWeapon = var52
      val var34: Tag = compound.get("Energy")
      if (this.hasEnergyStorage() && var34 is IntTag) {
         val var45: IEnergyStorage = this.energyStorage
         val var46: SyncedEntityEnergyStorage = var45 as SyncedEntityEnergyStorage
         val var53: RegistryAccess = this.level().registryAccess()
         var46.deserializeNBT(var53 as Provider, var34)
      }

      this.resizeItems()
      if (compound.contains("Inventory")) {
         this.inventory.deserializeNBT(this.level().registryAccess() as Provider, compound.getCompound("Inventory"))
      } else {
         val var36: NonNullList = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY)
         ContainerHelper.loadAllItems(compound, var36, this.level().registryAccess() as Provider)
         val var47: VehicleContainerHandler = this.inventory
         var47.setItems(var36)
      }

      this.locked = compound.getBoolean("Locked")
      if (compound.contains("LoiterX")) {
         this.loiterParams = Quaternionf(compound.getFloat("LoiterX"), compound.getFloat("LoiterY"), compound.getFloat("LoiterZ"), compound.getFloat("LoiterR"))
      }

      if (compound.contains("LoiterActive")) {
         this.loiterActive = compound.getBoolean("LoiterActive")
      }

      if (compound.contains("TowingUUIDs")) {
         val var37: ListTag = compound.getList("TowingUUIDs", 8)
         val listx: java.util.List = ArrayList()
         var var42: Int = 0

         for (var43 in (var37 as java.util.Collection).size()..var42) {
            var10001 = var37.getString(var42)
            listx.add(var10001)
         }

         this.towingUUIDs = listx
      } else if (compound.contains("TowingUUID")) {
         val var38: java.lang.String = compound.getString("TowingUUID")
         this.towingUUIDs = if (!StringsKt.isBlank(var38)) CollectionsKt.mutableListOf(arrayOf(var38)) else ArrayList<>()
      }

      var10001 = compound.getString("TowedByUUID")
      this.towedByUUID = var10001
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      this.checkSeatsSize()
      compound.putFloat("Health", this.health)
      val overrideString: java.lang.String = this.override
      if (!StringsKt.isBlank(overrideString)) {
         compound.putString("Override", overrideString)
      }

      val skinIdString: java.lang.String = this.skinId
      if (!StringsKt.isBlank(skinIdString)) {
         compound.putString("SkinId", skinIdString)
      }

      compound.putString("LastAttacker", this.lastAttackerUUID)
      compound.putString("LastDriver", this.lastDriverUUID)
      val listTag: ListTag = ListTag()

      for (weaponName in this.dogTagIcon) {
         val itemTag: ShortArray = CollectionsKt.toShortArray(weaponName as java.util.List)
         val `destination$iv$iv`: java.util.Collection = ArrayList(itemTag.length)

         for (`item$iv$iv` in itemTag) {
            `destination$iv$iv`.add(Integer.valueOf(`item$iv$iv`))
         }

         listTag.add(IntArrayTag(`destination$iv$iv` as java.util.List))
      }

      compound.put("DogTagIcon", listTag as Tag)
      val var25: CompoundTag = CompoundTag()

      for (var28 in this.gunDataMap.entrySet()) {
         val var30: java.lang.String = var28.getKey() as java.lang.String
         val var10000: Tag = (var28.getValue() as GunData).stack.save(this.level().registryAccess() as Provider)
         val var34: CompoundTag = var10000 as CompoundTag
         (var10000 as CompoundTag).remove("id")
         var34.remove("Count")
         if (var34.contains("tag", 10)) {
            val var35: CompoundTag = var34.getCompound("tag")
            if (var35.contains("GunData", 10)) {
               var35.getCompound("GunData").remove("BackupAmmoCount")
            }
         }

         if (!var34.isEmpty()) {
            var25.put(var30, var34 as Tag)
         }
      }

      if (!var25.isEmpty()) {
         compound.put("WeaponState", var25 as Tag)
      }

      compound.putFloat("TurretHealth", this.turretHealth)
      compound.putFloat("LeftWheelHealth", this.leftWheelHealth)
      compound.putFloat("RightWheelHealth", this.rightWheelHealth)
      compound.putFloat("MainEngineHealth", this.mainEngineHealth)
      compound.putFloat("SubEngineHealth", this.subEngineHealth)
      compound.putBoolean("TurretDamaged", this.turretDamaged)
      compound.putBoolean("LeftWheelDamaged", this.leftWheelDamaged)
      compound.putBoolean("RightWheelDamaged", this.rightWheelDamaged)
      compound.putBoolean("MainEngineDamaged", this.mainEngineDamaged)
      compound.putBoolean("SubEngineDamaged", this.subEngineDamaged)
      compound.putFloat("Power", this.power)
      compound.putInt("DecoyCount", this.decoyCount)
      compound.putInt("DecoyReloadCoolDown", this.decoyReloadCoolDown)
      compound.putFloat("GearRot", this.synchedGearRot)
      compound.putBoolean("GearUp", this.gearUp)
      compound.putFloat("PropellerRot", this.propellerRot)
      compound.putFloat("ChargeProgress", this.chargeProgress)
      compound.putFloat("ServerYaw", this.serverYaw)
      compound.putFloat("ServerPitch", this.serverPitch)
      compound.putFloat("TurretYRot", this.turretYRot)
      compound.putFloat("TurretXRot", this.turretXRot)
      compound.putFloat("GunYRot", this.gunYRot)
      compound.putFloat("GunXRot", this.gunXRot)
      compound.putFloat("TurretYRotLock", this.turretYRotLock)
      compound.putBoolean("HoverMode", this.hoverMode)
      if (this.maxPassengers > 0) {
         compound.putIntArray("SelectedWeapon", this.selectedWeapon)
      }

      if (this.hasEnergyStorage()) {
         val var10002: IEnergyStorage = this.energyStorage
         compound.put("Energy", (var10002 as SyncedEntityEnergyStorage).serializeNBT(this.level().registryAccess() as Provider))
      }

      compound.putBoolean("IsWreck", this.isWreck)
      compound.putBoolean("SympatheticDetonated", this.sympatheticDetonated)
      compound.putBoolean("TurretBurned", this.turretBurned)
      compound.putInt("TurretBurnTimer", this.turretBurnTimer)
      this.resizeItems()
      compound.put("Inventory", this.inventory.serializeNBT(this.level().registryAccess() as Provider) as Tag)
      compound.putBoolean("Locked", this.locked)
      val var27: Quaternionf = this.loiterParams
      compound.putFloat("LoiterX", var27.x())
      compound.putFloat("LoiterY", var27.y())
      compound.putFloat("LoiterZ", var27.z())
      compound.putFloat("LoiterR", var27.w())
      compound.putBoolean("LoiterActive", this.loiterActive)
      val var29: ListTag = ListTag()

      for (var33 in this.towingUUIDs) {
         var29.add(StringTag.valueOf(var33))
      }

      compound.put("TowingUUIDs", var29 as Tag)
      compound.putString("TowingUUID", this.towingUUID)
      compound.putString("TowedByUUID", this.towedByUUID)
   }

   public override fun buildBvrSyncNbt(tag: CompoundTag) {
      val var10000: java.lang.String = this.getEncodeId()
      if (var10000 != null) {
         tag.putString("id", var10000)
         tag.putInt("EntityId", this.getId())
         tag.putDouble("PosX", this.getX())
         tag.putDouble("PosY", this.getY())
         tag.putDouble("PosZ", this.getZ())
         tag.putDouble("MotionX", this.getDeltaMovement().x)
         tag.putDouble("MotionY", this.getDeltaMovement().y)
         tag.putDouble("MotionZ", this.getDeltaMovement().z)
         tag.putFloat("Yaw", this.getYRot())
         tag.putFloat("Pitch", this.getXRot())
         tag.putFloat("TurretYRot", this.turretYRot)
         tag.putFloat("TurretXRot", this.turretXRot)
         tag.putFloat("GunYRot", this.gunYRot)
         tag.putFloat("GunXRot", this.gunXRot)
         tag.putFloat("Health", this.health)
         tag.putBoolean("IsWreck", this.isWreck)
         tag.putBoolean("EngineRunning", this.engineRunning())
         tag.putFloat("LaserScale", this.laserScale)
         val gunAmmoTag: CompoundTag = CompoundTag()

         for (var5 in this.gunDataMap.entrySet()) {
            val name: java.lang.String = var5.getKey() as java.lang.String
            val gd: GunData = var5.getValue() as GunData
            val ammoCost: Int = gd.get(GunProp.AMMO_COST_PER_SHOOT).intValue()
            gunAmmoTag.putInt(name, if (ammoCost <= 0) 999 else gd.currentAvailableAmmo(null) / ammoCost)
         }

         tag.put("GunAmmo", gunAmmoTag as Tag)
         tag.putUUID("UUID", this.uuid)
      }
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (player.getVehicle() === this) {
         return InteractionResult.PASS
      } else {
         val mainStack: ItemStack = player.getMainHandItem()
         val mainItem: Item = mainStack.getItem()
         if (this.locked && mainItem !is VehicleKeyItem) {
            player.displayClientMessage(Component.translatable("tips.superbwarfare.vehicle.locked").withStyle(ChatFormatting.RED) as Component, true)
            return InteractionResult.FAIL
         } else {
            var var10000: InteractionResult
            if (mainStack.is(ModTags.Items.TOOLS_CROWBAR)) {
               var10000 = this.onCrowbarInteract(mainStack, player, hand)
            } else if (mainItem is IVehicleInteract) {
               val var8: IVehicleInteract = mainItem as IVehicleInteract
               var10000 = var8.onInteractVehicle(this, mainStack, player, hand)
            } else {
               var10000 = null
            }

            if (var10000 != null) {
               return var10000
            } else {
               if (mainStack.getItem() is NameTagItem) {
                  if (MinecraftUtil.hasCustomHoverName(mainStack)) {
                     this.setCustomName(mainStack.getHoverName())
                     mainStack.shrink(1)
                     var10000 = InteractionResult.sidedSuccess(this.level().isClientSide())
                     return var10000
                  }
               }

               if (this.hasMenu() && player.isShiftKeyDown()) {
                  this.openMenu(player)
                  var10000 = InteractionResult.sidedSuccess(player.level().isClientSide)
                  return var10000
               } else if (!player.isShiftKeyDown()
                  && (mainStack.is(ModItems.C4_BOMB.get() as Item) || mainStack.is(ModItems.DETONATOR.get() as Item))
                  && this.maxPassengers > 0) {
                  return InteractionResult.PASS
               } else {
                  if (!player.isShiftKeyDown() && this.maxPassengers > 0) {
                     if (VehicleConfig.SAME_TEAM_ENTER_VEHICLE.get() as java.lang.Boolean) {
                        for (passenger in this.getPassengers()) {
                           if (passenger.getTeam() != null) {
                              val var9: TDMSavedData.Companion = TDMSavedData.Companion
                              if (var9.enabledTDM(passenger) || passenger.getTeam() != player.getTeam()) {
                                 return InteractionResult.PASS
                              }
                           }
                        }

                        if (this.lastDriver != null && !SeekTool.IN_SAME_TEAM.test(player, this.lastDriver)) {
                           val var10: Entity = this.lastDriver
                           if ((if (var10 != null) var10.getTeam() else null) != null) {
                              return InteractionResult.PASS
                           }
                        }
                     }

                     if (this.isWreck) {
                        return InteractionResult.PASS
                     }

                     if (this.getFirstPassenger() == null) {
                        if (player is FakePlayer) {
                           return InteractionResult.PASS
                        }

                        VehicleVecUtils.setDriverAngle(this, player)
                        player.setSprinting(false)
                        if (player.level() is ServerLevel) {
                           return if (player.startRiding(this)) InteractionResult.CONSUME else InteractionResult.PASS
                        }
                     } else if (this.getFirstPassenger() !is Player) {
                        if (player is FakePlayer) {
                           return InteractionResult.PASS
                        }

                        val var11: Entity = this.getFirstPassenger()
                        var11.stopRiding()
                        VehicleVecUtils.setDriverAngle(this, player)
                        player.setSprinting(false)
                        if (player.level() is ServerLevel) {
                           return if (player.startRiding(this)) InteractionResult.CONSUME else InteractionResult.PASS
                        }
                     }

                     if (this.canAddPassenger(player as Entity)) {
                        if (player is FakePlayer) {
                           return InteractionResult.PASS
                        }

                        player.setSprinting(false)
                        if (player.level() is ServerLevel) {
                           return if (player.startRiding(this)) InteractionResult.CONSUME else InteractionResult.PASS
                        }
                     }
                  }

                  return InteractionResult.PASS
               }
            }
         }
      }
   }

   public open fun onCrowbarInteract(stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      if (player.isShiftKeyDown()) {
         val var10000: ImmutableList = this.passengers
         if ((var10000 as java.util.Collection).isEmpty()) {
            if (this.isWreck) {
               return InteractionResult.PASS
            }

            for (item in this.getRetrieveItems()) {
               ItemHandlerHelper.giveItemToPlayer(player, item)
            }

            this.remove(RemovalReason.DISCARDED)
            this.discard()
            return InteractionResult.SUCCESS
         }
      }

      return null
   }

   public open val lastDriver: Entity?
      public open get() {
         val var10000: Level = this.level()
         return EntityFindUtil.findEntity(var10000, this.lastDriverUUID)
      }


   @Deprecated(message = "")
   public open fun setDriverAngle(player: Player) {
      VehicleVecUtils.setDriverAngle(this, player)
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      if (source.is(ModTags.DamageTypes.VEHICLE_IMMUNE)) {
         return false
      } else {
         if (DamageTypeTool.isGunDamage(source) && source.getEntity() != null) {
            val var10000: Entity = source.getEntity()
            if (var10000.getVehicle() === this && !source.is(ModDamageTypes.CUSTOM_EXPLOSION)) {
               return false
            }
         }

         val lastDriver: Entity = if (this is OwnableEntity) (this as OwnableEntity).getOwner() as Entity else this.lastDriver
         val entity: Entity = source.getEntity()
         if (entity != null
            && lastDriver != null
            && SeekTool.IS_FRIENDLY.test(lastDriver, entity)
            && lastDriver.getTeam() != null
            && entity.getTeam() != null
            && entity.getTeam() === lastDriver.getTeam()) {
            val var10: PlayerTeam = entity.getTeam()
            if (!var10.isAllowFriendlyFire()) {
               return false
            }
         }

         if (entity != lastDriver || source.is(ModDamageTypes.VEHICLE_STRIKE) || source.is(ModDamageTypes.CUSTOM_EXPLOSION)) {
            if (this.damageDebugResultReceiver != null) {
               val var11: Player = this.damageDebugResultReceiver
               var11.sendSystemMessage(DamageHandler.INSTANCE.getDamageInfo(this, source, amount) as Component)
            }

            var computedAmount: Float = amount
            if (!source.is(ModTags.DamageTypes.BYPASSES_VEHICLE)) {
               computedAmount = this.getDamageModifier().compute(this, source, amount)
            }

            this.crash = source.is(ModDamageTypes.VEHICLE_STRIKE)
            if (entity != null) {
               val var10001: java.lang.String = entity.getStringUUID()
               this.lastAttackerUUID = var10001
            }

            val projectile: Entity = source.getDirectEntity()
            if (projectile is Projectile) {
               val part: OBB.Part = OBBHitter.Companion.getInstance(projectile).sbw$getCurrentHitPart()
               if (part != null) {
                  when (VehicleEntity.WhenMappings.$EnumSwitchMapping$1[part.ordinal()]) {
                     1 -> this.turretHealth = this.turretHealth - computedAmount
                     2 -> this.leftWheelHealth = this.leftWheelHealth - computedAmount
                     3 -> this.rightWheelHealth = this.rightWheelHealth - computedAmount
                     4 -> this.mainEngineHealth = this.mainEngineHealth - computedAmount
                     5 -> this.subEngineHealth = this.subEngineHealth - computedAmount
                     else -> {}
                  }
               }
            }

            this.lastDamageSource = source
            this.lastDamageStamp = this.level().getGameTime()
            this.onHurt(computedAmount, source.getEntity(), true)
            if (entity is ServerPlayer) {
               ModCriteriaTriggers.VEHICLE_HURT.get().trigger(entity as ServerPlayer, source, computedAmount)
            }

            return super.hurt(source, computedAmount)
         } else {
            return false
         }
      }
   }

   public open fun getDamageModifier(): DamageModifier {
      val var10000: DamageModifier = this.data().damageModifier()
      return var10000
   }

   public open fun getSourceAngle(source: DamageSource, multiplier: Float): Float {
      return VehicleVecUtils.getDamageSourceAngle(this, source, multiplier)
   }

   public open fun heal(pHealAmount: Float) {
      if (this.level() is ServerLevel && this.health > 0.0F) {
         this.health = this.health + pHealAmount
      }
   }

   public open fun onHurt(pHealAmount: Float, attacker: Entity?, send: Boolean) {
      if (this.level() is ServerLevel) {
         val driver: Holder = Holder.direct(ModSounds.INDICATION_VEHICLE.get())
         val var10000: MinecraftServer = this.getServer()

         for (player in var10000.getPlayerList().getPlayers()) {
            if (player == attacker && pHealAmount > 0.0F && this.health > 0.0F && send && this !is DroneEntity) {
               player.connection
                  .send(
                     ClientboundSoundPacket(
                        driver,
                        SoundSource.PLAYERS,
                        player.getX(),
                        player.getEyeY(),
                        player.getZ(),
                        0.25F + 2.75F * pHealAmount / this.getMaxHealth(),
                        this.random.nextFloat() * 0.1F + 0.9F,
                        player.level().random.nextLong()
                     ) as Packet
                  )
                  MinecraftUtil.sendPacket(player as Player, ClientIndicatorMessage(3, 5))
            }
         }

         if (pHealAmount > 0.0F && send) {
            this.repairCoolDown = this.maxRepairCoolDown()

            for (entity in this.getPassengers()) {
               if (entity is ServerPlayer) {
                  (entity as ServerPlayer)
                     .connection
                     .send(
                        ClientboundSoundPacket(
                           driver,
                           SoundSource.PLAYERS,
                           (entity as ServerPlayer).getX(),
                           (entity as ServerPlayer).getEyeY(),
                           (entity as ServerPlayer).getZ(),
                           0.25F + 4.75F * pHealAmount / this.getMaxHealth(),
                           this.random.nextFloat() * 0.1F + 0.6F,
                           (entity as ServerPlayer).level().random.nextLong()
                        ) as Packet
                     )
                  }
            }
         }

         this.health = this.health - org.joml.Math.min(pHealAmount, this.getMaxHealth() + (float)1)
      }

      val var8: Entity = this.lastDriver
      if (this.locked && var8 is Player && !(attacker == var8) && this.hurtWarnCoolDown <= 0 && !this.isWreck) {
         if (this.level() is ServerLevel) {
            (var8 as Player)
               .displayClientMessage(
                  Component.translatable(
                        "tips.superbwarfare.vehicle.lock_hurt",
                        arrayOf(
                           FormatTool.format1D$default(this.getX(), null, 2, null),
                           FormatTool.format1D$default(this.getY(), null, 2, null),
                           FormatTool.format1D$default(this.getZ(), null, 2, null),
                           this.getDisplayName()
                        )
                     )
                     .withStyle(ChatFormatting.YELLOW) as Component,
                  false
               )
            }

         this.hurtWarnCoolDown = 60
      }
   }

   protected open fun updateInWaterStateAndDoFluidPushing(): Boolean {
      if (!this.isInitialized) {
         return super.updateInWaterStateAndDoFluidPushing()
      } else {
         return if (this.tickCount
                  % (
                     if (this.engineInfo is EngineInfo.Ship)
                        1
                        else
                        (
                           if (this.vehicleType != VehicleType.AIRPLANE
                                 && this.vehicleType != VehicleType.HELICOPTER
                                 && this.vehicleType != VehicleType.AIRSHIP)
                              4
                              else
                              20
                        )
                  )
               != 0)
            this.isInWater()
            else
            super.updateInWaterStateAndDoFluidPushing()
         }
   }

   public open fun isInFluidType(predicate: BiPredicate<FluidType, Double>): Boolean {
      val var10000: OBB = this.getCollisionOBB()
      if (var10000 == null) {
         return super.isInFluidType(predicate)
      } else {
         val collisionOBB: OBB = var10000
         val obbAABB: AABB = OBB.Companion.getWorldAABB(var10000).deflate(0.001)
         if (!obbAABB.hasNaN() && !(obbAABB.getSize() <= 0.0)) {
            val level: Level = this.level()
            val minX: Int = Mth.floor(obbAABB.minX)
            val maxX: Int = Mth.ceil(obbAABB.maxX)
            val minY: Int = Mth.floor(obbAABB.minY)
            val maxY: Int = Mth.ceil(obbAABB.maxY)
            val minZ: Int = Mth.floor(obbAABB.minZ)
            val maxZ: Int = Mth.ceil(obbAABB.maxZ)

            for (x in minX..maxX) {
               for (y in minY..maxY) {
                  for (z in minZ..maxZ) {
                     val pos: BlockPos = BlockPos(x, y, z)
                     val fluidState: FluidState = level.getFluidState(pos)
                     if (!fluidState.isEmpty()) {
                        val height: Double = y + fluidState.getHeight(level as BlockGetter, pos)
                        if (height >= obbAABB.minY
                           && OBB.Companion.isColliding(collisionOBB, AABB((double)x, (double)y, (double)z, (double)(x + 1), height, (double)(z + 1)))
                           && predicate.test(fluidState.getFluidType(), height)) {
                           return true
                        }
                     }
                  }
               }
            }

            return false
         } else {
            return super.isInFluidType(predicate)
         }
      }
   }

   public open fun isInLava(): Boolean {
      return if (this.getCollisionOBB() == null) super.isInLava() else this.isInFluidType({ type: FluidType, var1: java.lang.Double ->
         type === NeoForgeMod.LAVA_TYPE.value()
      })
   }

   public open var health: Float
      public open get() {
         val var10000: Any = this.entityData.get(HEALTH)
         return (var10000 as java.lang.Number).floatValue()
      }

      public open set(value) {
         this.entityData.set(HEALTH, RangesKt.coerceIn(value, -this.getMaxHealth() - (float)10, this.getMaxHealth()))
      }


   public open fun getMaxHealth(): Float {
      return this.computed().maxHealth
   }

   public open fun getDecoyReloadTime(): Int {
      return this.computed().decoyReloadTime
   }

   public open fun getTurretMaxHealth(): Float {
      return this.computed().partHealth.turret
   }

   public open fun getLeftWheelMaxHealth(): Float {
      return this.computed().partHealth.leftWheel
   }

   public open fun getRightWheelMaxHealth(): Float {
      return this.computed().partHealth.rightWheel
   }

   public open fun getMainEngineMaxHealth(): Float {
      return this.computed().partHealth.mainEngine
   }

   public open fun getSubEngineMaxHealth(): Float {
      return this.computed().partHealth.subEngine
   }

   @Deprecated(message = "Use vehicle data or getLeft/RightWheelMaxHealth() instead", replaceWith = @ReplaceWith(expression = "computed().partHealth.leftWheel", imports = []))
   public open fun getWheelMaxHealth(): Float {
      return 50.0F
   }

   @Deprecated(message = "Use vehicle data or getMain/SubEngineMaxHealth() instead", replaceWith = @ReplaceWith(expression = "computed().partHealth.mainEngine", imports = []))
   public open fun getEngineMaxHealth(): Float {
      return 50.0F
   }

   public open fun lavaHurt() {
      if (this.tickCount % 10 == 0) {
         val var10001: DamageSource = this.damageSources().lava()
         this.hurt(var10001, 4.0F)
      }
   }

   public open fun makeStuckInBlock(pState: BlockState, pMotionMultiplier: Vec3) {
   }

   protected open fun playStepSound(pPos: BlockPos, pState: BlockState) {
      this.playSound(ModSounds.WHEEL_VEHICLE_STEP.get() as SoundEvent, (float)(this.getDeltaMovement().length() * 0.1), this.random.nextFloat() * 0.15F + 1.05F)
   }

   public open fun canBeCollidedWith(): Boolean {
      return this.enableAABB()
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public open fun skipAttackInteraction(attacker: Entity): Boolean {
      return this.hasPassenger(attacker) || super.skipAttackInteraction(attacker)
   }

   protected open fun canAddPassenger(pPassenger: Entity): Boolean {
      return this.getPassengers().size() < this.maxPassengers
   }

   public open val maxPassengers: Int
      public open get() {
         return this.computed().seats().size()
      }


   public open fun maxRepairCoolDown(): Int {
      return this.computed().repairCooldown
   }

   public open fun repairAmount(): Float {
      return this.computed().repairAmount
   }

   public open fun baseTick() {
      val computed: DefaultVehicleData = this.computed()
      if (this.level().isClientSide) {
         if (this.prevMotion == null) {
            this.prevMotion = this.getDeltaMovement()
         }

         this.fakePitchO = this.fakePitch
         this.fakeRollO = this.fakeRoll
         this.prevPitchAngle = this.pitchAngle
         this.prevRollAngle = this.rollAngle
         if (!this.wasEngineRunning && this.engineRunning()) {
            playEngineSound.accept(this)
            playSwimSound.accept(this)
            if (computed.engineType === EngineType.TRACK) {
               playTrackSound.accept(this)
            }
         }

         if (!this.wasHornWorking && this.hornWorking()) {
            playHornSound.accept(this)
         }

         if (!this.wasStuka && this.stuka() && this.engineInfo is EngineInfo.Aircraft) {
            val var10000: EngineInfo = this.engineInfo
            if ((var10000 as EngineInfo.Aircraft).hasStukaSound) {
               playStukaSound.accept(this)
            }
         }

         if (!this.wasHeliCrash && this.heliCrash()) {
            playHeliCrashSound.accept(this)
         }

         if (!this.wasVehicleSkip && this.vehicleSkip()) {
            playVehicleSkipSound.accept(this)
         }

         if (playFireSound != null) {
            for (deltaX in this.gunDataMap.entrySet()) {
               val deltaZ: java.lang.String = deltaX.getKey() as java.lang.String
               val deltaT: GunData = deltaX.getValue() as GunData
               if ((deltaT.get(GunProp.SOUND_INFO) as SoundInfo).fireSoundInstances != null) {
                  val deltaG: Boolean = deltaT.shootTimer.get() > 0
                  if (!this.weaponFiringState.getOrDefault(deltaZ, false) && deltaG) {
                     val var76: BiConsumer = playFireSound
                     var76.accept(this, deltaZ)
                  }

                  this.weaponFiringState.put(deltaZ, deltaG)
               }
            }
         }
      } else {
         val var30: java.util.Map = this.gunDataMap
         if (CollectionsKt.firstOrNull(var30.values()) as GunData != null) {
            if (this.tickCount - this.envRateCachedTick >= 4) {
               var var77: VehicleEntity = this
               val var38: GunData = CollectionsKt.firstOrNull(var30.values()) as GunData
               val var10001: Double
               if (var38 != null) {
                  val var28: Double = GunEventHandler.INSTANCE.computeEnvironmentRate(this, var38)
                  var77 = this
                  var10001 = var28
               } else {
                  var10001 = 1.0
               }

               var77.cachedEnvRate = var10001
               this.envRateCachedTick = this.tickCount
            }

            val var39: java.util.Iterator = var30.entrySet().iterator()

            while (var39.hasNext()) {
               GunEventHandler.INSTANCE.gunTick(this, (var39.next() as Entry).getValue() as GunData, true, this.cachedEnvRate)
            }
         }

         this.entityData.set(GUN_DATA_MAP, var30, true)
      }

      this.wasEngineRunning = this.engineRunning()
      this.wasHornWorking = this.hornWorking()
      this.wasStuka = this.stuka()
      this.wasHeliCrash = this.heliCrash()
      this.wasVehicleSkip = this.vehicleSkip()
      this.prevRoll = this.roll
      this.turretYRotO = this.turretYRot
      this.turretXRotO = this.turretXRot
      this.gunYRotO = this.gunYRot
      this.gunXRotO = this.gunXRot
      this.leftWheelRotO = this.leftWheelRot
      this.rightWheelRotO = this.rightWheelRot
      this.leftTrackO = this.leftTrack
      this.rightTrackO = this.rightTrack
      this.rudderRotO = this.rudderRot
      this.propellerRotO = this.propellerRot
      this.recoilShakeO = this.recoilShake
      if (this.jumpCoolDown > 0 && this.onGround()) {
         this.jumpCoolDown = this.jumpCoolDown + -1
      }

      this.lastTickSpeed = Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y + 0.06, this.getDeltaMovement().z).length()
      this.lastTickVerticalSpeed = this.getDeltaMovement().y + 0.06
      if (this.collisionCoolDown > 0) {
         this.collisionCoolDown = this.collisionCoolDown + -1
      }

      this.laserScaleO = this.laserScale
      this.flap1LRotO = this.flap1LRot
      this.flap1RRotO = this.flap1RRot
      this.flap1L2RotO = this.flap1L2Rot
      this.flap1R2RotO = this.flap1R2Rot
      this.flap2LRotO = this.flap2LRot
      this.flap2RRotO = this.flap2RRot
      this.flap3RotO = this.flap3Rot
      var var85: Vec3 = this.getDeltaMovement()
      this.deltaMovementO = var85
      var85 = this.position()
      this.positionO = var85
      this.absoluteSpeedO = this.absoluteSpeed
      super.baseTick()
      if (this.laserScale > 0.0F) {
         this.laserScale = org.joml.Math.max(this.laserScale - 0.1F, 0.0F)
         this.laserScale = this.laserScale * 0.9F
      }

      if (this.laserScale == 0.0F) {
         this.laserLength = 0.0F
      }

      if (this.repairCoolDown > 0) {
         this.repairCoolDown = this.repairCoolDown + -1
      }

      if (this.hurtWarnCoolDown > 0) {
         this.hurtWarnCoolDown = this.hurtWarnCoolDown + -1
      }

      if (this.health >= this.getMaxHealth()) {
         this.repairCoolDown = this.maxRepairCoolDown()
      }

      // $VF: Unable to resugar Kotlin loop from Java for loop
      var35 = org.joml.Math.abs(this.getYRot() - this.yRotO)
      while (true) {
         if (this.getYRot() > 180.0F) break
         this.setYRot(this.getYRot() - 360.0F)

         this.yRotO = this.getYRot() - var35
      }

      while (this.getYRot() <= -180.0F) {
         this.setYRot(this.getYRot() + 360.0F)
         this.yRotO = var35 + this.getYRot()
      }

      // $VF: Unable to resugar Kotlin loop from Java for loop
      var37 = org.joml.Math.abs(this.getXRot() - this.xRotO)
      while (true) {
         if (this.getXRot() > 180.0F) break
         this.setXRot(this.getXRot() - 360.0F)

         this.xRotO = this.getXRot() - var37
      }

      while (this.getXRot() <= -180.0F) {
         this.setXRot(this.getXRot() + 360.0F)
         this.xRotO = var37 + this.getXRot()
      }

      val var40: Float = org.joml.Math.abs(this.roll - this.prevRoll)

      while (this.roll > 180.0F) {
         this.setZRot(this.roll - 360.0F)
         this.prevRoll = this.roll - var40
      }

      while (this.roll <= -180.0F) {
         this.setZRot(this.roll + 360.0F)
         this.prevRoll = var40 + this.roll
      }

      this.handleClientSync()
      if (this.level() is ServerLevel && this.health <= 0.0F && !this.isWreck) {
         this.isWreck = true
         this.destroy()
      }

      if (this.isWreck) {
         if ((this.vehicleType === VehicleType.AIRPLANE || this.vehicleType === VehicleType.HELICOPTER || this.vehicleType === VehicleType.AIRSHIP)
            && (this.onGround() || this.isInFluidType())
            && !this.sympatheticDetonated) {
            this.sympatheticDetonated = true
            val var41: DestroyInfo = computed.destroyInfo
            if (var41.explodePassengers) {
               if (this.crash && var41.crashPassengers) {
                  this.crashPassengers()
               } else {
                  this.explodePassengers()
               }
            }

            this.vehicleExplosion(var41)
            this.ejectPassengers()
         }

         if (this.health <= -this.getMaxHealth()) {
            this.discard()
            this.createCustomExplosion().radius(5.0F).damage(1.0F).keepBlock().explode()
            this.generateWreckageLoot()
         }

         if (this.vehicleType != VehicleType.AIRPLANE && this.vehicleType != VehicleType.HELICOPTER && this.vehicleType != VehicleType.AIRSHIP) {
            this.ejectPassengers()
         }
      }

      this.travel()
      this.towedTick()
      this.towingTick()
      this.vehicleRadar()
      if (!this.onGround() && this.engineStartOver && this.energy > 1024 && !this.isWreck) {
         val var78: java.util.List = this.getPassengers()
         if (!var78.isEmpty() && computed.engineType === EngineType.AIRCRAFT && this.loiterActive) {
            VehicleEngineUtils.aircraftLoiter(this)
         }
      }

      if (this.health <= computed.selfHurtPercent * this.getMaxHealth()) {
         this.onHurt(computed.selfHurtAmount, this.lastAttacker, false)
      } else if (this.repairCoolDown == 0 && this.health > 0.0F) {
         this.heal(this.repairAmount())
      }

      if (this.maxPassengers > 0 && this.getFirstPassenger() != null) {
         val var87: Entity = this.getFirstPassenger()
         val var88: java.lang.String = var87.getStringUUID()
         this.lastDriverUUID = var88
      }

      if (this.getPassengers().isEmpty()) {
         val var42: Int = this.noPassengerTime++
         if (this.noPassengerTime > 200 && !this.locked) {
            this.lastDriverUUID = "undefined"
         }
      } else {
         this.noPassengerTime = 0
      }

      this.mouseMoveSpeedX = this.mouseMoveSpeedX * 0.95F
      this.mouseMoveSpeedY = this.mouseMoveSpeedY * 0.95F
      if (this.hasTurret()) {
         val var43: Entity = this.getNthEntity(this.turretControllerIndex)
         if (var43 is Player) {
            this.adjustTurretAngle()
         } else if (var43 is Mob) {
            this.turretAutoAimFromUuid(this.aiTurretTargetUUID, var43 as LivingEntity)
         }

         if (var43 == null) {
            this.turretYRotLock = 0.0F
         }
      }

      if (this.hasPassengerWeaponStation()) {
         val var44: Entity = this.getNthEntity(this.passengerWeaponStationControllerIndex)
         if (var44 is Player || var44 == null) {
            this.adjustWeaponControllerAngle()
         } else if (var44 is Mob) {
            this.passengerWeaponAutoAimFormUuid(this.aiPassengerWeaponTargetUUID, var44 as LivingEntity)
         }
      }

      var var45: Int = 0

      for (var48 in this.data().getDefault().seats().size()..var45) {
         val var50: Entity = this.getNthEntity(var45)
         if (var50 is Mob
            && this.canShoot(var50 as LivingEntity)
            && (var50 as Mob).getTarget() != null
            && this.getGunData(var50) != null
            && (var50 as Mob).level() is ServerLevel) {
            val var79: LivingEntity = (var50 as Mob).getTarget()
            (var50 as Mob).lookAt(var79 as Entity, 30.0F, 30.0F)
            if (this.tickCount % (int)org.joml.Math.ceil(20.0F / ((float)this.vehicleWeaponRpm(var50 as LivingEntity) / (float)60)) == 0
               && this.canShoot(var50 as LivingEntity)) {
               val var80: Vec3 = this.getShootDirectionForHud(var50, 1.0F)
               var85 = this.getShootPos(var50, 1.0F).vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(var79 as Entity, 1.0F))
               if (VectorToolKt.angleTo(var80, var85) < 4.0) {
                  this.vehicleShoot(var50 as LivingEntity, var79.getUUID(), null)
               }
            }
         }

         if (var50 is Player && this.level() is ServerLevel && this.tickCount % 20 == 0) {
            val var56: GunData = this.getGunData(var50)
            if (var56 != null) {
               if (GunData.selectedAmmoConsumer$default(var56, null, 1, null).type === AmmoConsumer.AmmoConsumeType.ENERGY) {
                  if (!this.canConsume(var56.get(GunProp.AMMO_COST_PER_SHOOT).intValue())) {
                     (var50 as Player).displayClientMessage(Component.translatable("tips.superbwarfare.not.enough.energy") as Component, true)
                  }
               } else if (this.getAmmoCount(var50 as LivingEntity) < var56.get(GunProp.AMMO_COST_PER_SHOOT).intValue()) {
                  val var64: ItemStack = GunData.selectedAmmoConsumer$default(var56, null, 1, null).stack()
                  if (!(var64 == ItemStack.EMPTY) && !InventoryTool.hasCreativeAmmoBox(this) && !var56.reloading()) {
                     (var50 as Player)
                        .displayClientMessage(
                           Component.translatable("tips.superbwarfare.need.ammo")
                              .append(Component.literal("[").append(var64.getHoverName()).append("]").withStyle(ChatFormatting.YELLOW) as Component) as Component,
                           true
                        )
                     }
               }
            }
         }
      }

      val var46: Float = Math.abs(this.turretYRot - this.turretYRotO)

      while (this.turretYRot > 360.0F) {
         this.turretYRot = this.turretYRot - 720.0F
         this.turretYRotO = this.turretYRot - var46
      }

      while (this.turretYRot <= -360.0F) {
         this.turretYRot = this.turretYRot + 720.0F
         this.turretYRotO = var46 + this.turretYRot
      }

      val var49: Float = Math.abs(this.gunYRot - this.gunYRotO)

      while (this.gunYRot > 180.0F) {
         this.gunYRot = this.gunYRot - 360.0F
         this.gunYRotO = this.gunYRot - var46
      }

      while (this.gunYRot <= -180.0F) {
         this.gunYRot = this.gunYRot + 360.0F
         this.gunYRotO = var49 + this.gunYRot
      }

      if (this.cannonRecoilTime > 0) {
         this.cannonRecoilTime = this.cannonRecoilTime - 1
      }

      this.recoilShake = (double)Mth.abs(this.cannonRecoilForce)
         * 7.0E-7
         * Math.pow((double)this.cannonRecoilTime, 4.0)
         * Math.sin((Math.PI / 5) * ((double)this.cannonRecoilTime - 2.5))
         this.cannonRecoilForce = this.cannonRecoilForce * 0.93F
      if (this.tickCount % 4 == 0) {
         this.clearArrow()
         this.preventStacking()
         this.moveOnDragonTeeth()
         this.collideBlocks()
      }

      this.supportEntities()
      this.crushEntities()
      var85 = this.getDeltaMovement().add(0.0, -computed.gravity, 0.0)
      this.setDeltaMovement(var85)
      val var91: MoverType = MoverType.SELF
      val var10002: Vec3 = this.getDeltaMovement()
      this.move(var91, var10002)
      if (!this.level().isClientSide && this.isAlive()) {
         if (this.onGround() && this.isWreck) {
            ServerSyncedEntityHandler.unregister(this)
         } else {
            val var81: Int = this.tickCount
            val var92: Any = SyncConfig.SYNC_ENTITY_INTERVAL.get()
            if (var81 % (var92 as java.lang.Number).intValue() == 0) {
               ServerSyncedEntityHandler.register$default(this, null, 2, null)
               val var51: MinecraftServer = this.getServer()
               if (var51 != null) {
                  val var57: ResourceLocation = this.level().dimension().location()
                  val var65: EntityRelationSyncMessage = EntityRelationSyncMessage(var57, CollectionsKt.listOf(this.getId()), null, null, 12, null)

                  for (sinYaw in var51.getPlayerList().getPlayers()) {
                     if (sinYaw.isAlive() && SeekTool.IS_FRIENDLY.test(sinYaw, this)) {
                        MinecraftUtil.sendPacketTo(sinYaw as Player, var65)
                     }
                  }
               }
            }
         }
      }

      if (this.hasEnergyStorage() && this.tickCount % 20 == 0) {
         val var82: java.util.Iterator = this.inventory.getItems().iterator()
         val var52: java.util.Iterator = var82

         while (var52.hasNext()) {
            val var58: ItemStack = var52.next() as ItemStack
            val var66: Int = this.maxEnergy - this.energy
            if (var66 <= 0) {
               break
            }

            val var83: IEnergyStorage = var58.getCapability(EnergyStorage.ITEM) as IEnergyStorage
            if (var83 != null) {
               val var70: Int = var83.getEnergyStored()
               if (var70 > 0) {
                  this.energy = this.energy + var83.extractEnergy(org.joml.Math.min(var70, var66), false)
               }
            }
         }
      }

      if (this.level() is ServerLevel && (this.inventoryDirty || this.tickCount % 100 == 0)) {
         this.inventoryDirty = false
         this.updateBackupAmmoCount()
      }

      this.hornVolume = this.hornVolume * 0.5F
      if (this.hasDecoy() && this.level() is ServerLevel) {
         this.decoyItemCount = this.countDecoyItem()
         val var53: Boolean = this.hasCreativeAmmoBoxCached()
         if (this.hasSmokeDecoy()) {
            this.releaseSmokeDecoy(this.getTurretVector(1.0F))
         } else {
            this.releaseDecoy()
         }

         if (this.decoyReloadCoolDown > 0) {
            if ((this.decoyItemCount > 0 || var53) && this.decoyCount == 0) {
               val var59: Int = this.decoyReloadCoolDown
               this.decoyReloadCoolDown = var59 + -1
               var59
            } else {
               this.decoyReloadCoolDown = this.getDecoyReloadTime()
            }
         }

         if (this.decoyReloadCoolDown == 0 && (this.decoyItemCount > 0 || var53) && this.decoyCount == 0) {
            VehicleWeaponUtils.reloadDecoy(this)
         }
      }

      val var54: java.util.List = computed.terrainCompat
      if (!var54.isEmpty()
         && (this.vehicleType != VehicleType.AIRPLANE && this.vehicleType != VehicleType.HELICOPTER && this.vehicleType != VehicleType.AIRSHIP || !this.isWreck)
         )
       {
         this.terrainCompact(var54)
      }

      if (this.leftTrack < 0.0F) {
         this.leftTrackO = (float)this.getTrackAnimationLength()
         this.leftTrack = (float)this.getTrackAnimationLength()
      }

      if (this.leftTrack > this.getTrackAnimationLength()) {
         this.leftTrackO = 0.0F
         this.leftTrack = 0.0F
      }

      if (this.rightTrack < 0.0F) {
         this.rightTrackO = (float)this.getTrackAnimationLength()
         this.rightTrack = (float)this.getTrackAnimationLength()
      }

      if (this.rightTrack > this.getTrackAnimationLength()) {
         this.rightTrackO = 0.0F
         this.rightTrack = 0.0F
      }

      if (this.turretBurnTimer > 0) {
         this.turretBurnTimer = this.turretBurnTimer + -1
      }

      if (this.level().isClientSide) {
         this.absoluteSpeedLerp = Mth.lerp(0.2, this.absoluteSpeedLerp, this.positionO.vectorTo(this.position()).length())
         this.absoluteSpeed = this.absoluteSpeedLerp
         this.fakeRoll *= 0.8F
         this.fakePitch *= 0.8F
         if (this.prevMotion != null) {
            val var61: Vec3 = this.getDeltaMovement()
            var var67: Vec3
            val var84: Vec3 = var67 = if (this.prevMotion != null) var61.subtract(this.prevMotion) else null
            if (var84 != null && var84.length() > 0.02) {
               var67 = var84.normalize().scale(0.02)
            }

            val var69: Float = this.getYRot()
            val var71: Float = Mth.sin(var69 * (float) (Math.PI / 180.0))
            val var73: Float = Mth.cos(var69 * (float) (Math.PI / 180.0))
            val var75: Vec3 = Vec3(-var71, 0.0, var73)
            val right: Vec3 = Vec3(-var73, 0.0, -var71)
            val accelForward: Double = var67.multiply(1.0, 0.0, 1.0).dot(var75)
            val accelRight: Double = var67.multiply(1.0, 0.0, 1.0).dot(right)
            this.pitchVelocity += (
                  (float) (Math.PI * 4) * (float) (Math.PI * 4) * ((float)(15 * accelForward) - this.pitchAngle)
                     - 2 * 0.6F * (float) (Math.PI * 4) * this.pitchVelocity
               )
               * 0.05F
               this.pitchAngle = this.pitchAngle + this.pitchVelocity * 0.05F
            this.rollVelocity += (
                  (float) (Math.PI * 4) * (float) (Math.PI * 4) * ((float)(20 * accelRight) - this.rollAngle)
                     - 2 * 0.6F * (float) (Math.PI * 4) * this.rollVelocity
               )
               * 0.05F
               this.rollAngle = this.rollAngle + this.rollVelocity * 0.05F
            this.prevMotion = var61
            this.fakePitch = this.fakePitch - this.pitchAngle * computed.inertiaRotateRate
            this.fakeRoll = this.fakeRoll - this.rollAngle * computed.inertiaRotateRate
         }
      }

      this.lowHealthWarning()
      if (!this.enableAABB()) {
         this.handlePartDamaged(this)
         this.handlePartHealth()
         this.updateOBB()
         this.refreshBoundingBoxFromOBBs()
      }

      if (this.level() is ServerLevel && VehicleConfig.VEHICLE_CHUNK_LOADING.get() as java.lang.Boolean && computed.keepChunkLoaded) {
         var85 = this.position()
         this.keepChunkLoaded(var85)
         var85 = this.position().add(this.getDeltaMovement().normalize().scale(16.0))
         this.keepChunkLoaded(var85)
      }
   }

   public fun hasCreativeAmmoBoxCached(): Boolean {
      if (this.tickCount != this.creativeAmmoBoxCacheTick) {
         this.cachedCreativeAmmoBox = InventoryTool.hasCreativeAmmoBox(this)
         this.creativeAmmoBoxCacheTick = this.tickCount
      }

      return this.cachedCreativeAmmoBox
   }

   public open fun towedTick() {
      VehicleMotionUtils.towedTick(this)
   }

   public open fun towingTick() {
      VehicleMotionUtils.towingTick(this)
   }

   private fun keepChunkLoaded(chunkPos: ChunkPos) {
      val var10000: Level = this.level()
      (var10000 as ServerLevel).getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, chunkPos, 3, this.getId())
   }

   public open fun keepChunkLoaded(position: Vec3) {
      val currentChunk: ChunkPos = ChunkPos(BlockPos.containing(position as Position))
      this.keepChunkLoaded(currentChunk)
      val aheadChunk: ChunkPos = ChunkPos(BlockPos.containing(position.add(this.getDeltaMovement().normalize().scale(16.0)) as Position))
      if (!(aheadChunk == currentChunk)) {
         this.keepChunkLoaded(aheadChunk)
      }
   }

   public fun vehicleRadar() {
      if (SyncConfig.SYNC_ENTITY_OVER_RANGE.get() as java.lang.Boolean) {
         val var10000: ObjectToList = this.computed().radar
         if (var10000 != null) {
            val level: Level = this.level()
            if (level is ServerLevel) {
               val var11: Level = this.level()
               val player: Player = EntityFindUtil.findPlayer(var11, this.lastDriverUUID)
               if (player != null) {
                  for (radarInfo in var10000) {
                     val baseYRot: Double = -VehicleVecUtils.getYRotFromVector(this.getRadarVec(1.0F, radarInfo.direction)) + 180
                     val var10003: Vec3 = this.position()
                     val config: RadarScanner.RadarConfig = RadarScanner.RadarConfig(
                        player,
                        var10003,
                        radarInfo.range,
                        radarInfo.angle,
                        baseYRot,
                        radarInfo.rotateSpeed,
                        RadarScanner.SearchType.VEHICLES,
                        radarInfo.minTargetHeight,
                        radarInfo.maxTargetHeight,
                        radarInfo.shareWithTeammates,
                        false,
                        "vehicle_${this.getId()}",
                        radarInfo.affectedByStealthTarget
                     )
                     RadarScanner.INSTANCE.sendRadarConfig(config, level as ServerLevel)
                     RadarScanner.INSTANCE.scan(level as ServerLevel, config).sendToClients(player, level as ServerLevel, config.shareWithTeammates)
                  }
               }
            }
         }
      }
   }

   public fun getRadarVec(partialTicks: Float, stringOrVec3: StringOrVec3?): Vec3 {
      if (stringOrVec3 == null) {
         val var9: Vec3 = this.getViewVector(partialTicks)
         return var9
      } else if (stringOrVec3.isString) {
         val var10001: java.lang.String = stringOrVec3.string
         return this.getVectorFromString(var10001, partialTicks)
      } else {
         var var10000: Vec3 = stringOrVec3.vec3
         val worldPosition: Vector4d = VehicleVecUtils.transformPosition(
            this.getVehicleTransform(partialTicks), var10000.x + stringOrVec3.vec3.x, var10000.y + stringOrVec3.vec3.y, var10000.z + stringOrVec3.vec3.z
         )
         val worldPositionO: Vector4d = VehicleVecUtils.transformPosition(this.getVehicleTransform(partialTicks), var10000.x, var10000.y, var10000.z)
         var10000 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z).vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z)).normalize()
         return var10000
      }
   }

   public open fun canFreeze(): Boolean {
      return false
   }

   public fun checkObbOnGroundCached(): Boolean {
      if (this.tickCount - this.obbOnGroundCacheTick >= 2) {
         this.cachedObbOnGround = VehicleMotionUtils.checkObbOnGround(this)
         this.obbOnGroundCacheTick = this.tickCount
      }

      return this.cachedObbOnGround
   }

   public open fun updateOBB() {
      val transformCache: HashMap = HashMap(4)

      for (`element$iv` in this.obb) {
         val obbInfo: OBBInfo = `element$iv` as OBBInfo
         val obb: java.util.Map = transformCache
         var worldPos: Any = obbInfo.transform
         val `value$iv`: Any = obb.get(worldPos)
         val var10000: Any
         if (`value$iv` == null) {
            val `answer$iv`: Any = this.getTransformFromString(obbInfo.transform)
            obb.put(worldPos, `answer$iv`)
            var10000 = `answer$iv`
         } else {
            var10000 = `value$iv`
         }

         val transform: Matrix4d = var10000 as Matrix4d
         val var15: OBB = obbInfo.getOBB()
         worldPos = this.transformPosition(transform, obbInfo.position.x, obbInfo.position.y, obbInfo.position.z)
         if (this.hasTurret()
            && this.sympatheticDetonated
            && (StringsKt.equals$default(obbInfo.transform, "Turret", false, 2, null) || StringsKt.equals$default(obbInfo.transform, "Barrel", false, 2, null))
            )
          {
            var15.setExtents(Vector3d(0.0, 0.0, 0.0))
         }

         var15.center.set(VectorToolKt.toVector3d(Vec3(((Vector4d)worldPos).x, ((Vector4d)worldPos).y, ((Vector4d)worldPos).z)) as Vector3dc)
         var15.updateRotation(this.getRotationFromString(obbInfo.rotation))
         val var17: Vec3 = obbInfo.customRotate
         var15.rotation.mul(Quaterniond(Axis.YP.rotationDegrees((float)var17.y) as Quaternionfc) as Quaterniondc)
         var15.rotation.mul(Quaterniond(Axis.XP.rotationDegrees((float)var17.x) as Quaternionfc) as Quaterniondc)
         var15.rotation.mul(Quaterniond(Axis.ZP.rotationDegrees((float)var17.z) as Quaternionfc) as Quaterniondc)
      }
   }

   public open val shootSoundInstance: SoundEvent?
      public open get() {
         for (gunData in this.gunDataMap.values()) {
            val instance: SoundEvent = (gunData.get(GunProp.SOUND_INFO) as SoundInfo).fireSoundInstances
            if (instance != null) {
               return instance
            }
         }

         return SoundEvents.EMPTY
      }


   public open fun getShootSoundInstance(weaponName: String): SoundEvent {
      val var10000: GunData = this.getGunData(weaponName)
      if (var10000 == null) {
         val var4: SoundEvent = SoundEvents.EMPTY
         return var4
      } else {
         var var3: SoundEvent = (var10000.get(GunProp.SOUND_INFO) as SoundInfo).fireSoundInstances
         if (var3 == null) {
            var3 = SoundEvents.EMPTY
         }

         return var3
      }
   }

   public open fun isWeaponFiring(weaponName: String): Boolean {
      val var10000: GunData = this.getGunData(weaponName)
      return var10000 != null && var10000.shootTimer.get() > 0
   }

   public open fun weaponShootingVolume(weaponName: String): Float {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0.0F else var10000.shootTimer.get() * 0.25F
   }

   public open fun weaponShootingPitch(weaponName: String): Float {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null)
         1.0F
         else
         (float)(0.98F + var10000.shootTimer.get() * 0.01F - (if (var10000.heat.get() > 80.0) (var10000.heat.get() - 80) * 0.01 else 0.0))
      }

   public open val isFiring: Boolean
      public open get() {
         var seatIndex: Int = 0

         for (var2 in this.computed().seats().size()..seatIndex) {
            val var10000: GunData = this.getGunData(seatIndex)
            if (var10000 != null && (var10000.get(GunProp.SOUND_INFO) as SoundInfo).fireSoundInstances != null && var10000.shootTimer.get() > 0) {
               return true
            }
         }

         return false
      }


   public open fun shootingVolume(): Float {
      var seatIndex: Int = 0

      for (var2 in this.computed().seats().size()..seatIndex) {
         val var10000: GunData = this.getGunData(seatIndex)
         if (var10000 != null && (var10000.get(GunProp.SOUND_INFO) as SoundInfo).fireSoundInstances != null) {
            return var10000.shootTimer.get() * 0.25F
         }
      }

      return 0.0F
   }

   public open fun shootingPitch(): Float {
      var seatIndex: Int = 0

      for (var2 in this.computed().seats().size()..seatIndex) {
         val var10000: GunData = this.getGunData(seatIndex)
         if (var10000 != null && (var10000.get(GunProp.SOUND_INFO) as SoundInfo).fireSoundInstances != null) {
            return (float)(0.98F + var10000.shootTimer.get() * 0.01F - (if (var10000.heat.get() > 80.0) (var10000.heat.get() - 80) * 0.01 else 0.0))
         }
      }

      return 1.0F
   }

   protected fun updateBackupAmmoCount() {
      var i: Int = 0

      for (var2 in this.maxPassengers..i) {
         val var10000: GunData = this.getGunData(i)
         if (var10000 != null) {
            if (!var10000.useBackpackAmmo()) {
               if (var10000.backupAmmoCount.get() != 0) {
                  this.modifyGunData(i, { it: GunData ->
                     it.backupAmmoCount.reset()
                  })
               }
            } else {
               var10000.cachedBackupAmmo = -1
               val count: Int = var10000.countBackupAmmo(this.ammoSupplier)
               if (var10000.backupAmmoCount.get() != count) {
                  this.modifyGunData(i, { it: GunData ->
                     it.backupAmmoCount.set(`$count`)
                  })
               }
            }
         }
      }
   }

   public open val ammoSupplier: Entity
      public open get() {
         return this
      }


   public open fun handlePartDamaged(obbEntity: OBBEntity) {
      VehicleEffectUtils.handlePartDamaged(this, obbEntity)
   }

   public open fun handlePartHealth() {
      VehicleEffectUtils.handlePartHealth(this)
   }

   public open fun addRandomParticle(particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, speed: Float, count: Int) {
      VehicleEffectUtils.addRandomParticle(this, particleOptions, pos, randomPos, level, speed, count)
   }

   public open fun addRandomParticle(particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, count: Int, vec3: Vec3) {
      VehicleEffectUtils.addRandomParticle(this, particleOptions, pos, randomPos, level, count, vec3)
   }

   public open fun defaultPartDamageEffect(pos: Vec3) {
      VehicleEffectUtils.defaultPartDamageEffect(this, pos)
   }

   public open fun onTurretDamaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public open fun onLeftWheelDamaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public open fun onRightWheelDamaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public open fun onEngine1Damaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public open fun onEngine2Damaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public open fun clearArrow() {
      if (this.tickCount % 5 == 0) {
         val `$this$forEach$iv`: java.util.List = this.level().getEntities(this, this.getBoundingBox().inflate(0.0, 0.5, 0.0), { p0: Any ->
            `$tmp0`(p0)
         })

         for (`element$iv` in `$this$forEach$iv`) {
            (`element$iv` as Entity).discard()
         }
      }
   }

   public open fun lowHealthWarning() {
      VehicleEffectUtils.lowHealthWarning(this)
   }

   public open fun turretBurnEffectPos(): Vec3? {
      return VehicleEffectUtils.turretBurnEffectPos(this)
   }

   public open fun playLowHealthParticle() {
      VehicleEffectUtils.playLowHealthParticle(this)
   }

   public open fun adjustTurretAngle() {
      VehicleWeaponUtils.adjustTurretAngle(this)
   }

   public open fun getSelectedWeapon(seatIndex: Int): Int {
      val var2: java.util.List = this.selectedWeapon
      return ((if (0 <= seatIndex && seatIndex < var2.size()) var2.get(seatIndex) else -1) as java.lang.Number).intValue()
   }

   public open fun turretAutoAimFromVector(shootVec: Vec3) {
      VehicleWeaponUtils.turretAutoAimFromVector(this, shootVec)
   }

   public open fun turretAutoAimFromUuid(uuid: String, pLiving: LivingEntity) {
      VehicleWeaponUtils.turretAutoAimFromUuid(this, uuid, pLiving)
   }

   public open fun onPassengerTurned(entity: Entity) {
      this.clampRotation(entity)
   }

   public open val customTurretMinPitch: Float
      public open get() {
         return 0.0F
      }


   public open val customTurretMaxPitch: Float
      public open get() {
         return 0.0F
      }


   private fun clampRotation(entity: Entity) {
      val index: Int = this.getSeatIndex(entity)
      val seats: java.util.List = this.computed().seats()
      if (index >= 0 && index < seats.size()) {
         val seat: SeatInfo = seats.get(index) as SeatInfo
         var vec3: Vec3 = this.getTransformDirection(1.0F, entity)
         if (seat.transform == "Barrel" && this.turretControllerIndex == this.getSeatIndex(entity)
            || seat.transform == "WeaponStationBarrel" && this.passengerWeaponStationControllerIndex == this.getSeatIndex(entity)) {
            vec3 = this.getTransformDirectionFromString(1.0F, entity, "Turret")
         }

         val minPitch: Float = -seat.maxPitch + this.customTurretMaxPitch
         val maxPitch: Float = -seat.minPitch - this.customTurretMinPitch
         val f: Float = (float)Mth.wrapDegrees((double)entity.getXRot() - -VehicleVecUtils.getXRotFromVector(vec3))
         val f1: Float = Mth.clamp(f, minPitch, maxPitch)
         entity.xRotO += f1 - f
         entity.setXRot(entity.getXRot() + f1 - f)
         val minYaw: Float = seat.minYaw
         val maxYaw: Float = seat.maxYaw
         val f2: Float = (float)Mth.wrapDegrees((double)entity.getYRot() - -VehicleVecUtils.getYRotFromVector(vec3))
         val f3: Float = Mth.clamp(f2, minYaw, maxYaw)
         entity.yRotO += f3 - f2
         entity.setYRot(entity.getYRot() + f3 - f2)
         if (seat.transform == "Turret" && this.turretControllerIndex == this.getSeatIndex(entity)) {
            if (!entity.level().isClientSide) {
               return
            }

            if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
               return
            }

            val f4: Float = (float)Mth.wrapDegrees((double)entity.getYRot() - -VehicleVecUtils.getYRotFromVector(vec3))
            val f5: Float = Mth.clamp(f2, -16.0F, 16.0F)
            entity.yRotO += f5 - f4
            entity.setYRot(entity.getYRot() + f5 - f4)
         }
      }
   }

   public open fun copyEntityData(entity: Entity) {
      entity.setYRot(entity.getYRot() + this.destroyRot)
      val seat: SeatInfo = this.computed().seats().get(this.getSeatIndex(entity))
      val yaw: Float = -((float)VehicleVecUtils.getYRotFromVector(this.getTransformDirection(1.0F, entity)))
      if (seat.rotateWithVehicle) {
         entity.setYRot(entity.getYRot() + Mth.wrapDegrees(this.getYRot() - this.yRotO))
      }

      if ((seat.transform == "Vehicle" || seat.transform == "VehicleFlat") && !seat.canRotateHead) {
         entity.setYRot(yaw)
      }

      if (!seat.canRotateBody) {
         entity.setYBodyRot(yaw)
      }
   }

   public open fun getTransformDirection(ticks: Float, entity: Entity): Vec3 {
      val seat: SeatInfo = this.computed().seats().get(this.getSeatIndex(entity))
      val transform: Matrix4d = this.getTransformFromString(seat.transform, ticks).rotate(Axis.YP.rotationDegrees(-seat.orientation) as Quaternionfc)
      val posO: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val pos: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(posO.x, posO.y, posO.z).vectorTo(Vec3(pos.x, pos.y, pos.z))
      return var10000
   }

   public open fun getTransformDirectionNoOrientation(ticks: Float, entity: Entity): Vec3 {
      val transform: Matrix4d = this.getTransformFromString(this.computed().seats().get(this.getSeatIndex(entity)).transform, ticks)
      val posO: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val pos: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(posO.x, posO.y, posO.z).vectorTo(Vec3(pos.x, pos.y, pos.z))
      return var10000
   }

   public open fun getTransformDirectionFromString(ticks: Float, entity: Entity, string: String): Vec3 {
      val transform: Matrix4d = this.getTransformFromString(string, ticks)
         .rotate(Axis.YP.rotationDegrees(-(this.computed().seats().get(this.getSeatIndex(entity)) as SeatInfo).orientation) as Quaternionfc)
         val posO: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val pos: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(posO.x, posO.y, posO.z).vectorTo(Vec3(pos.x, pos.y, pos.z))
      return var10000
   }

   public open fun positionRider(passenger: Entity, callback: MoveFunction) {
      if (this.hasPassenger(passenger)) {
         val index: Int = this.getSeatIndex(passenger)
         val seats: java.util.List = this.computed().seats()
         if (index >= 0 && index < seats.size()) {
            val seat: SeatInfo = seats.get(index) as SeatInfo
            this.passengerPos(passenger, callback, seat.position, seat.transform)
         }
      }
   }

   public open fun passengerPos(passenger: Entity, callback: MoveFunction, vec3: Vec3, string: String?) {
      val worldPosition: Vector4d = this.transformPosition(this.getTransformFromString(string), vec3.x, vec3.y, vec3.z)
      val var10000: EntityType = passenger.getType()
      val yOffset: Double = VehicleConfig.getPassengerYOffset(var10000)
      passenger.setPos(worldPosition.x, worldPosition.y + yOffset, worldPosition.z)
      callback.accept(passenger, worldPosition.x, worldPosition.y + yOffset, worldPosition.z)
      this.copyEntityData(passenger)
   }

   protected fun registerTransforms() {
      this.positionTransform.put("VehicleFlat", { partialTicks: java.lang.Float ->
         `this$0`.getVehicleFlatTransform(partialTicks)
      })
      this.positionTransform.put("Turret", { partialTicks: java.lang.Float ->
         `this$0`.getTurretTransform(partialTicks)
      })
      this.positionTransform.put("Barrel", { partialTicks: java.lang.Float ->
         `this$0`.getBarrelTransform(partialTicks)
      })
      this.positionTransform.put("WeaponStation", { partialTicks: java.lang.Float ->
         `this$0`.getGunTransform(partialTicks)
      })
      this.positionTransform.put("WeaponStationBarrel", { partialTicks: java.lang.Float ->
         `this$0`.getPassengerWeaponStationBarrelTransform(partialTicks)
      })
      this.positionTransform.put("Default", { ticks: java.lang.Float ->
         `this$0`.getVehicleTransform(ticks)
      })
      this.vectorTransform.put("Turret", { pPartialTicks: java.lang.Float ->
         `this$0`.getTurretVector(pPartialTicks)
      })
      this.vectorTransform.put("Barrel", { pPartialTicks: java.lang.Float ->
         `this$0`.getBarrelVector(pPartialTicks)
      })
      this.vectorTransform.put("WeaponStationBarrel", { partialTicks: java.lang.Float ->
         `this$0`.getPassengerWeaponStationVector(partialTicks)
      })
      this.vectorTransform.put("DeltaMovement", { var1: java.lang.Float ->
         `this$0`.getDeltaMovement().normalize()
      })
      this.vectorTransform.put("Up", { ticks: java.lang.Float ->
         `this$0`.getUpVec(ticks)
      })
      this.vectorTransform.put("Default", { partialTicks: java.lang.Float ->
         `this$0`.getViewVector(partialTicks)
      })
      this.rotationTransform.put("WeaponStation", { tick: java.lang.Float ->
         VectorTool.combineRotationsPassengerWeaponStation(tick, `this$0`)
      })
      this.rotationTransform.put("WeaponStationBarrel", { tick: java.lang.Float ->
         VectorTool.combineRotationsPassengerWeaponStationBarrel(tick, `this$0`)
      })
      this.rotationTransform.put("Turret", { tick: java.lang.Float ->
         VectorTool.combineRotationsTurret(tick, `this$0`)
      })
      this.rotationTransform.put("Barrel", { tick: java.lang.Float ->
         VectorTool.combineRotationsBarrel(tick, `this$0`)
      })
      this.rotationTransform.put("RotationsYaw", { tick: java.lang.Float ->
         VectorTool.combineRotationsYaw(tick, `this$0`)
      })
      this.rotationTransform.put("Default", { tick: java.lang.Float ->
         VectorTool.combineRotations(tick, `this$0`)
      })
   }

   public open fun getTransformFromString(string: String?): Matrix4d {
      return this.getTransformFromString(string, 1.0F)
   }

   public open fun getTransformFromString(string: String?, ticks: Float): Matrix4d {
      var var10000: Any = this.positionTransform.getOrDefault(string, this.positionTransform.get("Default"))
      var10000 = (var10000 as Function).apply(ticks)
      return var10000 as Matrix4d
   }

   public open fun getVectorFromString(string: String?): Vec3 {
      return this.getVectorFromString(string, 0.0F)
   }

   public open fun getVectorFromString(string: String?, ticks: Float): Vec3 {
      var var10000: Any = this.vectorTransform.getOrDefault(string, this.vectorTransform.get("Default"))
      var10000 = (var10000 as Function).apply(ticks)
      return var10000 as Vec3
   }

   public open fun getVectorFromString(string: String, ticks: Float, seatIndex: Int): Vec3 {
      val entity: Entity = this.getNthEntity(seatIndex)
      when (string.hashCode()) {
         -1744063760 -> {
            if (string.equals("ClientCamera")) {
               val var7: Vec3
               if (entity != null && entity.level().isClientSide) {
                  var7 = this.cameraDirection()
               } else {
                  var7 = this.getViewVector(ticks)
               }

               return var7
            }
         }
         2076354 -> {
            if (string.equals("Bomb")) {
               val var10000: Vec3 = this.bombHitPos(this.getNthEntity(seatIndex)).subtract(this.getShootPosForHud(this.getNthEntity(seatIndex), 1.0F))
               return var10000
            }
         }
         1059157114 -> {
            if (string.equals("Passenger")) {
               val var6: Vec3 = if (entity != null) entity.getViewVector(ticks) else this.getViewVector(ticks)
               return var6
            }
         }
         else -> {}
      }

      return this.getVectorFromString(string, ticks)
   }

   public open fun cameraDirection(): Vec3 {
      return Vec3(mc.gameRenderer.getMainCamera().getLookVector())
   }

   public open fun getRotationFromString(string: String?): Quaterniond {
      return this.getRotationFromString(string, 0.0F)
   }

   public open fun getRotationFromString(string: String?, ticks: Float): Quaterniond {
      var var10000: Any = this.rotationTransform.getOrDefault(string, this.rotationTransform.get("Default"))
      var10000 = (var10000 as Function).apply(ticks)
      return var10000 as Quaterniond
   }

   public open fun getShootPos(seatIndex: Int, ticks: Float): Vec3 {
      return this.getShootPos(this.getNthEntity(seatIndex), ticks)
   }

   public open fun bombHitPos(entity: Entity?): Vec3 {
      val gunData: GunData = this.getGunData(entity)
      val var10000: Vec3
      if (gunData != null && this.level().isClientSide) {
         val var4: Level = this.level()
         var10000 = ProjectileCalculator.calculatePreciseImpactPoint(
            var4,
            this.getShootPosForHud(entity, 1.0F),
            this.getShootVec(entity, 1.0F),
            this.getDeltaMovement().length() * gunData.get(GunProp.VELOCITY).doubleValue(),
            -((double)this.getProjectileGravity(entity))
         )
      } else {
         val var3: Vec3 = Vec3.ZERO
         var10000 = var3
      }

      return var10000
   }

   public open fun getShootPos(entity: Entity?, ticks: Float): Vec3 {
      val data: GunData = this.getGunData(this.getSeatIndex(entity))
      if (data != null) {
         val vec3: Vec3 = data.firePosition()
         val worldPosition: Vector4d = this.transformPosition(
            this.getTransformFromString((data.get(GunProp.SHOOT_POS) as ShootPos).transform, ticks), vec3.x, vec3.y, vec3.z
         )
         return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
      } else {
         val var10000: Vec3 = this.getEyePosition(ticks)
         return var10000
      }
   }

   public open fun getShootPos(weaponName: String, ticks: Float): Vec3 {
      val data: GunData = this.getGunData(weaponName)
      if (data != null) {
         val vec3: Vec3 = data.firePosition()
         val worldPosition: Vector4d = this.transformPosition(
            this.getTransformFromString((data.get(GunProp.SHOOT_POS) as ShootPos).transform, ticks), vec3.x, vec3.y, vec3.z
         )
         return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
      } else {
         val var10000: Vec3 = this.getEyePosition(ticks)
         return var10000
      }
   }

   public open fun getShootPosForHud(entity: Entity?, ticks: Float): Vec3 {
      val data: GunData = this.getGunData(this.getSeatIndex(entity))
      if (data != null) {
         val vec3: Vec3 = data.firePositionForHud()
         val worldPosition: Vector4d = this.transformPosition(
            this.getTransformFromString((data.get(GunProp.SHOOT_POS) as ShootPos).transform, ticks), vec3.x, vec3.y, vec3.z
         )
         return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
      } else {
         val var10000: Vec3 = this.getEyePosition(ticks)
         return var10000
      }
   }

   public open fun getShootDirectionForHud(entity: Entity, partialTicks: Float): Vec3 {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      if (var10000 == null) {
         val var12: Vec3 = this.getViewVector(partialTicks)
         return var12
      } else {
         val stringOrVec3: StringOrVec3 = var10000.fireDirectionForHud()
         if (stringOrVec3 == null) {
            return this.getViewVec(entity, partialTicks)
         } else if (stringOrVec3.isString) {
            val var10001: java.lang.String = stringOrVec3.string
            return this.getVectorFromString(var10001, partialTicks, this.getSeatIndex(entity))
         } else {
            val var10: Vec3 = stringOrVec3.vec3
            val worldPosition: Vector4d = this.transformPosition(
               this.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks),
               var10.x + stringOrVec3.vec3.x,
               var10.y + stringOrVec3.vec3.y,
               var10.z + stringOrVec3.vec3.z
            )
            val worldPositionO: Vector4d = this.transformPosition(
               this.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks), var10.x, var10.y, var10.z
            )
            val var11: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
               return var11
         }
      }
   }

   public open fun getDefaultBarrelDirection(seatIndex: Int, ticks: Float): Vec3? {
      return this.getDefaultBarrelDirection(this.getNthEntity(seatIndex), ticks)
   }

   public open fun getDefaultBarrelDirection(entity: Entity?, partialTicks: Float): Vec3? {
      return VehicleVecUtils.getDefaultBarrelDirection(this, entity, partialTicks)
   }

   public open fun getDefaultBarrelDirection(weaponName: String, partialTicks: Float): Vec3? {
      return VehicleVecUtils.getDefaultBarrelDirection(this, weaponName, partialTicks)
   }

   public open fun getShootVec(seatIndex: Int, ticks: Float): Vec3? {
      return this.getShootVec(this.getNthEntity(seatIndex), ticks)
   }

   public open fun getShootVec(entity: Entity?, partialTicks: Float): Vec3 {
      return VehicleVecUtils.getShootVec(this, entity, partialTicks)
   }

   public open fun getShootVec(weaponName: String, partialTicks: Float): Vec3 {
      return VehicleVecUtils.getShootVec(this, weaponName, partialTicks)
   }

   public open fun getViewVec(entity: Entity, partialTicks: Float): Vec3 {
      return VehicleVecUtils.getViewVec(this, entity, partialTicks)
   }

   public open fun getViewPos(entity: Entity, partialTicks: Float): Vec3? {
      return VehicleVecUtils.getViewPos(this, entity, partialTicks)
   }

   public open fun getSeekVec(entity: Entity?, partialTicks: Float): Vec3? {
      return VehicleVecUtils.getSeekVec(this, entity, partialTicks)
   }

   public open fun getSeekVec(seatIndex: Int, partialTicks: Float): Vec3? {
      return VehicleVecUtils.getSeekVec(this, this.getNthEntity(seatIndex), partialTicks)
   }

   public open fun getPlayerLookAtEntityOnVehicle(shooter: Entity, entityReach: Double, partialTick: Float): Entity? {
      val eye: Vec3 = this.getShootPosForHud(shooter, partialTick)
      val distance: Double = entityReach * entityReach
      var hitResult: HitResult = TraceTool.pickNew(eye, 512.0, this)
      val viewVec: Vec3 = this.getViewVec(shooter, partialTick)
      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         this,
         eye,
         eye.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         this.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0),
         { p: Entity ->
            !p.isSpectator()
               && p.isAlive()
               && SeekTool.BASIC_FILTER.test(p)
               && !p.getType().is(ModTags.EntityTypes.DECOY)
               && SeekTool.NOT_IN_SMOKE.test(p)
               && p != `$shooter`
               && !(p.getVehicle() == `$shooter`.getVehicle())
               && p !is Projectile
            },
         distance
      )
      if (entityHitResult != null) {
         hitResult = entityHitResult as HitResult
      }

      return if (hitResult.getType() === Type.ENTITY && entityHitResult != null) entityHitResult.getEntity() else null
   }

   public open fun getProjectileVelocity(entity: Entity?): Float {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      if (var10000 == null) {
         return 25.0F
      } else {
         return if (var10000.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT))
            (float)(this.getDeltaMovement().length() * var10000.get(GunProp.VELOCITY).doubleValue())
            else
            (float)var10000.get(GunProp.VELOCITY).doubleValue()
         }
   }

   public open fun getProjectileVelocity(seatIndex: Int): Float {
      val var10000: GunData = this.getGunData(seatIndex)
      if (var10000 == null) {
         return 25.0F
      } else {
         return if (var10000.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT))
            (float)(this.getDeltaMovement().length() * var10000.get(GunProp.VELOCITY).doubleValue())
            else
            (float)var10000.get(GunProp.VELOCITY).doubleValue()
         }
   }

   public open fun getProjectileVelocity(weaponName: String): Float {
      val var10000: GunData = this.getGunData(weaponName)
      if (var10000 == null) {
         return 25.0F
      } else {
         return if (var10000.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT))
            (float)(this.getDeltaMovement().length() * var10000.get(GunProp.VELOCITY).doubleValue())
            else
            (float)var10000.get(GunProp.VELOCITY).doubleValue()
         }
   }

   public open fun getProjectileVelocity(gunData: GunData?): Float {
      if (gunData == null) {
         return 25.0F
      } else {
         return if (gunData.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT))
            (float)(this.getDeltaMovement().length() * gunData.get(GunProp.VELOCITY).doubleValue())
            else
            (float)gunData.get(GunProp.VELOCITY).doubleValue()
         }
   }

   public open fun getProjectileGravity(entity: Entity?): Float {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      return if (var10000 == null) 0.0F else (float)var10000.get(GunProp.GRAVITY).doubleValue()
   }

   public open fun getProjectileGravity(seatIndex: Int): Float {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0.0F else (float)var10000.get(GunProp.GRAVITY).doubleValue()
   }

   public open fun getProjectileGravity(weaponName: String): Float {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0.0F else (float)var10000.get(GunProp.GRAVITY).doubleValue()
   }

   public open fun getProjectileGravity(gunData: GunData?): Float {
      return if (gunData == null) 0.0F else (float)gunData.get(GunProp.GRAVITY).doubleValue()
   }

   public open fun getProjectileSpread(entity: Entity?): Float {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      return if (var10000 == null) 0.5F else (float)var10000.get(GunProp.SPREAD).doubleValue()
   }

   public open fun getProjectileSpread(seatIndex: Int): Float {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0.5F else (float)var10000.get(GunProp.SPREAD).doubleValue()
   }

   public open fun getProjectileSpread(weaponName: String): Float {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0.5F else (float)var10000.get(GunProp.SPREAD).doubleValue()
   }

   public open fun getProjectileSpread(gunData: GunData?): Float {
      return if (gunData == null) 0.5F else (float)gunData.get(GunProp.SPREAD).doubleValue()
   }

   public open fun passengerWeaponAutoAimFormUuid(uuid: String?, pLiving: LivingEntity) {
      VehicleWeaponUtils.passengerWeaponAutoAimFormUuid(this, uuid, pLiving)
   }

   public open fun passengerWeaponAutoAimFormVector(shootVec: Vec3) {
      VehicleWeaponUtils.passengerWeaponAutoAimFormVector(this, shootVec)
   }

   public open fun adjustWeaponControllerAngle() {
      VehicleWeaponUtils.adjustWeaponControllerAngle(this)
   }

   public open fun destroy() {
      val driver: Entity = this.lastDriver
      if (this.locked && driver is Player) {
         (driver as Player)
            .displayClientMessage(
               Component.translatable(
                     "tips.superbwarfare.vehicle.lock_destroy",
                     arrayOf(
                        FormatTool.format1D$default(this.getX(), null, 2, null),
                        FormatTool.format1D$default(this.getY(), null, 2, null),
                        FormatTool.format1D$default(this.getZ(), null, 2, null),
                        this.getDisplayName()
                     )
                  )
                  .withStyle(ChatFormatting.RED) as Component,
               false
            )
         }

      VehicleDestroyUtils.destroy(this)
   }

   public open fun vehicleExplosion(destroyInfo: DestroyInfo) {
      VehicleDestroyUtils.vehicleExplosion(this, destroyInfo)
   }

   public open fun createCustomExplosion(): com.atsuishio.superbwarfare.tools.CustomExplosion.Builder {
      return CustomExplosion.Builder(this).attacker(this.lastAttacker)
   }

   public open fun crashPassengers() {
      VehicleDestroyUtils.crashPassengers(this)
   }

   public open fun explodePassengers() {
      VehicleDestroyUtils.explodePassengers(this)
   }

   public open fun travel() {
      val computed: DefaultVehicleData = this.computed()
      val engineType: EngineType = computed.engineType
      if (engineType != EngineType.EMPTY) {
         if (engineType === EngineType.FIXED) {
            this.fixedEngine()
         } else {
            if (this.engineInfo == null) {
               val engineInfo: JsonObject = computed.engineInfo

               try {
                  var var10000: KSerializer
                  when (VehicleEntity.WhenMappings.$EnumSwitchMapping$2[engineType.ordinal()]) {
                     1 -> var10000 = EngineInfo.Wheel.Companion.serializer()
                     2 -> var10000 = EngineInfo.Track.Companion.serializer()
                     3 -> var10000 = EngineInfo.Helicopter.Companion.serializer()
                     4 -> var10000 = EngineInfo.Ship.Companion.serializer()
                     5 -> var10000 = EngineInfo.Aircraft.Companion.serializer()
                     6 -> var10000 = EngineInfo.WheelChair.Companion.serializer()
                     7 -> var10000 = EngineInfo.Tom6.Companion.serializer()
                     8 -> var10000 = EngineInfo.AirShip.Companion.serializer()
                     else -> var10000 = null
                  }

                  this.engineInfo = if (var10000 == null)
                     null
                     else
                     DataLoader.INSTANCE.JSON.decodeFromJsonElement(var10000 as DeserializationStrategy, JsonUtil.toKxJson(engineInfo as JsonElement)) as EngineInfo
                  } catch (var5: Exception) {
                  Mod.LOGGER.error("Failed to parse engine info for vehicle {}, {}", this, var5)
               }
            } else {
               val var6: EngineInfo = this.engineInfo
               var6.work(this)
            }
         }
      }
   }

   public open fun getEngineSoundVolume(): Float {
      val computed: DefaultVehicleData = this.computed()
      val engineType: EngineType = computed.engineType
      if (engineType != EngineType.EMPTY && engineType != EngineType.FIXED) {
         val var10000: EngineInfo = this.engineInfo
         val var4: Float
         if (var10000 != null) {
            var4 = var10000.engineSoundVolume
         } else {
            val var5: JsonElement = computed.engineInfo.get("EngineSoundVolume")
            var4 = if (var5 != null) var5.getAsFloat() else 0.4F
         }

         var var6: Float
         when (VehicleEntity.WhenMappings.$EnumSwitchMapping$2[engineType.ordinal()]) {
            2 -> var6 = org.joml.Math.max(Mth.abs(this.power), Mth.abs(1.4F * this.deltaRot)) * var4
            3 -> var6 = this.synchedPropellerRot * var4
            8 -> var6 = Mth.clamp(Mth.abs(this.power) * var4 + var4, var4, 1.5F)
            else -> var6 = Mth.abs(this.power) * var4
         }

         return var6
      } else {
         return 0.0F
      }
   }

   public open fun getVehicleTransform(ticks: Float): Matrix4d {
      val transformV: Matrix4d = this.getVehicleYOffsetTransform(ticks)
      val worldPosition: Vector4d = this.transformPosition(Matrix4d(), 0.0, -this.rotateOffsetHeight, 0.0)
      transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      return transformV
   }

   public open fun getVehicleTransformWithCustomPitch(ticks: Float): Matrix4d {
      val transformV: Matrix4d = this.getVehicleYOffsetTransform(ticks)
      val worldPosition: Vector4d = this.transformPosition(Matrix4d(), 0.0, -this.rotateOffsetHeight, 0.0)
      transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      transformV.rotate(Axis.XP.rotationDegrees(this.turretCustomPitch) as Quaternionfc)
      return transformV
   }

   public open fun getVehicleYOffsetTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.getVehicleYOffsetTransform(this, partialTicks)
   }

   public open val rotateOffsetHeight: Double
      public open get() {
         return this.computed().rotateOffsetHeight
      }


   public open val laserBaseScale: Double
      public open get() {
         return this.computed().laserScale
      }


   public open fun getVehicleFlatTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.getVehicleFlatTransform(this, partialTicks)
   }

   public open fun getClientVehicleTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.getClientVehicleTransform(this, partialTicks)
   }

   public open fun hasTurret(): Boolean {
      return this.turretPos != null
   }

   public open val turretPos: Vec3?
      public open get() {
         return this.computed().turretPos
      }


   public open val turretControllerIndex: Int
      public open get() {
         return this.computed().turretControllerIndex
      }


   public open val turretTurnXSpeed: Float
      public open get() {
         return this.computed().turretTurnSpeed.x
      }


   public open val turretTurnYSpeed: Float
      public open get() {
         return this.computed().turretTurnSpeed.y
      }


   public open val turretMinYaw: Float
      public open get() {
         return this.computed().turretYawRange.x
      }


   public open val turretMaxYaw: Float
      public open get() {
         return this.computed().turretYawRange.y
      }


   public open val turretMinPitch: Float
      public open get() {
         return this.computed().turretPitchRange.x
      }


   public open val turretMaxPitch: Float
      public open get() {
         return this.computed().turretPitchRange.y
      }


   public open val barrelPosition: Vec3?
      public open get() {
         return this.computed().barrelPos
      }


   public open fun hasPassengerWeaponStation(): Boolean {
      return this.passengerWeaponStationPosition != null
   }

   public open val passengerWeaponStationPosition: Vec3?
      public open get() {
         return this.computed().passengerWeaponStationPos
      }


   public open val passengerWeaponStationBarrelPosition: Vec3?
      public open get() {
         return this.computed().passengerWeaponStationBarrelPos
      }


   public open val passengerWeaponStationControllerIndex: Int
      public open get() {
         return this.computed().passengerWeaponStationControllerIndex
      }


   public open val passengerWeaponYSpeed: Float
      public open get() {
         return this.computed().passengerWeaponStationTurnSpeed.y
      }


   public open val passengerWeaponXSpeed: Float
      public open get() {
         return this.computed().passengerWeaponStationTurnSpeed.x
      }


   public open val passengerWeaponMinPitch: Float
      public open get() {
         return this.computed().passengerWeaponStationPitchRange.x
      }


   public open val passengerWeaponMaxPitch: Float
      public open get() {
         return this.computed().passengerWeaponStationPitchRange.y
      }


   public open val passengerWeaponMinYaw: Float
      public open get() {
         return this.computed().passengerWeaponStationYawRange.x
      }


   public open val passengerWeaponMaxYaw: Float
      public open get() {
         return this.computed().passengerWeaponStationYawRange.y
      }


   public open val turretCustomPitch: Float
      public open get() {
         return this.computed().turretCustomPitch
      }


   public open fun getTurretTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.getTurretTransform(this, partialTicks)
   }

   public open fun getTurretVector(pPartialTicks: Float): Vec3 {
      return VehicleVecUtils.getTurretVector(this, pPartialTicks)
   }

   public open fun getBarrelTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.getBarrelTransform(this, partialTicks)
   }

   public open fun getGunTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.getGunTransform(this, partialTicks)
   }

   public open fun getPassengerWeaponStationBarrelTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.getPassengerWeaponStationBarrelTransform(this, partialTicks)
   }

   public open fun getPassengerWeaponStationVector(partialTicks: Float): Vec3 {
      return VehicleVecUtils.getPassengerWeaponStationVector(this, partialTicks)
   }

   public open fun transformPosition(transform: Matrix4d, x: Double, y: Double, z: Double): Vector4d {
      val var10000: Vector4d = transform.transform(Vector4d(x, y, z, 1.0))
      return var10000
   }

   public open fun handleClientSync() {
      if (!this.level().isClientSide) {
         this.serverYaw = this.getYRot()
         this.serverPitch = this.getXRot()
      }

      if (this.isControlledByLocalInstance()) {
         this.interpolationSteps = 0
         this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ())
      }

      if (this.interpolationSteps > 0) {
         val interpolatedX: Double = this.getX() + (this.xO - this.getX()) / this.interpolationSteps
         val interpolatedY: Double = this.getY() + (this.yO - this.getY()) / this.interpolationSteps
         val interpolatedZ: Double = this.getZ() + (this.zO - this.getZ()) / this.interpolationSteps
         val diffX: Float = Mth.wrapDegrees(this.serverPitch - this.getXRot())
         this.setYRot(this.getYRot() + 0.1F * Mth.wrapDegrees(this.serverYaw - this.getYRot()))
         this.setXRot(this.getXRot() + 0.1F * diffX)
         this.setPos(interpolatedX, interpolatedY, interpolatedZ)
         this.interpolationSteps += -1
      }
   }

   public open fun lerpTo(x: Double, y: Double, z: Double, yRot: Float, xRot: Float, steps: Int) {
      this.xO = x
      this.yO = y
      this.zO = z
      this.serverYaw = yRot
      this.serverPitch = xRot
      this.interpolationSteps = 10
   }

   @Deprecated(message = "")
   protected fun getDismountOffset(vehicleWidth: Double, passengerWidth: Double): Vec3 {
      return VehicleMiscUtils.getDismountOffset(this, vehicleWidth, passengerWidth)
   }

   public open fun getDismountLocationForPassenger(passenger: LivingEntity): Vec3 {
      val index: Int = this.getTagSeatIndex(passenger as Entity)
      val var10000: Vec3
      if (index < 0) {
         val var3: Vec3 = super.getDismountLocationForPassenger(passenger)
         var10000 = var3
      } else {
         var10000 = this.getDismountLocationForIndex(passenger, index)
      }

      return var10000
   }

   public open fun getDismountLocationForIndex(passenger: LivingEntity, index: Int): Vec3 {
      val seats: java.util.List = this.computed().seats()
      if (index >= seats.size()) {
         return this.dismount(passenger)
      } else {
         val dismountInfo: DismountInfo = (seats.get(index) as SeatInfo).dismountInfo
         if (dismountInfo != null) {
            val vec3: Vec3 = dismountInfo.position
            if (vec3 != null) {
               val worldPosition: Vector4d = this.transformPosition(this.getTransformFromString(dismountInfo.transform), vec3.x, vec3.y, vec3.z)
               return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
            } else {
               return this.dismount(passenger)
            }
         } else {
            return this.dismount(passenger)
         }
      }
   }

   public open fun dismount(passenger: LivingEntity): Vec3 {
      val vec3d: Vec3 = VehicleMiscUtils.getDismountOffset(
         this, (double)(this.getBbWidth() * Mth.SQRT_OF_TWO), (double)(passenger.getBbWidth() * Mth.SQRT_OF_TWO)
      )
      val ox: Double = this.getX() - vec3d.x
      val oz: Double = this.getZ() + vec3d.z
      val exitPos: BlockPos = BlockPos((int)ox, (int)this.getY(), (int)oz)
      val floorPos: BlockPos = exitPos.below()
      if (!this.level().isWaterAt(floorPos)) {
         val list: java.util.List = ArrayList()
         val exitHeight: Double = this.level().getBlockFloorHeight(exitPos)
         if (DismountHelper.isBlockFloorValid(exitHeight)) {
            list.add(Vec3(ox, (double)exitPos.getY() + exitHeight, oz))
         }

         val floorHeight: Double = this.level().getBlockFloorHeight(floorPos)
         if (DismountHelper.isBlockFloorValid(floorHeight)) {
            list.add(Vec3(ox, (double)floorPos.getY() + floorHeight, oz))
         }

         val var10000: UnmodifiableIterator = passenger.getDismountPoses().iterator()
         val var14: UnmodifiableIterator = var10000

         while (var14.hasNext()) {
            val entityPose: Pose = var14.next() as Pose

            for (vec3d2 in list) {
               if (DismountHelper.canDismountTo(this.level() as CollisionGetter, vec3d2, passenger, entityPose)) {
                  passenger.setPose(entityPose)
                  return vec3d2
               }
            }
         }
      }

      val var18: Vec3 = super.getDismountLocationForPassenger(passenger)
      return var18
   }

   public open fun getEjectionPosition(passenger: LivingEntity, index: Int): Vec3 {
      val seats: java.util.List = this.computed().seats()
      if (index >= seats.size()) {
         val var9: Vec3 = passenger.position()
         return var9
      } else {
         val dismountInfo: DismountInfo = (seats.get(index) as SeatInfo).dismountInfo
         if (dismountInfo != null) {
            var var7: Vec3 = dismountInfo.ejectPosition
            if (var7 == null) {
               var7 = passenger.position()
               return var7
            } else {
               val worldPosition: Vector4d = this.transformPosition(this.getTransformFromString(dismountInfo.transform), var7.x, var7.y, var7.z)
               return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
            }
         } else {
            val var10000: Vec3 = passenger.position()
            return var10000
         }
      }
   }

   public open fun allowEjection(seatIndex: Int): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
      if (var10000 != null) {
         val var2: DismountInfo = var10000.dismountInfo
         if (var2 != null) {
            return var2.canEject
         }
      }

      return false
   }

   public open fun removeSeatIndexTag(entity: Entity) {
      entity.getPersistentData().remove("SBWSeatIndex")
   }

   public open fun getEjectionMovement(entity: LivingEntity?, index: Int): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), index) as SeatInfo
      if (var10000 != null) {
         val var12: DismountInfo = var10000.dismountInfo
         if (var12 != null) {
            val force: Double = var12.ejectForce
            val stringOrVec3: StringOrVec3 = var12.ejectDirection
            if (stringOrVec3 == null) {
               val var18: Vec3 = this.getDeltaMovement().add(this.getUpVec(1.0F).scale(force))
               return var18
            }

            if (stringOrVec3.isString) {
               val var16: Vec3 = this.getDeltaMovement()
               val var10002: java.lang.String = stringOrVec3.string
               val var17: Vec3 = var16.add(this.getVectorFromString(var10002, 1.0F, this.getSeatIndex(entity as Entity)).scale(force))
               return var17
            }

            val var14: Vec3 = stringOrVec3.vec3
            val worldPosition: Vector4d = this.transformPosition(
               this.getTransformFromString(var12.transform), var14.x + stringOrVec3.vec3.x, var14.y + stringOrVec3.vec3.y, var14.z + stringOrVec3.vec3.z
            )
            val worldPositionO: Vector4d = this.transformPosition(this.getTransformFromString(var12.transform), var14.x, var14.y, var14.z)
            val var15: Vec3 = this.getDeltaMovement()
               .add(
                  Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
                     .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
                     .normalize()
                     .scale(force)
               )
               return var15
         }
      }

      val var13: Vec3 = this.getDeltaMovement()
      return var13
   }

   public open val vehicleIcon: ResourceLocation?
      public open get() {
         return this.computed().vehicleIcon
      }


   public open fun allowFreeCam(): Boolean {
      return this.computed().allowFreeCam
   }

   public open fun getUpVec(ticks: Float): Vec3 {
      val transform: Matrix4d = this.getVehicleTransform(ticks)
      val force0: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val force1: Vector4d = this.transformPosition(transform, 0.0, 1.0, 0.0)
      val var10000: Vec3 = Vec3(force0.x, force0.y, force0.z).vectorTo(Vec3(force1.x, force1.y, force1.z))
      return var10000
   }

   public open fun getRightVec(ticks: Float): Vec3 {
      val transform: Matrix4d = this.getVehicleTransform(ticks)
      val force0: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val force1: Vector4d = this.transformPosition(transform, -1.0, 0.0, 0.0)
      val var10000: Vec3 = Vec3(force0.x, force0.y, force0.z).vectorTo(Vec3(force1.x, force1.y, force1.z))
      return var10000
   }

   public open fun push(pX: Double, pY: Double, pZ: Double) {
   }

   public open fun getBarrelVector(pPartialTicks: Float): Vec3 {
      val transform: Matrix4d = this.getBarrelTransform(pPartialTicks)
      val rootPosition: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val targetPosition: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(Vec3(targetPosition.x, targetPosition.y, targetPosition.z))
      return var10000
   }

   public open fun getBarrelXRot(pPartialTicks: Float): Float {
      return Mth.lerp(pPartialTicks, this.turretXRotO - this.xRotO, this.turretXRot - this.getXRot())
   }

   public open fun getBarrelYRot(pPartialTick: Float): Float {
      return -Mth.lerp(pPartialTick, this.turretYRotO - this.yRotO, this.turretYRot - this.getYRot())
   }

   public open fun getGunXRot(pPartialTicks: Float): Float {
      return Mth.lerp(pPartialTicks, this.gunXRotO - this.xRotO, this.gunXRot - this.getXRot())
   }

   public open fun getGunYRot(pPartialTick: Float): Float {
      return -Mth.lerp(pPartialTick, this.gunYRotO - this.yRotO, this.gunYRot - this.getYRot())
   }

   public open fun getTurretYaw(pPartialTick: Float): Float {
      return Mth.lerp(pPartialTick, this.turretYRotO, this.turretYRot)
   }

   public open fun getTurretPitch(pPartialTick: Float): Float {
      return Mth.lerp(pPartialTick, this.turretXRotO, this.turretXRot)
   }

   public open fun getCameraPos(entity: Entity, partialTicks: Float): Vec3 {
      return VehicleVecUtils.getCameraPos(this, entity, partialTicks)
   }

   public open fun cameraDirection(entity: Entity, partialTicks: Float): Vec3 {
      return VehicleVecUtils.getCameraDirection(this, entity, partialTicks)
   }

   public open fun getZoomPos(entity: Entity, partialTicks: Float): Vec3 {
      return VehicleVecUtils.getZoomPos(this, entity, partialTicks)
   }

   public open fun getZoomDirection(entity: Entity, partialTicks: Float): Vec3 {
      return VehicleVecUtils.getZoomDirection(this, entity, partialTicks)
   }

   public open fun isAlwaysTicking(): Boolean {
      return true
   }

   public open val mouseSensitivity: Double
      public open get() {
         return this.computed().mouseSensitivity
      }


   public open val passengerRenderScale: Float
      public open get() {
         return this.computed().passengerRenderScale
      }


   public open val mass: Float
      public open get() {
         return this.computed().mass
      }


   public open fun setDeltaMovement(pDeltaMovement: Vec3) {
      val currentMomentum: Vec3 = this.getDeltaMovement()
      if (pDeltaMovement.lengthSqr() > currentMomentum.lengthSqr()) {
         val acceleration: Vec3 = pDeltaMovement.subtract(currentMomentum)
         if (acceleration.lengthSqr() > 8.0) {
            super.setDeltaMovement(currentMomentum.add(acceleration.normalize().scale(0.125)))
            return
         }
      }

      super.setDeltaMovement(pDeltaMovement)
   }

   public open fun addDeltaMovement(pAddend: Vec3) {
      var pAddendx: Vec3 = pAddend
      val length: Double = pAddend.length()
      if (length > 0.1) {
         val var10000: Vec3 = pAddend.scale(0.1 / length)
         pAddendx = var10000
      }

      super.addDeltaMovement(pAddendx)
   }

   public open fun getSensitivity(original: Double, zoom: Boolean, seatIndex: Int, isOnGround: Boolean): Double {
      val sensitivity: Vec3 = (this.computed().seats().get(seatIndex) as SeatInfo).sensitivity
      return if (zoom) sensitivity.x * original else (if (mc.options.getCameraType().isFirstPerson()) sensitivity.y * original else sensitivity.z * original)
   }

   public open val vehicleItemIcon: ResourceLocation?
      public open get() {
         return this.computed().containerIcon
      }


   public open fun isEnclosed(index: Int): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), index) as SeatInfo
      if (var10000 == null) {
         return false
      } else if (var10000.isEnclosed == null) {
         return var10000.hidePassenger
      } else {
         val var4: java.lang.Boolean = var10000.isEnclosed
         return var4
      }
   }

   public open fun isEnclosed(passenger: Entity?): Boolean {
      return this.isEnclosed(this.getSeatIndex(passenger))
   }

   public open fun banHand(entity: LivingEntity?): Boolean {
      val index: Int = this.getSeatIndex(entity as Entity)
      val gunData: GunData = this.getGunData(index)
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), index) as SeatInfo
      return var10000 != null && (gunData != null || var10000.banHand)
   }

   public open fun hidePassenger(index: Int): Boolean {
      val seats: java.util.List = this.computed().seats()
      return index >= 0 && index < seats.size() && (seats.get(index) as SeatInfo).hidePassenger
   }

   public open fun hidePassenger(passenger: Entity?): Boolean {
      return this.hidePassenger(this.getSeatIndex(passenger))
   }

   public open fun getAmmoCount(living: LivingEntity?): Int {
      val var10000: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return if (var10000 == null) 0 else this.getAmmo(var10000)
   }

   public open fun getAmmoCount(seatIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0 else this.getAmmo(var10000)
   }

   public open fun getAmmoCount(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0 else this.getAmmo(var10000)
   }

   public open fun getAmmo(data: GunData): Int {
      return if (data.useBackpackAmmo()) data.backupAmmoCount.get() else data.ammo.get()
   }

   public open fun getPickResult(): ItemStack? {
      if (!this.getRetrieveItems().isEmpty()) {
         return CollectionsKt.firstOrNull(this.getRetrieveItems()) as ItemStack
      } else {
         val var10000: ContainerBlockItem.Companion = ContainerBlockItem.Companion
         val var10001: EntityType = this.getType()
         return var10000.createInstance(var10001)
      }
   }

   public open fun useAircraftCamera(seatIndex: Int): Boolean {
      val seat: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
      if (seat != null) {
         val data: CameraPos = seat.cameraPos
         return data != null && data.useAircraftCamera
      } else {
         return false
      }
   }

   @OnlyIn(Dist.CLIENT)
   public open fun getCameraRotation(partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec2? {
      return VehicleClientUtils.getCameraRotation(this, partialTicks, player, zoom, isFirstPerson)
   }

   @OnlyIn(Dist.CLIENT)
   public open fun getCameraPosition(partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec3? {
      return VehicleClientUtils.getCameraPosition(this, partialTicks, player, zoom, isFirstPerson)
   }

   @OnlyIn(Dist.CLIENT)
   public open fun useFixedCameraPos(entity: Entity?): Boolean {
      return VehicleClientUtils.useFixedCameraPos(this, entity)
   }

   public open fun getDefaultZoom(entity: Entity?): Double {
      val gunData: GunData = this.getGunData(this.getSeatIndex(entity))
      return if (gunData != null) gunData.get(GunProp.DEFAULT_ZOOM).doubleValue() else 1.0
   }

   public open fun canCrushEntities(): Boolean {
      return true
   }

   public open fun fixedEngine() {
      this.move(MoverType.SELF, Vec3(0.0, this.getDeltaMovement().y, 0.0))
      if (this.onGround()) {
         val var10001: Vec3 = Vec3.ZERO
         this.setDeltaMovement(var10001)
      } else {
         this.setDeltaMovement(Vec3(0.0, this.getDeltaMovement().y, 0.0))
      }
   }

   public open fun releaseSmokeDecoy(vec3: Vec3) {
      VehicleWeaponUtils.releaseSmokeDecoy(this, vec3)
   }

   public open fun releaseDecoy() {
      VehicleWeaponUtils.releaseDecoy(this)
   }

   public open fun countDecoyItem(): Int {
      val var1: Int
      if (this.hasSmokeDecoy()) {
         val var10000: Entity = this
         val var10001: Any = ModItems.VEHICLE_SMOKE_AMMO.get()
         var1 = InventoryTool.countItem(var10000, var10001 as Item)
      } else {
         val var2: Entity = this
         val var3: Any = ModItems.FLYING_FLARE_AMMO.get()
         var1 = InventoryTool.countItem(var2, var3 as Item)
      }

      return var1
   }

   public open fun terrainCompact(positions: MutableList<Vec3>) {
      VehicleMotionUtils.terrainCompact(this, positions)
   }

   public open fun getWheelsTransform(partialTicks: Float): Matrix4d {
      return VehicleMotionUtils.getWheelsTransform(this, partialTicks)
   }

   public open fun moveOnDragonTeeth() {
      VehicleMotionUtils.handleVehicleMoveOnDragonTeeth(this)
   }

   public open fun collideBlocks() {
      if (this.tickCount % 4 == 0) {
         if (this.computed().engineType != EngineType.FIXED) {
            if (!(this.getDeltaMovement().lengthSqr() < 0.01)) {
               VehicleMotionUtils.collideBlocks(this)
            }
         }
      }
   }

   public open val lastAttacker: Entity?
      public open get() {
         val var10000: Level = this.level()
         return EntityFindUtil.findEntity(var10000, this.lastAttackerUUID)
      }


   public open fun vCollide(pVec: Vec3): Vec3 {
      this.blockCollisionCacheTick = -1
      val var10000: Boolean
      if (ignoreEntityGroundCheckStepping) {
         ignoreEntityGroundCheckStepping = false
         var10000 = true
      } else {
         var10000 = this.onGround()
      }

      val vec3: Vec3 = VehicleMotionUtils.resolveObbWorldCollision(this, pVec)
      val flag: Boolean = pVec.x != vec3.x
      val flag1: Boolean = pVec.y != vec3.y
      val flag2: Boolean = pVec.z != vec3.z
      val flag3: Boolean = var10000 || flag1 && pVec.y < 0.0
      val stepHeight: Float = stepHeight
      if (stepHeight > 0.0F && flag3 && (flag || flag2)) {
         var vec31: Vec3 = VehicleMotionUtils.resolveObbWorldCollision(this, Vec3(pVec.x, (double)stepHeight, pVec.z))
         val vec32: Vec3 = VehicleMotionUtils.resolveObbWorldCollision(this, Vec3(0.0, (double)stepHeight, 0.0))
         if (vec32.y < stepHeight) {
            val collisionObb: OBB = this.getCollisionOBB()
            val var21: Vec3
            if (collisionObb != null) {
               var21 = VehicleMotionUtils.resolveObbWorldCollision(
                  this, Vec3(pVec.x, 0.0, pVec.z), CollectionsKt.listOf(collisionObb.move(Vec3(vec32.x, vec32.y, vec32.z)))
               )
            } else {
               val var24: AABB = this.getBoundingBox().move(vec32)
               val var30: Vec3 = Entity.collideBoundingBox(
                  this, Vec3(pVec.x, 0.0, pVec.z), var24, this.level(), this.level().getEntityCollisions(this, var24.expandTowards(pVec.x, 0.0, pVec.z))
               )
               var21 = var30
            }

            val var25: Vec3 = var21.add(vec32)
            if (var25.horizontalDistanceSqr() > vec31.horizontalDistanceSqr()) {
               vec31 = var25
            }
         }

         if (vec31.horizontalDistanceSqr() > vec3.horizontalDistanceSqr()) {
            val var20: OBB = this.getCollisionOBB()
            var var23: Vec3
            if (var20 != null) {
               val var26: java.util.List = CollectionsKt.listOf(var20.move(Vec3(vec31.x, vec31.y, vec31.z)))
               var23 = VehicleMotionUtils.resolveObbWorldCollision(this, Vec3(0.0, -vec31.y + pVec.y, 0.0), var26)
               val var15: Pair = VehicleMotionUtils.checkBottomSupportRatio(this, (var26.get(0) as OBB).move(var23))
               val supportRatio: Double = (var15.component1() as java.lang.Number).doubleValue()
               val correction: Double = (var15.component2() as java.lang.Number).doubleValue()
               if (supportRatio >= 0.75 && correction > 0.0) {
                  var23 = Vec3(var23.x, var23.y + correction, var23.z)
               }
            } else {
               val var27: AABB = this.getBoundingBox().move(vec31)
               val var31: Vec3 = Entity.collideBoundingBox(
                  this,
                  Vec3(0.0, -vec31.y + pVec.y, 0.0),
                  var27,
                  this.level(),
                  this.level().getEntityCollisions(this, var27.expandTowards(0.0, -vec31.y + pVec.y, 0.0))
               )
               var23 = var31
            }

            val var32: Vec3 = vec31.add(var23)
            return var32
         }
      }

      return vec3
   }

   public open fun vMove(pType: MoverType, pPos: Vec3) {
      this.level().getProfiler().push("move")
      val var10000: Vec3 = this.maybeBackOffFromEdge(pPos, pType)
      val vec3: Vec3 = this.vCollide(var10000)
      if (vec3.lengthSqr() > 1.0E-7) {
         this.setPos(this.getX() + vec3.x, this.getY() + vec3.y, this.getZ() + vec3.z)
      }

      this.level().getProfiler().pop()
      this.level().getProfiler().push("rest")
      val flag4: Boolean = !Mth.equal(var10000.x, vec3.x)
      val flag: Boolean = !Mth.equal(var10000.z, vec3.z)
      this.horizontalCollision = flag4 || flag
      this.verticalCollision = var10000.y != vec3.y
      this.verticalCollisionBelow = this.verticalCollision && var10000.y < 0.0
      if (this.horizontalCollision) {
         this.minorHorizontalCollision = this.isHorizontalCollisionMinor(vec3)
      } else {
         this.minorHorizontalCollision = false
      }

      MinecraftUtil.setOnGroundWithKnownMovement(this, this.verticalCollisionBelow, vec3)
      if (!this.onGround() && this.checkObbOnGroundCached()) {
         this.setOnGround(true)
      }

      val blockpos: BlockPos = this.getOnPos(0.2F)
      val blockstate: BlockState = this.level().getBlockState(blockpos)
      if (this.isRemoved()) {
         this.level().getProfiler().pop()
      } else {
         if (this.horizontalCollision) {
            val block: Vec3 = this.getDeltaMovement()
            if (this.minorHorizontalCollision) {
               this.setDeltaMovement(if (flag4) block.x * 0.3 else block.x, block.y, if (flag) block.z * 0.3 else block.z)
            } else {
               this.setDeltaMovement(if (flag4) 0.0 else block.x, block.y, if (flag) 0.0 else block.z)
            }
         }

         val var13: Block = blockstate.getBlock()
         if (var10000.y != vec3.y) {
            var13.updateEntityAfterFallOn(this.level() as BlockGetter, this)
         }

         if (this.onGround()) {
            var13.stepOn(this.level(), blockpos, blockstate, this)
         }

         this.level().getProfiler().pop()
      }
   }

   public open fun move(movementType: MoverType, movement: Vec3) {
      if (!this.level().isClientSide()) {
         ignoreEntityGroundCheckStepping = true
      }

      if (this.getCollisionOBB() == null && SableCompatHandler.hasMod()) {
         super.move(movementType, movement)
      } else {
         this.vMove(movementType, movement)
      }

      if (!(this.lastTickSpeed < 0.2) && this.collisionCoolDown <= 0 && this !is DroneEntity) {
         val driver: Entity = this.lastDriver
         if (this.verticalCollision) {
            if (this.vehicleType === VehicleType.AIRPLANE
               && (this.synchedGearRot > 0.15 && this !is Tom6Entity || Mth.abs(this.roll) > 20.0F || Mth.abs(this.getXRot()) > 30.0F)) {
               val var5: RegistryAccess = this.level().registryAccess()
               val var9: Entity = this
               var var11: Entity = driver
               if (driver == null) {
                  var11 = this
               }

               this.hurt(
                  ModDamageTypes.causeVehicleStrikeDamage(var5, var9, var11),
                  if (this.isWreck) 0.0F else (float)((double)((float)8 + Mth.abs(this.roll * 0.2F)) * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4))
               )
               val var6: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
               this.bounceVertical(var6)
            } else if (Mth.abs((float)this.lastTickVerticalSpeed) > 0.4) {
               val var10001: RegistryAccess = this.level().registryAccess()
               val var10002: Entity = this
               var var10003: Entity = driver
               if (driver == null) {
                  var10003 = this
               }

               this.hurt(
                  ModDamageTypes.causeVehicleStrikeDamage(var10001, var10002, var10003),
                  if (this.isWreck)
                     0.0F
                     else
                     (float)(
                        (double)24 * (((double)Mth.abs((float)this.lastTickVerticalSpeed) - 0.4) * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4))
                     )
               )
               if (!this.level().isClientSide) {
                  this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
               }

               val var4: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
               this.bounceVertical(var4)
            }
         }

         if (this.horizontalCollision) {
            val var7: RegistryAccess = this.level().registryAccess()
            val var10: Entity = this
            var var12: Entity = driver
            if (driver == null) {
               var12 = this
            }

            this.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(var7, var10, var12), (float)((double)18 * ((this.lastTickSpeed - 0.2) * (this.lastTickSpeed - 0.2)))
            )
            val var8: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
            this.bounceHorizontal(var8)
            if (!this.level().isClientSide) {
               this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
            }

            this.collisionCoolDown = 4
            this.crash = true
            this.power = this.power * 0.8F
         }
      }
   }

   public open fun setOnGroundWithMovement(onGround: Boolean, movement: Vec3) {
      if (this.getCollisionOBBInfo() != null) {
         (this as EntityOnGroundAccessor).sbw$setOnGroundRaw(onGround)
      } else {
         super.setOnGroundWithMovement(onGround, movement)
      }
   }

   public open fun bounceHorizontal(direction: Direction) {
      VehicleMotionUtils.bounceHorizontal(this, direction)
   }

   public open fun bounceVertical(direction: Direction) {
      VehicleMotionUtils.bounceVertical(this, direction)
   }

   public open fun preventStacking() {
      VehicleMotionUtils.preventStacking(this)
   }

   public open fun pushNew(pX: Double, pY: Double, pZ: Double) {
      val var10001: Vec3 = this.getDeltaMovement().add(pX, pY, pZ)
      this.setDeltaMovement(var10001)
   }

   public open fun supportEntities() {
      VehicleMotionUtils.supportEntities(this)
   }

   public open fun getRandom(): RandomSource {
      val var10000: RandomSource = this.random
      return var10000
   }

   public open fun crushEntities() {
      VehicleMotionUtils.crushEntities(this)
   }

   public open fun getForwardDirection(): Vector3f {
      val var10000: Vector3f = Vector3f(Mth.sin(-this.getYRot() * (float) (Math.PI / 180.0)), 0.0F, Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)))
         .normalize()
         return var10000
   }

   public open fun getRightDirection(): Vector3f {
      val var10000: Vector3f = Vector3f(Mth.cos(-this.getYRot() * (float) (Math.PI / 180.0)), 0.0F, Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)))
         .normalize()
         return var10000
   }

   public open fun getEngineSound(): SoundEvent? {
      return this.computed().engineSound
   }

   public open fun getAcceleration(): Double {
      return this.absoluteSpeed - this.absoluteSpeedO
   }

   public open fun getTrackAnimationLength(): Int {
      return 100
   }

   public open fun hasDecoy(): Boolean {
      return this.computed().hasDecoy
   }

   public open fun hasSmokeDecoy(): Boolean {
      return this.computed().smokeDecoy
   }

   public open fun engineRunning(): Boolean {
      return if (this.vehicleType === VehicleType.AIRSHIP) this.health > 0.0F else org.joml.Math.abs(this.power) > 0.0F
   }

   public open fun getRetrieveItems(): List<ItemStack> {
      return CollectionsKt.listOf(ContainerBlockItem.Companion.createInstance(this))
   }

   public open val hudColor: Int
      public open get() {
         return this.computed().hudColor.get()
      }


   public open val laserColor: Int
      public open get() {
         return this.computed().laserColor.get()
      }


   public open var power: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(POWER, this, $$delegatedProperties[15]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(POWER, this, $$delegatedProperties[15], var1)
      }


   @JvmStatic
   fun `getPower$delegate`(var0: VehicleEntity) {
      POWER
   }

   public open var deltaRot: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(DELTA_ROT, this, $$delegatedProperties[16]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DELTA_ROT, this, $$delegatedProperties[16], var1)
      }


   @JvmStatic
   fun `getDeltaRot$delegate`(var0: VehicleEntity) {
      DELTA_ROT
   }

   public open var decoyCount: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(DECOY_COUNT, this, $$delegatedProperties[17]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DECOY_COUNT, this, $$delegatedProperties[17], var1)
      }


   @JvmStatic
   fun `getDecoyCount$delegate`(var0: VehicleEntity) {
      DECOY_COUNT
   }

   public open var decoyReloadCoolDown: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(DECOY_RELOAD_COOLDOWN, this, $$delegatedProperties[18]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DECOY_RELOAD_COOLDOWN, this, $$delegatedProperties[18], var1)
      }


   @JvmStatic
   fun `getDecoyReloadCoolDown$delegate`(var0: VehicleEntity) {
      DECOY_RELOAD_COOLDOWN
   }

   public open var synchedPropellerRot: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(SYNCHED_PROPELLER_ROT, this, $$delegatedProperties[19]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SYNCHED_PROPELLER_ROT, this, $$delegatedProperties[19], var1)
      }


   @JvmStatic
   fun `getSynchedPropellerRot$delegate`(var0: VehicleEntity) {
      SYNCHED_PROPELLER_ROT
   }

   public open var decoyItemCount: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(DECOY_ITEM_COUNT, this, $$delegatedProperties[20]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DECOY_ITEM_COUNT, this, $$delegatedProperties[20], var1)
      }


   @JvmStatic
   fun `getDecoyItemCount$delegate`(var0: VehicleEntity) {
      DECOY_ITEM_COUNT
   }

   public open var propellerRot: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(PROPELLER_ROT, this, $$delegatedProperties[21]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(PROPELLER_ROT, this, $$delegatedProperties[21], var1)
      }


   @JvmStatic
   fun `getPropellerRot$delegate`(var0: VehicleEntity) {
      PROPELLER_ROT
   }

   public open var planeBreak: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(PLANE_BREAK, this, $$delegatedProperties[22]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(PLANE_BREAK, this, $$delegatedProperties[22], var1)
      }


   @JvmStatic
   fun `getPlaneBreak$delegate`(var0: VehicleEntity) {
      PLANE_BREAK
   }

   public open var synchedGearRot: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(SYNCHED_GEAR_ROT, this, $$delegatedProperties[23]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SYNCHED_GEAR_ROT, this, $$delegatedProperties[23], var1)
      }


   @JvmStatic
   fun `getSynchedGearRot$delegate`(var0: VehicleEntity) {
      SYNCHED_GEAR_ROT
   }

   public open var gearUp: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(GEAR_UP, this, $$delegatedProperties[24])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(GEAR_UP, this, $$delegatedProperties[24], var1)
      }


   @JvmStatic
   fun `getGearUp$delegate`(var0: VehicleEntity) {
      GEAR_UP
   }

   public open var subEngineDamaged: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(SUB_ENGINE_DAMAGED, this, $$delegatedProperties[25])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SUB_ENGINE_DAMAGED, this, $$delegatedProperties[25], var1)
      }


   @JvmStatic
   fun `getSubEngineDamaged$delegate`(var0: VehicleEntity) {
      SUB_ENGINE_DAMAGED
   }

   public open var subEngineHealth: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(SUB_ENGINE_HEALTH, this, $$delegatedProperties[26]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SUB_ENGINE_HEALTH, this, $$delegatedProperties[26], var1)
      }


   @JvmStatic
   fun `getSubEngineHealth$delegate`(var0: VehicleEntity) {
      SUB_ENGINE_HEALTH
   }

   public open var mainEngineDamaged: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(MAIN_ENGINE_DAMAGED, this, $$delegatedProperties[27])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(MAIN_ENGINE_DAMAGED, this, $$delegatedProperties[27], var1)
      }


   @JvmStatic
   fun `getMainEngineDamaged$delegate`(var0: VehicleEntity) {
      MAIN_ENGINE_DAMAGED
   }

   public open var mainEngineHealth: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(MAIN_ENGINE_HEALTH, this, $$delegatedProperties[28]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(MAIN_ENGINE_HEALTH, this, $$delegatedProperties[28], var1)
      }


   @JvmStatic
   fun `getMainEngineHealth$delegate`(var0: VehicleEntity) {
      MAIN_ENGINE_HEALTH
   }

   public open var leftWheelDamaged: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(L_WHEEL_DAMAGED, this, $$delegatedProperties[29])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(L_WHEEL_DAMAGED, this, $$delegatedProperties[29], var1)
      }


   @JvmStatic
   fun `getLeftWheelDamaged$delegate`(var0: VehicleEntity) {
      L_WHEEL_DAMAGED
   }

   public open var leftWheelHealth: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(L_WHEEL_HEALTH, this, $$delegatedProperties[30]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(L_WHEEL_HEALTH, this, $$delegatedProperties[30], var1)
      }


   @JvmStatic
   fun `getLeftWheelHealth$delegate`(var0: VehicleEntity) {
      L_WHEEL_HEALTH
   }

   public open var rightWheelDamaged: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(R_WHEEL_DAMAGED, this, $$delegatedProperties[31])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(R_WHEEL_DAMAGED, this, $$delegatedProperties[31], var1)
      }


   @JvmStatic
   fun `getRightWheelDamaged$delegate`(var0: VehicleEntity) {
      R_WHEEL_DAMAGED
   }

   public open var rightWheelHealth: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(R_WHEEL_HEALTH, this, $$delegatedProperties[32]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(R_WHEEL_HEALTH, this, $$delegatedProperties[32], var1)
      }


   @JvmStatic
   fun `getRightWheelHealth$delegate`(var0: VehicleEntity) {
      R_WHEEL_HEALTH
   }

   public open var turretDamaged: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(TURRET_DAMAGED, this, $$delegatedProperties[33])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TURRET_DAMAGED, this, $$delegatedProperties[33], var1)
      }


   @JvmStatic
   fun `getTurretDamaged$delegate`(var0: VehicleEntity) {
      TURRET_DAMAGED
   }

   public open var turretHealth: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(TURRET_HEALTH, this, $$delegatedProperties[34]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TURRET_HEALTH, this, $$delegatedProperties[34], var1)
      }


   @JvmStatic
   fun `getTurretHealth$delegate`(var0: VehicleEntity) {
      TURRET_HEALTH
   }

   public open var selectedWeapon: List<Int>
      public open get() {
         return EntityUtilKt.getValue(SELECTED_WEAPON, this, $$delegatedProperties[35])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SELECTED_WEAPON, this, $$delegatedProperties[35], var1)
      }


   @JvmStatic
   fun `getSelectedWeapon$delegate`(var0: VehicleEntity) {
      SELECTED_WEAPON
   }

   public open var chargeProgress: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(CHARGE_PROGRESS, this, $$delegatedProperties[36]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(CHARGE_PROGRESS, this, $$delegatedProperties[36], var1)
      }


   @JvmStatic
   fun `getChargeProgress$delegate`(var0: VehicleEntity) {
      CHARGE_PROGRESS
   }

   public open var laserScale: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(LASER_SCALE, this, $$delegatedProperties[37]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LASER_SCALE, this, $$delegatedProperties[37], var1)
      }


   @JvmStatic
   fun `getLaserScale$delegate`(var0: VehicleEntity) {
      LASER_SCALE
   }

   public open var laserScaleO: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(LASER_SCALE_O, this, $$delegatedProperties[38]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LASER_SCALE_O, this, $$delegatedProperties[38], var1)
      }


   @JvmStatic
   fun `getLaserScaleO$delegate`(var0: VehicleEntity) {
      LASER_SCALE_O
   }

   public open var laserLength: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(LASER_LENGTH, this, $$delegatedProperties[39]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LASER_LENGTH, this, $$delegatedProperties[39], var1)
      }


   @JvmStatic
   fun `getLaserLength$delegate`(var0: VehicleEntity) {
      LASER_LENGTH
   }

   public open var serverYaw: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(SERVER_YAW, this, $$delegatedProperties[40]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SERVER_YAW, this, $$delegatedProperties[40], var1)
      }


   @JvmStatic
   fun `getServerYaw$delegate`(var0: VehicleEntity) {
      SERVER_YAW
   }

   public open var serverPitch: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(SERVER_PITCH, this, $$delegatedProperties[41]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SERVER_PITCH, this, $$delegatedProperties[41], var1)
      }


   @JvmStatic
   fun `getServerPitch$delegate`(var0: VehicleEntity) {
      SERVER_PITCH
   }

   public open var cannonRecoilTime: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(CANNON_RECOIL_TIME, this, $$delegatedProperties[42]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(CANNON_RECOIL_TIME, this, $$delegatedProperties[42], var1)
      }


   @JvmStatic
   fun `getCannonRecoilTime$delegate`(var0: VehicleEntity) {
      CANNON_RECOIL_TIME
   }

   public open var cannonRecoilForce: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(CANNON_RECOIL_FORCE, this, $$delegatedProperties[43]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(CANNON_RECOIL_FORCE, this, $$delegatedProperties[43], var1)
      }


   @JvmStatic
   fun `getCannonRecoilForce$delegate`(var0: VehicleEntity) {
      CANNON_RECOIL_FORCE
   }

   public open var override: String
      public open get() {
         return EntityUtilKt.getValue(OVERRIDE, this, $$delegatedProperties[44])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(OVERRIDE, this, $$delegatedProperties[44], var1)
      }


   @JvmStatic
   fun `getOverride$delegate`(var0: VehicleEntity) {
      OVERRIDE
   }

   public open var skinId: String
      public open get() {
         return EntityUtilKt.getValue(SKIN_ID, this, $$delegatedProperties[45])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SKIN_ID, this, $$delegatedProperties[45], var1)
      }


   @JvmStatic
   fun `getSkinId$delegate`(var0: VehicleEntity) {
      SKIN_ID
   }

   public open var lastAttackerUUID: String
      public open get() {
         return EntityUtilKt.getValue(LAST_ATTACKER_UUID, this, $$delegatedProperties[46])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LAST_ATTACKER_UUID, this, $$delegatedProperties[46], var1)
      }


   @JvmStatic
   fun `getLastAttackerUUID$delegate`(var0: VehicleEntity) {
      LAST_ATTACKER_UUID
   }

   public open var lastDriverUUID: String
      public open get() {
         return EntityUtilKt.getValue(LAST_DRIVER_UUID, this, $$delegatedProperties[47])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(LAST_DRIVER_UUID, this, $$delegatedProperties[47], var1)
      }


   @JvmStatic
   fun `getLastDriverUUID$delegate`(var0: VehicleEntity) {
      LAST_DRIVER_UUID
   }

   public open var dogTagIcon: List<List<Short>>
      public open get() {
         return EntityUtilKt.getValue(DOG_TAG_ICON, this, $$delegatedProperties[48])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DOG_TAG_ICON, this, $$delegatedProperties[48], var1)
      }


   @JvmStatic
   fun `getDogTagIcon$delegate`(var0: VehicleEntity) {
      DOG_TAG_ICON
   }

   public open var aiTurretTargetUUID: String
      public open get() {
         return EntityUtilKt.getValue(AI_TURRET_TARGET_UUID, this, $$delegatedProperties[49])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(AI_TURRET_TARGET_UUID, this, $$delegatedProperties[49], var1)
      }


   @JvmStatic
   fun `getAiTurretTargetUUID$delegate`(var0: VehicleEntity) {
      AI_TURRET_TARGET_UUID
   }

   public open var aiPassengerWeaponTargetUUID: String
      public open get() {
         return EntityUtilKt.getValue(AI_PASSENGER_WEAPON_TARGET_UUID, this, $$delegatedProperties[50])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(AI_PASSENGER_WEAPON_TARGET_UUID, this, $$delegatedProperties[50], var1)
      }


   @JvmStatic
   fun `getAiPassengerWeaponTargetUUID$delegate`(var0: VehicleEntity) {
      AI_PASSENGER_WEAPON_TARGET_UUID
   }

   public open var towingUUIDs: MutableList<String>
      public open get() {
         val listTag: ListTag = (this.entityData.get(TOWING_UUIDS) as CompoundTag).getList("list", 8)
         val result: java.util.List = ArrayList()
         var i: Int = 0

         for (var5 in (listTag as java.util.Collection).size()..i) {
            val var10001: java.lang.String = listTag.getString(i)
            result.add(var10001)
         }

         return result
      }

      public open set(value) {
         val tag: CompoundTag = CompoundTag()
         val listTag: ListTag = ListTag()

         for (uuid in value) {
            listTag.add(StringTag.valueOf(uuid))
         }

         tag.put("list", listTag as Tag)
         this.entityData.set(TOWING_UUIDS, tag)
      }


   public open var towingUUID: String
      public open get() {
         var var10000: java.lang.String = CollectionsKt.firstOrNull(this.towingUUIDs) as java.lang.String
         if (var10000 == null) {
            var10000 = ""
         }

         return var10000
      }

      public open set(value) {
         if (StringsKt.isBlank(value)) {
            this.towingUUIDs = ArrayList<>() as java.util.List
         } else {
            val current: java.util.List = this.towingUUIDs
            if (current.isEmpty()) {
               this.towingUUIDs = CollectionsKt.mutableListOf(arrayOf(value))
            } else {
               current.set(0, value)
               this.towingUUIDs = current
            }
         }
      }


   public open var towedByUUID: String
      public open get() {
         return EntityUtilKt.getValue(TOWED_BY_UUID, this, $$delegatedProperties[51])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TOWED_BY_UUID, this, $$delegatedProperties[51], var1)
      }


   @JvmStatic
   fun `getTowedByUUID$delegate`(var0: VehicleEntity) {
      TOWED_BY_UUID
   }

   public open val towingEntities: List<Entity>
      public open get() {
         val `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = this.towingUUIDs
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
            val uuid: java.lang.String = `element$iv$iv$iv` as java.lang.String
            var var10000: Any
            if (StringsKt.isBlank(`element$iv$iv$iv` as java.lang.String)) {
               var10000 = null
            } else {
               var10000 = this.level()
               var10000 = EntityFindUtil.findEntity((Level)var10000, uuid)
            }

            if (var10000 != null) {
               `destination$iv$iv`.add(var10000)
            }
         }

         return `destination$iv$iv` as MutableList<Entity>
      }


   public open val towingEntity: Entity?
      public open get() {
         val uuid: java.lang.String = this.towingUUID
         if (StringsKt.isBlank(uuid)) {
            return null
         } else {
            val var10000: Level = this.level()
            return EntityFindUtil.findEntity(var10000, uuid)
         }
      }


   public open val towedByEntity: VehicleEntity?
      public open get() {
         if (StringsKt.isBlank(this.towedByUUID)) {
            return null
         } else {
            val var10000: Level = this.level()
            val var1: Entity = EntityFindUtil.findEntity(var10000, this.towedByUUID)
            return var1 as? VehicleEntity
         }
      }


   public open fun isTowing(entity: Entity): Boolean {
      return this.towingUUIDs.contains(entity.getStringUUID())
   }

   public open fun isTowingAny(): Boolean {
      return !this.towingUUIDs.isEmpty()
   }

   public open var yawWhileShoot: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(YAW_WHILE_SHOOT, this, $$delegatedProperties[52]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(YAW_WHILE_SHOOT, this, $$delegatedProperties[52], var1)
      }


   @JvmStatic
   fun `getYawWhileShoot$delegate`(var0: VehicleEntity) {
      YAW_WHILE_SHOOT
   }

   public open var hornVolume: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(HORN_VOLUME, this, $$delegatedProperties[53]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(HORN_VOLUME, this, $$delegatedProperties[53], var1)
      }


   @JvmStatic
   fun `getHornVolume$delegate`(var0: VehicleEntity) {
      HORN_VOLUME
   }

   public open var isWreck: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(IS_WRECK, this, $$delegatedProperties[54])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(IS_WRECK, this, $$delegatedProperties[54], var1)
      }


   @JvmStatic
   fun `isWreck$delegate`(var0: VehicleEntity) {
      IS_WRECK
   }

   public open var sympatheticDetonated: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(SYMPATHETIC_DETONATED, this, $$delegatedProperties[55])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SYMPATHETIC_DETONATED, this, $$delegatedProperties[55], var1)
      }


   @JvmStatic
   fun `getSympatheticDetonated$delegate`(var0: VehicleEntity) {
      SYMPATHETIC_DETONATED
   }

   public open var turretBurned: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(TURRET_BURNED, this, $$delegatedProperties[56])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TURRET_BURNED, this, $$delegatedProperties[56], var1)
      }


   @JvmStatic
   fun `getTurretBurned$delegate`(var0: VehicleEntity) {
      TURRET_BURNED
   }

   public open var turretBurnTimer: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(TURRET_BURN_TIMER, this, $$delegatedProperties[57]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TURRET_BURN_TIMER, this, $$delegatedProperties[57], var1)
      }


   @JvmStatic
   fun `getTurretBurnTimer$delegate`(var0: VehicleEntity) {
      TURRET_BURN_TIMER
   }

   public open var hoverMode: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(HOVER_MODE, this, $$delegatedProperties[58])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(HOVER_MODE, this, $$delegatedProperties[58], var1)
      }


   @JvmStatic
   fun `getHoverMode$delegate`(var0: VehicleEntity) {
      HOVER_MODE
   }

   public open val hornSound: SoundEvent
      public open get() {
         return this.computed().hornSound
      }


   public open fun horn() {
      this.hornVolume = this.hornVolume + 0.7F
   }

   public open fun hornWorking(): Boolean {
      return org.joml.Math.abs(this.hornVolume) > 0.05
   }

   public open fun stuka(): Boolean {
      return this.getXRot() > 5.0F && this.getXRot() < 175.0F && this.getDeltaMovement().y < -0.4 && !this.onGround()
   }

   public open fun heliCrash(): Boolean {
      return this.vehicleType === VehicleType.HELICOPTER && this.health < this.getMaxHealth() * 0.1F && !this.onGround()
   }

   public open fun vehicleSkip(): Boolean {
      return this.engineInfo is EngineInfo.Wheel
         && this.engineInfo !is EngineInfo.WheelChair
         && (if (this.engineInfo is EngineInfo.Track) this.drift() else this.upInputDown)
         && this.onGround()
         && this.getDeltaMovement().horizontalDistanceSqr() > (if (this.engineInfo is EngineInfo.Track) 4.0E-4 else 0.01)
      }

   public open fun drift(): Boolean {
      return this.upInputDown && (this.rightInputDown || this.leftInputDown)
   }

   public open val vehicleType: VehicleType?
      public open get() {
         return this.computed().type
      }


   public open val isAmphibious: Boolean
      public open get() {
         return VehicleMiscUtils.isAmphibious(this)
      }


   @OnlyIn(Dist.CLIENT)
   public open fun firstPersonAmmoComponent(data: GunData, player: Player?): Component {
      return VehicleClientUtils.firstPersonAmmoComponent(this, data, player)
   }

   @OnlyIn(Dist.CLIENT)
   public open fun thirdPersonAmmoComponent(data: GunData, player: Player?): Component {
      return VehicleClientUtils.thirdPersonAmmoComponent(this, data, player)
   }

   public override fun getOBBs(): MutableList<OBB> {
      if (this.obbCache == null) {
         this.obbCache = SequencesKt.toMutableList(SequencesKt.map(CollectionsKt.asSequence(this.obb), { it: OBBInfo ->
            it.getOBB()
         }))
      }

      val var10000: java.util.List = this.obbCache
      return var10000
   }

   public open fun getCombinedAABB(): AABB {
      if (this.enableAABB() || this.getCollisionOBBInfo() == null) {
         val var2: AABB = this.getBoundingBox()
         return var2
      } else if (this.combinedAabbCache != null && this.combinedAabbCacheTick == this.tickCount) {
         val var1: AABB = this.combinedAabbCache
         return var1
      } else {
         this.combinedAabbCache = VehicleMotionUtils.calculateCombinedAABBOptimized(this)
         this.combinedAabbCacheTick = this.tickCount
         val var10000: AABB = this.combinedAabbCache
         return var10000
      }
   }

   public open fun invalidateAABBCache() {
      this.combinedAabbCache = null
      this.combinedAabbCacheTick = -1
   }

   public open fun refreshBoundingBoxFromOBBs() {
      if (!this.enableAABB()) {
         this.invalidateAABBCache()
         val aabb: AABB = this.getCombinedAABB()
         if (!aabb.hasNaN() && aabb.getSize() > 0.0) {
            this.setBoundingBox(aabb)
         }
      }
   }

   public open fun getCollisionOBB(): OBB? {
      val var3: java.util.Iterator = this.getOBBs().iterator()

      var var10000: Any
      while (true) {
         if (var3.hasNext()) {
            val `element$iv`: Any = var3.next()
            if ((`element$iv` as OBB).part != OBB.Part.COLLISION) {
               continue
            }

            var10000 = `element$iv`
            break
         }

         var10000 = null
         break
      }

      return var10000 as OBB
   }

   public open fun getCollisionOBBInfo(): OBBInfo? {
      val var3: java.util.Iterator = this.obb.iterator()

      var var10000: Any
      while (true) {
         if (var3.hasNext()) {
            val `element$iv`: Any = var3.next()
            if ((`element$iv` as OBBInfo).part != OBB.Part.COLLISION) {
               continue
            }

            var10000 = `element$iv`
            break
         }

         var10000 = null
         break
      }

      return var10000 as OBBInfo
   }

   public open fun getEnergyDataAccessor(): EntityDataAccessor<Int> {
      return ENERGY
   }

   public open fun generateWreckageLoot() {
      VehicleLootUtils.generateWreckageLoot(this)
   }

   open fun computeProperties(data: VehicleData, rawData: DefaultVehicleData): DefaultVehicleData {
      com.atsuishio.superbwarfare.data.vehicle.VehiclePropertyModifier.DefaultImpls.computeProperties(this, data, rawData)
   }

   override fun enableAABB(): Boolean {
      OBBEntity.DefaultImpls.enableAABB(this)
   }

   override fun isInObb(pos: BlockPos, vec3: Vec3): Boolean {
      OBBEntity.DefaultImpls.isInObb(this, pos, vec3)
   }

   override fun isInObb(entity: Entity, vec3: Vec3): Boolean {
      OBBEntity.DefaultImpls.isInObb(this, entity, vec3)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      OVERRIDE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      SKIN_ID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      LAST_ATTACKER_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      LAST_DRIVER_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, ModSerializers.SHORT_LIST_LIST_SERIALIZER.get() as EntityDataSerializer)
      DOG_TAG_ICON = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      AI_TURRET_TARGET_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      AI_PASSENGER_WEAPON_TARGET_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      DELTA_ROT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      MOUSE_SPEED_X = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      MOUSE_SPEED_Y = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, ModSerializers.INT_LIST_SERIALIZER.get() as EntityDataSerializer)
      SELECTED_WEAPON = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      TURRET_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      L_WHEEL_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      R_WHEEL_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      MAIN_ENGINE_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SUB_ENGINE_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      TURRET_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      L_WHEEL_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      R_WHEEL_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      MAIN_ENGINE_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      SUB_ENGINE_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      HORN_VOLUME = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SERVER_YAW = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SERVER_PITCH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      CANNON_RECOIL_TIME = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      CANNON_RECOIL_FORCE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      POWER = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      YAW_WHILE_SHOOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      DECOY_COUNT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      DECOY_RELOAD_COOLDOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      DECOY_ITEM_COUNT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SYNCHED_PROPELLER_ROT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      PROPELLER_ROT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SYNCHED_GEAR_ROT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      GEAR_UP = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      FORWARD_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      BACK_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      LEFT_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      RIGHT_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      UP_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      DOWN_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      DECOY_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      FIRE_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      SPRINT_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      PLANE_BREAK = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      ENERGY = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      LASER_LENGTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      LASER_SCALE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      LASER_SCALE_O = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      CHARGE_PROGRESS = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      IS_WRECK = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      SYMPATHETIC_DETONATED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      TURRET_BURNED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      TURRET_BURN_TIMER = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      HOVER_MODE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      LOCKED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, ModSerializers.VEHICLE_GUN_DATA_MAP_SERIALIZER.get() as EntityDataSerializer)
      GUN_DATA_MAP = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.QUATERNION)
      LOITER_PARAMS = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      LOITER_ACTIVE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.COMPOUND_TAG)
      TOWING_UUIDS = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      TOWED_BY_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      LIFT_OFFSET = var10000
      BvrSyncExclusion.INSTANCE.scanClass(VehicleEntity::class.java)
      BvrSyncExclusion.INSTANCE.registerDirectKeys(VehicleEntity::class.java, "Inventory", "LoiterX", "LoiterY", "LoiterZ", "LoiterR", "PropellerRotO")
   }

   public companion object {
      public const val TAG_SEAT_INDEX: String = "SBWSeatIndex"
      private const val ENV_RATE_RECOMPUTE_INTERVAL: Int = 4
      private const val OBB_GROUND_CACHE_TICKS: Int = 2
      private const val BACKUP_AMMO_UPDATE_INTERVAL: Int = 100

      @JvmField
      @NotNull
      public final val HEALTH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val OVERRIDE: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val SKIN_ID: EntityDataAccessor<String>

      @ExcludeBvrSync(nbtKey = "LastAttacker")
      @JvmField
      @NotNull
      public final val LAST_ATTACKER_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val LAST_DRIVER_UUID: EntityDataAccessor<String>

      @ExcludeBvrSync(nbtKey = "DogTagIcon")
      @JvmField
      @NotNull
      public final val DOG_TAG_ICON: EntityDataAccessor<List<List<Short>>>

      @JvmField
      @NotNull
      public final val AI_TURRET_TARGET_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val AI_PASSENGER_WEAPON_TARGET_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val DELTA_ROT: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val MOUSE_SPEED_X: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val MOUSE_SPEED_Y: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "SelectedWeapon")
      @JvmField
      @NotNull
      public final val SELECTED_WEAPON: EntityDataAccessor<List<Int>>

      @ExcludeBvrSync(nbtKey = "TurretHealth")
      @JvmField
      @NotNull
      public final val TURRET_HEALTH: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "LeftWheelHealth")
      @JvmField
      @NotNull
      public final val L_WHEEL_HEALTH: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "RightWheelHealth")
      @JvmField
      @NotNull
      public final val R_WHEEL_HEALTH: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "MainEngineHealth")
      @JvmField
      @NotNull
      public final val MAIN_ENGINE_HEALTH: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "SubEngineHealth")
      @JvmField
      @NotNull
      public final val SUB_ENGINE_HEALTH: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "TurretDamaged")
      @JvmField
      @NotNull
      public final val TURRET_DAMAGED: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "LeftWheelDamaged")
      @JvmField
      @NotNull
      public final val L_WHEEL_DAMAGED: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "RightWheelDamaged")
      @JvmField
      @NotNull
      public final val R_WHEEL_DAMAGED: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "MainEngineDamaged")
      @JvmField
      @NotNull
      public final val MAIN_ENGINE_DAMAGED: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "SubEngineDamaged")
      @JvmField
      @NotNull
      public final val SUB_ENGINE_DAMAGED: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val HORN_VOLUME: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final var playTrackSound: Consumer<VehicleEntity?>
         private set

      @JvmField
      @NotNull
      public final var playEngineSound: Consumer<VehicleEntity?>
         private set

      @JvmField
      @NotNull
      public final var playSwimSound: Consumer<VehicleEntity?>
         private set

      @JvmField
      @NotNull
      public final var playHornSound: Consumer<VehicleEntity?>
         private set

      @JvmField
      @NotNull
      public final var playStukaSound: Consumer<VehicleEntity?>
         private set

      @JvmField
      @NotNull
      public final var playHeliCrashSound: Consumer<VehicleEntity?>
         private set

      @JvmField
      @NotNull
      public final var playVehicleSkipSound: Consumer<VehicleEntity?>
         private set

      @JvmField
      @Nullable
      public final var playFireSound: BiConsumer<VehicleEntity, String>?
         private set

      @JvmField
      public final var ignoreEntityGroundCheckStepping: Boolean
         private set

      @JvmField
      @NotNull
      public final val SERVER_YAW: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val SERVER_PITCH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val CANNON_RECOIL_TIME: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val CANNON_RECOIL_FORCE: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val POWER: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val YAW_WHILE_SHOOT: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "DecoyCount")
      @JvmField
      @NotNull
      public final val DECOY_COUNT: EntityDataAccessor<Int>

      @ExcludeBvrSync(nbtKey = "DecoyReloadCoolDown")
      @JvmField
      @NotNull
      public final val DECOY_RELOAD_COOLDOWN: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val DECOY_ITEM_COUNT: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val SYNCHED_PROPELLER_ROT: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val PROPELLER_ROT: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val SYNCHED_GEAR_ROT: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val GEAR_UP: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val FORWARD_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val BACK_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val LEFT_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val RIGHT_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val UP_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val DOWN_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val DECOY_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val FIRE_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val SPRINT_INPUT_DOWN: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val PLANE_BREAK: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "Energy")
      @JvmField
      @NotNull
      public final val ENERGY: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val LASER_LENGTH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val LASER_SCALE: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val LASER_SCALE_O: EntityDataAccessor<Float>

      @ExcludeBvrSync(nbtKey = "ChargeProgress")
      @JvmField
      @NotNull
      public final val CHARGE_PROGRESS: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val IS_WRECK: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val SYMPATHETIC_DETONATED: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "TurretBurned")
      @JvmField
      @NotNull
      public final val TURRET_BURNED: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "TurretBurnTimer")
      @JvmField
      @NotNull
      public final val TURRET_BURN_TIMER: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val HOVER_MODE: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "Locked")
      @JvmField
      @NotNull
      public final val LOCKED: EntityDataAccessor<Boolean>

      protected final val GUN_DATA_MAP: EntityDataAccessor<Map<String, GunData>>

      @JvmField
      @NotNull
      public final val LOITER_PARAMS: EntityDataAccessor<Quaternionf>

      @ExcludeBvrSync(nbtKey = "LoiterActive")
      @JvmField
      @NotNull
      public final val LOITER_ACTIVE: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val TOWING_UUIDS: EntityDataAccessor<CompoundTag>

      @JvmField
      @NotNull
      public final val TOWED_BY_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val LIFT_OFFSET: EntityDataAccessor<Float>
   }
}
