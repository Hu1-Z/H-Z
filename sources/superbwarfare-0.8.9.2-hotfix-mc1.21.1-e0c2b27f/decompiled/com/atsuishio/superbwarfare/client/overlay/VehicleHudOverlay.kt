package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.animation.AnimationCurves
import com.atsuishio.superbwarfare.client.animation.AnimationTimer
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.NBTTool
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import java.util.ArrayList
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Math
import top.theillusivec4.curios.api.CuriosApi

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nVehicleHudOverlay.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleHudOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,811:1\n1563#2:812\n1634#2,3:813\n*S KotlinDebug\n*F\n+ 1 VehicleHudOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay\n*L\n459#1:812\n459#1:813,3\n*E\n"])
public object VehicleHudOverlay : CommonOverlay("vehicle_hud") {
   public const val ANIMATION_TIME: Int = 300
   private final val ARMOR: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/armor.png")
   private final val ENERGY: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/energy.png")
   private final val VALUE_BAR: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/value_bar.png")
   private final val VALUE_FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/value_frame.png")
   private final val DRIVER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/driver.png")
   private final val PASSENGER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/passenger.png")
   private final val SELECTED: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/weapon/frame/selected.png")
   private final val SWITCH_AMMO: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/weapon/frame/switch_ammo.png")
   private final val NUMBER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/weapon/frame/number.png")
   private final val FRACTION: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/weapon/frame/fraction.png")
   private final val PLUS: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/weapon/frame/plus.png")
   private final val FRAMES: Array<ResourceLocation>
   private final val HIT_MARKER: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/hit_marker.png")
   private final val HIT_MARKER_VEHICLE: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/hit_marker_vehicle.png")
   private final val HEADSHOT_MARKER: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/headshot_marker.png")
   private final val KILL_MARKER_1: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_1.png")
   private final val KILL_MARKER_2: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_2.png")
   private final val KILL_MARKER_3: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_3.png")
   private final val KILL_MARKER_4: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_4.png")
   private final val WEAPON_SLOTS_TIMER: Array<AnimationTimer>
   private final val WEAPON_INDEX_UPDATE_TIMER: AnimationTimer = AnimationTimer(300L, 0L, 2, null).animation(AnimationCurves.EASE_OUT_CIRC)
   private final var wasRenderingWeapons: Boolean
   private final var oldWeaponIndex: Int
   private final var oldRenderWeaponIndex: Int

   public override fun RenderContext.render() {
      if (!this.shouldRenderHud(`$this$render`.player as Player)) {
         wasRenderingWeapons = false
      } else {
         val entity: Entity = `$this$render`.player.getVehicle()
         if (entity is VehicleEntity) {
            val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
            poseStack.pushPose()
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            val compatHeight: Int = this.getArmorPlateCompatHeight(`$this$render`.player as Player)
            if ((entity as VehicleEntity).hasEnergyStorage()) {
               val health: Float = (entity as VehicleEntity).energy
               val maxHealth: Float = (entity as VehicleEntity).maxEnergy
               RenderHelper.preciseBlit(
                  `$this$render`.guiGraphics,
                  ENERGY,
                  10.0F,
                  (float)(`$this$render`.screenHeight - 22 - compatHeight),
                  100.0F,
                  0.0F,
                  0.0F,
                  8.0F,
                  8.0F,
                  8.0F,
                  8.0F
               )
               RenderHelper.preciseBlit(
                  `$this$render`.guiGraphics,
                  VALUE_FRAME,
                  20.0F,
                  (float)(`$this$render`.screenHeight - 21 - compatHeight),
                  100.0F,
                  0.0F,
                  0.0F,
                  60.0F,
                  6.0F,
                  60.0F,
                  6.0F
               )
               RenderHelper.preciseBlit(
                  `$this$render`.guiGraphics,
                  VALUE_BAR,
                  20.0F,
                  (float)(`$this$render`.screenHeight - 21 - compatHeight),
                  100.0F,
                  0.0F,
                  0.0F,
                  (float)((int)((float)60 * health / maxHealth)),
                  6.0F,
                  60.0F,
                  6.0F
               )
            }

            val var7: Float = (entity as VehicleEntity).health
            val var8: Float = (entity as VehicleEntity).getMaxHealth()
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics, ARMOR, 10.0F, (float)(`$this$render`.screenHeight - 13 - compatHeight), 100.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F
            )
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics,
               VALUE_FRAME,
               20.0F,
               (float)(`$this$render`.screenHeight - 12 - compatHeight),
               100.0F,
               0.0F,
               0.0F,
               60.0F,
               6.0F,
               60.0F,
               6.0F
            )
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics,
               VALUE_BAR,
               20.0F,
               (float)(`$this$render`.screenHeight - 12 - compatHeight),
               100.0F,
               0.0F,
               0.0F,
               (float)((int)((float)60 * var7 / var8)),
               6.0F,
               60.0F,
               6.0F
            )
            this.renderWeaponInfo(`$this$render`.guiGraphics, entity as VehicleEntity, `$this$render`.screenWidth, `$this$render`.screenHeight)
            this.renderPassengerInfo(`$this$render`.guiGraphics, entity as VehicleEntity, `$this$render`.screenWidth, `$this$render`.screenHeight)
            this.renderGearInfo(
               `$this$render`.guiGraphics,
               entity as VehicleEntity,
               `$this$render`.screenWidth,
               `$this$render`.screenHeight,
               `$this$render`.partialTick,
               compatHeight
            )
            this.renderHoverInfo(
               `$this$render`.guiGraphics,
               entity as VehicleEntity,
               `$this$render`.screenWidth,
               `$this$render`.screenHeight,
               `$this$render`.partialTick,
               compatHeight
            )
            this.renderSpeedInfo(
               `$this$render`.guiGraphics,
               entity as VehicleEntity,
               `$this$render`.screenWidth,
               `$this$render`.screenHeight,
               `$this$render`.partialTick,
               compatHeight
            )
            poseStack.popPose()
         }
      }
   }

   private fun shouldRenderHud(player: Player?): Boolean {
      return player != null && !player.isSpectator() && player.getVehicle() is VehicleEntity
   }

   private fun getArmorPlateCompatHeight(player: Player): Int {
      val stack: ItemStack = player.getItemBySlot(EquipmentSlot.CHEST)
      if (stack == ItemStack.EMPTY) {
         return 0
      } else if (!NBTTool.getTag(stack).contains("ArmorPlate")) {
         return 0
      } else {
         return if (!DisplayConfig.ARMOR_PLATE_HUD.get()) 0 else 9
      }
   }

   @JvmStatic
   public fun renderKillIndicator(guiGraphics: GuiGraphics?, w: Float, h: Float) {
      if (!MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean) {
         val posX: Float = w / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F))
         val posY: Float = h / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F))
         val rate: Float = (40 - CrossHairOverlay.killIndicator * 5) / 5.5F
         if (CrossHairOverlay.hitIndicator > 0) {
            RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }

         if (CrossHairOverlay.vehicleIndicator > 0) {
            RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }

         if (CrossHairOverlay.headIndicator > 0) {
            RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }

         if (CrossHairOverlay.killIndicator > 0) {
            val posX1: Float = w / 2.0F - 7.5F - 2 + rate
            val posY1: Float = h / 2.0F - 7.5F - 2 + rate
            val posX2: Float = w / 2.0F - 7.5F + 2 - rate
            val posY2: Float = h / 2.0F - 7.5F + 2 - rate
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }
      }
   }

   @JvmStatic
   public fun renderKillIndicatorDynamic(guiGraphics: GuiGraphics?, posX: Float, posY: Float) {
      if (!MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean) {
         val rate: Float = (40 - CrossHairOverlay.killIndicator * 5) / 5.5F
         if (CrossHairOverlay.hitIndicator > 0) {
            RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }

         if (CrossHairOverlay.vehicleIndicator > 0) {
            RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }

         if (CrossHairOverlay.headIndicator > 0) {
            RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }

         if (CrossHairOverlay.killIndicator > 0) {
            val posX1: Float = posX - 2 + rate
            val posY1: Float = posY - 2 + rate
            val posX2: Float = posX + 2 - rate
            val posY2: Float = posY + 2 - rate
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
            RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         }
      }
   }

   private fun renderPassengerInfo(guiGraphics: GuiGraphics, vehicle: VehicleEntity, screenWidth: Int, screenHeight: Int) {
      val passengers: java.util.List = vehicle.getOrderedPassengers()
      var var6: Int = passengers.size() + -1
      var var7: Int = 0
      if (0 <= var6) {
         do {
            val index: Int = var7++
            val i: Int = var6--
            val passenger: Entity = passengers.get(i) as Entity
            val y: Int = screenHeight - 35 - index * 12
            val name: ObjectRef = ObjectRef()
            name.element = "---"
            if (passenger != null) {
               val var10001: java.lang.String = passenger.getName().getString()
               name.element = var10001
            }

            if (passenger is Player) {
               CuriosApi.getCuriosInventory(passenger as LivingEntity).flatMap({ p0: Any ->
                  `$tmp0`(p0) as Optional
               }).ifPresent({ p0: Any ->
                  `$tmp0`(p0)
               })
            }

            val var10002: java.lang.String = name.element as java.lang.String
            guiGraphics.drawString(mc.font, var10002, 42, y, 6749952, true)
            guiGraphics.drawString(mc.font, "[${i + 1}]", 25 - mc.font.width("[${i + 1}]"), y, 6749952, true)
            RenderHelper.preciseBlit(
               guiGraphics, if (index == passengers.size() - 1) DRIVER else PASSENGER, 30.0F, (float)y, 100.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F
            )
         } while (0 <= var6)
      }
   }

   private fun renderGearInfo(guiGraphics: GuiGraphics, vehicle: VehicleEntity, w: Int, h: Int, partialTick: Float, compatHeight: Int) {
      if (vehicle.computed().engineType === EngineType.AIRCRAFT) {
         val var10000: EngineInfo = vehicle.engineInfo
         if (var10000 != null) {
            if (var10000 is EngineInfo.Aircraft && (var10000 as EngineInfo.Aircraft).hasGear) {
               if (localPlayer == vehicle.getFirstPassenger()) {
                  val var10: MutableComponent
                  if (vehicle.gearUp) {
                     if (vehicle.synchedGearRot == 1.0F) {
                        val var11: MutableComponent = Component.translatable("tips.superbwarfare.gear_retracted")
                           .append(Component.literal(" [${ModKeyMappings.MOVE_SPACE.getKey().getDisplayName().getString()}]") as Component)
                           var10 = var11
                     } else {
                        val var12: MutableComponent = Component.translatable("tips.superbwarfare.gear_retracting").withStyle(ChatFormatting.RED)
                        var10 = var12
                     }
                  } else if (vehicle.synchedGearRot == 0.0F) {
                     val var13: MutableComponent = Component.translatable("tips.superbwarfare.gear_extended")
                        .append(Component.literal(" [${ModKeyMappings.MOVE_SPACE.getKey().getDisplayName().getString()}]") as Component)
                        var10 = var13
                  } else {
                     val var14: MutableComponent = Component.translatable("tips.superbwarfare.gear_extending").withStyle(ChatFormatting.RED)
                     var10 = var14
                  }

                  guiGraphics.drawString(Minecraft.getInstance().font, var10 as Component, 85, h - 13 - compatHeight, -1, false)
               }
            }
         }
      }
   }

   private fun renderHoverInfo(guiGraphics: GuiGraphics, vehicle: VehicleEntity, w: Int, h: Int, partialTick: Float, compatHeight: Int) {
      if (vehicle.computed().engineType === EngineType.HELICOPTER) {
         val var10000: EngineInfo = vehicle.engineInfo
         if (var10000 != null) {
            if (var10000 is EngineInfo.Helicopter) {
               if (localPlayer == vehicle.getFirstPassenger()) {
                  var componentReady: MutableComponent = Component.translatable("tips.superbwarfare.hover_mode_off")
                     .append(Component.literal(" [${ModKeyMappings.MOVE_SPACE.getKey().getDisplayName().getString()}]") as Component)
                     if (vehicle.hoverMode) {
                     componentReady = Component.translatable("tips.superbwarfare.hover_mode_on")
                        .append(Component.literal(" [${ModKeyMappings.MOVE_SPACE.getKey().getDisplayName().getString()}]") as Component)
                     }

                  guiGraphics.drawString(Minecraft.getInstance().font, componentReady as Component, 85, h - 13 - compatHeight, -1, false)
               }
            }
         }
      }
   }

   private fun renderSpeedInfo(guiGraphics: GuiGraphics, vehicle: VehicleEntity, w: Int, h: Int, partialTick: Float, compatHeight: Int) {
      if (localPlayer == vehicle.getFirstPassenger()) {
         guiGraphics.drawString(
            Minecraft.getInstance().font,
            Component.literal(FormatTool.format0D(vehicle.absoluteSpeed * (double)72, " KM/H")) as Component,
            85,
            h - 22 - compatHeight,
            -1,
            false
         )
      }
   }

   private fun renderWeaponInfo(guiGraphics: GuiGraphics, vehicle: VehicleEntity, w: Int, h: Int) {
      val player: LocalPlayer = localPlayer
      if (vehicle.banHand(player as LivingEntity)) {
         if (vehicle.hasWeapon()) {
            val temp: Boolean = wasRenderingWeapons
            wasRenderingWeapons = false
            if (player == null) {
               throw IllegalStateException("Required value was null.".toString())
            } else {
               val index: Int = vehicle.getSeatIndex(player as Entity)
               if (index != -1) {
                  val weaponIndex: java.lang.Iterable = vehicle.computed().seats().get(index).weapons()
                  val pose: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(weaponIndex, 10))

                  for (weapon in weaponIndex) {
                     pose.add(vehicle.getGunData(weapon as java.lang.String))
                  }

                  val weapons: java.util.List = pose as java.util.List
                  if (!(pose as java.util.List).isEmpty()) {
                     val var31: Int = vehicle.getWeaponIndex(index)
                     if (var31 != -1) {
                        wasRenderingWeapons = temp
                        val var32: Long = System.currentTimeMillis()
                        if (!wasRenderingWeapons) {
                           WEAPON_SLOTS_TIMER[var31].beginForward(var32)
                           if (oldWeaponIndex != var31) {
                              WEAPON_SLOTS_TIMER[oldWeaponIndex].endBackward(var32)
                              oldWeaponIndex = var31
                              oldRenderWeaponIndex = var31
                           }

                           WEAPON_INDEX_UPDATE_TIMER.beginForward(var32)
                        }

                        if (var31 != oldWeaponIndex) {
                           WEAPON_SLOTS_TIMER[var31].forward(var32)
                           WEAPON_SLOTS_TIMER[oldWeaponIndex].backward(var32)
                           oldRenderWeaponIndex = oldWeaponIndex
                           oldWeaponIndex = var31
                           WEAPON_INDEX_UPDATE_TIMER.beginForward(var32)
                        }

                        val var33: PoseStack = guiGraphics.pose()
                        var33.pushPose()
                        var var34: Int = 0
                        var var35: Int = weapons.size() - 1

                        while (0 <= var35 && var35 < 9) {
                           val var36: GunData = weapons.get(var35) as GunData
                           val var37: ResourceLocation = FRAMES[var35]
                           var33.pushPose()
                           var var38: Float = 0.0F
                           val progress: Float = WEAPON_SLOTS_TIMER[var35].getProgress(var32)
                           RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Mth.lerp(progress, 0.2F, 1.0F))
                           var38 = Mth.lerp(progress, (float)37, 0.0F)
                           RenderHelper.preciseBlit(
                              guiGraphics, var37, (float)(w - 85) + var38, (float)(h - var34 * 18 - 20), 100.0F, 0.0F, 0.0F, 75.0F, 16.0F, 75.0F, 16.0F
                           )
                           val data: GunData = vehicle.getGunData(vehicle.getSeatIndex(player as Entity), var35)
                           if (data == null) {
                              var33.popPose()
                              var35--
                           } else {
                              val selected: Boolean = var35 == var31
                              if (var35 == var31) {
                                 RenderHelper.preciseBlit(
                                    guiGraphics,
                                    SELECTED,
                                    (float)(w - 95),
                                    Mth.lerp(
                                       progress,
                                       (float)(h - (weapons.size() - 1 - oldRenderWeaponIndex) * 18 - 16),
                                       (float)(h - (weapons.size() - 1 - var31) * 18 - 16)
                                    ),
                                    100.0F,
                                    0.0F,
                                    0.0F,
                                    8.0F,
                                    8.0F,
                                    8.0F,
                                    8.0F
                                 )
                                 var totalReloadTime: Int = vehicle.getAmmoCount(player as LivingEntity)
                                 val currentReloadTime: Int = if (data.backupAmmoCount.get() == 0 && !data.useBackpackAmmo())
                                    data.countBackupAmmo(vehicle)
                                    else
                                    data.backupAmmoCount.get()
                                    if (totalReloadTime == Integer.MAX_VALUE) {
                                    RenderHelper.preciseBlit(
                                       guiGraphics,
                                       NUMBER,
                                       (float)(w - 28) + var38,
                                       (float)(h - var34 * 18 - 15),
                                       100.0F,
                                       58.0F,
                                       0.0F,
                                       10.0F,
                                       7.5F,
                                       75.0F,
                                       7.5F
                                    )
                                 } else {
                                    val reloadProgress: Boolean = GunData.selectedAmmoConsumer$default(data, null, 1, null).type === AmmoConsumer.AmmoConsumeType.ENERGY
                                    if (reloadProgress) {
                                       totalReloadTime /= (int)Math.max(1.0, (double)vehicle.maxEnergy / (double)100)
                                    }

                                    if (!data.useBackpackAmmo()) {
                                       var alpha: Int = 11
                                       if (10 <= currentReloadTime && currentReloadTime < 100) {
                                          alpha = 14
                                       }

                                       if (currentReloadTime >= 100) {
                                          alpha = 16
                                       }

                                       if (currentReloadTime == Integer.MAX_VALUE) {
                                          RenderHelper.preciseBlit(
                                             guiGraphics,
                                             NUMBER,
                                             (float)(w - 22) + var38,
                                             (float)(h - var34 * 18 - 15),
                                             100.0F,
                                             58.0F,
                                             0.0F,
                                             10.0F,
                                             7.5F,
                                             75.0F,
                                             7.5F
                                          )
                                          alpha = 14
                                       } else if (currentReloadTime >= 100) {
                                          this.renderNumber(guiGraphics, 99, reloadProgress, (float)(w - 20) + var38, (float)(h - var34 * 18) - 12.0F, 0.125F)
                                          RenderHelper.preciseBlit(
                                             guiGraphics, PLUS, (float)w - 17.5F + var38, (float)(h - var34 * 18) - 12.0F, 0.0F, 0.0F, 4.0F, 4.0F, 4.0F, 4.0F
                                          )
                                       } else {
                                          this.renderNumber(
                                             guiGraphics, currentReloadTime, reloadProgress, (float)(w - 18) + var38, (float)(h - var34 * 18) - 12.0F, 0.125F
                                          )
                                       }

                                       RenderHelper.preciseBlit(
                                          guiGraphics,
                                          FRACTION,
                                          (float)(w - 14) + var38 - (float)alpha,
                                          (float)(h - var34 * 18) - 15.5F,
                                          0.0F,
                                          0.0F,
                                          8.0F,
                                          8.0F,
                                          8.0F,
                                          8.0F
                                       )
                                       this.renderNumber(
                                          guiGraphics,
                                          totalReloadTime,
                                          reloadProgress,
                                          (float)(w - 18) + var38 - (float)alpha,
                                          (float)(h - var34 * 18) - 15.5F,
                                          0.25F
                                       )
                                    } else {
                                       this.renderNumber(
                                          guiGraphics, totalReloadTime, reloadProgress, (float)(w - 20) + var38, (float)(h - var34 * 18) - 15.5F, 0.25F
                                       )
                                    }
                                 }
                              }

                              RenderHelper.preciseBlit(
                                 guiGraphics,
                                 var36.get(GunProp.ICON),
                                 (float)(w - 86) + var38,
                                 (float)(h - var34 * 18 - 20),
                                 100.0F,
                                 0.0F,
                                 0.0F,
                                 75.0F,
                                 16.0F,
                                 75.0F,
                                 16.0F
                              )
                              if (selected && data.get(GunProp.AMMO_CONSUMER).size() > 1) {
                                 val var41: MutableComponent = Component.literal("[${ModKeyMappings.FIRE_MODE.getKey().getDisplayName().getString()}] ")
                                    .append(Component.translatable("tips.superbwarfare.switch_ammo") as Component)
                                    var33.pushPose()
                                 var33.scale(0.6F, 0.6F, 1.0F)
                                 var var43: Float = -2.0F
                                 if (var31 == weapons.size() - 1) {
                                    var43 = -27.0F
                                 }

                                 guiGraphics.drawString(
                                    Minecraft.getInstance().font,
                                    var41.getString(),
                                    ((float)(w - 85) + var38) / 0.6F,
                                    ((float)(h - var34 * 18) + var43) / 0.6F,
                                    16777215,
                                    false
                                 )
                                 var33.popPose()
                              }

                              if (data.reloading()) {
                                 val var42: Int = if (data.reload.empty())
                                    data.get(GunProp.EMPTY_RELOAD_TIME).intValue()
                                    else
                                    data.get(GunProp.NORMAL_RELOAD_TIME).intValue()
                                    val var44: Int = data.reload.reloadTimer.get()
                                 val var45: Float = (float)(var42 - var44) / var42
                                 val var46: Float = Mth.lerp(progress, 0.4F, 1.0F)
                                 if (1 <= var44 && var44 < var42) {
                                    RenderHelper.renderCircularRing(
                                       guiGraphics,
                                       (float)(w - 102) + var38,
                                       (float)(h - var34 * 18 - 12),
                                       0.014F,
                                       0.01F,
                                       floatArrayOf(0.0F, 0.0F, 0.0F, 0.4F * var46),
                                       floatArrayOf(1.0F, 1.0F, 1.0F, var46),
                                       var45,
                                       true
                                    )
                                 }
                              }

                              RenderSystem.disableDepthTest()
                              RenderSystem.depthMask(false)
                              RenderSystem.enableBlend()
                              RenderSystem.setShader({ 
                                 GameRenderer.getPositionTexShader()
                              })
                              RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
                              RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
                              var33.popPose()
                              var34++
                              var35--
                           }
                        }

                        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
                        var33.popPose()
                        if (oldWeaponIndex != oldRenderWeaponIndex && WEAPON_INDEX_UPDATE_TIMER.finished(var32)) {
                           oldRenderWeaponIndex = oldWeaponIndex
                        }

                        wasRenderingWeapons = true
                     }
                  }
               }
            }
         }
      }
   }

   private fun renderNumber(guiGraphics: GuiGraphics?, number: Int, percent: Boolean, x: Float, y: Float, scale: Float) {
      var numberx: Int = number
      var pX: Float = x
      if (percent) {
         pX -= 32 * scale
         RenderHelper.preciseBlit(
            guiGraphics,
            NUMBER,
            pX + (float)20 * scale,
            y,
            100.0F,
            (float)200 * scale,
            0.0F,
            (float)32 * scale,
            (float)30 * scale,
            (float)300 * scale,
            (float)30 * scale
         )
      }

      var index: Int = 0
      if (number == 0) {
         RenderHelper.preciseBlit(guiGraphics, NUMBER, pX, y, 100.0F, 0.0F, 0.0F, (float)20 * scale, (float)30 * scale, (float)300 * scale, (float)30 * scale)
      }

      while (numberx > 0) {
         RenderHelper.preciseBlit(
            guiGraphics,
            NUMBER,
            pX - (float)(index * 20) * scale,
            y,
            100.0F,
            (float)(numberx % 10 * 20) * scale,
            0.0F,
            (float)20 * scale,
            (float)30 * scale,
            (float)300 * scale,
            (float)30 * scale
         )
         numberx /= 10
         index++
      }
   }
}
