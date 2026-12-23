package com.atsuishio.superbwarfare.client.renderer.item

import com.atsuishio.superbwarfare.item.misc.SkinSprayItem
import com.atsuishio.superbwarfare.resource.model.ItemModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack

public class SkinSprayRenderer(dispatcher: BlockEntityRenderDispatcher, set: EntityModelSet) : BlockEntityWithoutLevelRenderer(dispatcher, set) {
   public open fun renderByItem(
      stack: ItemStack,
      displayContext: ItemDisplayContext,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int,
      packedOverlay: Int
   ) {
      if (stack.getItem() is SkinSprayItem) {
         if (modelInstance != null) {
            val instance: BakedModelInstance = modelInstance
            poseStack.pushPose()
            poseStack.translate(0.5F, 0.5F, 0.5F)
            instance.renderToBuffer(
               poseStack, buffer, RenderType.entityCutout(TEXTURE), BedrockModelRenderTypes.polyMeshCutout(TEXTURE), packedLight, OverlayTexture.NO_OVERLAY
            )
            poseStack.popPose()
         }
      }
   }

   @JvmStatic
   fun {
      val var10000: BakedBedrockModel = ItemModelReloadListener.INSTANCE.getModel(MODEL)
      modelInstance = if (var10000 != null) var10000.createInstance() else null
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val MODEL: ResourceLocation
      public final val modelInstance: BakedModelInstance?
   }
}
