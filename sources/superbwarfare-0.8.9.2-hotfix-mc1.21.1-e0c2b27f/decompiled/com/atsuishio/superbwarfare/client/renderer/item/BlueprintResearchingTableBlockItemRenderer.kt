package com.atsuishio.superbwarfare.client.renderer.item

import com.atsuishio.superbwarfare.item.blockitem.BlueprintResearchTableBlockItem
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack

public class BlueprintResearchingTableBlockItemRenderer(dispatcher: BlockEntityRenderDispatcher, set: EntityModelSet) : BlockEntityWithoutLevelRenderer(
      dispatcher, set
   ) {
   private final val modelInstance: BakedModelInstance? by LazyKt.lazy({ 
      val var10000: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      if (var10000 != null) var10000.createInstance() else null
   })
      private final get() {
         return this.modelInstance$delegate.getValue() as BakedModelInstance
      }


   public open fun renderByItem(
      stack: ItemStack,
      displayContext: ItemDisplayContext,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      if (stack.getItem() is BlueprintResearchTableBlockItem) {
         val var10000: BakedModelInstance = this.modelInstance
         if (var10000 != null) {
            poseStack.pushPose()
            poseStack.translate(0.5F, 0.15F, 0.5F)
            if (displayContext === ItemDisplayContext.GUI) {
               poseStack.scale(0.365F, 0.365F, 0.365F)
               poseStack.translate(-0.3F, 0.0F, 0.5F)
               poseStack.mulPose(Axis.XP.rotationDegrees(30.0F))
               poseStack.mulPose(Axis.YN.rotationDegrees(45.0F))
            } else {
               poseStack.scale(0.35F, 0.35F, 0.35F)
               poseStack.mulPose(Axis.YN.rotationDegrees(180.0F))
               if (displayContext === ItemDisplayContext.THIRD_PERSON_LEFT_HAND || displayContext === ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
                  poseStack.translate(0.0F, 0.0F, 1.0F)
               }
            }

            var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutout(TEXTURE)), packedLight, packedOverlay)
            poseStack.popPose()
         }
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val MODEL: ResourceLocation
   }
}
