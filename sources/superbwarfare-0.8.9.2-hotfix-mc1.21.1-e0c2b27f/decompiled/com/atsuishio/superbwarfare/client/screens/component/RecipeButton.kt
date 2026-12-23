package com.atsuishio.superbwarfare.client.screens.component

import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen
import com.atsuishio.superbwarfare.init.ModItems
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Button.OnPress
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData

public class RecipeButton(x: Int, y: Int, stack: ItemStack, onPress: OnPress) : Button(
      x, y, 80, 18, Component.empty() as Component, onPress, Button.DEFAULT_NARRATION
   ) {
   private final val stack: ItemStack
   private final var isSelected: Boolean

   init {
      this.stack = stack
   }

   protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      pGuiGraphics.pose().pushPose()
      RenderSystem.enableDepthTest()
      if (this.isSelected) {
         if (this.isHoveredOrFocused()) {
            pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 6.0F, 239.0F, this.width, this.height, 356, 356)
         } else {
            pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 6.0F, 220.0F, this.width, this.height, 356, 356)
         }
      } else if (this.isHoveredOrFocused()) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 6.0F, 201.0F, this.width, this.height, 356, 356)
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 6.0F, 182.0F, this.width, this.height, 356, 356)
      }

      pGuiGraphics.renderItem(this.stack, this.getX() + 2, this.getY() + 1)
      pGuiGraphics.renderItemDecorations(font, this.stack, this.getX() + 2, this.getY() + 1)
      val var9: Component
      if (this.stack.is(ModItems.CONTAINER.get() as Item)) {
         val data: CustomData = this.stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         val tag: CompoundTag = if (data != null) data.copyTag() else null
         if (tag != null && tag.contains("EntityType")) {
            val var10000: ContainerBlock.Companion = ContainerBlock.Companion
            val var10001: java.lang.String = tag.getString("EntityType")
            val key: java.lang.String = var10000.getEntityTranslationKey(var10001)
            var var10: java.lang.String = key
            if (key == null) {
               var10 = "des.superbwarfare.container.empty"
            }

            var9 = Component.translatable(var10) as Component
         } else {
            var9 = this.stack.getHoverName()
         }
      } else {
         var9 = this.stack.getHoverName()
      }

      Button.renderScrollingString(pGuiGraphics, mc.font, var9, this.getX() + 20, this.getY() + 4, this.getX() + 78, this.getY() + 13, 16777215)
      pGuiGraphics.pose().popPose()
   }

   public open fun onPress() {
      this.isSelected = true
      this.onPress.onPress(this)
   }

   public fun setSelected(selected: Boolean) {
      this.isSelected = selected
   }

   public fun renderTooltips(pGuiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      if (this.isHoveredOrFocused()
         && !this.stack.isEmpty()
         && mouseX > this.getX() + 1
         && mouseY > this.getY() + 1
         && mouseX < this.getX() + this.width - 1
         && mouseY < this.getY() + this.height - 1) {
         pGuiGraphics.renderTooltip(mc.font, this.stack, mouseX, mouseY)
      }
   }
}
