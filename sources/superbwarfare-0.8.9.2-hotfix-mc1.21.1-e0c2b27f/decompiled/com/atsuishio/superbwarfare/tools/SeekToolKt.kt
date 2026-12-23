package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.tools.SeekTool.Builder
import java.util.function.Predicate
import net.minecraft.world.entity.Entity

public infix fun <T> Predicate<T>.and(other: Predicate<T>): Predicate<T> {
   return { it: Any ->
      `$this_and`.test(it) && `$other`.test(it)
   }
}

public infix fun <T> Predicate<T>.or(other: Predicate<T>): Predicate<T> {
   return { it: Any ->
      `$this_or`.test(it) || `$other`.test(it)
   }
}

public operator fun <T> Predicate<T>.not(): Predicate<T> {
   return { it: Any ->
      !`$this_not`.test(it)
   }
}

public fun Entity.seekLiving(range: Double, angle: Double): Entity? {
   return SeekTool.seekLivingEntity(`$this$seekLiving`, range, angle)
}

public fun Entity.seekLivingList(range: Double, angle: Double): List<Entity> {
   return SeekTool.seekLivingEntities(`$this$seekLivingList`, range, angle)
}

public fun Entity.seekAny(range: Double, angle: Double): Entity? {
   return SeekTool.seekEntity(`$this$seekAny`, range, angle)
}

public fun Entity.seekQuery(block: (Builder) -> Unit): Builder {
   return SeekTool.seekQuery$default(SeekTool.INSTANCE, `$this$seekQuery`, false, block, 2, null)
}
