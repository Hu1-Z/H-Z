package com.atsuishio.superbwarfare.entity

import com.atsuishio.superbwarfare.tools.OBB
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

public interface OBBEntity {
   public abstract fun getOBBs(): MutableList<OBB> {
   }

   public open fun enableAABB(): Boolean {
   }

   public open fun isInObb(pos: BlockPos, vec3: Vec3): Boolean {
   }

   public open fun isInObb(entity: Entity, vec3: Vec3): Boolean {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun enableAABB(`$this`: OBBEntity): Boolean {
         `$this`.getOBBs().isEmpty()
      }

      @JvmStatic
      fun isInObb(`$this`: OBBEntity, pos: BlockPos, vec3: Vec3): Boolean {
         val obbList: java.util.List = `$this`.getOBBs()
         val vec: Vec3 = Vec3(pos.getX(), pos.getY(), pos.getZ())
         val aabb1: AABB = AABB(vec, vec).inflate(0.3, 0.6, 0.3)

         for (obb in obbList) {
            val var9: OBB = obb.move(vec3)
            val var10000: OBB.Companion = OBB.Companion
            if (var10000.isColliding(var9, aabb1)) {
               true
            }
         }

         false
      }

      @JvmStatic
      fun isInObb(`$this`: OBBEntity, entity: Entity, vec3: Vec3): Boolean {
         for (obb in `$this`.getOBBs()) {
            val var10: OBB = obb.move(vec3)
            if (entity is OBBEntity && !(entity as OBBEntity).enableAABB()) {
               for (obb2 in (entity as OBBEntity).getOBBs()) {
                  if (OBB.Companion.isColliding(var10, obb2)) {
                     true
                  }
               }
            } else {
               val var10000: OBB.Companion = OBB.Companion
               val var10002: AABB = entity.getBoundingBox()
               if (var10000.isColliding(var10, var10002)) {
                  true
               }
            }
         }

         false
      }
   }
}
