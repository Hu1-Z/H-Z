package com.atsuishio.superbwarfare.data.gun.value

import net.minecraft.nbt.CompoundTag

public class Timer(tag: CompoundTag, name: String) {
   private final val tag: CompoundTag
   public final val name: String

   init {
      this.tag = tag
      this.name = "$nameTime"
   }

   public fun get(): Int {
      return this.tag.getInt(this.name)
   }

   public fun set(time: Int) {
      if (time <= 0) {
         this.tag.remove(this.name)
      } else {
         this.tag.putInt(this.name, time)
      }
   }

   public fun add(time: Int) {
      this.set(this.get() + time)
   }

   public fun reduce() {
      this.add(-1)
   }

   public fun reset() {
      this.set(0)
   }
}
