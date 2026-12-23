package com.atsuishio.superbwarfare.data.gun.value

import net.minecraft.nbt.CompoundTag

public class DoubleValue(tag: CompoundTag, name: String, defaultValue: Double = 0.0, onSet: (() -> Unit)? = null) {
   private final val tag: CompoundTag
   private final val name: String

   public final var defaultValue: Double
      internal set

   private final val onSet: (() -> Unit)?

   init {
      this.tag = tag
      this.name = name
      this.defaultValue = defaultValue
      this.onSet = onSet
   }

   public fun get(): Double {
      return if (this.tag.contains(this.name)) this.tag.getDouble(this.name) else this.defaultValue
   }

   public fun set(value: Double) {
      if ((if (this.tag.contains(this.name)) this.tag.getDouble(this.name) else this.defaultValue) != value) {
         if (value == this.defaultValue) {
            this.tag.remove(this.name)
         } else {
            this.tag.putDouble(this.name, value)
         }

         if (this.onSet != null) {
            this.onSet()
         }
      }
   }

   public fun add(value: Double) {
      this.set(this.get() + value)
   }

   public fun reset() {
      this.set(this.defaultValue)
   }
}
