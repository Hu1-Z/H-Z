package com.atsuishio.superbwarfare.perk.js

import net.minecraft.nbt.CompoundTag

public class PerkTagProxy(tag: CompoundTag) {
   private final val tag: CompoundTag

   init {
      this.tag = tag
   }

   public fun getInt(key: String): Int {
      return this.tag.getInt(key)
   }

   public fun putInt(key: String, value: Int) {
      this.tag.putInt(key, value)
   }

   public fun getBoolean(key: String): Boolean {
      return this.tag.getBoolean(key)
   }

   public fun putBoolean(key: String, value: Boolean) {
      this.tag.putBoolean(key, value)
   }

   public fun getShort(key: String): Short {
      return this.tag.getShort(key)
   }

   public fun putShort(key: String, value: Short) {
      this.tag.putShort(key, value)
   }

   public fun getDouble(key: String): Double {
      return this.tag.getDouble(key)
   }

   public fun putDouble(key: String, value: Double) {
      this.tag.putDouble(key, value)
   }

   public fun getString(key: String): String {
      val var10000: java.lang.String = this.tag.getString(key)
      return var10000
   }

   public fun putString(key: String, value: String) {
      this.tag.putString(key, value)
   }

   public fun has(key: String): Boolean {
      return this.tag.contains(key)
   }

   public fun remove(key: String) {
      this.tag.remove(key)
   }

   public fun isEmpty(): Boolean {
      return this.tag.isEmpty()
   }

   public fun reduceCooldown(key: String) {
      if (this.tag.contains(key)) {
         val next: Int = this.tag.getInt(key) - 1
         if (next <= 0) {
            this.tag.remove(key)
         } else {
            this.tag.putInt(key, next)
         }
      }
   }
}
