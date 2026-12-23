package com.atsuishio.superbwarfare.client.overlay.components

public data class AnchorPoint(baseX: (Float) -> Float, baseY: (Float) -> Float, componentX: (Float) -> Float, componentY: (Float) -> Float) {
   public final val baseX: (Float) -> Float
   public final val baseY: (Float) -> Float
   public final val componentX: (Float) -> Float
   public final val componentY: (Float) -> Float

   init {
      this.baseX = baseX
      this.baseY = baseY
      this.componentX = componentX
      this.componentY = componentY
   }

   public fun offset(x: Float, y: Float): AnchorPoint {
      return copy$default(this, { width: Float ->
         (`this$0`.baseX(width) as java.lang.Number).floatValue() + `$x`
      }, { height: Float ->
         (`this$0`.baseY(height) as java.lang.Number).floatValue() + `$y`
      }, null, null, 12, null)
   }

   public fun offsetX(x: Float): AnchorPoint {
      return copy$default(this, { width: Float ->
         (`this$0`.baseX(width) as java.lang.Number).floatValue() + `$x`
      }, null, null, null, 14, null)
   }

   public fun offsetY(y: Float): AnchorPoint {
      return copy$default(this, null, { height: Float ->
         (`this$0`.baseY(height) as java.lang.Number).floatValue() + `$y`
      }, null, null, 13, null)
   }

   public fun getX(width: Float): Float {
      return (this.baseX(width) as java.lang.Number).floatValue()
   }

   public fun getY(height: Float): Float {
      return (this.baseY(height) as java.lang.Number).floatValue()
   }

   public operator fun component1(): (Float) -> Float {
      return this.baseX
   }

   public operator fun component2(): (Float) -> Float {
      return this.baseY
   }

   public operator fun component3(): (Float) -> Float {
      return this.componentX
   }

   public operator fun component4(): (Float) -> Float {
      return this.componentY
   }

   public fun copy(
      baseX: (Float) -> Float = this.baseX,
      baseY: (Float) -> Float = this.baseY,
      componentX: (Float) -> Float = this.componentX,
      componentY: (Float) -> Float = this.componentY
   ): AnchorPoint {
      return AnchorPoint(baseX, baseY, componentX, componentY)
   }

   public override fun toString(): String {
      return "AnchorPoint(baseX=${this.baseX}, baseY=${this.baseY}, componentX=${this.componentX}, componentY=${this.componentY})"
   }

   public override fun hashCode(): Int {
      return ((this.baseX.hashCode() * 31 + this.baseY.hashCode()) * 31 + this.componentX.hashCode()) * 31 + this.componentY.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is AnchorPoint
            && this.baseX == (other as AnchorPoint).baseX
            && this.baseY == (other as AnchorPoint).baseY
            && this.componentX == (other as AnchorPoint).componentX
            && this.componentY == (other as AnchorPoint).componentY
         }
   }
}
