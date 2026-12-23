package com.atsuishio.superbwarfare.client.renderer.curio

import com.atsuishio.superbwarfare.client.model.curio.ParachuteModel
import com.atsuishio.superbwarfare.item.curio.ParachuteItem
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.model.EntityModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderBuffers
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage
import net.neoforged.neoforge.client.event.RenderLivingEvent.Post
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.client.ICurioRenderer

public class ParachuteRenderer : ICurioRenderer {
   private final val model: ParachuteModel

   public open fun <T : LivingEntity, M : EntityModel<T>> render(
      stack: ItemStack,
      slotContext: SlotContext,
      matrixStack: PoseStack,
      renderLayerParent: RenderLayerParent<T, M>,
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
      matrixStack.scale(0.5F, 0.5F, 0.5F)
      matrixStack.translate(0.0, 1.25, 0.0)
      if (MinecraftUtil.getOrCreateTag(stack).getBoolean("Open")) {
         val entity: LivingEntity = slotContext.entity()
         this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks)
         var var10000: ParachuteModel = this.model
         var10000.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
         val vertexConsumer: VertexConsumer = ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(TEXTURE), stack.hasFoil())
         var10000 = this.model
         var10000.renderToBuffer(matrixStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, -1)
      }

      matrixStack.popPose()
   }

   @EventBusSubscriber([Dist.CLIENT])
   public companion object {
      private final var parachuteModel: ParachuteModel?
      private final val TEXTURE: ResourceLocation

      @SubscribeEvent
      public fun onRenderLevelStage(event: RenderLevelStageEvent) {
         val buffers: RenderBuffers = mc.renderBuffers()
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            if (ParachuteItem.Companion.isParachuteOpen(var10000 as LivingEntity)) {
               if (ParachuteItem.Companion.isParachuteVisible(var10000 as LivingEntity)) {
                  val stack: PoseStack = event.getPoseStack()
                  if (event.getStage() === Stage.AFTER_TRANSLUCENT_BLOCKS && mc.options.getCameraType() === CameraType.FIRST_PERSON) {
                     stack.pushPose()
                     if (ParachuteRenderer.parachuteModel == null) {
                        val var10002: ModelPart = mc.getEntityModels().bakeLayer(ParachuteModel.Companion.LAYER_LOCATION)
                        ParachuteRenderer.parachuteModel = ParachuteModel(var10002)
                     }

                     stack.mulPose(Axis.XP.rotationDegrees(180.0F))
                     stack.mulPose(Axis.YP.rotationDegrees(var10000.getViewYRot(1.0F)))
                     stack.translate(0.0, 1.5, 0.0)
                     val var5: ParachuteModel = ParachuteRenderer.parachuteModel
                     var5.prepareMobModel(var10000 as LivingEntity, 0.0F, 0.0F, event.getPartialTick().getGameTimeDeltaPartialTick(true))
                     val var6: ParachuteModel = ParachuteRenderer.parachuteModel
                     var6.setupAnim(var10000 as LivingEntity, 0.0F, 0.0F, (float)var10000.tickCount, 0.0F, 0.0F)
                     val var7: ParachuteModel = ParachuteRenderer.parachuteModel
                     val var8: VertexConsumer = buffers.bufferSource().getBuffer(RenderType.armorCutoutNoCull(ParachuteRenderer.TEXTURE))
                     var7.renderToBuffer(stack, var8, 16777215, OverlayTexture.NO_OVERLAY, -1)
                     stack.popPose()
                  }
               }
            }
         }
      }

      @SubscribeEvent
      public fun onRenderLiving(event: Post<LivingEntity, EntityModel<LivingEntity>>) {
         val var10000: LivingEntity = event.getEntity()
         if (var10000 != null) {
            if (var10000 !is Player) {
               if (ParachuteItem.Companion.isParachuteOpen(var10000)) {
                  if (ParachuteItem.Companion.isParachuteVisible(var10000)) {
                     val stack: PoseStack = event.getPoseStack()
                     stack.pushPose()
                     if (ParachuteRenderer.parachuteModel == null) {
                        val var10002: ModelPart = mc.getEntityModels().bakeLayer(ParachuteModel.Companion.LAYER_LOCATION)
                        ParachuteRenderer.parachuteModel = ParachuteModel(var10002)
                     }

                     val buffers: RenderBuffers = mc.renderBuffers()
                     stack.scale(0.5F, 0.5F, 0.5F)
                     stack.mulPose(Axis.XP.rotationDegrees(180.0F))
                     stack.mulPose(Axis.YP.rotationDegrees(var10000.getViewYRot(1.0F)))
                     stack.translate(0.0, -1.5, 0.0)
                     val var5: ParachuteModel = ParachuteRenderer.parachuteModel
                     var5.prepareMobModel(var10000, 0.0F, 0.0F, event.getPartialTick())
                     val var6: ParachuteModel = ParachuteRenderer.parachuteModel
                     var6.setupAnim(var10000, 0.0F, 0.0F, (float)var10000.tickCount, 0.0F, 0.0F)
                     val var7: ParachuteModel = ParachuteRenderer.parachuteModel
                     val var8: VertexConsumer = buffers.bufferSource().getBuffer(RenderType.armorCutoutNoCull(ParachuteRenderer.TEXTURE))
                     var7.renderToBuffer(stack, var8, 16777215, OverlayTexture.NO_OVERLAY, -1)
                     stack.popPose()
                  }
               }
            }
         }
      }
   }
}
