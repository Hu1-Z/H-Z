package com.atsuishio.superbwarfare.command.builder

internal class EarlyCommandReturn(result: Int) : RuntimeException {
   public final val result: Int

   init {
      this.result = result
   }

   public open fun fillInStackTrace(): EarlyCommandReturn {
      return this
   }
}
