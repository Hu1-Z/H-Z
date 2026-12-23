package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 ClientEventHandler.kt\ncom/atsuishio/superbwarfare/event/ClientEventHandler\n*L\n1#1,328:1\n1441#2:329\n*E\n"])
internal class `ClientEventHandler$doGunMeleeAttack$$inlined$sortedBy$1`<T> : Comparator {
   fun `ClientEventHandler$doGunMeleeAttack$$inlined$sortedBy$1`(var1: Player) {
      this.$player$inlined = var1
   }

   override final fun compare(a: T, b: T): Int {
      var it: Entity = a as Entity
      var var10000: Vec3 = this.$player$inlined.getLookAngle()
      var var10001: Vec3 = this.$player$inlined.getEyePosition().vectorTo(it.getEyePosition())
      val var8: java.lang.Comparable = VectorToolKt.angleTo(var10000, var10001)
      it = b as Entity
      var10000 = this.$player$inlined.getLookAngle()
      var10001 = this.$player$inlined.getEyePosition().vectorTo(it.getEyePosition())
      ComparisonsKt.compareValues(var8, VectorToolKt.angleTo(var10000, var10001))
   }
}
