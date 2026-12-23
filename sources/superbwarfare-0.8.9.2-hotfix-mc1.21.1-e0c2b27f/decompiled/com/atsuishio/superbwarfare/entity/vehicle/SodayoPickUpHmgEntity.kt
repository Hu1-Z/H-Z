package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public class SodayoPickUpHmgEntity(type: EntityType<SodayoPickUpHmgEntity>, world: Level) : VehicleEntity(type, world) {
   public override fun baseTick() {
      super.baseTick()
      if (this.decoyInputDown()) {
         this.horn()
      }
   }
}
