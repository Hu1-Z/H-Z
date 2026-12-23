package com.atsuishio.superbwarfare.tools

import net.minecraft.util.Mth

public fun ClosedRange<Int>.lerp(delta: Double): Double {
   return Mth.clamp(
      delta, (double)(`$this$lerp`.getStart() as java.lang.Number).intValue(), (double)(`$this$lerp`.getEndInclusive() as java.lang.Number).intValue()
   )
}

public fun ClosedRange<Int>.lerp(delta: Float): Double {
   return lerp(`$this$lerp`, (double)delta)
}

public fun ClosedFloatingPointRange<Double>.lerp(delta: Double): Double {
   return Mth.lerp(delta, (`$this$lerp`.getStart() as java.lang.Number).doubleValue(), (`$this$lerp`.getEndInclusive() as java.lang.Number).doubleValue())
}

public fun ClosedFloatingPointRange<Double>.lerp(delta: Float): Double {
   return lerp(`$this$lerp`, (double)delta)
}
