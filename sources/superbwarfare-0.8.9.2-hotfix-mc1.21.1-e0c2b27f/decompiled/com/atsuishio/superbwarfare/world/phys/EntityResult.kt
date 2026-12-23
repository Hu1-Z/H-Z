package com.atsuishio.superbwarfare.world.phys

import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

public class EntityResult(entity: Entity, hitVec: Vec3, headshot: Boolean, legShot: Boolean) {
   public final val entity: Entity

   public final val hitVec: Vec3
      public final get() {
         return this.hitVec
      }


   public final val headshot: Boolean
      public final get() {
         return this.headshot
      }


   public final val legShot: Boolean
      public final get() {
         return this.legShot
      }


   init {
      this.entity = entity
      this.hitVec = hitVec
      this.headshot = headshot
      this.legShot = legShot
   }
}
