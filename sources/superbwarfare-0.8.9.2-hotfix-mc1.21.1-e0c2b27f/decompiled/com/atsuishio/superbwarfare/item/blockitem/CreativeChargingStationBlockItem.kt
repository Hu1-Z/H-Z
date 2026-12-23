package com.atsuishio.superbwarfare.item.blockitem

import com.atsuishio.superbwarfare.capability.energy.InfinityEnergyStorage
import com.atsuishio.superbwarfare.init.ModBlocks
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.energy.IEnergyStorage

public class CreativeChargingStationBlockItem : BlockItem(ModBlocks.CREATIVE_CHARGING_STATION.get() as Block, Properties().rarity(Rarity.EPIC).stacksTo(1)) {
   private final val energy: InfinityEnergyStorage = InfinityEnergyStorage()

   public final val energyStorage: IEnergyStorage
      public final get() {
         return this.energy
      }


   @ParametersAreNonnullByDefault
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.creative_charging_station").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }
}
