package com.atsuishio.superbwarfare.entity.vehicle.base

import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public open class SpArtilleryEntity(type: EntityType<*>, world: Level) : ArtilleryEntity(type, world) {
   public override fun canBind(): Boolean {
      return true
   }
}
