package com.atsuishio.superbwarfare.client.animation

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.event.RenderPlayerArmEvent
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes
import com.atsuishio.superbwarfare.client.renderer.SmartTextureBrightener
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource
import com.atsuishio.superbwarfare.resource.gun.GunResource
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import net.minecraft.client.Minecraft
import net.minecraft.client.model.PlayerModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.player.PlayerModelPart
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f
import software.bernie.geckolib.animation.AnimationProcessor
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.util.RenderUtil

public object AnimationHelper {
   public final var lerpTimer: Float
      internal set

   public fun renderPartOverBone(model: ModelPart, bone: GeoBone, stack: PoseStack, buffer: VertexConsumer, packedLightIn: Int, packedOverlayIn: Int) {
      this.setupModelFromBone(model, bone)
      model.render(stack, buffer, packedLightIn, packedOverlayIn)
   }

   public fun setupModelFromBone(model: ModelPart, bone: GeoBone) {
      model.setPos(bone.getPivotX(), bone.getPivotY(), bone.getPivotZ())
      model.xRot = 0.0F
      model.yRot = 0.0F
      model.zRot = 0.0F
   }

   public fun renderPartOverBoneR(model: ModelPart, bone: GeoBone, stack: PoseStack, buffer: VertexConsumer, packedLightIn: Int, packedOverlayIn: Int) {
      this.renderPartOverBone(model, bone, stack, buffer, packedLightIn, packedOverlayIn)
   }

   public fun renderPartOverBone2(model: ModelPart, bone: GeoBone, stack: PoseStack, buffer: VertexConsumer, packedLightIn: Int, packedOverlayIn: Int) {
      this.setupModelFromBone2(model, bone)
      model.render(stack, buffer, packedLightIn, packedOverlayIn)
   }

   public fun setupModelFromBone2(model: ModelPart, bone: GeoBone) {
      model.setPos(bone.getPivotX(), bone.getPivotY() + (float)7, bone.getPivotZ())
      model.xRot = 0.0F
      model.yRot = (float) Math.PI
      model.zRot = (float) Math.PI
   }

   public fun renderPartOverBone2R(model: ModelPart, bone: GeoBone, stack: PoseStack, buffer: VertexConsumer, packedLightIn: Int, packedOverlayIn: Int) {
      this.setupModelFromBone2R(model, bone)
      model.render(stack, buffer, packedLightIn, packedOverlayIn)
   }

   public fun setupModelFromBone2R(model: ModelPart, bone: GeoBone) {
      model.setPos(bone.getPivotX(), bone.getPivotY() + (float)7, bone.getPivotZ())
      model.xRot = (float) Math.PI
      model.yRot = (float) Math.PI
      model.zRot = 0.0F
   }

   @JvmStatic
   public fun handleShellsAnimation(animationProcessor: AnimationProcessor<*>, x: Float, y: Float) {
      ClientEventHandler.handleShells(
         x,
         y,
         animationProcessor.getBone("shell1"),
         animationProcessor.getBone("shell2"),
         animationProcessor.getBone("shell3"),
         animationProcessor.getBone("shell4"),
         animationProcessor.getBone("shell5")
      )
   }

   @JvmStatic
   public fun handleReloadShakeAnimation(stack: ItemStack, main: GeoBone, camera: GeoBone, roll: Float, pitch: Float) {
      if (GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.time() > 0) {
         main.setRotX(roll * main.getRotX())
         main.setRotY(roll * main.getRotY())
         main.setRotZ(roll * main.getRotZ())
         main.setPosX(pitch * main.getPosX())
         main.setPosY(pitch * main.getPosY())
         main.setPosZ(pitch * main.getPosZ())
         camera.setRotX(roll * camera.getRotX())
         camera.setRotY(roll * camera.getRotY())
         camera.setRotZ(roll * camera.getRotZ())
      }
   }

   @JvmStatic
   public fun handleShootFlare(name: String, stack: PoseStack, itemStack: ItemStack, bone: GeoBone, buffer: MultiBufferSource, packedLightIn: Int) {
      if (itemStack.getItem() is GunItem) {
         val gunResource: DefaultGunResource = GunResource.from(itemStack).compute()
         if (gunResource.flarePosition != null) {
            handleShootFlare(
               name,
               stack,
               itemStack,
               bone,
               buffer,
               packedLightIn,
               gunResource.flarePosition.x,
               gunResource.flarePosition.y,
               gunResource.flarePosition.z,
               (double)gunResource.flareSize
            )
         }
      }
   }

   @JvmStatic
   public fun handleShootFlare(
      name: String,
      stack: PoseStack,
      itemStack: ItemStack,
      bone: GeoBone,
      buffer: MultiBufferSource,
      packedLightIn: Int,
      x: Double,
      y: Double,
      z: Double,
      size: Double
   ) {
      val data: GunData = GunData.Companion.from$default(GunData.Companion, itemStack, null, 2, null)
      if (name == "flare" && ClientEventHandler.fireRotTimer > 0.0 && ClientEventHandler.fireRotTimer < 0.3 && data.attachment.get(AttachmentType.BARREL) != 2) {
         bone.setScaleX((float)(size + 0.8 * size * (Math.random() - 0.5)))
         bone.setScaleY((float)(size + 0.8 * size * (Math.random() - 0.5)))
         bone.setRotZ((float)(0.5 * (Math.random() - 0.5)))
         var height: Float = 0.0F
         if ((data.attachment.get(AttachmentType.SCOPE) == 2 || data.attachment.get(AttachmentType.SCOPE) == 3) && ClientEventHandler.zoom) {
            height = -0.07F
         }

         stack.pushPose()
         stack.translate(x, y + 0.02 + (double)height, -z)
         RenderUtil.translateMatrixToBone(stack, bone)
         RenderUtil.translateToPivotPoint(stack, bone)
         RenderUtil.rotateMatrixAroundBone(stack, bone)
         RenderUtil.scaleMatrixForBone(stack, bone)
         RenderUtil.translateAwayFromPivotPoint(stack, bone)
         val pose: Pose = stack.last()
         val vertexConsumer: VertexConsumer = buffer.getBuffer(ModRenderTypes.MUZZLE_FLASH_TYPE.apply(Mod.Companion.loc("textures/particle/flare.png")))
         val var10000: AnimationHelper = INSTANCE
         var10000.vertex(vertexConsumer, pose, packedLightIn, 0.0F, 0.0F, 0, 1)
         INSTANCE.vertex(vertexConsumer, pose, packedLightIn, 1.0F, 0.0F, 1, 1)
         INSTANCE.vertex(vertexConsumer, pose, packedLightIn, 1.0F, 1.0F, 1, 0)
         INSTANCE.vertex(vertexConsumer, pose, packedLightIn, 0.0F, 1.0F, 0, 0)
         stack.popPose()
         lerpTimer = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), lerpTimer, (float)ClientEventHandler.fireRotTimer * 0.667F)
      }
   }

   @JvmStatic
   public fun handleShootSmoke(stack: PoseStack, bone: GeoBone, buffer: MultiBufferSource, packedLightIn: Int, x: Double, y: Double, z: Double, height: Double) {
      stack.pushPose()
      stack.translate(x, y + height - 0.03, -z)
      RenderUtil.translateMatrixToBone(stack, bone)
      RenderUtil.translateToPivotPoint(stack, bone)
      RenderUtil.rotateMatrixAroundBone(stack, bone)
      RenderUtil.scaleMatrixForBone(stack, bone)
      RenderUtil.translateAwayFromPivotPoint(stack, bone)
      stack.scale(3.0F + lerpTimer * 20.0F, 3.0F + lerpTimer * 20.0F, 1.0F)
      val consumer: VertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(Mod.Companion.loc("textures/particle/shoot_smoke.png")))
      val pose: Pose = stack.last()
      val var10000: AnimationHelper = INSTANCE
      var10000.vertexSmoke(consumer, pose, packedLightIn, -0.15F - lerpTimer, 0.0F, 0, 1, (double)lerpTimer)
      INSTANCE.vertexSmoke(consumer, pose, packedLightIn, 0.85F - lerpTimer, 0.0F, 1, 1, (double)lerpTimer)
      INSTANCE.vertexSmoke(consumer, pose, packedLightIn, 0.85F - lerpTimer, 1.0F, 1, 0, (double)lerpTimer)
      INSTANCE.vertexSmoke(consumer, pose, packedLightIn, -0.15F - lerpTimer, 1.0F, 0, 0, (double)lerpTimer)
      stack.popPose()
   }

   public fun handleShootSmoke2(stack: PoseStack, bone: GeoBone, buffer: MultiBufferSource, packedLightIn: Int, x: Double, y: Double, z: Double, height: Double) {
      stack.pushPose()
      stack.translate(x, y + height - 0.03, -z)
      RenderUtil.translateMatrixToBone(stack, bone)
      RenderUtil.translateToPivotPoint(stack, bone)
      RenderUtil.rotateMatrixAroundBone(stack, bone)
      RenderUtil.scaleMatrixForBone(stack, bone)
      RenderUtil.translateAwayFromPivotPoint(stack, bone)
      stack.scale(3.0F + lerpTimer * 20.0F, 3.0F + lerpTimer * 20.0F, 1.0F)
      val consumer: VertexConsumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(Mod.Companion.loc("textures/particle/shoot_smoke2.png")))
      val pose: Pose = stack.last()
      this.vertexSmoke(consumer, pose, packedLightIn, 0.15F + lerpTimer, 0.0F, 0, 1, (double)lerpTimer)
      this.vertexSmoke(consumer, pose, packedLightIn, 1.15F + lerpTimer, 0.0F, 1, 1, (double)lerpTimer)
      this.vertexSmoke(consumer, pose, packedLightIn, 1.15F + lerpTimer, 1.0F, 1, 0, (double)lerpTimer)
      this.vertexSmoke(consumer, pose, packedLightIn, 0.15F + lerpTimer, 1.0F, 0, 0, (double)lerpTimer)
      stack.popPose()
   }

   private fun vertexSmoke(pConsumer: VertexConsumer, pPose: Pose, pLightmapUV: Int, pX: Float, pY: Float, pU: Int, pV: Int, time: Double) {
      pConsumer.addVertex(pPose, pX - 0.5F, pY - 0.5F, 0.0F)
         .setColor(255, 255, 255, (int)((double)96 - (double)40 * time))
         .setUv((float)pU, (float)pV)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(pLightmapUV)
         .setNormal(pPose, 0.0F, 1.0F, 0.0F)
      }

   private fun vertex(pConsumer: VertexConsumer, pPose: Pose, pLightmapUV: Int, pX: Float, pY: Float, pU: Int, pV: Int) {
      pConsumer.addVertex(pPose, pX - 0.5F, pY - 0.5F, 0.0F)
         .setColor(255, 255, 255, 255)
         .setUv((float)pU, (float)pV)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(pLightmapUV)
         .setNormal(pPose, 0.0F, 1.0F, 0.0F)
      }

   @JvmStatic
   public fun handleZoomCrossHair(
      currentBuffer: MultiBufferSource,
      renderType: RenderType,
      boneName: String,
      stack: PoseStack,
      bone: GeoBone,
      buffer: MultiBufferSource,
      x: Double,
      y: Double,
      z: Double,
      size: Float,
      r: Int,
      g: Int,
      b: Int,
      a: Int,
      name: String?,
      hasBlackPart: Boolean
   ) {
      var rx: Int = r
      var gx: Int = g
      var bx: Int = b
      if (boneName == "cross" && ClientEventHandler.zoomPos > 0.1) {
         stack.pushPose()
         stack.translate(x, y, -z)
         RenderUtil.translateMatrixToBone(stack, bone)
         RenderUtil.translateToPivotPoint(stack, bone)
         RenderUtil.rotateMatrixAroundBone(stack, bone)
         RenderUtil.scaleMatrixForBone(stack, bone)
         RenderUtil.translateAwayFromPivotPoint(stack, bone)
         val pose: Pose = stack.last()
         val `$$7`: Matrix4f = pose.pose()
         var tex: ResourceLocation = Mod.Companion.loc("textures/crosshair/$name.png")
         var ax: Int = (int)(3 * Mth.clamp(ClientEventHandler.zoomTime - 0.34, 0.0, 1.0) * 255)
         val alpha: Int = if (hasBlackPart) ax else (int)(0.12 * ax)
         if (ClientEventHandler.activeThermalImaging) {
            rx = 255
            gx = 255
            bx = 255
            ax = 255
            tex = SmartTextureBrightener.getSmartBrightenedTexture(tex, 10.0F)
         }

         val blackPart: VertexConsumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(tex))
         var var10000: AnimationHelper = INSTANCE
         var10000.vertexRGB(blackPart, `$$7`, pose, 255, 0.0F, 0.0F, 0, 1, rx, gx, bx, alpha, size)
         INSTANCE.vertexRGB(blackPart, `$$7`, pose, 255, size, 0.0F, 1, 1, rx, gx, bx, alpha, size)
         INSTANCE.vertexRGB(blackPart, `$$7`, pose, 255, size, size, 1, 0, rx, gx, bx, alpha, size)
         INSTANCE.vertexRGB(blackPart, `$$7`, pose, 255, 0.0F, size, 0, 0, rx, gx, bx, alpha, size)
         val `$$9`: VertexConsumer = buffer.getBuffer(ModRenderTypes.MUZZLE_FLASH_TYPE.apply(tex))
         var10000 = INSTANCE
         var10000.vertexRGB(`$$9`, `$$7`, pose, 255, 0.0F, 0.0F, 0, 1, rx, gx, bx, ax, size)
         INSTANCE.vertexRGB(`$$9`, `$$7`, pose, 255, size, 0.0F, 1, 1, rx, gx, bx, ax, size)
         INSTANCE.vertexRGB(`$$9`, `$$7`, pose, 255, size, size, 1, 0, rx, gx, bx, ax, size)
         INSTANCE.vertexRGB(`$$9`, `$$7`, pose, 255, 0.0F, size, 0, 0, rx, gx, bx, ax, size)
         stack.popPose()
      }

      currentBuffer.getBuffer(renderType)
   }

   private fun vertexRGB(
      pConsumer: VertexConsumer,
      pPose: Matrix4f,
      pNormal: Pose,
      pLightmapUV: Int,
      pX: Float,
      pY: Float,
      pU: Int,
      pV: Int,
      r: Int,
      g: Int,
      b: Int,
      a: Int,
      size: Float
   ) {
      pConsumer.addVertex(pPose, pX - 0.5F * size, pY - 0.5F * size, 0.0F)
         .setColor(r, g, b, a)
         .setUv((float)pU, (float)pV)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(pLightmapUV)
         .setNormal(pNormal, 0.0F, 1.0F, 0.0F)
      }

   @JvmStatic
   public fun renderArms(
      localPlayer: LocalPlayer?,
      transformType: ItemDisplayContext?,
      stack: PoseStack,
      name: String?,
      bone: GeoBone,
      currentBuffer: MultiBufferSource,
      renderType: RenderType,
      packedLightIn: Int,
      useOldHandRender: Boolean
   ) {
      if (transformType != null && transformType.firstPerson()) {
         val mc: Minecraft = Minecraft.getInstance()
         if (localPlayer != null) {
            val var10000: EntityRenderer = mc.getEntityRenderDispatcher().getRenderer(localPlayer as Entity)
            val model: PlayerModel = (var10000 as PlayerRenderer).getModel() as PlayerModel
            stack.pushPose()
            RenderUtil.translateMatrixToBone(stack, bone)
            RenderUtil.translateToPivotPoint(stack, bone)
            RenderUtil.rotateMatrixAroundBone(stack, bone)
            RenderUtil.scaleMatrixForBone(stack, bone)
            RenderUtil.translateAwayFromPivotPoint(stack, bone)
            val arm: HumanoidArm = if ("Lefthand" == name) HumanoidArm.LEFT else HumanoidArm.RIGHT
            if (MinecraftUtil.postEvent(
                  RenderPlayerArmEvent(localPlayer, transformType, stack, arm, bone, currentBuffer, renderType, packedLightIn, useOldHandRender)
               )
               .isCanceled()) {
               currentBuffer.getBuffer(renderType)
               stack.popPose()
            } else {
               val loc: ResourceLocation = localPlayer.getSkin().texture()
               val overlayTexture: Int = if (ClientEventHandler.activeThermalImaging) OverlayTexture.pack(15, 10) else OverlayTexture.NO_OVERLAY
               var effectivePackedLight: Int = packedLightIn
               if (ClientEventHandler.activeThermalImaging) {
                  effectivePackedLight = 15728880
               }

               if (arm === HumanoidArm.LEFT) {
                  if (!model.leftArm.visible) {
                     model.leftArm.visible = true
                  }

                  if (!model.leftSleeve.visible && mc.options.isModelPartEnabled(PlayerModelPart.LEFT_SLEEVE)) {
                     model.leftSleeve.visible = true
                  }

                  stack.translate(-0.0625F, 0.125F, 0.0F)
                  if (useOldHandRender) {
                     val var17: AnimationHelper = INSTANCE
                     var var10001: ModelPart = model.leftArm
                     var var10004: VertexConsumer = currentBuffer.getBuffer(RenderType.entitySolid(loc))
                     var17.renderPartOverBone(var10001, bone, stack, var10004, effectivePackedLight, overlayTexture)
                     val var18: AnimationHelper = INSTANCE
                     var10001 = model.leftSleeve
                     var10004 = currentBuffer.getBuffer(RenderType.entityTranslucent(loc))
                     var18.renderPartOverBone(var10001, bone, stack, var10004, effectivePackedLight, overlayTexture)
                  } else {
                     val var19: AnimationHelper = INSTANCE
                     var var26: ModelPart = model.leftArm
                     var var33: VertexConsumer = currentBuffer.getBuffer(RenderType.entitySolid(loc))
                     var19.renderPartOverBone2(var26, bone, stack, var33, effectivePackedLight, overlayTexture)
                     val var20: AnimationHelper = INSTANCE
                     var26 = model.leftSleeve
                     var33 = currentBuffer.getBuffer(RenderType.entityTranslucent(loc))
                     var20.renderPartOverBone2(var26, bone, stack, var33, effectivePackedLight, overlayTexture)
                  }
               } else {
                  if (!model.rightArm.visible) {
                     model.rightArm.visible = true
                  }

                  if (!model.rightSleeve.visible && mc.options.isModelPartEnabled(PlayerModelPart.RIGHT_SLEEVE)) {
                     model.rightSleeve.visible = true
                  }

                  stack.translate(0.0625F, 0.125F, 0.0F)
                  if (useOldHandRender) {
                     val var21: AnimationHelper = INSTANCE
                     var var28: ModelPart = model.rightArm
                     var var35: VertexConsumer = currentBuffer.getBuffer(RenderType.entitySolid(loc))
                     var21.renderPartOverBone(var28, bone, stack, var35, effectivePackedLight, overlayTexture)
                     val var22: AnimationHelper = INSTANCE
                     var28 = model.rightSleeve
                     var35 = currentBuffer.getBuffer(RenderType.entityTranslucent(loc))
                     var22.renderPartOverBone(var28, bone, stack, var35, effectivePackedLight, overlayTexture)
                  } else {
                     val var23: AnimationHelper = INSTANCE
                     var var30: ModelPart = model.rightArm
                     var var37: VertexConsumer = currentBuffer.getBuffer(RenderType.entitySolid(loc))
                     var23.renderPartOverBone2(var30, bone, stack, var37, effectivePackedLight, overlayTexture)
                     val var24: AnimationHelper = INSTANCE
                     var30 = model.rightSleeve
                     var37 = currentBuffer.getBuffer(RenderType.entityTranslucent(loc))
                     var24.renderPartOverBone2(var30, bone, stack, var37, effectivePackedLight, overlayTexture)
                  }
               }

               currentBuffer.getBuffer(renderType)
               stack.popPose()
            }
         }
      }
   }
}
