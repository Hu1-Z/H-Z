package com.atsuishio.superbwarfare.world.phys

import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

public class ExtendedEntityRayTraceResult(result: EntityResult) : EntityHitResult(result.entity, result.hitVec) {
   public final val headshot: Boolean
      public final get() {
         return this.headshot
      }


   public final val legShot: Boolean
      public final get() {
         return this.legShot
      }


   init {
      this.headshot = result.headshot
      this.legShot = result.legShot
   }

   public constructor(entityHitResult: EntityHitResult)  {
      val var10003: Entity = entityHitResult.getEntity()
      val var10004: Vec3 = entityHitResult.getLocation()
      this(EntityResult(var10003, var10004, false, false))
   }
}
