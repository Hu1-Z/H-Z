package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.tools.FormatTool
import java.util.ArrayList
import java.util.function.Supplier
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

public open class TranscriptItem : Item(Properties().stacksTo(1)) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.transcript").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
      this.addScoresText(stack, tooltipComponents)
   }

   public fun addScoresText(stack: ItemStack, tooltip: MutableList<Component>) {
      var scores: java.util.List = stack.get(ModDataComponents.TRANSCRIPT_SCORE as Supplier) as java.util.List
      if (scores == null) {
         scores = ArrayList()
      }

      var total: Int = 0

      for (info in scores) {
         val var10000: Any = info.getFirst()
         val score: Int = (var10000 as java.lang.Number).intValue()
         total += score
         var var10001: MutableComponent = Component.translatable("des.superbwarfare.transcript.score")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.literal("$score ").withStyle(if (score == 10) ChatFormatting.GOLD else ChatFormatting.WHITE) as Component)
            .append(Component.translatable("des.superbwarfare.transcript.distance").withStyle(ChatFormatting.GRAY) as Component)
            val var10002: Any = info.getSecond()
         var10001 = var10001.append(
            Component.literal(FormatTool.format1D((var10002 as java.lang.Number).doubleValue(), "m")).withStyle(ChatFormatting.WHITE) as Component
         )
         tooltip.add(var10001)
      }

      val var9: MutableComponent = Component.translatable("des.superbwarfare.transcript.total")
         .withStyle(ChatFormatting.YELLOW)
         .append(Component.literal("$total ").withStyle(if (total == 100) ChatFormatting.GOLD else ChatFormatting.WHITE) as Component)
         tooltip.add(var9)
   }

   public open fun use(pLevel: Level, pPlayer: Player, pUsedHand: InteractionHand): InteractionResultHolder<ItemStack> {
      if (pPlayer.isCrouching()) {
         val stack: ItemStack = pPlayer.getItemInHand(pUsedHand)
         stack.set(ModDataComponents.TRANSCRIPT_SCORE as Supplier, CollectionsKt.emptyList())
         val var5: InteractionResultHolder = InteractionResultHolder.success(stack)
         return var5
      } else {
         val var10000: InteractionResultHolder = super.use(pLevel, pPlayer, pUsedHand)
         return var10000
      }
   }
}
