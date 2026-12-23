package com.atsuishio.superbwarfare.client.decorator

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.item.container.LuckyContainerBlockItem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.client.IItemDecorator

@OnlyIn(Dist.CLIENT)
public class LuckyContainerItemDecorator : IItemDecorator {
   public open fun render(guiGraphics: GuiGraphics, font: Font, stack: ItemStack, xOffset: Int, yOffset: Int): Boolean {
      if (stack.getItem() !is LuckyContainerBlockItem) {
         return false
      } else {
         val var10000: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         if (var10000 != null) {
            val var10: CompoundTag = var10000.copyTag()
            if (var10 != null) {
               if (!var10.contains("Icon")) {
                  return false
               }

               val var11: ResourceLocation = ResourceLocation.tryParse(var10.getString("Icon"))
               if (var11 == null) {
                  return false
               }

               val pose: PoseStack = guiGraphics.pose()
               pose.pushPose()
               RenderHelper.preciseBlit(guiGraphics, var11, (float)xOffset, (float)yOffset, 200.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F)
               pose.popPose()
               return true
            }
         }

         return false
      }
   }
}
