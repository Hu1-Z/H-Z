package com.atsuishio.superbwarfare.datagen.builder

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.item.Item

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 ResearchingRecipeBuilder.kt\ncom/atsuishio/superbwarfare/datagen/builder/ResearchingRecipeBuilder\n*L\n1#1,328:1\n42#2:329\n*E\n"])
internal class `ResearchingRecipeBuilder$special$$inlined$sortBy$1`<T> : Comparator {
   override final fun compare(a: T, b: T): Int {
      ComparisonsKt.compareValues((a as Item).getDescriptionId(), (b as Item).getDescriptionId())
   }
}
