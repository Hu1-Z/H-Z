package com.atsuishio.superbwarfare.api.event

import com.atsuishio.superbwarfare.world.phys.EntityResult
import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.7")
public open class ProjectileHitEvent private constructor(owner: Entity?, projectile: Projectile, hitVec: Vec3) : Event, ICancellableEvent {
   public final val owner: Entity?
   public final val projectile: Projectile
   public final val hitVec: Vec3

   init {
      this.owner = owner
      this.projectile = projectile
      this.hitVec = hitVec
   }

   public class HitBlock(pos: BlockPos, state: BlockState, face: Direction, owner: Entity?, projectile: Projectile, hitVec: Vec3) : ProjectileHitEvent(
         owner, projectile, hitVec
      ) {
      public final val pos: BlockPos
      public final val state: BlockState
      public final val face: Direction

      init {
         this.pos = pos
         this.state = state
         this.face = face
      }
   }

   public class HitEntity(owner: Entity?, projectile: Projectile, result: ExtendedEntityRayTraceResult) : ProjectileHitEvent {
      public final val result: ExtendedEntityRayTraceResult
      public final val target: Entity

      public final val isHeadshot: Boolean
         public final get() {
            return this.isHeadshot
         }


      public final val isLegShot: Boolean
         public final get() {
            return this.isLegShot
         }


      init {
         val var10003: Vec3 = result.getLocation()
         super(owner, projectile, var10003, null)
         this.result = result
         val var10001: Entity = this.result.getEntity()
         this.target = var10001
         this.isHeadshot = this.result.headshot
         this.isLegShot = this.result.legShot
      }

      public constructor(owner: Entity?, projectile: Projectile, target: Entity, hitVec: Vec3) : this(
            owner, projectile, ExtendedEntityRayTraceResult(EntityResult(target, hitVec, false, false))
         )   }
}
