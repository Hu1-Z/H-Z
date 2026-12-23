package com.atsuishio.superbwarfare.data.vehicle

import com.atsuishio.superbwarfare.data.DataLoader
import com.atsuishio.superbwarfare.data.IDBasedData
import com.atsuishio.superbwarfare.data.ModColor
import com.atsuishio.superbwarfare.data.ObjectToList
import com.atsuishio.superbwarfare.data.StringToObject
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.PartHealth
import com.atsuishio.superbwarfare.data.vehicle.subdata.RadarInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeekInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleContainerType
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify
import com.atsuishio.superbwarfare.tools.JsonUtil
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import java.util.ArrayList
import java.util.Collections
import java.util.HashMap
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.Json
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

@Serializable
@SourceDebugExtension(["SMAP\nDefaultVehicleData.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DefaultVehicleData.kt\ncom/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,336:1\n1563#2:337\n1634#2,3:338\n*S KotlinDebug\n*F\n+ 1 DefaultVehicleData.kt\ncom/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData\n*L\n318#1:337\n318#1:338,3\n*E\n"])
public class DefaultVehicleData : IDBasedData<DefaultVehicleData> {
   @Transient
   private final var id: String = ""

   @Transient
   public final var isDefaultData: Boolean = true
      private set

   @SerialName("MaxHealth")
   public final var maxHealth: Float = 50.0F

   @SerialName("RepairCooldown")
   public final var repairCooldown: Int

   @SerialName("RepairAmount")
   public final var repairAmount: Float

   @SerialName("SelfHurtPercent")
   public final var selfHurtPercent: Float

   @SerialName("SelfHurtAmount")
   public final var selfHurtAmount: Float

   @SerialName("MaxEnergy")
   public final var maxEnergy: Int

   @SerialName("OBB")
   public final var obb: MutableList<OBBInfo>

   @SerialName("Seats")
   private final var seats: ObjectToList<SeatInfo>?

   @SerialName("Radar")
   public final var radar: ObjectToList<RadarInfo>?

   @SerialName("UpStep")
   public final var upStep: Float

   @SerialName("TrackDistanceMultiply")
   public final var trackDistanceMultiply: Double
      private set

   @SerialName("KeepChunkLoaded")
   public final var keepChunkLoaded: Boolean

   @SerialName("MouseSensitivity")
   public final var mouseSensitivity: Double

   @SerialName("PassengerRenderScale")
   public final var passengerRenderScale: Float

   @SerialName("AllowFreeCam")
   public final var allowFreeCam: Boolean

   @SerialName("HasDecoy")
   public final var hasDecoy: Boolean

   @SerialName("SmokeDecoy")
   public final var smokeDecoy: Boolean

   @SerialName("ApplyDefaultDamageModifiers")
   public final var applyDefaultDamageModifiers: Boolean
      private set

   @SerialName("SendHitParticles")
   public final var sendHitParticles: Boolean

   @SerialName("DamageModifiers")
   public final var damageModifiers: ObjectToList<StringToObject<DamageModify>>
      private set

   @SerialName("Mass")
   public final var mass: Float

   @SerialName("TowForceFactor")
   public final var towForceFactor: Float

   @SerialName("DecoyMagazineSize")
   public final var decoyMagazineSize: Int

   @SerialName("DecoyReloadTime")
   public final var decoyReloadTime: Int

   @SerialName("DestroyInfo")
   public final var destroyInfo: DestroyInfo

   @SerialName("SeekInfo")
   public final var seekInfo: SeekInfo?

   @SerialName("VehicleContainerType")
   public final var vehicleContainerType: VehicleContainerType

   @SerialName("HasUpgradeSlots")
   public final var hasUpgradeSlots: Boolean

   @SerialName("VehicleIcon")
   public final var vehicleIcon: ResourceLocation

   @SerialName("ContainerIcon")
   public final var containerIcon: ResourceLocation?

   @SerialName("HUDColor")
   public final var hudColor: ModColor

   @SerialName("LaserColor")
   public final var laserColor: ModColor

   @SerialName("LaserScale")
   public final var laserScale: Float

   @SerialName("Type")
   public final var type: VehicleType

   @SerialName("EngineType")
   public final var engineType: EngineType

   @SerialName("EngineInfo")
   public final var engineInfo: JsonObject

   @SerialName("EngineSound")
   public final var engineSound: SoundEvent

   @SerialName("HornSound")
   public final var hornSound: SoundEvent

   @SerialName("ThirdPersonCameraPos")
   public final var thirdPersonCameraPos: Vec3

   @SerialName("HasLowHealthWarning")
   public final var hasLowHealthWarning: Boolean

   @SerialName("ForwardTowed")
   public final var forwardTowed: Boolean

   @SerialName("RotateOffsetHeight")
   public final var rotateOffsetHeight: Float

   @SerialName("Weapons")
   private final var weapons: MutableMap<String, JsonObject>

   @Transient
   private final var processedWeapons: MutableMap<String, DefaultGunData>?

   @SerialName("CollisionLevel")
   public final var collisionLevel: CollisionLevel

   @SerialName("TurretPos")
   public final var turretPos: Vec3?

   @SerialName("TurretTurnSpeed")
   public final var turretTurnSpeed: Vec2

   @SerialName("TurretYawRange")
   public final var turretYawRange: Vec2

   @SerialName("TurretPitchRange")
   public final var turretPitchRange: Vec2

   @SerialName("TurretControllerIndex")
   public final var turretControllerIndex: Int

   @SerialName("TurretCustomPitch")
   public final var turretCustomPitch: Float

   @SerialName("HudType")
   public final var hudType: String

   @SerialName("BarrelPos")
   public final var barrelPos: Vec3

   @SerialName("PassengerWeaponStationPos")
   public final var passengerWeaponStationPos: Vec3?

   @SerialName("PassengerWeaponStationBarrelPos")
   public final var passengerWeaponStationBarrelPos: Vec3

   @SerialName("PassengerWeaponStationTurnSpeed")
   public final var passengerWeaponStationTurnSpeed: Vec2

   @SerialName("PassengerWeaponStationYawRange")
   public final var passengerWeaponStationYawRange: Vec2

   @SerialName("PassengerWeaponStationPitchRange")
   public final var passengerWeaponStationPitchRange: Vec2

   @SerialName("PassengerWeaponStationControllerIndex")
   public final var passengerWeaponStationControllerIndex: Int

   @SerialName("UsePassengerCreativeAmmoBox")
   public final var usePassengerCreativeAmmoBox: Boolean
      private set

   @SerialName("Gravity")
   public final var gravity: Double

   @SerialName("TerrainCompat")
   public final var terrainCompat: MutableList<Vec3>

   @SerialName("TerrainCompatRotateRate")
   public final var terrainCompatRotateRate: Float

   @SerialName("InertiaRotateRate")
   public final var inertiaRotateRate: Float

   @SerialName("PartHealth")
   public final var partHealth: PartHealth

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_0_1146()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_1_1146()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_2_1146()),
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_3_1146()),
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_4_1146()),
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_5_1146()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_6_1146()),
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_7_1146()),
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/DefaultVehicleData##Lambda_8_1146()),
      null,
      null,
      null
   );

   public override fun getId(): String {
      return this.id
   }

   public override fun setId(id: String) {
      this.id = id
   }

   public fun seats(): MutableList<SeatInfo> {
      if (this.seats == null) {
         return ArrayList<>()
      } else {
         val var10000: ObjectToList = this.seats
         val var1: java.util.List = Collections.unmodifiableList(var10000.list)
         return var1
      }
   }

   public fun weapons(): MutableMap<String, DefaultGunData> {
      if (this.processedWeapons != null) {
         val var16: java.util.Map = this.processedWeapons
         return var16
      } else {
         val map: HashMap = HashMap()

         for (entry in this.weapons.entrySet()) {
            val var10000: JsonObject = (entry.getValue() as JsonObject).deepCopy()
            var var10: JsonObject = var10000
            val primitive: JsonElement = var10000.get("Template")
            if (primitive is JsonPrimitive && (primitive as JsonPrimitive).isString()) {
               var10000.remove("Template")
               val templateValue: JsonObject = this.weapons.get((primitive as JsonPrimitive).getAsString())
               if (templateValue != null) {
                  val newValue: JsonObject = templateValue.deepCopy()

                  for (kv in var10000.entrySet()) {
                     newValue.add(kv.getKey() as java.lang.String, kv.getValue() as JsonElement)
                  }

                  var10 = newValue
               }
            }

            val var11: java.util.Map = map
            val var12: Any = entry.getKey()
            val var14: Json = DataLoader.INSTANCE.JSON
            val var10001: DeserializationStrategy = DefaultGunData.Companion.serializer() as DeserializationStrategy
            val var10002: JsonObject = var10.getAsJsonObject()
            var11.put(var12, var14.decodeFromJsonElement(var10001, JsonUtil.toKxJson(var10002 as JsonElement)))
         }

         this.processedWeapons = Collections.unmodifiableMap(map)
         val var15: java.util.Map = this.processedWeapons
         return var15
      }
   }

   public override fun limit() {
      this.maxHealth = Math.max(this.maxHealth, 0.0F)
      this.repairCooldown = Math.max(this.repairCooldown, 0)
      this.maxEnergy = Math.max(this.maxEnergy, 0)
      val `$this$map$iv`: java.lang.Iterable = this.obb
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.obb, 10))

      for (`item$iv$iv` in `$this$map$iv`) {
         val it: OBBInfo = `item$iv$iv` as OBBInfo
         (`item$iv$iv` as OBBInfo).limit()
         `destination$iv$iv`.add(it)
      }

      this.obb = CollectionsKt.toMutableList(`destination$iv$iv` as java.util.List)
      this.collisionLevel.level = RangesKt.coerceIn(this.collisionLevel.level, 0, 4)
   }

   public companion object {
      private fun <T> getConfigOrDefault(config: ConfigValue<T>): T {
         var var2: Any
         try {
            var2 = config.get()
         } catch (var4: Exception) {
            var2 = config.getDefault()
         }

         return (T)var2
      }

      public fun serializer(): KSerializer<DefaultVehicleData> {
         return DefaultVehicleData.$serializer.INSTANCE as KSerializer<DefaultVehicleData>
      }
   }
}
