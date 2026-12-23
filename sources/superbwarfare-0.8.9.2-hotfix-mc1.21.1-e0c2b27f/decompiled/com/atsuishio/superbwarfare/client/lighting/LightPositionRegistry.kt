package com.atsuishio.superbwarfare.client.lighting

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap
import it.unimi.dsi.fastutil.longs.LongArrayList
import it.unimi.dsi.fastutil.longs.LongIterator
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import it.unimi.dsi.fastutil.longs.Long2LongMap.Entry
import it.unimi.dsi.fastutil.objects.ObjectIterator
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.lighting.LevelLightEngine
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nLightPositionRegistry.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LightPositionRegistry.kt\ncom/atsuishio/superbwarfare/client/lighting/LightPositionRegistry\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,232:1\n1#2:233\n*E\n"])
public object LightPositionRegistry {
   private const val MAX_ACTIVE_LIGHTS: Int = 2048
   private final val sparks: Long2LongOpenHashMap
   private final val active: LongOpenHashSet = LongOpenHashSet(512)
   private final val expiredBuf: LongArrayList = LongArrayList(128)
   private final var currentTick: Long

   @JvmStatic
   public fun putSpark(packedPos: Long, maxLevel: Int, minLevel: Int, ttlTicks: Int) {
      if (maxLevel > 0 && ttlTicks > 0) {
         if (active.contains(packedPos) || active.size() < 2048) {
            val clampedMax: Int = RangesKt.coerceIn(maxLevel, 1, 15)
            sparks.put(
               packedPos,
               (long)clampedMax shl 48 or (long)RangesKt.coerceIn(minLevel, 1, clampedMax) shl 32 or (currentTick and 65535L) shl 16 or currentTick
                  + (long)ttlTicks and 65535L
            )
            active.add(packedPos)
         }
      }
   }

   @JvmStatic
   public fun putSparkRadius(centerPos: BlockPos, maxLevel: Int, minLevel: Int, ttlTicks: Int, radius: Int = 3) {
      if (maxLevel > 0 && ttlTicks > 0) {
         val clampedMax: Int = RangesKt.coerceIn(maxLevel, 1, 15)
         val clampedMin: Int = RangesKt.coerceIn(minLevel, 1, clampedMax)
         val r: Int = RangesKt.coerceIn(radius, 0, 5)
         if (r == 0) {
            putSpark(centerPos.asLong(), clampedMax, clampedMin, ttlTicks)
         } else {
            val cx: Int = centerPos.getX()
            val cy: Int = centerPos.getY()
            val cz: Int = centerPos.getZ()
            var dx: Int = -r
            if (-r <= r) {
               while (true) {
                  var dy: Int = -r
                  if (-r <= r) {
                     while (true) {
                        var dz: Int = -r
                        if (-r <= r) {
                           while (true) {
                              val dist: Int = (int)Math.sqrt((double)(dx * dx + dy * dy + dz * dz))
                              if (dist <= r) {
                                 putSpark(
                                    BlockPos.asLong(cx + dx, cy + dy, cz + dz), RangesKt.coerceAtLeast(clampedMax - dist, clampedMin), clampedMin, ttlTicks
                                 )
                              }

                              if (dz == r) {
                                 break
                              }

                              dz++
                           }
                        }

                        if (dy == r) {
                           break
                        }

                        dy++
                     }
                  }

                  if (dx == r) {
                     break
                  }

                  dx++
               }
            }
         }
      }
   }

   @JvmStatic
   public fun getLevel(packedPos: Long): Int {
      val packed: Long = sparks.get(packedPos)
      if (packed == 0L) {
         return -1
      } else {
         val maxLevel: Int = (int)(packed ushr 48)
         val minLevel: Int = (int)(packed ushr 32 and 255L)
         val startLow: Long = packed ushr 16 and 65535L
         val expiryLow: Long = packed and 65535L
         val curLow: Long = currentTick and 65535L
         val total: Long = expiryLow - startLow and 65535L
         val elapsed: Long = curLow - startLow and 65535L
         label21@
         if ((curLow - startLow and 65535L) > total) {
            return -1
         } else {
            return if (total == 0L)
               maxLevel
               else
               RangesKt.coerceIn(
                  minLevel + (int)((double)(maxLevel - minLevel) * (1.0 - (double)elapsed / (double)total * ((double)elapsed / (double)total))), 1, 15
               )
            }
      }
   }

   @JvmStatic
   public fun activeIterator(): LongIterator {
      val var10000: LongIterator = active.iterator()
      return var10000
   }

   @JvmStatic
   public fun isEmpty(): Boolean {
      return active.isEmpty()
   }

   @JvmStatic
   public fun removeSpark(packedPos: Long) {
      if (sparks.remove(packedPos) != 0L || active.remove(packedPos)) {
         val var10000: ClientLevel = Minecraft.getInstance().level
         if (var10000 != null) {
            val var5: LevelLightEngine = var10000.getLightEngine()
            if (var5 != null) {
               var5.checkBlock(BlockPos.of(packedPos))
            }
         }
      }
   }

   @JvmStatic
   public fun removeAround(center: BlockPos, radius: Int) {
      val r: Int = RangesKt.coerceAtLeast(radius, 0)
      if (r == 0) {
         removeSpark(center.asLong())
      } else {
         var dx: Int = -r
         if (-r <= r) {
            while (true) {
               var dy: Int = -r
               if (-r <= r) {
                  while (true) {
                     var dz: Int = -r
                     if (-r <= r) {
                        while (true) {
                           if ((int)Math.sqrt((double)(dx * dx + dy * dy + dz * dz)) <= r) {
                              removeSpark(BlockPos.asLong(center.getX() + dx, center.getY() + dy, center.getZ() + dz))
                           }

                           if (dz == r) {
                              break
                           }

                           dz++
                        }
                     }

                     if (dy == r) {
                        break
                     }

                     dy++
                  }
               }

               if (dx == r) {
                  break
               }

               dx++
            }
         }
      }
   }

   @JvmStatic
   public fun tick() {
      val engine: Int = currentTick++
      if (!sparks.isEmpty()) {
         val var10000: ClientLevel = Minecraft.getInstance().level
         val var15: LevelLightEngine = if (var10000 != null) var10000.getLightEngine() else null
         expiredBuf.clear()
         val curLow: Long = currentTick and 65535L
         val var19: ObjectIterator = sparks.long2LongEntrySet().iterator()
         val i: ObjectIterator = var19

         while (i.hasNext()) {
            val entry: Entry = i.next() as Entry
            val key: Long = entry.getLongValue()
            if ((curLow - (key ushr 16 and 65535L) and 65535L) > ((key and 65535L) - (key ushr 16 and 65535L) and 65535L)) {
               expiredBuf.add(entry.getLongKey())
            } else if (var15 != null) {
               var15.checkBlock(BlockPos.of(entry.getLongKey()))
            }
         }

         if (!expiredBuf.isEmpty()) {
            var var16: Int = 0

            for (var17 in (expiredBuf as java.util.Collection).size()..var16) {
               val var18: Long = expiredBuf.getLong(var16)
               sparks.remove(var18)
               active.remove(var18)
               if (var15 != null) {
                  var15.checkBlock(BlockPos.of(var18))
               }
            }

            expiredBuf.clear()
         }
      }
   }

   @JvmStatic
   public fun clear() {
      sparks.clear()
      active.clear()
      expiredBuf.clear()
      currentTick = 0L
   }

   @JvmStatic
   fun {
      val var0: Long2LongOpenHashMap = Long2LongOpenHashMap(512)
      var0.defaultReturnValue(0L)
      sparks = var0
   }
}
