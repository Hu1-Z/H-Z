package com.atsuishio.superbwarfare.data.gun

public class NbtVersion {
   public final var structural: Int
      private set

   public final var state: Int
      private set

   public fun invalidateStructural() {
      var var1: Int = this.structural++
      var1 = this.state++
   }

   public fun invalidateState() {
      val var1: Int = this.state++
   }
}
