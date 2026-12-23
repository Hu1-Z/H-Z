package com.atsuishio.superbwarfare.compat.jade.providers

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.block.CatapultControllerBlock
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.state.properties.Property
import snownee.jade.api.BlockAccessor
import snownee.jade.api.IBlockComponentProvider
import snownee.jade.api.ITooltip
import snownee.jade.api.config.IPluginConfig

public object CatapultControllerProvider : IBlockComponentProvider {
   private final val ID: ResourceLocation = Mod.Companion.loc("catapult_controller")

   public open fun appendTooltip(iTooltip: ITooltip, blockAccessor: BlockAccessor, iPluginConfig: IPluginConfig?) {
      iTooltip.add(
         Component.translatable(
            "message.superbwarfare.catapult_power", arrayOf(blockAccessor.getBlockState().getValue(CatapultControllerBlock.LAUNCH_POWER as Property))
         ) as Component
      )
   }

   public open fun getUid(): ResourceLocation {
      return ID
   }
}
