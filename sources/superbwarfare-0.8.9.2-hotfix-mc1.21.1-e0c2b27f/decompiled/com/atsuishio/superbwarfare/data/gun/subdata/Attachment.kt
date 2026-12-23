package com.atsuishio.superbwarfare.data.gun.subdata

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType
import net.minecraft.nbt.CompoundTag

public class Attachment(gun: GunData) {
   private final val gun: GunData
   private final val attachment: CompoundTag

   init {
      this.gun = gun
      this.attachment = this.gun.attachment()
   }

   public fun get(type: AttachmentType): Int {
      return this.attachment.getInt(type.attachmentName)
   }

   public fun set(type: AttachmentType, value: Int) {
      if (this.attachment.getInt(type.attachmentName) != value) {
         this.attachment.putInt(type.attachmentName, value)
         this.gun.nbtVersion.invalidateStructural()
      }
   }
}
