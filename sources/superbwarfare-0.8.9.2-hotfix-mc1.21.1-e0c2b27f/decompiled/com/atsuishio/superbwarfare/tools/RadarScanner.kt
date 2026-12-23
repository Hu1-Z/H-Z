package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.EntityRelationSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.RadarSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo
import java.util.ArrayList
import java.util.UUID
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nRadarScanner.kt\nKotlin\n*S Kotlin\n*F\n+ 1 RadarScanner.kt\ncom/atsuishio/superbwarfare/tools/RadarScanner\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 _Sequences.kt\nkotlin/sequences/SequencesKt___SequencesKt\n*L\n1#1,282:1\n1869#2,2:283\n1321#3,2:285\n*S KotlinDebug\n*F\n+ 1 RadarScanner.kt\ncom/atsuishio/superbwarfare/tools/RadarScanner\n*L\n131#1:283,2\n249#1:285,2\n*E\n"])
public object RadarScanner {
   public fun sendRadarConfig(config: com.atsuishio.superbwarfare.tools.RadarScanner.RadarConfig, level: ServerLevel) {
      var recipients: java.util.List
      var effectiveYRot: Double
      var var13: RadarSyncMessage
      var var14: java.lang.String
      var var10002: ResourceLocation
      var var10003: RadarSyncMessage.SyncedRadar
      var var10005: Vec3
      var var10006: Double
      var var10007: Double
      run label25@{
         val var10000: java.util.List = level.players()
         recipients = SequencesKt.toList(SequencesKt.filter(CollectionsKt.asSequence(var10000), { it: ServerPlayer ->
            it == `$config`.owner || `$config`.shareWithTeammates && SeekTool.IS_FRIENDLY.test(`$config`.owner, it)
         }))
         effectiveYRot = config.effectiveYRot(level.getServer().getTickCount())
         var13 = RadarSyncMessage
         var10002 = level.dimension().location()
         var10003 = RadarSyncMessage.SyncedRadar
         var10005 = config.center
         var10006 = config.radius
         var10007 = config.sweepAngle
         val var10009: Component = config.owner.getDisplayName()
         if (var10009 != null) {
            var14 = var10009.getString()
            if (var14 != null) {
               return@label25
            }
         }

         var14 = ""
      }

      var10003./* $VF: Unable to resugar constructor */<init>(var10005, var10006, var10007, effectiveYRot, var14, config.showIcon, config.sourceId)
      var13./* $VF: Unable to resugar constructor */<init>(var10002, CollectionsKt.listOf(var10003))
      val msg: RadarSyncMessage = var13

      for (`element$iv` in recipients) {
         val it: ServerPlayer = `element$iv` as ServerPlayer
         MinecraftUtil.sendPacketTo(it as Player, msg)
      }
   }

   public fun scan(level: ServerLevel, config: com.atsuishio.superbwarfare.tools.RadarScanner.RadarConfig): com.atsuishio.superbwarfare.tools.RadarScanner.ScanResult {
      val dim: ResourceLocation = level.dimension().location()
      val radiusSq: Double = config.radius * config.radius
      val angleRad: Double = config.effectiveYRot(level.getServer().getTickCount()) * Math.PI / 180.0
      val sweepDir: Vec3 = Vec3(Mth.sin((float)angleRad), 0.0, -Mth.cos((float)angleRad))
      val hostileList: java.util.List = ArrayList()
      val neutralList: java.util.List = ArrayList()
      val playerInfoList: java.util.List = ArrayList()
      if (config.searchType === RadarScanner.SearchType.VEHICLES || config.searchType === RadarScanner.SearchType.ALL) {
         for (`$i$f$forEach` in ServerSyncedEntityHandler.getEntries(dim)) {
            if (`$i$f$forEach`.entityId != config.owner.getId()
               && !(
                  `$i$f$forEach`.pos.distanceToSqr(config.center)
                     > radiusSq * (if (config.affectedByStealthTarget) `$i$f$forEach`.trackDistanceMultiply * `$i$f$forEach`.trackDistanceMultiply else 1.0)
               )) {
               var var10000: Entity = level.getEntity(`$i$f$forEach`.entityId)
               if (var10000 != null
                  && (var10000 !is VehicleEntity || !(var10000 as VehicleEntity).isWreck)
                  && !ServerSyncedEntityHandler.isUnderground(var10000)) {
                  val var19: Vec3 = config.center.vectorTo(`$i$f$forEach`.pos).multiply(1.0, 0.0, 1.0)
                  if (!(VectorTool.calculateAngle(var19, sweepDir) > config.sweepAngle / 2.0)
                     && SeekTool.NOT_IN_SMOKE.test(var10000)
                     && (
                        config.minTargetHeight == null
                           || config.maxTargetHeight == null
                           || SeekTool.IN_HEIGHT_RANGE.test(var10000, config.minTargetHeight, config.maxTargetHeight)
                     )) {
                     if (var10000 is MissileProjectile) {
                        val missileOwner: Entity = (var10000 as MissileProjectile).getOwner()
                        if (missileOwner == null || !SeekTool.IS_FRIENDLY.test(config.owner, missileOwner)) {
                           hostileList.add(`$i$f$forEach`.entityId)
                        }
                     } else {
                        if (this.isNeutral(var10000)) {
                           neutralList.add(`$i$f$forEach`.entityId)
                        } else if (!SeekTool.IS_FRIENDLY.test(config.owner, var10000)) {
                           if (var10000 is Player && (var10000 as Player).getTeam() == null) {
                              neutralList.add(`$i$f$forEach`.entityId)
                           } else {
                              run label160@{
                                 if (var10000 is VehicleEntity && (var10000 as VehicleEntity).getFirstPassenger() is Player) {
                                    var10000 = (var10000 as VehicleEntity).getFirstPassenger()
                                    if ((var10000 as Player).getTeam() == null) {
                                       neutralList.add(`$i$f$forEach`.entityId)
                                       return@label160
                                    }
                                 }

                                 if (var10000 is LivingEntity
                                    && (var10000 as LivingEntity).getTeam() == null
                                    && (var10000 as LivingEntity).getType().getCategory() != MobCategory.MONSTER) {
                                    neutralList.add(`$i$f$forEach`.entityId)
                                 } else {
                                    hostileList.add(`$i$f$forEach`.entityId)
                                 }
                              }
                           }
                        }

                        if (var10000 is Player && !SeekTool.IS_FRIENDLY.test(config.owner, var10000)) {
                           var var28: Boolean
                           var var10001: PlayerInfoSyncMessage.SyncedPlayerInfo
                           var var10003: UUID
                           var var10004: Vec3
                           var var10005: java.lang.String
                           var var10006: Boolean
                           run label166@{
                              var10001 = PlayerInfoSyncMessage.SyncedPlayerInfo
                              var10003 = (var10000 as Player).getUUID()
                              var10004 = var10000.position()
                              var10005 = (var10000 as Player).getName().getString()
                              var10006 = (var10000 as Player).getVehicle() != null
                              if ((var10000 as Player).getVehicle() != null) {
                                 val var10007: Entity = (var10000 as Player).getVehicle()
                                 if ((if (var10007 != null) var10007.getControllingPassenger() else null) == var10000) {
                                    var28 = true
                                    return@label166
                                 }
                              }

                              var28 = false
                           }

                           var10001./* $VF: Unable to resugar constructor */<init>(
                              var10003,
                              var10004,
                              var10005,
                              var10006,
                              var28,
                              if ((var10000 as Player).getTeam() == null) "neutral" else "hostile",
                              (var10000 as Player).getId()
                           )
                           playerInfoList.add(var10001)
                        }
                     }
                  }
               }
            }
         }
      }

      if (config.searchType === RadarScanner.SearchType.LIVING) {
         val var27: java.lang.Iterable = level.getAllEntities()

         for (`element$iv` in SequencesKt.filter(
            SequencesKt.filter(
               SequencesKt.filter(
                  CollectionsKt.asSequence(var27),
                  { it: Entity ->
                     it is LivingEntity
                        && !ServerSyncedEntityHandler.isUnderground(it)
                        && (it as LivingEntity).getId() != `$config`.owner.getId()
                        && (it as LivingEntity).distanceToSqr(`$config`.center) <= `$radiusSq`
                     }
               ),
               { it: Entity ->
                  val toEntity: Vec3 = `$config`.center.vectorTo(it.position()).multiply(1.0, 0.0, 1.0)
                  VectorTool.calculateAngle(toEntity, `$sweepDir`) <= `$config`.sweepAngle / 2.0
               }
            ),
            { it: Entity ->
               SeekTool.NOT_IN_SMOKE.test(it) && !SeekTool.IS_FRIENDLY.test(`$config`.owner, it)
            }
         )) {
            val var24: Entity = `element$iv` as Entity
            ServerSyncedEntityHandler.register$default(var24, null, 2, null)
            if (var24.getType().getCategory() === MobCategory.MONSTER) {
               hostileList.add(var24.getId())
            } else {
               neutralList.add(var24.getId())
            }
         }
      }

      return RadarScanner.ScanResult(dim, hostileList, neutralList, playerInfoList)
   }

   public fun isNeutral(entity: Entity): Boolean {
      label62@
      if (entity !is VehicleEntity) {
         return false
      } else {
         return !(entity as VehicleEntity).isWreck
            && (entity as VehicleEntity).getFirstPassenger() == null
            && (entity !is OwnableEntity || (entity as OwnableEntity).getOwnerUUID() == null)
            && ((entity as VehicleEntity).lastDriverUUID == "undefined" || (entity as VehicleEntity).lastDriverUUID.length() == 0)
         }
   }

   public data class RadarConfig(owner: Player,
      center: Vec3,
      radius: Double,
      sweepAngle: Double,
      yRot: Double = 0.0,
      rotationSpeed: Double = 0.0,
      searchType: com.atsuishio.superbwarfare.tools.RadarScanner.SearchType,
      minTargetHeight: Double? = null,
      maxTargetHeight: Double? = null,
      shareWithTeammates: Boolean = true,
      showIcon: Boolean = true,
      sourceId: String = "",
      affectedByStealthTarget: Boolean = true
   ) {
      public final val owner: Player
      public final val center: Vec3
      public final val radius: Double
      public final val sweepAngle: Double
      public final val yRot: Double
      public final val rotationSpeed: Double
      public final val searchType: com.atsuishio.superbwarfare.tools.RadarScanner.SearchType
      public final val minTargetHeight: Double?
      public final val maxTargetHeight: Double?
      public final val shareWithTeammates: Boolean
      public final val showIcon: Boolean
      public final val sourceId: String
      public final val affectedByStealthTarget: Boolean

      init {
         this.owner = owner
         this.center = center
         this.radius = radius
         this.sweepAngle = sweepAngle
         this.yRot = yRot
         this.rotationSpeed = rotationSpeed
         this.searchType = searchType
         this.minTargetHeight = minTargetHeight
         this.maxTargetHeight = maxTargetHeight
         this.shareWithTeammates = shareWithTeammates
         this.showIcon = showIcon
         this.sourceId = sourceId
         this.affectedByStealthTarget = affectedByStealthTarget
      }

      public fun effectiveYRot(currentTick: Int): Double {
         return if (this.rotationSpeed == 0.0) this.yRot else (this.yRot + currentTick * this.rotationSpeed) % 360.0
      }

      public operator fun component1(): Player {
         return this.owner
      }

      public operator fun component2(): Vec3 {
         return this.center
      }

      public operator fun component3(): Double {
         return this.radius
      }

      public operator fun component4(): Double {
         return this.sweepAngle
      }

      public operator fun component5(): Double {
         return this.yRot
      }

      public operator fun component6(): Double {
         return this.rotationSpeed
      }

      public operator fun component7(): com.atsuishio.superbwarfare.tools.RadarScanner.SearchType {
         return this.searchType
      }

      public operator fun component8(): Double? {
         return this.minTargetHeight
      }

      public operator fun component9(): Double? {
         return this.maxTargetHeight
      }

      public operator fun component10(): Boolean {
         return this.shareWithTeammates
      }

      public operator fun component11(): Boolean {
         return this.showIcon
      }

      public operator fun component12(): String {
         return this.sourceId
      }

      public operator fun component13(): Boolean {
         return this.affectedByStealthTarget
      }

      public fun copy(
         owner: Player = this.owner,
         center: Vec3 = this.center,
         radius: Double = this.radius,
         sweepAngle: Double = this.sweepAngle,
         yRot: Double = this.yRot,
         rotationSpeed: Double = this.rotationSpeed,
         searchType: com.atsuishio.superbwarfare.tools.RadarScanner.SearchType = this.searchType,
         minTargetHeight: Double? = this.minTargetHeight,
         maxTargetHeight: Double? = this.maxTargetHeight,
         shareWithTeammates: Boolean = this.shareWithTeammates,
         showIcon: Boolean = this.showIcon,
         sourceId: String = this.sourceId,
         affectedByStealthTarget: Boolean = this.affectedByStealthTarget
      ): com.atsuishio.superbwarfare.tools.RadarScanner.RadarConfig {
         return RadarScanner.RadarConfig(
            owner,
            center,
            radius,
            sweepAngle,
            yRot,
            rotationSpeed,
            searchType,
            minTargetHeight,
            maxTargetHeight,
            shareWithTeammates,
            showIcon,
            sourceId,
            affectedByStealthTarget
         )
      }

      public override fun toString(): String {
         return "RadarConfig(owner=${this.owner}, center=${this.center}, radius=${this.radius}, sweepAngle=${this.sweepAngle}, yRot=${this.yRot}, rotationSpeed=${this.rotationSpeed}, searchType=${this.searchType}, minTargetHeight=${this.minTargetHeight}, maxTargetHeight=${this.maxTargetHeight}, shareWithTeammates=${this.shareWithTeammates}, showIcon=${this.showIcon}, sourceId=${this.sourceId}, affectedByStealthTarget=${this.affectedByStealthTarget})"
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
                                                                                          (
                                                                                                   (this.owner.hashCode() * 31 + this.center.hashCode()) * 31
                                                                                                      + java.lang.Double.hashCode(this.radius)
                                                                                                )
                                                                                                * 31
                                                                                             + java.lang.Double.hashCode(this.sweepAngle)
                                                                                       )
                                                                                       * 31
                                                                                    + java.lang.Double.hashCode(this.yRot)
                                                                              )
                                                                              * 31
                                                                           + java.lang.Double.hashCode(this.rotationSpeed)
                                                                     )
                                                                     * 31
                                                                  + this.searchType.hashCode()
                                                            )
                                                            * 31
                                                         + (if (this.minTargetHeight == null) 0 else this.minTargetHeight.hashCode())
                                                   )
                                                   * 31
                                                + (if (this.maxTargetHeight == null) 0 else this.maxTargetHeight.hashCode())
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.shareWithTeammates)
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.showIcon)
                        )
                        * 31
                     + this.sourceId.hashCode()
               )
               * 31
            + java.lang.Boolean.hashCode(this.affectedByStealthTarget)
         }

      public override operator fun equals(other: Any?): Boolean {
         label94@
         if (this === other) {
            return true
         } else {
            return other is RadarScanner.RadarConfig
               && this.owner == (other as RadarScanner.RadarConfig).owner
               && this.center == (other as RadarScanner.RadarConfig).center
               && java.lang.Double.compare(this.radius, (other as RadarScanner.RadarConfig).radius) == 0
               && java.lang.Double.compare(this.sweepAngle, (other as RadarScanner.RadarConfig).sweepAngle) == 0
               && java.lang.Double.compare(this.yRot, (other as RadarScanner.RadarConfig).yRot) == 0
               && java.lang.Double.compare(this.rotationSpeed, (other as RadarScanner.RadarConfig).rotationSpeed) == 0
               && this.searchType === (other as RadarScanner.RadarConfig).searchType
               && this.minTargetHeight == (other as RadarScanner.RadarConfig).minTargetHeight
               && this.maxTargetHeight == (other as RadarScanner.RadarConfig).maxTargetHeight
               && this.shareWithTeammates == (other as RadarScanner.RadarConfig).shareWithTeammates
               && this.showIcon == (other as RadarScanner.RadarConfig).showIcon
               && this.sourceId == (other as RadarScanner.RadarConfig).sourceId
               && this.affectedByStealthTarget == (other as RadarScanner.RadarConfig).affectedByStealthTarget
            }
      }
   }

   @SourceDebugExtension(["SMAP\nRadarScanner.kt\nKotlin\n*S Kotlin\n*F\n+ 1 RadarScanner.kt\ncom/atsuishio/superbwarfare/tools/RadarScanner$ScanResult\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,282:1\n1869#2,2:283\n1869#2,2:285\n*S KotlinDebug\n*F\n+ 1 RadarScanner.kt\ncom/atsuishio/superbwarfare/tools/RadarScanner$ScanResult\n*L\n96#1:283,2\n101#1:285,2\n*E\n"])
   public data class ScanResult(dim: ResourceLocation,
      hostileIds: List<Int>,
      neutralIds: List<Int>,
      playerInfos: List<SyncedPlayerInfo> = CollectionsKt.emptyList()
   ) {
      public final val dim: ResourceLocation
      public final val hostileIds: List<Int>
      public final val neutralIds: List<Int>
      public final val playerInfos: List<SyncedPlayerInfo>

      init {
         this.dim = dim
         this.hostileIds = hostileIds
         this.neutralIds = neutralIds
         this.playerInfos = playerInfos
      }

      public fun sendToClients(owner: Player, level: ServerLevel, shareWithTeammates: Boolean = true) {
         val var10000: java.util.List = level.players()
         val recipients: java.util.List = SequencesKt.toList(SequencesKt.filter(CollectionsKt.asSequence(var10000), { it: ServerPlayer ->
            it == `$owner` || `$shareWithTeammates` && SeekTool.IS_FRIENDLY.test(`$owner`, it)
         }))
         if (!this.hostileIds.isEmpty() || !this.neutralIds.isEmpty()) {
            val msg: EntityRelationSyncMessage = EntityRelationSyncMessage(this.dim, null, this.hostileIds, this.neutralIds, 2, null)

            for (`element$iv` in recipients) {
               val it: ServerPlayer = `element$iv` as ServerPlayer
               MinecraftUtil.sendPacketTo(it as Player, msg)
            }
         }

         if (!this.playerInfos.isEmpty()) {
            val var12: PlayerInfoSyncMessage = PlayerInfoSyncMessage(this.dim, this.playerInfos)

            for (var16 in recipients) {
               val var17: ServerPlayer = var16 as ServerPlayer
               MinecraftUtil.sendPacketTo(var17 as Player, var12)
            }
         }
      }

      public operator fun component1(): ResourceLocation {
         return this.dim
      }

      public operator fun component2(): List<Int> {
         return this.hostileIds
      }

      public operator fun component3(): List<Int> {
         return this.neutralIds
      }

      public operator fun component4(): List<SyncedPlayerInfo> {
         return this.playerInfos
      }

      public fun copy(
         dim: ResourceLocation = this.dim,
         hostileIds: List<Int> = this.hostileIds,
         neutralIds: List<Int> = this.neutralIds,
         playerInfos: List<SyncedPlayerInfo> = this.playerInfos
      ): com.atsuishio.superbwarfare.tools.RadarScanner.ScanResult {
         return RadarScanner.ScanResult(dim, hostileIds, neutralIds, playerInfos)
      }

      public override fun toString(): String {
         return "ScanResult(dim=${this.dim}, hostileIds=${this.hostileIds}, neutralIds=${this.neutralIds}, playerInfos=${this.playerInfos})"
      }

      public override fun hashCode(): Int {
         return ((this.dim.hashCode() * 31 + this.hostileIds.hashCode()) * 31 + this.neutralIds.hashCode()) * 31 + this.playerInfos.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label40@
         if (this === other) {
            return true
         } else {
            return other is RadarScanner.ScanResult
               && this.dim == (other as RadarScanner.ScanResult).dim
               && this.hostileIds == (other as RadarScanner.ScanResult).hostileIds
               && this.neutralIds == (other as RadarScanner.ScanResult).neutralIds
               && this.playerInfos == (other as RadarScanner.ScanResult).playerInfos
            }
      }
   }

   public enum class SearchType {
      VEHICLES,
      LIVING,
      ALL;

      @JvmStatic
      fun getEntries(): EnumEntries<RadarScanner.SearchType> {
         $ENTRIES
      }
   }
}
