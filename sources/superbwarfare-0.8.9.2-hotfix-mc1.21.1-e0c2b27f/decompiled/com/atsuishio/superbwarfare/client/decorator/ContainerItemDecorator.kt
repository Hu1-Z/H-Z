package com.atsuishio.superbwarfare.client.decorator

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.mojang.blaze3d.vertex.PoseStack
import java.util.HashMap
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.Level
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.client.IItemDecorator

@OnlyIn(Dist.CLIENT)
public class ContainerItemDecorator : IItemDecorator {
   public open fun render(guiGraphics: GuiGraphics, font: Font, stack: ItemStack, xOffset: Int, yOffset: Int): Boolean {
      if (stack.getItem() !is ContainerBlockItem) {
         return false
      } else {
         val var10000: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         if (var10000 != null) {
            val var16: CompoundTag = var10000.copyTag()
            if (var16 != null) {
               if (!var16.contains("EntityType")) {
                  return false
               }

               val typeString: java.lang.String = var16.getString("EntityType")
               val customIcon: ResourceLocation = Companion.getCustomIcon(stack)
               if (customIcon != null) {
                  val icon: PoseStack = guiGraphics.pose()
                  icon.pushPose()
                  RenderHelper.preciseBlit(guiGraphics, customIcon, (float)xOffset, (float)yOffset, 200.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
                  icon.popPose()
               }

               val var14: ResourceLocation
               if (ICON_CACHE.containsKey(typeString)) {
                  var14 = ICON_CACHE.get(typeString)
               } else {
                  val var17: EntityType = EntityType.byString(typeString).orElse(null) as EntityType
                  if (var17 == null) {
                     return false
                  }

                  val var18: ClientLevel = clientLevel
                  if (var18 == null) {
                     return false
                  }

                  val entity: Entity = var17.create(var18 as Level)
                  if (entity !is VehicleEntity) {
                     return false
                  }

                  val var19: ResourceLocation = (entity as VehicleEntity).vehicleItemIcon
                  if (var19 == null) {
                     return false
                  }

                  var14 = var19
                  ICON_CACHE.put(typeString, var19)
               }

               if (var14 == null) {
                  return false
               }

               val var15: PoseStack = guiGraphics.pose()
               var15.pushPose()
               RenderHelper.preciseBlit(guiGraphics, var14, (float)xOffset, (float)yOffset, 200.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F)
               var15.popPose()
               return true
            }
         }

         return false
      }
   }

   public companion object {
      private final val ICON_CACHE: HashMap<String, ResourceLocation>
      private final val CUSTOM_ICON_CACHE: HashMap<String, ResourceLocation>

      public fun getCustomIcon(stack: ItemStack): ResourceLocation? {
         val var10000: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         if (var10000 != null) {
            val var10: CompoundTag = var10000.copyTag()
            if (var10 != null) {
               if (!var10.contains("EntityType")) {
                  return null
               }

               val var11: ResourceLocation = ResourceLocation.tryParse(var10.getString("EntityType"))
               if (var11 == null) {
                  return null
               }

               val vehicleId: java.lang.String = var11.getPath()
               val cached: ResourceLocation = ContainerItemDecorator.CUSTOM_ICON_CACHE.get(vehicleId)
               if (cached == null && !ContainerItemDecorator.CUSTOM_ICON_CACHE.containsKey(vehicleId)) {
                  val texturePath: ResourceLocation = Mod.Companion.loc("textures/vehicle_icon/container/$vehicleId.png")
                  if (Minecraft.getInstance().getResourceManager().getResource(texturePath).isPresent()) {
                     ContainerItemDecorator.CUSTOM_ICON_CACHE.put(vehicleId, texturePath)
                     return texturePath
                  }

                  return null
               }

               return cached
            }
         }

         return null
      }
   }
}
