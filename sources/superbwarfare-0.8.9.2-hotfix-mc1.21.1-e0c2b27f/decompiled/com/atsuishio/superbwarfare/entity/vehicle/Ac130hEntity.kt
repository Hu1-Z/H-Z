package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public open class Ac130hEntity(type: EntityType<Ac130hEntity>, world: Level) : VehicleEntity(type, world) {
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
            VehicleAnimationContext.stopAnimation$default(var4, "animation.ac_130h.gear_down", 0, 2, null)
            VehicleAnimationContext.playAnimation$default(var4, "animation.ac_130h.gear_up", AnimationPlayType.PLAY_ONCE_HOLD, 0, 4, null)
         } else if (gearDown && this.getWasGearUp()) {
            VehicleAnimationContext.stopAnimation$default(var4, "animation.ac_130h.gear_up", 0, 2, null)
            VehicleAnimationContext.playAnimation$default(var4, "animation.ac_130h.gear_down", AnimationPlayType.PLAY_ONCE_HOLD, 0, 4, null)
         }

         this.setWasGearUp(gearUp)
      }
   }
}
