package com.atsuishio.superbwarfare.data

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 IncrementalTagUpdater.kt\ncom/atsuishio/superbwarfare/data/IncrementalTagUpdater\n*L\n1#1,328:1\n256#2:329\n*E\n"])
internal class `IncrementalTagUpdater$updateTag$$inlined$sortedBy$1`<T> : Comparator {
   override final fun compare(a: T, b: T): Int {
      ComparisonsKt.compareValues((a as IncrementalTagUpdater.Patch).operation.ordinal(), (b as IncrementalTagUpdater.Patch).operation.ordinal())
   }
}
