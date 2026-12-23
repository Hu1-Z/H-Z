package com.atsuishio.superbwarfare.client.tooltip

import com.atsuishio.superbwarfare.client.screens.DogTagEditorScreen
import com.atsuishio.superbwarfare.client.tooltip.component.DogTagImageComponent
import com.atsuishio.superbwarfare.item.curio.DogTagItem
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.world.item.ItemStack

public open class ClientDogTagImageTooltip(tooltip: DogTagImageComponent) : ClientTooltipComponent {
   protected final val tipWidth: Int
   protected final val tipHeight: Int
   protected final val stack: ItemStack

   init {
      this.tipWidth = tooltip.width
      this.tipHeight = tooltip.height
      this.stack = tooltip.stack
   }

   public open fun renderImage(pFont: Font, pX: Int, pY: Int, pGuiGraphics: GuiGraphics) {
      val colors: Array<ShortArray> = DogTagItem.Companion.getColors(this.stack)
      if (!Companion.isAllMinusOne(colors)) {
         pGuiGraphics.pose().pushPose()

         repeat(15) { i ->
            repeat(15) { j ->
               if (colors[i][j] != -1) {
                  pGuiGraphics.fill(
                     5 + pX + i * 4 + 4, 5 + pY + j * 4 + 4, 5 + pX + i * 4, 5 + pY + j * 4, DogTagEditorScreen.Companion.getColorByNum(colors[i][j])
                  )
               }
            }
         }

         pGuiGraphics.pose().popPose()
      }
   }

   public open fun getHeight(): Int {
      return if (!Companion.shouldRenderIcon(this.stack)) 0 else this.tipHeight
   }

   public open fun getWidth(pFont: Font): Int {
      return if (!Companion.shouldRenderIcon(this.stack)) 0 else this.tipWidth
   }

   public companion object {
      public fun shouldRenderIcon(stack: ItemStack): Boolean {
         return !this.isAllMinusOne(DogTagItem.Companion.getColors(stack))
      }

      public fun isAllMinusOne(arr: Array<ShortArray>): Boolean {
         var var2: Int = 0

         for (var3 in (arr as Array<Any>).length..var2) {
            for (element in arr[var2]) {
               if (element != -1) {
                  return false
               }
            }
         }

         return true
      }
   }
}
