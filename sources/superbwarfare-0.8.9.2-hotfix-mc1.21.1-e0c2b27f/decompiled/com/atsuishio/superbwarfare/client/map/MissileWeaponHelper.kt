package com.atsuishio.superbwarfare.client.map

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import java.util.ArrayList
import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap.Types

@SourceDebugExtension(["SMAP\nMissileWeaponHelper.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MissileWeaponHelper.kt\ncom/atsuishio/superbwarfare/client/map/MissileWeaponHelper\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,235:1\n1#2:236\n1#2:258\n808#3,11:237\n1617#3,9:248\n1869#3:257\n1870#3:259\n1626#3:260\n295#3,2:261\n1761#3,3:263\n126#4:266\n153#4,3:267\n*S KotlinDebug\n*F\n+ 1 MissileWeaponHelper.kt\ncom/atsuishio/superbwarfare/client/map/MissileWeaponHelper\n*L\n57#1:258\n57#1:237,11\n57#1:248,9\n57#1:257\n57#1:259\n57#1:260\n75#1:261,2\n125#1:263,3\n223#1:266\n223#1:267,3\n*E\n"])
public object MissileWeaponHelper {
   public fun JsonObject.gsonBool(vararg keys: String): Boolean {
      val var3: Array<java.lang.String> = keys
      var var4: Int = 0
      val var5: Int = keys.length

      var var10000: java.lang.Boolean
      while (true) {
         if (var4 >= var5) {
            var10000 = null
            break
         }

         var10000 = if (`$this$gsonBool`.has(var3[var4])) `$this$gsonBool`.get(var3[var4]).getAsBoolean() else null
         if (var10000 != null) {
            break
         }

         var4++
      }

      return var10000 != null && var10000
   }

   public fun JsonObject.gsonDouble(vararg keys: String): Double? {
      val var3: Array<java.lang.String> = keys
      var var4: Int = 0
      val var5: Int = keys.length

      var var10000: java.lang.Double
      while (true) {
         if (var4 >= var5) {
            var10000 = null
            break
         }

         var10000 = if (`$this$gsonDouble`.has(var3[var4])) `$this$gsonDouble`.get(var3[var4]).getAsDouble() else null
         if (var10000 != null) {
            break
         }

         var4++
      }

      return var10000
   }

   private fun computeEntityHeightAboveGround(level: Level, entity: Entity): Double {
      return RangesKt.coerceAtLeast(entity.getY() - (double)level.getHeight(Types.WORLD_SURFACE, entity.getBlockX(), entity.getBlockZ()), 0.0)
   }

   public fun getSelectedVehicles(selectedEntities: List<Entity>, localPlayer: Player?): List<VehicleEntity> {
      val level: Level = if (localPlayer != null) localPlayer.level() else null
      var `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = selectedEntities
      var `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`$i$f$forEach` in `$this$mapNotNullTo$iv$iv`) {
         if (`$i$f$forEach` is VehicleEntity) {
            `destination$iv$iv`.add(`$i$f$forEach`)
         }
      }

      `$this$mapNotNullTo$iv$iv` = `destination$iv$iv` as java.util.List
      `destination$iv$iv` = ArrayList()

      for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
         val vehicle: VehicleEntity = `element$iv$iv$iv` as VehicleEntity
         val var18: Entity = if (level != null) level.getEntity((`element$iv$iv$iv` as VehicleEntity).getId()) else null
         val real: VehicleEntity = var18 as? VehicleEntity
         var var10000: Any = var18 as? VehicleEntity
         if (real == null) {
            var10000 = vehicle
         }

         if (var10000 != null) {
            `destination$iv$iv`.add(var10000)
         }
      }

      val sel: java.util.List = `destination$iv$iv` as java.util.List
      if (!(`destination$iv$iv` as java.util.List).isEmpty()) {
         return sel
      } else {
         val var25: Entity = if (localPlayer != null) localPlayer.getVehicle() else null
         return if ((var25 as? VehicleEntity) != null) CollectionsKt.listOf(var25 as? VehicleEntity) else CollectionsKt.emptyList()
      }
   }

   public fun findFirstVehicleWithWeapon(weaponName: String, vehicles: List<VehicleEntity>, player: Player?): VehicleEntity? {
      val var6: java.util.Iterator = vehicles.iterator()

      var var10000: Any
      while (true) {
         if (var6.hasNext()) {
            val `element$iv`: Any = var6.next()
            if (INSTANCE.queryWeaponAmmo(weaponName, CollectionsKt.listOf(`element$iv` as VehicleEntity)) <= 0) {
               continue
            }

            var10000 = `element$iv`
            break
         }

         var10000 = null
         break
      }

      return var10000 as VehicleEntity
   }

   public fun queryWeaponAmmo(weaponName: String, vehicles: List<VehicleEntity>): Int {
      if (vehicles.isEmpty()) {
         return 0
      } else {
         val var3: java.lang.Iterable = vehicles
         var var4: Int = 0

         for (var6 in var3) {
            val var10000: GunData = (var6 as VehicleEntity).gunDataMap.get(weaponName)
            val var13: Int
            if (var10000 == null) {
               var13 = 0
            } else {
               val ammoCost: Int = var10000.get(GunProp.AMMO_COST_PER_SHOOT).intValue()
               var13 = if (ammoCost <= 0) 999 else var10000.currentAvailableAmmo(null) / ammoCost
            }

            var4 += var13
         }

         return var4
      }
   }

   public fun aggregateWeapons(
      vehicles: List<VehicleEntity>,
      targetEntity: Entity?,
      requireLockEntity: Boolean,
      requireLockBlock: Boolean,
      targetHeight: Double = -1.0
   ): List<com.atsuishio.superbwarfare.client.map.MissileWeaponHelper.AggregatedWeapon> {
      if (vehicles.isEmpty()) {
         return CollectionsKt.emptyList()
      } else {
         if (targetEntity != null) {
            val level: java.lang.Iterable = vehicles
            var var10000: Boolean
            if (vehicles is java.util.Collection && (vehicles as java.util.Collection).isEmpty()) {
               var10000 = false
            } else {
               val var9: java.util.Iterator = level.iterator()

               while (true) {
                  if (!var9.hasNext()) {
                     var10000 = false
                     break
                  }

                  val targetDist: VehicleEntity = var9.next() as VehicleEntity
                  if (targetDist === targetEntity || targetDist.getId() == targetEntity.getId()) {
                     var10000 = true
                     break
                  }
               }
            }

            if (var10000) {
               return CollectionsKt.emptyList()
            }
         }

         val var36: Level = (CollectionsKt.first(vehicles) as VehicleEntity).level()
         val var74: Double
         if (targetHeight >= 0.0) {
            var74 = targetHeight
         } else if (targetEntity != null) {
            val var75: ClientSyncedEntityHandler.ClientSyncedEntity = ClientSyncedEntityHandler.getSyncedEntry(var36, targetEntity.getId())
            var74 = if (var75 != null) var75.heightAboveGround else this.computeEntityHeightAboveGround(var36, targetEntity)
         } else {
            var74 = -1.0
         }

         val var37: Double = var74
         val var38: LinkedHashMap = LinkedHashMap()

         @Metadata(
            mv = {2, 1, 0},
            k = 1,
            xi = 48,
            d1 = "\u0000%\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0015*\u0001\u0000\b\u008a\b\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0007HÆ\u0003J\t\u0010\u0017\u001a\u00020\tHÆ\u0003J6\u0010\u0018\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\tHÆ\u0001¢\u0006\u0002\u0010\u0019J\u0013\u0010\u001a\u001a\u00020\u00052\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001c\u001a\u00020\u0003HÖ\u0001J\t\u0010\u001d\u001a\u00020\u0007HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013¨\u0006\u001e",
            d2 = {
                  "com/atsuishio/superbwarfare/client/map/MissileWeaponHelper$aggregateWeapons$InnerAgg",
                  "",
                  "totalAmmo",
                  "",
                  "canLockEntity",
                  "",
                  "displayNameBase",
                  "",
                  "maxGuidedRange",
                  "",
                  "<init>",
                  "(IZLjava/lang/String;D)V",
                  "getTotalAmmo",
                  "()I",
                  "getCanLockEntity",
                  "()Z",
                  "getDisplayNameBase",
                  "()Ljava/lang/String;",
                  "getMaxGuidedRange",
                  "()D",
                  "component1",
                  "component2",
                  "component3",
                  "component4",
                  "copy",
                  "(IZLjava/lang/String;D)Lcom/atsuishio/superbwarfare/client/map/MissileWeaponHelper$aggregateWeapons$InnerAgg;",
                  "equals",
                  "other",
                  "hashCode",
                  "toString",
                  "superbwarfare"
            }
         )
         final class InnerAgg {
            private final int totalAmmo;
            private final boolean canLockEntity;
            private final java.lang.String displayNameBase;
            private final double maxGuidedRange;

            public InnerAgg(int totalAmmo, boolean canLockEntity, java.lang.String displayNameBase, double maxGuidedRange) {
               this.totalAmmo = totalAmmo
               this.canLockEntity = canLockEntity
               this.displayNameBase = displayNameBase
               this.maxGuidedRange = maxGuidedRange
            }

            public final int getTotalAmmo() {
               this.totalAmmo
            }

            public final boolean getCanLockEntity() {
               this.canLockEntity
            }

            public final java.lang.String getDisplayNameBase() {
               this.displayNameBase
            }

            public final double getMaxGuidedRange() {
               this.maxGuidedRange
            }

            public final int component1() {
               this.totalAmmo
            }

            public final boolean component2() {
               this.canLockEntity
            }

            public final java.lang.String component3() {
               this.displayNameBase
            }

            public final double component4() {
               this.maxGuidedRange
            }

            public final InnerAgg copy(int totalAmmo, boolean canLockEntity, java.lang.String displayNameBase, double maxGuidedRange) {
               object {
                  public final val totalAmmo: Int
                  public final val canLockEntity: Boolean
                  public final val displayNameBase: String
                  public final val maxGuidedRange: Double

                  init {
                     this.totalAmmo = totalAmmo
                     this.canLockEntity = canLockEntity
                     this.displayNameBase = displayNameBase
                     this.maxGuidedRange = maxGuidedRange
                  }

                  public operator fun component1(): Int {
                     this.totalAmmo
                  }

                  public operator fun component2(): Boolean {
                     this.canLockEntity
                  }

                  public operator fun component3(): String {
                     this.displayNameBase
                  }

                  public operator fun component4(): Double {
                     this.maxGuidedRange
                  }

                  public fun copy(
                     totalAmmo: Int = this.totalAmmo,
                     canLockEntity: Boolean = this.canLockEntity,
                     displayNameBase: String = this.displayNameBase,
                     maxGuidedRange: Double = this.maxGuidedRange
                  ): InnerAgg {
                     totalAmmo.InnerAgg(totalAmmo, canLockEntity, displayNameBase, maxGuidedRange)
                  }

                  public override fun toString(): String {
                     "InnerAgg(totalAmmo=${this.totalAmmo}, canLockEntity=${this.canLockEntity}, displayNameBase=${this.displayNameBase}, maxGuidedRange=${this.maxGuidedRange})"
                  }

                  public override fun hashCode(): Int {
                     ((Integer.hashCode(this.totalAmmo) * 31 + java.lang.Boolean.hashCode(this.canLockEntity)) * 31 + this.displayNameBase.hashCode()) * 31
                        + java.lang.Double.hashCode(this.maxGuidedRange)
                     }

                  public override operator fun equals(other: Any?): Boolean {
                     label40@
                     if (this === other) {
                        true
                     } else {
                        other is InnerAgg
                           && this.totalAmmo == (other as InnerAgg).totalAmmo
                           && this.canLockEntity == (other as InnerAgg).canLockEntity
                           && this.displayNameBase == (other as InnerAgg).displayNameBase
                           && java.lang.Double.compare(this.maxGuidedRange, (other as InnerAgg).maxGuidedRange) == 0
                        }
                  }
               }
            }

            @Override
            public java.lang.String toString() {
               "InnerAgg(totalAmmo=${this.totalAmmo}, canLockEntity=${this.canLockEntity}, displayNameBase=${this.displayNameBase}, maxGuidedRange=${this.maxGuidedRange})"
            }

            @Override
            public int hashCode() {
               ((Integer.hashCode(this.totalAmmo) * 31 + java.lang.Boolean.hashCode(this.canLockEntity)) * 31 + this.displayNameBase.hashCode()) * 31
                  + java.lang.Double.hashCode(this.maxGuidedRange)
               }

            @Override
            public boolean equals(Object other) {
               label40@
               if (this === other) {
                  true
               } else {
                  other is InnerAgg
                     && this.totalAmmo == (other as InnerAgg).totalAmmo
                     && this.canLockEntity == (other as InnerAgg).canLockEntity
                     && this.displayNameBase == (other as InnerAgg).displayNameBase
                     && java.lang.Double.compare(this.maxGuidedRange, (other as InnerAgg).maxGuidedRange) == 0
                  }
            }
         }
         for (var41 in vehicles) {
            for (`$this$mapTo$iv$iv` in var41.gunDataMap.entrySet()) {
               val `destination$iv$iv`: java.lang.String = `$this$mapTo$iv$iv`.getKey() as java.lang.String
               val `$i$f$mapTo`: GunData = `$this$mapTo$iv$iv`.getValue() as GunData
               val it: SeekWeaponInfo = `$i$f$mapTo`.get(GunProp.SEEK_WEAPON_INFO)
               var `item$iv$iv`: Boolean = it == null || it.canGuidedByRadar
               var canLockEntity: Boolean = it != null && it.onlyLockEntity
               var var20: Boolean = it != null && it.onlyLockBlock || it != null && it.inputBlockPos
               var name: Double = if (canLockEntity) (if (it != null) it.minTargetHeight else 0.0) else java.lang.Double.MAX_VALUE
               var inRange: Double = if (canLockEntity) (if (it != null) it.maxTargetHeight else 114514.0) else -1.0
               var ammoStr: Double = if (it != null) it.maxGuidedRange else 2048.0

               for (rawName in `$i$f$mapTo`.get(GunProp.AMMO_CONSUMER)) {
                  val var76: JsonObject = rawName.override
                  if (var76 != null) {
                     var var77: JsonObject = var76.getAsJsonObject("SeekWeaponInfo")
                     if (var77 == null) {
                        var77 = var76.getAsJsonObject("seekWeaponInfo")
                        if (var77 == null) {
                           continue
                        }
                     }

                     if (var77.has("CanGuidedByRadar")) {
                        `item$iv$iv` = var77.get("CanGuidedByRadar").getAsBoolean()
                     }

                     if (!canLockEntity) {
                        canLockEntity = this.gsonBool(var77, "OnlyLockEntity", "onlyLockEntity")
                        if (canLockEntity) {
                           var var78: java.lang.Double = this.gsonDouble(var77, "MinTargetHeight", "minTargetHeight")
                           name = var78 ?: 0.0
                           var78 = this.gsonDouble(var77, "MaxTargetHeight", "maxTargetHeight")
                           inRange = var78 ?: 114514.0
                        }
                     }

                     if (!var20) {
                        var20 = this.gsonBool(var77, "OnlyLockBlock", "onlyLockBlock") || this.gsonBool(var77, "InputBlockPos", "inputBlockPos")
                     }

                     val var71: java.lang.Double = this.gsonDouble(var77, "MaxGuidedRange", "maxGuidedRange")
                     if (var71 != null) {
                        ammoStr = var71
                     }
                  }
               }

               if (`item$iv$iv`
                  && (!requireLockEntity || canLockEntity || requireLockBlock && var20)
                  && (!requireLockBlock || var20 || requireLockEntity && canLockEntity)
                  && (requireLockEntity || requireLockBlock)
                  && (canLockEntity || var20)) {
                  if (requireLockEntity && canLockEntity && var37 >= 0.0 && (!(name <= var37) || !(var37 <= inRange))) {
                     canLockEntity = false
                  }

                  if (targetEntity != null && !canLockEntity && inRange > 0.0 && var37 > inRange) {
                     var20 = false
                  }

                  if (canLockEntity || var20) {
                     val var64: Int = this.queryWeaponAmmo(`destination$iv$iv`, CollectionsKt.listOf(var41))
                     if (var64 > 0) {
                        var var81: java.lang.String = `$i$f$mapTo`.get(GunProp.NAME)
                        if (var81 == null) {
                           var81 = `destination$iv$iv`
                        }

                        val var65: java.lang.String = var81

                        var var67: java.lang.String
                        try {
                           var67 = Component.translatable(var65).getString()
                        } catch (var35: Exception) {
                           var67 = var81
                        }

                        val var68: InnerAgg = var38.get(`destination$iv$iv`) as InnerAgg
                        if (var68 != null) {
                           var38.put(
                              `destination$iv$iv`,
                              var68.totalAmmo + var64.InnerAgg(
                                 var68.totalAmmo + var64, var68.canLockEntity, var68.displayNameBase, Math.min(var68.maxGuidedRange, ammoStr)
                              )
                           )
                        } else {
                           val var82: java.util.Map = var38
                           var82.put(`destination$iv$iv`, var64.InnerAgg(var64, canLockEntity, var67, ammoStr))
                        }
                     }
                  }
               }
            }
         }

         val var83: java.lang.Float
         if (targetEntity != null) {
            val var43: Entity = targetEntity
            val var47: java.util.Iterator = vehicles.iterator()
            if (!var47.hasNext()) {
               var83 = null
            } else {
               var var50: Float = (var47.next() as VehicleEntity).distanceTo(targetEntity)

               while (var47.hasNext()) {
                  var50 = Math.min(var50, (var47.next() as VehicleEntity).distanceTo(var43))
               }

               var83 = var50
            }
         } else {
            var83 = null
         }

         val var40: java.lang.Float = var83
         val var46: java.util.Map = var38
         val var48: java.util.Collection = ArrayList(var38.size())

         for (var57 in var46.entrySet()) {
            val var60: java.lang.String = var57.getKey() as java.lang.String
            val agg: InnerAgg = var57.getValue() as InnerAgg
            val var61: Boolean = var40 == null || var40.floatValue() <= agg.maxGuidedRange
            val var84: java.lang.String = if (var61)
               Component.translatable("context.superbwarfare.tactical_map.missile_ammo_count", arrayOf(agg.totalAmmo)).getString()
               else
               Component.translatable("context.superbwarfare.tactical_map.out_of_range").getString()
               val var86: java.lang.String
            if (StringsKt.contains$default(agg.displayNameBase, "%1$s", false, 2, null)) {
               val var85: java.lang.String = agg.displayNameBase
               var86 = StringsKt.replace$default(var85, "%1$s", var84, false, 4, null)
            } else {
               var86 = "${agg.displayNameBase}  $var84"
            }

            var48.add(MissileWeaponHelper.AggregatedWeapon(var60, var86, agg.totalAmmo, agg.canLockEntity, agg.maxGuidedRange, var61))
         }

         return var48 as MutableList<MissileWeaponHelper.AggregatedWeapon>
      }
   }

   public data class AggregatedWeapon(weaponName: String,
      displayNameBase: String,
      totalAmmo: Int,
      canLockEntity: Boolean,
      maxGuidedRange: Double = 2048.0,
      inRange: Boolean = true
   ) {
      public final val weaponName: String
      public final val displayNameBase: String
      public final val totalAmmo: Int
      public final val canLockEntity: Boolean
      public final val maxGuidedRange: Double
      public final val inRange: Boolean

      init {
         this.weaponName = weaponName
         this.displayNameBase = displayNameBase
         this.totalAmmo = totalAmmo
         this.canLockEntity = canLockEntity
         this.maxGuidedRange = maxGuidedRange
         this.inRange = inRange
      }

      public operator fun component1(): String {
         return this.weaponName
      }

      public operator fun component2(): String {
         return this.displayNameBase
      }

      public operator fun component3(): Int {
         return this.totalAmmo
      }

      public operator fun component4(): Boolean {
         return this.canLockEntity
      }

      public operator fun component5(): Double {
         return this.maxGuidedRange
      }

      public operator fun component6(): Boolean {
         return this.inRange
      }

      public fun copy(
         weaponName: String = this.weaponName,
         displayNameBase: String = this.displayNameBase,
         totalAmmo: Int = this.totalAmmo,
         canLockEntity: Boolean = this.canLockEntity,
         maxGuidedRange: Double = this.maxGuidedRange,
         inRange: Boolean = this.inRange
      ): com.atsuishio.superbwarfare.client.map.MissileWeaponHelper.AggregatedWeapon {
         return MissileWeaponHelper.AggregatedWeapon(weaponName, displayNameBase, totalAmmo, canLockEntity, maxGuidedRange, inRange)
      }

      public override fun toString(): String {
         return "AggregatedWeapon(weaponName=${this.weaponName}, displayNameBase=${this.displayNameBase}, totalAmmo=${this.totalAmmo}, canLockEntity=${this.canLockEntity}, maxGuidedRange=${this.maxGuidedRange}, inRange=${this.inRange})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((this.weaponName.hashCode() * 31 + this.displayNameBase.hashCode()) * 31 + Integer.hashCode(this.totalAmmo)) * 31
                              + java.lang.Boolean.hashCode(this.canLockEntity)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.maxGuidedRange)
               )
               * 31
            + java.lang.Boolean.hashCode(this.inRange)
         }

      public override operator fun equals(other: Any?): Boolean {
         label52@
         if (this === other) {
            return true
         } else {
            return other is MissileWeaponHelper.AggregatedWeapon
               && this.weaponName == (other as MissileWeaponHelper.AggregatedWeapon).weaponName
               && this.displayNameBase == (other as MissileWeaponHelper.AggregatedWeapon).displayNameBase
               && this.totalAmmo == (other as MissileWeaponHelper.AggregatedWeapon).totalAmmo
               && this.canLockEntity == (other as MissileWeaponHelper.AggregatedWeapon).canLockEntity
               && java.lang.Double.compare(this.maxGuidedRange, (other as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange) == 0
               && this.inRange == (other as MissileWeaponHelper.AggregatedWeapon).inRange
            }
      }
   }
}
