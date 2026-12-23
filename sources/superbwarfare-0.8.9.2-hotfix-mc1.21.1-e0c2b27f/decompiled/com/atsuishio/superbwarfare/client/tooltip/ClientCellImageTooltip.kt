package com.atsuishio.superbwarfare.client.tooltip

import com.atsuishio.superbwarfare.client.tooltip.component.CellImageComponent
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public open class ClientCellImageTooltip(tooltip: CellImageComponent) : ClientTooltipComponent {
   protected final val tipWidth: Int
   protected final val tipHeight: Int
   protected final val stack: ItemStack

   init {
      this.tipWidth = tooltip.width
      this.tipHeight = tooltip.height
      this.stack = tooltip.stack
   }

   public open fun renderImage(font: Font, x: Int, y: Int, guiGraphics: GuiGraphics) {
      guiGraphics.pose().pushPose()
      if (this.shouldRenderEnergyTooltip()) {
         this.renderEnergyTooltip(font, guiGraphics, x, y)
      }

      guiGraphics.pose().popPose()
   }

   protected fun shouldRenderEnergyTooltip(): Boolean {
      return this.stack.getCapability(EnergyStorage.ITEM) != null
   }

   protected fun renderEnergyTooltip(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.drawString(font, this.energyComponent, x, y, 16777215)
   }

   protected final val energyComponent: Component
      protected final get() {
         val storage: IEnergyStorage = this.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         if (storage == null) {
            throw IllegalStateException("Required value was null.".toString())
         } else {
            val energy: Int = storage.getEnergyStored()
            val maxEnergy: Int = storage.getMaxEnergyStored()
            val percentage: Float = RangesKt.coerceIn((float)energy / (float)maxEnergy, 0.0F, 1.0F)
            val component: MutableComponent = Component.empty()
            val format: ChatFormatting = if (percentage <= 0.2F)
               ChatFormatting.RED
               else
               (if (percentage <= 0.6F) ChatFormatting.YELLOW else ChatFormatting.GREEN)
               val count: Int = (int)(percentage * 50)

            repeat(count) { var8 ->
               component.append(Component.literal("|").withStyle(format) as Component)
            }

            component.append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            val var13: Int = 50 - count

            repeat(var13) {
               component.append(Component.literal("|").withStyle(ChatFormatting.GRAY) as Component)
            }

            component.append(Component.literal(" $energy/$maxEnergy FE").withStyle(ChatFormatting.GRAY) as Component)
            return component as Component
         }
      }


   public open fun getHeight(): Int {
      var height: Int = 20
      if (this.shouldRenderEnergyTooltip()) {
         height -= 10
      }

      return height
   }

   public open fun getWidth(font: Font): Int {
      var width: Int = if (Screen.hasShiftDown()) Math.max(this.tipWidth, 20) else 20
      if (this.shouldRenderEnergyTooltip()) {
         width = Math.max(width, font.width(this.energyComponent.getVisualOrderText()) + 10)
      }

      return width
   }
}
