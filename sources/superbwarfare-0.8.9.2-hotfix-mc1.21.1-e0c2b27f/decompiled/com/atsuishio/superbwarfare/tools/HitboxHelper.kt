package com.atsuishio.superbwarfare.tools

import java.util.LinkedList
import java.util.WeakHashMap
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

public object HitboxHelper {
   private final val PLAYER_POSITION: WeakHashMap<Player, LinkedList<Vec3>> = WeakHashMap()
   private final val PLAYER_HITBOXES: WeakHashMap<Player, LinkedList<AABB>> = WeakHashMap()
   private final val PLAYER_VELOCITY: WeakHashMap<Player, LinkedList<Vec3>> = WeakHashMap()
   private final val SAVE_TICK: Double = Math.floor(20.5)

   public fun onPlayerTick(player: Player) {
      if (player.isSpectator()) {
         PLAYER_POSITION.remove(player)
         PLAYER_HITBOXES.remove(player)
         PLAYER_VELOCITY.remove(player)
      } else {
         val positions: LinkedList = PLAYER_POSITION.computeIfAbsent(player, { p0: Any ->
            `$tmp0`(p0) as LinkedList
         })
         val boxes: LinkedList = PLAYER_HITBOXES.computeIfAbsent(player, { p0: Any ->
            `$tmp0`(p0) as LinkedList
         })
         val velocities: LinkedList = PLAYER_VELOCITY.computeIfAbsent(player, { p0: Any ->
            `$tmp0`(p0) as LinkedList
         })
         positions.addFirst(player.position())
         boxes.addFirst(player.getBoundingBox())
         velocities.addFirst(getPlayerVelocity(player))
         if (positions.size() > 2) {
            positions.removeLast()
         }

         if (boxes.size() > SAVE_TICK) {
            boxes.removeLast()
            velocities.removeLast()
         }
      }
   }

   public fun onPlayerLoggedOut(player: Player) {
      PLAYER_POSITION.remove(player)
      PLAYER_HITBOXES.remove(player)
      PLAYER_VELOCITY.remove(player)
   }

   @JvmStatic
   public fun getPlayerVelocity(entity: Player): Vec3 {
      val positions: LinkedList = PLAYER_POSITION.computeIfAbsent(entity, { p0: Any ->
         `$tmp0`(p0) as LinkedList
      })
      if (positions.size() > 1) {
         val currPos: Vec3 = CollectionsKt.first(positions) as Vec3
         val prevPos: Vec3 = CollectionsKt.last(positions) as Vec3
         return Vec3(currPos.x - prevPos.x, currPos.y - prevPos.y, currPos.z - prevPos.z)
      } else {
         return Vec3(0.0, 0.0, 0.0)
      }
   }

   @JvmStatic
   public fun getBoundingBox(entity: Player, ping: Int): AABB {
      if (PLAYER_HITBOXES.containsKey(entity)) {
         var var4: Any = PLAYER_HITBOXES.get(entity)
         var4 = (var4 as LinkedList).get(RangesKt.coerceIn(ping, 0, (var4 as LinkedList).size() - 1))
         return var4 as AABB
      } else {
         val var10000: AABB = entity.getBoundingBox()
         return var10000
      }
   }

   @JvmStatic
   public fun getVelocity(entity: Player, ping: Int): Vec3 {
      if (PLAYER_VELOCITY.containsKey(entity)) {
         var var10000: Any = PLAYER_VELOCITY.get(entity)
         var10000 = (var10000 as LinkedList).get(RangesKt.coerceIn(ping, 0, (var10000 as LinkedList).size() - 1))
         return var10000 as Vec3
      } else {
         return getPlayerVelocity(entity)
      }
   }
}
