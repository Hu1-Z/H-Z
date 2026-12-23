package com.atsuishio.superbwarfare.data.gun.value

import com.atsuishio.superbwarfare.data.gun.value.base.TagValue
import net.minecraft.nbt.CompoundTag

public class BooleanValue(tag: CompoundTag, name: String, defaultValue: Boolean = false, onSet: (() -> Unit)? = null) : TagValue<java.lang.Boolean> {
   private final val tag: CompoundTag
   private final val name: String
   public open val defaultValue: Boolean
   private final val onSet: (() -> Unit)?

   init {
      this.tag = tag
      this.name = name
      this.defaultValue = defaultValue
      this.onSet = onSet
   }

   public open fun get(): Boolean {
      return if (this.tag.contains(this.name)) this.tag.getBoolean(this.name) else this.defaultValue
   }

   public open fun set(value: Boolean) {
      if ((if (this.tag.contains(this.name)) this.tag.getBoolean(this.name) else this.defaultValue) != value) {
         if (value == this.defaultValue) {
            this.tag.remove(this.name)
         } else {
            this.tag.putBoolean(this.name, value)
         }

         if (this.onSet != null) {
            this.onSet()
         }
      }
   }

   public override fun reset() {
      this.set(this.defaultValue.booleanValue())
   }
}
