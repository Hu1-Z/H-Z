package com.atsuishio.superbwarfare.client.renderer.curio

import com.atsuishio.superbwarfare.client.model.curio.ThermalImagingGogglesModel
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.EntityModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.client.ICurioRenderer

public class ThermalImagingGogglesRenderer : ICurioRenderer {
   private final val model: ThermalImagingGogglesModel

   public open fun <T : LivingEntity?, M : EntityModel<T?>?> render(
      stack: ItemStack,
      slotContext: SlotContext,
      matrixStack: PoseStack,
      renderLayerParent: RenderLayerParent<T?, M?>?,
      renderTypeBuffer: MultiBufferSource,
      light: Int,
      limbSwing: Float,
      limbSwingAmount: Float,
      partialTicks: Float,
      ageInTicks: Float,
      netHeadYaw: Float,
      headPitch: Float
   ) {
      matrixStack.pushPose()
      val entity: LivingEntity = slotContext.entity()
      this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks)
      this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
      ICurioRenderer.followHeadRotations(entity, arrayOf(this.model.bone))
      val var15: VertexConsumer = ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(TEXTURE), false)
      val var10000: ThermalImagingGogglesModel = this.model
      var10000.renderToBuffer(matrixStack, var15, light, OverlayTexture.NO_OVERLAY, -1)
      matrixStack.popPose()
   }

   public companion object {
      private final val TEXTURE: ResourceLocation
   }
}
