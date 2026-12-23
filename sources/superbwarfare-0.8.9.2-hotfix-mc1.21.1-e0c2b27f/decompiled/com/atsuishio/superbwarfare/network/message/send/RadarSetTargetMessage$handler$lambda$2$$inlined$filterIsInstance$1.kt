package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import kotlin.jvm.functions.Function1

// $VF: Class flags could not be determined
internal class `RadarSetTargetMessage$handler$lambda$2$$inlined$filterIsInstance$1` : Function1<Object, java.lang.Boolean> {
   @JvmStatic
   public RadarSetTargetMessage$handler$lambda$2$$inlined$filterIsInstance$1 INSTANCE = RadarSetTargetMessage$handler$lambda$2$$inlined$filterIsInstance$1();

   fun invoke(it: Any): java.lang.Boolean {
      it is AutoAimableEntity
   }
}
