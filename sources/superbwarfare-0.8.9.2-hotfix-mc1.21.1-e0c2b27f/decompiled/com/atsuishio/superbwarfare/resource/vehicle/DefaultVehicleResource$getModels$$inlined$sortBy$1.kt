package com.atsuishio.superbwarfare.resource.vehicle

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 DefaultVehicleResource.kt\ncom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource\n*L\n1#1,328:1\n62#2:329\n*E\n"])
internal class `DefaultVehicleResource$getModels$$inlined$sortBy$1`<T> : Comparator {
   override final fun compare(a: T, b: T): Int {
      ComparisonsKt.compareValues((a as VehicleModelPojo).distance, (b as VehicleModelPojo).distance)
   }
}
