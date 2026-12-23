package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModEntities
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level

public class DroneItem : AbstractDeployerItem {
   public override fun spawnDeployedEntity(level: Level, player: Player): Entity {
      val var10002: Any = ModEntities.DRONE.get()
      return DroneEntity(var10002 as EntityType<out DroneEntity>, level)
   }
}
