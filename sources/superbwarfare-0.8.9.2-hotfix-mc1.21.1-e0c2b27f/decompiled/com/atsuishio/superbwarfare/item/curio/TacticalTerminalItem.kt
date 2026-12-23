package com.atsuishio.superbwarfare.item.curio

import com.atsuishio.superbwarfare.client.TooltipTool
import com.atsuishio.superbwarfare.config.server.MapConfig
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.network.message.receive.OpenTacticalMapScreenMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

public open class TacticalTerminalItem : Item(Properties().stacksTo(1).rarity(Rarity.UNCOMMON)), ICurioItem {
   public open fun canEquip(slotContext: SlotContext, stack: ItemStack?): Boolean {
      val var3: Any = CuriosApi.getCuriosInventory(slotContext.entity()).map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })
      return var3 as java.lang.Boolean
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, tooltipFlag: TooltipFlag) {
      TooltipTool.addDevelopingText(tooltip)
      if (!MapConfig.ENABLE_TACTICAL_MAP.get() as java.lang.Boolean) {
         val var10001: MutableComponent = Component.translatable("des.superbwarfare.tactical_terminal.disabled").withStyle(ChatFormatting.RED)
         tooltip.add(var10001)
      }

      val var6: MutableComponent = Component.translatable(
            "des.superbwarfare.tactical_terminal",
            arrayOf(Component.literal("[${ModKeyMappings.TOGGLE_TACTICAL_MAP.getKey().getDisplayName().getString()}]").withStyle(ChatFormatting.AQUA))
         )
         .withStyle(ChatFormatting.GRAY)
         tooltip.add(var6)
   }

   public open fun use(pLevel: Level, pPlayer: Player, pUsedHand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = pPlayer.getItemInHand(pUsedHand)
      if (!MapConfig.ENABLE_TACTICAL_MAP.get() as java.lang.Boolean) {
         val var6: InteractionResultHolder = InteractionResultHolder.fail(stack)
         return var6
      } else {
         if (!pPlayer.level().isClientSide) {
            MinecraftUtil.sendPacket(pPlayer, OpenTacticalMapScreenMessage.INSTANCE)
         }

         val var10000: InteractionResultHolder = InteractionResultHolder.consume(stack)
         return var10000
      }
   }

   public companion object {
      public fun isTerminalEquipped(entity: LivingEntity?): Boolean {
         val var2: Any = CuriosApi.getCuriosInventory(entity).map({ p0: Any ->
            `$tmp0`(p0) as java.lang.Boolean
         }).orElseGet({ 
            false
         })
         return var2 as java.lang.Boolean
      }
   }
}
