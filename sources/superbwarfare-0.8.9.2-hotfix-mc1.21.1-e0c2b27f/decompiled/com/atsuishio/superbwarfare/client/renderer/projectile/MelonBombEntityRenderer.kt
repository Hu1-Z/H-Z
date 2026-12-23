package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.MelonBombEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.block.BlockRenderDispatcher
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.TntMinecartRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.Blocks

public class MelonBombEntityRenderer(context: Context) : EntityRenderer(context) {
   private final val blockRenderer: BlockRenderDispatcher

   init {
      val var10001: BlockRenderDispatcher = context.getBlockRenderDispatcher()
      this.blockRenderer = var10001
      this.shadowRadius = 0.2F
   }

   public open fun render(entity: MelonBombEntity, entityYaw: Float, partialTicks: Float, matrixStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      matrixStack.pushPose()
      matrixStack.translate(0.0, 0.5, 0.0)
      matrixStack.mulPose(Axis.YP.rotationDegrees(-90.0F))
      matrixStack.translate(-0.5, -0.5, 0.5)
      matrixStack.mulPose(Axis.YP.rotationDegrees(90.0F))
      TntMinecartRenderer.renderWhiteSolidBlock(this.blockRenderer, Blocks.MELON.defaultBlockState(), matrixStack, buffer, packedLight, false)
      matrixStack.popPose()
      super.render(entity as Entity, entityYaw, partialTicks, matrixStack, buffer, packedLight)
   }

   public open fun getTextureLocation(entity: MelonBombEntity): ResourceLocation {
      val var10000: ResourceLocation = TextureAtlas.LOCATION_BLOCKS
      return var10000
   }
}
