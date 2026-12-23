package com.atsuishio.superbwarfare.tools

import java.util.UUID
import net.minecraft.nbt.CompoundTag

public object GunsTool {
   @JvmStatic
   public fun getGunDoubleTag(tag: CompoundTag, name: String): Double {
      return INSTANCE.getGunDoubleTag(tag, name, 0.0)
   }

   public fun getGunDoubleTag(tag: CompoundTag, name: String, defaultValue: Double): Double {
      val data: CompoundTag = tag.getCompound("GunData")
      return if (!data.contains(name)) defaultValue else data.getDouble(name)
   }

   public fun getGunUUID(tag: CompoundTag): UUID? {
      if (!tag.contains("GunData")) {
         return null
      } else {
         val data: CompoundTag = tag.getCompound("GunData")
         return if (!data.hasUUID("UUID")) null else data.getUUID("UUID")
      }
   }
}
