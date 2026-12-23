package com.atsuishio.superbwarfare.client.map.context

import com.atsuishio.superbwarfare.client.screens.TacticalMapScreen
import com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import java.util.ArrayList
import java.util.NoSuchElementException
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nMapContextMenu.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MapContextMenu.kt\ncom/atsuishio/superbwarfare/client/map/context/MapContextMenu\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,985:1\n1#2:986\n1563#3:987\n1634#3,3:988\n1563#3:991\n1634#3,3:992\n*S KotlinDebug\n*F\n+ 1 MapContextMenu.kt\ncom/atsuishio/superbwarfare/client/map/context/MapContextMenu\n*L\n509#1:987\n509#1:988,3\n645#1:991\n645#1:992,3\n*E\n"])
public class MapContextMenu {
   public final var ctxMenuVisible: Boolean
      private set

   public final var ctxMenuX: Int
      private set

   public final var ctxMenuY: Int
      private set

   public final var ctxWorldX: Int
      private set

   public final var ctxWorldY: Int
      private set

   public final var ctxWorldZ: Int
      private set

   public final var ctxTargetMarker: MapMarker?
      private set

   public final var ctxTargetSelBox: SelBox?
      private set

   public final var editPanelVisible: Boolean
      private set

   public final var editMarker: MapMarker?
      private set

   public final var editColorIndex: Int
      private set

   private final var editNameBox: EditBox?
   private final var editPanelX: Int
   private final var editPanelY: Int

   public final var onMarkerCreated: ((MapMarker) -> Unit)?
      internal set

   public final var onMarkerEdited: ((MapMarker) -> Unit)?
      internal set

   public final var onMarkerDelete: ((MapMarker) -> Unit)?
      internal set

   public final var onConnectRequested: ((MapMarker) -> Unit)?
      internal set

   public final var onMissileStrike: ((String) -> Unit)?
      internal set

   public final var onDirectAttack: ((String) -> Unit)?
      internal set

   public final var onQueueAttack: ((String) -> Unit)?
      internal set

   public final var onRangeBombardment: ((String) -> Unit)?
      internal set

   public final var onRemoveSelBox: (() -> Unit)?
      internal set

   public final var onClearSelBoxArea: (() -> Unit)?
      internal set

   public final var canClearSelBoxArea: Boolean
      internal set

   public final var onCruiseHere: ((Int, Int) -> Unit)?
      internal set

   public final var canCruiseHere: Boolean
      internal set

   public final var loiterPointMenuVisible: Boolean
      private set

   public final var loiterPointMenuX: Int
      private set

   public final var loiterPointMenuY: Int
      private set

   public final var onLoiterPointEdit: (() -> Unit)?
      internal set

   public final var onLoiterPointDelete: (() -> Unit)?
      internal set

   public final var missileSubMenuVisible: Boolean
      private set

   public final var missileSubMenuX: Int
      private set

   public final var missileSubMenuY: Int
      private set

   public final var missileWeapons: List<com.atsuishio.superbwarfare.client.map.context.MapContextMenu.MissileWeaponEntry> = CollectionsKt.emptyList()
      internal set

   public final var actionSubMenuVisible: Boolean
      private set

   public final var actionSubMenuX: Int
      private set

   public final var actionSubMenuY: Int
      private set

   public final var actionSelectedWeapon: com.atsuishio.superbwarfare.client.map.context.MapContextMenu.MissileWeaponEntry?
      private set

   private final var mainMenuMx: Int
   private final var mainMenuMy: Int
   private final var mainMenuW: Int
   private final var mainMenuH: Int

   public fun openLoiterPointMenu(screenX: Int, screenY: Int) {
      this.loiterPointMenuX = screenX
      this.loiterPointMenuY = screenY
      this.loiterPointMenuVisible = true
   }

   public fun closeLoiterPointMenu() {
      this.loiterPointMenuVisible = false
   }

   public fun openMapMenu(screenX: Int, screenY: Int, worldX: Int, worldY: Int, worldZ: Int) {
      this.ctxTargetMarker = null
      this.ctxTargetSelBox = null
      this.ctxWorldX = worldX
      this.ctxWorldY = worldY
      this.ctxWorldZ = worldZ
      this.ctxMenuX = screenX
      this.ctxMenuY = screenY
      this.ctxMenuVisible = true
      this.editPanelVisible = false
   }

   public fun openMarkerMenu(screenX: Int, screenY: Int, marker: MapMarker) {
      this.ctxTargetMarker = marker
      this.ctxTargetSelBox = null
      this.ctxWorldX = marker.x
      this.ctxWorldY = marker.y
      this.ctxWorldZ = marker.z
      this.ctxMenuX = screenX
      this.ctxMenuY = screenY
      this.ctxMenuVisible = true
      this.editPanelVisible = false
   }

   public fun openSelBoxMenu(screenX: Int, screenY: Int, worldX: Int, worldY: Int, worldZ: Int, selBox: SelBox) {
      this.ctxTargetMarker = null
      this.ctxTargetSelBox = selBox
      this.ctxWorldX = worldX
      this.ctxWorldY = worldY
      this.ctxWorldZ = worldZ
      this.ctxMenuX = screenX
      this.ctxMenuY = screenY
      this.ctxMenuVisible = true
      this.editPanelVisible = false
   }

   public fun closeMenu() {
      this.ctxMenuVisible = false
      this.missileSubMenuVisible = false
      this.actionSubMenuVisible = false
      this.ctxTargetMarker = null
      this.ctxTargetSelBox = null
   }

   public fun openMissileSubMenu(screenX: Int, screenY: Int, weapons: List<com.atsuishio.superbwarfare.client.map.context.MapContextMenu.MissileWeaponEntry>) {
      this.missileWeapons = weapons
      this.missileSubMenuX = screenX
      this.missileSubMenuY = screenY
      this.missileSubMenuVisible = true
   }

   public fun openEditPanel(marker: MapMarker?) {
      this.editMarker = marker
      this.editColorIndex = if (marker != null) marker.colorIndex else 15
      this.editPanelVisible = true
      this.ctxMenuVisible = false
      this.closeEditBox()
      this.editNameBox = null
   }

   public fun closeEditPanel() {
      this.editPanelVisible = false
      this.editMarker = null
      this.closeEditBox()
   }

   private fun closeEditBox() {
      if (this.editNameBox != null) {
         this.editNameBox.setFocused(false)
      }

      this.editNameBox = null
   }

   public final val isEditing: Boolean
      public final get() {
         return this.editPanelVisible && this.editNameBox != null
      }


   private fun buildItems(): List<com.atsuishio.superbwarfare.client.map.context.MapContextMenu.ContextMenuItem> {
      val target: MapMarker = this.ctxTargetMarker
      val var10000: java.util.List
      if (this.ctxTargetMarker != null) {
         val selBox: java.util.List = CollectionsKt.createListBuilder()
         var var10003: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.teleport", arrayOf(target.x, target.y + 1, target.z))
            .getString()
            selBox.add(MapContextMenu.ContextMenuItem(var10003, { 
            val mc: Minecraft = Minecraft.getInstance()
            if (mc.player != null && mc.player.connection != null) {
               mc.player.connection.sendCommand("tp ${`$target`.x} ${`$target`.y + 1} ${`$target`.z}")
            }

            Unit.INSTANCE
         }))
         var10003 = Component.translatable("context.superbwarfare.tactical_map.edit_marker").getString()
         selBox.add(MapContextMenu.ContextMenuItem(var10003, { 
            `this$0`.openEditPanel(`$target`)
            Unit.INSTANCE
         }))
         var10003 = Component.translatable("context.superbwarfare.tactical_map.connect").getString()
         selBox.add(MapContextMenu.ContextMenuItem(var10003, { 
            if (`this$0`.onConnectRequested != null) {
               `this$0`.onConnectRequested(`$target`)
            }

            Unit.INSTANCE
         }))
         if (this.canCruiseHere) {
            var10003 = Component.translatable("context.superbwarfare.tactical_map.cruise_here").getString()
            selBox.add(MapContextMenu.ContextMenuItem(var10003, { 
               if (`this$0`.onCruiseHere != null) {
                  `this$0`.onCruiseHere(`$target`.x, `$target`.z)
               }

               `this$0`.closeMenu()
               Unit.INSTANCE
            }))
         }

         var10003 = Component.translatable("context.superbwarfare.tactical_map.delete_marker").getString()
         selBox.add(MapContextMenu.ContextMenuItem(var10003, { 
            if (`this$0`.onMarkerDelete != null) {
               `this$0`.onMarkerDelete(`$target`)
            }

            Unit.INSTANCE
         }))
         var10000 = CollectionsKt.build(selBox)
      } else {
         val var7: TacticalMapScreen.Companion.SelBox = this.ctxTargetSelBox
         val var8: java.util.List = CollectionsKt.createListBuilder()
         var var15: java.lang.String = Component.translatable(
               "context.superbwarfare.tactical_map.teleport", arrayOf(this.ctxWorldX, this.ctxWorldY + 1, this.ctxWorldZ)
            )
            .getString()
            var8.add(MapContextMenu.ContextMenuItem(var15, { 
            val mc: Minecraft = Minecraft.getInstance()
            if (mc.player != null && mc.player.connection != null) {
               mc.player.connection.sendCommand("tp ${`this$0`.ctxWorldX} ${`this$0`.ctxWorldY + 1} ${`this$0`.ctxWorldZ}")
            }

            Unit.INSTANCE
         }))
         var15 = Component.translatable("context.superbwarfare.tactical_map.create_marker").getString()
         var8.add(MapContextMenu.ContextMenuItem(var15, { 
            `this$0`.openEditPanel(null)
            Unit.INSTANCE
         }))
         if (this.canCruiseHere) {
            var15 = Component.translatable("context.superbwarfare.tactical_map.cruise_here").getString()
            var8.add(MapContextMenu.ContextMenuItem(var15, { 
               if (`this$0`.onCruiseHere != null) {
                  `this$0`.onCruiseHere(`this$0`.ctxWorldX, `this$0`.ctxWorldZ)
               }

               `this$0`.closeMenu()
               Unit.INSTANCE
            }))
         }

         if (!this.missileWeapons.isEmpty()) {
            var15 = Component.translatable("context.superbwarfare.tactical_map.missile_strike").getString()
            var8.add(MapContextMenu.ContextMenuItem(var15, { 
               `this$0`.openMissileSubMenu(`this$0`.ctxMenuX, `this$0`.ctxMenuY, `this$0`.missileWeapons)
               Unit.INSTANCE
            }))
         }

         if (var7 != null) {
            var15 = Component.translatable("context.superbwarfare.tactical_map.sel_menu.remove").getString()
            var8.add(MapContextMenu.ContextMenuItem(var15, { 
               if (`this$0`.onRemoveSelBox != null) {
                  `this$0`.onRemoveSelBox()
               }

               `this$0`.closeMenu()
               Unit.INSTANCE
            }))
            if (this.canClearSelBoxArea) {
               var15 = Component.translatable("context.superbwarfare.tactical_map.sel_menu.clear").getString()
               var8.add(MapContextMenu.ContextMenuItem(var15, { 
                  if (`this$0`.onClearSelBoxArea != null) {
                     `this$0`.onClearSelBoxArea()
                  }

                  `this$0`.closeMenu()
                  Unit.INSTANCE
               }))
            }
         }

         var10000 = CollectionsKt.build(var8)
      }

      return var10000
   }

   public fun hitTestMarker(
      markers: List<MapMarker>,
      mouseX: Double,
      mouseY: Double,
      viewBlockX: Double,
      viewBlockZ: Double,
      scale: Double,
      mapCenterX: Float,
      mapCenterY: Float
   ): MapMarker? {
      val hw: Double = 4.0
      val hh: Double = 13.0

      for (marker in markers) {
         val ax: Double = mapCenterX + (marker.x - viewBlockX) * scale
         val ay: Double = mapCenterY + (marker.z - viewBlockZ) * scale
         if (mouseX >= ax - hw && mouseX <= ax + hw && mouseY >= ay - hh && mouseY <= ay) {
            return marker
         }
      }

      return null
   }

   public fun render(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
      if (this.ctxMenuVisible) {
         this.renderContextMenu(guiGraphics, font, mouseX, mouseY, screenWidth, screenHeight)
      }

      if (this.loiterPointMenuVisible) {
         this.renderLoiterPointMenu(guiGraphics, font, mouseX, mouseY, screenWidth, screenHeight)
      }

      if (this.editPanelVisible) {
         this.renderEditPanel(guiGraphics, font, mouseX, mouseY, screenWidth, screenHeight)
      }
   }

   private fun renderContextMenu(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
      val items: java.util.List = this.buildItems()
      if (!items.isEmpty()) {
         val padding: Int = 4
         val itemHeight: Int = 12
         val mx: java.util.Iterator = items.iterator()
         if (!mx.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var21: Int = font.width((mx.next() as MapContextMenu.ContextMenuItem).label)

            while (mx.hasNext()) {
               val var24: Int = font.width((mx.next() as MapContextMenu.ContextMenuItem).label)
               if (var21 < var24) {
                  var21 = var24
               }
            }

            val menuW: Int = var21 + 4 * 2
            val menuH: Int = items.size() * 12 + 4 * 2 + 2
            var var20: Int = this.ctxMenuX + 8
            var21 = this.ctxMenuY
            if (var20 + menuW > screenWidth) {
               var20 = this.ctxMenuX - menuW - 8
            }

            if (this.ctxMenuY + menuH > screenHeight) {
               var21 = screenHeight - menuH - 4
            }

            this.mainMenuMx = var20
            this.mainMenuMy = var21
            this.mainMenuW = menuW
            this.mainMenuH = menuH
            guiGraphics.fill(var20, var21, var20 + menuW, var21 + menuH, -299226582)
            guiGraphics.fill(var20, var21, var20 + menuW, var21 + 1, -11184811)
            guiGraphics.fill(var20, var21 + menuH - 1, var20 + menuW, var21 + menuH, -11184811)
            guiGraphics.fill(var20, var21, var20 + 1, var21 + menuH, -11184811)
            guiGraphics.fill(var20 + menuW - 1, var21, var20 + menuW, var21 + menuH, -11184811)
            val var25: java.util.Iterator = items.iterator()
            var var26: Int = 0

            while (var25.hasNext()) {
               val i: Int = var26++
               val item: MapContextMenu.ContextMenuItem = var25.next() as MapContextMenu.ContextMenuItem
               val iy: Int = var21 + padding + i * itemHeight
               val hovered: Boolean = var20 <= mouseX
                  && mouseX <= var20 + menuW
                  && var21 + padding + i * itemHeight <= mouseY
                  && mouseY <= var21 + padding + i * itemHeight + itemHeight
                  if (var20 <= mouseX
                  && mouseX <= var20 + menuW
                  && var21 + padding + i * itemHeight <= mouseY
                  && mouseY <= var21 + padding + i * itemHeight + itemHeight) {
                  guiGraphics.fill(var20 + 1, iy, var20 + menuW - 1, iy + itemHeight, 1715750143)
               }

               guiGraphics.drawString(font, item.label, var20 + padding, iy + 2, if (hovered) -1 else -3355444, false)
            }

            if (this.missileSubMenuVisible && !this.missileWeapons.isEmpty()) {
               this.renderMissileSubMenu(guiGraphics, font, mouseX, mouseY, screenWidth, screenHeight)
            }

            if (this.actionSubMenuVisible && this.actionSelectedWeapon != null) {
               this.renderActionSubMenu(guiGraphics, font, mouseX, mouseY, screenWidth, screenHeight)
            }
         }
      }
   }

   private fun renderLoiterPointMenu(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
      val items: java.util.List = CollectionsKt.listOf(
         arrayOf(
            Component.translatable("context.superbwarfare.tactical_map.edit_loiter").getString(),
            Component.translatable("context.superbwarfare.tactical_map.delete_loiter").getString()
         )
      )
      val var20: Int = 4
      val itemHeight: Int = 12
      var mx: Int = this.loiterPointMenuX
      var my: Int = this.loiterPointMenuY
      var var14: java.util.Iterator = items.iterator()
      if (!var14.hasNext()) {
         throw NoSuchElementException()
      } else {
         var var22: Int = font.width(var14.next() as java.lang.String)

         while (var14.hasNext()) {
            val var25: Int = font.width(var14.next() as java.lang.String)
            if (var22 < var25) {
               var22 = var25
            }
         }

         val menuW: Int = var22 + 4 * 2
         val menuH: Int = items.size() * 12 + 4 * 2 + 2
         if (mx + menuW > screenWidth) {
            mx = screenWidth - menuW - 4
         }

         if (my + menuH > screenHeight) {
            my = screenHeight - menuH - 4
         }

         guiGraphics.fill(mx, my, mx + menuW, my + menuH, -300013026)
         guiGraphics.fill(mx, my, mx + menuW, my + 1, -12294588)
         guiGraphics.fill(mx, my + menuH - 1, mx + menuW, my + menuH, -12294588)
         guiGraphics.fill(mx, my, mx + 1, my + menuH, -12294588)
         guiGraphics.fill(mx + menuW - 1, my, mx + menuW, my + menuH, -12294588)
         var14 = items.iterator()
         var22 = 0

         while (var14.hasNext()) {
            val var26: Int = var22++
            val var27: java.lang.String = var14.next() as java.lang.String
            val iy: Int = my + var20 + var26 * itemHeight
            val hovered: Boolean = mx <= mouseX
               && mouseX <= mx + menuW
               && my + var20 + var26 * itemHeight <= mouseY
               && mouseY <= my + var20 + var26 * itemHeight + itemHeight
               if (mx <= mouseX && mouseX <= mx + menuW && my + var20 + var26 * itemHeight <= mouseY && mouseY <= my + var20 + var26 * itemHeight + itemHeight) {
               guiGraphics.fill(mx + 1, iy, mx + menuW - 1, iy + itemHeight, 1715767364)
            }

            guiGraphics.drawString(font, var27, mx + var20, iy + 2, if (hovered) -1 else -3355444, false)
         }
      }
   }

   public fun handleLoiterPointMenuClick(mouseX: Int, mouseY: Int): Boolean {
      if (!this.loiterPointMenuVisible) {
         return false
      } else {
         val font: Font = Minecraft.getInstance().font
         val items: java.util.List = CollectionsKt.listOf(
            arrayOf(
               Component.translatable("context.superbwarfare.tactical_map.edit_loiter").getString(),
               Component.translatable("context.superbwarfare.tactical_map.delete_loiter").getString()
            )
         )
         val var16: Int = 4
         val itemHeight: Int = 12
         val my: java.util.Iterator = items.iterator()
         if (!my.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var18: Int = font.width(my.next() as java.lang.String)

            while (my.hasNext()) {
               val var21: Int = font.width(my.next() as java.lang.String)
               if (var18 < var21) {
                  var18 = var21
               }
            }

            val menuW: Int = var18 + 4 * 2
            var mx: Int = this.loiterPointMenuX
            var var17: Int = this.loiterPointMenuY
            var18 = Minecraft.getInstance().getWindow().getGuiScaledWidth()
            val var22: Int = Minecraft.getInstance().getWindow().getGuiScaledHeight()
            if (mx + menuW > var18) {
               mx = var18 - menuW - 4
            }

            if (var17 + items.size() * 12 + 4 * 2 + 2 > var22) {
               var17 = var22 - (items.size() * 12 + 4 * 2 + 2) - 4
            }

            val var23: java.util.Iterator = items.iterator()
            var var13: Int = 0

            while (var23.hasNext()) {
               val i: Int = var13++
               var23.next()
               if (mx <= mouseX && mouseX <= mx + menuW && var17 + var16 + i * itemHeight <= mouseY && mouseY <= var17 + var16 + i * itemHeight + itemHeight) {
                  when (i) {
                     0 -> {
                        if (this.onLoiterPointEdit != null) {
                           this.onLoiterPointEdit()
                        }
                     }
                     1 -> {
                        if (this.onLoiterPointDelete != null) {
                           this.onLoiterPointDelete()
                        }
                     }
                     else -> {}
                  }

                  this.loiterPointMenuVisible = false
                  return true
               }
            }

            this.loiterPointMenuVisible = false
            return true
         }
      }
   }

   private fun renderMissileSubMenu(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
      val padding: Int = 4
      val itemHeight: Int = 12
      var smx: Int = this.mainMenuMx + this.mainMenuW + 2
      var smy: Int = this.mainMenuMy
      val `$this$mapTo$iv$iv`: java.lang.Iterable = this.missileWeapons
      val it: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.missileWeapons, 10))

      for (iy in `$this$mapTo$iv$iv`) {
         it.add("${(iy as MapContextMenu.MissileWeaponEntry).displayName}  (×${(iy as MapContextMenu.MissileWeaponEntry).ammoCount})")
      }

      val labels: java.util.List = it as java.util.List
      val var25: java.util.Iterator = (it as java.util.List).iterator()
      if (!var25.hasNext()) {
         throw NoSuchElementException()
      } else {
         var var28: Int = font.width(var25.next() as java.lang.String)

         while (var25.hasNext()) {
            val var32: Int = font.width(var25.next() as java.lang.String)
            if (var28 < var32) {
               var28 = var32
            }
         }

         val var23: Int = var28 + 4 * 2
         val var24: Int = this.missileWeapons.size() * 12 + 4 * 2 + 2
         if (smx + var23 > screenWidth) {
            smx = this.mainMenuMx - var23 - 2
         }

         if (smy + var24 > screenHeight) {
            smy = screenHeight - var24 - 4
         }

         guiGraphics.fill(smx, smy, smx + var23, smy + var24, -300013026)
         guiGraphics.fill(smx, smy, smx + var23, smy + 1, -12294588)
         guiGraphics.fill(smx, smy + var24 - 1, smx + var23, smy + var24, -12294588)
         guiGraphics.fill(smx, smy, smx + 1, smy + var24, -12294588)
         guiGraphics.fill(smx + var23 - 1, smy, smx + var23, smy + var24, -12294588)
         val var26: java.util.Iterator = this.missileWeapons.iterator()
         var var29: Int = 0

         while (var26.hasNext()) {
            val var33: Int = var29++
            val var35: MapContextMenu.MissileWeaponEntry = var26.next() as MapContextMenu.MissileWeaponEntry
            val var36: Int = smy + padding + var33 * itemHeight
            val var37: java.lang.String = labels.get(var33) as java.lang.String
            val var38: Boolean = smx <= mouseX && mouseX <= smx + var23 && var36 <= mouseY && mouseY <= var36 + itemHeight
            if (smx <= mouseX && mouseX <= smx + var23 && var36 <= mouseY && mouseY <= var36 + itemHeight) {
               guiGraphics.fill(smx + 1, var36, smx + var23 - 1, var36 + itemHeight, 1715767364)
            }

            guiGraphics.drawString(font, var37, smx + padding, var36 + 2, if (var38) -1 else -5583702, false)
            if (var38 && var35.ammoCount > 0) {
               guiGraphics.renderTooltip(
                  font,
                  CollectionsKt.listOf(Component.translatable("context.superbwarfare.tactical_map.missile_ammo", arrayOf(var35.ammoCount))),
                  Optional.empty(),
                  mouseX,
                  mouseY
               )
            } else if (var38) {
               guiGraphics.renderTooltip(
                  font, CollectionsKt.listOf(Component.translatable("context.superbwarfare.tactical_map.missile_no_ammo")), Optional.empty(), mouseX, mouseY
               )
            }
         }
      }
   }

   private fun renderActionSubMenu(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
      val items: java.util.List = CollectionsKt.listOf(
         arrayOf(
            Component.translatable("context.superbwarfare.tactical_map.direct_attack").getString(),
            Component.translatable("context.superbwarfare.tactical_map.queue_attack").getString(),
            Component.translatable("context.superbwarfare.tactical_map.range_bombardment").getString()
         )
      )
      val var20: Int = 4
      val itemHeight: Int = 12
      val smx: java.util.Iterator = items.iterator()
      if (!smx.hasNext()) {
         throw NoSuchElementException()
      } else {
         var var22: Int = font.width(smx.next() as java.lang.String)

         while (smx.hasNext()) {
            val var25: Int = font.width(smx.next() as java.lang.String)
            if (var22 < var25) {
               var22 = var25
            }
         }

         val menuW: Int = var22 + 4 * 2
         val menuH: Int = items.size() * 12 + 4 * 2 + 2
         var var21: Int = this.actionSubMenuX
         var22 = this.actionSubMenuY
         if (this.actionSubMenuX + menuW > screenWidth) {
            var21 = this.actionSubMenuX - menuW - 2
         }

         if (this.actionSubMenuY + menuH > screenHeight) {
            var22 = screenHeight - menuH - 4
         }

         guiGraphics.fill(var21, var22, var21 + menuW, var22 + menuH, -300013026)
         guiGraphics.fill(var21, var22, var21 + menuW, var22 + 1, -12294588)
         guiGraphics.fill(var21, var22 + menuH - 1, var21 + menuW, var22 + menuH, -12294588)
         guiGraphics.fill(var21, var22, var21 + 1, var22 + menuH, -12294588)
         guiGraphics.fill(var21 + menuW - 1, var22, var21 + menuW, var22 + menuH, -12294588)
         val var26: java.util.Iterator = items.iterator()
         var var27: Int = 0

         while (var26.hasNext()) {
            val i: Int = var27++
            val label: java.lang.String = var26.next() as java.lang.String
            val iy: Int = var22 + var20 + i * itemHeight
            val hovered: Boolean = var21 <= mouseX
               && mouseX <= var21 + menuW
               && var22 + var20 + i * itemHeight <= mouseY
               && mouseY <= var22 + var20 + i * itemHeight + itemHeight
               if (var21 <= mouseX
               && mouseX <= var21 + menuW
               && var22 + var20 + i * itemHeight <= mouseY
               && mouseY <= var22 + var20 + i * itemHeight + itemHeight) {
               guiGraphics.fill(var21 + 1, iy, var21 + menuW - 1, iy + itemHeight, 1715767364)
            }

            guiGraphics.drawString(font, label, var21 + var20, iy + 2, if (hovered) -1 else -5583702, false)
         }
      }
   }

   public fun handleContextMenuClick(mouseX: Double, mouseY: Double, font: Font, screenWidth: Int, screenHeight: Int): Boolean {
      if (!this.ctxMenuVisible) {
         return false
      } else if (this.actionSubMenuVisible && this.actionSelectedWeapon != null) {
         val var24: java.util.List = CollectionsKt.listOf(
            arrayOf(
               Component.translatable("context.superbwarfare.tactical_map.direct_attack").getString(),
               Component.translatable("context.superbwarfare.tactical_map.queue_attack").getString(),
               Component.translatable("context.superbwarfare.tactical_map.range_bombardment").getString()
            )
         )
         val var27: Int = 4
         val var29: Int = 12
         val var40: java.util.Iterator = var24.iterator()
         if (!var40.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var49: Int = font.width(var40.next() as java.lang.String)

            while (var40.hasNext()) {
               val var62: Int = font.width(var40.next() as java.lang.String)
               if (var49 < var62) {
                  var49 = var62
               }
            }

            val var32: Int = var49 + 4 * 2
            val var35: Int = var24.size() * 12 + 4 * 2 + 2
            var var41: Int = this.actionSubMenuX
            var49 = this.actionSubMenuY
            if (this.actionSubMenuX + var32 > screenWidth) {
               var41 = this.actionSubMenuX - var32 - 2
            }

            if (this.actionSubMenuY + var35 > screenHeight) {
               var49 = screenHeight - var35 - 4
            }

            val var63: java.util.Iterator = var24.iterator()
            var var73: Int = 0

            while (var63.hasNext()) {
               val var76: Int = var73++
               var63.next()
               if (mouseX <= var41 + var32 && var41 <= mouseX && mouseY <= var49 + var27 + var76 * var29 + var29 && var49 + var27 + var76 * var29 <= mouseY) {
                  val var88: MapContextMenu.MissileWeaponEntry = this.actionSelectedWeapon
                  when (var76) {
                     0 -> {
                        if (this.onDirectAttack != null) {
                           this.onDirectAttack(var88.weaponName)
                        }
                     }
                     1 -> {
                        if (this.onQueueAttack != null) {
                           this.onQueueAttack(var88.weaponName)
                        }
                     }
                     2 -> {
                        if (this.onRangeBombardment != null) {
                           this.onRangeBombardment(var88.weaponName)
                        }
                     }
                     else -> {}
                  }

                  this.ctxMenuVisible = false
                  this.missileSubMenuVisible = false
                  this.actionSubMenuVisible = false
                  return true
               }
            }

            this.actionSubMenuVisible = false
            return true
         }
      } else {
         run label349@{
            if (this.missileSubMenuVisible && !this.missileWeapons.isEmpty()) {
               val items: Int = 4
               val padding: Int = 12
               val mx: java.lang.Iterable = this.missileWeapons
               val my: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.missileWeapons, 10))

               for (i in mx) {
                  my.add("${(i as MapContextMenu.MissileWeaponEntry).displayName}  (×${(i as MapContextMenu.MissileWeaponEntry).ammoCount})")
               }

               val var36: java.util.Iterator = (my as java.util.List).iterator()
               if (!var36.hasNext()) {
                  throw NoSuchElementException()
               }

               var var43: Int = font.width(var36.next() as java.lang.String)

               while (var36.hasNext()) {
                  val var53: Int = font.width(var36.next() as java.lang.String)
                  if (var43 < var53) {
                     var43 = var53
                  }
               }

               val var30: Int = var43 + 4 * 2
               val var33: Int = this.missileWeapons.size() * 12 + 4 * 2 + 2
               var var37: Int = this.mainMenuMx + this.mainMenuW + 2
               var var44: Int = this.mainMenuMy
               if (var37 + var30 > screenWidth) {
                  var37 = this.mainMenuMx - var30 - 2
               }

               if (this.mainMenuMy + var33 > screenHeight) {
                  var44 = screenHeight - var33 - 4
               }

               val var54: java.util.Iterator = this.missileWeapons.iterator()
               var var65: Int = 0

               while (var54.hasNext()) {
                  val var74: Int = var65++
                  val var77: MapContextMenu.MissileWeaponEntry = var54.next() as MapContextMenu.MissileWeaponEntry
                  val var80: Int = var44 + items + var74 * padding
                  if (mouseX <= var37 + var30
                     && var37 <= mouseX
                     && mouseY <= var44 + items + var74 * padding + padding
                     && var44 + items + var74 * padding <= mouseY) {
                     if (var77.ammoCount > 0) {
                        this.actionSelectedWeapon = var77
                        this.actionSubMenuX = var37 + var30 + 2
                        this.actionSubMenuY = var80
                        this.actionSubMenuVisible = true
                     }

                     return true
                  }
               }

               if ((
                     !(mouseX <= this.mainMenuMx + this.mainMenuW)
                        || !(this.mainMenuMx <= mouseX)
                        || !(mouseY <= this.mainMenuMy + this.mainMenuH)
                        || !(this.mainMenuMy <= mouseY)
                  )
                  && (!(mouseX <= var37 + var30) || !(var37 <= mouseX) || !(mouseY <= var44 + var33) || !(var44 <= mouseY))) {
                  return@label349
               }

               this.missileSubMenuVisible = false
            }

            val var23: java.util.List = this.buildItems()
            if (var23.isEmpty()) {
               return false
            }

            val var25: Int = 4
            val var28: Int = 12
            val var38: java.util.Iterator = var23.iterator()
            if (!var38.hasNext()) {
               throw NoSuchElementException()
            }

            var var46: Int = font.width((var38.next() as MapContextMenu.ContextMenuItem).label)

            while (var38.hasNext()) {
               val var58: Int = font.width((var38.next() as MapContextMenu.ContextMenuItem).label)
               if (var46 < var58) {
                  var46 = var58
               }
            }

            val var31: Int = var46 + 4 * 2
            val var34: Int = var23.size() * 12 + 4 * 2 + 2
            var var39: Int = this.ctxMenuX + 8
            var46 = this.ctxMenuY
            if (var39 + var31 > screenWidth) {
               var39 = this.ctxMenuX - var31 - 8
            }

            if (this.ctxMenuY + var34 > screenHeight) {
               var46 = screenHeight - var34 - 4
            }

            val var59: java.util.Iterator = var23.iterator()
            var var71: Int = 0

            while (var59.hasNext()) {
               val var75: Int = var71++
               val var78: MapContextMenu.ContextMenuItem = var59.next() as MapContextMenu.ContextMenuItem
               if (mouseX <= var39 + var31 && var39 <= mouseX && mouseY <= var46 + var25 + var75 * var28 + var28 && var46 + var25 + var75 * var28 <= mouseY) {
                  var78.action()
                  if (!this.missileSubMenuVisible) {
                     this.ctxMenuVisible = false
                  }

                  return true
               }
            }

            this.ctxMenuVisible = false
            this.missileSubMenuVisible = false
            return true
         }

         this.missileSubMenuVisible = false
         return true
      }
   }

   private fun renderEditPanel(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
      val isCreating: Boolean = this.editMarker == null
      val px: Int = (screenWidth - 180) / 2
      val py: Int = (screenHeight - 140) / 2
      this.editPanelX = px
      this.editPanelY = py
      guiGraphics.fill(px, py, px + 180, py + 140, -300016098)
      guiGraphics.fill(px - 1, py - 1, px + 180 + 1, py, -11184811)
      guiGraphics.fill(px - 1, py + 140, px + 180 + 1, py + 140 + 1, -11184811)
      guiGraphics.fill(px - 1, py, px, py + 140, -11184811)
      guiGraphics.fill(px + 180, py, px + 180 + 1, py + 140, -11184811)
      val title: java.lang.String = Component.translatable(
            if (isCreating) "context.superbwarfare.tactical_map.create_marker_title" else "context.superbwarfare.tactical_map.edit_marker_title"
         )
         .getString()
         guiGraphics.drawString(font, title, px + (180 - font.width(title)) / 2, py + 6, -1, false)
      guiGraphics.drawString(font, Component.translatable("context.superbwarfare.tactical_map.marker_name").getString(), px + 8, py + 26, -3355444, false)
      val var29: EditBox
      if (this.editNameBox == null) {
         var29 = EditBox(font, px + 8, py + 40, 180 - 16, 16, Component.literal("") as Component)
         var29.setMaxLength(32)
         var29.setFocused(true)
         if (this.editMarker != null) {
            val var10001: MapMarker = this.editMarker
            var29.setValue(var10001.name)
         }

         this.editNameBox = var29
      } else {
         val var10000: EditBox = this.editNameBox
         var29 = var10000
      }

      var29.setX(px + 8)
      var29.setY(py + 40)
      var29.render(guiGraphics, mouseX, mouseY, 0.0F)
      val colorGridX: Int = px + 8
      val colorGridY: Int = py + 62
      val cellSize: Int = 16
      val cellGap: Int = 2

      repeat(15) { okLabel ->
         val btnW: Int = colorGridX + okLabel % 8 * (cellSize + cellGap)
         val btnH: Int = colorGridY + okLabel / 8 * (cellSize + cellGap)
         guiGraphics.fill(
            btnW,
            colorGridY + okLabel / 8 * (cellSize + cellGap),
            btnW + cellSize,
            colorGridY + okLabel / 8 * (cellSize + cellGap) + cellSize,
            -16777216 or MapMarker.Companion.getColorRGB(okLabel)
         )
         if (okLabel == this.editColorIndex) {
            guiGraphics.fill(btnW - 1, btnH - 1, btnW + cellSize + 1, btnH, -1)
            guiGraphics.fill(btnW - 1, btnH + cellSize, btnW + cellSize + 1, btnH + cellSize + 1, -1)
            guiGraphics.fill(btnW - 1, btnH, btnW, btnH + cellSize, -1)
            guiGraphics.fill(btnW + cellSize, btnH, btnW + cellSize + 1, btnH + cellSize, -1)
         }

         if (btnW <= mouseX && mouseX <= btnW + cellSize && btnH <= mouseY && mouseY <= btnH + cellSize) {
            guiGraphics.fill(btnW, btnH, btnW + cellSize, btnH + cellSize, 1157627903)
         }
      }

      val var30: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.ok").getString()
      val var33: Int = px + 180 - 60 - 8 - 60 - 6
      val okY: Int = py + 140 - 16 - 10
      guiGraphics.fill(
         var33,
         py + 140 - 16 - 10,
         var33 + 60,
         py + 140 - 16 - 10 + 16,
         if (var33 <= mouseX && mouseX <= var33 + 60 && py + 140 - 16 - 10 <= mouseY && mouseY <= py + 140 - 16 - 10 + 16) -12294588 else -13413069
      )
      guiGraphics.drawString(font, var30, var33 + (60 - font.width(var30)) / 2, okY + 4, -1, false)
      val cancelLabel: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.cancel").getString()
      val cancelX: Int = px + 180 - 60 - 8
      guiGraphics.fill(
         px + 180 - 60 - 8,
         okY,
         px + 180 - 60 - 8 + 60,
         okY + 16,
         if (px + 180 - 60 - 8 <= mouseX && mouseX <= px + 180 - 60 - 8 + 60 && okY <= mouseY && mouseY <= okY + 16) -10075068 else -11193549
      )
      guiGraphics.drawString(font, cancelLabel, cancelX + (60 - font.width(cancelLabel)) / 2, okY + 4, -1, false)
   }

   public fun handleEditPanelClick(mouseX: Double, mouseY: Double): Boolean {
      if (!this.editPanelVisible) {
         return false
      } else if (!(mouseX < this.editPanelX) && !(mouseX > this.editPanelX + 180) && !(mouseY < this.editPanelY) && !(mouseY > this.editPanelY + 140)) {
         val colorGridX: Int = this.editPanelX + 8
         val colorGridY: Int = this.editPanelY + 62
         val cellSize: Int = 16
         val cellGap: Int = 2

         repeat(15) { btnW ->
            if (mouseX <= colorGridX + btnW % 8 * (cellSize + cellGap) + cellSize
               && colorGridX + btnW % 8 * (cellSize + cellGap) <= mouseX
               && mouseY <= colorGridY + btnW / 8 * (cellSize + cellGap) + cellSize
               && colorGridY + btnW / 8 * (cellSize + cellGap) <= mouseY) {
               this.editColorIndex = btnW
               return true
            }
         }

         val var22: Int = this.editPanelX + 180 - 60 - 8 - 60 - 6
         val var24: Int = this.editPanelY + 140 - 16 - 10
         if (mouseX <= var22 + 60 && var22 <= mouseX && mouseY <= this.editPanelY + 140 - 16 - 10 + 16 && this.editPanelY + 140 - 16 - 10 <= mouseY) {
            this.confirmEdit()
            return true
         } else if (mouseX <= this.editPanelX + 180 - 60 - 8 + 60 && this.editPanelX + 180 - 60 - 8 <= mouseX && mouseY <= var24 + 16 && var24 <= mouseY) {
            this.closeEditPanel()
            return true
         } else {
            return true
         }
      } else {
         return false
      }
   }

   private fun confirmEdit() {
      var var4: java.lang.String
      run label41@{
         if (this.editNameBox != null) {
            var4 = this.editNameBox.getValue()
            if (var4 != null) {
               var4 = StringsKt.trim(var4).toString()
               if (var4 != null) {
                  return@label41
               }
            }
         }

         var4 = ""
      }

      if (var4.length() != 0) {
         val existing: MapMarker = this.editMarker
         if (this.editMarker != null) {
            this.editMarker.name = var4
            existing.colorIndex = this.editColorIndex
            if (this.onMarkerEdited != null) {
               this.onMarkerEdited(existing)
            }
         } else {
            val newMarker: MapMarker = MapMarker(null, var4, this.ctxWorldX, this.ctxWorldY, this.ctxWorldZ, this.editColorIndex, 1, null)
            if (this.onMarkerCreated != null) {
               this.onMarkerCreated(newMarker)
            }
         }

         this.closeEditPanel()
      }
   }

   public fun editBoxMouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
      return this.editNameBox != null && this.editNameBox.mouseClicked(mouseX, mouseY, button)
   }

   public fun editBoxKeyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
      return this.editNameBox != null && this.editNameBox.keyPressed(keyCode, scanCode, modifiers)
   }

   public fun editBoxCharTyped(codePoint: Char, modifiers: Int): Boolean {
      when (codePoint) {
         10, 13 -> {
            this.confirmEdit()
            return true
         }
         11, 12 -> return this.editNameBox != null && this.editNameBox.charTyped(codePoint, modifiers)
         else -> return this.editNameBox != null && this.editNameBox.charTyped(codePoint, modifiers)
      }
   }

   public fun editBoxTick() {
   }

   public companion object {
      public const val MARKER_TEX_W: Int = 8
      public const val MARKER_TEX_H: Int = 13

      public fun renderMarker(
         guiGraphics: GuiGraphics,
         font: Font,
         marker: MapMarker,
         viewBlockX: Double,
         viewBlockZ: Double,
         scale: Double,
         mapCenterX: Float,
         mapCenterY: Float,
         mapLeft: Int,
         mapTop: Int,
         mapAreaW: Int,
         mapAreaH: Int,
         markerTexture: ResourceLocation,
         isDragging: Boolean
      ) {
         val anchorX: Double = mapCenterX + (marker.x - viewBlockX) * scale
         val anchorY: Double = mapCenterY + (marker.z - viewBlockZ) * scale
         val clampedAX: Double = RangesKt.coerceIn(anchorX, (double)(mapLeft + 4), (double)(mapLeft + mapAreaW - 4))
         val clampedAY: Double = RangesKt.coerceIn(anchorY, (double)(mapTop + 13), (double)(mapTop + mapAreaH))
         val alpha: Float = if (clampedAX == anchorX && clampedAY == anchorY) 1.0F else 0.5F
         val var27: Triple = MapMarker.Companion.rgbToFloat3(MapMarker.Companion.getColorRGB(marker.colorIndex))
         val r: Float = (var27.component1() as java.lang.Number).floatValue()
         val g: Float = (var27.component2() as java.lang.Number).floatValue()
         val b: Float = (var27.component3() as java.lang.Number).floatValue()
         val pose: PoseStack = guiGraphics.pose()
         pose.pushPose()
         pose.translate((float)clampedAX, (float)clampedAY, 0.0F)
         RenderSystem.setShaderColor(r, g, b, alpha)
         RenderSystem.enableBlend()
         guiGraphics.blit(markerTexture, -4, -13, 8, 13, 0.0F, 0.0F, 8, 13, 8, 13)
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         pose.popPose()
         if (alpha >= 1.0F) {
            val textX: Float = (float)clampedAX - font.width(marker.name) / 2.0F
            val textY: Float = (float)clampedAY - 13 - font.lineHeight - 1.0F
            val textColor: Int = if (isDragging) -171 else -1
            guiGraphics.drawString(font, marker.name, MathKt.roundToInt(textX) + 1, MathKt.roundToInt(textY) + 1, 1711276032, false)
            guiGraphics.drawString(font, marker.name, MathKt.roundToInt(textX), MathKt.roundToInt(textY), textColor, false)
         }
      }
   }

   public data class ContextMenuItem(label: String, action: () -> Unit) {
      public final val label: String
      public final val action: () -> Unit

      init {
         this.label = label
         this.action = action
      }

      public operator fun component1(): String {
         return this.label
      }

      public operator fun component2(): () -> Unit {
         return this.action
      }

      public fun copy(label: String = this.label, action: () -> Unit = this.action): com.atsuishio.superbwarfare.client.map.context.MapContextMenu.ContextMenuItem {
         return MapContextMenu.ContextMenuItem(label, action)
      }

      public override fun toString(): String {
         return "ContextMenuItem(label=${this.label}, action=${this.action})"
      }

      public override fun hashCode(): Int {
         return this.label.hashCode() * 31 + this.action.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is MapContextMenu.ContextMenuItem
               && this.label == (other as MapContextMenu.ContextMenuItem).label
               && this.action == (other as MapContextMenu.ContextMenuItem).action
            }
      }
   }

   public data class MissileWeaponEntry(weaponName: String, displayName: String, ammoCount: Int) {
      public final val weaponName: String
      public final val displayName: String
      public final val ammoCount: Int

      init {
         this.weaponName = weaponName
         this.displayName = displayName
         this.ammoCount = ammoCount
      }

      public operator fun component1(): String {
         return this.weaponName
      }

      public operator fun component2(): String {
         return this.displayName
      }

      public operator fun component3(): Int {
         return this.ammoCount
      }

      public fun copy(weaponName: String = this.weaponName, displayName: String = this.displayName, ammoCount: Int = this.ammoCount): com.atsuishio.superbwarfare.client.map.context.MapContextMenu.MissileWeaponEntry {
         return MapContextMenu.MissileWeaponEntry(weaponName, displayName, ammoCount)
      }

      public override fun toString(): String {
         return "MissileWeaponEntry(weaponName=${this.weaponName}, displayName=${this.displayName}, ammoCount=${this.ammoCount})"
      }

      public override fun hashCode(): Int {
         return (this.weaponName.hashCode() * 31 + this.displayName.hashCode()) * 31 + Integer.hashCode(this.ammoCount)
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is MapContextMenu.MissileWeaponEntry
               && this.weaponName == (other as MapContextMenu.MissileWeaponEntry).weaponName
               && this.displayName == (other as MapContextMenu.MissileWeaponEntry).displayName
               && this.ammoCount == (other as MapContextMenu.MissileWeaponEntry).ammoCount
            }
      }
   }
}
