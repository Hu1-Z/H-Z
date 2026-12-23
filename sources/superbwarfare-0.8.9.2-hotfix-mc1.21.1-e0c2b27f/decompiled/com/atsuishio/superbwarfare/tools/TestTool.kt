package com.atsuishio.superbwarfare.tools

import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nTestTool.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TestTool.kt\ncom/atsuishio/superbwarfare/tools/TestTool\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,88:1\n774#2:89\n865#2,2:90\n*S KotlinDebug\n*F\n+ 1 TestTool.kt\ncom/atsuishio/superbwarfare/tools/TestTool\n*L\n62#1:89\n62#1:90,2\n*E\n"])
public object TestTool {
   @JvmStatic
   public fun renderAABBEdgesWithParticles(
      level: Level,
      aabb: AABB,
      particle: ParticleOptions = ParticleTypes.END_ROD as ParticleOptions,
      step: Double = 0.25,
      sendToAll: Boolean = false
   ) {
      if (level is ServerLevel) {
         if ((level as ServerLevel).getGameTime() % 2 != 0L) {
            val minX: Double = aabb.minX
            val minY: Double = aabb.minY
            val minZ: Double = aabb.minZ
            val maxX: Double = aabb.maxX
            val maxY: Double = aabb.maxY
            val maxZ: Double = aabb.maxZ
            val edges: java.util.List = CollectionsKt.listOf(
               arrayOf(
                  TuplesKt.to(Vec3(aabb.minX, aabb.minY, aabb.minZ), Vec3(maxX, minY, minZ)),
                  TuplesKt.to(Vec3(maxX, minY, minZ), Vec3(maxX, minY, maxZ)),
                  TuplesKt.to(Vec3(maxX, minY, maxZ), Vec3(minX, minY, maxZ)),
                  TuplesKt.to(Vec3(minX, minY, maxZ), Vec3(minX, minY, minZ)),
                  TuplesKt.to(Vec3(minX, maxY, minZ), Vec3(maxX, maxY, minZ)),
                  TuplesKt.to(Vec3(maxX, maxY, minZ), Vec3(maxX, maxY, maxZ)),
                  TuplesKt.to(Vec3(maxX, maxY, maxZ), Vec3(minX, maxY, maxZ)),
                  TuplesKt.to(Vec3(minX, maxY, maxZ), Vec3(minX, maxY, minZ)),
                  TuplesKt.to(Vec3(minX, minY, minZ), Vec3(minX, maxY, minZ)),
                  TuplesKt.to(Vec3(maxX, minY, minZ), Vec3(maxX, maxY, minZ)),
                  TuplesKt.to(Vec3(maxX, minY, maxZ), Vec3(maxX, maxY, maxZ)),
                  TuplesKt.to(Vec3(minX, minY, maxZ), Vec3(minX, maxY, maxZ))
               )
            )
            val var35: Vec3 = Vec3.ZERO
            var var10000: java.util.List
            if (sendToAll) {
               var10000 = (level as ServerLevel).players()
            } else {
               val center: Vec3 = aabb.getCenter()
               var10000 = (level as ServerLevel).players()
               val end: java.lang.Iterable = var10000
               val direction: java.util.Collection = ArrayList()

               for (steps in end) {
                  if ((steps as ServerPlayer).distanceToSqr(center.x, center.y, center.z) <= 4096.0) {
                     direction.add(steps)
                  }
               }

               var10000 = direction as java.util.List
            }

            val players: java.util.List = var10000

            label79@ for (var37 in edges) {
               val var38: Vec3 = var37.component1() as Vec3
               val var40: Vec3 = (var37.component2() as Vec3).subtract(var38)
               val var42: Int = RangesKt.coerceAtLeast((int)Math.ceil(var40.length() / step), 1)
               var var43: Int = 0
               if (0 <= var42) {
                  while (true) {
                     val point: Vec3 = var38.add(var40.scale((double)var43 / (double)var42))

                     for (player in players) {
                        (level as ServerLevel).sendParticles(player, particle, true, point.x, point.y, point.z, 1, var35.x, var35.y, var35.z, 0.0)
                     }

                     if (var43 == var42) {
                        continue@label79
                     }

                     var43++
                  }
               }
            }
         }
      }
   }
}
