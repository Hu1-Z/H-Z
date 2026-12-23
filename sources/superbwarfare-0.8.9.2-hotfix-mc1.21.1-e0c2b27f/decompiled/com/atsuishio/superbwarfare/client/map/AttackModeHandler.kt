package com.atsuishio.superbwarfare.client.map

import com.atsuishio.superbwarfare.client.screens.TacticalMapScreen
import com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.systems.RenderSystem
import java.util.ArrayList
import java.util.Arrays
import java.util.NoSuchElementException
import java.util.Optional
import kotlin.enums.EnumEntries
import kotlin.jvm.functions.Function1
import kotlin.jvm.functions.Function4
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import kotlin.random.Random
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nAttackModeHandler.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AttackModeHandler.kt\ncom/atsuishio/superbwarfare/client/map/AttackModeHandler\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,469:1\n1#2:470\n*E\n"])
public class AttackModeHandler {
   public final var mode: com.atsuishio.superbwarfare.client.map.AttackModeHandler.Mode = AttackModeHandler.Mode.NONE
      internal set

   public final var weaponName: String?
      internal set

   public final val targetQueue: MutableList<BlockPos> = ArrayList() as java.util.List

   public final var fireInterval: Int
      internal set

   public final var directAmmo: Int
      internal set

   public final var bombardmentAmmo: Int
      internal set

   public final var maxGuidedRange: Double = 2048.0
      internal set

   public final var sourcePositions: List<Vec3> = CollectionsKt.emptyList()
      internal set

   public final var hoveredBombardBox: SelBox?
      internal set

   public final var queueMenuVisible: Boolean
      internal set

   public final var queueMenuX: Int
      internal set

   public final var queueMenuY: Int
      internal set

   private final var seqFireActive: Boolean
   private final var seqFireTimer: Int
   private final var seqFireIndex: Int

   public final var onFireMissile: ((Int, Int, Int, String) -> Unit)?
      internal set

   public final var onGetAmmo: ((String) -> Int)?
      internal set

   public fun enterDirectMode(name: String, ammo: Int) {
      this.mode = AttackModeHandler.Mode.DIRECT
      this.weaponName = name
      this.directAmmo = ammo
   }

   public fun enterQueueMode(name: String, firstVehicle: VehicleEntity?) {
      var var4: Int
      run label19@{
         this.mode = AttackModeHandler.Mode.QUEUE
         this.weaponName = name
         this.targetQueue.clear()
         if (firstVehicle != null) {
            val var10001: java.util.Map = firstVehicle.gunDataMap
            if (var10001 != null) {
               val var3: GunData = var10001.get(name) as GunData
               if (var3 != null) {
                  var4 = RangesKt.coerceAtLeast(var3.get(GunProp.SHOOT_DELAY_TIME).intValue(), 4)
                  return@label19
               }
            }
         }

         var4 = 10
      }

      this.fireInterval = var4
   }

   public fun enterBombardmentMode(name: String, ammo: Int) {
      this.mode = AttackModeHandler.Mode.BOMBARDMENT
      this.weaponName = name
      this.bombardmentAmmo = ammo
   }

   public fun exitMode() {
      this.seqFireActive = false
      this.mode = AttackModeHandler.Mode.NONE
      this.weaponName = null
      this.targetQueue.clear()
      this.seqFireTimer = 0
      this.seqFireIndex = 0
      this.queueMenuVisible = false
      this.bombardmentAmmo = 0
      this.hoveredBombardBox = null
   }

   public fun tick() {
      if (this.mode === AttackModeHandler.Mode.DIRECT && this.weaponName != null) {
         val var10001: Function1 = this.onGetAmmo
         val var5: Int
         if (this.onGetAmmo != null) {
            val var10002: java.lang.String = this.weaponName
            var5 = (var10001(var10002) as java.lang.Number).intValue()
         } else {
            var5 = 0
         }

         this.directAmmo = var5
      }

      if (this.mode === AttackModeHandler.Mode.BOMBARDMENT && this.weaponName != null) {
         val var6: Function1 = this.onGetAmmo
         val var7: Int
         if (this.onGetAmmo != null) {
            val var9: java.lang.String = this.weaponName
            var7 = (var6(var9) as java.lang.Number).intValue()
         } else {
            var7 = 0
         }

         this.bombardmentAmmo = var7
      }

      if (this.seqFireActive) {
         if (this.seqFireIndex >= this.targetQueue.size()) {
            this.seqFireActive = false
            return
         }

         if (this.seqFireTimer > 0) {
            this.seqFireTimer += -1
            return
         }

         val var10000: Int
         if (this.onGetAmmo != null) {
            if (this.weaponName == null) {
               return
            }

            var10000 = (this.onGetAmmo(this.weaponName) as java.lang.Number).intValue()
         } else {
            var10000 = 0
         }

         if (var10000 <= 0) {
            return
         }

         val pos: BlockPos = this.targetQueue.get(this.seqFireIndex)
         val var4: Function4 = this.onFireMissile
         if (this.onFireMissile != null) {
            val var8: Int = pos.getX()
            val var10: Int = pos.getY()
            val var10003: Int = pos.getZ()
            val var10004: java.lang.String = this.weaponName
            var4(var8, var10, var10003, var10004)
         }

         val var2: Int = this.seqFireIndex++
         this.seqFireTimer = this.fireInterval
      }
   }

   public fun renderAttackCursor(
      guiGraphics: GuiGraphics,
      mouseX: Int,
      mouseY: Int,
      font: Font,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      zoom: Double
   ) {
      if (this.mode === AttackModeHandler.Mode.BOMBARDMENT) {
         guiGraphics.drawString(font, "×${this.bombardmentAmmo}", mouseX + 10, mouseY - 12, if (this.bombardmentAmmo > 0) -22016 else -5622989, true)
      } else {
         val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(zoom)
         val minDist: Double = this.minSourceDistance(
            CoordinateConverter.INSTANCE.screenToWorldX((double)mouseX, mapCenterX, viewBlockX, scale),
            CoordinateConverter.INSTANCE.screenToWorldY((double)mouseY, mapCenterY, viewBlockZ, scale)
         )
         val outOfRange: Boolean = minDist > this.maxGuidedRange
         RenderSystem.enableBlend()
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })
         if (this.directAmmo > 0 && !outOfRange) {
            RenderSystem.setShaderColor(1.0F, 0.4F, 0.1F, 0.9F)
         } else {
            RenderSystem.setShaderColor(0.5F, 0.15F, 0.1F, 0.7F)
         }

         guiGraphics.blit(ATTACK_CURSOR, mouseX - 8, mouseY - 8, 0.0F, 0.0F, 16, 16, 16, 16)
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         guiGraphics.drawString(font, "×${this.directAmmo}", mouseX + 10, mouseY - 12, if (this.directAmmo > 0) -22016 else -5622989, true)
         val boxX: Int = mouseX + 12
         val boxY: Int = mouseY - 12
         val distStr: java.lang.String = this.formatDist(minDist)
         val rangeStr: java.lang.String = this.formatDist(this.maxGuidedRange)
         val var10000: java.lang.String = if (outOfRange)
            Component.translatable("context.superbwarfare.tactical_map.attack_dist_out", arrayOf(distStr)).getString()
            else
            Component.translatable("context.superbwarfare.tactical_map.attack_dist", arrayOf(distStr)).getString()
            val var36: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.attack_range", arrayOf(rangeStr)).getString()
         val var37: Int = if (outOfRange) -48060 else -3355444
         val boxW: Int = Math.max(font.width(var10000), font.width(var36)) + 6
         val boxH: Int = font.lineHeight * 2 + 4
         guiGraphics.fill(boxX, boxY - (font.lineHeight * 2 + 4), boxX + boxW, boxY, -870704614)
         guiGraphics.drawString(font, var10000, boxX + 3, boxY - boxH + 2, var37, false)
         guiGraphics.drawString(font, var36, boxX + 3, boxY - font.lineHeight, -5592406, false)
      }
   }

   private fun minSourceDistance(worldX: Double, worldZ: Double): Double {
      if (this.sourcePositions.isEmpty()) {
         return 0.0
      } else {
         val var7: java.util.Iterator = this.sourcePositions.iterator()
         if (!var7.hasNext()) {
            throw NoSuchElementException()
         } else {
            val pos: Vec3 = var7.next() as Vec3
            var var14: Double = (worldX - pos.x) * (worldX - pos.x) + (worldZ - pos.z) * (worldZ - pos.z)

            while (var7.hasNext()) {
               val posx: Vec3 = var7.next() as Vec3
               var14 = Math.min(var14, (worldX - posx.x) * (worldX - posx.x) + (worldZ - posx.z) * (worldZ - posx.z))
            }

            return Math.sqrt(var14)
         }
      }
   }

   private fun isOutOfRange(worldX: Double, worldZ: Double): Boolean {
      return this.minSourceDistance(worldX, worldZ) > this.maxGuidedRange
   }

   private fun formatDist(meters: Double): String {
      val var10000: java.lang.String
      if (meters >= 1000.0) {
         val var6: Array<Any> = arrayOf(meters / 1000.0)
         var10000 = java.lang.String.format("%.1fkm", Arrays.copyOf(var6, var6.length))
      } else {
         val var8: Array<Any> = arrayOf(meters)
         var10000 = java.lang.String.format("%.1fm", Arrays.copyOf(var8, var8.length))
      }

      return var10000
   }

   public fun renderBombardmentBoxHighlight(
      guiGraphics: GuiGraphics,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      zoom: Double
   ) {
      if (this.mode === AttackModeHandler.Mode.BOMBARDMENT) {
         if (this.hoveredBombardBox != null) {
            val box: TacticalMapScreen.Companion.SelBox = this.hoveredBombardBox
            val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(zoom)
            val minSX: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(box.worldMinX, mapCenterX, viewBlockX, scale)
            val maxSX: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(box.worldMaxX, mapCenterX, viewBlockX, scale)
            val minSY: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(box.worldMinZ, mapCenterY, viewBlockZ, scale)
            val maxSY: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(box.worldMaxZ, mapCenterY, viewBlockZ, scale)
            val l: Int = (int)minSX
            val r: Int = (int)maxSX + 1
            val t: Int = (int)minSY
            val b: Int = (int)maxSY + 1
            guiGraphics.fill(l, t, r, (int)maxSY + 1, 687826432)
            val borderColor: Int = if (this.bombardmentAmmo > 0) -285252096 else -293063885
            guiGraphics.fill(l, t, r, t + 2, if (this.bombardmentAmmo > 0) -285252096 else -293063885)
            guiGraphics.fill(l, b - 2, r, b, borderColor)
            guiGraphics.fill(l, t, l + 2, b, borderColor)
            guiGraphics.fill(r - 2, t, r, b, borderColor)
         }
      }
   }

   public fun renderQueueTargets(
      guiGraphics: GuiGraphics,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      zoom: Double,
      font: Font
   ) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(zoom)
      RenderSystem.enableBlend()
      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      val var13: java.util.Iterator = this.targetQueue.iterator()
      var var14: Int = 0

      while (var13.hasNext()) {
         val i: Int = var14++
         val pos: BlockPos = var13.next() as BlockPos
         val sx: Double = CoordinateConverter.INSTANCE.worldToScreenX((double)pos.getX() + 0.5, mapCenterX, viewBlockX, scale)
         val sy: Double = CoordinateConverter.INSTANCE.worldToScreenY((double)pos.getZ() + 0.5, mapCenterY, viewBlockZ, scale)
         val ix: Float = (float)sx - 8.0F
         val iy: Float = (float)sy - 8.0F
         RenderSystem.setShaderColor(1.0F, 0.67F, 0.1F, 0.9F)
         guiGraphics.blit(TARGET_FRAME, MathKt.roundToInt(ix), MathKt.roundToInt(iy), 0.0F, 0.0F, 16, 16, 16, 16)
         val num: java.lang.String = java.lang.String.valueOf(i + 1)
         guiGraphics.drawString(
            font,
            num,
            MathKt.roundToInt(sx - (double)((float)font.width(num) / 2.0F)),
            MathKt.roundToInt(sy - (double)((float)font.lineHeight / 2.0F)),
            -1,
            false
         )
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
   }

   public fun renderQueueMenu(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, font: Font, screenWidth: Int, screenHeight: Int) {
      val items: java.util.List = CollectionsKt.listOf(
         arrayOf(
            Component.translatable("context.superbwarfare.tactical_map.sequential_fire").getString(),
            Component.translatable("context.superbwarfare.tactical_map.cancel_queue").getString()
         )
      )
      if (this.targetQueue.isEmpty()) {
         val var26: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.cancel_queue").getString()
         val var27: Int = font.width(var26) + 8
         var var29: Int = this.queueMenuX + 8
         var var31: Int = this.queueMenuY
         if (var29 + var27 > screenWidth) {
            var29 = this.queueMenuX - var27 - 8
         }

         if (this.queueMenuY + 14 > screenHeight) {
            var31 = screenHeight - 14 - 4
         }

         val var34: Boolean = var29 <= mouseX && mouseX <= var29 + var27 && var31 <= mouseY && mouseY <= var31 + 14
         guiGraphics.fill(var29, var31, var29 + var27, var31 + 14, -299226582)
         if (var34) {
            guiGraphics.fill(var29 + 1, var31, var29 + var27 - 1, var31 + 14, 1715749956)
         }

         guiGraphics.drawString(font, var26, var29 + 4, var31 + 3, if (var34) -43691 else -3381658, false)
      } else {
         val var25: Int = 4
         val itemHeight: Int = 12
         val mx: java.util.Iterator = items.iterator()
         if (!mx.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var32: Int = font.width(mx.next() as java.lang.String)

            while (mx.hasNext()) {
               val var36: Int = font.width(mx.next() as java.lang.String)
               if (var32 < var36) {
                  var32 = var36
               }
            }

            val menuW: Int = var32 + 4 * 2
            val menuH: Int = items.size() * 12 + 4 * 2 + 2
            var var30: Int = this.queueMenuX + 8
            var32 = this.queueMenuY
            if (var30 + menuW > screenWidth) {
               var30 = this.queueMenuX - menuW - 8
            }

            if (this.queueMenuY + menuH > screenHeight) {
               var32 = screenHeight - menuH - 4
            }

            val var10000: Int
            if (this.onGetAmmo != null) {
               var var10001: java.lang.String = this.weaponName
               if (this.weaponName == null) {
                  var10001 = ""
               }

               var10000 = (this.onGetAmmo(var10001) as java.lang.Number).intValue()
            } else {
               var10000 = 0
            }

            val var38: Boolean = var10000 <= 0 || this.seqFireActive
            guiGraphics.fill(var30, var32, var30 + menuW, var32 + menuH, -299226582)
            val var16: java.util.Iterator = items.iterator()
            var var17: Int = 0

            while (var16.hasNext()) {
               val i: Int = var17++
               val label: java.lang.String = var16.next() as java.lang.String
               val iy: Int = var32 + var25 + i * itemHeight
               val hovered: Boolean = var30 <= mouseX
                  && mouseX <= var30 + menuW
                  && var32 + var25 + i * itemHeight <= mouseY
                  && mouseY <= var32 + var25 + i * itemHeight + itemHeight
                  val isSeqFire: Boolean = i == 0
               val itemColor: Int = if (i == 0 && var38) -10066330 else (if (hovered) -1 else -3355444)
               if (hovered && (!isSeqFire || !var38)) {
                  guiGraphics.fill(var30 + 1, iy, var30 + menuW - 1, iy + itemHeight, 1715750143)
               }

               guiGraphics.drawString(font, label, var30 + var25, iy + 2, itemColor, false)
               if (hovered && isSeqFire && var38) {
                  guiGraphics.renderTooltip(
                     font,
                     CollectionsKt.listOf(
                        if (this.seqFireActive)
                           Component.translatable("context.superbwarfare.tactical_map.firing")
                           else
                           Component.translatable("context.superbwarfare.tactical_map.missile_no_ammo")
                     ),
                     Optional.empty(),
                     mouseX,
                     mouseY
                  )
               }
            }
         }
      }
   }

   public fun handleClick(
      mouseX: Double,
      mouseY: Double,
      button: Int,
      isMouseInPanel: Boolean,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      zoom: Double,
      level: Level
   ): Boolean {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(zoom)
      if (this.mode === AttackModeHandler.Mode.DIRECT) {
         if (button == 0 && isMouseInPanel) {
            val var33: Int
            if (this.onGetAmmo != null) {
               var var37: java.lang.String = this.weaponName
               if (this.weaponName == null) {
                  var37 = ""
               }

               var33 = (this.onGetAmmo(var37) as java.lang.Number).intValue()
            } else {
               var33 = 0
            }

            if (var33 <= 0) {
               return true
            } else {
               val var27: Int = (int)CoordinateConverter.INSTANCE.screenToWorldX(mouseX, mapCenterX, viewBlockX, scale)
               val var29: Int = (int)CoordinateConverter.INSTANCE.screenToWorldY(mouseY, mapCenterY, viewBlockZ, scale)
               if (this.isOutOfRange((double)var27, (double)var29)) {
                  return true
               } else {
                  val var30: Int = this.lookupHeight(var27, var29, level)
                  val var34: Function4 = this.onFireMissile
                  if (this.onFireMissile != null) {
                     val var38: Int = var27
                     val var40: Int = var30
                     val var41: Int = var29
                     val var42: java.lang.String = this.weaponName
                     var34(var38, var40, var41, var42)
                  }

                  return true
               }
            }
         } else if (button == 1) {
            this.exitMode()
            return true
         } else {
            return true
         }
      } else if (this.mode === AttackModeHandler.Mode.QUEUE) {
         if (button == 0 && isMouseInPanel) {
            val var32: Int = this.targetQueue.size()
            val var36: Int
            if (this.onGetAmmo != null) {
               var var39: java.lang.String = this.weaponName
               if (this.weaponName == null) {
                  var39 = ""
               }

               var36 = (this.onGetAmmo(var39) as java.lang.Number).intValue()
            } else {
               var36 = 0
            }

            if (var32 >= var36) {
               return true
            } else {
               val var26: Int = (int)CoordinateConverter.INSTANCE.screenToWorldX(mouseX, mapCenterX, viewBlockX, scale)
               val var28: Int = (int)CoordinateConverter.INSTANCE.screenToWorldY(mouseY, mapCenterY, viewBlockZ, scale)
               if (this.isOutOfRange((double)var26, (double)var28)) {
                  return true
               } else {
                  this.targetQueue.add(BlockPos(var26, this.lookupHeight(var26, var28, level), var28))
                  return true
               }
            }
         } else if (button == 1) {
            this.queueMenuX = (int)mouseX
            this.queueMenuY = (int)mouseY
            this.queueMenuVisible = true
            return true
         } else {
            return true
         }
      } else if (this.mode === AttackModeHandler.Mode.BOMBARDMENT) {
         if (button == 0 && isMouseInPanel) {
            val var10000: Int
            if (this.onGetAmmo != null) {
               var var10001: java.lang.String = this.weaponName
               if (this.weaponName == null) {
                  var10001 = ""
               }

               var10000 = (this.onGetAmmo(var10001) as java.lang.Number).intValue()
            } else {
               var10000 = 0
            }

            if (var10000 <= 0) {
               return true
            } else if (this.hoveredBombardBox == null) {
               return true
            } else {
               val box: TacticalMapScreen.Companion.SelBox = this.hoveredBombardBox
               val randX: Double = this.hoveredBombardBox.worldMinX + Random.Default.nextDouble() * (box.worldMaxX - box.worldMinX)
               val randZ: Double = box.worldMinZ + Random.Default.nextDouble() * (box.worldMaxZ - box.worldMinZ)
               if (this.isOutOfRange(randX, randZ)) {
                  return true
               } else {
                  val wX: Int = (int)randX
                  val wZ: Int = (int)randZ
                  val wY: Int = this.lookupHeight(wX, (int)randZ, level)
                  val var31: Function4 = this.onFireMissile
                  if (this.onFireMissile != null) {
                     val var35: Int = wX
                     val var10002: Int = wY
                     val var10003: Int = wZ
                     val var10004: java.lang.String = this.weaponName
                     var31(var35, var10002, var10003, var10004)
                  }

                  return true
               }
            }
         } else if (button == 1) {
            this.exitMode()
            return true
         } else {
            return true
         }
      } else {
         return false
      }
   }

   public fun handleQueueMenuClick(mouseX: Double, mouseY: Double, font: Font, screenWidth: Int, screenHeight: Int): Boolean {
      if (!this.queueMenuVisible) {
         return false
      } else if (this.targetQueue.isEmpty()) {
         val var23: Int = font.width(Component.translatable("context.superbwarfare.tactical_map.cancel_queue").getString()) + 8
         var var25: Int = this.queueMenuX + 8
         var var26: Int = this.queueMenuY
         if (var25 + var23 > screenWidth) {
            var25 = this.queueMenuX - var23 - 8
         }

         if (this.queueMenuY + 14 > screenHeight) {
            var26 = screenHeight - 14 - 4
         }

         if (mouseX <= var25 + var23 && var25 <= mouseX && mouseY <= var26 + 14 && var26 <= mouseY) {
            this.exitMode()
            return true
         } else {
            this.queueMenuVisible = false
            return true
         }
      } else {
         val items: java.util.List = CollectionsKt.listOf(
            arrayOf(
               Component.translatable("context.superbwarfare.tactical_map.sequential_fire").getString(),
               Component.translatable("context.superbwarfare.tactical_map.cancel_queue").getString()
            )
         )
         val var22: Int = 4
         val itemHeight: Int = 12
         val mx: java.util.Iterator = items.iterator()
         if (!mx.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var30: Int = font.width(mx.next() as java.lang.String)

            while (mx.hasNext()) {
               val var33: Int = font.width(mx.next() as java.lang.String)
               if (var30 < var33) {
                  var30 = var33
               }
            }

            val menuW: Int = var30 + 4 * 2
            val menuH: Int = items.size() * 12 + 4 * 2 + 2
            var var27: Int = this.queueMenuX + 8
            var30 = this.queueMenuY
            if (var27 + menuW > screenWidth) {
               var27 = this.queueMenuX - menuW - 8
            }

            if (this.queueMenuY + menuH > screenHeight) {
               var30 = screenHeight - menuH - 4
            }

            val var34: java.util.Iterator = items.iterator()
            var var35: Int = 0

            while (var34.hasNext()) {
               val i: Int = var35++
               var34.next()
               if (mouseX <= var27 + menuW
                  && var27 <= mouseX
                  && mouseY <= var30 + var22 + i * itemHeight + itemHeight
                  && var30 + var22 + i * itemHeight <= mouseY) {
                  when (i) {
                     0 -> {
                        if (!this.seqFireActive) {
                           val var10000: Int
                           if (this.onGetAmmo != null) {
                              var var10001: java.lang.String = this.weaponName
                              if (this.weaponName == null) {
                                 var10001 = ""
                              }

                              var10000 = (this.onGetAmmo(var10001) as java.lang.Number).intValue()
                           } else {
                              var10000 = 0
                           }

                           if (var10000 > 0) {
                              this.queueMenuVisible = false
                              this.startSequentialFire()
                           }
                        }
                     }
                     1 -> {
                        this.queueMenuVisible = false
                        this.exitMode()
                     }
                     else -> {}
                  }

                  return true
               }
            }

            this.queueMenuVisible = false
            return true
         }
      }
   }

   private fun startSequentialFire() {
      if (!this.targetQueue.isEmpty()) {
         this.seqFireActive = true
         this.seqFireIndex = 0
         this.seqFireTimer = 0
      }
   }

   private fun lookupHeight(wX: Int, wZ: Int, level: Level): Int {
      val chunk: LevelChunk = level.getChunk(wX shr 4, wZ shr 4)
      val var5: Int
      if (chunk != null && !chunk.isEmpty()) {
         var5 = level.getHeight(Types.WORLD_SURFACE, wX, wZ)
      } else {
         val var10000: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight(wX, wZ)
         if (var10000 != null) {
            var5 = var10000
         } else {
            val var6: LocalPlayer = Minecraft.getInstance().player
            var5 = if (var6 != null) var6.getBlockY() else 64
         }
      }

      return var5
   }

   public companion object {
      public final val ATTACK_CURSOR: ResourceLocation
      public final val TARGET_FRAME: ResourceLocation
   }

   public enum class Mode {
      NONE,
      DIRECT,
      QUEUE,
      BOMBARDMENT;

      @JvmStatic
      fun getEntries(): EnumEntries<AttackModeHandler.Mode> {
         $ENTRIES
      }
   }
}
