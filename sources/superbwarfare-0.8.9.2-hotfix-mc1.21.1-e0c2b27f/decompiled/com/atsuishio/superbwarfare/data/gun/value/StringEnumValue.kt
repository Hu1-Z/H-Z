package com.atsuishio.superbwarfare.data.gun.value

import com.atsuishio.superbwarfare.data.gun.value.base.TagValue
import java.util.function.Function
import net.minecraft.nbt.CompoundTag

public open class StringEnumValue<T extends java.lang.Enum<T>>(tag: CompoundTag, name: String, defaultValue: Any, toEnum: Function<String, Any>) : TagValue<T> {
   private final val tag: CompoundTag
   private final val name: String
   public open val defaultValue: Any
   private final val toEnum: Function<String, Any>

   init {
      this.tag = tag
      this.name = name
      this.defaultValue = (T)defaultValue
      this.toEnum = toEnum
   }

   public open fun get(): Any {
      val var10000: Any = this.toEnum.apply(if (this.tag.contains(this.name)) this.tag.getString(this.name) else this.defaultValue.toString())
      return (T)var10000
   }

   public open fun set(value: Any) {
      if (value === this.defaultValue) {
         this.tag.remove(this.name)
      } else {
         this.tag.putString(this.name, value.toString())
      }
   }

   override fun reset() {
      TagValue.DefaultImpls.reset(this)
   }
}
