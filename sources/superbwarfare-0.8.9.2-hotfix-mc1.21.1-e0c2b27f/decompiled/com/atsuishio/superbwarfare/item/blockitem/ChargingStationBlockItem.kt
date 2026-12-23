package com.atsuishio.superbwarfare.item.blockitem

import com.atsuishio.superbwarfare.client.tooltip.component.ChargingStationImageComponent
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModDataComponents
import java.util.Optional
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.math.MathKt
import net.minecraft.ChatFormatting
import net.minecraft.core.component.DataComponentType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.block.Block

public class ChargingStationBlockItem : BlockItem(ModBlocks.CHARGING_STATION.get() as Block, Properties().stacksTo(1)) {
   public open fun isBarVisible(stack: ItemStack): Boolean {
      val energy: Int = stack.getOrDefault(ModDataComponents.ENERGY.get() as DataComponentType, 0) as Int
      if (!(energy == MiscConfig.CHARGING_STATION_MAX_ENERGY.get())) {
         if (energy == null) {
            return true
         }

         if (energy != 0) {
            return true
         }
      }

      return false
   }

   public open fun getBarWidth(stack: ItemStack): Int {
      val var10000: Float = (stack.getOrDefault(ModDataComponents.ENERGY.get() as DataComponentType, 0) as Int).intValue() * 13.0F
      val var10001: Any = MiscConfig.CHARGING_STATION_MAX_ENERGY.get()
      return MathKt.roundToInt(var10000 / (float)Math.max(1, (var10001 as java.lang.Number).intValue()))
   }

   public open fun getBarColor(pStack: ItemStack): Int {
      return 16776960
   }

   public open fun getTooltipImage(pStack: ItemStack): Optional<TooltipComponent> {
      val var10000: Optional = Optional.of(ChargingStationImageComponent(pStack))
      return var10000
   }

   @ParametersAreNonnullByDefault
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.charging_station").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }
}
