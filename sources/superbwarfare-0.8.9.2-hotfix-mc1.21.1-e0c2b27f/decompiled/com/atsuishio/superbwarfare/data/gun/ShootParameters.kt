package com.atsuishio.superbwarfare.data.gun

import java.util.UUID
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Nullable

@JvmRecord
public data class ShootParameters(ammoSupplier: Entity?,
      shooter: Entity?,
      level: ServerLevel,
      shootPosition: Vec3,
      shootDirection: Vec3,
      data: GunData,
      spread: Double,
      zoom: Boolean,
      targetEntityUUID: UUID?,
      targetPos: Vec3?
   )
   : Record {
   @JvmField
   @Nullable
   public final val ammoSupplier: Entity?

   @JvmField
   @Nullable
   public final val shooter: Entity?

   @JvmField
   @NotNull
   public final val level: ServerLevel

   @JvmField
   @NotNull
   public final val shootPosition: Vec3

   @JvmField
   @NotNull
   public final val shootDirection: Vec3

   @JvmField
   @NotNull
   public final val data: GunData

   @JvmField
   public final val spread: Double

   @JvmField
   public final val zoom: Boolean

   @JvmField
   @Nullable
   public final val targetEntityUUID: UUID?

   @JvmField
   @Nullable
   public final val targetPos: Vec3?

   init {
      this.ammoSupplier = ammoSupplier
      this.shooter = shooter
      this.level = level
      this.shootPosition = shootPosition
      this.shootDirection = shootDirection
      this.data = data
      this.spread = spread
      this.zoom = zoom
      this.targetEntityUUID = targetEntityUUID
      this.targetPos = targetPos
   }

   public operator fun component1(): Entity? {
      return this.ammoSupplier
   }

   public operator fun component2(): Entity? {
      return this.shooter
   }

   public operator fun component3(): ServerLevel {
      return this.level
   }

   public operator fun component4(): Vec3 {
      return this.shootPosition
   }

   public operator fun component5(): Vec3 {
      return this.shootDirection
   }

   public operator fun component6(): GunData {
      return this.data
   }

   public operator fun component7(): Double {
      return this.spread
   }

   public operator fun component8(): Boolean {
      return this.zoom
   }

   public operator fun component9(): UUID? {
      return this.targetEntityUUID
   }

   public operator fun component10(): Vec3? {
      return this.targetPos
   }

   public fun copy(
      ammoSupplier: Entity? = this.ammoSupplier,
      shooter: Entity? = this.shooter,
      level: ServerLevel = this.level,
      shootPosition: Vec3 = this.shootPosition,
      shootDirection: Vec3 = this.shootDirection,
      data: GunData = this.data,
      spread: Double = this.spread,
      zoom: Boolean = this.zoom,
      targetEntityUUID: UUID? = this.targetEntityUUID,
      targetPos: Vec3? = this.targetPos
   ): ShootParameters {
      return ShootParameters(ammoSupplier, shooter, level, shootPosition, shootDirection, data, spread, zoom, targetEntityUUID, targetPos)
   }

   public override fun toString(): String {
      return "ShootParameters(ammoSupplier=${this.ammoSupplier}, shooter=${this.shooter}, level=${this.level}, shootPosition=${this.shootPosition}, shootDirection=${this.shootDirection}, data=${this.data}, spread=${this.spread}, zoom=${this.zoom}, targetEntityUUID=${this.targetEntityUUID}, targetPos=${this.targetPos})"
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
                                                                              (if (this.ammoSupplier == null) 0 else this.ammoSupplier.hashCode()) * 31
                                                                                 + (if (this.shooter == null) 0 else this.shooter.hashCode())
                                                                           )
                                                                           * 31
                                                                        + this.level.hashCode()
                                                                  )
                                                                  * 31
                                                               + this.shootPosition.hashCode()
                                                         )
                                                         * 31
                                                      + this.shootDirection.hashCode()
                                                )
                                                * 31
                                             + this.data.hashCode()
                                       )
                                       * 31
                                    + java.lang.Double.hashCode(this.spread)
                              )
                              * 31
                           + java.lang.Boolean.hashCode(this.zoom)
                     )
                     * 31
                  + (if (this.targetEntityUUID == null) 0 else this.targetEntityUUID.hashCode())
            )
            * 31
         + (if (this.targetPos == null) 0 else this.targetPos.hashCode())
      }

   public override operator fun equals(other: Any?): Boolean {
      label76@
      if (this === other) {
         return true
      } else {
         return other is ShootParameters
            && this.ammoSupplier == (other as ShootParameters).ammoSupplier
            && this.shooter == (other as ShootParameters).shooter
            && this.level == (other as ShootParameters).level
            && this.shootPosition == (other as ShootParameters).shootPosition
            && this.shootDirection == (other as ShootParameters).shootDirection
            && this.data == (other as ShootParameters).data
            && java.lang.Double.compare(this.spread, (other as ShootParameters).spread) == 0
            && this.zoom == (other as ShootParameters).zoom
            && this.targetEntityUUID == (other as ShootParameters).targetEntityUUID
            && this.targetPos == (other as ShootParameters).targetPos
         }
   }
}
