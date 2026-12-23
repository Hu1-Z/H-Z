package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import java.util.UUID
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.LevelEntityGetter

public object EntityFindUtil {
   @JvmStatic
   public fun getEntities(level: Level): LevelEntityGetter<Entity>? {
      if (level is ServerLevel) {
         return (level as ServerLevel).getEntities()
      } else {
         return if (level is ClientLevel) (level as ClientLevel).getEntities() else null
      }
   }

   @JvmStatic
   public fun findEntity(level: Level, uuidString: String?): Entity? {
      if (uuidString != null && uuidString.length() == 36) {
         var var3: UUID
         try {
            var3 = UUID.fromString(uuidString)
         } catch (var5: IllegalArgumentException) {
            return null
         }

         val var10000: Entity
         if (level is ServerLevel) {
            var10000 = (level as ServerLevel).getEntity(var3)
         } else {
            val var6: ClientLevel = level as? ClientLevel
            if ((level as? ClientLevel) != null) {
               val var7: LevelEntityGetter = var6.getEntities()
               if (var7 != null) {
                  return var7.get(var3) as Entity
               }
            }

            var10000 = null
         }

         return var10000
      } else {
         return null
      }
   }

   @JvmStatic
   public fun findPlayer(level: Level, uuidString: String): Player? {
      val var2: Entity = findEntity(level, uuidString)
      return var2 as? Player
   }

   @JvmStatic
   public fun findDrone(level: Level, uuidString: String): DroneEntity? {
      val var2: Entity = findEntity(level, uuidString)
      return var2 as? DroneEntity
   }
}
