package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModParticleTypes
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class A10Entity(type: EntityType<A10Entity>, world: Level) : VehicleEntity(type, world) {
   public override fun onEngine1Damaged(pos: Vec3) {
      if (this.level().isClientSide) {
         val random: Float = 2 * (this.random.nextFloat() - 0.5F)
         var var10001: ParticleOptions = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
         var10001 = var10001
         var var10004: Level = this.level()
         this.addRandomParticle(var10001, pos, 0.0F, var10004, 0.25F, 5)
         val var4: SimpleParticleType = ParticleTypes.LARGE_SMOKE
         var10001 = var4 as ParticleOptions
         var10004 = this.level()
         this.addRandomParticle(var10001, pos, 0.5F, var10004, 0.001F, 1)
         var10001 = CustomCloudOption(1.0F, 0.25F, 0.0F, (int)(240 + 40 * random), 2.5F + 0.5F * random, -0.07F, true, true)
         var10004 = this.level()
         this.addRandomParticle(var10001, pos, 0.5F, var10004, 1.5F, 1)
      }
   }

   public override fun onEngine2Damaged(pos: Vec3) {
      if (this.level().isClientSide) {
         val random: Float = 2 * (this.random.nextFloat() - 0.5F)
         var var10001: ParticleOptions = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
         var10001 = var10001
         var var10004: Level = this.level()
         this.addRandomParticle(var10001, pos, 0.0F, var10004, 0.25F, 5)
         val var4: SimpleParticleType = ParticleTypes.LARGE_SMOKE
         var10001 = var4 as ParticleOptions
         var10004 = this.level()
         this.addRandomParticle(var10001, pos, 0.5F, var10004, 0.001F, 1)
         var10001 = CustomCloudOption(1.0F, 0.25F, 0.0F, (int)(240 + 40 * random), 2.5F + 0.5F * random, -0.07F, true, true)
         var10004 = this.level()
         this.addRandomParticle(var10001, pos, 0.5F, var10004, 1.5F, 1)
      }
   }

   public override fun baseTick() {
      super.baseTick()
      val gearUp: Boolean = this.getGearUp() && this.getSynchedGearRot() > 0.0F && this.getSynchedGearRot() < 1.0F || this.getSynchedGearRot() == 1.0F
      val gearDown: Boolean = !this.getGearUp() && this.getSynchedGearRot() > 0.0F && this.getSynchedGearRot() < 1.0F || this.getSynchedGearRot() == 0.0F
      if (this.level().isClientSide) {
         val var10000: VehicleAnimationInstance = this.getAnim()
         if (var10000 == null) {
            return
         }

         val var4: VehicleAnimationContext = var10000.context
         if (var4 == null) {
            return
         }

         if (gearUp && !this.getWasGearUp()) {
            VehicleAnimationContext.stopAnimation$default(var4, "animation.a_10.gear_down", 0, 2, null)
            VehicleAnimationContext.playAnimation$default(var4, "animation.a_10.gear_up", AnimationPlayType.PLAY_ONCE_HOLD, 0, 4, null)
         } else if (gearDown && this.getWasGearUp()) {
            VehicleAnimationContext.stopAnimation$default(var4, "animation.a_10.gear_up", 0, 2, null)
            VehicleAnimationContext.playAnimation$default(var4, "animation.a_10.gear_down", AnimationPlayType.PLAY_ONCE_HOLD, 0, 4, null)
         }

         this.setWasGearUp(gearUp)
      }
   }
}
