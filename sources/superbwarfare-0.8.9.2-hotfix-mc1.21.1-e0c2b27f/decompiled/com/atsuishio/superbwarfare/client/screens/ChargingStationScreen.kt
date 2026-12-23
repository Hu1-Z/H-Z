package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.block.entity.ChargingStationBlockEntity
import com.atsuishio.superbwarfare.inventory.menu.ChargingStationMenu
import com.atsuishio.superbwarfare.network.message.send.ShowChargingRangeMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.ArrayList
import java.util.Optional
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class ChargingStationScreen(pMenu: ChargingStationMenu, pPlayerInventory: Inventory, pTitle: Component) : AbstractContainerScreen(
      pMenu, pPlayerInventory, pTitle
   ) {
   init {
      this.imageWidth = 176
      this.imageHeight = 166
   }

   protected open fun renderBg(pGuiGraphics: GuiGraphics, pPartialTick: Float, pMouseX: Int, pMouseY: Int) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      pGuiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0, 0, this.imageWidth, this.imageHeight)
      val fuelTick: Long = (this.menu as ChargingStationMenu).fuelTick
      var maxFuelTick: Long = (this.menu as ChargingStationMenu).maxFuelTick
      val energy: Long = (this.menu as ChargingStationMenu).energy
      if (maxFuelTick == 0L) {
         maxFuelTick = ChargingStationBlockEntity.DEFAULT_FUEL_TIME
      }

      pGuiGraphics.blit(
         TEXTURE,
         i + 45,
         j + 51 - (int)((float)13 * ((float)fuelTick / (float)maxFuelTick)),
         177,
         14 - (int)((float)13 * ((float)fuelTick / (float)maxFuelTick)),
         13,
         (int)((float)13 * ((float)fuelTick / (float)maxFuelTick))
      )
      pGuiGraphics.blit(
         TEXTURE,
         i + 80,
         j + 70 - (int)((float)54 * ((float)energy / (float)ChargingStationBlockEntity.MAX_ENERGY)),
         177,
         17,
         16,
         (int)((float)54 * ((float)energy / (float)ChargingStationBlockEntity.MAX_ENERGY))
      )
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.renderTooltip(pGuiGraphics, pMouseX, pMouseY)
   }

   protected open fun renderTooltip(pGuiGraphics: GuiGraphics, pX: Int, pY: Int) {
      super.renderTooltip(pGuiGraphics, pX, pY)
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      val tooltip: java.util.List = ArrayList()
      val var10001: MutableComponent = Component.translatable(
         "des.superbwarfare.charging_station.energy", arrayOf((this.menu as ChargingStationMenu).energy, ChargingStationBlockEntity.MAX_ENERGY)
      )
      tooltip.add(var10001)
      if (80 <= pX - i && pX - i < 97 && 16 <= pY - j && pY - j < 71) {
         pGuiGraphics.renderTooltip(this.font, tooltip, Optional.empty(), pX, pY)
      }
   }

   protected open fun init() {
      super.init()
      this.titleLabelX = 8
      this.titleLabelY = 5
      this.inventoryLabelX = 8
      this.inventoryLabelY = 74
      this.addRenderableWidget(
         ChargingStationScreen.ShowRangeButton((this.width - this.imageWidth) / 2, (this.height - this.imageHeight) / 2) as GuiEventListener
      )
   }

   public companion object {
      private final val TEXTURE: ResourceLocation
   }

   @OnlyIn(Dist.CLIENT)
   internal inner class ShowRangeButton(pX: Int, pY: Int) : AbstractButton(
         pX + 7, pY + 55, 33, 14, Component.translatable("container.superbwarfare.charging_station.show_range") as Component
      ) {
      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         this.setMessage(
            if ((ChargingStationScreen.this.menu as ChargingStationMenu).showRange())
               Component.translatable("container.superbwarfare.charging_station.hide_range") as Component
               else
               Component.translatable("container.superbwarfare.charging_station.show_range") as Component
         )
         super.renderWidget(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      }

      public open fun onPress() {
         MinecraftUtil.sendPacketToServer(ShowChargingRangeMessage(!(ChargingStationScreen.this.menu as ChargingStationMenu).showRange()))
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }
}
