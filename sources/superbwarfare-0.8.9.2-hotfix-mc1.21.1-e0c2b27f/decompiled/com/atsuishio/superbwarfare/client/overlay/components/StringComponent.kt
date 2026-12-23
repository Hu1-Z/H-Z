package com.atsuishio.superbwarfare.client.overlay.components

import com.atsuishio.superbwarfare.client.overlay.RenderContext
import net.minecraft.client.gui.Font
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

public class StringComponent(baseAnchorPoint: AnchorPoint = CENTER,
   componentAnchorPoint: AnchorPoint = LEFT_TOP,
   font: Font = font,
   component: MutableComponent = Component.empty(),
   color: Int = -1,
   dropShadow: Boolean = false
) : BaseComponent(baseAnchorPoint, componentAnchorPoint) {
   public final var font: Font
      internal set

   public final var component: MutableComponent
      internal set

   public final var color: Int
      internal set

   public final var dropShadow: Boolean
      internal set

   init {
      this.font = font
      this.component = component
      this.color = color
      this.dropShadow = dropShadow
   }

   public open val width: Float
      public open get() {
         return this.font.getSplitter().stringWidth(this.component.getVisualOrderText())
      }


   public open val height: Float
      public open get() {
         return this.font.lineHeight
      }


   public override fun RenderContext.renderComponent() {
      `$this$renderComponent`.guiGraphics
         .drawString(
            this.font, this.component.getVisualOrderText(), this.getX(`$this$renderComponent`), this.getY(`$this$renderComponent`), this.color, this.dropShadow
         )
      }

   fun StringComponent() {
      this(null, null, null, null, 0, false, 63, null)
   }
}
