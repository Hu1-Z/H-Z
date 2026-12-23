package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.world.entity.Entity

public interface IFastMotionSync {
   public open fun shouldSyncMotion(): Boolean {
   }

   public open fun syncMotionInterval(): Int {
   }

   public open fun isFastMoving(): Boolean {
   }

   public open fun syncMotion() {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun shouldSyncMotion(`$this`: IFastMotionSync): Boolean {
         true
      }

      @JvmStatic
      fun syncMotionInterval(`$this`: IFastMotionSync): Int {
         -1
      }

      @JvmStatic
      fun isFastMoving(`$this`: IFastMotionSync): Boolean {
         true
      }

      @JvmStatic
      fun syncMotion(`$this`: IFastMotionSync) {
         val var10000: Entity = `$this` as? Entity
         if ((`$this` as? Entity) != null) {
            if (!var10000.level().isClientSide) {
               if (`$this`.shouldSyncMotion()) {
                  val interval: Int = `$this`.syncMotionInterval()
                  if (interval > 0 && var10000.tickCount % interval == 0) {
                     MinecraftUtil.sendPacketToTrackingThis(`$this` as Entity, ClientMotionSyncMessage(var10000))
                  } else if (interval < 0) {
                     MinecraftUtil.sendPacketToTrackingThis(`$this` as Entity, ClientMotionSyncMessage(var10000))
                  }
               }
            }
         }
      }
   }
}
