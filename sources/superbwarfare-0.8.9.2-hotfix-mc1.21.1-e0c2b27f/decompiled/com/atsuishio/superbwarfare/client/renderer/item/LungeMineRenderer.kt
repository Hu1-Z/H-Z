package com.atsuishio.superbwarfare.client.renderer.item

import com.atsuishio.superbwarfare.client.animation.AnimationHelper
import com.atsuishio.superbwarfare.client.model.item.LungeMineModel
import com.atsuishio.superbwarfare.item.LungeMine
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import software.bernie.geckolib.cache.object.BakedGeoModel
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.renderer.GeoItemRenderer

public open class LungeMineRenderer : GeoItemRenderer(LungeMineModel()) {
   protected final var renderArms: Boolean
      internal set

   protected final var currentBuffer: MultiBufferSource?
      internal set

   protected final var renderType: RenderType?
      internal set

   public final var transformType: ItemDisplayContext?
      internal set

   protected final var animatable: LungeMine?
      internal set

   public open fun getRenderType(animatable: LungeMine?, texture: ResourceLocation?, bufferSource: MultiBufferSource?, partialTick: Float): RenderType {
      val var10000: RenderType = RenderType.entityTranslucent(this.getTextureLocation(animatable))
      return var10000
   }

   public open fun renderByItem(
      stack: ItemStack,
      transformType: ItemDisplayContext,
      matrixStack: PoseStack,
      bufferIn: MultiBufferSource,
      combinedLightIn: Int,
      packedOverlay: Int
   ) {
      this.transformType = transformType
      if (this.animatable != null) {
         val var10000: LungeMine = this.animatable
         var10000.getTransformType(transformType)
      }

      super.renderByItem(stack, transformType, matrixStack, bufferIn, combinedLightIn, packedOverlay)
   }

   public open fun actuallyRender(
      matrixStackIn: PoseStack?,
      animatable: LungeMine?,
      model: BakedGeoModel?,
      type: RenderType?,
      renderTypeBuffer: MultiBufferSource?,
      vertexBuilder: VertexConsumer?,
      isRenderer: Boolean,
      partialTicks: Float,
      packedLightIn: Int,
      packedOverlayIn: Int,
      color: Int
   ) {
      this.currentBuffer = renderTypeBuffer
      this.renderType = type
      this.animatable = animatable
      super.actuallyRender(
         matrixStackIn, animatable, model, type, renderTypeBuffer, vertexBuilder, isRenderer, partialTicks, packedLightIn, packedOverlayIn, color
      )
      if (this.renderArms) {
         this.renderArms = false
      }
   }

   public open fun renderRecursively(
      stack: PoseStack,
      animatable: LungeMine?,
      bone: GeoBone,
      type: RenderType,
      buffer: MultiBufferSource,
      bufferIn: VertexConsumer,
      isReRender: Boolean,
      partialTick: Float,
      packedLightIn: Int,
      packedOverlayIn: Int,
      color: Int
   ) {
      val mc: Minecraft = Minecraft.getInstance()
      val name: java.lang.String = bone.getName()
      var renderingArms: Boolean = false
      if (!(name == "Lefthand") && !(name == "Righthand")) {
         bone.setHidden(false)
      } else {
         bone.setHidden(true)
         renderingArms = true
      }

      val player: LocalPlayer = mc.player
      if (mc.player != null) {
         val var10000: ItemDisplayContext = this.transformType
         if (var10000.firstPerson() && renderingArms) {
            AnimationHelper.renderArms(player, this.renderPerspective, stack, name, bone, buffer, type, packedLightIn, false)
         }

         super.renderRecursively(stack, animatable, bone, type, buffer, bufferIn, isReRender, partialTick, packedLightIn, packedOverlayIn, color)
      }
   }
}
