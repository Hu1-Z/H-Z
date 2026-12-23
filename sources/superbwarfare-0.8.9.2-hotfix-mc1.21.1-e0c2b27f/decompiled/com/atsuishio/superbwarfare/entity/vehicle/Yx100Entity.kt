package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public class Yx100Entity(type: EntityType<Yx100Entity>, world: Level) : VehicleEntity(type, world) {
   public override fun getTrackAnimationLength(): Int {
      return 80
   }

   public open val customTurretMinPitch: Float
      public open get() {
         return if (Mth.abs(this.getTurretYRot()) > 135.0F) RangesKt.coerceAtMost((Mth.abs(this.getTurretYRot()) - (float)135) * 0.5F, 5.0F) else 0.0F
      }

}
