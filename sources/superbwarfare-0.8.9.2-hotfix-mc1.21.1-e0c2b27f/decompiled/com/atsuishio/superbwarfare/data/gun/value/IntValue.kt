package com.atsuishio.superbwarfare.data.gun.value

import net.minecraft.nbt.CompoundTag

public class IntValue(tag: CompoundTag, name: String, defaultValue: Int = 0, onSet: (() -> Unit)? = null) {
   private final val tag: CompoundTag
   private final val name: String

   public final var defaultValue: Int
      internal set

   private final val onSet: (() -> Unit)?

   init {
      this.tag = tag
      this.name = name
      this.defaultValue = defaultValue
      this.onSet = onSet
   }

   public fun get(): Int {
      return if (this.tag.contains(this.name)) this.tag.getInt(this.name) else this.defaultValue
   }

   public fun set(value: Int) {
      if ((if (this.tag.contains(this.name)) this.tag.getInt(this.name) else this.defaultValue) != value) {
         if (value == this.defaultValue) {
            this.tag.remove(this.name)
         } else {
            this.tag.putInt(this.name, value)
         }

         if (this.onSet != null) {
            this.onSet()
         }
      }
   }

   public fun add(value: Int) {
      this.set(this.get() + value)
   }

   public fun reset() {
      this.set(this.defaultValue)
   }

   public fun reduce() {
      this.set(Math.max(this.get() - 1, 0))
   }
}
