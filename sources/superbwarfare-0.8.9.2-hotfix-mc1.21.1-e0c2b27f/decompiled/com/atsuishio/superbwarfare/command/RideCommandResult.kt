package com.atsuishio.superbwarfare.command

import net.minecraft.network.chat.Component

private data class RideCommandResult(success: Boolean, message: Component, index: Int) {
   public final val success: Boolean
   public final val message: Component
   public final val index: Int

   init {
      this.success = success
      this.message = message
      this.index = index
   }

   public operator fun component1(): Boolean {
      return this.success
   }

   public operator fun component2(): Component {
      return this.message
   }

   public operator fun component3(): Int {
      return this.index
   }

   public fun copy(success: Boolean = this.success, message: Component = this.message, index: Int = this.index): RideCommandResult {
      return RideCommandResult(success, message, index)
   }

   public override fun toString(): String {
      return "RideCommandResult(success=${this.success}, message=${this.message}, index=${this.index})"
   }

   public override fun hashCode(): Int {
      return (java.lang.Boolean.hashCode(this.success) * 31 + this.message.hashCode()) * 31 + Integer.hashCode(this.index)
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is RideCommandResult
            && this.success == (other as RideCommandResult).success
            && this.message == (other as RideCommandResult).message
            && this.index == (other as RideCommandResult).index
         }
   }
}
