package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedPlayer
import com.atsuishio.superbwarfare.client.map.AttackModeHandler
import com.atsuishio.superbwarfare.client.map.CoordinateConverter
import com.atsuishio.superbwarfare.client.map.MapEntityRenderer
import com.atsuishio.superbwarfare.client.map.MissileWeaponHelper
import com.atsuishio.superbwarfare.client.map.SelectionBoxManager
import com.atsuishio.superbwarfare.client.map.TacticalMapCache
import com.atsuishio.superbwarfare.client.map.MapEntityRenderer.EntityRenderEntry
import com.atsuishio.superbwarfare.client.map.context.MapContextMenu
import com.atsuishio.superbwarfare.client.map.context.MapMarker
import com.atsuishio.superbwarfare.client.map.context.MarkerPersistence
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.network.message.send.EntityAreaClearMessage
import com.atsuishio.superbwarfare.network.message.send.EntityClearMessage
import com.atsuishio.superbwarfare.network.message.send.LoiterConfigMessage
import com.atsuishio.superbwarfare.network.message.send.VehicleFireMessage
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SeekTool
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.math.Axis
import java.util.ArrayList
import java.util.Arrays
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.Optional
import java.util.UUID
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Matrix4f
import org.joml.Vector3f

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nTacticalMapScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TacticalMapScreen.kt\ncom/atsuishio/superbwarfare/client/screens/TacticalMapScreen\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,2641:1\n1563#2:2642\n1634#2,3:2643\n1669#2,8:2647\n774#2:2655\n865#2,2:2656\n774#2:2658\n865#2,2:2659\n1669#2,8:2661\n774#2:2669\n865#2,2:2670\n1669#2,8:2672\n2746#2,3:2680\n2746#2,3:2683\n1761#2,3:2686\n1761#2,3:2689\n1761#2,3:2692\n1761#2,3:2695\n360#2,7:2698\n1563#2:2705\n1634#2,3:2706\n1563#2:2709\n1634#2,3:2710\n1563#2:2727\n1634#2,3:2728\n2746#2,3:2731\n360#2,7:2734\n2746#2,3:2741\n1563#2:2744\n1634#2,3:2745\n295#2,2:2748\n1563#2:2750\n1634#2,3:2751\n1563#2:2754\n1634#2,3:2755\n1563#2:2758\n1634#2,3:2759\n295#2,2:2762\n1563#2:2764\n1634#2,3:2765\n1563#2:2768\n1634#2,3:2769\n1#3:2646\n382#4,7:2713\n382#4,7:2720\n*S KotlinDebug\n*F\n+ 1 TacticalMapScreen.kt\ncom/atsuishio/superbwarfare/client/screens/TacticalMapScreen\n*L\n377#1:2642\n377#1:2643,3\n1053#1:2647,8\n1058#1:2655\n1058#1:2656,2\n1069#1:2658\n1069#1:2659,2\n1070#1:2661,8\n1081#1:2669\n1081#1:2670,2\n1082#1:2672,8\n1117#1:2680,3\n1122#1:2683,3\n1531#1:2686,3\n1532#1:2689,3\n1654#1:2692,3\n1655#1:2695,3\n1699#1:2698,7\n1770#1:2705\n1770#1:2706,3\n1990#1:2709\n1990#1:2710,3\n2288#1:2727\n2288#1:2728,3\n2423#1:2731,3\n251#1:2734,7\n1126#1:2741,3\n1998#1:2744\n1998#1:2745,3\n2002#1:2748,2\n2005#1:2750\n2005#1:2751,3\n2011#1:2754\n2011#1:2755,3\n2298#1:2758\n2298#1:2759,3\n2305#1:2762,2\n2308#1:2764\n2308#1:2765,3\n2314#1:2768\n2314#1:2769,3\n2150#1:2713,7\n2151#1:2720,7\n*E\n"])
public class TacticalMapScreen : Screen(Component.translatable("container.superbwarfare.tactical_map") as Component) {
   private final var panelX: Int
   private final var panelY: Int
   private final var panelWidth: Int
   private final var panelHeight: Int
   private final var mapCenterX: Float
   private final var mapCenterY: Float
   private final var mapLeft: Int
   private final var mapTop: Int
   private final var mapAreaW: Int
   private final var mapAreaH: Int
   private final var viewBlockX: Double
   private final var viewBlockZ: Double
   private final var isDragging: Boolean
   private final var lastMouseX: Double
   private final var lastMouseY: Double
   private final var zoom: Double = 5.0
   private final val markers: MutableList<MapMarker> = ArrayList() as java.util.List
   private final val connections: MutableMap<UUID, MutableSet<UUID>> = LinkedHashMap() as java.util.Map
   private final var draggingMarker: MapMarker?
   private final var draggingLoiterPoint: Boolean
   private final var loiterDragOffX: Double
   private final var loiterDragOffY: Double
   private final var loiterDragNewX: Double
   private final var loiterDragNewZ: Double
   private final var loiterDragExpireTime: Long
   private final var dragOffsetX: Double
   private final var dragOffsetY: Double
   private final var connectionMode: Boolean
   private final var connectingFrom: MapMarker?
   private final var ctxLinePair: Pair<MapMarker, MapMarker>?
   private final var ctxLineMenuX: Int
   private final var ctxLineMenuY: Int
   private final var hoveredLine: Pair<MapMarker, MapMarker>?
   private final var hoveredMarker: MapMarker?
   private final var hoveredLoiterPoint: Boolean
   private final var hoveredSelBox: com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox?
   private final var hoveredEntityLines: List<Component>?
   private final var hoveredEntityTipX: Int
   private final var hoveredEntityTipY: Int
   private final val entityRenderList: MutableList<EntityRenderEntry> = ArrayList() as java.util.List
   private final val syncedPlayerHitEntries: MutableList<Triple<ClientSyncedPlayer, Float, Float>> = ArrayList() as java.util.List
   private final var entityMenuVisible: Boolean
   private final var entityMenuTarget: Entity?
   private final var syncedMenuTarget: ClientSyncedPlayer?
   private final var entityMenuX: Int
   private final var entityMenuY: Int
   private final var selectionDragging: Boolean
   private final var selDragStartX: Float
   private final var selDragStartY: Float
   private final var selDragEndX: Float
   private final var selDragEndY: Float
   private final var selMenuVisible: Boolean
   private final var selMenuTargetBox: com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox?
   private final var selMenuX: Int
   private final var selMenuY: Int
   private final var selMenuConfirmClear: Boolean
   private final val entityRenderer: MapEntityRenderer = MapEntityRenderer()
   private final val attackHandler: AttackModeHandler = AttackModeHandler()
   private final lateinit var contextMenu: MapContextMenu
   private final var markersLoaded: Boolean
   private final val centerBtn: Button
   private final var followPlayer: Boolean
   private final var lastFollowState: Boolean
   private final val followIconNormal: MutableComponent
   private final val followIconActive: MutableComponent
   private final val followBtn: Button

   public open fun removed() {
      super.removed()
      savedFollowPlayer = this.followPlayer
      if (!this.followPlayer) {
         savedViewX = this.viewBlockX
         savedViewZ = this.viewBlockZ
         savedZoom = this.zoom
      }

      TacticalMapCache.INSTANCE.flushPendingDiskWrites()
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   private fun toggleFollow() {
      this.followPlayer = !this.followPlayer
      savedFollowPlayer = this.followPlayer
      if (this.followPlayer) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 == null) {
            return
         }

         this.viewBlockX = var10000.getX()
         this.viewBlockZ = var10000.getZ()
      }
   }

   protected open fun init() {
      if (savedZoom > 0.0) {
         this.zoom = savedZoom
         this.viewBlockX = savedViewX
         this.viewBlockZ = savedViewZ
      } else {
         this.zoom = (DisplayConfig.TACTICAL_MAP_ZOOM.get() as java.lang.Number).doubleValue()
      }

      this.followPlayer = savedFollowPlayer
      this.contextMenu = MapContextMenu()
      var var10000: MapContextMenu = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      var10000.onMarkerCreated = { it: MapMarker ->
         `this$0`.markers.add(it)
         `this$0`.saveMarker(it)
         Unit.INSTANCE
      }
      var10000 = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      var10000.onMarkerEdited = { edited: MapMarker ->
         var `index$iv`: Int = 0
         val var6: java.util.Iterator = `this$0`.markers.iterator()

         var var10000: Int
         while (true) {
            if (!var6.hasNext()) {
               var10000 = -1
               break
            }

            if ((var6.next() as MapMarker).id == edited.id) {
               var10000 = `index$iv`
               break
            }

            `index$iv`++
         }

         if (var10000 >= 0) {
            val var10: MapMarker = MapMarker(edited.id, edited.name, edited.x, edited.y, edited.z, edited.colorIndex)
            `this$0`.markers.set(var10000, var10)
            `this$0`.saveMarker(var10)
         }

         Unit.INSTANCE
      }
      var10000 = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      var10000.onMarkerDelete = { marker: MapMarker ->
         var var10000: java.util.Set = `this$0`.connections.get(marker.id)
         if (var10000 == null) {
            var10000 = SetsKt.emptySet()
         }

         for (otherId in var10000) {
            val otherConns: java.util.Set = `this$0`.connections.get(otherId)
            if (otherConns != null && otherConns.remove(marker.id)) {
               val var8: java.util.Iterator = `this$0`.markers.iterator()

               while (true) {
                  if (!var8.hasNext()) {
                     var12 = null
                     break
                  }

                  val var9: Any = var8.next()
                  if ((var9 as MapMarker).id == otherId) {
                     var12 = var9
                     break
                  }
               }

               val otherMarker: MapMarker = var12 as MapMarker
               if (var12 as MapMarker != null) {
                  `this$0`.saveMarker(otherMarker)
               }
            }
         }

         `this$0`.connections.remove(marker.id)
         `this$0`.markers.remove(marker)
         `this$0`.deleteMarkerFile(marker)
         Unit.INSTANCE
      }
      var10000 = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      var10000.onConnectRequested = { marker: MapMarker ->
         `this$0`.connectionMode = true
         `this$0`.connectingFrom = marker
         Unit.INSTANCE
      }
      var10000 = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      var10000.onLoiterPointEdit = { 
         val var10000: LocalPlayer = localPlayer
         val var2: Entity = if (var10000 != null) var10000.getVehicle() else null
         val vehicle: VehicleEntity = var2 as? VehicleEntity
         if ((var2 as? VehicleEntity) != null) {
            val var3: Minecraft = `this$0`.minecraft
            var3.setScreen(LoiterConfigScreen(vehicle))
         }

         Unit.INSTANCE
      }
      var10000 = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      var10000.onLoiterPointDelete = { 
         val var10000: LocalPlayer = localPlayer
         val var1: Entity = if (var10000 != null) var10000.getVehicle() else null
         val vehicle: VehicleEntity = var1 as? VehicleEntity
         if ((var1 as? VehicleEntity) != null) {
            MinecraftUtil.sendPacketToServer(
               LoiterConfigMessage(
                  (float)vehicle.loiterCenterX, (float)vehicle.loiterCenterY, (float)vehicle.loiterCenterZ, (float)vehicle.loiterRadius, false, false
               )
            )
         }

         Unit.INSTANCE
      }
      this.lastFollowState = this.followPlayer
      this.followBtn.setMessage(if (this.followPlayer) this.followIconActive as Component else this.followIconNormal as Component)
      val player: LocalPlayer = localPlayer
      if (player != null && (savedZoom <= 0.0 || this.followPlayer)) {
         this.viewBlockX = player.getX()
         this.viewBlockZ = player.getZ()
      }

      this.addRenderableWidget(this.centerBtn as GuiEventListener)
      this.addRenderableWidget(this.followBtn as GuiEventListener)
      this.attackHandler.onFireMissile = { wx: Int, wy: Int, wz: Int, name: java.lang.String ->
         `this$0`.fireMissileAt(wx, wy, wz)
         Unit.INSTANCE
      }
      this.attackHandler.onGetAmmo = { name: java.lang.String ->
         MissileWeaponHelper.INSTANCE.queryWeaponAmmo(name, `this$0`.getSelectedVehicles())
      }
   }

   private fun loadMarkers() {
      val var10000: MarkerPersistence = MarkerPersistence.INSTANCE
      val var10001: Minecraft = this.minecraft
      var10000.loadMarkers(var10001, this.markers, this.connections)
   }

   private fun saveMarker(marker: MapMarker) {
      val var10000: MarkerPersistence = MarkerPersistence.INSTANCE
      val var10001: Minecraft = this.minecraft
      var10000.saveMarker(var10001, marker, this.connections)
   }

   private fun deleteMarkerFile(marker: MapMarker) {
      val var10000: MarkerPersistence = MarkerPersistence.INSTANCE
      val var10001: Minecraft = this.minecraft
      var10000.deleteMarkerFile(var10001, marker)
   }

   private fun centerOnPlayer() {
      this.followPlayer = false
      savedFollowPlayer = false
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         this.viewBlockX = var10000.getX()
         this.viewBlockZ = var10000.getZ()
         this.zoom = 10.0
      }
   }

   public open fun tick() {
      if (this.contextMenu != null) {
         var var10000: MapContextMenu = this.contextMenu
         if (this.contextMenu == null) {
            Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
            var10000 = null
         }

         var10000.editBoxTick()
      }

      val var27: LocalPlayer = localPlayer
      if (var27 != null) {
         val level: Level = var27.level()
         TacticalMapCache.INSTANCE.processPendingChunks(this.viewBlockX, this.viewBlockZ, 512)
         val var28: TacticalMapCache = TacticalMapCache.INSTANCE
         var28.processChunkUpdates(level, this.viewBlockX, this.viewBlockZ)
         TacticalMapCache.INSTANCE.periodicRescan(level, this.viewBlockX, this.viewBlockZ)
         TacticalMapCache.INSTANCE.uploadDirtyTextures()
         TacticalMapCache.INSTANCE.flushPendingDiskWritesIfNeeded()
         if (!this.markersLoaded) {
            this.loadMarkers()
            this.markersLoaded = true
         }

         if (this.attackHandler.mode === AttackModeHandler.Mode.DIRECT && this.attackHandler.weaponName != null) {
            this.attackHandler.directAmmo = this.currentAttackAmmo()
         }

         if (this.attackHandler.mode === AttackModeHandler.Mode.BOMBARDMENT && this.attackHandler.weaponName != null) {
            this.attackHandler.bombardmentAmmo = this.currentAttackAmmo()
         }

         var var29: MapContextMenu = this.contextMenu
         if (this.contextMenu == null) {
            Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
            var29 = null
         }

         if (var29.missileSubMenuVisible) {
            var var30: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var30 = null
            }

            if (!var30.missileWeapons.isEmpty()) {
               val vehicles: java.util.List = this.getSelectedVehicles()
               if (!vehicles.isEmpty()) {
                  var var31: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var31 = null
                  }

                  var var10001: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var10001 = null
                  }

                  val `$this$map$iv`: java.lang.Iterable = var10001.missileWeapons
                  val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

                  for (`item$iv$iv` in `$this$map$iv`) {
                     val entry: MapContextMenu.MissileWeaponEntry = `item$iv$iv` as MapContextMenu.MissileWeaponEntry
                     val totalAmmo: Int = MissileWeaponHelper.INSTANCE
                        .queryWeaponAmmo((`item$iv$iv` as MapContextMenu.MissileWeaponEntry).weaponName, vehicles)

                     run label139@{
                        for (v in vehicles) {
                           val var32: GunData = v.gunDataMap.get(entry.weaponName)
                           val var24: java.lang.String = if (var32 != null) var32.get(GunProp.NAME) else null
                           if (var24 != null) {
                              var33 = var24
                              return@label139
                           }
                        }

                        var33 = null
                     }

                     if (var33 == null) {
                        var33 = entry.weaponName
                     }

                     val rawName: java.lang.String = var33

                     var ammoStr: java.lang.String
                     try {
                        ammoStr = Component.translatable(rawName).getString()
                     } catch (var22: Exception) {
                        ammoStr = var33
                     }

                     val var26: java.lang.String = "×$totalAmmo"
                     val var23: java.lang.String = if (StringsKt.contains$default(ammoStr, "%1$s", false, 2, null))
                        StringsKt.replace$default(ammoStr, "%1$s", var26, false, 4, null)
                        else
                        ammoStr
                        `destination$iv$iv`.add(MapContextMenu.MissileWeaponEntry.copy$default(entry, null, var23, totalAmmo, 1, null))
                  }

                  var31.missileWeapons = `destination$iv$iv` as java.util.List
               }
            }
         }

         this.attackHandler.tick()
         if (this.followPlayer) {
            this.viewBlockX = var27.getX()
            this.viewBlockZ = var27.getZ()
         }
      }
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         this.recomputeLayout()
         this.renderPanelBg(pGuiGraphics)
         pGuiGraphics.enableScissor(this.mapLeft, this.mapTop, this.mapLeft + this.mapAreaW, this.mapTop + this.mapAreaH)
         pGuiGraphics.fill(this.mapLeft, this.mapTop, this.mapLeft + this.mapAreaW, this.mapTop + this.mapAreaH, -15659483)
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.defaultBlendFunc()
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
         this.renderMapTiles(pGuiGraphics)
         this.renderGridLines(pGuiGraphics)
         this.renderSelectionBox(pGuiGraphics)
         this.renderFriendlyMarkers(pGuiGraphics, var10000 as Player, pPartialTick, pMouseX, pMouseY)
         this.renderConnectionLines(pGuiGraphics, pMouseX, pMouseY)
         if (this.connectionMode && this.connectingFrom != null && this.isMouseInPanel((double)pMouseX, (double)pMouseY)) {
            this.renderConnectionPreview(pGuiGraphics, pMouseX, pMouseY)
         }

         this.renderPositionMarkers(pGuiGraphics)
         if (this.attackHandler.mode === AttackModeHandler.Mode.QUEUE) {
            this.renderQueueTargets(pGuiGraphics, var10000 as Player)
         }

         if (this.attackHandler.mode === AttackModeHandler.Mode.BOMBARDMENT) {
            this.attackHandler.renderBombardmentBoxHighlight(pGuiGraphics, this.viewBlockX, this.viewBlockZ, this.mapCenterX, this.mapCenterY, this.zoom)
         }

         this.renderPlayerMarker(pGuiGraphics, var10000 as Player)
         RenderSystem.depthMask(true)
         RenderSystem.defaultBlendFunc()
         RenderSystem.enableDepthTest()
         RenderSystem.disableBlend()
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         pGuiGraphics.disableScissor()
         if (this.hoveredEntityLines != null) {
            pGuiGraphics.renderTooltip(this.font, this.hoveredEntityLines, Optional.empty(), this.hoveredEntityTipX, this.hoveredEntityTipY)
         }

         this.renderPlayerOffscreenIndicator(pGuiGraphics, var10000 as Player)
         this.renderMapBorder(pGuiGraphics)
         this.renderCompassRose(pGuiGraphics)
         this.renderHudText(pGuiGraphics, var10000 as Player, pMouseX, pMouseY)
         if (this.attackHandler.mode === AttackModeHandler.Mode.BOMBARDMENT) {
            this.attackHandler.hoveredBombardBox = this.hitTestSelectionBox((double)pMouseX, (double)pMouseY)
         }

         if (this.attackHandler.mode === AttackModeHandler.Mode.DIRECT || this.attackHandler.mode === AttackModeHandler.Mode.BOMBARDMENT) {
            this.renderAttackCursor(pGuiGraphics, pMouseX, pMouseY)
         }

         if (this.attackHandler.queueMenuVisible) {
            this.renderQueueMenu(pGuiGraphics, pMouseX, pMouseY)
         }

         var var14: MapContextMenu = this.contextMenu
         if (this.contextMenu == null) {
            Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
            var14 = null
         }

         if (!var14.ctxMenuVisible) {
            var var15: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var15 = null
            }

            if (!var15.editPanelVisible) {
               val font: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
               val ph: MapMarker = this.draggingMarker
               if (this.draggingMarker != null) {
                  pGuiGraphics.renderTooltip(
                     this.font,
                     CollectionsKt.listOf(Component.literal("${this.draggingMarker.x}, ${ph.y}, ${ph.z}").withStyle(ChatFormatting.YELLOW)),
                     Optional.empty(),
                     pMouseX,
                     pMouseY
                  )
               } else {
                  var var16: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var16 = null
                  }

                  val hm: MapMarker = var16.hitTestMarker(
                     this.markers, (double)pMouseX, (double)pMouseY, this.viewBlockX, this.viewBlockZ, font, this.mapCenterX, this.mapCenterY
                  )
                  this.hoveredMarker = hm
                  this.hoveredLoiterPoint = this.hitTestLoiterPoint((double)pMouseX, (double)pMouseY)
                  this.hoveredSelBox = this.hitTestSelectionBox((double)pMouseX, (double)pMouseY)
                  this.attackHandler.hoveredBombardBox = this.hoveredSelBox
                  if (hm != null) {
                     pGuiGraphics.renderTooltip(
                        this.font,
                        CollectionsKt.listOf(Component.literal("${hm.x}, ${hm.y}, ${hm.z}").withStyle(ChatFormatting.GRAY)),
                        Optional.empty(),
                        pMouseX,
                        pMouseY
                     )
                  }
               }
            }
         }

         if (this.ctxLinePair != null) {
            val var11: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.disconnect").getString()
            pGuiGraphics.fill(this.ctxLineMenuX, this.ctxLineMenuY, this.ctxLineMenuX + this.font.width(var11) + 8, this.ctxLineMenuY + 14, -299226582)
            pGuiGraphics.drawString(this.font, var11, this.ctxLineMenuX + 4, this.ctxLineMenuY + 3, -43691, false)
         }

         if (this.entityMenuVisible && (this.entityMenuTarget != null || this.syncedMenuTarget != null)) {
            val var10002: Font = this.font
            this.renderEntityContextMenu(pGuiGraphics, var10002, pMouseX, pMouseY)
         }

         if (this.selMenuVisible) {
            val var19: Font = this.font
            this.renderSelContextMenu(pGuiGraphics, var19, pMouseX, pMouseY)
         }

         var var17: MapContextMenu = this.contextMenu
         if (this.contextMenu == null) {
            Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
            var17 = null
         }

         val var20: Font = this.font
         var17.render(pGuiGraphics, var20, pMouseX, pMouseY, this.width, this.height)
         if (this.followPlayer != this.lastFollowState) {
            this.lastFollowState = this.followPlayer
            this.followBtn.setMessage(if (this.followPlayer) this.followIconActive as Component else this.followIconNormal as Component)
         }

         super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
         this.centerBtn.setFocused(false)
         this.followBtn.setFocused(false)
         val var18: Minecraft = this.minecraft
         val var12: Font = var18.font
         if (this.centerBtn.isMouseOver((double)pMouseX, (double)pMouseY)) {
            pGuiGraphics.renderTooltip(
               var12, CollectionsKt.listOf(Component.translatable("context.superbwarfare.tactical_map.center_tooltip")), Optional.empty(), pMouseX, pMouseY
            )
         }

         if (this.followBtn.isMouseOver((double)pMouseX, (double)pMouseY)) {
            pGuiGraphics.renderTooltip(
               var12, CollectionsKt.listOf(Component.translatable("context.superbwarfare.tactical_map.follow_tooltip")), Optional.empty(), pMouseX, pMouseY
            )
         }
      }
   }

   private fun renderPositionMarkers(guiGraphics: GuiGraphics) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
      val var10000: Minecraft = this.minecraft
      val font: Font = var10000.font

      for (marker in this.markers) {
         val var7: MapContextMenu.Companion = MapContextMenu.Companion
         var7.renderMarker(
            guiGraphics,
            font,
            marker,
            this.viewBlockX,
            this.viewBlockZ,
            scale,
            this.mapCenterX,
            this.mapCenterY,
            this.mapLeft,
            this.mapTop,
            this.mapAreaW,
            this.mapAreaH,
            POSITION_MARKER,
            marker == this.draggingMarker
         )
      }
   }

   private fun getValidConnections(): Set<Pair<MapMarker, MapMarker>> {
      val result: java.util.Set = LinkedHashSet()

      for (a in this.markers) {
         var var10000: java.util.Set = this.connections.get(a.id)
         if (var10000 != null) {
            for (bId in var10000) {
               val var10: java.util.Iterator = this.markers.iterator()

               while (true) {
                  if (!var10.hasNext()) {
                     var14 = null
                     break
                  }

                  val var11: Any = var10.next()
                  if ((var11 as MapMarker).id == bId) {
                     var14 = var11
                     break
                  }
               }

               val var15: MapMarker = var14 as MapMarker
               if (var14 as MapMarker != null) {
                  var10000 = this.connections.get(bId)
                  if (var10000 != null && var10000.contains(a.id) && a.id.compareTo(bId) < 0) {
                     result.add(TuplesKt.to(a, var15))
                  }
               }
            }
         }
      }

      return result
   }

   private fun renderConnectionLines(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
      val var10000: Minecraft = this.minecraft
      val font: Font = var10000.font
      val color: Int = -1
      this.hoveredLine = null
      val clipL: Float = this.mapLeft
      val clipR: Float = this.mapLeft + this.mapAreaW
      val clipT: Float = this.mapTop
      val clipB: Float = this.mapTop + this.mapAreaH

      for (var13 in this.getValidConnections()) {
         val a: MapMarker = var13.component1() as MapMarker
         val b: MapMarker = var13.component2() as MapMarker
         val ax: Float = (float)(this.mapCenterX + (a.x - this.viewBlockX) * scale)
         val ay: Float = (float)(this.mapCenterY + (a.z - this.viewBlockZ) * scale)
         val bx: Float = (float)(this.mapCenterX + (b.x - this.viewBlockX) * scale)
         val by: Float = (float)(this.mapCenterY + (b.z - this.viewBlockZ) * scale)
         if ((!(ax < clipL) || !(bx < clipL)) && (!(ax > clipR) || !(bx > clipR)) && (!(ay < clipT) || !(by < clipT)) && (!(ay > clipB) || !(by > clipB))) {
            val isHovered: Boolean = this.hoveredMarker == null
               && this.hitTestLine((double)mouseX, (double)mouseY, (double)ax, (double)ay, (double)bx, (double)by)
               if (isHovered) {
               this.hoveredLine = TuplesKt.to(a, b)
            }

            val lineColor: Int = if (isHovered) -1 else -855660032
            val mx: Float = (ax + bx) / 2.0F
            val my: Float = (ay + by) / 2.0F
            val len: Float = (float)Math.sqrt((double)(bx - ax) * (double)(bx - ax) + (double)(by - ay) * (double)(by - ay))
            val angle: Double = Math.atan2((double)(by - ay), (double)(bx - ax))
            val pose: PoseStack = guiGraphics.pose()
            pose.pushPose()
            pose.translate(mx, my, 0.0F)
            pose.rotateAround(Axis.ZP.rotationDegrees((float)Math.toDegrees(angle)), 0.0F, 0.0F, 0.0F)
            guiGraphics.fill((int)(-len / 2.0F), 0, (int)(len / 2.0F), 1, lineColor)
            pose.popPose()
            val label: java.lang.String = "${(int)Math.sqrt((double)(a.x - b.x) * (double)(a.x - b.x) + (double)((a.z - b.z) * (a.z - b.z)))}m"
            val drawAngle: Double = if (!(angle > Math.PI / 2) && !(angle < -Math.PI / 2)) angle else angle + Math.PI
            val perpUp: Float = font.lineHeight / 2.0F + 2.0F
            pose.pushPose()
            pose.translate((float)((double)mx + Math.sin(angle) * (double)perpUp), (float)((double)my - Math.cos(angle) * (double)perpUp), 0.0F)
            pose.rotateAround(Axis.ZP.rotationDegrees((float)Math.toDegrees(drawAngle)), 0.0F, 0.0F, 0.0F)
            guiGraphics.drawString(font, label, -font.width(label) / 2, -font.lineHeight / 2, color, false)
            pose.popPose()
         }
      }
   }

   private fun renderConnectionPreview(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
      if (this.connectingFrom != null) {
         val src: MapMarker = this.connectingFrom
         val sx: Double = this.mapCenterX + (this.connectingFrom.x - this.viewBlockX) * scale
         val sy: Double = this.mapCenterY + (src.z - this.viewBlockZ) * scale
         val mx: Double = mouseX
         val my: Double = mouseY
         val dx: Double = mx - sx
         val dy: Double = my - sy
         if (!((float)Math.sqrt(dx * dx + (my - sy) * (my - sy)) < 2.0F)) {
            val angle: Double = Math.atan2(dy, dx)
            val midX: Float = (float)((sx + mx) / 2.0F)
            val midY: Float = (float)((sy + my) / 2.0F)
            val dashColor: Int = -1426085376
            val range: Pair = MapEntityRenderer.Companion
               .clipDashRange((float)sx, (float)sy, (float)mx, (float)my, this.mapLeft, this.mapTop, this.mapAreaW, this.mapAreaH)
               if (range != null) {
               val worldMX: PoseStack = guiGraphics.pose()
               worldMX.pushPose()
               worldMX.translate(midX, midY, 0.0F)
               worldMX.rotateAround(Axis.ZP.rotationDegrees((float)Math.toDegrees(angle)), 0.0F, 0.0F, 0.0F)

               // $VF: Unable to resugar Kotlin loop from Java for loop
               var x: Int = (range.getFirst() as java.lang.Number).intValue()
               while (true) {
                  if (x < (range.getSecond() as java.lang.Number).intValue()) break
                  guiGraphics.fill(x, 0, x + 1, 1, dashColor)

                  x += 2
               }

               worldMX.popPose()
            }

            val var34: Double = this.viewBlockX + (mouseX - this.mapCenterX) / scale
            val worldMZ: Double = this.viewBlockZ + (mouseY - this.mapCenterY) / scale
            val realDist: Double = Math.sqrt(((double)src.x - var34) * ((double)src.x - var34) + ((double)src.z - worldMZ) * ((double)src.z - worldMZ))
            val var10000: Minecraft = this.minecraft
            guiGraphics.drawString(var10000.font, "${(int)realDist}m", mouseX + 10, mouseY + 6, -22016, true)
         }
      }
   }

   private fun hitTestLine(mx: Double, my: Double, x1: Double, y1: Double, x2: Double, y2: Double): Boolean {
      val dx: Double = x2 - x1
      val dy: Double = y2 - y1
      val lenSq: Double = dx * dx + (y2 - y1) * (y2 - y1)
      if (dx * dx + (y2 - y1) * (y2 - y1) == 0.0) {
         return false
      } else {
         val var25: Double = RangesKt.coerceIn(((mx - x1) * dx + (my - y1) * dy) / lenSq, 0.0, 1.0)
         return Math.hypot(mx - (x1 + var25 * dx), my - (y1 + var25 * dy)) <= 5.0
      }
   }

   private fun recomputeLayout() {
      this.panelWidth = (int)(this.width * 0.55)
      this.panelHeight = (int)(this.height * 0.85)
      this.panelX = this.width - this.panelWidth - 8
      this.panelY = 8
      this.mapAreaW = this.panelWidth - 20
      this.mapAreaH = this.panelHeight - 48
      this.mapLeft = this.panelX + 10
      this.mapTop = this.panelY + 10
      this.mapCenterX = this.panelX + this.panelWidth / 2.0F
      this.mapCenterY = this.panelY + 10 + this.mapAreaH / 2.0F
      this.centerBtn.setX(this.mapLeft)
      this.centerBtn.setY(this.mapTop + this.mapAreaH + 14)
      this.followBtn.setX(this.mapLeft + 22)
      this.followBtn.setY(this.mapTop + this.mapAreaH + 14)
   }

   private fun renderPanelBg(guiGraphics: GuiGraphics) {
      guiGraphics.fill(this.panelX, this.panelY, this.panelX + this.panelWidth, this.panelY + this.panelHeight, -11579569)
      guiGraphics.fill(this.panelX, this.panelY, this.panelX + this.panelWidth, this.panelY + 1, -872415232)
      guiGraphics.fill(this.panelX, this.panelY + this.panelHeight - 1, this.panelX + this.panelWidth, this.panelY + this.panelHeight, -872415232)
      guiGraphics.fill(this.panelX, this.panelY, this.panelX + 1, this.panelY + this.panelHeight, -872415232)
      guiGraphics.fill(this.panelX + this.panelWidth - 1, this.panelY, this.panelX + this.panelWidth, this.panelY + this.panelHeight, -872415232)
   }

   private fun renderMapBorder(guiGraphics: GuiGraphics) {
      guiGraphics.fill(this.mapLeft - 1, this.mapTop - 1, this.mapLeft + this.mapAreaW + 1, this.mapTop, -16777216)
      guiGraphics.fill(this.mapLeft - 1, this.mapTop + this.mapAreaH, this.mapLeft + this.mapAreaW + 1, this.mapTop + this.mapAreaH + 1, -16777216)
      guiGraphics.fill(this.mapLeft - 1, this.mapTop - 1, this.mapLeft, this.mapTop + this.mapAreaH + 1, -16777216)
      guiGraphics.fill(this.mapLeft + this.mapAreaW, this.mapTop - 1, this.mapLeft + this.mapAreaW + 1, this.mapTop + this.mapAreaH + 1, -16777216)
   }

   private fun renderMapTiles(guiGraphics: GuiGraphics) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
      val visibleBlocksX: Int = (int)(this.mapAreaW / scale)
      val visibleBlocksZ: Int = (int)(this.mapAreaH / scale)
      val radius: Int = RangesKt.coerceAtLeast((int)((double)visibleBlocksX / 2.0 * 1.5), 256)
      val factor: Int = TacticalMapCache.INSTANCE.computeLodMergeFactor(this.zoom)
      val originScreenX: Double = this.mapCenterX - this.viewBlockX * scale
      val originScreenZ: Double = this.mapCenterY - this.viewBlockZ * scale
      val pose: PoseStack = guiGraphics.pose()
      pose.pushPose()
      pose.translate((float)originScreenX, (float)originScreenZ, 0.0F)
      pose.scale((float)scale, (float)scale, 1.0F)
      if (factor == 1) {
         for (tile in TacticalMapCache.INSTANCE.getVisibleTiles((int)this.viewBlockX, (int)this.viewBlockZ, radius)) {
            val var10000: ResourceLocation = TacticalMapCache.INSTANCE.getTileTexture(tile.rx, tile.rz)
            if (var10000 != null) {
               val texLoc: Int = tile.rx * 256
               val wx: Int = tile.rz * 256
               if (!(texLoc + 256 < this.viewBlockX - visibleBlocksX / 2.0 - 256)
                  && !(texLoc > this.viewBlockX + visibleBlocksX / 2.0 + 256)
                  && !(wx + 256 < this.viewBlockZ - visibleBlocksZ / 2.0 - 256)
                  && !(wx > this.viewBlockZ + visibleBlocksZ / 2.0 + 256)) {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
                  guiGraphics.blit(var10000, texLoc, wx, 256, 256, 0.0F, 0.0F, 256, 256, 256, 256)
               }
            }
         }
      } else {
         val var30: Int = 256 * factor

         for (var33 in TacticalMapCache.INSTANCE
            .getVisibleLodTiles((int)this.viewBlockX, (int)this.viewBlockZ, RangesKt.coerceAtLeast(radius, 256 * factor), factor)) {
            val var34: ResourceLocation = TacticalMapCache.INSTANCE.getLodTileTexture(var33.factor, var33.rx, var33.rz)
            val var35: Int = var33.rx * var30
            val var36: Int = var33.rz * var30
            if (!(var35 + var30 < this.viewBlockX - visibleBlocksX / 2.0 - var30)
               && !(var35 > this.viewBlockX + visibleBlocksX / 2.0 + var30)
               && !(var36 + var30 < this.viewBlockZ - visibleBlocksZ / 2.0 - var30)
               && !(var36 > this.viewBlockZ + visibleBlocksZ / 2.0 + var30)) {
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               guiGraphics.blit(var34, var35, var36, var30, var30, 0.0F, 0.0F, 256, 256, 256, 256)
            }
         }
      }

      pose.popPose()
   }

   private fun renderGridLines(guiGraphics: GuiGraphics) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
      val gridBlockInterval: Int = this.getGridInterval()
      val gridPixelInterval: Float = (float)(gridBlockInterval * scale)
      if (!((float)(gridBlockInterval * scale) < 8.0F)) {
         val originBlockX: Int = (int)(this.viewBlockX / gridBlockInterval) * gridBlockInterval
         val originBlockZ: Int = (int)(this.viewBlockZ / gridBlockInterval) * gridBlockInterval
         val lineColor: Int = -872354304
         val labelColor: Int = -1
         val var10000: Minecraft = this.minecraft
         val font: Font = var10000.font
         val originScreenX: Double = this.mapCenterX - this.viewBlockX * scale
         val originScreenZ: Double = this.mapCenterY - this.viewBlockZ * scale
         var blockX: Int = originBlockX - gridBlockInterval * ((int)(this.mapAreaW / gridPixelInterval) + 2)

         while (true) {
            val blockZ: Double = originScreenX + blockX * scale
            if (originScreenX + blockX * scale > this.mapLeft + this.mapAreaW) {
               var var26: Int = originBlockZ - gridBlockInterval * ((int)(this.mapAreaH / gridPixelInterval) + 2)

               while (true) {
                  val chunkColor: Double = originScreenZ + var26 * scale
                  if (originScreenZ + var26 * scale > this.mapTop + this.mapAreaH) {
                     if (this.zoom > 15.0) {
                        val var27: Int = 855698944
                        val var28: Int = 16
                        val var30: Int = (int)(this.viewBlockX / 16) * 16
                        val var33: Int = (int)(this.viewBlockZ / 16) * 16
                        var var35: Int = var30 - 16 * ((int)(this.mapAreaW / (16 * scale)) + 2)

                        while (true) {
                           val screenXfx: Double = originScreenX + var35 * scale
                           if (originScreenX + var35 * scale > this.mapLeft + this.mapAreaW) {
                              var var36: Int = var33 - var28 * ((int)(this.mapAreaH / (var28 * scale)) + 2)

                              while (true) {
                                 val screenZfx: Double = originScreenZ + var36 * scale
                                 if (originScreenZ + var36 * scale > this.mapTop + this.mapAreaH) {
                                    return
                                 }

                                 if (screenZfx >= this.mapTop) {
                                    val pose: PoseStack = guiGraphics.pose()
                                    pose.pushPose()
                                    pose.translate(0.0F, (float)screenZfx, 0.0F)
                                    guiGraphics.fill(this.mapLeft, 0, this.mapLeft + this.mapAreaW, 1, var27)
                                    pose.popPose()
                                 }

                                 var36 += var28
                              }
                           }

                           if (screenXfx >= this.mapLeft) {
                              val pose: PoseStack = guiGraphics.pose()
                              pose.pushPose()
                              pose.translate((float)screenXfx, 0.0F, 0.0F)
                              guiGraphics.fill(0, this.mapTop, 1, this.mapTop + this.mapAreaH, var27)
                              pose.popPose()
                           }

                           var35 += var28
                        }
                     }

                     return
                  }

                  if (chunkColor >= this.mapTop) {
                     val var29: PoseStack = guiGraphics.pose()
                     var29.pushPose()
                     var29.translate(0.0F, (float)chunkColor, 0.0F)
                     guiGraphics.fill(this.mapLeft, 0, this.mapLeft + this.mapAreaW, 1, lineColor)
                     if (chunkColor - 10 > this.mapTop) {
                        val var34: Array<Any> = arrayOf(var26)
                        val var37: java.lang.String = java.lang.String.format("%,d", Arrays.copyOf(var34, var34.length))
                        guiGraphics.drawString(font, var37, this.mapLeft + 2, -10, labelColor, true)
                     }

                     var29.popPose()
                  }

                  var26 += gridBlockInterval
               }
            }

            if (blockZ >= this.mapLeft) {
               val chunkInterval: PoseStack = guiGraphics.pose()
               chunkInterval.pushPose()
               chunkInterval.translate((float)blockZ, 0.0F, 0.0F)
               guiGraphics.fill(0, this.mapTop, 1, this.mapTop + this.mapAreaH, lineColor)
               if (blockZ + 22 < this.mapLeft + this.mapAreaW) {
                  val var31: Array<Any> = arrayOf(blockX)
                  val var10002: java.lang.String = java.lang.String.format("%,d", Arrays.copyOf(var31, var31.length))
                  guiGraphics.drawString(font, var10002, 2, this.mapTop + 2, labelColor, true)
               }

               chunkInterval.popPose()
            }

            blockX += gridBlockInterval
         }
      }
   }

   private fun getGridInterval(): Int {
      return if (this.zoom > 2.0)
         100
         else
         (
            if (this.zoom > 1.0)
               200
               else
               (if (this.zoom >= 0.75) 250 else (if (this.zoom >= 0.5) 500 else (if (this.zoom >= 0.25) 1000 else (if (this.zoom >= 0.15) 2500 else 5000))))
         )
      }

   private fun gridLabel(): String {
      return if (this.zoom > 2.0)
         "100m"
         else
         (
            if (this.zoom > 1.0)
               "200m"
               else
               (
                  if (this.zoom >= 0.5)
                     "250m"
                     else
                     (if (this.zoom >= 0.3) "500m" else (if (this.zoom >= 0.2) "1km" else (if (this.zoom >= 0.15) "2km" else "5km")))
               )
         )
      }

   private fun renderFriendlyMarkers(guiGraphics: GuiGraphics, player: Player, pPartialTick: Float, mouseX: Int, mouseY: Int) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
      val level: Level = player.level()
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
      var var10000: MapEntityRenderer = this.entityRenderer
      var10000.renderRadars(level, scale, guiGraphics, this.mapCenterX, this.mapCenterY, this.viewBlockX, this.viewBlockZ)
      this.entityRenderList.clear()
      this.syncedPlayerHitEntries.clear()
      this.hoveredEntityLines = null
      val useDragPt: Boolean = this.draggingLoiterPoint || System.currentTimeMillis() < this.loiterDragExpireTime
      var ownVehicle: java.lang.Iterable = CollectionsKt.plus(
         CollectionsKt.toList(SeekTool.Builder(player as Entity, false, 2, null).friendly().notPlayer().build()),
         ClientSyncedEntityHandler.getSyncedFriendlyEntities(level)
      )
      var `$i$f$none`: HashSet = HashSet()
      val `list$iv`: ArrayList = ArrayList()

      for (it in ownVehicle) {
         if (`$i$f$none`.add((it as Entity).getId())) {
            `list$iv`.add(it)
         }
      }

      ownVehicle = `list$iv`
      val var21: MapEntityRenderer = this.entityRenderer
      var var47: java.util.Collection = ArrayList()

      for (var69 in ownVehicle) {
         if ((var69 as Entity).getVehicle() == null) {
            var47.add(var69)
         }
      }

      var21.renderEntityBatch(
         guiGraphics,
         var47 as MutableList<Entity>,
         level,
         -8388691,
         "context.superbwarfare.tactical_map.relation.friendly",
         this.viewBlockX,
         this.viewBlockZ,
         this.mapCenterX,
         this.mapCenterY,
         this.mapLeft,
         this.mapTop,
         this.mapAreaW,
         this.mapAreaH,
         scale,
         pPartialTick,
         mouseX,
         mouseY,
         selectedEntities,
         this.entityRenderList,
         { lines: java.util.List, x: Int, y: Int ->
            `this$0`.hoveredEntityLines = lines
            `this$0`.hoveredEntityTipX = x
            `this$0`.hoveredEntityTipY = y
            Unit.INSTANCE
         },
         useDragPt,
         this.loiterDragNewX,
         this.loiterDragNewZ,
         this.loiterDragExpireTime
      )
      var10000 = this.entityRenderer
      ownVehicle = ClientSyncedEntityHandler.getSyncedNeutralEntities(level)
      var47 = ArrayList()

      for (var70 in ownVehicle) {
         if ((var70 as Entity).getVehicle() == null) {
            var47.add(var70)
         }
      }

      ownVehicle = var47 as java.util.List
      `$i$f$none` = HashSet()
      var47 = ArrayList()

      for (var63 in ownVehicle) {
         if (`$i$f$none`.add((var63 as Entity).getId())) {
            var47.add(var63)
         }
      }

      var10000.renderEntityBatch(
         guiGraphics,
         var47 as MutableList<Entity>,
         level,
         -5592406,
         "context.superbwarfare.tactical_map.relation.neutral",
         this.viewBlockX,
         this.viewBlockZ,
         this.mapCenterX,
         this.mapCenterY,
         this.mapLeft,
         this.mapTop,
         this.mapAreaW,
         this.mapAreaH,
         scale,
         pPartialTick,
         mouseX,
         mouseY,
         selectedEntities,
         this.entityRenderList,
         { lines: java.util.List, x: Int, y: Int ->
            `this$0`.hoveredEntityLines = lines
            `this$0`.hoveredEntityTipX = x
            `this$0`.hoveredEntityTipY = y
            Unit.INSTANCE
         },
         useDragPt,
         this.loiterDragNewX,
         this.loiterDragNewZ,
         this.loiterDragExpireTime
      )
      var10000 = this.entityRenderer
      ownVehicle = ClientSyncedEntityHandler.getSyncedHostileEntities(level)
      var47 = ArrayList()

      for (var73 in ownVehicle) {
         if ((var73 as Entity).getVehicle() == null) {
            var47.add(var73)
         }
      }

      ownVehicle = var47 as java.util.List
      `$i$f$none` = HashSet()
      var47 = ArrayList()

      for (var65 in ownVehicle) {
         if (`$i$f$none`.add((var65 as Entity).getId())) {
            var47.add(var65)
         }
      }

      var10000.renderEntityBatch(
         guiGraphics,
         var47 as MutableList<Entity>,
         level,
         -43691,
         "context.superbwarfare.tactical_map.relation.hostile",
         this.viewBlockX,
         this.viewBlockZ,
         this.mapCenterX,
         this.mapCenterY,
         this.mapLeft,
         this.mapTop,
         this.mapAreaW,
         this.mapAreaH,
         scale,
         pPartialTick,
         mouseX,
         mouseY,
         selectedEntities,
         this.entityRenderList,
         { lines: java.util.List, x: Int, y: Int ->
            `this$0`.hoveredEntityLines = lines
            `this$0`.hoveredEntityTipX = x
            `this$0`.hoveredEntityTipY = y
            Unit.INSTANCE
         },
         useDragPt,
         this.loiterDragNewX,
         this.loiterDragNewZ,
         this.loiterDragExpireTime
      )
      this.entityRenderer
         .renderSyncedTeammates(
            guiGraphics,
            ClientSyncedEntityHandler.getSyncedPlayerInfo(level),
            player,
            this.viewBlockX,
            this.viewBlockZ,
            this.mapCenterX,
            this.mapCenterY,
            scale,
            mouseX,
            mouseY,
            { lines: java.util.List, x: Int, y: Int ->
               `this$0`.hoveredEntityLines = lines
               `this$0`.hoveredEntityTipX = x
               `this$0`.hoveredEntityTipY = y
               Unit.INSTANCE
            },
            this.entityRenderList,
            this.syncedPlayerHitEntries
         )
         val var30: Entity = player.getVehicle()
      if (var30 is VehicleEntity) {
         this.entityRenderer
            .renderMapEntity(
               var30,
               level,
               scale,
               pPartialTick,
               guiGraphics,
               -8388691,
               this.viewBlockX,
               this.viewBlockZ,
               this.mapCenterX,
               this.mapCenterY,
               this.mapLeft,
               this.mapTop,
               this.mapAreaW,
               this.mapAreaH,
               useDragPt,
               this.loiterDragNewX,
               this.loiterDragNewZ,
               this.loiterDragExpireTime
            )
            this.entityRenderList
            .add(
               MapEntityRenderer.EntityRenderEntry(
                  var30,
                  (float)CoordinateConverter.INSTANCE.worldToScreenX((var30 as VehicleEntity).getX(), this.mapCenterX, this.viewBlockX, scale),
                  (float)CoordinateConverter.INSTANCE.worldToScreenY((var30 as VehicleEntity).getZ(), this.mapCenterY, this.viewBlockZ, scale),
                  "friendly"
               )
            )
         }

      if (this.entityMenuTarget != null) {
         val var37: java.lang.Iterable = this.entityRenderList
         var var100: Boolean
         if (this.entityRenderList is java.util.Collection && this.entityRenderList.isEmpty()) {
            var100 = true
         } else {
            run label186@{
               for (var59 in var37) {
                  if ((var59 as MapEntityRenderer.EntityRenderEntry).entity === this.entityMenuTarget) {
                     var100 = false
                     return@label186
                  }
               }

               var100 = true
            }
         }

         if (var100) {
            this.entityMenuVisible = false
            this.entityMenuTarget = null
         }
      }

      if (this.syncedMenuTarget != null) {
         val var38: java.lang.Iterable = this.syncedPlayerHitEntries
         var var102: Boolean
         if (this.syncedPlayerHitEntries is java.util.Collection && this.syncedPlayerHitEntries.isEmpty()) {
            var102 = true
         } else {
            val var53: java.util.Iterator = var38.iterator()

            while (true) {
               if (!var53.hasNext()) {
                  var102 = true
                  break
               }

               val var101: UUID = ((var53.next() as Triple).component1() as ClientSyncedEntityHandler.ClientSyncedPlayer).uuid
               val var10001: ClientSyncedEntityHandler.ClientSyncedPlayer = this.syncedMenuTarget
               if (var101 == var10001.uuid) {
                  var102 = false
                  break
               }
            }
         }

         if (var102) {
            this.entityMenuVisible = false
            this.syncedMenuTarget = null
         }
      }

      CollectionsKt.removeAll(selectedEntities, lambda_30@{ sel: Entity ->
         val `$this$none$iv`: java.lang.Iterable = `this$0`.entityRenderList
         val var10000: Boolean
         if (`this$0`.entityRenderList is java.util.Collection && `this$0`.entityRenderList.isEmpty()) {
            var10000 = true
         } else {
            for (`element$iv` in `$this$none$iv`) {
               if ((`element$iv` as MapEntityRenderer.EntityRenderEntry).entity.getId() == sel.getId()) {
                  return@lambda_30 false
               }
            }

            var10000 = true
         }

         return@lambda_30 var10000
      })
      this.entityRenderer.renderRadarsIcon(level, scale, guiGraphics, this.mapCenterX, this.mapCenterY, this.viewBlockX, this.viewBlockZ)
      RenderSystem.depthMask(true)
      RenderSystem.defaultBlendFunc()
      RenderSystem.enableDepthTest()
      RenderSystem.disableBlend()
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
   }

   private fun renderRadarsIcon(level: Level, scale: Double, guiGraphics: GuiGraphics) {
      val radars: java.util.List = ClientSyncedEntityHandler.getSyncedRadars(level)
      if (!radars.isEmpty()) {
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })

         for (radar in radars) {
            if (radar.showIcon) {
               val rx: Float = (float)(this.mapCenterX + (radar.pos.x - this.viewBlockX) * scale)
               val ry: Float = (float)(this.mapCenterY + (radar.pos.z - this.viewBlockZ) * scale)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.9F)
               guiGraphics.blit(RADAR_ICON, (int)(rx - (float)(8 / 2)), (int)(ry - (float)(8 / 2)), 0.0F, 0.0F, 8, 8, 8, 8)
            }
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      }
   }

   private fun renderRadars(level: Level, scale: Double, guiGraphics: GuiGraphics) {
      val radars: java.util.List = ClientSyncedEntityHandler.getSyncedRadars(level)
      if (!radars.isEmpty()) {
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.defaultBlendFunc()
         RenderSystem.setShader({ 
            GameRenderer.getPositionShader()
         })

         for (radar in radars) {
            this.drawFilledSector(
               guiGraphics,
               (float)((double)this.mapCenterX + (radar.pos.x - this.viewBlockX) * scale),
               (float)((double)this.mapCenterY + (radar.pos.z - this.viewBlockZ) * scale),
               (float)(radar.radius * scale),
               (float)(radar.yRot - radar.sweepAngle / 2.0 - 90.0),
               RangesKt.coerceIn((float)radar.sweepAngle, 0.0F, 360.0F)
            )
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      }
   }

   private fun drawFilledSector(guiGraphics: GuiGraphics, cx: Float, cy: Float, radius: Float, startDeg: Float, sweepDeg: Float) {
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

   private fun clipDashRange(sx: Float, sy: Float, ex: Float, ey: Float): Pair<Int, Int>? {
      val cx1: Float = this.mapLeft
      val cx2: Float = this.mapLeft + this.mapAreaW
      val cy1: Float = this.mapTop
      val cy2: Float = this.mapTop + this.mapAreaH
      val edgeP: FloatArray = floatArrayOf(-(ex - sx), ex - sx, -(ey - sy), ey - sy)
      val var19: FloatArray = floatArrayOf(sx - cx1, cx2 - sx, sy - cy1, cy2 - sy)
      var var20: Float = 0.0F
      var tMax: Float = 1.0F

      repeat(3) { dx ->
         if (edgeP[dx] == 0.0F) {
            if (var19[dx] < 0.0F) {
               return null
            }
         } else {
            val dy: Float = var19[dx] / edgeP[dx]
            if (edgeP[dx] < 0.0F) {
               var20 = Math.max(var20, dy)
            } else {
               tMax = Math.min(tMax, dy)
            }
         }
      }

      if (var20 > tMax) {
         return null
      } else {
         val len: Float = (float)Math.sqrt((double)((ex - sx) * (ex - sx) + (ey - sy) * (ey - sy)))
         return TuplesKt.to(
            Math.max(-((int)(len / 2.0F)), (int)((float)(-((int)(len / 2.0F))) + var20 * len)),
            Math.min((int)(len / 2.0F), (int)((float)(-((int)(len / 2.0F))) + tMax * len))
         )
      }
   }

   private fun renderTargetPos(targetPos: Vec3, scale: Double, screenX: Float, screenY: Float, guiGraphics: GuiGraphics, entity: Entity) {
      val tdx: Double = targetPos.x - this.viewBlockX
      val tdz: Double = targetPos.z - this.viewBlockZ
      val targetScreenX: Float = (float)(this.mapCenterX + tdx * scale)
      val targetScreenY: Float = (float)(this.mapCenterY + tdz * scale)
      val ldx: Float = targetScreenX - screenX
      val ldy: Float = targetScreenY - screenY
      if ((float)Math.sqrt((double)(ldx * ldx + (targetScreenY - screenY) * (targetScreenY - screenY))) > 2.0F) {
         val var10000: Pair = this.clipDashRange(screenX, screenY, targetScreenX, targetScreenY)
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
         val var31: Minecraft = this.minecraft
         guiGraphics.drawString(
            var31.font,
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
      val var30: PoseStack = guiGraphics.pose()
      var30.pushPose()
      var30.translate(targetScreenX, targetScreenY, 0.0F)
      var30.scale(breathScale, breathScale, 1.0F)
      guiGraphics.blit(TARGET_POS, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16)
      var30.popPose()
   }

   private fun renderMapEntity(entity: Entity, level: Level, scale: Double, pPartialTick: Float, guiGraphics: GuiGraphics, tintColor: Int) {
      val r: Float = (tintColor shr 16 and 255) / 255.0F
      val g: Float = (tintColor shr 8 and 255) / 255.0F
      val b: Float = (tintColor and 255) / 255.0F
      val dx: Double = entity.getX() - this.viewBlockX
      val dz: Double = entity.getZ() - this.viewBlockZ
      val screenX: Float = this.mapCenterX + (float)(dx * scale)
      val screenY: Float = this.mapCenterY + (float)(dz * scale)
      val icon: ResourceLocation = this.getVehicleIcon(entity)
      val clampedX: Float = RangesKt.coerceIn(screenX, (float)(this.mapLeft + 4), (float)(this.mapLeft + this.mapAreaW - 4))
      val clampedY: Float = RangesKt.coerceIn(screenY, (float)(this.mapTop + 4), (float)(this.mapTop + this.mapAreaH - 4))
      val alpha: Float = if (screenX == clampedX && screenY == clampedY) 1.0F else 0.5F
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
      RenderSystem.setShaderColor(r, g, b, alpha)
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
         val player: ClientSyncedEntityHandler.ClientSyncedEntity = ClientSyncedEntityHandler.getSyncedEntry(level, (entity as MissileProjectile).getId())
         var var10000: Vec3 = (entity as MissileProjectile).getTargetPos()
         if (var10000 == null) {
            var10000 = if (player != null) player.targetPos else null
         }

         if (var10000 != null) {
            this.renderTargetPos(var10000, scale, screenX, screenY, guiGraphics, entity)
         }
      }

      val var50: LocalPlayer = localPlayer
      if (entity is VehicleEntity && (entity as VehicleEntity).loiterActive && var50 != null && var50.getVehicle() === entity) {
         val var51: Boolean = this.draggingLoiterPoint || System.currentTimeMillis() < this.loiterDragExpireTime
         val lx: Double = if (var51) this.loiterDragNewX else (entity as VehicleEntity).loiterCenterX
         val lz: Double = if (var51) this.loiterDragNewZ else (entity as VehicleEntity).loiterCenterZ
         val navScreenX: Double = this.mapCenterX + (lx - this.viewBlockX) * scale
         val navScreenY: Double = this.mapCenterY + (lz - this.viewBlockZ) * scale
         val ldx: Double = navScreenX - screenX
         val ldy: Double = navScreenY - screenY
         if ((float)Math.sqrt(ldx * ldx + (navScreenY - (double)screenY) * (navScreenY - (double)screenY)) > 2.0F) {
            val clampedNX: Pair = this.clipDashRange(screenX, screenY, (float)navScreenX, (float)navScreenY)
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
               val var54: Minecraft = this.minecraft
               guiGraphics.drawString(
                  var54.font,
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

         val var52: Float = (float)RangesKt.coerceIn(navScreenX, (double)(this.mapLeft + 4), (double)(this.mapLeft + this.mapAreaW - 4))
         val var53: Float = (float)RangesKt.coerceIn(navScreenY, (double)(this.mapTop + 13), (double)(this.mapTop + this.mapAreaH))
         val navPose: PoseStack = guiGraphics.pose()
         navPose.pushPose()
         navPose.translate(var52, var53, 0.0F)
         guiGraphics.blit(CRUISE_MARKER, -4, -13, 0.0F, 0.0F, 8, 13, 8, 13)
         navPose.popPose()
      }
   }

   private fun drawSelectedBorder(guiGraphics: GuiGraphics, centerX: Float, centerY: Float) {
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      guiGraphics.blit(SEL_TARGET, (int)(centerX - (float)8), (int)(centerY - (float)8), 0.0F, 0.0F, 16, 16, 16, 16)
   }

   private fun getVehicleIcon(entity: Entity): ResourceLocation {
      var var10000: ResourceLocation
      if (entity is Boat) {
         var10000 = ICON_BOAT
      } else if (entity is VehicleEntity) {
         val var2: VehicleType = (entity as VehicleEntity).vehicleType
         when (if (var2 == null) -1 else TacticalMapScreen.WhenMappings.$EnumSwitchMapping$0[var2.ordinal()]) {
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

   private fun renderPlayerMarker(guiGraphics: GuiGraphics, player: Player) {
      this.entityRenderer
         .renderPlayerMarker(
            guiGraphics, player, this.viewBlockX, this.viewBlockZ, this.mapCenterX, this.mapCenterY, CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
         )
      }

   private fun renderPlayerOffscreenIndicator(guiGraphics: GuiGraphics, player: Player) {
      this.entityRenderer
         .renderPlayerOffscreenIndicator(
            guiGraphics,
            player,
            this.viewBlockX,
            this.viewBlockZ,
            this.mapCenterX,
            this.mapCenterY,
            CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom),
            this.mapLeft,
            this.mapTop,
            this.mapAreaW,
            this.mapAreaH
         )
      }

   private fun renderEntityContextMenu(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int) {
      val target: Entity = this.entityMenuTarget
      val synced: ClientSyncedEntityHandler.ClientSyncedPlayer = this.syncedMenuTarget
      if (this.entityMenuTarget == null && this.syncedMenuTarget == null) {
         this.entityMenuVisible = false
      } else if (this.entityMenuTarget != null && this.entityMenuTarget.isRemoved()) {
         this.entityMenuVisible = false
         this.entityMenuTarget = null
      } else {
         var var10000: Double
         if (this.entityMenuTarget != null) {
            var10000 = this.entityMenuTarget.getX()
         } else {
            var10000 = synced.pos.x
         }

         if (target != null) {
            var10000 = target.getY()
         } else {
            var10000 = synced.pos.y
         }

         if (target != null) {
            var10000 = target.getZ()
         } else {
            var10000 = synced.pos.z
         }

         run label432@{
            if (target is VehicleEntity) {
               val selectLabel: java.lang.Iterable = this.entityRenderList
               var var66: Boolean
               if (this.entityRenderList is java.util.Collection && this.entityRenderList.isEmpty()) {
                  var66 = false
               } else {
                  val clearLabel: java.util.Iterator = selectLabel.iterator()

                  while (true) {
                     if (!clearLabel.hasNext()) {
                        var66 = false
                        break
                     }

                     val canClear: MapEntityRenderer.EntityRenderEntry = clearLabel.next() as MapEntityRenderer.EntityRenderEntry
                     if (canClear.entity === target && canClear.relation == "friendly") {
                        var66 = true
                        break
                     }
                  }
               }

               if (var66) {
                  var67 = true
                  return@label432
               }
            }

            var67 = false
         }

         run label440@{
            if (target != null) {
               val var44: java.lang.Iterable = selectedEntities
               var var68: Boolean
               if (selectedEntities is java.util.Collection && selectedEntities.isEmpty()) {
                  var68 = false
               } else {
                  run label435@{
                     for (var51 in var44) {
                        if ((var51 as Entity).getId() == target.getId()) {
                           var68 = true
                           return@label435
                        }
                     }

                     var68 = false
                  }
               }

               if (var68) {
                  var69 = Component.translatable("context.superbwarfare.tactical_map.entity_menu.deselect").getString()
                  return@label440
               }
            }

            var69 = Component.translatable("context.superbwarfare.tactical_map.entity_menu.select").getString()
         }

         val var45: java.lang.String = Component.translatable(
               "context.superbwarfare.tactical_map.entity_menu.teleport", arrayOf((int)var10000, (int)var10000 + 1, (int)var10000)
            )
            .getString()
            val var48: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.entity_menu.clear").getString()
         val var52: Boolean = this.minecraft != null
            && this.minecraft.player != null
            && this.minecraft.player.hasPermissions(2)
            && (target != null || synced != null && synced.entityId >= 0)
            var var10001: Any = target
         if (target == null) {
            var10001 = synced
         }

         val var54: java.util.List = this.buildEntityMissileWeapons(var10001)
         val var55: Int = 14
         val baseCount: Int = 1 + (if (var67) 1 else 0) + (if (var52) 1 else 0)
         val missileCount: Int = var54.size()
         val totalCount: Int = baseCount + missileCount
         var maxW: Int = font.width(var45)
         if (var67) {
            maxW = Math.max(maxW, font.width(var69))
         }

         if (var52) {
            maxW = Math.max(maxW, font.width(var48))
         }

         for (menuH in var54) {
            maxW = Math.max(maxW, font.width(menuH.displayName))
         }

         val var56: Int = maxW + 16
         val var57: Int = totalCount * 14 + 4 + (if (missileCount > 0) 1 else 0)
         var mx: Int = this.entityMenuX + 8
         var my: Int = this.entityMenuY
         if (mx + var56 > this.width) {
            mx = this.entityMenuX - var56 - 8
         }

         if (this.entityMenuY + var57 > this.height) {
            my = this.height - var57
         }

         guiGraphics.fill(mx, my, mx + var56, my + var57, -299226582)
         guiGraphics.fill(mx, my, mx + var56, my + 1, -11184811)
         guiGraphics.fill(mx, my + var57 - 1, mx + var56, my + var57, -11184811)
         guiGraphics.fill(mx, my, mx + 1, my + var57, -11184811)
         guiGraphics.fill(mx + var56 - 1, my, mx + var56, my + var57, -11184811)
         var idx: Int = 0
         val ty0: Int = my + 2 + 0 * 14
         val hovered0: Boolean = mx <= mouseX && mouseX <= mx + var56 && my + 2 + 0 * 14 <= mouseY && mouseY <= my + 2 + 0 * 14 + 14
         if (mx <= mouseX && mouseX <= mx + var56 && my + 2 + 0 * 14 <= mouseY && mouseY <= my + 2 + 0 * 14 + 14) {
            guiGraphics.fill(mx + 1, ty0, mx + var56 - 1, ty0 + 14, 1715750143)
         }

         guiGraphics.drawString(font, var45, mx + 8, ty0 + 3, if (hovered0) -1 else -3355444, false)
         idx++
         if (var67) {
            val sepY: Int = my + 2 + idx * 14
            val hovered2: Boolean = mx <= mouseX && mouseX <= mx + var56 && my + 2 + idx * 14 <= mouseY && mouseY <= my + 2 + idx * 14 + 14
            if (mx <= mouseX && mouseX <= mx + var56 && my + 2 + idx * 14 <= mouseY && mouseY <= my + 2 + idx * 14 + 14) {
               guiGraphics.fill(mx + 1, sepY, mx + var56 - 1, sepY + 14, 1715750143)
            }

            guiGraphics.drawString(font, var69, mx + 8, sepY + 3, if (hovered2) -1 else -3355444, false)
            idx++
         }

         if (var52) {
            val var59: Int = my + 2 + idx * 14
            val var61: Boolean = mx <= mouseX && mouseX <= mx + var56 && my + 2 + idx * 14 <= mouseY && mouseY <= my + 2 + idx * 14 + 14
            if (mx <= mouseX && mouseX <= mx + var56 && my + 2 + idx * 14 <= mouseY && mouseY <= my + 2 + idx * 14 + 14) {
               guiGraphics.fill(mx + 1, var59, mx + var56 - 1, var59 + 14, 1715749956)
            }

            guiGraphics.drawString(font, var48, mx + 8, var59 + 3, if (var61) -43691 else -3381658, false)
            idx++
         }

         if (!var54.isEmpty()) {
            guiGraphics.fill(mx + 4, my + 2 + idx * 14 - 1, mx + var56 - 4, my + 2 + idx * 14 - 1 + 1, 1157627903)

            for (mw in var54) {
               val ty: Int = my + 2 + idx * var55
               val hovered: Boolean = mx <= mouseX && mouseX <= mx + var56 && my + 2 + idx * var55 <= mouseY && mouseY <= my + 2 + idx * var55 + var55
               val disabled: Boolean = mw.ammoCount <= 0 || !mw.inRange
               val bg: Int = if (hovered && !disabled) 1713530436 else 0
               if ((if (hovered && !disabled) 1713530436 else 0) != 0) {
                  guiGraphics.fill(mx + 1, ty, mx + var56 - 1, ty + var55, bg)
               }

               guiGraphics.drawString(font, mw.displayName, mx + 8, ty + 3, if (disabled) -11184811 else (if (hovered) -1 else -5583702), false)
               if (hovered && !mw.inRange) {
                  val var40: Array<Any> = arrayOfNulls(1)
                  val var63: Array<Any> = arrayOf(mw.maxGuidedRange)
                  val var10005: java.lang.String = java.lang.String.format("%.0f", Arrays.copyOf(var63, var63.length))
                  var40[0] = var10005
                  guiGraphics.renderTooltip(
                     font,
                     CollectionsKt.listOf(Component.translatable("context.superbwarfare.tactical_map.out_of_range", var40)),
                     Optional.empty(),
                     mouseX,
                     mouseY
                  )
               }

               idx++
            }
         }
      }
   }

   private fun handleEntityMenuClick(mouseX: Double, mouseY: Double): Boolean {
      val target: Entity = this.entityMenuTarget
      val synced: ClientSyncedEntityHandler.ClientSyncedPlayer = this.syncedMenuTarget
      if (this.entityMenuTarget == null && this.syncedMenuTarget == null) {
         this.entityMenuVisible = false
         return false
      } else if (this.entityMenuTarget != null && this.entityMenuTarget.isRemoved()) {
         this.entityMenuVisible = false
         this.entityMenuTarget = null
         return false
      } else {
         var var10000: Double
         if (this.entityMenuTarget != null) {
            var10000 = this.entityMenuTarget.getX()
         } else {
            var10000 = synced.pos.x
         }

         if (target != null) {
            var10000 = target.getY()
         } else {
            var10000 = synced.pos.y
         }

         if (target != null) {
            var10000 = target.getZ()
         } else {
            var10000 = synced.pos.z
         }

         run label393@{
            if (target is VehicleEntity) {
               val selectLabel: java.lang.Iterable = this.entityRenderList
               var var68: Boolean
               if (this.entityRenderList is java.util.Collection && this.entityRenderList.isEmpty()) {
                  var68 = false
               } else {
                  val clearLabel: java.util.Iterator = selectLabel.iterator()

                  while (true) {
                     if (!clearLabel.hasNext()) {
                        var68 = false
                        break
                     }

                     val canClear: MapEntityRenderer.EntityRenderEntry = clearLabel.next() as MapEntityRenderer.EntityRenderEntry
                     if (canClear.entity === target && canClear.relation == "friendly") {
                        var68 = true
                        break
                     }
                  }
               }

               if (var68) {
                  var69 = true
                  return@label393
               }
            }

            var69 = false
         }

         run label401@{
            if (target != null) {
               val var40: java.lang.Iterable = selectedEntities
               var var70: Boolean
               if (selectedEntities is java.util.Collection && selectedEntities.isEmpty()) {
                  var70 = false
               } else {
                  run label396@{
                     for (var47 in var40) {
                        if ((var47 as Entity).getId() == target.getId()) {
                           var70 = true
                           return@label396
                        }
                     }

                     var70 = false
                  }
               }

               if (var70) {
                  var71 = Component.translatable("context.superbwarfare.tactical_map.entity_menu.deselect").getString()
                  return@label401
               }
            }

            var71 = Component.translatable("context.superbwarfare.tactical_map.entity_menu.select").getString()
         }

         val var41: java.lang.String = Component.translatable(
               "context.superbwarfare.tactical_map.entity_menu.teleport", arrayOf((int)var10000, (int)var10000 + 1, (int)var10000)
            )
            .getString()
            val var44: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.entity_menu.clear").getString()
         val var48: Boolean = this.minecraft != null
            && this.minecraft.player != null
            && this.minecraft.player.hasPermissions(2)
            && (target != null || synced != null && synced.entityId >= 0)
            var var10001: Any = target
         if (target == null) {
            var10001 = synced
         }

         val var50: java.util.List = this.buildEntityMissileWeapons(var10001)
         val var51: Int = 14
         val baseCount: Int = 1 + (if (var69) 1 else 0) + (if (var48) 1 else 0)
         val missileCount: Int = var50.size()
         val totalCount: Int = baseCount + missileCount
         val var72: Minecraft = this.minecraft
         val font: Font = var72.font
         var maxW: Int = var72.font.width(var41)
         if (var69) {
            maxW = Math.max(maxW, font.width(var71))
         }

         if (var48) {
            maxW = Math.max(maxW, font.width(var44))
         }

         for (menuH in var50) {
            maxW = Math.max(maxW, font.width(menuH.displayName))
         }

         val var52: Int = maxW + 16
         val var53: Int = totalCount * 14 + 4 + (if (missileCount > 0) 1 else 0)
         var mx: Int = this.entityMenuX + 8
         var my: Int = this.entityMenuY
         if (mx + var52 > this.width) {
            mx = this.entityMenuX - var52 - 8
         }

         if (this.entityMenuY + var53 > this.height) {
            my = this.height - var53
         }

         var ty: Int = my + 2
         if (mouseX <= mx + var52 && mx <= mouseX && mouseY <= my + 2 + 14 && my + 2 <= mouseY) {
            if (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.connection != null) {
               this.minecraft.player.connection.sendCommand("tp ${(int)var10000} ${(int)var10000 + 1} ${(int)var10000}")
            }

            this.entityMenuVisible = false
            this.entityMenuTarget = null
            this.syncedMenuTarget = null
            return true
         } else {
            if (var69 && target != null) {
               ty += 14
               if (mouseX <= mx + var52 && mx <= mouseX && mouseY <= ty + 14 && ty <= mouseY) {
                  var `index$iv`: Int = 0
                  val var35: java.util.Iterator = selectedEntities.iterator()

                  while (true) {
                     if (!var35.hasNext()) {
                        var74 = -1
                        break
                     }

                     if ((var35.next() as Entity).getId() == (target as VehicleEntity).getId()) {
                        var74 = `index$iv`
                        break
                     }

                     `index$iv`++
                  }

                  if (var74 >= 0) {
                     selectedEntities.remove(var74)
                  } else {
                     selectedEntities.add(target)
                  }

                  this.entityMenuVisible = false
                  this.entityMenuTarget = null
                  return true
               }
            }

            if (var48) {
               ty += 14
               if (mouseX <= mx + var52 && mx <= mouseX && mouseY <= ty + 14 && ty <= mouseY) {
                  val var73: Int
                  if (target != null) {
                     var73 = target.getId()
                  } else {
                     var73 = synced.entityId
                  }

                  MinecraftUtil.sendPacketToServer(EntityClearMessage(var73))
                  this.entityMenuVisible = false
                  this.entityMenuTarget = null
                  this.syncedMenuTarget = null
                  return true
               }
            }

            if (!var50.isEmpty()) {
               ty = ty + 14 + 1

               for (mw in var50) {
                  if (mw.ammoCount > 0 && mw.inRange) {
                     if (mouseX <= mx + var52 && mx <= mouseX && mouseY <= ty + var51 && ty <= mouseY) {
                        if (target != null) {
                           this.fireEntityMissile(target, mw)
                        } else {
                           this.fireSyncedMissile(synced, mw)
                        }

                        return true
                     }

                     ty += var51
                  } else {
                     ty += var51
                  }
               }
            }

            return false
         }
      }
   }

   private fun getSelectedVehicles(): List<VehicleEntity> {
      CollectionsKt.removeAll(selectedEntities, { it: Entity ->
         it.isRemoved()
      })
      return MissileWeaponHelper.INSTANCE.getSelectedVehicles(selectedEntities, localPlayer as Player)
   }

   private fun findFirstVehicleWithWeapon(weaponName: String): VehicleEntity? {
      return MissileWeaponHelper.INSTANCE.findFirstVehicleWithWeapon(weaponName, this.getSelectedVehicles(), localPlayer as Player)
   }

   private fun buildEntityMissileWeapons(target: Any): List<com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.EntityMissileWeapon> {
      val vehicles: java.util.List = this.getSelectedVehicles()
      val entity: Entity = target as? Entity
      val var10000: Double
      if ((target as? Entity) == null && target is ClientSyncedEntityHandler.ClientSyncedPlayer) {
         val `$this$map$iv`: java.lang.Short = TacticalMapCache.INSTANCE
            .getCachedHeight(
               (int)(target as ClientSyncedEntityHandler.ClientSyncedPlayer).pos.x, (int)(target as ClientSyncedEntityHandler.ClientSyncedPlayer).pos.z
            )
            var10000 = if (`$this$map$iv` != null)
            RangesKt.coerceAtLeast((target as ClientSyncedEntityHandler.ClientSyncedPlayer).pos.y - (double)`$this$map$iv`.shortValue(), 0.0)
            else
            -1.0
         } else {
         var10000 = -1.0
      }

      val var16: java.lang.Iterable = MissileWeaponHelper.INSTANCE.aggregateWeapons(vehicles, entity, true, true, var10000)
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var16, 10))

      for (`item$iv$iv` in var16) {
         `destination$iv$iv`.add(
            TacticalMapScreen.EntityMissileWeapon(
               (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).weaponName,
               (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).displayNameBase,
               (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).totalAmmo,
               (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).canLockEntity,
               (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).inRange,
               (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange
            )
         )
      }

      return `destination$iv$iv` as MutableList<TacticalMapScreen.EntityMissileWeapon>
   }

   private fun fireEntityMissile(entity: Entity, weapon: com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.EntityMissileWeapon) {
      var var10000: VehicleEntity = this.findFirstVehicleWithWeapon(weapon.weaponName)
      if (var10000 == null) {
         val var7: LocalPlayer = localPlayer
         val var6: Entity = if (var7 != null) var7.getVehicle() else null
         var10000 = var6 as? VehicleEntity
         if ((var6 as? VehicleEntity) == null) {
            return
         }
      }

      val var10001: LocalPlayer = localPlayer
      MinecraftUtil.sendPacketToServer(
         VehicleFireMessage(
            if (weapon.lockEntity) entity.getUUID() else null,
            Vector3f((float)entity.getX(), (float)(entity.getY() + 1.5), (float)entity.getZ()),
            weapon.weaponName,
            if (var10000 != (if (var10001 != null) var10001.getVehicle() else null)) var10000.getId() else null
         )
      )
   }

   private fun fireSyncedMissile(info: ClientSyncedPlayer, weapon: com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.EntityMissileWeapon) {
      var var10000: VehicleEntity = this.findFirstVehicleWithWeapon(weapon.weaponName)
      if (var10000 == null) {
         val var7: LocalPlayer = localPlayer
         val var6: Entity = if (var7 != null) var7.getVehicle() else null
         var10000 = var6 as? VehicleEntity
         if ((var6 as? VehicleEntity) == null) {
            return
         }
      }

      val var10001: LocalPlayer = localPlayer
      MinecraftUtil.sendPacketToServer(
         VehicleFireMessage(
            if (weapon.lockEntity) info.uuid else null,
            Vector3f((float)info.pos.x, (float)(info.pos.y + 1.5), (float)info.pos.z),
            weapon.weaponName,
            if (var10000 != (if (var10001 != null) var10001.getVehicle() else null)) var10000.getId() else null
         )
      )
   }

   private fun renderSelectionBox(guiGraphics: GuiGraphics) {
      val var10000: SelectionBoxManager = SelectionBoxManager.INSTANCE
      val var10002: java.util.List = selBoxes
      val var10003: Double = this.viewBlockX
      val var10004: Double = this.viewBlockZ
      val var10005: Float = this.mapCenterX
      val var10006: Float = this.mapCenterY
      val var10007: Double = this.zoom
      val var10008: Boolean = this.selectionDragging
      val var10009: Float = this.selDragStartX
      val var10010: Float = this.selDragStartY
      val var10011: Float = this.selDragEndX
      val var10012: Float = this.selDragEndY
      val var10013: Minecraft = this.minecraft
      val var2: Font = var10013.font
      var10000.render(
         guiGraphics,
         var10002,
         var10003,
         var10004,
         var10005,
         var10006,
         var10007,
         var10008,
         var10009,
         var10010,
         var10011,
         var10012,
         var2,
         this.mapLeft,
         this.mapTop,
         this.mapAreaW,
         this.mapAreaH
      )
   }

   private fun hitTestSelectionBox(mouseX: Double, mouseY: Double): com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox? {
      return SelectionBoxManager.INSTANCE.hitTestBox(mouseX, mouseY, selBoxes, this.viewBlockX, this.viewBlockZ, this.mapCenterX, this.mapCenterY, this.zoom)
   }

   private fun renderSelContextMenu(guiGraphics: GuiGraphics, font: Font, mouseX: Int, mouseY: Int) {
      SelectionBoxManager.INSTANCE
         .renderContextMenu(
            guiGraphics,
            font,
            mouseX,
            mouseY,
            this.selMenuX,
            this.selMenuY,
            this.width,
            this.height,
            this.minecraft != null && this.minecraft.player != null && this.minecraft.player.hasPermissions(2),
            this.selMenuConfirmClear
         )
      }

   private fun handleSelMenuClick(mouseX: Double, mouseY: Double): Boolean {
      if (this.selMenuTargetBox == null) {
         return false
      } else {
         val targetBox: TacticalMapScreen.Companion.SelBox = this.selMenuTargetBox
val isAdmin: Boolean = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.hasPermissions(2)
val var10000: Minecraft = this.minecraft
val font: Font = var10000.font
val var8: SelectionBoxManager = SelectionBoxManager.INSTANCE
val var10003: Int = this.selMenuX
val var10004: Int = this.selMenuY
val var10005: Int = this.width
val var10006: Int = this.height
val var10008: Boolean = this.selMenuConfirmClear
         when (var8.handleMenuClick(mouseX, mouseY, var10003, var10004, var10005, var10006, isAdmin, var10008, font)) {
            1 -> {
               selBoxes.remove(targetBox)
               this.selMenuVisible = false
               this.selMenuConfirmClear = false
               this.selMenuTargetBox = null
               return true
            }
            2 -> {
               if (!this.selMenuConfirmClear) {
                  this.selMenuConfirmClear = true
                  return true
               }

               MinecraftUtil.sendPacketToServer(
                  EntityAreaClearMessage(targetBox.worldMinX, -64.0, targetBox.worldMinZ, targetBox.worldMaxX, 320.0, targetBox.worldMaxZ)
               )
               this.selMenuVisible = false
               this.selMenuTargetBox = null
               this.selMenuConfirmClear = false
               return true
            }
            else -> return false
         }
      }
   }

   private fun renderCompassRose(guiGraphics: GuiGraphics) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.6F)
      guiGraphics.blit(COMPASS_ROSE, this.panelX + 6, this.panelY + 8, 0.0F, 0.0F, 32, 32, 32, 32)
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
   }

   private fun renderHudText(guiGraphics: GuiGraphics, player: Player, mouseX: Int, mouseY: Int) {
      var font: Font
      var var32: java.lang.String
      val var10000: Minecraft = this.minecraft
      font = var10000.font
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
      label85@
      if (mouseX <= this.mapLeft + this.mapAreaW && this.mapLeft <= mouseX && mouseY <= this.mapTop + this.mapAreaH && this.mapTop <= mouseY) {
         val var19: Int = (int)(this.viewBlockX + (mouseX - this.mapCenterX) / scale)
         val textY: Int = (int)(this.viewBlockZ + (mouseY - this.mapCenterY) / scale)
         val fullPosStr: Level = player.level()
         val hintX: LevelChunk = fullPosStr.getChunk(var19 shr 4, textY shr 4)
         if (hintX != null && !hintX.isEmpty()) {
            val h: Int = fullPosStr.getHeight(Types.WORLD_SURFACE, var19, textY) - 1
            var32 = if (h > fullPosStr.getMinBuildHeight()) java.lang.String.valueOf(h) else "---"
         } else {
            run label82@{
               val var33: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight(var19, textY)
               if (var33 != null) {
                  var32 = java.lang.String.valueOf(var33.shortValue() - 1)
                  if (var32 != null) {
                     return@label82
                  }
               }

               var32 = "---"
            }
         }

         var32 = "$var19, $var32, $textY"
         break@label85
      } else {
         var32 = Component.translatable("context.superbwarfare.tactical_map.unknown").getString()
      }

      val var23: Array<Any> = arrayOf(this.zoom)
      val var10001: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var23, var23.length))
      val posText: java.lang.String = "$var32  ×$var10001"
      val var21: Int = this.mapLeft
      val var24: Int = this.mapTop + this.mapAreaH + 3
      val var25: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.pos", arrayOf(posText)).getString()
      guiGraphics.drawString(font, var25, var21, var24, -1, false)
      val var27: Int = var21 + font.width(var25) + 2
      if (this.attackHandler.mode === AttackModeHandler.Mode.DIRECT) {
         guiGraphics.drawString(font, Component.translatable("context.superbwarfare.tactical_map.direct_attack_mode").getString(), var27, var24, -1, false)
      } else if (this.attackHandler.mode === AttackModeHandler.Mode.QUEUE) {
         guiGraphics.drawString(font, Component.translatable("context.superbwarfare.tactical_map.queue_attack_mode").getString(), var27, var24, -1, false)
      } else if (this.attackHandler.mode === AttackModeHandler.Mode.BOMBARDMENT) {
         guiGraphics.drawString(font, Component.translatable("context.superbwarfare.tactical_map.range_bombardment_mode").getString(), var27, var24, -1, false)
      } else if (this.connectionMode) {
         guiGraphics.drawString(font, Component.translatable("context.superbwarfare.tactical_map.connect_mode").getString(), var27, var24, -1, false)
      }
   }

   public open fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
      var var10000: Minecraft = this.minecraft
      val font: Font = var10000.font
      if (this.attackHandler.queueMenuVisible) {
         return this.handleQueueMenuClick(pMouseX, pMouseY)
      } else if (this.attackHandler.mode != AttackModeHandler.Mode.NONE) {
         return this.handleAttackModeClick(pMouseX, pMouseY, pButton)
      } else {
         val hitBox: TacticalMapScreen.Companion.SelBox = if (pButton == 1 && this.isMouseInPanel(pMouseX, pMouseY))
            this.hitTestSelectionBox(pMouseX, pMouseY)
            else
            null
            if (hitBox != null) {
            val var36: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
            val var45: Int = (int)(this.viewBlockX + (pMouseX - this.mapCenterX) / var36)
            val var54: Int = (int)(this.viewBlockZ + (pMouseY - this.mapCenterY) / var36)
            var10000 = this.minecraft
            val var156: LocalPlayer = var10000.player
            val var60: Level = var156.level()
            val var69: LevelChunk = var60.getChunk(var45 shr 4, var54 shr 4)
            val var157: Int
            if (var69 != null && !var69.isEmpty()) {
               var157 = var60.getHeight(Types.WORLD_SURFACE, var45, var54)
            } else {
               val var158: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight(var45, var54)
               if (var158 != null) {
                  var157 = var158
               } else {
                  var10000 = this.minecraft
                  val var160: LocalPlayer = var10000.player
                  var157 = var160.getBlockY()
               }
            }

            var var161: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var161 = null
            }

            var161.missileWeapons = CollectionsKt.emptyList()
            var var162: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var162 = null
            }

            var162.onMissileStrike = null
            var var163: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var163 = null
            }

            var163.onDirectAttack = null
            var var164: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var164 = null
            }

            var164.onQueueAttack = null
            var var165: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var165 = null
            }

            var165.onRangeBombardment = null
            val var166: LocalPlayer = localPlayer
            val var91: Entity = if (var166 != null) var166.getVehicle() else null
            val var85: VehicleEntity = var91 as? VehicleEntity
            val var92: java.util.List = this.getSelectedVehicles()
            if (!var92.isEmpty()) {
               val var94: java.util.List = MissileWeaponHelper.aggregateWeapons$default(MissileWeaponHelper.INSTANCE, var92, null, false, true, 0.0, 16, null)
               if (!var94.isEmpty()) {
                  val var100: java.lang.Iterable = var94
                  val var102: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var94, 10))

                  for (var105 in var100) {
                     var102.add(
                        MapContextMenu.MissileWeaponEntry(
                           (var105 as MissileWeaponHelper.AggregatedWeapon).weaponName,
                           StringsKt.replace$default(
                              (var105 as MissileWeaponHelper.AggregatedWeapon).displayNameBase,
                              "%1$s",
                              "×${(var105 as MissileWeaponHelper.AggregatedWeapon).totalAmmo}",
                              false,
                              4,
                              null
                           ),
                           (var105 as MissileWeaponHelper.AggregatedWeapon).totalAmmo
                        )
                     )
                  }

                  val var96: java.util.List = var102 as java.util.List
                  var var167: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var167 = null
                  }

                  var167.missileWeapons = var96
                  var var168: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var168 = null
                  }

                  var168.onDirectAttack = { weaponName: java.lang.String ->
                     val `$this$mapTo$iv$iv`: java.util.Iterator = `$groundWeapons`.iterator()

                     var var10000: Any
                     while (true) {
                        if (`$this$mapTo$iv$iv`.hasNext()) {
                           val `destination$iv$iv`: Any = `$this$mapTo$iv$iv`.next()
                           if (!((`destination$iv$iv` as MissileWeaponHelper.AggregatedWeapon).weaponName == weaponName)) {
                              continue
                           }

                           var10000 = `destination$iv$iv`
                           break
                        }

                        var10000 = null
                        break
                     }

                     `this$0`.attackHandler.maxGuidedRange = if (var10000 as MissileWeaponHelper.AggregatedWeapon != null)
                        (var10000 as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange
                        else
                        2048.0
                        val `$this$map$iv`: java.lang.Iterable = `$sourceVehicles`
                     var var15: AttackModeHandler = `this$0`.attackHandler
                     val var22: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

                     for (var12 in `$this$map$iv`) {
                        var22.add((var12 as VehicleEntity).position())
                     }

                     var15.sourcePositions = var22 as java.util.List
                     val var19: java.lang.Iterable = `$weapons`
                     var15 = `this$0`.attackHandler
                     val var23: java.util.Iterator = var19.iterator()

                     while (true) {
                        if (var23.hasNext()) {
                           val var25: Any = var23.next()
                           if (!((var25 as MapContextMenu.MissileWeaponEntry).weaponName == weaponName)) {
                              continue
                           }

                           var10000 = var25
                           break
                        }

                        var10000 = null
                        break
                     }

                     var15.enterDirectMode(
                        weaponName, if (var10000 as MapContextMenu.MissileWeaponEntry != null) (var10000 as MapContextMenu.MissileWeaponEntry).ammoCount else 0
                     )
                     Unit.INSTANCE
                  }
                  var var169: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var169 = null
                  }

                  var169.onQueueAttack = { weaponName: java.lang.String ->
                     val `$i$f$map`: java.util.Iterator = `$sourceVehicles`.iterator()

                     var var10000: Any
                     while (true) {
                        if (`$i$f$map`.hasNext()) {
                           val `$this$mapTo$iv$iv`: Any = `$i$f$map`.next()
                           if (!(`$this$mapTo$iv$iv` as VehicleEntity).gunDataMap.containsKey(weaponName)) {
                              continue
                           }

                           var10000 = `$this$mapTo$iv$iv`
                           break
                        }

                        var10000 = null
                        break
                     }

                     val firstVeh: VehicleEntity = var10000 as VehicleEntity
                     val var21: java.util.Iterator = `$groundWeapons`.iterator()

                     while (true) {
                        if (var21.hasNext()) {
                           val var23: Any = var21.next()
                           if (!((var23 as MissileWeaponHelper.AggregatedWeapon).weaponName == weaponName)) {
                              continue
                           }

                           var10000 = var23
                           break
                        }

                        var10000 = null
                        break
                     }

                     `this$0`.attackHandler.maxGuidedRange = if (var10000 as MissileWeaponHelper.AggregatedWeapon != null)
                        (var10000 as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange
                        else
                        2048.0
                        val var18: java.lang.Iterable = `$sourceVehicles`
                     val var15: AttackModeHandler = `this$0`.attackHandler
                     val var24: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var18, 10))

                     for (`item$iv$iv` in var18) {
                        var24.add((`item$iv$iv` as VehicleEntity).position())
                     }

                     var15.sourcePositions = var24 as java.util.List
                     `this$0`.attackHandler.enterQueueMode(weaponName, firstVeh)
                     Unit.INSTANCE
                  }
                  var var170: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var170 = null
                  }

                  var170.onRangeBombardment = { weaponName: java.lang.String ->
                     val `$this$mapTo$iv$iv`: java.util.Iterator = `$groundWeapons`.iterator()

                     var var10000: Any
                     while (true) {
                        if (`$this$mapTo$iv$iv`.hasNext()) {
                           val `destination$iv$iv`: Any = `$this$mapTo$iv$iv`.next()
                           if (!((`destination$iv$iv` as MissileWeaponHelper.AggregatedWeapon).weaponName == weaponName)) {
                              continue
                           }

                           var10000 = `destination$iv$iv`
                           break
                        }

                        var10000 = null
                        break
                     }

                     `this$0`.attackHandler.maxGuidedRange = if (var10000 as MissileWeaponHelper.AggregatedWeapon != null)
                        (var10000 as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange
                        else
                        2048.0
                        val `$this$map$iv`: java.lang.Iterable = `$sourceVehicles`
                     var var15: AttackModeHandler = `this$0`.attackHandler
                     val var22: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

                     for (var12 in `$this$map$iv`) {
                        var22.add((var12 as VehicleEntity).position())
                     }

                     var15.sourcePositions = var22 as java.util.List
                     val var19: java.lang.Iterable = `$weapons`
                     var15 = `this$0`.attackHandler
                     val var23: java.util.Iterator = var19.iterator()

                     while (true) {
                        if (var23.hasNext()) {
                           val var25: Any = var23.next()
                           if (!((var25 as MapContextMenu.MissileWeaponEntry).weaponName == weaponName)) {
                              continue
                           }

                           var10000 = var25
                           break
                        }

                        var10000 = null
                        break
                     }

                     var15.enterBombardmentMode(
                        weaponName, if (var10000 as MapContextMenu.MissileWeaponEntry != null) (var10000 as MapContextMenu.MissileWeaponEntry).ammoCount else 0
                     )
                     Unit.INSTANCE
                  }
               }
            }

            var var171: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var171 = null
            }

            var171.canCruiseHere = false
            var var172: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var172 = null
            }

            var172.onCruiseHere = null
            if (var85 != null && var85.computed().engineType === EngineType.AIRCRAFT) {
               var var173: MapContextMenu = this.contextMenu
               if (this.contextMenu == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                  var173 = null
               }

               var173.canCruiseHere = true
               var var174: MapContextMenu = this.contextMenu
               if (this.contextMenu == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                  var174 = null
               }

               var174.onCruiseHere = { worldX: Int, worldZ: Int ->
                  val cachedH: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight(worldX, worldZ)
                  val var4: Pair = if (cachedH != null) TuplesKt.to((float)(cachedH + 200), true) else TuplesKt.to(0.0F, false)
                  MinecraftUtil.sendPacketToServer(
                     LoiterConfigMessage(
                        (float)worldX,
                        (var4.component1() as java.lang.Number).floatValue(),
                        (float)worldZ,
                        (float)`$riddenVehicle`.loiterRadius,
                        true,
                        var4.component2() as java.lang.Boolean
                     )
                  )
                  Unit.INSTANCE
               }
            }

            var var175: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var175 = null
            }

            var175.onRemoveSelBox = { 
               selBoxes.remove(`$hitBox`)
               Unit.INSTANCE
            }
            var var176: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var176 = null
            }

            var176.canClearSelBoxArea = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.hasPermissions(2)
            var var177: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var177 = null
            }

            var177.onClearSelBoxArea = { 
               if ((if (`this$0`.minecraft != null) `this$0`.minecraft.player else null) != null) {
                  MinecraftUtil.sendPacketToServer(
                     EntityAreaClearMessage(`$hitBox`.worldMinX, -64.0, `$hitBox`.worldMinZ, `$hitBox`.worldMaxX, 320.0, `$hitBox`.worldMaxZ)
                  )
                  selBoxes.remove(`$hitBox`)
               }

               Unit.INSTANCE
            }
            var var178: MapContextMenu = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var178 = null
            }

            var178.openSelBoxMenu((int)pMouseX, (int)pMouseY, var45, var157, var54, hitBox)
            return true
         } else {
            if (pButton == 1 && this.isMouseInPanel(pMouseX, pMouseY)) {
               for (pw in this.entityRenderList) {
                  if (pw.screenX - 6 <= (float)pMouseX
                     && (float)pMouseX <= pw.screenX + 6
                     && pw.screenY - 6 <= (float)pMouseY
                     && (float)pMouseY <= pw.screenY + 6) {
                     this.entityMenuTarget = pw.entity
                     this.syncedMenuTarget = null
                     this.entityMenuX = (int)pMouseX
                     this.entityMenuY = (int)pMouseY
                     this.entityMenuVisible = true
                     return true
                  }
               }

               for (var37 in this.syncedPlayerHitEntries) {
                  val var40: ClientSyncedEntityHandler.ClientSyncedPlayer = var37.component1() as ClientSyncedEntityHandler.ClientSyncedPlayer
                  val var47: Float = (var37.component2() as java.lang.Number).floatValue()
                  val var56: Float = (var37.component3() as java.lang.Number).floatValue()
                  if (var47 - 4 <= (float)pMouseX && (float)pMouseX <= var47 + 4 && var56 - 4 <= (float)pMouseY && (float)pMouseY <= var56 + 4) {
                     var10000 = this.minecraft
                     val var110: LocalPlayer = var10000.player
                     val var111: Level = var110.level()
                     val var10001: java.lang.String = var40.uuid.toString()
                     val var62: Player = EntityFindUtil.findPlayer(var111, var10001)
                     this.entityMenuTarget = var62 as Entity
                     this.syncedMenuTarget = if (var62 == null) var40 else null
                     this.entityMenuX = (int)pMouseX
                     this.entityMenuY = (int)pMouseY
                     this.entityMenuVisible = true
                     return true
                  }
               }
            }

            if (this.selMenuVisible) {
               if (this.handleSelMenuClick(pMouseX, pMouseY)) {
                  return true
               } else {
                  this.selMenuVisible = false
                  this.selMenuConfirmClear = false
                  return true
               }
            } else if (this.entityMenuVisible) {
               if (this.handleEntityMenuClick(pMouseX, pMouseY)) {
                  return true
               } else {
                  this.entityMenuVisible = false
                  this.entityMenuTarget = null
                  this.syncedMenuTarget = null
                  return true
               }
            } else {
               var var112: MapContextMenu = this.contextMenu
               if (this.contextMenu == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                  var112 = null
               }

               if (var112.editPanelVisible) {
                  if (pButton == 0) {
                     var var153: MapContextMenu = this.contextMenu
                     if (this.contextMenu == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                        var153 = null
                     }

                     if (var153.editBoxMouseClicked(pMouseX, pMouseY, pButton)) {
                        return true
                     }

                     var var154: MapContextMenu = this.contextMenu
                     if (this.contextMenu == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                        var154 = null
                     }

                     if (var154.handleEditPanelClick(pMouseX, pMouseY)) {
                        return true
                     }
                  }

                  return true
               } else {
                  var var113: MapContextMenu = this.contextMenu
                  if (this.contextMenu == null) {
                     Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                     var113 = null
                  }

                  if (var113.ctxMenuVisible) {
                     var var151: MapContextMenu = this.contextMenu
                     if (this.contextMenu == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                        var151 = null
                     }

                     if (var151.handleContextMenuClick(pMouseX, pMouseY, font, this.width, this.height)) {
                        return true
                     } else {
                        var var152: MapContextMenu = this.contextMenu
                        if (this.contextMenu == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                           var152 = null
                        }

                        var152.closeMenu()
                        return true
                     }
                  } else {
                     var var114: MapContextMenu = this.contextMenu
                     if (this.contextMenu == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                        var114 = null
                     }

                     if (var114.loiterPointMenuVisible) {
                        var var149: MapContextMenu = this.contextMenu
                        if (this.contextMenu == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                           var149 = null
                        }

                        var149.handleLoiterPointMenuClick((int)pMouseX, (int)pMouseY)
                        var var150: MapContextMenu = this.contextMenu
                        if (this.contextMenu == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                           var150 = null
                        }

                        var150.closeLoiterPointMenu()
                        return true
                     } else if (this.connectionMode) {
                        if (pButton == 1) {
                           this.connectionMode = false
                           this.connectingFrom = null
                           return true
                        } else if (pButton == 0 && this.isMouseInPanel(pMouseX, pMouseY)) {
                           val var35: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
                           var var145: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var145 = null
                           }

                           val var44: MapMarker = var145.hitTestMarker(
                              this.markers, pMouseX, pMouseY, this.viewBlockX, this.viewBlockZ, var35, this.mapCenterX, this.mapCenterY
                           )
                           if (var44 != null && !(var44.id == (if (this.connectingFrom != null) this.connectingFrom.id else null))) {
                              val var146: MapMarker = this.connectingFrom
                              val var59: java.util.Set = this.connections.get(var146.id)
                              if (var59 == null || !var59.contains(var44.id)) {
                                 var var67: java.util.Map = this.connections
                                 var var73: Any = var146.id
                                 var var83: Any = var67.get(var73)
                                 var var147: Any
                                 if (var83 == null) {
                                    val var88: Any = LinkedHashSet()
                                    var67.put(var73, var88)
                                    var147 = var88
                                 } else {
                                    var147 = var83
                                 }

                                 (var147 as java.util.Set).add(var44.id)
                                 var67 = this.connections
                                 var73 = var44.id
                                 var83 = var67.get(var73)
                                 if (var83 == null) {
                                    val var90: Any = LinkedHashSet()
                                    var67.put(var73, var90)
                                    var147 = var90
                                 } else {
                                    var147 = var83
                                 }

                                 (var147 as java.util.Set).add(var146.id)
                                 this.saveMarker(var146)
                                 this.saveMarker(var44)
                              }

                              this.connectingFrom = var44
                              return true
                           } else {
                              return true
                           }
                        } else {
                           return true
                        }
                     } else if (this.ctxLinePair != null) {
                        if (pMouseX <= this.ctxLineMenuX + font.width(Component.translatable("context.superbwarfare.tactical_map.disconnect").getString()) + 8
                           && this.ctxLineMenuX <= pMouseX
                           && pMouseY <= this.ctxLineMenuY + 14
                           && this.ctxLineMenuY <= pMouseY) {
                           val var140: Pair = this.ctxLinePair
                           val var58: MapMarker = var140.component1() as MapMarker
                           val var66: MapMarker = var140.component2() as MapMarker
                           val var141: java.util.Set = this.connections.get(var58.id)
                           if (var141 != null) {
                              var141.remove(var66.id)
                           }

                           val var143: java.util.Set = this.connections.get(var66.id)
                           if (var143 != null) {
                              var143.remove(var58.id)
                           }

                           this.saveMarker(var58)
                           this.saveMarker(var66)
                           this.ctxLinePair = null
                           this.ctxLineMenuX = 0
                           this.ctxLineMenuY = 0
                           return true
                        } else {
                           this.ctxLinePair = null
                           this.ctxLineMenuX = 0
                           this.ctxLineMenuY = 0
                           return true
                        }
                     } else if (pButton == 0 && this.isMouseInPanel(pMouseX, pMouseY)) {
                        val var33: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
                        var var137: MapContextMenu = this.contextMenu
                        if (this.contextMenu == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                           var137 = null
                        }

                        val var42: MapMarker = var137.hitTestMarker(
                           this.markers, pMouseX, pMouseY, this.viewBlockX, this.viewBlockZ, var33, this.mapCenterX, this.mapCenterY
                        )
                        if (var42 != null) {
                           this.draggingMarker = var42
                           this.dragOffsetX = this.mapCenterX + (var42.x - this.viewBlockX) * var33 - pMouseX
                           this.dragOffsetY = this.mapCenterY + (var42.z - this.viewBlockZ) * var33 - pMouseY
                           return true
                        } else if (this.hitTestLoiterPoint(pMouseX, pMouseY)) {
                           this.draggingLoiterPoint = true
                           val var138: LocalPlayer = localPlayer
                           val var65: Entity = if (var138 != null) var138.getVehicle() else null
                           val var139: VehicleEntity = var65 as? VehicleEntity
                           if ((var65 as? VehicleEntity) == null) {
                              return true
                           } else {
                              this.loiterDragOffX = this.mapCenterX + (var139.loiterCenterX - this.viewBlockX) * var33 - pMouseX
                              this.loiterDragOffY = this.mapCenterY + (var139.loiterCenterZ - this.viewBlockZ) * var33 - pMouseY
                              return true
                           }
                        } else if (Screen.hasShiftDown()) {
                           this.selMenuVisible = false
                           this.selectionDragging = true
                           this.selDragStartX = (float)pMouseX
                           this.selDragStartY = (float)pMouseY
                           this.selDragEndX = (float)pMouseX
                           this.selDragEndY = (float)pMouseY
                           return true
                        } else {
                           this.isDragging = true
                           this.lastMouseX = pMouseX
                           this.lastMouseY = pMouseY
                           return true
                        }
                     } else if (pButton == 1 && this.isMouseInPanel(pMouseX, pMouseY)) {
                        val var32: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
                        val var41: Int = (int)(this.viewBlockX + (pMouseX - this.mapCenterX) / var32)
                        val var48: Int = (int)(this.viewBlockZ + (pMouseY - this.mapCenterY) / var32)
                        var var115: MapContextMenu = this.contextMenu
                        if (this.contextMenu == null) {
                           Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                           var115 = null
                        }

                        val var57: MapMarker = var115.hitTestMarker(
                           this.markers, pMouseX, pMouseY, this.viewBlockX, this.viewBlockZ, var32, this.mapCenterX, this.mapCenterY
                        )
                        if (var57 != null) {
                           var var136: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var136 = null
                           }

                           var136.openMarkerMenu((int)pMouseX, (int)pMouseY, var57)
                           return true
                        } else if (this.hitTestLoiterPoint(pMouseX, pMouseY)) {
                           var var135: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var135 = null
                           }

                           var135.openLoiterPointMenu((int)pMouseX, (int)pMouseY)
                           return true
                        } else {
                           for (var71 in this.getValidConnections()) {
                              val var77: MapMarker = var71.component1() as MapMarker
                              val wY: MapMarker = var71.component2() as MapMarker
                              if (this.hitTestLine(
                                 pMouseX,
                                 pMouseY,
                                 (double)this.mapCenterX + ((double)var77.x - this.viewBlockX) * var32,
                                 (double)this.mapCenterY + ((double)var77.z - this.viewBlockZ) * var32,
                                 (double)this.mapCenterX + ((double)wY.x - this.viewBlockX) * var32,
                                 (double)this.mapCenterY + ((double)wY.z - this.viewBlockZ) * var32
                              )) {
                                 this.ctxLinePair = TuplesKt.to(var77, wY)
                                 this.ctxLineMenuX = (int)pMouseX + 8
                                 this.ctxLineMenuY = (int)pMouseY
                                 return true
                              }
                           }

                           var10000 = this.minecraft
                           val var117: LocalPlayer = var10000.player
                           val var64: Level = var117.level()
                           val var72: LevelChunk = var64.getChunk(var41 shr 4, var48 shr 4)
                           val var118: Int
                           if (var72 != null && !var72.isEmpty()) {
                              var118 = var64.getHeight(Types.WORLD_SURFACE, var41, var48)
                           } else {
                              val var119: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight(var41, var48)
                              if (var119 != null) {
                                 var118 = var119
                              } else {
                                 var10000 = this.minecraft
                                 val var121: LocalPlayer = var10000.player
                                 var118 = var121.getBlockY()
                              }
                           }

                           var var122: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var122 = null
                           }

                           var122.missileWeapons = CollectionsKt.emptyList()
                           var var123: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var123 = null
                           }

                           var123.onMissileStrike = null
                           val var124: LocalPlayer = localPlayer
                           val sourceVehicles: Entity = if (var124 != null) var124.getVehicle() else null
                           val var86: VehicleEntity = sourceVehicles as? VehicleEntity
                           val var93: java.util.List = this.getSelectedVehicles()
                           if (!var93.isEmpty()) {
                              val var95: java.util.List = MissileWeaponHelper.aggregateWeapons$default(
                                 MissileWeaponHelper.INSTANCE, var93, null, false, true, 0.0, 16, null
                              )
                              if (!var95.isEmpty()) {
                                 val var101: java.lang.Iterable = var95
                                 val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var95, 10))

                                 for (`item$iv$iv` in var101) {
                                    `destination$iv$iv`.add(
                                       MapContextMenu.MissileWeaponEntry(
                                          (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).weaponName,
                                          StringsKt.replace$default(
                                             (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).displayNameBase,
                                             "%1$s",
                                             "×${(`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).totalAmmo}",
                                             false,
                                             4,
                                             null
                                          ),
                                          (`item$iv$iv` as MissileWeaponHelper.AggregatedWeapon).totalAmmo
                                       )
                                    )
                                 }

                                 val weapons: java.util.List = `destination$iv$iv` as java.util.List
                                 var var125: MapContextMenu = this.contextMenu
                                 if (this.contextMenu == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                                    var125 = null
                                 }

                                 var125.missileWeapons = weapons
                                 var var126: MapContextMenu = this.contextMenu
                                 if (this.contextMenu == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                                    var126 = null
                                 }

                                 var126.onDirectAttack = { weaponName: java.lang.String ->
                                    val `$this$mapTo$iv$iv`: java.util.Iterator = `$groundWeapons`.iterator()

                                    var var10000: Any
                                    while (true) {
                                       if (`$this$mapTo$iv$iv`.hasNext()) {
                                          val `destination$iv$iv`: Any = `$this$mapTo$iv$iv`.next()
                                          if (!((`destination$iv$iv` as MissileWeaponHelper.AggregatedWeapon).weaponName == weaponName)) {
                                             continue
                                          }

                                          var10000 = `destination$iv$iv`
                                          break
                                       }

                                       var10000 = null
                                       break
                                    }

                                    `this$0`.attackHandler.maxGuidedRange = if (var10000 as MissileWeaponHelper.AggregatedWeapon != null)
                                       (var10000 as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange
                                       else
                                       2048.0
                                       val `$this$map$iv`: java.lang.Iterable = `$sourceVehicles`
                                    var var15: AttackModeHandler = `this$0`.attackHandler
                                    val var22: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

                                    for (var12 in `$this$map$iv`) {
                                       var22.add((var12 as VehicleEntity).position())
                                    }

                                    var15.sourcePositions = var22 as java.util.List
                                    val var19: java.lang.Iterable = `$weapons`
                                    var15 = `this$0`.attackHandler
                                    val var23: java.util.Iterator = var19.iterator()

                                    while (true) {
                                       if (var23.hasNext()) {
                                          val var25: Any = var23.next()
                                          if (!((var25 as MapContextMenu.MissileWeaponEntry).weaponName == weaponName)) {
                                             continue
                                          }

                                          var10000 = var25
                                          break
                                       }

                                       var10000 = null
                                       break
                                    }

                                    var15.enterDirectMode(
                                       weaponName,
                                       if (var10000 as MapContextMenu.MissileWeaponEntry != null)
                                          (var10000 as MapContextMenu.MissileWeaponEntry).ammoCount
                                          else
                                          0
                                    )
                                    Unit.INSTANCE
                                 }
                                 var var127: MapContextMenu = this.contextMenu
                                 if (this.contextMenu == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                                    var127 = null
                                 }

                                 var127.onQueueAttack = { weaponName: java.lang.String ->
                                    val `$i$f$map`: java.util.Iterator = `$sourceVehicles`.iterator()

                                    var var10000: Any
                                    while (true) {
                                       if (`$i$f$map`.hasNext()) {
                                          val `$this$mapTo$iv$iv`: Any = `$i$f$map`.next()
                                          if (!(`$this$mapTo$iv$iv` as VehicleEntity).gunDataMap.containsKey(weaponName)) {
                                             continue
                                          }

                                          var10000 = `$this$mapTo$iv$iv`
                                          break
                                       }

                                       var10000 = null
                                       break
                                    }

                                    val firstVeh: VehicleEntity = var10000 as VehicleEntity
                                    val var21: java.util.Iterator = `$groundWeapons`.iterator()

                                    while (true) {
                                       if (var21.hasNext()) {
                                          val var23: Any = var21.next()
                                          if (!((var23 as MissileWeaponHelper.AggregatedWeapon).weaponName == weaponName)) {
                                             continue
                                          }

                                          var10000 = var23
                                          break
                                       }

                                       var10000 = null
                                       break
                                    }

                                    `this$0`.attackHandler.maxGuidedRange = if (var10000 as MissileWeaponHelper.AggregatedWeapon != null)
                                       (var10000 as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange
                                       else
                                       2048.0
                                       val var18: java.lang.Iterable = `$sourceVehicles`
                                    val var15: AttackModeHandler = `this$0`.attackHandler
                                    val var24: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var18, 10))

                                    for (`item$iv$iv` in var18) {
                                       var24.add((`item$iv$iv` as VehicleEntity).position())
                                    }

                                    var15.sourcePositions = var24 as java.util.List
                                    `this$0`.attackHandler.enterQueueMode(weaponName, firstVeh)
                                    Unit.INSTANCE
                                 }
                                 var var128: MapContextMenu = this.contextMenu
                                 if (this.contextMenu == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                                    var128 = null
                                 }

                                 var128.onRangeBombardment = { weaponName: java.lang.String ->
                                    val `$this$mapTo$iv$iv`: java.util.Iterator = `$groundWeapons`.iterator()

                                    var var10000: Any
                                    while (true) {
                                       if (`$this$mapTo$iv$iv`.hasNext()) {
                                          val `destination$iv$iv`: Any = `$this$mapTo$iv$iv`.next()
                                          if (!((`destination$iv$iv` as MissileWeaponHelper.AggregatedWeapon).weaponName == weaponName)) {
                                             continue
                                          }

                                          var10000 = `destination$iv$iv`
                                          break
                                       }

                                       var10000 = null
                                       break
                                    }

                                    `this$0`.attackHandler.maxGuidedRange = if (var10000 as MissileWeaponHelper.AggregatedWeapon != null)
                                       (var10000 as MissileWeaponHelper.AggregatedWeapon).maxGuidedRange
                                       else
                                       2048.0
                                       val `$this$map$iv`: java.lang.Iterable = `$sourceVehicles`
                                    var var15: AttackModeHandler = `this$0`.attackHandler
                                    val var22: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

                                    for (var12 in `$this$map$iv`) {
                                       var22.add((var12 as VehicleEntity).position())
                                    }

                                    var15.sourcePositions = var22 as java.util.List
                                    val var19: java.lang.Iterable = `$weapons`
                                    var15 = `this$0`.attackHandler
                                    val var23: java.util.Iterator = var19.iterator()

                                    while (true) {
                                       if (var23.hasNext()) {
                                          val var25: Any = var23.next()
                                          if (!((var25 as MapContextMenu.MissileWeaponEntry).weaponName == weaponName)) {
                                             continue
                                          }

                                          var10000 = var25
                                          break
                                       }

                                       var10000 = null
                                       break
                                    }

                                    var15.enterBombardmentMode(
                                       weaponName,
                                       if (var10000 as MapContextMenu.MissileWeaponEntry != null)
                                          (var10000 as MapContextMenu.MissileWeaponEntry).ammoCount
                                          else
                                          0
                                    )
                                    Unit.INSTANCE
                                 }
                                 var var129: MapContextMenu = this.contextMenu
                                 if (this.contextMenu == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                                    var129 = null
                                 }

                                 var129.onMissileStrike = null
                              }
                           }

                           var var130: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var130 = null
                           }

                           var130.canCruiseHere = false
                           var var131: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var131 = null
                           }

                           var131.onCruiseHere = null
                           if (var86 != null && var86.computed().engineType === EngineType.AIRCRAFT) {
                              var var132: MapContextMenu = this.contextMenu
                              if (this.contextMenu == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                                 var132 = null
                              }

                              var132.canCruiseHere = true
                              var var133: MapContextMenu = this.contextMenu
                              if (this.contextMenu == null) {
                                 Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                                 var133 = null
                              }

                              var133.onCruiseHere = { worldX: Int, worldZ: Int ->
                                 val cachedH: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight(worldX, worldZ)
                                 val var4: Pair = if (cachedH != null) TuplesKt.to((float)(cachedH + 200), true) else TuplesKt.to(0.0F, false)
                                 MinecraftUtil.sendPacketToServer(
                                    LoiterConfigMessage(
                                       (float)worldX,
                                       (var4.component1() as java.lang.Number).floatValue(),
                                       (float)worldZ,
                                       (float)`$riddenVehicle`.loiterRadius,
                                       true,
                                       var4.component2() as java.lang.Boolean
                                    )
                                 )
                                 Unit.INSTANCE
                              }
                           }

                           var var134: MapContextMenu = this.contextMenu
                           if (this.contextMenu == null) {
                              Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                              var134 = null
                           }

                           var134.openMapMenu((int)pMouseX, (int)pMouseY, var41, var118, var48)
                           return true
                        }
                     } else {
                        return super.mouseClicked(pMouseX, pMouseY, pButton)
                     }
                  }
               }
            }
         }
      }
   }

   public open fun mouseDragged(pMouseX: Double, pMouseY: Double, pButton: Int, pDragX: Double, pDragY: Double): Boolean {
      if (this.selectionDragging && pButton == 0) {
         this.selDragEndX = (float)pMouseX
         this.selDragEndY = (float)pMouseY
         return true
      } else if (this.draggingMarker != null && pButton == 0) {
         val var19: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
         val var21: MapMarker = this.draggingMarker
         val sx: Double = pMouseX + this.dragOffsetX
         val sy: Double = pMouseY + this.dragOffsetY
         var21.x = (int)(this.viewBlockX + (sx - (double)this.mapCenterX) / var19)
         var21.z = (int)(this.viewBlockZ + (sy - (double)this.mapCenterY) / var19)
         val h: java.lang.Short = TacticalMapCache.INSTANCE.getCachedHeight(var21.x, var21.z)
         if (h != null) {
            var21.y = h
         }

         return true
      } else if (this.draggingLoiterPoint && pButton == 0) {
         val var18: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
         val var10000: LocalPlayer = localPlayer
         if ((if (var10000 != null) var10000.getVehicle() else null) !is VehicleEntity) {
            return true
         } else {
            val sxx: Double = pMouseX + this.loiterDragOffX
            val syx: Double = pMouseY + this.loiterDragOffY
            this.loiterDragNewX = this.viewBlockX + (sxx - this.mapCenterX) / var18
            this.loiterDragNewZ = this.viewBlockZ + (syx - this.mapCenterY) / var18
            return true
         }
      } else if (this.isDragging && pButton == 0) {
         this.followPlayer = false
         savedFollowPlayer = false
         val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
         this.viewBlockX = this.viewBlockX - (pMouseX - this.lastMouseX) / scale
         this.viewBlockZ = this.viewBlockZ - (pMouseY - this.lastMouseY) / scale
         this.lastMouseX = pMouseX
         this.lastMouseY = pMouseY
         return true
      } else {
         return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY)
      }
   }

   public open fun mouseReleased(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
      if (this.selectionDragging && pButton == 0) {
         this.selectionDragging = false
         val var37: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
         val var38: Float = Math.min(this.selDragStartX, this.selDragEndX)
         val var39: Float = Math.max(this.selDragStartX, this.selDragEndX)
         val minSY: Float = Math.min(this.selDragStartY, this.selDragEndY)
         val maxSY: Float = Math.max(this.selDragStartY, this.selDragEndY)
         if (var39 - var38 > 4.0F && maxSY - minSY > 4.0F) {
            val wMinX: Double = this.viewBlockX + (var38 - this.mapCenterX) / var37
            val wMinZ: Double = this.viewBlockZ + (minSY - this.mapCenterY) / var37
            val wMaxX: Double = this.viewBlockX + (var39 - this.mapCenterX) / var37
            val wMaxZ: Double = this.viewBlockZ + (maxSY - this.mapCenterY) / var37
            selBoxes.add(
               TacticalMapScreen.Companion.SelBox(
                  Companion.nextSelBoxId(), Math.min(wMinX, wMaxX), Math.min(wMinZ, wMaxZ), Math.max(wMinX, wMaxX), Math.max(wMinZ, wMaxZ)
               )
            )
            val boxMinX: Double = Math.min(wMinX, wMaxX)
            val boxMaxX: Double = Math.max(wMinX, wMaxX)
            val boxMinZ: Double = Math.min(wMinZ, wMaxZ)
            val boxMaxZ: Double = Math.max(wMinZ, wMaxZ)
            if (this.minecraft == null || this.minecraft.player == null) {
               return true
            }

            val var42: Level = this.minecraft.player.level()
            if (var42 == null) {
               return true
            }

            for (e in ClientSyncedEntityHandler.getSyncedFriendlyEntities(var42)) {
               if (e is VehicleEntity) {
                  var `$this$none$iv`: Double = (e as VehicleEntity).getX()
                  if (boxMinX <= `$this$none$iv` && `$this$none$iv` <= boxMaxX) {
                     `$this$none$iv` = (e as VehicleEntity).getZ()
                     if (boxMinZ <= `$this$none$iv` && `$this$none$iv` <= boxMaxZ) {
                        val var41: java.lang.Iterable = selectedEntities
                        var var43: Boolean
                        if (selectedEntities is java.util.Collection && selectedEntities.isEmpty()) {
                           var43 = true
                        } else {
                           run label147@{
                              for (`element$iv` in var41) {
                                 if ((`element$iv` as Entity).getId() == (e as VehicleEntity).getId()) {
                                    var43 = false
                                    return@label147
                                 }
                              }

                              var43 = true
                           }
                        }

                        if (var43) {
                           selectedEntities.add(e)
                        }
                     }
                  }
               }
            }
         }

         return true
      } else if (pButton == 0) {
         this.isDragging = false
         if (this.draggingMarker != null) {
            this.saveMarker(this.draggingMarker)
         }

         this.draggingMarker = null
         if (this.draggingLoiterPoint) {
            this.draggingLoiterPoint = false
            this.loiterDragExpireTime = System.currentTimeMillis() + 500
            val var10000: LocalPlayer = localPlayer
            val var7: Entity = if (var10000 != null) var10000.getVehicle() else null
            val vehicle: VehicleEntity = var7 as? VehicleEntity
            if ((var7 as? VehicleEntity) != null) {
               MinecraftUtil.sendPacketToServer(
                  LoiterConfigMessage(
                     (float)this.loiterDragNewX, (float)vehicle.loiterCenterY, (float)this.loiterDragNewZ, (float)vehicle.loiterRadius, true, false
                  )
               )
            }
         }

         return true
      } else {
         return super.mouseReleased(pMouseX, pMouseY, pButton)
      }
   }

   public open fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
      if (this.isMouseInPanel(mouseX, mouseY)) {
         val oldScale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
         this.zoom = RangesKt.coerceIn(this.zoom * (1.0 + scrollY * 0.15), 0.05, 20.0)
         val newScale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
         if (!this.followPlayer) {
            this.viewBlockX = this.viewBlockX + (mouseX - this.mapCenterX) * (1.0 / oldScale - 1.0 / newScale)
            this.viewBlockZ = this.viewBlockZ + (mouseY - this.mapCenterY) * (1.0 / oldScale - 1.0 / newScale)
         }

         DisplayConfig.TACTICAL_MAP_ZOOM.set(this.zoom)
         return true
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
      }
   }

   private fun isMouseInPanel(mx: Double, my: Double): Boolean {
      return mx >= this.mapLeft && mx <= this.mapLeft + this.mapAreaW && my >= this.mapTop && my <= this.mapTop + this.mapAreaH
   }

   private fun hitTestLoiterPoint(mx: Double, my: Double): Boolean {
      val var10000: LocalPlayer = localPlayer
      if (var10000 == null) {
         return false
      } else {
         val var8: Entity = var10000.getVehicle()
         val var13: VehicleEntity = var8 as? VehicleEntity
         if ((var8 as? VehicleEntity) == null) {
            return false
         } else if (var13.loiterActive && var13.computed().engineType === EngineType.AIRCRAFT) {
            val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(this.zoom)
            val ax: Double = this.mapCenterX + (var13.loiterCenterX - this.viewBlockX) * scale
            val ay: Double = this.mapCenterY + (var13.loiterCenterZ - this.viewBlockZ) * scale
            return mx >= ax - 4 && mx <= ax + 4 && my >= ay - 13 && my <= ay
         } else {
            return false
         }
      }
   }

   public open fun keyPressed(pKeyCode: Int, pScanCode: Int, pModifiers: Int): Boolean {
      var var10000: MapContextMenu = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      if (var10000.editPanelVisible) {
         var10000 = this.contextMenu
         if (this.contextMenu == null) {
            Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
            var10000 = null
         }

         if (var10000.editBoxKeyPressed(pKeyCode, pScanCode, pModifiers)) {
            return true
         } else if (pKeyCode == 256) {
            var10000 = this.contextMenu
            if (this.contextMenu == null) {
               Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
               var10000 = null
            }

            var10000.closeEditPanel()
            return true
         } else {
            return true
         }
      } else {
         if (pKeyCode == 261) {
            if (this.hoveredSelBox != null) {
               selBoxes.remove(this.hoveredSelBox)
               this.hoveredSelBox = null
               return true
            }

            if (this.hoveredLoiterPoint) {
               val var28: LocalPlayer = localPlayer
               val var19: Entity = if (var28 != null) var28.getVehicle() else null
               val var17: VehicleEntity = var19 as? VehicleEntity
               if ((var19 as? VehicleEntity) != null) {
                  MinecraftUtil.sendPacketToServer(
                     LoiterConfigMessage(
                        (float)var17.loiterCenterX, (float)var17.loiterCenterY, (float)var17.loiterCenterZ, (float)var17.loiterRadius, false, false
                     )
                  )
               }

               return true
            }

            if (this.hoveredLine != null) {
               val var25: Pair = this.hoveredLine
               val var18: MapMarker = var25.component1() as MapMarker
               val var20: MapMarker = var25.component2() as MapMarker
               val var26: java.util.Set = this.connections.get(var18.id)
               if (var26 != null) {
                  var26.remove(var20.id)
               }

               val var27: java.util.Set = this.connections.get(var20.id)
               if (var27 != null) {
                  var27.remove(var18.id)
               }

               this.saveMarker(var18)
               this.saveMarker(var20)
               this.hoveredLine = null
               return true
            }

            if (this.hoveredMarker != null && this.draggingMarker == null) {
               var10000 = this.contextMenu
               if (this.contextMenu == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
                  var10000 = null
               }

               if (!var10000.ctxMenuVisible) {
                  val var22: MapMarker = this.hoveredMarker
                  val m: MapMarker = var22
                  var var23: java.util.Set = this.connections.get(var22.id)
                  if (var23 == null) {
                     var23 = SetsKt.emptySet()
                  }

                  for (otherId in var23) {
                     val otherConns: java.util.Set = this.connections.get(otherId)
                     if (otherConns != null && otherConns.remove(m.id)) {
                        val var12: java.util.Iterator = this.markers.iterator()

                        while (true) {
                           if (!var12.hasNext()) {
                              var24 = null
                              break
                           }

                           val var13: Any = var12.next()
                           if ((var13 as MapMarker).id == otherId) {
                              var24 = var13
                              break
                           }
                        }

                        val other: MapMarker = var24 as MapMarker
                        if (var24 as MapMarker != null) {
                           this.saveMarker(other)
                        }
                     }
                  }

                  this.connections.remove(m.id)
                  this.markers.remove(m)
                  this.deleteMarkerFile(m)
                  this.hoveredMarker = null
                  return true
               }
            }
         }

         if (pKeyCode != ModKeyMappings.TOGGLE_TACTICAL_MAP.getKey().getValue() && pKeyCode != 256) {
            return super.keyPressed(pKeyCode, pScanCode, pModifiers)
         } else {
            this.onClose()
            return true
         }
      }
   }

   public open fun charTyped(pCodePoint: Char, pModifiers: Int): Boolean {
      var var10000: MapContextMenu = this.contextMenu
      if (this.contextMenu == null) {
         Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
         var10000 = null
      }

      if (var10000.editPanelVisible) {
         var10000 = this.contextMenu
         if (this.contextMenu == null) {
            Intrinsics.throwUninitializedPropertyAccessException("contextMenu")
            var10000 = null
         }

         return var10000.editBoxCharTyped(pCodePoint, pModifiers)
      } else {
         return super.charTyped(pCodePoint, pModifiers)
      }
   }

   private fun renderAttackCursor(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      val var10000: AttackModeHandler = this.attackHandler
      val var10004: Minecraft = this.minecraft
      val var4: Font = var10004.font
      var10000.renderAttackCursor(guiGraphics, mouseX, mouseY, var4, this.viewBlockX, this.viewBlockZ, this.mapCenterX, this.mapCenterY, this.zoom)
   }

   private fun renderQueueTargets(guiGraphics: GuiGraphics, player: Player) {
      val var10000: AttackModeHandler = this.attackHandler
      val var10002: Double = this.viewBlockX
      val var10003: Double = this.viewBlockZ
      val var10004: Float = this.mapCenterX
      val var10005: Float = this.mapCenterY
      val var10006: Double = this.zoom
      val var10007: Minecraft = this.minecraft
      val var3: Font = var10007.font
      var10000.renderQueueTargets(guiGraphics, var10002, var10003, var10004, var10005, var10006, var3)
   }

   private fun renderQueueMenu(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      val var10000: AttackModeHandler = this.attackHandler
      val var10004: Minecraft = this.minecraft
      val var4: Font = var10004.font
      var10000.renderQueueMenu(guiGraphics, mouseX, mouseY, var4, this.width, this.height)
   }

   private fun fireMissileAt(worldX: Int, worldY: Int, worldZ: Int) {
      val var10000: java.lang.String = this.attackHandler.weaponName
      if (var10000 != null) {
         var var8: VehicleEntity = this.findFirstVehicleWithWeapon(var10000)
         if (var8 == null) {
            val var9: LocalPlayer = localPlayer
            val var7: Entity = if (var9 != null) var9.getVehicle() else null
            var8 = var7 as? VehicleEntity
            if ((var7 as? VehicleEntity) == null) {
               return
            }
         }

         val var10001: LocalPlayer = localPlayer
         MinecraftUtil.sendPacketToServer(
            VehicleFireMessage(
               null,
               Vector3f((float)worldX, (float)worldY + 1.5F, (float)worldZ),
               var10000,
               if (var8 != (if (var10001 != null) var10001.getVehicle() else null)) var8.getId() else null
            )
         )
      }
   }

   private fun handleAttackModeClick(mouseX: Double, mouseY: Double, button: Int): Boolean {
      val var10000: AttackModeHandler = this.attackHandler
      val var10004: Boolean = this.isMouseInPanel(mouseX, mouseY)
      val var10005: Double = this.viewBlockX
      val var10006: Double = this.viewBlockZ
      val var10007: Float = this.mapCenterX
      val var10008: Float = this.mapCenterY
      val var10009: Double = this.zoom
      val var10010: Minecraft = this.minecraft
      val var6: LocalPlayer = var10010.player
      val var7: Level = var6.level()
      return var10000.handleClick(mouseX, mouseY, button, var10004, var10005, var10006, var10007, var10008, var10009, var7)
   }

   private fun handleQueueMenuClick(mouseX: Double, mouseY: Double): Boolean {
      val var10000: AttackModeHandler = this.attackHandler
      val var10003: Minecraft = this.minecraft
      val var5: Font = var10003.font
      return var10000.handleQueueMenuClick(mouseX, mouseY, var5, this.width, this.height)
   }

   private fun currentAttackAmmo(): Int {
      val var10000: java.lang.String = this.attackHandler.weaponName
      return if (var10000 == null) 0 else MissileWeaponHelper.INSTANCE.queryWeaponAmmo(var10000, this.getSelectedVehicles())
   }

   public open fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
   }

   public companion object {
      private final var savedFollowPlayer: Boolean
      private final var savedViewX: Double
      private final var savedViewZ: Double
      private final var savedZoom: Double
      public final val selBoxes: MutableList<com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox>
      private final var selBoxIdCounter: Long
      public final val selectedEntities: MutableList<Entity>
      private final val COMPASS_ROSE: ResourceLocation
      private final val PLAYER_MARKER: ResourceLocation
      private final val TEAMMATE_MARKER: ResourceLocation
      private final val POSITION_MARKER: ResourceLocation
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
      private final val RADAR_ICON: ResourceLocation
      private final val PLAYER_DIRECTION: ResourceLocation
      private final val ATTACK_CURSOR: ResourceLocation
      private final val TARGET_FRAME: ResourceLocation
      private final val TARGET_POS: ResourceLocation
      private final val CRUISE_MARKER: ResourceLocation
      private final val SEL_TARGET: ResourceLocation

      public fun nextSelBoxId(): Long {
         val var1: Long = TacticalMapScreen.selBoxIdCounter
         TacticalMapScreen.selBoxIdCounter = var1 + 1L
         return var1
      }

      public data class SelBox(id: Long, worldMinX: Double, worldMinZ: Double, worldMaxX: Double, worldMaxZ: Double) {
         public final val id: Long
         public final val worldMinX: Double
         public final val worldMinZ: Double
         public final val worldMaxX: Double
         public final val worldMaxZ: Double

         init {
            this.id = id
            this.worldMinX = worldMinX
            this.worldMinZ = worldMinZ
            this.worldMaxX = worldMaxX
            this.worldMaxZ = worldMaxZ
         }

         public operator fun component1(): Long {
            return this.id
         }

         public operator fun component2(): Double {
            return this.worldMinX
         }

         public operator fun component3(): Double {
            return this.worldMinZ
         }

         public operator fun component4(): Double {
            return this.worldMaxX
         }

         public operator fun component5(): Double {
            return this.worldMaxZ
         }

         public fun copy(
            id: Long = this.id,
            worldMinX: Double = this.worldMinX,
            worldMinZ: Double = this.worldMinZ,
            worldMaxX: Double = this.worldMaxX,
            worldMaxZ: Double = this.worldMaxZ
         ): com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox {
            return TacticalMapScreen.Companion.SelBox(id, worldMinX, worldMinZ, worldMaxX, worldMaxZ)
         }

         public override fun toString(): String {
            return "SelBox(id=${this.id}, worldMinX=${this.worldMinX}, worldMinZ=${this.worldMinZ}, worldMaxX=${this.worldMaxX}, worldMaxZ=${this.worldMaxZ})"
         }

         public override fun hashCode(): Int {
            return (
                     ((java.lang.Long.hashCode(this.id) * 31 + java.lang.Double.hashCode(this.worldMinX)) * 31 + java.lang.Double.hashCode(this.worldMinZ))
                           * 31
                        + java.lang.Double.hashCode(this.worldMaxX)
                  )
                  * 31
               + java.lang.Double.hashCode(this.worldMaxZ)
            }

         public override operator fun equals(other: Any?): Boolean {
            label46@
            if (this === other) {
               return true
            } else {
               return other is TacticalMapScreen.Companion.SelBox
                  && this.id == (other as TacticalMapScreen.Companion.SelBox).id
                  && java.lang.Double.compare(this.worldMinX, (other as TacticalMapScreen.Companion.SelBox).worldMinX) == 0
                  && java.lang.Double.compare(this.worldMinZ, (other as TacticalMapScreen.Companion.SelBox).worldMinZ) == 0
                  && java.lang.Double.compare(this.worldMaxX, (other as TacticalMapScreen.Companion.SelBox).worldMaxX) == 0
                  && java.lang.Double.compare(this.worldMaxZ, (other as TacticalMapScreen.Companion.SelBox).worldMaxZ) == 0
               }
         }
      }
   }

   private data class EntityMissileWeapon(weaponName: String,
      displayName: String,
      ammoCount: Int,
      lockEntity: Boolean,
      inRange: Boolean = true,
      maxGuidedRange: Double = 2048.0
   ) {
      public final val weaponName: String
      public final val displayName: String
      public final val ammoCount: Int
      public final val lockEntity: Boolean
      public final val inRange: Boolean
      public final val maxGuidedRange: Double

      init {
         this.weaponName = weaponName
         this.displayName = displayName
         this.ammoCount = ammoCount
         this.lockEntity = lockEntity
         this.inRange = inRange
         this.maxGuidedRange = maxGuidedRange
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

      public operator fun component4(): Boolean {
         return this.lockEntity
      }

      public operator fun component5(): Boolean {
         return this.inRange
      }

      public operator fun component6(): Double {
         return this.maxGuidedRange
      }

      public fun copy(
         weaponName: String = this.weaponName,
         displayName: String = this.displayName,
         ammoCount: Int = this.ammoCount,
         lockEntity: Boolean = this.lockEntity,
         inRange: Boolean = this.inRange,
         maxGuidedRange: Double = this.maxGuidedRange
      ): com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.EntityMissileWeapon {
         return TacticalMapScreen.EntityMissileWeapon(weaponName, displayName, ammoCount, lockEntity, inRange, maxGuidedRange)
      }

      public override fun toString(): String {
         return "EntityMissileWeapon(weaponName=${this.weaponName}, displayName=${this.displayName}, ammoCount=${this.ammoCount}, lockEntity=${this.lockEntity}, inRange=${this.inRange}, maxGuidedRange=${this.maxGuidedRange})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((this.weaponName.hashCode() * 31 + this.displayName.hashCode()) * 31 + Integer.hashCode(this.ammoCount)) * 31
                              + java.lang.Boolean.hashCode(this.lockEntity)
                        )
                        * 31
                     + java.lang.Boolean.hashCode(this.inRange)
               )
               * 31
            + java.lang.Double.hashCode(this.maxGuidedRange)
         }

      public override operator fun equals(other: Any?): Boolean {
         label52@
         if (this === other) {
            return true
         } else {
            return other is TacticalMapScreen.EntityMissileWeapon
               && this.weaponName == (other as TacticalMapScreen.EntityMissileWeapon).weaponName
               && this.displayName == (other as TacticalMapScreen.EntityMissileWeapon).displayName
               && this.ammoCount == (other as TacticalMapScreen.EntityMissileWeapon).ammoCount
               && this.lockEntity == (other as TacticalMapScreen.EntityMissileWeapon).lockEntity
               && this.inRange == (other as TacticalMapScreen.EntityMissileWeapon).inRange
               && java.lang.Double.compare(this.maxGuidedRange, (other as TacticalMapScreen.EntityMissileWeapon).maxGuidedRange) == 0
            }
      }
   }
}
