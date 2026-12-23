package com.atsuishio.superbwarfare.data.gun.subdata

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag

public class AmmoSlot(tag: CompoundTag) {
   private final val tag: CompoundTag

   init {
      this.tag = tag
   }

   private final val slot: CompoundTag
      private final get() {
         val var10000: CompoundTag = this.tag.getCompound("AmmoSlot")
         return var10000
      }


   private fun getOrCreateSlot(): CompoundTag {
      if (!this.tag.contains("AmmoSlot")) {
         this.tag.put("AmmoSlot", CompoundTag() as Tag)
      }

      return this.slot
   }

   public fun getAmmo(slot: String): Int {
      val arr: IntArray = this.slot.getIntArray(slot)
      return if (arr.length > 0) arr[0] else 0
   }

   public fun getVirtualAmmo(slot: String): Int {
      val arr: IntArray = this.slot.getIntArray(slot)
      return if (arr.length > 1) arr[1] else 0
   }

   public fun set(slot: String, ammo: Int, virtualAmmo: Int) {
      if (ammo <= 0 && virtualAmmo <= 0) {
         this.reset(slot)
      } else {
         this.getOrCreateSlot().putIntArray(slot, intArrayOf(ammo, virtualAmmo))
      }
   }

   public fun reset(slot: String) {
      val slotTag: CompoundTag = this.slot
      slotTag.remove(slot)
      if (slotTag.isEmpty()) {
         this.tag.remove("AmmoSlot")
      }
   }

   public fun reset() {
      this.tag.remove("AmmoSlot")
   }

   public companion object {
      public const val AMMO_SLOT: String = "AmmoSlot"
   }
}
