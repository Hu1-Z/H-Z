package com.atsuishio.superbwarfare.client.map

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedPlayer
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.mojang.authlib.GameProfile
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.math.Axis
import java.util.ArrayList
import java.util.Arrays
import java.util.UUID
import java.util.WeakHashMap
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.PlayerFaceRenderer
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.minecraft.world.scores.PlayerTeam
import org.joml.Matrix4f

@SourceDebugExtension(["SMAP\nMapEntityRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MapEntityRenderer.kt\ncom/atsuishio/superbwarfare/client/map/MapEntityRenderer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,696:1\n1761#2,3:697\n1#3:700\n*S KotlinDebug\n*F\n+ 1 MapEntityRenderer.kt\ncom/atsuishio/superbwarfare/client/map/MapEntityRenderer\n*L\n154#1:697,3\n*E\n"])
public class MapEntityRenderer {
   public fun renderEntityBatch(
      guiGraphics: GuiGraphics,
      entities: List<Entity>,
      level: Level,
      tintColor: Int,
      relationKey: String,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      mapLeft: Int,
      mapTop: Int,
      mapAreaW: Int,
      mapAreaH: Int,
      scale: Double,
      pPartialTick: Float,
      mouseX: Int,
      mouseY: Int,
      selectedEntities: List<Entity>,
      outEntries: MutableList<com.atsuishio.superbwarfare.client.map.MapEntityRenderer.EntityRenderEntry>,
      onHover: (List<Component>, Int, Int) -> Unit,
      isDraggingLoiter: Boolean,
      loiterDragNewX: Double,
      loiterDragNewZ: Double,
      loiterDragExpireTime: Long
   ) {
      val half: Int = 12 / 2

      for (e in entities) {
         val pos: Vec3 = ClientSyncedEntityHandler.getExtrapolatedPos(level, e)
         val var38: Pair = CoordinateConverter.clampToMapArea$default(
            CoordinateConverter.INSTANCE,
            (double)((float)CoordinateConverter.INSTANCE.worldToScreenX(pos.x, mapCenterX, viewBlockX, scale)),
            (double)((float)CoordinateConverter.INSTANCE.worldToScreenY(pos.z, mapCenterY, viewBlockZ, scale)),
            mapLeft,
            mapTop,
            mapAreaW,
            mapAreaH,
            0,
            64,
            null
         )
         val clampedX: Float = (var38.component1() as java.lang.Number).floatValue()
         val clampedY: Float = (var38.component2() as java.lang.Number).floatValue()
         this.renderMapEntity(
            e,
            level,
            scale,
            pPartialTick,
            guiGraphics,
            tintColor,
            viewBlockX,
            viewBlockZ,
            mapCenterX,
            mapCenterY,
            mapLeft,
            mapTop,
            mapAreaW,
            mapAreaH,
            isDraggingLoiter,
            loiterDragNewX,
            loiterDragNewZ,
            loiterDragExpireTime
         )
         val `$this$any$iv`: java.lang.Iterable = selectedEntities
         var var10000: Boolean
         if (selectedEntities is java.util.Collection && (selectedEntities as java.util.Collection).isEmpty()) {
            var10000 = false
         } else {
            run label77@{
               for (`element$iv` in `$this$any$iv`) {
                  if ((`element$iv` as Entity).getId() == e.getId()) {
                     var10000 = true
                     return@label77
                  }
               }

               var10000 = false
            }
         }

         if (var10000) {
            this.drawSelectedBorder(guiGraphics, clampedX, clampedY)
         }

         if (clampedX - half <= mouseX && mouseX <= clampedX + half && clampedY - half <= mouseY && mouseY <= clampedY + half) {
            onHover(this.buildEntityTooltip(e, level, relationKey), mouseX, mouseY)
         }

         outEntries.add(
            MapEntityRenderer.EntityRenderEntry(e, clampedX, clampedY, StringsKt.removePrefix(relationKey, "context.superbwarfare.tactical_map.relation."))
         )
      }
   }

   private fun buildEntityTooltip(entity: Entity, level: Level, relationKey: String): List<Component> {
      var lines: java.util.List
      var var29: java.lang.String
      run label97@{
         lines = ArrayList()
         var var10001: MutableComponent = Component.translatable("context.superbwarfare.tactical_map.tooltip.name", arrayOf(entity.getDisplayName()))
            .withStyle(ChatFormatting.WHITE)
            lines.add(var10001)
         val pos: Vec3 = ClientSyncedEntityHandler.getExtrapolatedPos(level, entity)
         var10001 = Component.translatable(
               "context.superbwarfare.tactical_map.tooltip.pos",
               arrayOf(java.lang.String.valueOf((int)pos.x), java.lang.String.valueOf((int)pos.y), java.lang.String.valueOf((int)pos.z))
            )
            .withStyle(ChatFormatting.GRAY)
            lines.add(var10001)
         val var10000: LivingEntity = entity as? LivingEntity
         if ((entity as? LivingEntity) != null) {
            val var28: PlayerTeam = var10000.getTeam()
            if (var28 != null) {
               var29 = var28.getName()
               if (var29 != null) {
                  return@label97
               }
            }
         }

         val var30: VehicleEntity = entity as? VehicleEntity
         if ((entity as? VehicleEntity) != null) {
            val var31: Entity = var30.lastDriver
            if (var31 != null) {
               val var32: LivingEntity = var31 as? LivingEntity
               if ((var31 as? LivingEntity) != null) {
                  val var33: PlayerTeam = var32.getTeam()
                  if (var33 != null) {
                     var29 = var33.getName()
                     return@label97
                  }
               }

               var29 = null
               return@label97
            }
         }

         var29 = null
      }

      if (var29 != null && var29.length() != 0) {
         val var36: MutableComponent = Component.translatable("context.superbwarfare.tactical_map.tooltip.team", arrayOf(var29)).withStyle(ChatFormatting.AQUA)
         lines.add(var36)
      }

      val var20: ClientSyncedEntityHandler.ClientSyncedEntity = ClientSyncedEntityHandler.getSyncedEntry(level, entity.getId())
      val var21: Double = if (var20 != null) var20.heightAboveGround else this.computeEntityHeightAboveGround(level, entity)
      var var37: MutableComponent
      if (var21 >= 0.0) {
         val speedMs: Array<Any> = arrayOfNulls(1)
         val var25: Array<Any> = arrayOf(var21)
         val var10004: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var25, var25.length))
         speedMs[0] = var10004
         var37 = Component.translatable("context.superbwarfare.tactical_map.tooltip.height", speedMs)
      } else {
         var37 = Component.translatable("context.superbwarfare.tactical_map.tooltip.height_na")
      }

      lines.add(var37)
      if (entity is MissileProjectile) {
         run label102@{
            if (var20 != null) {
               var34 = var20.velocity
               if (var34 != null) {
                  return@label102
               }
            }

            var34 = Vec3.ZERO
         }

         val var26: Double = var34.length() * 20.0 / 340.0
         val var15: Array<Any> = arrayOfNulls(1)
         val var27: Array<Any> = arrayOf(var26)
         val var40: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var27, var27.length))
         var15[0] = var40
         var37 = Component.translatable("context.superbwarfare.tactical_map.tooltip.speed", var15).withStyle(ChatFormatting.GOLD)
         lines.add(var37)
      }

      var37 = Component.translatable(relationKey).withStyle(ChatFormatting.YELLOW)
      lines.add(var37)
      return lines
   }

   private fun computeEntityHeightAboveGround(level: Level, entity: Entity): Double {
      return RangesKt.coerceAtLeast(entity.getY() - (double)level.getHeight(Types.WORLD_SURFACE, entity.getBlockX(), entity.getBlockZ()), 0.0)
   }

   public fun renderMapEntity(
      entity: Entity,
      level: Level,
      scale: Double,
      pPartialTick: Float,
      guiGraphics: GuiGraphics,
      tintColor: Int,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      mapLeft: Int,
      mapTop: Int,
      mapAreaW: Int,
      mapAreaH: Int,
      isDraggingLoiter: Boolean = false,
      loiterDragNewX: Double = 0.0,
      loiterDragNewZ: Double = 0.0,
      loiterDragExpireTime: Long = 0L
   ) {
      val r: Float = (tintColor shr 16 and 255) / 255.0F
      val g: Float = (tintColor shr 8 and 255) / 255.0F
      val b: Float = (tintColor and 255) / 255.0F
      val pos: Vec3 = ClientSyncedEntityHandler.getExtrapolatedPos(level, entity)
      val screenX: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(pos.x, mapCenterX, viewBlockX, scale)
      val screenY: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(pos.z, mapCenterY, viewBlockZ, scale)
      val icon: ResourceLocation = this.getVehicleIcon(entity)
      val var33: Pair = CoordinateConverter.clampToMapArea$default(
         CoordinateConverter.INSTANCE, (double)screenX, (double)screenY, mapLeft, mapTop, mapAreaW, mapAreaH, 0, 64, null
      )
      val clampedX: Float = (var33.component1() as java.lang.Number).floatValue()
      val clampedY: Float = (var33.component2() as java.lang.Number).floatValue()
      RenderSystem.setShaderColor(r, g, b, if (screenX == clampedX && screenY == clampedY) 1.0F else 0.5F)
      val pose: PoseStack = guiGraphics.pose()
      pose.pushPose()
      pose.translate(clampedX, clampedY, 0.0F)
      if (entity is VehicleEntity || entity is MissileProjectile) {
         pose.rotateAround(Axis.ZP.rotationDegrees(entity.getYRot() + 180.0F), 0.0F, 0.0F, 0.0F)
      }

      guiGraphics.blit(icon, -12 / 2, -12 / 2, 0.0F, 0.0F, 12, 12, 12, 12)
      pose.popPose()
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      if (entity is MissileProjectile) {
         var var10000: Vec3
         run label110@{
            val player: ClientSyncedEntityHandler.ClientSyncedEntity = ClientSyncedEntityHandler.getSyncedEntry(level, (entity as MissileProjectile).getId())
            if (player != null) {
               var10000 = player.targetPos
               if (var10000 != null) {
                  return@label110
               }
            }

            var10000 = (entity as MissileProjectile).getTargetPos()
         }

         if (var10000 != null) {
            this.renderTargetPos(
               var10000, scale, screenX, screenY, guiGraphics, entity, viewBlockX, viewBlockZ, mapCenterX, mapCenterY, mapLeft, mapTop, mapAreaW, mapAreaH
            )
         }
      }

      val var65: LocalPlayer = localPlayer
      if (entity is VehicleEntity && (entity as VehicleEntity).loiterActive && var65 != null && var65.getVehicle() === entity) {
         val var66: Boolean = isDraggingLoiter || System.currentTimeMillis() < loiterDragExpireTime
         val lx: Double = if (var66) loiterDragNewX else (entity as VehicleEntity).loiterCenterX
         val lz: Double = if (var66) loiterDragNewZ else (entity as VehicleEntity).loiterCenterZ
         val navScreenX: Double = CoordinateConverter.INSTANCE.worldToScreenX(lx, mapCenterX, viewBlockX, scale)
         val navScreenY: Double = CoordinateConverter.INSTANCE.worldToScreenY(lz, mapCenterY, viewBlockZ, scale)
         val ldx: Double = navScreenX - screenX
         val ldy: Double = navScreenY - screenY
         if ((float)Math.sqrt(ldx * ldx + (navScreenY - (double)screenY) * (navScreenY - (double)screenY)) > 2.0F) {
            val clampedNX: Pair = Companion.clipDashRange(screenX, screenY, (float)navScreenX, (float)navScreenY, mapLeft, mapTop, mapAreaW, mapAreaH)
            if (clampedNX != null) {
               val clampedNY: Double = Math.atan2(ldy, ldx)
               val midX: Float = (float)((screenX + navScreenX) / 2.0F)
               val midY: Float = (float)((screenY + navScreenY) / 2.0F)
               val dashColor: Int = -1429340170
               val linePose: PoseStack = guiGraphics.pose()
               linePose.pushPose()
               linePose.translate(midX, midY, 0.0F)
               linePose.rotateAround(Axis.ZP.rotationDegrees((float)Math.toDegrees(clampedNY)), 0.0F, 0.0F, 0.0F)

               // $VF: Unable to resugar Kotlin loop from Java for loop
               var ox: Int = (clampedNX.getFirst() as java.lang.Number).intValue()
               while (true) {
                  if (ox < (clampedNX.getSecond() as java.lang.Number).intValue()) break
                  guiGraphics.fill(ox, 0, ox + 1, 1, dashColor)

                  ox += 2
               }

               linePose.popPose()
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  "${(int)Math.sqrt(
                     (lx - (entity as VehicleEntity).getX()) * (lx - (entity as VehicleEntity).getX())
                        + (lz - (entity as VehicleEntity).getZ()) * (lz - (entity as VehicleEntity).getZ())
                  )}m",
                  (int)(navScreenX + (double)10),
                  (int)(navScreenY + (double)6),
                  -3276810,
                  true
               )
            }
         }

         val var67: Float = (float)RangesKt.coerceIn(navScreenX, (double)(mapLeft + 4), (double)(mapLeft + mapAreaW - 4))
         val var68: Float = (float)RangesKt.coerceIn(navScreenY, (double)(mapTop + 13), (double)(mapTop + mapAreaH))
         RenderSystem.enableBlend()
         RenderSystem.defaultBlendFunc()
         val navPose: PoseStack = guiGraphics.pose()
         navPose.pushPose()
         navPose.translate(var67, var68, 0.0F)
         guiGraphics.blit(CRUISE_MARKER, -4, -13, 0.0F, 0.0F, 8, 13, 8, 13)
         navPose.popPose()
      }
   }

   public fun renderPlayerMarker(
      guiGraphics: GuiGraphics,
      player: Player,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      scale: Double
   ) {
      if (player.getVehicle() !is VehicleEntity) {
         val px: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(player.getX(), mapCenterX, viewBlockX, scale)
         val py: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(player.getZ(), mapCenterY, viewBlockZ, scale)
         val pose: PoseStack = guiGraphics.pose()
         pose.pushPose()
         pose.translate(px, py, 0.0F)
         pose.rotateAround(Axis.ZP.rotationDegrees(player.getYRot() + 180.0F), 0.0F, 0.0F, 0.0F)
         guiGraphics.blit(PLAYER_MARKER, -6, -6, 0.0F, 0.0F, 12, 12, 12, 12)
         pose.popPose()
      }
   }

   public fun renderSyncedTeammates(
      guiGraphics: GuiGraphics,
      syncedPlayers: List<ClientSyncedPlayer>,
      localPlayer: Player,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      scale: Double,
      mouseX: Int = -1,
      mouseY: Int = -1,
      onHover: ((List<Component>, Int, Int) -> Unit)? = null,
      outEntries: MutableList<com.atsuishio.superbwarfare.client.map.MapEntityRenderer.EntityRenderEntry>? = null,
      outSyncedHitEntries: MutableList<Triple<ClientSyncedPlayer, Float, Float>>? = null
   ) {
      val faceSize: Int = 8
      val faceHalf: Int = 8 / 2
      val hitHalf: Int = 4
      val level: Level = localPlayer.level()

      for (info in syncedPlayers) {
         if (!(info.uuid == localPlayer.getUUID()) && !info.onVehicle) {
            val px: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(info.pos.x, mapCenterX, viewBlockX, scale)
            val py: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(info.pos.z, mapCenterY, viewBlockZ, scale)
            if (outSyncedHitEntries != null) {
               outSyncedHitEntries.add(Triple(info, px, py))
            }

            val var10001: java.lang.String = info.uuid.toString()
            val foundPlayer: Player = EntityFindUtil.findPlayer(level, var10001)
            if (foundPlayer != null && outEntries != null) {
               outEntries.add(MapEntityRenderer.EntityRenderEntry(foundPlayer as Entity, px, py, info.relation))
            }

            val r: java.lang.String = info.relation
            val var26: Triple = if (r == "hostile")
               Triple(1.0F, 0.74F, 0.5F)
               else
               (if (r == "neutral") Triple(0.67F, 0.67F, 0.67F) else Triple(0.5F, 1.0F, 0.68F))
               val var39: Float = (var26.component1() as java.lang.Number).floatValue()
            val g: Float = (var26.component2() as java.lang.Number).floatValue()
            val b: Float = (var26.component3() as java.lang.Number).floatValue()
            val relationStyle: java.lang.String = info.relation
            val relationKey: java.lang.String = if (relationStyle == "hostile")
               "context.superbwarfare.tactical_map.relation.hostile"
               else
               (
                  if (relationStyle == "neutral")
                     "context.superbwarfare.tactical_map.relation.neutral"
                     else
                     "context.superbwarfare.tactical_map.relation.friendly"
               )
               val borderColor: java.lang.String = info.relation
            val var40: ChatFormatting = if (borderColor == "hostile")
               ChatFormatting.RED
               else
               (if (borderColor == "neutral") ChatFormatting.GRAY else ChatFormatting.GREEN)
               if (onHover != null && mouseX >= 0 && px - hitHalf <= mouseX && mouseX <= px + hitHalf && py - hitHalf <= mouseY && mouseY <= py + hitHalf) {
               val var43: java.util.List = ArrayList()
               val var55: MutableComponent = Component.literal(info.name).withStyle(ChatFormatting.WHITE)
               var43.add(var55)
               val var56: MutableComponent = Component.translatable(
                     "context.superbwarfare.tactical_map.tooltip.pos",
                     arrayOf(java.lang.String.valueOf((int)info.pos.x), java.lang.String.valueOf((int)info.pos.y), java.lang.String.valueOf((int)info.pos.z))
                  )
                  .withStyle(ChatFormatting.GRAY)
                  var43.add(var56)
               val var10000: Double
               if (foundPlayer != null) {
                  var10000 = RangesKt.coerceAtLeast(
                     foundPlayer.getY() - (double)level.getHeight(Types.WORLD_SURFACE, foundPlayer.getBlockX(), foundPlayer.getBlockZ()), 0.0
                  )
               } else {
                  val var52: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight((int)info.pos.x, (int)info.pos.z)
                  var10000 = if (var52 != null) RangesKt.coerceAtLeast(info.pos.y - (double)var52.shortValue(), 0.0) else -1.0
               }

               val var57: MutableComponent
               if (var10000 >= 0.0) {
                  val var36: Array<Any> = arrayOfNulls(1)
                  val var54: Array<Any> = arrayOf(var10000)
                  val var10004: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var54, var54.length))
                  var36[0] = var10004
                  var57 = Component.translatable("context.superbwarfare.tactical_map.tooltip.height", var36)
               } else {
                  var57 = Component.translatable("context.superbwarfare.tactical_map.tooltip.height_na")
               }

               var43.add(var57)
               val var58: MutableComponent = Component.translatable(relationKey).withStyle(var40)
               var43.add(var58)
               onHover(var43, mouseX, mouseY)
            }

            val var47: java.lang.String = info.relation
            val var44: Int = if (var47 == "hostile") -65536 else (if (var47 == "neutral") -1 else -16711936)
            val var51: PoseStack = guiGraphics.pose()
            var51.pushPose()
            var51.translate(px, py, 0.0F)
            guiGraphics.fill(-faceHalf - 1, -faceHalf - 1, faceHalf + 1, faceHalf + 1, var44)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            Companion.drawPlayerFace(guiGraphics, info.uuid, info.name, -faceHalf, -faceHalf, faceSize)
            var51.popPose()
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         }
      }
   }

   public fun renderPlayerOffscreenIndicator(
      guiGraphics: GuiGraphics,
      player: Player,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      scale: Double,
      mapLeft: Int,
      mapTop: Int,
      mapAreaW: Int,
      mapAreaH: Int
   ) {
      val px: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(player.getX(), mapCenterX, viewBlockX, scale)
      val py: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(player.getZ(), mapCenterY, viewBlockZ, scale)
      if (!(px >= mapLeft) || !(px <= mapLeft + mapAreaW) || !(py >= mapTop) || !(py <= mapTop + mapAreaH)) {
         val half: Int = 8 / 2
         val edgeX: Float = RangesKt.coerceIn(px, (float)(mapLeft + 8 / 2), (float)(mapLeft + mapAreaW - 8 / 2))
         val edgeY: Float = RangesKt.coerceIn(py, (float)(mapTop + 8 / 2), (float)(mapTop + mapAreaH - 8 / 2))
         val angle: Float = (float)Math.toDegrees(Math.atan2((double)(py - mapCenterY), (double)(px - mapCenterX)))
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.5F)
         val pose: PoseStack = guiGraphics.pose()
         pose.pushPose()
         pose.translate(edgeX, edgeY, 0.0F)
         pose.rotateAround(Axis.ZP.rotationDegrees(angle - 90.0F), 0.0F, 0.0F, 0.0F)
         guiGraphics.blit(PLAYER_DIRECTION, -half, -half, 0.0F, 0.0F, 8, 8, 8, 8)
         pose.popPose()
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      }
   }

   public fun renderRadarsIcon(
      level: Level,
      scale: Double,
      guiGraphics: GuiGraphics,
      mapCenterX: Float,
      mapCenterY: Float,
      viewBlockX: Double,
      viewBlockZ: Double
   ) {
      val radars: java.util.List = ClientSyncedEntityHandler.getSyncedRadars(level)
      if (!radars.isEmpty()) {
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })

         for (radar in radars) {
            if (radar.showIcon) {
               val rx: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(radar.pos.x, mapCenterX, viewBlockX, scale)
               val ry: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(radar.pos.z, mapCenterY, viewBlockZ, scale)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.9F)
               guiGraphics.blit(RADAR_ICON, (int)(rx - (float)(8 / 2)), (int)(ry - (float)(8 / 2)), 0.0F, 0.0F, 8, 8, 8, 8)
            }
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      }
   }

   public fun renderRadars(level: Level, scale: Double, guiGraphics: GuiGraphics, mapCenterX: Float, mapCenterY: Float, viewBlockX: Double, viewBlockZ: Double) {
      val radars: java.util.List = ClientSyncedEntityHandler.getSyncedRadars(level)
      if (!radars.isEmpty()) {
         RenderSystem.setShader({ 
            GameRenderer.getPositionShader()
         })

         for (radar in radars) {
            this.drawFilledSector(
               guiGraphics,
               (float)CoordinateConverter.INSTANCE.worldToScreenX(radar.pos.x, mapCenterX, viewBlockX, scale),
               (float)CoordinateConverter.INSTANCE.worldToScreenY(radar.pos.z, mapCenterY, viewBlockZ, scale),
               (float)(radar.radius * scale),
               (float)(radar.yRot - radar.sweepAngle / 2.0 - 90.0),
               RangesKt.coerceIn((float)radar.sweepAngle, 0.0F, 360.0F)
            )
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      }
   }

   public fun drawFilledSector(guiGraphics: GuiGraphics, cx: Float, cy: Float, radius: Float, startDeg: Float, sweepDeg: Float) {
      if (!(radius < 2.0F) && !(sweepDeg <= 0.0F)) {
         RenderSystem.setShaderColor(0.0F, 1.0F, 0.0F, 0.2F)
         val pose: PoseStack = guiGraphics.pose()
         pose.pushPose()
         pose.translate(cx, cy, 0.0F)
         val tess: Tesselator = Tesselator.getInstance()
         val steps: Int = RangesKt.coerceIn((int)(sweepDeg / 180.0F * (float) Math.PI * radius / 30.0F), 3, 12)
         val matrix: Matrix4f = pose.last().pose()
         var i: Int = 0
         if (0 <= steps) {
            while (true) {
               val angleRad: Double = Math.toRadians((double)(startDeg + sweepDeg * (float)i / (float)steps))
               val x: Float = (float)(Math.cos(angleRad) * radius)
               val var16: Float = (float)(Math.sin(angleRad) * radius)
               if (i == steps) {
                  break
               }

               i++
            }
         }

         pose.popPose()
      }
   }

   public fun renderTargetPos(
      targetPos: Vec3,
      scale: Double,
      screenX: Float,
      screenY: Float,
      guiGraphics: GuiGraphics,
      entity: Entity,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      mapLeft: Int,
      mapTop: Int,
      mapAreaW: Int,
      mapAreaH: Int
   ) {
      val targetScreenX: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(targetPos.x, mapCenterX, viewBlockX, scale)
      val targetScreenY: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(targetPos.z, mapCenterY, viewBlockZ, scale)
      val ldx: Float = targetScreenX - screenX
      val ldy: Float = targetScreenY - screenY
      if ((float)Math.sqrt((double)(ldx * ldx + (targetScreenY - screenY) * (targetScreenY - screenY))) > 2.0F) {
         val var10000: Pair = Companion.clipDashRange(screenX, screenY, targetScreenX, targetScreenY, mapLeft, mapTop, mapAreaW, mapAreaH)
         if (var10000 == null) {
            return
         }

         val time: Pair = var10000
         val angle: Double = Math.atan2((double)ldy, (double)ldx)
         val targetPose: Float = (screenX + targetScreenX) / 2.0F
         val midY: Float = (screenY + targetScreenY) / 2.0F
         val dashColor: Int = -1426128896
         val linePose: PoseStack = guiGraphics.pose()
         linePose.pushPose()
         linePose.translate(targetPose, midY, 0.0F)
         linePose.rotateAround(Axis.ZP.rotationDegrees((float)Math.toDegrees(angle)), 0.0F, 0.0F, 0.0F)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var x: Int = (var10000.getFirst() as java.lang.Number).intValue()
         while (true) {
            if (x < (time.getSecond() as java.lang.Number).intValue()) break
            guiGraphics.fill(x, 0, x + 1, 1, dashColor)

            x += 2
         }

         linePose.popPose()
         guiGraphics.drawString(
            Minecraft.getInstance().font,
            "${(int)Math.sqrt((targetPos.x - entity.getX()) * (targetPos.x - entity.getX()) + (targetPos.z - entity.getZ()) * (targetPos.z - entity.getZ()))}m",
            (int)(targetScreenX + (float)10),
            (int)(targetScreenY + (float)6),
            -65536,
            true
         )
      }

      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      val breathScale: Float = (float)(1.0 + 0.25 * Math.sin((double)System.currentTimeMillis() / 1000.0 * 4.0))
      val var36: PoseStack = guiGraphics.pose()
      var36.pushPose()
      var36.translate(targetScreenX, targetScreenY, 0.0F)
      var36.scale(breathScale, breathScale, 1.0F)
      guiGraphics.blit(TARGET_POS, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16)
      var36.popPose()
   }

   public fun drawSelectedBorder(guiGraphics: GuiGraphics, centerX: Float, centerY: Float) {
      guiGraphics.blit(SEL_TARGET, (int)(centerX - (float)8), (int)(centerY - (float)8), 0.0F, 0.0F, 16, 16, 16, 16)
   }

   public fun getVehicleIcon(entity: Entity): ResourceLocation {
      var var10000: ResourceLocation
      if (entity is Boat) {
         var10000 = ICON_BOAT
      } else if (entity is VehicleEntity) {
         val var2: VehicleType = (entity as VehicleEntity).vehicleType
         when (if (var2 == null) -1 else MapEntityRenderer.WhenMappings.$EnumSwitchMapping$0[var2.ordinal()]) {
            1 -> var10000 = ICON_AIRCRAFT
            2 -> var10000 = ICON_HELICOPTER
            3 -> var10000 = ICON_APC
            4 -> var10000 = ICON_CAR
            5 -> var10000 = ICON_AA
            6 -> var10000 = ICON_TANK
            7 -> var10000 = ICON_ARTILLERY
            8 -> var10000 = ICON_DRONE
            9 -> var10000 = ICON_BOAT
            10 -> var10000 = ICON_DEFENSE
            11 -> var10000 = ICON_AIRSHIP
            else -> var10000 = TEAMMATE_MARKER
         }
      } else {
         var10000 = if (entity.getType().is(ModTags.EntityTypes.MINE))
            ICON_MINE
            else
            (
               if (entity is MissileProjectile)
                  ICON_MISSILE
                  else
                  (if (entity.getType().getDescriptionId() == "entity.touhou_little_maid.maid") ICON_MAID else TEAMMATE_MARKER)
            )
         }

      return var10000
   }

   @SourceDebugExtension(["SMAP\nMapEntityRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MapEntityRenderer.kt\ncom/atsuishio/superbwarfare/client/map/MapEntityRenderer$Companion\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,696:1\n382#2,7:697\n*S KotlinDebug\n*F\n+ 1 MapEntityRenderer.kt\ncom/atsuishio/superbwarfare/client/map/MapEntityRenderer$Companion\n*L\n72#1:697,7\n*E\n"])
   public companion object {
      private final val PLAYER_MARKER: ResourceLocation
      private final val TEAMMATE_MARKER: ResourceLocation
      private final val PLAYER_DIRECTION: ResourceLocation
      private final val RADAR_ICON: ResourceLocation
      private final val TARGET_POS: ResourceLocation
      private final val CRUISE_MARKER: ResourceLocation
      private final val SEL_TARGET: ResourceLocation
      private final val ICON_AIRCRAFT: ResourceLocation
      private final val ICON_HELICOPTER: ResourceLocation
      private final val ICON_TANK: ResourceLocation
      private final val ICON_APC: ResourceLocation
      private final val ICON_AA: ResourceLocation
      private final val ICON_CAR: ResourceLocation
      private final val ICON_ARTILLERY: ResourceLocation
      private final val ICON_DRONE: ResourceLocation
      private final val ICON_BOAT: ResourceLocation
      private final val ICON_DEFENSE: ResourceLocation
      private final val ICON_AIRSHIP: ResourceLocation
      private final val ICON_MINE: ResourceLocation
      private final val ICON_MISSILE: ResourceLocation
      private final val ICON_MAID: ResourceLocation
      private final val playerFaceCache: WeakHashMap<UUID, ResourceLocation>

      public fun drawPlayerFace(guiGraphics: GuiGraphics, uuid: UUID, name: String, x: Int, y: Int, size: Int) {
         val `$this$getOrPut$iv`: java.util.Map = MapEntityRenderer.playerFaceCache
         val `value$iv`: Any = `$this$getOrPut$iv`.get(uuid)
         val var10000: Any
         if (`value$iv` == null) {
            val `answer$iv`: Any = Minecraft.getInstance().getSkinManager().getInsecureSkin(GameProfile(uuid, name)).texture()
            `$this$getOrPut$iv`.put(uuid, `answer$iv`)
            var10000 = `answer$iv`
         } else {
            var10000 = `value$iv`
         }

         PlayerFaceRenderer.draw(guiGraphics, var10000 as ResourceLocation, x, y, size)
      }

      public fun clipDashRange(sx: Float, sy: Float, ex: Float, ey: Float, mapLeft: Int, mapTop: Int, mapAreaW: Int, mapAreaH: Int): Pair<Int, Int>? {
         val cx1: Float = mapLeft
         val cx2: Float = mapLeft + mapAreaW
         val cy1: Float = mapTop
         val cy2: Float = mapTop + mapAreaH
         val edgeP: FloatArray = floatArrayOf(-(ex - sx), ex - sx, -(ey - sy), ey - sy)
         val var23: FloatArray = floatArrayOf(sx - cx1, cx2 - sx, sy - cy1, cy2 - sy)
         var var24: Float = 0.0F
         var tMax: Float = 1.0F

         repeat(3) { dx ->
            if (edgeP[dx] == 0.0F) {
               if (var23[dx] < 0.0F) {
                  return null
               }
            } else {
               val dy: Float = var23[dx] / edgeP[dx]
               if (edgeP[dx] < 0.0F) {
                  var24 = Math.max(var24, dy)
               } else {
                  tMax = Math.min(tMax, dy)
               }
            }
         }

         if (var24 > tMax) {
            return null
         } else {
            val len: Float = (float)Math.sqrt((double)((ex - sx) * (ex - sx) + (ey - sy) * (ey - sy)))
            return TuplesKt.to(
               Math.max(-((int)(len / 2.0F)), (int)((float)(-((int)(len / 2.0F))) + var24 * len)),
               Math.min((int)(len / 2.0F), (int)((float)(-((int)(len / 2.0F))) + tMax * len))
            )
         }
      }
   }

   public data class EntityRenderEntry(entity: Entity, screenX: Float, screenY: Float, relation: String) {
      public final val entity: Entity
      public final val screenX: Float
      public final val screenY: Float
      public final val relation: String

      init {
         this.entity = entity
         this.screenX = screenX
         this.screenY = screenY
         this.relation = relation
      }

      public operator fun component1(): Entity {
         return this.entity
      }

      public operator fun component2(): Float {
         return this.screenX
      }

      public operator fun component3(): Float {
         return this.screenY
      }

      public operator fun component4(): String {
         return this.relation
      }

      public fun copy(entity: Entity = this.entity, screenX: Float = this.screenX, screenY: Float = this.screenY, relation: String = this.relation): com.atsuishio.superbwarfare.client.map.MapEntityRenderer.EntityRenderEntry {
         return MapEntityRenderer.EntityRenderEntry(entity, screenX, screenY, relation)
      }

      public override fun toString(): String {
         return "EntityRenderEntry(entity=${this.entity}, screenX=${this.screenX}, screenY=${this.screenY}, relation=${this.relation})"
      }

      public override fun hashCode(): Int {
         return ((this.entity.hashCode() * 31 + java.lang.Float.hashCode(this.screenX)) * 31 + java.lang.Float.hashCode(this.screenY)) * 31
            + this.relation.hashCode()
         }

      public override operator fun equals(other: Any?): Boolean {
         label40@
         if (this === other) {
            return true
         } else {
            return other is MapEntityRenderer.EntityRenderEntry
               && this.entity == (other as MapEntityRenderer.EntityRenderEntry).entity
               && java.lang.Float.compare(this.screenX, (other as MapEntityRenderer.EntityRenderEntry).screenX) == 0
               && java.lang.Float.compare(this.screenY, (other as MapEntityRenderer.EntityRenderEntry).screenY) == 0
               && this.relation == (other as MapEntityRenderer.EntityRenderEntry).relation
            }
      }
   }
}
