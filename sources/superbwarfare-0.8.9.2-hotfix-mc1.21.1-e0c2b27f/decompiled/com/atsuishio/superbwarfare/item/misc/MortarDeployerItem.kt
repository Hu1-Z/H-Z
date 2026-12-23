package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

public class MortarDeployerItem : AbstractDeployerItem {
   public override fun spawnDeployedEntity(level: Level, player: Player): Entity {
      return MortarEntity(level, player.getYRot())
   }

   @ParametersAreNonnullByDefault
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.mortar_deployer").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }
}
