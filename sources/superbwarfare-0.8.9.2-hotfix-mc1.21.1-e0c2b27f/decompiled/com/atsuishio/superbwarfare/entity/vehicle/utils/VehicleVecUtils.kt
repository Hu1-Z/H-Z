package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.data.StringOrVec3
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.math.Axis
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3f
import org.joml.Vector4d

public object VehicleVecUtils {
   @JvmStatic
   public fun transformPosition(transform: Matrix4d, x: Double, y: Double, z: Double): Vector4d {
      val var10000: Vector4d = transform.transform(Vector4d(x, y, z, 1.0))
      return var10000
   }

   @JvmStatic
   public fun getYRotFromVector(vec3: Vec3): Double {
      return Mth.atan2(vec3.x, vec3.z) * (180.0 / Math.PI)
   }

   @JvmStatic
   public fun getXRotFromVector(vec3: Vec3): Double {
      return Mth.atan2(vec3.y, vec3.horizontalDistance()) * (180.0 / Math.PI)
   }

   @JvmStatic
   public fun getSubmergedHeight(entity: Entity): Double {
      return entity.getFluidTypeHeight(entity.level().getFluidState(entity.blockPosition()).getFluidType())
   }

   @JvmStatic
   public fun getUpVec(q: Quaternionf): Vec3 {
      val dir: Vector3f = Vector3f()
      q.positiveY(dir)
      return Vec3(dir.x, dir.y, dir.z)
   }

   @JvmStatic
   public fun getFrontVec(q: Quaternionf): Vec3 {
      val dir: Vector3f = Vector3f()
      q.positiveZ(dir)
      return Vec3(dir.x, dir.y, dir.z)
   }

   @JvmStatic
   public fun getRightVec(q: Quaternionf): Vec3 {
      val dir: Vector3f = Vector3f()
      q.positiveX(dir)
      dir.negate()
      return Vec3(dir.x, dir.y, dir.z)
   }

   @JvmStatic
   public fun eulerToQuaternion(yaw: Float, pitch: Float, roll: Float): Quaternionf {
      val cy: Double = org.joml.Math.cos((double)yaw * 0.5 * (double)(float) (Math.PI / 180.0))
      val sy: Double = org.joml.Math.sin((double)yaw * 0.5 * (double)(float) (Math.PI / 180.0))
      val cp: Double = org.joml.Math.cos((double)pitch * 0.5 * (double)(float) (Math.PI / 180.0))
      val sp: Double = org.joml.Math.sin((double)pitch * 0.5 * (double)(float) (Math.PI / 180.0))
      val cr: Double = org.joml.Math.cos((double)roll * 0.5 * (double)(float) (Math.PI / 180.0))
      val sr: Double = org.joml.Math.sin((double)roll * 0.5 * (double)(float) (Math.PI / 180.0))
      val q: Quaternionf = Quaternionf()
      q.w = (float)(cy * cp * cr + sy * sp * sr)
      q.x = (float)(cy * cp * sr - sy * sp * cr)
      q.y = (float)(sy * cp * sr + cy * sp * cr)
      q.z = (float)(sy * cp * cr - cy * sp * sr)
      return q
   }

   @JvmStatic
   public fun calculateAngle(move: Vec3, view: Vec3): Double {
      val nMove: Vec3 = move.multiply(1.0, 0.0, 1.0).normalize()
      val nView: Vec3 = view.multiply(1.0, 0.0, 1.0).normalize()
      return VectorToolKt.angleTo(nMove, nView)
   }

   @JvmStatic
   public fun entityEyePos(entity: Entity, partialTicks: Float): Vec3 {
      return Vec3(
         Mth.lerp((double)partialTicks, entity.xo, entity.getX()),
         Mth.lerp((double)partialTicks, entity.yo + (double)entity.getEyeHeight(), entity.getEyeY()),
         Mth.lerp((double)partialTicks, entity.zo, entity.getZ())
      )
   }

   @JvmStatic
   public fun simulate3P(entity: Entity, partialTicks: Float, distance: Double, height: Double): Vec3 {
      return Vec3(
         Mth.lerp((double)partialTicks, entity.xo, entity.getX()) - distance * entity.getViewVector(partialTicks).x,
         Mth.lerp((double)partialTicks, entity.yo + (double)entity.getEyeHeight() + height, entity.getEyeY() + height)
            - distance * entity.getViewVector(partialTicks).y,
         Mth.lerp((double)partialTicks, entity.zo, entity.getZ()) - distance * entity.getViewVector(partialTicks).z
      )
   }

   @JvmStatic
   public fun setDriverAngle(vehicle: VehicleEntity, player: Player) {
      if (vehicle.hasTurret()) {
         val barrelVector: Vec3 = vehicle.getBarrelVector(1.0F)
         val xRot: Double = getXRotFromVector(barrelVector)
         val yRot: Double = getYRotFromVector(barrelVector)
         player.xRotO = -((float)xRot)
         player.setXRot(-((float)xRot))
         player.yRotO = -((float)yRot)
         player.setYRot(-((float)yRot))
         player.setYHeadRot(-((float)yRot))
      } else {
         player.xRotO = vehicle.getXRot()
         player.setXRot(vehicle.getXRot())
         player.yRotO = vehicle.getYRot()
         player.setYRot(vehicle.getYRot())
      }
   }

   @JvmStatic
   public fun getDamageSourceAngle(vehicle: VehicleEntity, source: DamageSource, multiplier: Float): Float {
      run label16@{
         var attacker: Entity = source.getEntity()
         if (attacker == null) {
            attacker = source.getDirectEntity()
         }

         return if (attacker != null)
            (float)org.joml.Math.max(
               (double)1.0F
                  - (double)multiplier
                     * Vec3(vehicle.getX(), vehicle.getY() + (double)(vehicle.getBbHeight() / (float)2), vehicle.getZ())
                        .vectorTo(attacker.position())
                        .normalize()
                        .dot(vehicle.getViewVector(1.0F)),
               0.5
            )
            else
            1.0F
         }
   }

   @JvmStatic
   public fun getViewVec(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         val var20: Vec3 = vehicle.getViewVector(partialTicks)
         return var20
      } else {
         val stringOrVec3: StringOrVec3 = (var10000.get(GunProp.SHOOT_POS) as ShootPos).viewDirection
         if (stringOrVec3 == null) {
            return vehicle.getShootVec(entity, partialTicks)
         } else if (stringOrVec3.isString) {
            if (stringOrVec3.string == "Bomb") {
               val var13: Vec3 = ClientEventHandler.bombHitPosO
               val var14: Vec3 = ClientEventHandler.bombHitPos
               val var19: Vec3 = getViewPos(vehicle, entity, partialTicks)
                  .vectorTo(
                     Vec3(
                        Mth.lerp((double)partialTicks, ClientEventHandler.bombHitPosO.x, ClientEventHandler.bombHitPos.x),
                        Mth.lerp((double)partialTicks, var13.y, var14.y),
                        Mth.lerp((double)partialTicks, var13.z, var14.z)
                     )
                  )
                  return var19
            } else {
               val var10001: java.lang.String = stringOrVec3.string
               return vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity))
            }
         } else {
            val var17: Vec3 = stringOrVec3.vec3
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks),
               var17.x + stringOrVec3.vec3.x,
               var17.y + stringOrVec3.vec3.y,
               var17.z + stringOrVec3.vec3.z
            )
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks), var17.x, var17.y, var17.z
            )
            val var18: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
               return var18
         }
      }
   }

   @JvmStatic
   public fun getViewPos(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         return entityEyePos(entity, partialTicks)
      } else {
         val vec3: Vec3 = (var10000.get(GunProp.SHOOT_POS) as ShootPos).viewPosition
         val var6: Vec3
         if (vec3 == null) {
            var6 = vehicle.getCameraPos(entity, partialTicks)
         } else {
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks), vec3.x, vec3.y, vec3.z
            )
            var6 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
         }

         return var6
      }
   }

   @JvmStatic
   public fun getSeekVec(vehicle: VehicleEntity, entity: Entity?, partialTicks: Float): Vec3? {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         return vehicle.getViewVector(partialTicks)
      } else {
         val var10: SeekWeaponInfo = var10000.get(GunProp.SEEK_WEAPON_INFO)
         val stringOrVec3: StringOrVec3 = if (var10 != null) var10.seekDirection else null
         if (stringOrVec3 == null) {
            return vehicle.getShootVec(entity, partialTicks)
         } else if (stringOrVec3.isString) {
            val var10001: java.lang.String = stringOrVec3.string
            return vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity))
         } else {
            val var11: Vec3 = stringOrVec3.vec3
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks),
               var11.x + stringOrVec3.vec3.x,
               var11.y + stringOrVec3.vec3.y,
               var11.z + stringOrVec3.vec3.z
            )
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks), var11.x, var11.y, var11.z
            )
            return Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z).vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z)).normalize()
         }
      }
   }

   @JvmStatic
   public fun getShootVec(vehicle: VehicleEntity, entity: Entity?, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         val var12: Vec3 = vehicle.getViewVector(partialTicks)
         return var12
      } else {
         val stringOrVec3: StringOrVec3 = var10000.fireDirection()
         if (stringOrVec3.isString) {
            val var13: java.lang.String = stringOrVec3.string
            return vehicle.getVectorFromString(var13, partialTicks, vehicle.getSeatIndex(entity))
         } else {
            val vec3: Vec3 = var10000.firePosition()
            val var10: Matrix4d = vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks)
            val var10001: Double = vec3.x
            val var10002: Vec3 = stringOrVec3.vec3
            val worldPosition: Vector4d = transformPosition(var10, var10001 + var10002.x, vec3.y + stringOrVec3.vec3.y, vec3.z + stringOrVec3.vec3.z)
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks), vec3.x, vec3.y, vec3.z
            )
            val var11: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
               return var11
         }
      }
   }

   @JvmStatic
   public fun getShootVec(vehicle: VehicleEntity, weaponName: String, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(weaponName)
      if (var10000 == null) {
         val var12: Vec3 = vehicle.getViewVector(partialTicks)
         return var12
      } else {
         val stringOrVec3: StringOrVec3 = var10000.fireDirection()
         if (stringOrVec3.isString) {
            return vehicle.getVectorFromString(stringOrVec3.string, partialTicks)
         } else {
            val vec3: Vec3 = var10000.firePosition()
            val var10: Matrix4d = vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks)
            val var10001: Double = vec3.x
            val var10002: Vec3 = stringOrVec3.vec3
            val worldPosition: Vector4d = transformPosition(var10, var10001 + var10002.x, vec3.y + stringOrVec3.vec3.y, vec3.z + stringOrVec3.vec3.z)
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).transform, partialTicks), vec3.x, vec3.y, vec3.z
            )
            val var11: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
               return var11
         }
      }
   }

   @JvmStatic
   public fun getDefaultBarrelDirection(vehicle: VehicleEntity, entity: Entity?, partialTicks: Float): Vec3? {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         return null
      } else {
         val direct: StringOrVec3 = (var10000.get(GunProp.SHOOT_POS) as ShootPos).defaultBarrelDirection
         if (direct != null) {
            val var10: Vec3 = direct.vec3
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).defaultTransform, partialTicks),
               var10.x + direct.vec3.x,
               var10.y + direct.vec3.y,
               var10.z + direct.vec3.z
            )
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).defaultTransform, partialTicks), var10.x, var10.y, var10.z
            )
            return Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z).vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z)).normalize()
         } else {
            return null
         }
      }
   }

   @JvmStatic
   public fun getDefaultBarrelDirection(vehicle: VehicleEntity, weaponName: String, partialTicks: Float): Vec3? {
      val var10000: GunData = vehicle.getGunData(weaponName)
      if (var10000 == null) {
         return vehicle.getViewVector(partialTicks)
      } else {
         val direct: StringOrVec3 = (var10000.get(GunProp.SHOOT_POS) as ShootPos).defaultBarrelDirection
         if (direct != null) {
            val var10: Vec3 = direct.vec3
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).defaultTransform, partialTicks),
               var10.x + direct.vec3.x,
               var10.y + direct.vec3.y,
               var10.z + direct.vec3.z
            )
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString((var10000.get(GunProp.SHOOT_POS) as ShootPos).defaultTransform, partialTicks), var10.x, var10.y, var10.z
            )
            return Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z).vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z)).normalize()
         } else {
            return null
         }
      }
   }

   @JvmStatic
   public fun getCameraPos(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         return entityEyePos(entity, partialTicks)
      } else {
         val var9: CameraPos = var10000.cameraPos
         if (var9 == null) {
            return entityEyePos(entity, partialTicks)
         } else if (var9.useSimulate3P) {
            val var8: Vec2 = var9.simulate3PPos
            return simulate3P(entity, partialTicks, (double)var8.x, (double)var8.y)
         } else if (var9.useFixedCameraPos) {
            val vec3: Vec3 = var9.position
            val worldPosition: Vector4d = transformPosition(vehicle.getTransformFromString(var9.transform, partialTicks), vec3.x, vec3.y, vec3.z)
            return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
         } else {
            return entityEyePos(entity, partialTicks)
         }
      }
   }

   @JvmStatic
   public fun getCameraDirection(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         val var18: Vec3 = entity.getViewVector(partialTicks)
         return var18
      } else {
         val var12: CameraPos = var10000.cameraPos
         if (var12 == null) {
            val var17: Vec3 = entity.getViewVector(partialTicks)
            return var17
         } else if (var12.useSimulate3P) {
            val var16: Vec3 = entity.getViewVector(partialTicks)
            return var16
         } else {
            val stringOrVec3: StringOrVec3 = var12.direction
            if (stringOrVec3.isString) {
               val var15: Vec3
               if (stringOrVec3.string == "Default") {
                  if (ClientEventHandler.zoomVehicle) {
                     var15 = vehicle.getZoomDirection(entity, partialTicks)
                  } else {
                     val var11: Vec3 = entity.getViewVector(partialTicks)
                     var15 = var11
                  }
               } else {
                  val var19: java.lang.String = stringOrVec3.string
                  var15 = vehicle.getVectorFromString(var19, partialTicks, vehicle.getSeatIndex(entity))
               }

               return var15
            } else {
               val vec3: Vec3 = var12.position
               val var13: Matrix4d = vehicle.getTransformFromString(var12.transform, partialTicks)
               val var10001: Double = vec3.x
               val var10002: Vec3 = stringOrVec3.vec3
               val worldPosition: Vector4d = transformPosition(var13, var10001 + var10002.x, vec3.y + stringOrVec3.vec3.y, vec3.z + stringOrVec3.vec3.z)
               val var14: Vec3 = getCameraPos(vehicle, entity, partialTicks).vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z)).normalize()
               return var14
            }
         }
      }
   }

   @JvmStatic
   public fun getZoomPos(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         return entityEyePos(entity, partialTicks)
      } else {
         val var8: CameraPos = var10000.cameraPos
         if (var8 == null) {
            return entityEyePos(entity, partialTicks)
         } else {
            val vec3: Vec3 = var8.zoomPosition
            val var9: Vec3
            if (vec3 != null) {
               val worldPosition: Vector4d = transformPosition(vehicle.getTransformFromString(var8.transform, partialTicks), vec3.x, vec3.y, vec3.z)
               var9 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
            } else {
               var9 = getCameraPos(vehicle, entity, partialTicks)
            }

            return var9
         }
      }
   }

   @JvmStatic
   public fun getZoomDirection(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         val var18: Vec3 = entity.getViewVector(partialTicks)
         return var18
      } else {
         val var12: CameraPos = var10000.cameraPos
         if (var12 == null) {
            val var17: Vec3 = entity.getViewVector(partialTicks)
            return var17
         } else {
            val stringOrVec3: StringOrVec3 = var12.zoomDirection
            if (stringOrVec3 != null) {
               val var14: Vec3
               if (stringOrVec3.isString) {
                  val var10001: java.lang.String = stringOrVec3.string
                  var14 = vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity))
               } else {
                  var var15: Vec3 = var12.zoomPosition
                  if (var15 == null) {
                     var15 = Vec3.ZERO
                  }

                  val var16: Matrix4d = vehicle.getTransformFromString(var12.transform, partialTicks)
                  val var19: Double = var15.x
                  val var10002: Vec3 = stringOrVec3.vec3
                  val worldPosition: Vector4d = transformPosition(var16, var19 + var10002.x, var15.y + stringOrVec3.vec3.y, var15.z + stringOrVec3.vec3.z)
                  val var7: Vec3 = vehicle.getShootPos(entity, partialTicks).vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z)).normalize()
                  var14 = var7
               }

               return var14
            } else {
               val var13: Vec3 = entity.getViewVector(partialTicks)
               return var13
            }
         }
      }
   }

   @JvmStatic
   public fun getVehicleYOffsetTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      transform.translate(
         Mth.lerp((double)partialTicks, vehicle.xo, vehicle.getX()),
         Mth.lerp((double)partialTicks, vehicle.yo + vehicle.rotateOffsetHeight, vehicle.getY() + vehicle.rotateOffsetHeight),
         Mth.lerp((double)partialTicks, vehicle.zo, vehicle.getZ())
      )
      transform.rotate(Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, vehicle.yRotO, vehicle.getYRot())) as Quaternionfc)
      transform.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, vehicle.xRotO, vehicle.getXRot())) as Quaternionfc)
      transform.rotate(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, vehicle.prevRoll, vehicle.roll)) as Quaternionfc)
      return transform
   }

   @JvmStatic
   public fun getVehicleFlatTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      transform.translate(
         Mth.lerp((double)partialTicks, vehicle.xo, vehicle.getX()),
         Mth.lerp((double)partialTicks, vehicle.yo, vehicle.getY()),
         Mth.lerp((double)partialTicks, vehicle.zo, vehicle.getZ())
      )
      transform.rotate(Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, vehicle.yRotO, vehicle.getYRot())) as Quaternionfc)
      return transform
   }

   @JvmStatic
   public fun getClientVehicleTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      transform.translate(
         Mth.lerp((double)partialTicks, vehicle.xo, vehicle.getX()),
         Mth.lerp((double)partialTicks, vehicle.yo + vehicle.rotateOffsetHeight, vehicle.getY() + vehicle.rotateOffsetHeight),
         Mth.lerp((double)partialTicks, vehicle.zo, vehicle.getZ())
      )
      transform.rotate(
         Axis.YP.rotationDegrees((float)((double)(-Mth.lerp(partialTicks, vehicle.yRotO, vehicle.getYRot())) + ClientMouseHandler.freeCameraYaw)) as Quaternionfc
      )
      transform.rotate(
         Axis.XP.rotationDegrees((float)((double)Mth.lerp(partialTicks, vehicle.xRotO, vehicle.getXRot()) + ClientMouseHandler.freeCameraPitch)) as Quaternionfc
      )
      return transform
   }

   @JvmStatic
   public fun getTurretTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transformV: Matrix4d = vehicle.getVehicleTransformWithCustomPitch(partialTicks)
      val transform: Matrix4d = Matrix4d()
      val var10000: Vec3 = vehicle.turretPos
      if (var10000 == null) {
         return transformV
      } else {
         val worldPosition: Vector4d = transformPosition(transform, var10000.x, var10000.y, var10000.z)
         transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z)
         transformV.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, vehicle.turretYRotO, vehicle.turretYRot)) as Quaternionfc)
         return transformV
      }
   }

   @JvmStatic
   public fun getTurretVector(vehicle: VehicleEntity, partialTicks: Float): Vec3 {
      val transform: Matrix4d = getTurretTransform(vehicle, partialTicks)
      val rootPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 0.0)
      val targetPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(Vec3(targetPosition.x, targetPosition.y, targetPosition.z))
      return var10000
   }

   @JvmStatic
   public fun getBarrelTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transformT: Matrix4d = getTurretTransform(vehicle, partialTicks)
      val transform: Matrix4d = Matrix4d()
      val pos: Vec3 = vehicle.barrelPosition
      val worldPosition: Vector4d = transformPosition(transform, pos.x, pos.y, pos.z)
      transformT.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      transformT.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, vehicle.turretXRotO, vehicle.turretXRot)) as Quaternionfc)
      return transformT
   }

   @JvmStatic
   public fun getGunTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transformT: Matrix4d = getTurretTransform(vehicle, partialTicks)
      val transform: Matrix4d = Matrix4d()
      val var10000: Vec3 = vehicle.passengerWeaponStationPosition
      if (var10000 == null) {
         return transformT
      } else {
         val worldPosition: Vector4d = transformPosition(transform, var10000.x, var10000.y, var10000.z)
         transformT.translate(worldPosition.x, worldPosition.y, worldPosition.z)
         transformT.rotate(
            Axis.YP
               .rotationDegrees(Mth.lerp(partialTicks, vehicle.gunYRotO, vehicle.gunYRot) - Mth.lerp(partialTicks, vehicle.turretYRotO, vehicle.turretYRot)) as Quaternionfc
         )
         return transformT
      }
   }

   @JvmStatic
   public fun getPassengerWeaponStationBarrelTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transformG: Matrix4d = getGunTransform(vehicle, partialTicks)
      val transform: Matrix4d = Matrix4d()
      val pos: Vec3 = vehicle.passengerWeaponStationBarrelPosition
      val worldPosition: Vector4d = transformPosition(transform, pos.x, pos.y, pos.z)
      transformG.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      transformG.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, vehicle.gunXRotO, vehicle.gunXRot)) as Quaternionfc)
      return transformG
   }

   @JvmStatic
   public fun getPassengerWeaponStationVector(vehicle: VehicleEntity, partialTicks: Float): Vec3 {
      val transform: Matrix4d = getPassengerWeaponStationBarrelTransform(vehicle, partialTicks)
      val rootPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 0.0)
      val targetPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(Vec3(targetPosition.x, targetPosition.y, targetPosition.z))
      return var10000
   }
}
