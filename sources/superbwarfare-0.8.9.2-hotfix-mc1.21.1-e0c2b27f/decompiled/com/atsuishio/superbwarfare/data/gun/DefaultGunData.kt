package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.IDBasedData
import com.atsuishio.superbwarfare.data.ModColor
import com.atsuishio.superbwarfare.data.ObjectToList
import com.atsuishio.superbwarfare.data.StringToObject
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

@Serializable
@SourceDebugExtension(["SMAP\nDefaultGunData.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DefaultGunData.kt\ncom/atsuishio/superbwarfare/data/gun/DefaultGunData\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,484:1\n1563#2:485\n1634#2,3:486\n1563#2:489\n1634#2,3:490\n774#2:493\n865#2,2:494\n1563#2:496\n1634#2,3:497\n*S KotlinDebug\n*F\n+ 1 DefaultGunData.kt\ncom/atsuishio/superbwarfare/data/gun/DefaultGunData\n*L\n161#1:485\n161#1:486,3\n204#1:489\n204#1:490,3\n210#1:493\n210#1:494,2\n230#1:496\n230#1:497,3\n*E\n"])
public class DefaultGunData : IDBasedData<DefaultGunData> {
   @Transient
   public final var itemId: String = ""

   @Transient
   public final var isDefaultData: Boolean = true

   @SerialName("MaxDurability")
   public final var maxDurability: Int

   @SerialName("DurabilityPerShoot")
   public final var durabilityPerShoot: Int = 1

   @SerialName("MaxEnergy")
   public final var maxEnergy: Int

   @SerialName("MaxReceiveEnergy")
   public final var maxReceiveEnergy: Int = -1

   @SerialName("MaxExtractEnergy")
   public final var maxExtractEnergy: Int = -1

   @SerialName("RecoilX")
   public final var recoilX: Double

   @SerialName("RecoilY")
   public final var recoilY: Double

   @SerialName("Recoil")
   public final var recoil: Double

   @SerialName("RecoilTime")
   public final var recoilTime: Int

   @SerialName("RecoilForce")
   public final var recoilForce: Float

   @SerialName("ShootShake")
   public final var shootShake: Vec3?

   @SerialName("DefaultZoom")
   public final var defaultZoom: Double = 1.25

   @SerialName("BoundBones")
   public final var boundBones: ObjectToList<String>? = ObjectToList()

   @SerialName("BoundBonesYaw")
   public final var boundBonesYaw: ObjectToList<String>? = ObjectToList()

   @SerialName("BoundBonesPitch")
   public final var boundBonesPitch: ObjectToList<String>? = ObjectToList()

   @SerialName("MinZoom")
   public final var minZoom: Double = this.defaultZoom

   @SerialName("MaxZoom")
   public final var maxZoom: Double = this.defaultZoom

   @SerialName("Spread")
   public final var spread: Double

   @SerialName("Damage")
   public final var damage: Double
      private set

   @SerialName("Headshot")
   public final var headshot: Double = 1.5

   @SerialName("Velocity")
   public final var velocity: Double
      private set

   @SerialName("Magazine")
   public final var magazine: Int

   @SerialName("Range")
   public final var range: Int = 128

   @SerialName("MeleeDamage")
   public final var meleeDamage: Double

   @SerialName("MeleeDuration")
   public final var meleeDuration: Int = 16

   @SerialName("MeleeDamageTime")
   public final var meleeDamageTime: Int = 6

   @SerialName("MeleeAngle")
   public final var meleeAngle: Int = 30

   @SerialName("MeleeRange")
   public final var meleeRange: Double

   @SerialName("Projectile")
   public final var projectile: StringToObject<ProjectileInfo> = StringToObject(ProjectileInfo())
      private set

   @SerialName("ShootPos")
   public final var shootPos: ShootPos = ShootPos()

   @SerialName("SeekWeaponInfo")
   public final var seekWeaponInfo: SeekWeaponInfo?

   @SerialName("ProjectileDummyInfo")
   public final var projectileDummyInfo: ProjectileDummyInfo?

   @SerialName("AmmoCostPerShoot")
   public final var ammoCostPerShoot: Int = 1

   @SerialName("ProjectileAmount")
   public final var projectileAmount: Int = 1

   @SerialName("Weight")
   public final var weight: Double = 1.0

   @SerialName("DefaultFireMode")
   public final var defaultFireMode: String = FireMode.SEMI.typeName

   @SerialName("AvailableFireModes")
   public final var availableFireModes: ObjectToList<StringToObject<FireModeInfo>> = ObjectToList(StringToObject(FireModeInfo()))

   @SerialName("ReloadTypes")
   public final var reloadTypes: Set<ReloadType> = SetsKt.setOf(ReloadType.MAGAZINE)

   @SerialName("SeekType")
   public final var seekType: SeekType? = SeekType.NONE

   @SerialName("GunType")
   public final var gunType: GunType = GunType.SPECIAL

   @SerialName("AutoReload")
   public final var autoReload: Boolean?

   @SerialName("WithdrawAmmoWhenChangeSlot")
   public final var withdrawAmmoWhenChangeSlot: Boolean

   @SerialName("ZoomReload")
   public final var zoomReload: Boolean = true

   @SerialName("ClearHoldProgressAfterShoot")
   public final var clearHoldProgressAfterShoot: Boolean

   @SerialName("BurstAmount")
   public final var burstAmount: Int

   @SerialName("BypassesArmor")
   public final var bypassesArmor: Double

   @SerialName("AmmoType")
   public final var ammoConsumers: ObjectToList<StringToObject<AmmoConsumer>> = ObjectToList()

   @SerialName("UseNacelleCamera")
   public final var useNacelleCamera: Boolean

   @Transient
   private final var ammoConsumersCache: List<AmmoConsumer>?

   @Transient
   private final var fireModesCache: List<FireModeInfo>?

   @SerialName("NormalReloadTime")
   public final var normalReloadTime: Int

   @SerialName("EmptyReloadTime")
   public final var emptyReloadTime: Int

   @SerialName("BoltActionTime")
   public final var boltActionTime: Int

   @SerialName("PrepareTime")
   public final var prepareTime: Int

   @SerialName("PrepareLoadTime")
   public final var prepareLoadTime: Int

   @SerialName("PrepareAmmoLoadTime")
   public final var prepareAmmoLoadTime: Int = 1

   @SerialName("PrepareEmptyTime")
   public final var prepareEmptyTime: Int

   @SerialName("IterativeTime")
   public final var iterativeTime: Int

   @SerialName("IterativeAmmoLoadTime")
   public final var iterativeAmmoLoadTime: Int = 1

   @SerialName("IterativeLoadAmount")
   public final var iterativeLoadAmount: Int = 1

   @SerialName("FinishTime")
   public final var finishTime: Int

   @SerialName("BurstCooldown")
   public final var burstCooldown: Int = 30

   @SerialName("SoundRadius")
   public final var soundRadius: Double

   @SerialName("RPM")
   public final var rpm: Int = 600

   @SerialName("ExplosionDamage")
   public final var explosionDamage: Double

   @SerialName("ExplosionRadius")
   public final var explosionRadius: Double

   @SerialName("Gravity")
   public final var gravity: Double = 0.05

   @SerialName("ShootDelay")
   public final var shootDelay: Int

   @SerialName("ShootDelayTime")
   public final var shootDelayTime: Int

   @SerialName("HeatPerShoot")
   public final var heatPerShoot: Double

   @SerialName("AvailablePerks")
   public final var availablePerks: ObjectToList<String> =
      ObjectToList(
         "@Ammo",
         "superbwarfare:field_doctor",
         "superbwarfare:powerful_attraction",
         "superbwarfare:intelligent_chip",
         "superbwarfare:monster_hunter",
         "superbwarfare:vorpal_weapon",
         "!superbwarfare:micro_missile",
         "!superbwarfare:longer_wire",
         "!superbwarfare:cupid_arrow"
      )

   @SerialName("DamageReduce")
   public final var damageReduce: DamageReduce = DamageReduce(null, 1, null)

   @SerialName("NaturalCooldown")
   public final var naturalCooldown: Double = 0.25

   @SerialName("InWaterCooldownRate")
   public final var inWaterCooldownRate: Double = 1.1

   @SerialName("InSnowCooldownRate")
   public final var inSnowCooldownRate: Double = 1.5

   @SerialName("InFireCooldownRate")
   public final var inFireCooldownRate: Double = 0.6

   @SerialName("InLavaCooldownRate")
   public final var inLavaCooldownRate: Double = 0.2

   @SerialName("ZoomSpreadRate")
   public final var zoomSpreadRate: Double = 0.1

   @SerialName("SeekTime")
   public final var seekTime: Int = 20

   @SerialName("SeekAngle")
   public final var seekAngle: Double = 10.0

   @SerialName("SeekRange")
   public final var seekRange: Double = 384.0

   @SerialName("MaxGuidedRange")
   public final var maxGuidedRange: Double = 1024.0

   @SerialName("CanGuidedByRadar")
   public final var canGuidedByRadar: Boolean = true

   @SerialName("AffectedByStealthTarget")
   public final var affectedByStealthTarget: Boolean = true

   @SerialName("MinTargetHeight")
   public final var minTargetHeight: Double

   @SerialName("MaxTargetHeight")
   public final var maxTargetHeight: Double = 114514.0

   @SerialName("SoundInfo")
   public final var soundInfo: SoundInfo = SoundInfo()

   @SerialName("ShootAnimationTime")
   public final var shootAnimationTime: Int

   @SerialName("SpreadAmount")
   public final var spreadAmount: Int = 10

   @SerialName("ApDurability")
   public final var apDurability: Int = 50

   @SerialName("SpreadAngle")
   public final var spreadAngle: Int = 15

   @SerialName("ShellType")
   public final var shellType: String = "Default"

   @SerialName("ProjectileLife")
   public final var projectileLife: Int = 400

   @SerialName("AddShooterDeltaMovement")
   public final var addShooterDeltaMovement: Boolean

   @SerialName("Icon")
   public final var icon: ResourceLocation

   @SerialName("Crosshair")
   public final var crosshair: String

   @SerialName("CrosshairZooming")
   public final var crosshairZooming: String

   @SerialName("CrosshairColor")
   public final var crosshairColor: ModColor

   @SerialName("Name")
   public final var name: String?

   @SerialName("UnderwaterMotionScale")
   public final var underwaterMotionScale: Float

   @SerialName("ExplosionDestroy")
   public final var explosionDestroy: Boolean

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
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
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_0_1335()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_1_1335()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_2_1335()),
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
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_3_1335()),
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_4_1335()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_5_1335()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_6_1335()),
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_7_1335()),
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_8_1335()),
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
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/DefaultGunData##Lambda_9_1335()),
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
      null
   );

   public override fun getId(): String {
      return this.itemId
   }

   public override fun setId(id: String) {
      this.itemId = id
   }

   public fun projectile(): ProjectileInfo {
      return this.projectile.value
   }

   public fun availableFireModes(): List<FireModeInfo> {
      val `$this$mapTo$iv$iv`: java.lang.Iterable = this.availableFireModes.list
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.availableFireModes.list, 10))

      for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
         `destination$iv$iv`.add((`item$iv$iv` as StringToObject).value)
      }

      return `destination$iv$iv` as MutableList<FireModeInfo>
   }

   public fun getProcessedAmmoConsumers(): List<AmmoConsumer> {
      if (this.ammoConsumersCache == null) {
         var `$this$filter$iv`: java.lang.Iterable = this.ammoConsumers.list
         var `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.ammoConsumers.list, 10))

         for (`element$iv$iv` in `$this$filter$iv`) {
            val c: StringToObject = `element$iv$iv` as StringToObject
            if (!((`element$iv$iv` as StringToObject).value as AmmoConsumer).initialized()) {
               (c.value as AmmoConsumer).init()
            }

            `destination$iv$iv`.add(c.value)
         }

         `$this$filter$iv` = `destination$iv$iv` as java.util.List
         `destination$iv$iv` = ArrayList()

         for (var18 in `$this$filter$iv`) {
            val var19: AmmoConsumer = var18 as AmmoConsumer
            val var10000: Boolean
            if ((var18 as AmmoConsumer).type === AmmoConsumer.AmmoConsumeType.INVALID) {
               Mod.LOGGER.warn("invalid ammo string {} for {}", var19.ammo, this.getId())
               var10000 = false
            } else {
               var10000 = true
            }

            if (var10000) {
               `destination$iv$iv`.add(var18)
            }
         }

         this.ammoConsumersCache = `destination$iv$iv` as MutableList<AmmoConsumer>
      }

      val var22: java.util.List = this.ammoConsumersCache
      return var22
   }

   public final val fireModes: List<FireModeInfo>
      public final get() {
         if (this.fireModesCache == null) {
            val `$this$map$iv`: java.lang.Iterable = this.availableFireModes.list
            val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.availableFireModes.list, 10))

            for (`item$iv$iv` in `$this$map$iv`) {
               val c: StringToObject = `item$iv$iv` as StringToObject
               ((`item$iv$iv` as StringToObject).value as FireModeInfo).init()
               `destination$iv$iv`.add(c.value)
            }

            this.fireModesCache = `destination$iv$iv` as MutableList<FireModeInfo>
         }

         val var10000: java.util.List = this.fireModesCache
         return var10000
      }


   public fun availablePerks(): List<String> {
      return this.availablePerks.list
   }

   public override fun limit() {
      this.maxDurability = Math.max(0, this.maxDurability)
      this.durabilityPerShoot = Math.max(0, this.durabilityPerShoot)
      this.maxEnergy = Math.max(0, this.maxEnergy)
      var temp: Int = RangesKt.coerceIn(this.maxReceiveEnergy, -1, this.maxEnergy)
      this.maxReceiveEnergy = if (temp < 0) this.maxEnergy else temp
      temp = RangesKt.coerceIn(this.maxExtractEnergy, -1, this.maxEnergy)
      this.maxExtractEnergy = if (temp < 0) this.maxEnergy else temp
      this.meleeDuration = Math.max(1, this.meleeDuration)
      this.meleeAngle = RangesKt.coerceIn(this.meleeAngle, 1, 180)
      this.zoomSpreadRate = RangesKt.coerceIn(this.zoomSpreadRate, 0.0, 1.0)
      this.range = Math.max(1, this.range)
      this.meleeDamageTime = Math.min(this.meleeDuration - 1, this.meleeDamageTime)
      this.ammoCostPerShoot = Math.max(0, this.ammoCostPerShoot)
      this.projectileAmount = Math.max(0, this.projectileAmount)
      this.weight = Math.max(1.0, this.weight)
      this.magazine = if (this.projectileAmount == 0 && this.meleeDamage > 0.0) 0 else Math.max(0, this.magazine)
      if (this.seekType == null) {
         this.seekType = SeekType.NONE
      }

      this.burstAmount = Math.max(0, this.burstAmount)
      this.rpm = RangesKt.coerceIn(this.rpm, 1, 114514)
      this.underwaterMotionScale = RangesKt.coerceIn(this.underwaterMotionScale, 0.0F, 1.0F)
   }

   public companion object {
      public final val DEFAULT_ICON: ResourceLocation

      public fun serializer(): KSerializer<DefaultGunData> {
         return DefaultGunData.$serializer.INSTANCE as KSerializer<DefaultGunData>
      }
   }
}
