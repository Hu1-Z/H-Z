package com.atsuishio.superbwarfare.data.gun.value

import com.atsuishio.superbwarfare.data.gun.value.base.TagValue
import net.minecraft.nbt.CompoundTag

public class StringValue(tag: CompoundTag, name: String, defaultValue: String = "", onSet: (() -> Unit)? = null) : TagValue<java.lang.String> {
   private final val tag: CompoundTag
   private final val name: String
   public open val defaultValue: String
   private final val onSet: (() -> Unit)?

   init {
      this.tag = tag
      this.name = name
      this.defaultValue = defaultValue
      this.onSet = onSet
   }

   public open fun get(): String {
      val var10000: java.lang.String
      if (this.tag.contains(this.name)) {
         var10000 = this.tag.getString(this.name)
      } else {
         var10000 = this.defaultValue
      }

      return var10000
   }

   public open fun set(value: String) {
      if (!((if (this.tag.contains(this.name)) this.tag.getString(this.name) else this.defaultValue) == value)) {
         if (value == this.defaultValue) {
            this.tag.remove(this.name)
         } else {
            this.tag.putString(this.name, value)
         }

         if (this.onSet != null) {
            this.onSet()
         }
      }
   }

   override fun reset() {
      TagValue.DefaultImpls.reset(this)
   }
}
