package com.atsuishio.superbwarfare.command

import kotlin.enums.EnumEntries

private enum class DestroyType(commandName: String, soft: Boolean, normal: Boolean, hard: Boolean, beastly: Boolean) {
   NONE("none", false, false, false, false),
   SOFT("soft", true, false, false, false),
   NORMAL("normal", true, true, false, false),
   HARD("hard", true, true, true, false),
   BEASTLY("beastly", true, true, true, true);

   public final val commandName: String
   public final val soft: Boolean
   public final val normal: Boolean
   public final val hard: Boolean
   public final val beastly: Boolean

   init {
      this.commandName = commandName
      this.soft = soft
      this.normal = normal
      this.hard = hard
      this.beastly = beastly
   }

   @JvmStatic
   fun getEntries(): EnumEntries<DestroyType> {
      $ENTRIES
   }
}
