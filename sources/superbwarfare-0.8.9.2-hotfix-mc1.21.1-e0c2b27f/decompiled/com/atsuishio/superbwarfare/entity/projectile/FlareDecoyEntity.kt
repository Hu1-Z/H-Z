package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.particle.CustomFlareOption
import com.atsuishio.superbwarfare.init.ModEntities
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class FlareDecoyEntity : Entity {
   public constructor(type: EntityType<out FlareDecoyEntity>, world: Level) : super(type, world)
   public constructor(level: Level) : super(ModEntities.FLARE_DECOY.get() as EntityType, level)
   protected open fun readAdditionalSaveData(compoundTag: CompoundTag) {
   }

   protected open fun addAdditionalSaveData(compoundTag: CompoundTag) {
   }

   protected open fun defineSynchedData(builder: Builder) {
   }

   public open fun tick() {
      super.tick()
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.02, 0.0))
      this.move(MoverType.SELF, this.getDeltaMovement())
      if (this.level().isClientSide()) {
         val l: Double = this.getDeltaMovement().length()

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var i: Double = 0.0
         while (true) {
            if (i < l) break
            val pos: Vec3 = Vec3(this.xo, this.yo + (double)(this.getBbHeight() / (float)2), this.zo).add(this.getDeltaMovement().normalize().scale(-i))
            val random: Float = 2 * (this.random.nextFloat() - 0.5F)
            this.level()
               .addParticle(
                  CustomFlareOption(1.0F, 0.9F, 0.8F, 200, 0.95F, (int)((float)10 + (float)8 * random), 0.03F, 0.25F),
                  pos.x + (double)random * 0.2,
                  pos.y + (double)random * 0.2,
                  pos.z + (double)random * 0.2,
                  0.0,
                  0.0,
                  0.0
               )
               this.level()
               .addParticle(
                  CustomFlareOption(1.0F, 1.0F, 1.0F, 10, 0.5F, (int)((float)10 + (float)8 * random), 0.2F, 0.25F),
                  pos.x + (double)random * 0.2,
                  pos.y + (double)random * 0.2,
                  pos.z + (double)random * 0.2,
                  0.0,
                  0.0,
                  0.0
               )

            i += 2
         }
      }

      if (this.tickCount > 200 || this.isInWater() || this.onGround()) {
         this.discard()
      }
   }

   public fun decoyShoot(entity: Entity, shootVec: Vec3, pVelocity: Float, pInaccuracy: Float) {
      val vec3: Vec3 = shootVec.normalize()
         .add(
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy)
         )
         .scale((double)pVelocity)
         this.setDeltaMovement(entity.getDeltaMovement().scale(0.75).add(vec3))
      val d0: Double = vec3.horizontalDistance()
      this.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
      this.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
      this.yRotO = this.getYRot()
      this.xRotO = this.getXRot()
   }
}
