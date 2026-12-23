package com.atsuishio.superbwarfare.client.tooltip

import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.tools.FormatTool
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public class ClientSentinelImageTooltip(tooltip: GunImageComponent) : ClientGunImageTooltip(tooltip) {
   protected open val damageComponent: Component
      protected open get() {
         val cap: IEnergyStorage = this.getStack().getCapability(EnergyStorage.ITEM) as IEnergyStorage
         if (cap != null && cap.getEnergyStored() > 0) {
            val damage: Double = this.getData().get(GunProp.DAMAGE).doubleValue()
            val explosionDamage: Double = this.getData().get(GunProp.EXPLOSION_DAMAGE).doubleValue()
            var dmgStr: java.lang.String = FormatTool.format1D$default(damage, null, 2, null)
            if (this.getData().get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
               dmgStr = "$dmgStr * ${this.getData().get(GunProp.PROJECTILE_AMOUNT)}"
            }

            var component: MutableComponent = Component.translatable("des.superbwarfare.guns.damage")
               .withStyle(ChatFormatting.GRAY)
               .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
               .append(Component.literal(dmgStr).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD) as Component)
               if (explosionDamage > 0.0) {
               var expDmgStr: java.lang.String = FormatTool.format1D$default(explosionDamage, null, 2, null)
               if (this.getData().get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
                  expDmgStr = "$expDmgStr * ${this.getData().get(GunProp.PROJECTILE_AMOUNT)}"
               }

               component = component.append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
                  .append(Component.literal(" + $expDmgStr").withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD) as Component)
               }

            return component as Component
         } else {
            return this.damageComponent
         }
      }

}
