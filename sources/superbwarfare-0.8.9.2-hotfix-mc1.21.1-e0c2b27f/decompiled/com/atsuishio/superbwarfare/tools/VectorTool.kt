package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.math.Axis
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Quaternionfc

public object VectorTool {
   @JvmStatic
   public fun calculateAngle(start: Vec3, end: Vec3): Double {
      return VectorToolKt.angleTo(start, end)
   }

   @JvmStatic
   public fun calculateY(x: Float): Float {
      return if (x < -90.0F) -(x + 180.0F) / 90.0F else (if (x <= 90.0F) x / 90.0F else (180.0F - x) / 90.0F)
   }

   @JvmStatic
   public fun combineRotations(partialTicks: Float, entity: VehicleEntity): Quaterniond {
      val var10000: Quaterniond = Quaterniond(Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())) as Quaternionfc)
         .mul(Quaterniond(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())) as Quaternionfc) as Quaterniondc)
         .mul(Quaterniond(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.prevRoll, entity.roll)) as Quaternionfc) as Quaterniondc)
         return var10000
   }

   @JvmStatic
   public fun combineRotationsYaw(partialTicks: Float, entity: VehicleEntity): Quaterniond {
      return Quaterniond(Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())) as Quaternionfc)
   }

   @JvmStatic
   public fun combineRotationsTurret(partialTicks: Float, entity: VehicleEntity): Quaterniond {
      val var4: Quaterniond = combineRotations(partialTicks, entity)
         .mul(Quaterniond(Axis.XP.rotationDegrees(entity.turretCustomPitch) as Quaternionfc) as Quaterniondc)
         .mul(Quaterniond(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.turretYRotO, entity.turretYRot)) as Quaternionfc) as Quaterniondc)
         return var4
   }

   @JvmStatic
   public fun combineRotationsBarrel(partialTicks: Float, entity: VehicleEntity): Quaterniond {
      val var3: Quaterniond = combineRotationsTurret(partialTicks, entity)
         .mul(Quaterniond(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.turretXRotO, entity.turretXRot)) as Quaternionfc) as Quaterniondc)
         return var3
   }

   @JvmStatic
   public fun combineRotationsPassengerWeaponStation(partialTicks: Float, entity: VehicleEntity): Quaterniond {
      val var3: Quaterniond = combineRotationsTurret(partialTicks, entity)
         .mul(
            Quaterniond(
               Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.gunYRotO, entity.gunYRot) - Mth.lerp(partialTicks, entity.turretYRotO, entity.turretYRot)) as Quaternionfc
            ) as Quaterniondc
         )
         return var3
   }

   @JvmStatic
   public fun combineRotationsPassengerWeaponStationBarrel(partialTicks: Float, entity: VehicleEntity): Quaterniond {
      val var4: Quaterniond = combineRotationsPassengerWeaponStation(partialTicks, entity)
         .mul(
            Quaterniond(
               Axis.XP
                  .rotationDegrees(
                     -Mth.clamp(-Mth.lerp(partialTicks, entity.gunXRotO, entity.gunXRot), entity.passengerWeaponMinPitch, entity.passengerWeaponMaxPitch)
                  ) as Quaternionfc
            ) as Quaterniondc
         )
         return var4
   }

   @JvmStatic
   public fun isInLiquid(level: Level, position: Vec3): Boolean {
      val blockPos: BlockPos = BlockPos.containing(position as Position)
      val fluidState: FluidState = level.getFluidState(blockPos)
      return !fluidState.isEmpty() && position.y - blockPos.getY() < fluidState.getHeight(level as BlockGetter, blockPos)
   }

   @JvmStatic
   public fun calculateReflection(v1: Vec3, v0: Vec3): Vec3 {
      return VectorToolKt.minus(v1, VectorToolKt.times(v0, (double)2 * v1.dot(v0)))
   }

   @JvmStatic
   public fun lerpGetEntityBoundingBoxCenter(entity: Entity, partialTick: Float): Vec3 {
      return Vec3(
         Mth.lerp((double)partialTick, entity.xo, entity.getX()),
         Mth.lerp((double)partialTick, entity.yo + (double)(entity.getBbHeight() / (float)2), entity.getY() + (double)(entity.getBbHeight() / (float)2)),
         Mth.lerp((double)partialTick, entity.zo, entity.getZ())
      )
   }

   public fun randomSpreadVec(rng: RandomSource, dir: Vec3, spread: Double): Vec3 {
      val var10000: Vec3 = dir.normalize()
         .add(rng.triangle(0.0, 0.0172275 * spread), rng.triangle(0.0, 0.0172275 * spread), rng.triangle(0.0, 0.0172275 * spread))
         return var10000
   }
}
