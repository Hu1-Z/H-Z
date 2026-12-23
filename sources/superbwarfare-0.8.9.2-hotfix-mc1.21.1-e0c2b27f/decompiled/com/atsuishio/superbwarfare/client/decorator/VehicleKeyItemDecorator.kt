package com.atsuishio.superbwarfare.client.decorator

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.item.misc.VehicleKeyItem
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.scores.PlayerTeam
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.client.IItemDecorator

@OnlyIn(Dist.CLIENT)
public class VehicleKeyItemDecorator : IItemDecorator {
   public open fun render(guiGraphics: GuiGraphics, font: Font, stack: ItemStack, xOffset: Int, yOffset: Int): Boolean {
      if (stack.getItem() !is VehicleKeyItem) {
         return false
      } else {
         val tag: CompoundTag = NBTTool.getTag(stack)
         if (!tag.contains("DriverUUID")) {
            return false
         } else {
            val uuid: java.lang.String = tag.getString("DriverUUID")
            val var10000: ClientLevel = clientLevel
            if (var10000 == null) {
               return false
            } else {
               val color: Entity = EntityFindUtil.findEntity(var10000 as Level, uuid)
               val var15: Player = color as? Player
               if ((color as? Player) == null) {
                  return false
               } else {
                  val var16: PlayerTeam = var15.getTeam()
                  if (var16 == null) {
                     return false
                  } else {
                     val var17: Int = var16.getColor().getColor()
                     if (var17 != null) {
                        val var14: Int = var17
                        val pose: PoseStack = guiGraphics.pose()
                        pose.pushPose()
                        RenderHelper.preciseBlitWithColor(
                           guiGraphics, TEXTURE, (float)xOffset, (float)yOffset, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, -16777216 or var14 and 16777215
                        )
                        pose.popPose()
                        return true
                     } else {
                        return false
                     }
                  }
               }
            }
         }
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}
