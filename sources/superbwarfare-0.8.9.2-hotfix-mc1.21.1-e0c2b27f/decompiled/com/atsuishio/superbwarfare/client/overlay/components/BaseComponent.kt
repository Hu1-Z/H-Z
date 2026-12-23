package com.atsuishio.superbwarfare.client.overlay.components

import com.atsuishio.superbwarfare.client.overlay.RenderContext

public abstract class BaseComponent {
   public final val baseAnchorPoint: AnchorPoint
   public final val componentAnchorPoint: AnchorPoint

   public final var xOffset: Float
      internal set

   public final var yOffset: Float
      internal set

   open fun BaseComponent(baseAnchorPoint: AnchorPoint, componentAnchorPoint: AnchorPoint) {
      this.baseAnchorPoint = baseAnchorPoint
      this.componentAnchorPoint = componentAnchorPoint
   }

   public final val x: Float
      public final get() {
         return this.baseAnchorPoint.getX((float)`$this$x`.screenWidth)
            + (this.componentAnchorPoint.componentX(this.width) as java.lang.Number).floatValue()
            + this.xOffset
         }


   public final val y: Float
      public final get() {
         return this.baseAnchorPoint.getY((float)`$this$y`.screenHeight)
            + (this.componentAnchorPoint.componentY(this.height) as java.lang.Number).floatValue()
            + this.yOffset
         }


   public abstract val width: Float

   public abstract val height: Float

   public abstract fun RenderContext.renderComponent() {
   }

   public fun shouldRender(): Boolean {
      return true
   }

   open fun BaseComponent() {
      this(null, null, 3, null)
   }
}
