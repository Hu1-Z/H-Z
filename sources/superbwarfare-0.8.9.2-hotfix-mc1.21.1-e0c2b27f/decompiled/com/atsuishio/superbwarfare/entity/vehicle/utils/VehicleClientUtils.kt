package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.tools.CameraTool
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Matrix4d

public object VehicleClientUtils {
   @OnlyIn(Dist.CLIENT)
   @JvmStatic
   public fun getCameraRotation(vehicle: VehicleEntity, partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec2? {
      val index: Int = vehicle.getSeatIndex(player as Entity)
      val seat: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), index) as SeatInfo
      val gunData: GunData = vehicle.getGunData(player as Entity)
      if (seat != null) {
         if (seat.cameraPos == null) {
            return null
         }

         if (zoom && gunData != null && (gunData.get(GunProp.SHOOT_POS) as ShootPos).viewDirection != null) {
            return if (ClientEventHandler.isNacelleCam(player))
               Vec2(
                  (float)(-((float)VehicleVecUtils.getYRotFromVector(vehicle.getViewVec(player as Entity, partialTicks))) - ClientMouseHandler.nacelleCameraYaw),
                  (float)(
                     -((float)VehicleVecUtils.getXRotFromVector(vehicle.getViewVec(player as Entity, partialTicks))) + ClientMouseHandler.nacelleCameraPitch
                  )
               )
               else
               Vec2(
                  -((float)VehicleVecUtils.getYRotFromVector(vehicle.getViewVec(player as Entity, partialTicks))),
                  -((float)VehicleVecUtils.getXRotFromVector(vehicle.getViewVec(player as Entity, partialTicks)))
               )
            }

         if (vehicle.useAircraftCamera(index)) {
            return if (ClientEventHandler.isNacelleCam(player))
               Vec2(
                  (float)(vehicle.getYaw(partialTicks) - ClientMouseHandler.nacelleCameraYaw),
                  (float)(vehicle.getPitch(partialTicks) + ClientMouseHandler.nacelleCameraPitch)
               )
               else
               Vec2(
                  (float)(vehicle.getYaw(partialTicks) - ClientMouseHandler.freeCameraYaw),
                  (float)(vehicle.getPitch(partialTicks) + ClientMouseHandler.freeCameraPitch)
               )
            }

         if (zoom || isFirstPerson) {
            return Vec2(
               -((float)VehicleVecUtils.getYRotFromVector(vehicle.cameraDirection(player as Entity, partialTicks))),
               -((float)VehicleVecUtils.getXRotFromVector(vehicle.cameraDirection(player as Entity, partialTicks)))
            )
         }
      }

      return null
   }

   @OnlyIn(Dist.CLIENT)
   @JvmStatic
   public fun getCameraPosition(vehicle: VehicleEntity, partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec3? {
      val index: Int = vehicle.getSeatIndex(player as Entity)
      val seat: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), index) as SeatInfo
      if (seat == null) {
         return null
      } else {
         val data: CameraPos = seat.cameraPos
         val gunData: GunData = vehicle.getGunData(player as Entity)
         if (data != null) {
            if (zoom || isFirstPerson) {
               return if (zoom)
                  (
                     if (gunData != null && (gunData.get(GunProp.SHOOT_POS) as ShootPos).viewPosition != null)
                        vehicle.getViewPos(player as Entity, partialTicks)
                        else
                        vehicle.getZoomPos(player as Entity, partialTicks)
                  )
                  else
                  vehicle.getCameraPos(player as Entity, partialTicks)
               }

            if (vehicle.useAircraftCamera(index)) {
               val transform: Matrix4d = vehicle.getClientVehicleTransform(partialTicks)
               return CameraTool.maxZoom(
                  VehicleVecUtils.transformPosition(
                     transform,
                     data.aircraftCameraPos.x,
                     data.aircraftCameraPos.y + 0.1 * ClientMouseHandler.custom3pDistanceLerp,
                     data.aircraftCameraPos.z - ClientMouseHandler.custom3pDistanceLerp
                  ),
                  transform
               )
            }
         }

         return null
      }
   }

   @OnlyIn(Dist.CLIENT)
   @JvmStatic
   public fun useFixedCameraPos(vehicle: VehicleEntity, entity: Entity?): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      label16@
      if (var10000 == null) {
         return false
      } else {
         val var5: CameraPos = var10000.cameraPos
         return var5 != null && var5.useFixedCameraPos
      }
   }

   @OnlyIn(Dist.CLIENT)
   @JvmStatic
   public fun firstPersonAmmoComponent(vehicle: VehicleEntity, data: GunData, player: Player?): Component {
      val name: java.lang.String = data.get(GunProp.NAME)
      if (name == null || StringsKt.isBlank(name)) {
         val var7: MutableComponent = Component.empty()
         return var7 as Component
      } else {
         val var6: Int = vehicle.getAmmoCount(player as LivingEntity)
         val var10000: MutableComponent = Component.translatable(name, arrayOf(if (var6 == Integer.MAX_VALUE) "∞" else var6))
         return var10000 as Component
      }
   }

   @OnlyIn(Dist.CLIENT)
   @JvmStatic
   public fun thirdPersonAmmoComponent(vehicle: VehicleEntity, data: GunData, player: Player?): Component {
      return firstPersonAmmoComponent(vehicle, data, player)
   }
}
