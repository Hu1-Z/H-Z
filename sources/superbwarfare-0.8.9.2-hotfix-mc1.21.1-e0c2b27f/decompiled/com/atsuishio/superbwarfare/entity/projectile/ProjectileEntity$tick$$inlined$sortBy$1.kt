package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.world.phys.EntityResult
import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 ProjectileEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/ProjectileEntity\n*L\n1#1,328:1\n359#2:329\n*E\n"])
internal class `ProjectileEntity$tick$$inlined$sortBy$1`<T> : Comparator {
   fun `ProjectileEntity$tick$$inlined$sortBy$1`(var1: ProjectileEntity) {
      this.this$0 = var1
   }

   override final fun compare(a: T, b: T): Int {
      var var10000: Vec3 = (a as EntityResult).hitVec
      var var10001: Entity = this.this$0.getOwner()
      val var8: java.lang.Comparable = var10000.distanceTo(var10001.position())
      var10000 = (b as EntityResult).hitVec
      var10001 = this.this$0.getOwner()
      ComparisonsKt.compareValues(var8, var10000.distanceTo(var10001.position()))
   }
}
