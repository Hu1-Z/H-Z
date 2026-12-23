package com.atsuishio.superbwarfare.data.gun.value

import kotlin.enums.EnumEntries

public enum class AttachmentType(typeName: String) {
   SCOPE("Scope"),
   MAGAZINE("Magazine"),
   BARREL("Barrel"),
   STOCK("Stock"),
   GRIP("Grip");

   public final val attachmentName: String

   init {
      this.attachmentName = typeName
   }

   @JvmStatic
   fun getEntries(): EnumEntries<AttachmentType> {
      $ENTRIES
   }
}
