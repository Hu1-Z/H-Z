package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.UUID
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

public class SodayoPickUpTowEntity(type: EntityType<SodayoPickUpTowEntity>, world: Level) : VehicleEntity(type, world) {
   public override fun baseTick() {
      super.baseTick()
      if (this.decoyInputDown()) {
         this.horn()
      }
   }

   public override fun vehicleShoot(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?) {
      super.vehicleShoot(living, uuid, targetPos)
      val barrelVector: Vec3 = this.getBarrelVector(1.0F)
      val pos: Vec3 = this.getShootPos(living as Entity, 1.0F).add(barrelVector.scale(-0.5))

      for (entity in this.level()
         .getEntities(
            EntityTypeTest.forClass(Entity.class),
            AABB(pos, pos).inflate(0.75).move(barrelVector.scale(-2.0)).expandTowards(barrelVector.scale(-5.0)),
            { p0: Any ->
               `$tmp0`(p0)
            }
         )) {
         val var10001: RegistryAccess = entity.level().registryAccess()
         entity.hurt(ModDamageTypes.causeBurnDamage(var10001, living as Entity), (float)30 - (float)2 * entity.distanceTo(this))
         val force: Double = 4 - 0.7 * entity.distanceTo(this)
         entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z)
      }

      val var11: Level = this.level()
      if (var11 is ServerLevel) {
         val var10000: Vec3 = VectorToolKt.unaryMinus(barrelVector)
         ParticleTool.spawnMediumCannonMuzzleParticles(var10000, pos, var11 as ServerLevel, this)
         ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, pos, var11 as ServerLevel, this)
      }
   }
}
