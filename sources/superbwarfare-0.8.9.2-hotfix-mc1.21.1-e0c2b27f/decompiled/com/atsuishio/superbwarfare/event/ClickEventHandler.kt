package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.client.overlay.OverlayTraceHandler
import com.atsuishio.superbwarfare.client.screens.LoiterConfigScreen
import com.atsuishio.superbwarfare.client.screens.MissilePosInputScreen
import com.atsuishio.superbwarfare.client.screens.TacticalMapScreen
import com.atsuishio.superbwarfare.client.screens.WeaponEditScreen
import com.atsuishio.superbwarfare.compat.CompatHolder
import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import com.atsuishio.superbwarfare.config.client.ReloadConfig
import com.atsuishio.superbwarfare.config.server.MapConfig
import com.atsuishio.superbwarfare.data.gun.FireMode
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekType
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.data.gun.subdata.Perks
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.ItemScreenProvider
import com.atsuishio.superbwarfare.item.curio.TacticalTerminalItem
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.message.send.AdjustMortarAngleMessage
import com.atsuishio.superbwarfare.network.message.send.AdjustZoomFovMessage
import com.atsuishio.superbwarfare.network.message.send.DoubleJumpMessage
import com.atsuishio.superbwarfare.network.message.send.DroneFireMessage
import com.atsuishio.superbwarfare.network.message.send.EditMessage
import com.atsuishio.superbwarfare.network.message.send.FireKeyMessage
import com.atsuishio.superbwarfare.network.message.send.FireModeMessage
import com.atsuishio.superbwarfare.network.message.send.InteractMessage
import com.atsuishio.superbwarfare.network.message.send.ParachuteMessage
import com.atsuishio.superbwarfare.network.message.send.PlayerStopRidingMessage
import com.atsuishio.superbwarfare.network.message.send.ReloadMessage
import com.atsuishio.superbwarfare.network.message.send.SensitivityMessage
import com.atsuishio.superbwarfare.network.message.send.SetFiringParametersMessage
import com.atsuishio.superbwarfare.network.message.send.SwitchScopeMessage
import com.atsuishio.superbwarfare.network.message.send.SwitchVehicleWeaponMessage
import com.atsuishio.superbwarfare.network.message.send.UnloadMessage
import com.atsuishio.superbwarfare.network.message.send.ZoomMessage
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource
import com.atsuishio.superbwarfare.resource.gun.GunResource
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import net.minecraft.ChatFormatting
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModList
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre
import net.neoforged.neoforge.client.settings.IKeyConflictContext
import net.neoforged.neoforge.client.settings.KeyConflictContext
import org.joml.Vector3f
import top.theillusivec4.curios.api.CuriosApi

@EventBusSubscriber([Dist.CLIENT])
public object ClickEventHandler {
   @JvmField
   public final var switchZoom: Boolean
      private set

   @SubscribeEvent
   public fun onButtonReleased(event: Pre) {
      if (!notInGame) {
         if (event.getAction() == 0) {
            val var10000: LocalPlayer = localPlayer
            if (var10000 != null) {
               if (!var10000.hasEffect(ModMobEffects.SHOCK)) {
                  val button: Int = event.getButton()
                  if (button == ModKeyMappings.FIRE.getKey().getValue()) {
                     this.handleWeaponFireRelease()
                  }

                  if (button == ModKeyMappings.HOLD_ZOOM.getKey().getValue()) {
                     this.handleWeaponZoomRelease()
                  } else if (button == ModKeyMappings.SWITCH_ZOOM.getKey().getValue() && !switchZoom) {
                     this.handleWeaponZoomRelease()
                  }
               }
            }
         }
      }
   }

   private fun cancelFireKey(player: Player, stack: ItemStack): Boolean {
      val vehicle: Entity = player.getVehicle()
      return stack.getItem() is GunItem
         || stack.is(ModItems.MONITOR.get() as Item)
         || stack.is(ModItems.LUNGE_MINE.get() as Item)
         || stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)
         || player.hasEffect(ModMobEffects.SHOCK)
         || vehicle is VehicleEntity && (vehicle as VehicleEntity).banHand(player as LivingEntity)
      }

   private fun cancelZoomKey(player: Player, stack: ItemStack): Boolean {
      val vehicle: Entity = player.getVehicle()
      return stack.getItem() is GunItem || vehicle is VehicleEntity && (vehicle as VehicleEntity).banHand(player as LivingEntity) && !isEdible
   }

   @SubscribeEvent
   public fun onButtonPressed(event: Pre) {
      if (!notInGame) {
         if (event.getAction() == 1) {
            val var10000: LocalPlayer = localPlayer
            if (var10000 != null) {
               if (!var10000.isSpectator()) {
                  if (var10000.hasEffect(ModMobEffects.SHOCK)) {
                     event.setCanceled(true)
                  } else {
                     val stack: ItemStack = var10000.getMainHandItem()
                     val button: Int = event.getButton()
                     val fireKey: Key = ModKeyMappings.FIRE.getKey()
                     if (fireKey.getType() === Type.MOUSE && fireKey.getValue() == button) {
                        val var10001: Player = var10000 as Player
                        if (this.cancelFireKey(var10001, stack)) {
                           event.setCanceled(true)
                        }
                     }

                     val zoomKey: Key = ModKeyMappings.HOLD_ZOOM.getKey()
                     if (zoomKey.getType() === Type.MOUSE && zoomKey.getValue() == button) {
                        val var10: Player = var10000 as Player
                        if (this.cancelZoomKey(var10, stack)) {
                           event.setCanceled(true)
                        }
                     }

                     if (button == 2) {
                        if (stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                           event.setCanceled(true)
                        }

                        if (stack.is(ModItems.MONITOR.get() as Item) && var10000.getOffhandItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                           event.setCanceled(true)
                        }
                     }

                     if (button == ModKeyMappings.MARK.getKey().getValue()) {
                        if (stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                           MinecraftUtil.sendPacketToServer(SetFiringParametersMessage.INSTANCE)
                        }

                        if (stack.is(ModItems.MONITOR.get() as Item) && var10000.getOffhandItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                           this.droneLeftClick(stack, var10000 as Player)
                        }
                     }

                     if (stack.getItem() is GunItem
                        || var10000.getVehicle() is VehicleEntity
                        || stack.is(ModItems.MONITOR.get() as Item)
                        || stack.is(ModItems.LUNGE_MINE.get() as Item)
                        || stack.is(Items.SPYGLASS) && var10000.isScoping() && var10000.getOffhandItem().is(ModItems.FIRING_PARAMETERS.get() as Item)
                        || stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                        if (button == ModKeyMappings.FIRE.getKey().getValue()) {
                           val var11: Player = var10000 as Player
                           this.handleWeaponFirePress(var11, stack)
                        }

                        if (button == ModKeyMappings.HOLD_ZOOM.getKey().getValue()) {
                           val var12: Player = var10000 as Player
                           this.handleWeaponZoomPress(var12, stack)
                           switchZoom = false
                        } else if (button == ModKeyMappings.SWITCH_ZOOM.getKey().getValue()) {
                           val var13: Player = var10000 as Player
                           this.handleWeaponZoomPress(var13, stack)
                           switchZoom = !switchZoom
                        }
                     }

                     val fireModeKey: Key = ModKeyMappings.FIRE_MODE.getKey()
                     if (fireModeKey.getType() === Type.MOUSE && button == fireModeKey.getValue()) {
                        val vehicle: Entity = var10000.getVehicle()
                        if (vehicle is VehicleEntity) {
                           val data: GunData = (vehicle as VehicleEntity).getGunData(var10000 as Entity)
                           if (data != null && data.get(GunProp.AMMO_CONSUMER).size() > 1) {
                              MinecraftUtil.sendPacketToServer(EditMessage(5, true, true))
                           }
                        } else {
                           MinecraftUtil.sendPacketToServer(FireModeMessage(false))
                        }

                        ClientEventHandler.burstFireAmount = 0
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun stopSwing(event: InteractionKeyMappingTriggered) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (var10000.getItemInHand(event.getHand()).getItem() is GunItem) {
            event.setSwingHand(false)
         }
      }
   }

   @SubscribeEvent
   public fun onMouseScrolling(event: MouseScrollingEvent) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (!notInGame) {
            if (!var10000.hasEffect(ModMobEffects.SHOCK)) {
               val stack: ItemStack = var10000.getMainHandItem()
               val scroll: Double = event.getScrollDeltaY()
               val vehicle: Entity = var10000.getVehicle()
               if (vehicle is VehicleEntity && ModKeyMappings.FREE_CAMERA.isDown()) {
                  ClientMouseHandler.custom3pDistance = RangesKt.coerceIn(ClientMouseHandler.custom3pDistance - event.getScrollDeltaY(), -3.0, 20.0)
                  event.setCanceled(true)
               } else {
                  if (!Screen.hasShiftDown()
                     && vehicle is VehicleEntity
                     && (vehicle as VehicleEntity).hasWeapon((vehicle as VehicleEntity).getSeatIndex(var10000 as Entity))
                     && (vehicle as VehicleEntity).banHand(var10000 as LivingEntity)) {
                     if (ClientEventHandler.switchVehicleWeaponCooldown <= 0) {
                        MinecraftUtil.sendPacketToServer(SwitchVehicleWeaponMessage((vehicle as VehicleEntity).getSeatIndex(var10000 as Entity), -scroll, true))
                        ClientEventHandler.switchVehicleWeaponCooldown = 3
                     }

                     event.setCanceled(true)
                  }

                  if (stack.getItem() is GunItem && ClientEventHandler.zoom) {
                     val var11: GunData.Companion = GunData.Companion
                     val var9: GunData = GunData.Companion.from$default(var11, stack, null, 2, null)
                     if (var9.canSwitchScope()) {
                        MinecraftUtil.sendPacketToServer(SwitchScopeMessage(scroll))
                     } else if (var9.canAdjustZoom() || stack.is(ModItems.MINIGUN.get() as Item)) {
                        MinecraftUtil.sendPacketToServer(AdjustZoomFovMessage(scroll))
                     }

                     event.setCanceled(true)
                  }

                  val var10: CompoundTag = NBTTool.getTag(stack)
                  if (stack.is(ModItems.MONITOR.get() as Item) && var10.getBoolean("Using") && var10.getBoolean("Linked")) {
                     ClientEventHandler.droneFov = RangesKt.coerceIn(ClientEventHandler.droneFov + 0.4 * scroll, 1.0, 6.0)
                     event.setCanceled(true)
                  }

                  if (var10000.isUsingItem() && var10000.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                     ClientEventHandler.artilleryIndicatorCustomZoom = RangesKt.coerceIn(
                        ClientEventHandler.artilleryIndicatorCustomZoom + 0.4 * scroll, -2.0, 6.0
                     )
                     event.setCanceled(true)
                  }

                  if (OverlayTraceHandler.playerReachEntity is MortarEntity && var10000.isShiftKeyDown()) {
                     MinecraftUtil.sendPacketToServer(AdjustMortarAngleMessage(scroll))
                     event.setCanceled(true)
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onKeyPressed(event: net.neoforged.neoforge.client.event.InputEvent.Key) {
      if (!notInGame) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            val key: Int = event.getKey()
            if (key >= 0) {
               if (!var10000.isSpectator()) {
                  if (!var10000.hasEffect(ModMobEffects.SHOCK)) {
                     val stack: ItemStack = var10000.getMainHandItem()
                     val vehicle: Entity = var10000.getVehicle()
                     if (event.getAction() != 1) {
                        if (key == ModKeyMappings.FIRE.getKey().getValue()) {
                           this.handleWeaponFireRelease()
                        }

                        if (key == ModKeyMappings.HOLD_ZOOM.getKey().getValue()) {
                           this.handleWeaponZoomRelease()
                        } else if (key == ModKeyMappings.SWITCH_ZOOM.getKey().getValue() && !switchZoom) {
                           this.handleWeaponZoomRelease()
                        }

                        if (event.getAction() == 0 && key == ModKeyMappings.BREATH.getKey().getValue()) {
                           ClientEventHandler.breath = false
                        }
                     } else {
                        if (key == ModKeyMappings.ACTIVE_THERMAL_IMAGING.getKey().getValue()) {
                           if (vehicle is VehicleEntity) {
                              val offHand: SeatInfo = CollectionsKt.getOrNull(
                                 (vehicle as VehicleEntity).computed().seats(), (vehicle as VehicleEntity).getSeatIndex(var10000 as Entity)
                              ) as SeatInfo
                              if (offHand != null && offHand.hasThermalImaging) {
                                 ClientEventHandler.activeThermalImaging = !ClientEventHandler.activeThermalImaging
                                 if (ClientEventHandler.activeThermalImaging) {
                                    var10000.playSound(ModSounds.CANNON_ZOOM_IN.get() as SoundEvent)
                                 } else {
                                    var10000.playSound(ModSounds.CANNON_ZOOM_OUT.get() as SoundEvent)
                                 }

                                 return
                              }
                           }

                           CuriosApi.getCuriosInventory(var10000 as LivingEntity).ifPresent({ p0: Any ->
                              `$tmp0`(p0)
                           })
                        }

                        if (key == ModKeyMappings.DISMOUNT.getKey().getValue()) {
                           this.handleDismountPress(var10000 as Player)
                        }

                        if (key == ModKeyMappings.TOGGLE_TACTICAL_MAP.getKey().getValue()
                           && MapConfig.ENABLE_TACTICAL_MAP.get() as java.lang.Boolean
                           && TacticalTerminalItem.Companion.isTerminalEquipped(var10000 as LivingEntity)
                           && mc.screen == null) {
                           mc.setScreen(TacticalMapScreen())
                        }

                        if (key == Minecraft.getInstance().options.keyJump.getKey().getValue()) {
                           this.handleDoubleJump(var10000 as Player)
                           this.handleParachute()
                        }

                        if (key == ModKeyMappings.CONFIG.getKey().getValue()
                           && ModKeyMappings.CONFIG.getKeyModifier().isActive(KeyConflictContext.IN_GAME as IKeyConflictContext)) {
                           this.handleConfigScreen(var10000 as Player)
                        }

                        if (key == ModKeyMappings.RELOAD.getKey().getValue()) {
                           ClientEventHandler.burstFireAmount = 0
                           ClientEventHandler.isEditing = false
                           ClientEventHandler.seekingTime = 0
                           ClientEventHandler.lockOn = false
                           ClientEventHandler.lockingEntity = null
                           ClientEventHandler.seekingEntity = null
                           ClientEventHandler.lockingPos = null
                           MinecraftUtil.sendPacketToServer(ReloadMessage.INSTANCE)
                        }

                        if (key == ModKeyMappings.FIRE_MODE.getKey().getValue() || key == ModKeyMappings.CHANGE_FIRE_MODE_BACKWARD.getKey().getValue()) {
                           MinecraftUtil.sendPacketToServer(FireModeMessage(false))
                           ClientEventHandler.burstFireAmount = 0
                        }

                        if (key == ModKeyMappings.CHANGE_FIRE_MODE_FORWARD.getKey().getValue()) {
                           MinecraftUtil.sendPacketToServer(FireModeMessage(true))
                           ClientEventHandler.burstFireAmount = 0
                        }

                        if (key == ModKeyMappings.INTERACT.getKey().getValue()) {
                           if (stack.getItem() is GunItem) {
                              KeyMapping.click(mc.options.keyUse.getKey())
                           } else if (stack.is(ModItems.MONITOR.get() as Item)) {
                              MinecraftUtil.sendPacketToServer(InteractMessage.INSTANCE)
                           }
                        }

                        if (stack.getItem() is GunItem) {
                           val var17: GunData.Companion = GunData.Companion
                           val var10: GunData = GunData.Companion.from$default(var17, stack, null, 2, null)
                           if (key == ModKeyMappings.UNLOAD.getKey().getValue()) {
                              if (var10.useBackpackAmmo() || var10.ammo.get() + var10.virtualAmmo.get() <= 0) {
                                 return
                              }

                              MinecraftUtil.sendPacketToServer(UnloadMessage.INSTANCE)
                              ClientEventHandler.burstFireAmount = 0
                           }

                           if (var10.get(GunProp.AMMO_CONSUMER).size() > 1) {
                              if (key == ModKeyMappings.CHANGE_AMMO_FORWARD.getKey().getValue()) {
                                 MinecraftUtil.sendPacketToServer(EditMessage(5, false, false))
                                 ClientEventHandler.burstFireAmount = 0
                              }

                              if (key == ModKeyMappings.CHANGE_AMMO_BACKWARD.getKey().getValue()) {
                                 MinecraftUtil.sendPacketToServer(EditMessage(5, true, false))
                                 ClientEventHandler.burstFireAmount = 0
                              }
                           }
                        }

                        if (vehicle is VehicleEntity) {
                           val var11: GunData = (vehicle as VehicleEntity).getGunData(var10000 as Entity)
                           if (var11 != null && var11.get(GunProp.AMMO_CONSUMER).size() > 1) {
                              if (key == ModKeyMappings.CHANGE_AMMO_FORWARD.getKey().getValue()) {
                                 MinecraftUtil.sendPacketToServer(EditMessage(5, false, true))
                                 ClientEventHandler.burstFireAmount = 0
                              }

                              if (key == ModKeyMappings.CHANGE_AMMO_BACKWARD.getKey().getValue() || key == ModKeyMappings.FIRE_MODE.getKey().getValue()) {
                                 MinecraftUtil.sendPacketToServer(EditMessage(5, true, true))
                                 ClientEventHandler.burstFireAmount = 0
                              }
                           }

                           if (key == ModKeyMappings.LOITER_CONFIG.getKey().getValue()
                              && (vehicle as VehicleEntity).computed().engineType === EngineType.AIRCRAFT
                              && mc.screen == null) {
                              mc.setScreen(LoiterConfigScreen(vehicle as VehicleEntity))
                           }
                        }

                        if (key == ModKeyMappings.EDIT_MODE.getKey().getValue()) {
                           if (vehicle is VehicleEntity) {
                              val var12: GunData = (vehicle as VehicleEntity).getGunData(var10000 as Entity)
                              if (var12 != null) {
                                 val var18: SeekWeaponInfo = var12.get(GunProp.SEEK_WEAPON_INFO)
                                 if ((if (var18 != null) var18.inputBlockPos else null) == true) {
                                    Minecraft.getInstance().setScreen(MissilePosInputScreen())
                                    return
                                 }
                              }
                           }

                           val var13: Item = stack.getItem()
                           if (var13 is ItemScreenProvider) {
                              val var19: ItemScreenProvider = var13 as ItemScreenProvider
                              val var15: Screen = var19.getItemScreen(stack, var10000 as Player, InteractionHand.MAIN_HAND)
                              if (var15 != null) {
                                 Minecraft.getInstance().setScreen(var15)
                                 if (var15 is WeaponEditScreen) {
                                    ClientEventHandler.onOpenEditScreen()
                                 }

                                 return
                              }
                           }

                           val var16: ItemStack = var10000.getOffhandItem()
                           val offHandItem: Item = var16.getItem()
                           if (offHandItem is ItemScreenProvider) {
                              val var20: ItemScreenProvider = offHandItem as ItemScreenProvider
                              val screen: Screen = var20.getItemScreen(var16, var10000 as Player, InteractionHand.OFF_HAND)
                              if (screen != null) {
                                 Minecraft.getInstance().setScreen(screen)
                                 return
                              }
                           }
                        }

                        if (key == ModKeyMappings.BREATH.getKey().getValue() && !ClientEventHandler.exhaustion && ClientEventHandler.zoom) {
                           ClientEventHandler.breath = true
                        }

                        if (key == ModKeyMappings.SENSITIVITY_INCREASE.getKey().getValue()) {
                           MinecraftUtil.sendPacketToServer(SensitivityMessage(true))
                        }

                        if (key == ModKeyMappings.SENSITIVITY_REDUCE.getKey().getValue()) {
                           MinecraftUtil.sendPacketToServer(SensitivityMessage(false))
                        }

                        if (stack.getItem() is GunItem
                           || vehicle is VehicleEntity && (vehicle as VehicleEntity).getFirstPassenger() == var10000
                           || stack.is(ModItems.MONITOR.get() as Item)
                           || stack.is(Items.SPYGLASS) && var10000.isScoping() && var10000.getOffhandItem().is(ModItems.FIRING_PARAMETERS.get() as Item)
                           || stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                           if (key == ModKeyMappings.FIRE.getKey().getValue()) {
                              val var10001: Player = var10000 as Player
                              this.handleWeaponFirePress(var10001, stack)
                           }

                           if (key == ModKeyMappings.HOLD_ZOOM.getKey().getValue()) {
                              val var22: Player = var10000 as Player
                              this.handleWeaponZoomPress(var22, stack)
                              switchZoom = false
                              return
                           }

                           if (key == ModKeyMappings.SWITCH_ZOOM.getKey().getValue()) {
                              val var21: Player = var10000 as Player
                              this.handleWeaponZoomPress(var21, stack)
                              switchZoom = !switchZoom
                           }
                        }

                        if (key == ModKeyMappings.MARK.getKey().getValue()) {
                           if (stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                              MinecraftUtil.sendPacketToServer(SetFiringParametersMessage.INSTANCE)
                           }

                           if (stack.is(ModItems.MONITOR.get() as Item) && var10000.getOffhandItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                              this.droneLeftClick(stack, var10000 as Player)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public fun handleWeaponFirePress(player: Player, stack: ItemStack) {
      ClientEventHandler.isEditing = false
      if (!player.hasEffect(ModMobEffects.SHOCK)) {
         val vehicle: Entity = player.getVehicle()
         if (vehicle is VehicleEntity && (vehicle as VehicleEntity).banHand(player as LivingEntity)) {
            if ((vehicle as VehicleEntity).hasWeapon((vehicle as VehicleEntity).getSeatIndex(player as Entity))) {
               ClientEventHandler.holdFireVehicle = true
            }
         } else {
            if (stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
               ClientEventHandler.holdingFireKey = true
            }

            if (stack.is(Items.SPYGLASS) && player.isScoping() && player.getOffhandItem().is(ModItems.FIRING_PARAMETERS.get() as Item)) {
               MinecraftUtil.sendPacketToServer(SetFiringParametersMessage.INSTANCE)
            }

            if (stack.is(ModItems.MONITOR.get() as Item)) {
               if (player.getOffhandItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                  ClientEventHandler.holdingFireKey = true
               } else {
                  this.droneLeftClick(stack, player)
               }
            }

            if (stack.is(ModItems.LUNGE_MINE.get() as Item)) {
               ClientEventHandler.usingLunge = true
            }

            val item: Item = stack.getItem()
            if (item is GunItem && ClientEventHandler.clientTimer.progress == 0L && !notInGame) {
               val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
               val resource: DefaultGunResource = GunResource.compute(stack)
               if (!stack.is(ModItems.BOCEK.get() as Item)) {
                  if (!data.meleeOnly()) {
                     if (stack.is(ModItems.QL_1031.get() as Item)
                        && GunData.selectedFireModeInfo$default(data, null, 1, null).name == "Hold"
                        && (item as GunItem).canShoot(data, player as Entity)) {
                        player.playSound(ModSounds.QL_1031_CHARGE.get() as SoundEvent, 1.0F, 1.0F)
                        ClientEventHandler.shouldPlayDischargeSound = true
                     }

                     val fireMode: SoundEvent = resource.triggerSound
                     if (resource.triggerSound != null && !data.meleeOnly()) {
                        player.playSound(fireMode, 1.0F, 1.0F)
                     }
                  }
               } else {
                  ClientEventHandler.bowPower = 0.0
                  ClientEventHandler.holdingFireKey = true
                  player.setSprinting(false)
                  if (data.hasEnoughAmmoToShoot(player as Entity)) {
                     return
                  }
               }

               if (data.useBackpackAmmo() || data.meleeOnly() || data.hasEnoughAmmoToShoot(player as Entity) || data.reload.time() != 0) {
                  MinecraftUtil.sendPacketToServer(FireKeyMessage(0, ClientEventHandler.bowPower, ClientEventHandler.zoom))
                  if (ClientEventHandler.drawTime < 0.01) {
                     val var8: FireMode = GunData.selectedFireModeInfo$default(data, null, 1, null).mode
                     if (var8 === FireMode.BURST) {
                        if (ClientEventHandler.burstFireAmount == 0) {
                           ClientEventHandler.noSprintTicks = 8.0F
                           player.setSprinting(false)
                           ClientEventHandler.burstFireAmount = data.get(GunProp.BURST_AMOUNT).intValue()
                        }
                     } else if (var8 === FireMode.SEMI && ClientEventHandler.burstFireAmount == 0) {
                        ClientEventHandler.noSprintTicks = 3.0F
                        player.setSprinting(false)
                        ClientEventHandler.burstFireAmount = 1
                     }

                     ClientEventHandler.holdingFireKey = true
                     player.setSprinting(false)
                  }
               } else if (ReloadConfig.LEFT_CLICK_RELOAD.get() as java.lang.Boolean) {
                  MinecraftUtil.sendPacketToServer(ReloadMessage.INSTANCE)
                  ClientEventHandler.burstFireAmount = 0
                  ClientEventHandler.seekingTime = 0
                  ClientEventHandler.lockOn = false
                  ClientEventHandler.lockingEntity = null
                  ClientEventHandler.seekingEntity = null
                  ClientEventHandler.lockingPos = null
               }
            }
         }
      }
   }

   public fun handleWeaponFireRelease() {
      MinecraftUtil.sendPacketToServer(FireKeyMessage(1, ClientEventHandler.bowPower, ClientEventHandler.zoom))
      ClientEventHandler.bowPull = false
      ClientEventHandler.holdingFireKey = false
      ClientEventHandler.holdFireVehicle = false
      ClientEventHandler.isEditing = false
      ClientEventHandler.customRpm = 0
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (!var10000.isSpectator()) {
            val stack: ItemStack = var10000.getMainHandItem()
            if (stack.is(ModItems.BOCEK.get() as Item)) {
               MinecraftUtil.sendPacketToServer(ReloadMessage.INSTANCE)
            }

            if (stack.getItem() is GunItem) {
               val var5: GunData.Companion = GunData.Companion
               val data: GunData = GunData.Companion.from$default(var5, stack, null, 2, null)
               if (GunData.selectedFireModeInfo$default(data, null, 1, null).mode != FireMode.BURST) {
                  ClientEventHandler.burstFireAmount = 0
               }

               if (data.get(GunProp.SEEK_TYPE) === SeekType.HOLD_FIRE) {
                  ClientEventHandler.stopWeaponSeekSound(Minecraft.getInstance().player as Player)
               }
            }
         }
      }
   }

   public fun handleWeaponZoomPress(player: Player, stack: ItemStack) {
      MinecraftUtil.sendPacketToServer(ZoomMessage(0))
      ClientEventHandler.isEditing = false
      val vehicle: Entity = player.getVehicle()
      if (vehicle is VehicleEntity
         && (vehicle as VehicleEntity).hasWeapon((vehicle as VehicleEntity).getSeatIndex(player as Entity))
         && (vehicle as VehicleEntity).banHand(player as LivingEntity)) {
         val var6: GunData = (vehicle as VehicleEntity).getGunData(player as Entity)
         if (var6 != null) {
            val var10: SeekWeaponInfo = var6.get(GunProp.SEEK_WEAPON_INFO)
            if ((if (var10 != null) var10.inputBlockPos else null) == true) {
               Minecraft.getInstance().setScreen(MissilePosInputScreen())
               return
            }
         }

         ClientEventHandler.zoomVehicle = true
      } else if (stack.getItem() is GunItem) {
         if (GunResource.compute(stack).canZoom) {
            val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
            ClientEventHandler.zoom = true
            val level: Short = data.perk.getLevel(ModPerks.INSTANCE.INTELLIGENT_CHIP)
            if (level > 0 && ClientEventHandler.lockedEntity == null) {
               var var9: Entity
               run label56@{
                  val var10000: Perks = data.perk
                  var var10001: Any = ModPerks.INSTANCE.PHASE_PENETRATING_BULLET.get()
                  if (!var10000.has(var10001 as Perk)) {
                     val var8: Perks = data.perk
                     var10001 = ModPerks.INSTANCE.BEAST_BULLET.get()
                     if (!var8.has(var10001 as Perk)) {
                        var9 = SeekTool.seekLivingEntity(player as Entity, (double)32 + (double)8 * (double)(level - 1), 20.0)
                        return@label56
                     }
                  }

                  var9 = SeekTool.seekEntityThroughWall(player as Entity, (double)32 + (double)8 * (double)(level - 1), 20.0)
               }

               ClientEventHandler.lockedEntity = var9
            }
         }
      }
   }

   public fun handleWeaponZoomRelease() {
      MinecraftUtil.sendPacketToServer(ZoomMessage(1))
      ClientEventHandler.zoom = false
      ClientEventHandler.zoomVehicle = false
      ClientEventHandler.lockedEntity = null
      ClientEventHandler.stopWeaponSeekSound(Minecraft.getInstance().player as Player)
      ClientEventHandler.breath = false
   }

   public fun handleDoubleJump(player: Player) {
      val level: Level = player.level()
      val x: Double = player.getX()
      val y: Double = player.getY()
      val z: Double = player.getZ()
      if (level.isLoaded(player.blockPosition())) {
         if (ClientEventHandler.canDoubleJump) {
            player.setDeltaMovement(Vec3(player.getLookAngle().x, 0.8, player.getLookAngle().z))
            level.playLocalSound(x, y, z, ModSounds.DOUBLE_JUMP.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F, false)
            MinecraftUtil.sendPacketToServer(DoubleJumpMessage.INSTANCE)
            ClientEventHandler.canDoubleJump = false
         }
      }
   }

   public fun handleParachute() {
      MinecraftUtil.sendPacketToServer(ParachuteMessage.INSTANCE)
   }

   public fun handleConfigScreen(player: Player) {
      if (ModList.get().isLoaded("cloth_config")) {
         CompatHolder.INSTANCE.hasMod("cloth_config", { 
            mc.setScreen(ClothConfigHelper.INSTANCE.getConfigScreen(null))
         })
      } else {
         player.displayClientMessage(Component.translatable("tips.superbwarfare.no_cloth_config").withStyle(ChatFormatting.RED) as Component, true)
      }
   }

   private fun handleDismountPress(player: Player) {
      val var4: Entity = player.getVehicle()
      val var10000: VehicleEntity = var4 as? VehicleEntity
      if ((var4 as? VehicleEntity) != null) {
         if ((!var10000.onGround() || var10000.getDeltaMovement().length() >= 0.1) && ClientEventHandler.dismountCountdown <= 0) {
            if (var10000.allowEjection(var10000.getSeatIndex(player as Entity))) {
               player.displayClientMessage(
                  Component.translatable("tips.superbwarfare.mount.onboard", arrayOf(ModKeyMappings.DISMOUNT.getTranslatedKeyMessage())) as Component, true
               )
            } else {
               player.displayClientMessage(
                  Component.translatable("mount.onboard", arrayOf(ModKeyMappings.DISMOUNT.getTranslatedKeyMessage())) as Component, true
               )
            }

            ClientEventHandler.dismountCountdown = 20
         } else {
            MinecraftUtil.sendPacketToServer(PlayerStopRidingMessage(false))
            ClientEventHandler.stopVehicleReloadSound(player)
         }
      }
   }

   public fun droneLeftClick(stack: ItemStack, player: Player) {
      if (stack.is(ModItems.MONITOR.get() as Item)
         && MinecraftUtil.getOrCreateTag(stack).getBoolean("Using")
         && MinecraftUtil.getOrCreateTag(stack).getBoolean("Linked")) {
         val var10000: Level = player.level()
         val var10001: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("LinkedDrone")
         val var7: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
         if (var7 == null) {
            return
         }

         val lookingEntity: Entity = SeekTool.seekLivingEntity(var7, 512.0, (double)2 / ClientEventHandler.droneFovLerp)
         var pos: Vec3 = player.level()
            .clip(ClipContext(var7.getEyePosition(), var7.getEyePosition().add(var7.getLookAngle().scale(512.0)), Block.OUTLINE, Fluid.NONE, var7))
            .getLocation()
            if (lookingEntity != null && !player.isShiftKeyDown()) {
            pos = lookingEntity.position()
         }

         val var10002: Vector3f = pos.toVector3f()
         MinecraftUtil.sendPacketToServer(DroneFireMessage(var10002))
      }
   }
}
