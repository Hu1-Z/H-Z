package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object DecoyOverlayHelper {
   @JvmStatic
   public fun renderThirdPersonDecoyInfo(entity: VehicleEntity, guiGraphics: GuiGraphics, x: Int, y: Int, color: Int) {
      val font: Font = mc.font
      if (entity.hasDecoy()) {
         val key: java.lang.String = if (entity.hasSmokeDecoy()) "smoke" else "flare"
         if (entity.decoyCount > 0) {
            guiGraphics.drawString(
               font,
               Component.translatable("tips.superbwarfare.$key.ready")
                  .append(Component.literal(" ${entity.decoyCount} [${ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString()}]") as Component) as Component,
               x,
               y,
               color,
               false
            )
         } else if (entity.decoyItemCount <= 0 && !entity.hasCreativeAmmoBoxCached()) {
            guiGraphics.drawString(font, Component.translatable("tips.superbwarfare.$key.none") as Component, x, y, 16711680, false)
         } else {
            guiGraphics.drawString(font, Component.translatable("tips.superbwarfare.$key.reloading") as Component, x, y, 16711680, false)
         }
      }
   }

   @JvmStatic
   public fun renderFirstPersonDecoyInfo(entity: VehicleEntity, guiGraphics: GuiGraphics, y: Int, color: Int) {
      val font: Font = mc.font
      if (entity.hasDecoy()) {
         val key: java.lang.String = if (entity.hasSmokeDecoy()) "smoke" else "flare"
         if (entity.decoyCount > 0) {
            val var8: MutableComponent = Component.translatable("tips.superbwarfare.$key.ready")
               .append(Component.literal(" ${entity.decoyCount} [${ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString()}]") as Component)
               guiGraphics.drawString(font, var8 as Component, -font.width(var8 as FormattedText) / 2, y, color, false)
         } else {
            val componentReloading: MutableComponent = if (entity.decoyItemCount < 1 && !entity.hasCreativeAmmoBoxCached())
               Component.translatable("tips.superbwarfare.$key.none")
               else
               Component.translatable("tips.superbwarfare.$key.reloading")
               guiGraphics.drawString(font, componentReloading as Component, -font.width(componentReloading as FormattedText) / 2, y, 16711680, false)
         }
      }
   }
}
