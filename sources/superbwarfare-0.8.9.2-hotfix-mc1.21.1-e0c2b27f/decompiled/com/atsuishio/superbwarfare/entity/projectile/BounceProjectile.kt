package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.tools.VectorTool
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Direction.Axis
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.phys.Vec3

public abstract class BounceProjectile : FastThrowableProjectile {
   open fun BounceProjectile(type: EntityType<out ThrowableItemProjectile>, level: Level) {
      super(type, level)
   }

   open fun BounceProjectile(type: EntityType<out ThrowableItemProjectile>, x: Double, y: Double, z: Double, level: Level) {
      super(type, x, y, z, level)
   }

   open fun BounceProjectile(type: EntityType<out ThrowableItemProjectile>, shooter: Entity?, level: Level) {
      super(type, shooter, level)
   }

   public override fun projectileMove(level: Level) {
      val vec: Vec3 = this.getDeltaMovement()
      this.updateRotation()
      this.setDeltaMovement(vec.scale(if (this.isInWater()) 0.8 else 1.0))
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -((double)this.getCustomGravity()), 0.0))
      if (level is ServerLevel && this.canPassThroughFluid()) {
         val var10001: Vec3 = this.position()
         if (VectorTool.isInLiquid(level, var10001)) {
            this.setDeltaMovement(this.getDeltaMovement().scale(RangesKt.coerceIn((double)this.getUnderwaterMotionScaleValue(), 0.0, 1.0)))
         }
      }

      var f: Float = 0.98F
      if (this.onGround()) {
         val pos: BlockPos = this.getBlockPosBelowThatAffectsMyMovement()
         f = level.getBlockState(pos).getFriction(level as LevelReader, pos, this as Entity) * 0.98F
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply((double)f, 0.98, (double)f))
      this.move(MoverType.SELF, this.getDeltaMovement())
   }

   public open fun bounce(direction: Direction) {
      if (this.getDeltaMovement().length() < 0.15) {
         this.setDeltaMovement(Vec3.ZERO)
      } else {
         val var10000: Axis = direction.getAxis()
         when (if (var10000 == null) -1 else BounceProjectile.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
            1 -> this.setDeltaMovement(this.getDeltaMovement().multiply(-0.6, 0.8, 0.8))
            2 -> {
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, -0.5, 0.8))
               if (this.getDeltaMovement().y() < this.getCustomGravity()) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.0, 1.0))
               }
            }
            3 -> this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.8, -0.6))
            else -> throw NoWhenBranchMatchedException()
         }
      }
   }
}
