package com.atsuishio.superbwarfare.client.tooltip

import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.init.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.core.component.DataComponentType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemStack

public open class ClientChargingStationImageTooltip(tooltip: GunImageComponent) : ClientTooltipComponent {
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
      this.renderEnergyTooltip(font, guiGraphics, x, y)
      guiGraphics.pose().popPose()
   }

   protected fun renderEnergyTooltip(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.drawString(font, this.energyComponent, x, y, 16777215)
   }

   protected final val energyComponent: Component
      protected final get() {
         val energy: Int = this.stack.getOrDefault(ModDataComponents.ENERGY.get() as DataComponentType, 0) as Int
         val var10000: Any = MiscConfig.CHARGING_STATION_MAX_ENERGY.get()
         val maxEnergy: Int = Math.max(1, (var10000 as java.lang.Number).intValue())
         val var11: Float = Mth.clamp((float)energy.intValue() / (float)maxEnergy, 0.0F, 1.0F)
         val var12: MutableComponent = Component.empty()
         val format: ChatFormatting = if (var11 <= 0.2F) ChatFormatting.RED else (if (var11 <= 0.6F) ChatFormatting.YELLOW else ChatFormatting.GREEN)
         val count: Int = (int)(var11 * 50)

         repeat(count) { var7 ->
            var12.append(Component.literal("|").withStyle(format) as Component)
         }

         var12.append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
         val var13: Int = 50 - count

         repeat(var13) {
            var12.append(Component.literal("|").withStyle(ChatFormatting.GRAY) as Component)
         }

         var12.append(Component.literal(" $energy/$maxEnergy FE").withStyle(ChatFormatting.GRAY) as Component)
         return var12 as Component
      }


   public open fun getHeight(): Int {
      return Math.max(20, this.tipHeight) - 10
   }

   public open fun getWidth(font: Font): Int {
      return if (Screen.hasShiftDown()) Math.max(this.tipWidth, 20) else 20
   }
}
