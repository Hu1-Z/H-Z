package com.atsuishio.superbwarfare.client.tooltip

import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.IAmmoStat
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.tools.FormatTool
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

public class ClientBocekImageTooltip(tooltip: GunImageComponent) : ClientGunImageTooltip(tooltip) {
   protected open val damageComponent: Component
      protected open get() {
         val data: GunData = GunData.Companion.from$default(GunData.Companion, this.getStack(), null, 2, null)
         val perk: Perk = data.perk.get(Perk.Type.AMMO)
         val var10: Boolean = if (perk is AmmoPerk) (perk as AmmoPerk).slug else perk is IAmmoStat && (perk as IAmmoStat).slug
         val var11: Double = data.get(GunProp.DAMAGE).doubleValue()
         if (var10) {
            return this.damageComponent
         } else {
            val shotDamage: Double = var11 * 0.1
            val explosionDamage: Double = data.get(GunProp.EXPLOSION_DAMAGE).doubleValue() * 0.1
            val var10000: MutableComponent = Component.translatable("des.superbwarfare.guns.damage")
               .withStyle(ChatFormatting.GRAY)
               .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
               .append(
                  Component.literal(
                        if (explosionDamage > 0.0)
                           "( ${FormatTool.format1D$default(shotDamage, null, 2, null)} + ${FormatTool.format1D$default(explosionDamage, null, 2, null)}) * 10"
                           else
                           FormatTool.format1D(shotDamage, " * 10")
                     )
                     .withStyle(ChatFormatting.GREEN) as Component
               )
               .append(Component.literal(" / ").withStyle(ChatFormatting.RESET) as Component)
               .append(Component.literal(FormatTool.format1D$default(var11, null, 2, null)).withStyle(ChatFormatting.GREEN) as Component)
               return var10000 as Component
         }
      }

}
