package com.atsuishio.superbwarfare.data.gun.value

import kotlin.enums.EnumEntries

public enum class ReloadState {
   NOT_RELOADING,
   NORMAL_RELOADING,
   EMPTY_RELOADING;

   @JvmStatic
   fun getEntries(): EnumEntries<ReloadState> {
      $ENTRIES
   }
}
