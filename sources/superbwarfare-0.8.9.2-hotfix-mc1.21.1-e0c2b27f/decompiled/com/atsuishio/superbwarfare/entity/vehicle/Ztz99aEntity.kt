package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.ParticleTool
import java.util.UUID
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public class Ztz99aEntity(type: EntityType<Ztz99aEntity>, world: Level) : VehicleEntity(type, world) {
   public open var turretXRot: Float = -3.0F
      internal final set

   public open var turretXRotO: Float = -3.0F
      internal final set

   public override fun vehicleShoot(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?) {
      val level: Level = if (living != null) living.level() else null
      if (level is ServerLevel && living == this.getFirstPassenger() && this.getWeaponIndex(0) == 0) {
         ParticleTool.spawnBigCannonMuzzleParticles(
            this.getShootVec(living as Entity, 1.0F), this.getShootPos(living as Entity, 1.0F), level as ServerLevel, this
         )
      }

      super.vehicleShoot(living, uuid, targetPos)
   }
}
