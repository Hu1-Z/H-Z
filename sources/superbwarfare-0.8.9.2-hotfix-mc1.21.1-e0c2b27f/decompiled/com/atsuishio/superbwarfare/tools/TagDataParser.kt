package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.Mod
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import java.util.function.Function
import net.minecraft.nbt.ByteTag
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag

public object TagDataParser {
   @JvmOverloads
   @JvmStatic
   public fun parseObject(`object`: JsonObject?, tagModifier: Function<String, Tag?>? = null): CompoundTag {
      val tag: CompoundTag = CompoundTag()
      if (`object` == null) {
         return tag
      } else {
         for (d in `object`.entrySet()) {
            try {
               val var10000: Any = d.getValue()
               val var8: Tag = parseElement(var10000 as JsonElement, tagModifier)
               if (var8 != null) {
                  tag.put(d.getKey() as java.lang.String, var8)
               }
            } catch (var7: Exception) {
               Mod.LOGGER.error("Failed to parse tag {}: {}", d.getKey(), var7)
            }
         }

         return tag
      }
   }

   @JvmStatic
   public fun parseElement(`object`: JsonElement, tagModifier: Function<String, Tag?>?): Tag? {
      if (`object`.isJsonObject()) {
         val var9: CompoundTag = CompoundTag()

         for (var12 in `object`.getAsJsonObject().entrySet()) {
            try {
               val var13: Any = var12.getValue()
               val var14: Tag = parseElement(var13 as JsonElement, tagModifier)
               if (var14 != null) {
                  var9.put(var12.getKey() as java.lang.String, var14)
               }
            } catch (var7: Exception) {
               Mod.LOGGER.error("Failed to parse tag {}: {}", var12.getKey(), var7)
            }
         }

         return var9 as Tag
      } else if (!`object`.isJsonArray()) {
         if (`object`.isJsonPrimitive()) {
            val var8: JsonPrimitive = `object`.getAsJsonPrimitive()
            if (var8.isString()) {
               if (tagModifier != null) {
                  val var10: Tag = tagModifier.apply(var8.getAsString()) as Tag
                  if (var10 != null) {
                     return var10
                  }
               }

               return StringTag.valueOf(var8.getAsString()) as Tag
            } else if (var8.isNumber()) {
               return DoubleTag.valueOf((double)var8.getAsLong()) as Tag
            } else {
               return if (var8.isBoolean()) ByteTag.valueOf(var8.getAsBoolean()) as Tag else null
            }
         } else {
            return null
         }
      } else {
         val prime: ListTag = ListTag()
         val var10000: java.util.Iterator = `object`.getAsJsonArray().iterator()
         val tag: java.util.Iterator = var10000

         while (tag.hasNext()) {
            val d: JsonElement = tag.next() as JsonElement
            prime.add(parseElement(d, tagModifier))
         }

         return prime as Tag
      }
   }

   @JvmOverloads
   @JvmStatic
   fun parseObject(`object`: JsonObject?): CompoundTag {
      parseObject$default(`object`, null, 2, null)
   }
}
