package com.atsuishio.superbwarfare.compat.realcamera

import com.xtracr.realcamera.RealCameraCore
import com.xtracr.realcamera.util.CrosshairUtil
import net.neoforged.fml.ModList

public object RealCameraCompatHolder {
   @JvmStatic
   public fun hasMod(): Boolean {
      return ModList.get().isLoaded("realcamera")
   }

   @JvmStatic
   public fun getCompatMoveX(moveX: Float): Float {
      var moveXx: Float = moveX
      if (RealCameraCore.isActive()) {
         moveXx += (float)CrosshairUtil.offset.x()
      }

      return moveXx
   }

   @JvmStatic
   public fun getCompatMoveY(moveY: Float): Float {
      var moveYx: Float = moveY
      if (RealCameraCore.isActive()) {
         moveYx -= (float)CrosshairUtil.offset.y()
      }

      return moveYx
   }
}
