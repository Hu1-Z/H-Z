package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.client.MouseMovementHandler
import com.atsuishio.superbwarfare.config.client.ControlConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.message.send.MouseMoveMessage
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import net.minecraft.client.CameraType
import net.minecraft.client.player.LocalPlayer
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec2
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent.Post
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles
import org.jetbrains.annotations.NotNull

@EventBusSubscriber([Dist.CLIENT])
public object ClientMouseHandler {
   @JvmField
   @NotNull
   public final var posO: Vec2 = Vec2(0.0F, 0.0F)
      private set

   @JvmField
   @NotNull
   public final var posN: Vec2 = Vec2(0.0F, 0.0F)
      private set

   @JvmField
   public final var lerpSpeedX: Double
      private set

   @JvmField
   public final var lerpSpeedY: Double
      private set

   @JvmField
   public final var speedX: Double
      private set

   @JvmField
   public final var speedY: Double
      private set

   @JvmField
   public final var freeCameraPitch: Double
      private set

   @JvmField
   public final var freeCameraYaw: Double
      private set

   @JvmField
   public final var custom3pDistance: Double
      private set

   @JvmField
   public final var custom3pDistanceLerp: Double
      private set

   @JvmField
   public final var mouseXMoveTick: Double
      private set

   @JvmField
   public final var mouseYMoveTick: Double
      private set

   @JvmField
   public final var lerpNacelleSpeedX: Double
      private set

   @JvmField
   public final var lerpNacelleSpeedY: Double
      private set

   @JvmField
   public final var nacelleCameraPitch: Double
      private set

   @JvmField
   public final var nacelleCameraYaw: Double
      private set

   @SubscribeEvent
   public fun handleClientTick(event: Post) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         posO = posN
         posN = MouseMovementHandler.getMousePos()
         val moveSpeedX: Float = Mth.clamp(posN.x - posO.x, -256.0F, 256.0F)
         val moveSpeedY: Float = Mth.clamp(posN.y - posO.y, -256.0F, 256.0F)
         val stack: ItemStack = var10000.getMainHandItem()
         if (stack.is(ModItems.MONITOR.get() as Item)) {
            if (MinecraftUtil.getOrCreateTag(stack).getBoolean("Using") && MinecraftUtil.getOrCreateTag(stack).getBoolean("Linked")) {
               val var14: Level = var10000.level()
               val var10001: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("LinkedDrone")
               val var15: DroneEntity = EntityFindUtil.findDrone(var14, var10001)
               if (var15 == null) {
                  return
               }

               speedX = var15.getMouseSensitivity() / ClientEventHandler.droneFovLerp * moveSpeedX
               speedY = var15.getMouseSensitivity() / ClientEventHandler.droneFovLerp * moveSpeedY
               lerpSpeedX = Mth.lerp(0.3, lerpSpeedX, speedX)
               lerpSpeedY = Mth.lerp(0.3, lerpSpeedY, speedY)
               if (notInGame) {
                  MinecraftUtil.sendPacketToServer(MouseMoveMessage(0.0, 0.0))
               } else {
                  MinecraftUtil.sendPacketToServer(MouseMoveMessage(lerpSpeedX, lerpSpeedY))
               }

               return
            }
         }

         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity
            && ((vehicle as VehicleEntity).vehicleType === VehicleType.AIRPLANE || (vehicle as VehicleEntity).vehicleType === VehicleType.HELICOPTER)) {
            val y: Int = if (ControlConfig.INVERT_AIRCRAFT_CONTROL.get()) -1 else 1
            val sensitivity: Double = (vehicle as VehicleEntity).mouseSensitivity
            speedX = sensitivity * moveSpeedX * (if (ClientEventHandler.zoomVehicle && !ClientEventHandler.isNacelleCam(var10000 as Player)) 0.3 else 1.0)
            speedY = y * sensitivity * moveSpeedY * (if (ClientEventHandler.zoomVehicle && !ClientEventHandler.isNacelleCam(var10000 as Player)) 0.4 else 1.0)
            mouseXMoveTick = Mth.lerp(0.1, mouseXMoveTick, speedX)
            mouseYMoveTick = Mth.lerp(0.1, mouseYMoveTick, speedY)
            if ((vehicle as VehicleEntity).vehicleType === VehicleType.AIRPLANE) {
               lerpSpeedX = Mth.lerp(RangesKt.coerceAtLeast(0.006 * Math.abs(mouseXMoveTick), 0.12), lerpSpeedX, speedX)
               lerpSpeedY = Mth.lerp(RangesKt.coerceAtLeast(0.005 * Math.abs(mouseYMoveTick), 0.12), lerpSpeedY, speedY)
            } else {
               lerpSpeedX = Mth.lerp(RangesKt.coerceAtLeast(0.0045 * Math.abs(mouseXMoveTick), 0.1), lerpSpeedX, speedX * 0.5)
               lerpSpeedY = Mth.lerp(RangesKt.coerceAtLeast(0.0035 * Math.abs(mouseYMoveTick), 0.1), lerpSpeedY, speedY * 0.5)
            }

            lerpNacelleSpeedX = Mth.lerp(RangesKt.coerceAtLeast(0.05 * Math.abs(mouseXMoveTick), 0.13), lerpNacelleSpeedX, speedX * 1.4)
            lerpNacelleSpeedY = Mth.lerp(RangesKt.coerceAtLeast(0.05 * Math.abs(mouseYMoveTick), 0.13), lerpNacelleSpeedY, speedY * 1.4)
            if ((vehicle as VehicleEntity).loiterActive && (vehicle as VehicleEntity).computed().engineType === EngineType.AIRCRAFT) {
               return
            }

            var i: Double = 0.0
            if ((vehicle as VehicleEntity).roll < 0.0F) {
               i = 1.0
            } else if ((vehicle as VehicleEntity).roll > 0.0F) {
               i = -1.0
            }

            if (Mth.abs((vehicle as VehicleEntity).roll) > 90.0F) {
               i *= 1 - (Mth.abs((vehicle as VehicleEntity).roll) - 90) / 90
            }

            if (!(var10000 == (vehicle as VehicleEntity).getFirstPassenger())) {
               return
            }

            if (notInGame) {
               MinecraftUtil.sendPacketToServer(MouseMoveMessage(0.0, 0.0))
            } else if (!ClientEventHandler.isFreeCam(var10000 as Player) && !ClientEventHandler.isNacelleCam(var10000 as Player)) {
               if (mc.options.getCameraType() === CameraType.FIRST_PERSON) {
                  if ((vehicle as VehicleEntity).computed().engineType != EngineType.TOM6) {
                     MinecraftUtil.sendPacketToServer(
                        MouseMoveMessage(
                           (double)((float)1 - Math.abs((vehicle as VehicleEntity).roll) / (float)90) * lerpSpeedX
                              + (double)(Math.abs((vehicle as VehicleEntity).roll) / (float)90) * lerpSpeedY * i,
                           (double)((float)1 - Math.abs((vehicle as VehicleEntity).roll) / (float)90) * lerpSpeedY
                              + (double)(Math.abs((vehicle as VehicleEntity).roll) / (float)90)
                                 * lerpSpeedX
                                 * (if ((vehicle as VehicleEntity).roll < 0.0F) -1.0 else 1.0)
                        )
                     )
                  }
               } else {
                  MinecraftUtil.sendPacketToServer(MouseMoveMessage(lerpSpeedX, lerpSpeedY))
               }
            } else {
               MinecraftUtil.sendPacketToServer(MouseMoveMessage(0.0, 0.0))
            }
         }
      }
   }

   @SubscribeEvent
   public fun handleClientTick(event: ComputeCameraAngles) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (notInGame) {
            freeCameraYaw = 0.0
            freeCameraPitch = 0.0
         } else {
            val times: Float = deltaFrameTime
            freeCameraYaw = freeCameraYaw - 0.2F * times * lerpSpeedX
            freeCameraPitch = freeCameraPitch + 0.15F * times * lerpSpeedY
            val vehicle: Entity = var10000.getVehicle()
            val hover: Boolean = vehicle is VehicleEntity
               && (vehicle as VehicleEntity).vehicleType === VehicleType.HELICOPTER
               && (vehicle as VehicleEntity).hoverMode
               if (!ClientEventHandler.isFreeCam(var10000 as Player)) {
               var s: Double = if (mc.options.getCameraType() === CameraType.FIRST_PERSON) 0.6 else 0.2
               if (hover) {
                  s *= 0.5
               }

               freeCameraYaw = Mth.lerp(s * (double)times, freeCameraYaw, 0.0)
               freeCameraPitch = Mth.lerp(s * (double)times, freeCameraPitch, 0.0)
            }

            while (freeCameraYaw > 180.0) {
               freeCameraYaw -= 360
            }

            while (freeCameraYaw <= -180.0) {
               freeCameraYaw += 360
            }

            while (freeCameraPitch > 180.0) {
               freeCameraPitch -= 360
            }

            while (freeCameraPitch <= -180.0) {
               freeCameraPitch += 360
            }

            custom3pDistanceLerp = Mth.lerp((double)times, custom3pDistanceLerp, custom3pDistance)
            if (ClientEventHandler.isNacelleCam(var10000 as Player)) {
               nacelleCameraYaw = nacelleCameraYaw - 0.2F * times * lerpNacelleSpeedX
               nacelleCameraPitch = nacelleCameraPitch + 0.2F * times * lerpNacelleSpeedY
            } else {
               nacelleCameraYaw = 0.0
               nacelleCameraPitch = 0.0
            }

            nacelleCameraPitch = Mth.clamp(nacelleCameraPitch, 0.0, 180.0)

            while (nacelleCameraYaw > 180.0) {
               nacelleCameraYaw -= 360
            }

            while (nacelleCameraYaw <= -180.0) {
               nacelleCameraYaw += 360
            }

            while (nacelleCameraPitch > 180.0) {
               nacelleCameraPitch -= 360
            }

            while (nacelleCameraPitch <= -180.0) {
               nacelleCameraPitch += 360
            }
         }
      }
   }

   @JvmStatic
   public fun invertY(): Int {
      val var10000: LocalPlayer = localPlayer
      if (var10000 == null) {
         return 1
      } else {
         val var2: Entity = var10000.getVehicle()
         val var3: VehicleEntity = var2 as? VehicleEntity
         if ((var2 as? VehicleEntity) == null) {
            return 1
         } else if ((var3.vehicleType === VehicleType.AIRPLANE || var3.vehicleType === VehicleType.HELICOPTER) && var3.getFirstPassenger() == var10000) {
            return if (ControlConfig.INVERT_AIRCRAFT_CONTROL.get()) -1 else 1
         } else {
            return 1
         }
      }
   }

   @JvmStatic
   public fun changeSensitivity(original: Double): Double {
      val var10000: LocalPlayer = localPlayer
      if (var10000 == null) {
         return original
      } else if (var10000.hasEffect(ModMobEffects.SHOCK) && !var10000.isSpectator()) {
         return 0.0
      } else {
         val stack: ItemStack = var10000.getMainHandItem()
         val tag: CompoundTag = NBTTool.getTag(stack)
         if (stack.is(ModItems.MONITOR.get() as Item) && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
            return 0.0
         } else if (ClientEventHandler.isNacelleCam(var10000 as Player)) {
            return 0.0
         } else {
            if (var10000.getVehicle() is VehicleEntity) {
               val var10: Entity = var10000.getVehicle()
               if (ClientEventHandler.isFreeCam(var10000 as Player)
                  && (var10 as VehicleEntity).useAircraftCamera((var10 as VehicleEntity).getSeatIndex(var10000 as Entity))) {
                  return 0.0
               }
            }

            if (var10000.isUsingItem()
               && var10000.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)
               && mc.options.getCameraType() === CameraType.FIRST_PERSON) {
               return original / RangesKt.coerceAtLeast((double)1 + 0.2 * ClientEventHandler.artilleryIndicatorZoom, 0.1)
            } else {
               val var8: Entity = var10000.getVehicle()
               if (var8 is VehicleEntity && (var8 as VehicleEntity).banHand(var10000 as LivingEntity)) {
                  return (var8 as VehicleEntity)
                     .getSensitivity(
                        original, ClientEventHandler.zoomVehicle, (var8 as VehicleEntity).getSeatIndex(var10000 as Entity), (var8 as VehicleEntity).onGround()
                     )
                  } else {
                  if (stack.getItem() is GunItem) {
                     val var9: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
                     val customSens: Int = var9.sensitivity.get()
                     if (!var10000.getMainHandItem().isEmpty() && mc.options.getCameraType() === CameraType.FIRST_PERSON) {
                        return original
                           / RangesKt.coerceAtLeast((double)1 + 0.2 * (var9.zoom() - 0.3 * (double)customSens) * ClientEventHandler.zoomTime, 0.1)
                           * ((ControlConfig.MOUSE_SENSITIVITY.get() as java.lang.Number).floatValue() / 100.0F)
                        }
                  }

                  return original
               }
            }
         }
      }
   }
}
