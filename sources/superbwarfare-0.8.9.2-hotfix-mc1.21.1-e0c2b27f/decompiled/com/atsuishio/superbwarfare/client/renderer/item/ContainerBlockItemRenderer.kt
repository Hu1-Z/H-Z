package com.atsuishio.superbwarfare.client.renderer.item

import com.atsuishio.superbwarfare.client.decorator.ContainerItemDecorator
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack

public class ContainerBlockItemRenderer(dispatcher: BlockEntityRenderDispatcher, set: EntityModelSet) : BlockEntityWithoutLevelRenderer(dispatcher, set) {
   private final val modelInstance: BakedModelInstance? by LazyKt.lazy({ 
      val var10000: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      if (var10000 != null) var10000.createInstance() else null
   })
      private final get() {
         return this.modelInstance$delegate.getValue() as BakedModelInstance
      }


   public open fun renderByItem(
      stack: ItemStack,
      transformType: ItemDisplayContext,
      poseStack: PoseStack,
      bufferSource: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      if (stack.getItem() is ContainerBlockItem) {
         if (ContainerItemDecorator.Companion.getCustomIcon(stack) == null || transformType != ItemDisplayContext.GUI) {
            val var10000: BakedModelInstance = this.modelInstance
            if (var10000 != null) {
               poseStack.pushPose()
               poseStack.translate(0.5F, 0.5F, 0.5F)
               var10000.resetPose()
               var10000.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(TEXTURE)), packedLight, packedOverlay)
               poseStack.popPose()
            }
         }
      }
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val MODEL: ResourceLocation
   }
}
