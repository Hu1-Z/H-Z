package com.atsuishio.superbwarfare.data.gun.value

import net.minecraft.nbt.CompoundTag

public class Starter(tag: CompoundTag, name: String) {
   private final val tag: CompoundTag
   private final val name: String

   init {
      this.tag = tag
      this.name = "Start$name"
   }

   public fun shouldStart(): Boolean {
      return this.tag.getBoolean(this.name)
   }

   public fun markStart() {
      this.tag.putBoolean(this.name, true)
   }

   public fun finish() {
      this.tag.remove(this.name)
   }

   public fun start(): Boolean {
      if (this.shouldStart()) {
         this.finish()
         return true
      } else {
         return false
      }
   }
}
