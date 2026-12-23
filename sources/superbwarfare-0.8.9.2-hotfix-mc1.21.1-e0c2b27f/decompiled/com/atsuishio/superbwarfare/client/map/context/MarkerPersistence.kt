package com.atsuishio.superbwarfare.client.map.context

import com.atsuishio.superbwarfare.client.map.TacticalMapCache
import java.io.File
import java.util.LinkedHashSet
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation

@SourceDebugExtension(["SMAP\nMarkerPersistence.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MarkerPersistence.kt\ncom/atsuishio/superbwarfare/client/map/context/MarkerPersistence\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,88:1\n1625#2:89\n1869#2:90\n1870#2:92\n1626#2:93\n1#3:91\n*S KotlinDebug\n*F\n+ 1 MarkerPersistence.kt\ncom/atsuishio/superbwarfare/client/map/context/MarkerPersistence\n*L\n50#1:89\n50#1:90\n50#1:92\n50#1:93\n50#1:91\n*E\n"])
public object MarkerPersistence {
   private fun getMarkerDir(minecraft: Minecraft): File {
      var worldId: java.lang.String
      var var6: java.lang.String
      run label21@{
         worldId = TacticalMapCache.INSTANCE.getWorldIdentifier()
         if (minecraft.level != null) {
            val var10000: ResourceKey = minecraft.level.dimension()
            if (var10000 != null) {
               val var5: ResourceLocation = var10000.location()
               if (var5 != null) {
                  var6 = var5.toString()
                  if (var6 != null) {
                     return@label21
                  }
               }
            }
         }

         var6 = "unknown"
      }

      val dir: File = File(minecraft.gameDirectory, "superbwarfare/tactical_markers/$worldId/${StringsKt.replace$default(var6, ":", "_", false, 4, null)}")
      dir.mkdirs()
      return dir
   }

   private fun markerFile(minecraft: Minecraft, uuid: UUID): File {
      return File(this.getMarkerDir(minecraft), "$uuid.txt")
   }

   public fun loadMarkers(minecraft: Minecraft, markers: MutableList<MapMarker>, connections: MutableMap<UUID, MutableSet<UUID>>) {
      val var10000: Array<File> = this.getMarkerDir(minecraft).listFiles()
      if (var10000 != null) {
         markers.clear()

         for (file in var10000) {
            if (file.isFile()) {
               val var32: java.lang.String = file.getName()
               if (StringsKt.endsWith$default(var32, ".txt", false, 2, null)) {
                  try {
                     val uuid: UUID = UUID.fromString(FilesKt.getNameWithoutExtension(file))
                     val p: java.util.List = StringsKt.split$default(
                        StringsKt.trim(FilesKt.readText$default(file, null, 1, null)).toString(), arrayOf("|"), false, 6, 2, null
                     )
                     if (p.size() >= 5) {
                        markers.add(
                           MapMarker(
                              uuid,
                              p.get(0) as java.lang.String,
                              Integer.parseInt(p.get(1) as java.lang.String),
                              Integer.parseInt(p.get(2) as java.lang.String),
                              Integer.parseInt(p.get(3) as java.lang.String),
                              Integer.parseInt(p.get(4) as java.lang.String)
                           )
                        )
                        if (p.size() >= 6 && (p.get(5) as java.lang.CharSequence).length() > 0) {
                           val var30: java.lang.Iterable = StringsKt.split$default(p.get(5) as java.lang.CharSequence, arrayOf(","), false, 0, 6, null)
                           val `destination$iv`: java.util.Collection = LinkedHashSet()

                           for (`element$iv$iv` in var30) {
                              val s: java.lang.String = `element$iv$iv` as java.lang.String

                              var var23: Any
                              try {
                                 var23 = UUID.fromString(s)
                              } catch (var27: Exception) {
                                 var23 = null
                              }

                              if (var23 != null) {
                                 `destination$iv`.add(var23)
                              }
                           }

                           connections.put(uuid, `destination$iv`)
                        }
                     }
                  } catch (var28: Exception) {
                  }
               }
            }
         }
      }
   }

   public fun saveMarker(minecraft: Minecraft, marker: MapMarker, connections: Map<UUID, Set<UUID>>) {
      try {
         var var9: java.lang.String
         run label25@{
            val var10000: java.util.Set = connections.get(marker.id) as java.util.Set
            if (var10000 != null) {
               var9 = CollectionsKt.joinToString$default(var10000, ",", null, null, 0, null, null, 62, null)
               if (var9 != null) {
                  return@label25
               }
            }

            var9 = ""
         }

         val content: java.lang.String = "${marker.name}|${marker.x}|${marker.y}|${marker.z}|${marker.colorIndex}|$var9"
         val newFile: File = this.markerFile(minecraft, marker.id)
         val tmp: File = File(newFile.getParentFile(), "${newFile.getName()}.tmp")
         newFile.delete()
         FilesKt.writeText$default(tmp, content, null, 2, null)
         tmp.renameTo(newFile)
      } catch (var8: Exception) {
      }
   }

   public fun deleteMarkerFile(minecraft: Minecraft, marker: MapMarker) {
      try {
         this.markerFile(minecraft, marker.id).delete()
      } catch (var4: Exception) {
      }
   }
}
