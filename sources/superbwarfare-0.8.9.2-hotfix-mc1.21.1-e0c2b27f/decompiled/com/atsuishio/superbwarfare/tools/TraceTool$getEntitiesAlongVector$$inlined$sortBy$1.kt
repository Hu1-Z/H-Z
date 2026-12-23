package com.atsuishio.superbwarfare.tools

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 TraceTool.kt\ncom/atsuishio/superbwarfare/tools/TraceTool\n*L\n1#1,328:1\n365#2:329\n*E\n"])
internal class `TraceTool$getEntitiesAlongVector$$inlined$sortBy$1`<T> : Comparator {
   override final fun compare(a: T, b: T): Int {
      ComparisonsKt.compareValues((a as TraceTool.RayTraceResultEntity).distance, (b as TraceTool.RayTraceResultEntity).distance)
   }
}
