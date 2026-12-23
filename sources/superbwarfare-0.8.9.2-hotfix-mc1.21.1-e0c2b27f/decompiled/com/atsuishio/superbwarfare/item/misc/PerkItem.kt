package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.IAmmoStat
import com.atsuishio.superbwarfare.perk.Perk
import java.util.function.Supplier
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext

public open class PerkItem(perkSupplier: Supplier<Perk>) : Item(Properties()) {
   private final val perkSupplier: Supplier<Perk>

   init {
      this.perkSupplier = perkSupplier
   }

   public final val perk: Perk
      public final get() {
         val var10000: Any = this.perkSupplier.get()
         return var10000 as Perk
      }


   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val perk: Perk = this.perk
var var10000: ChatFormatting
      when (PerkItem.WhenMappings.$EnumSwitchMapping$0[perk.type.ordinal()]) {
         1 -> var10000 = ChatFormatting.YELLOW
         2 -> var10000 = ChatFormatting.GREEN
         3 -> var10000 = ChatFormatting.RED
         else -> throw NoWhenBranchMatchedException()
      }

      var var10001: MutableComponent = Component.translatable("des.superbwarfare.${perk.descriptionId}").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
      var10001 = Component.empty()
      tooltipComponents.add(var10001)
      var10001 = Component.translatable("perk.superbwarfare.slot")
         .withStyle(ChatFormatting.GOLD)
         .append(Component.translatable("perk.superbwarfare.slot_${perk.type.typeName}").withStyle(var10000) as Component)
         tooltipComponents.add(var10001)
      if (perk is AmmoPerk) {
         this.appendAmmoTooltips((perk as AmmoPerk).damageRate, (perk as AmmoPerk).speedRate, (perk as AmmoPerk).slug, tooltipComponents)
      } else if (perk is IAmmoStat) {
         this.appendAmmoTooltips((perk as IAmmoStat).damageRate, (perk as IAmmoStat).speedRate, (perk as IAmmoStat).slug, tooltipComponents)
      }
   }

   private fun appendAmmoTooltips(damageRate: Double, speedRate: Double, slug: Boolean, tooltips: MutableList<Component>) {
      if (damageRate < 1.0) {
         val var10001: MutableComponent = Component.translatable("des.superbwarfare.perk_damage_reduce").withStyle(ChatFormatting.RED)
         tooltips.add(var10001)
      } else if (damageRate > 1.0) {
         val var7: MutableComponent = Component.translatable("des.superbwarfare.perk_damage_plus").withStyle(ChatFormatting.GREEN)
         tooltips.add(var7)
      }

      if (speedRate < 1.0) {
         val var8: MutableComponent = Component.translatable("des.superbwarfare.perk_speed_reduce").withStyle(ChatFormatting.RED)
         tooltips.add(var8)
      } else if (speedRate > 1.0) {
         val var9: MutableComponent = Component.translatable("des.superbwarfare.perk_speed_plus").withStyle(ChatFormatting.GREEN)
         tooltips.add(var9)
      }

      if (slug) {
         val var10: MutableComponent = Component.translatable("des.superbwarfare.perk_slug").withStyle(ChatFormatting.YELLOW)
         tooltips.add(var10)
      }
   }
}
