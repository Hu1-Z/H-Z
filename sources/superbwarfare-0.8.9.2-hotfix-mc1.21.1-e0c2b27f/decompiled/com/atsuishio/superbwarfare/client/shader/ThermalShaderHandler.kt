package com.atsuishio.superbwarfare.client.shader

import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.PostChain
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.minecraft.server.packs.resources.ResourceProvider
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage

public class ThermalShaderHandler : ResourceManagerReloadListener {
   public open fun onResourceManagerReload(resourceManager: ResourceManager) {
      Companion.cleanup()
   }

   public companion object {
      private final val THERMAL_EFFECT: ResourceLocation
      private final var isActive: Boolean
      private final var thermalChain: PostChain?
      private final var lastWidth: Int
      private final var lastHeight: Int
      private final var seeThroughWalls: Boolean

      public fun setSeeThroughWalls(seeThrough: Boolean) {
         ThermalShaderHandler.seeThroughWalls = seeThrough
      }

      public fun setActive(active: Boolean) {
         if (ThermalShaderHandler.isActive != active) {
            ThermalShaderHandler.isActive = active
            if (!active) {
               this.cleanup()
            }
         }
      }

      private fun cleanup() {
         if (ThermalShaderHandler.thermalChain != null) {
            val var10000: PostChain = ThermalShaderHandler.thermalChain
            var10000.close()
            ThermalShaderHandler.thermalChain = null
         }
      }

      public fun isActive(): Boolean {
         return ThermalShaderHandler.isActive
      }

      @SubscribeEvent
      public fun onRenderLevel(event: RenderLevelStageEvent) {
         RenderSystem.setShaderGameTime(0L, event.getPartialTick().getGameTimeDeltaPartialTick(true))
         if (ThermalShaderHandler.isActive) {
            if (event.getStage() === Stage.AFTER_ENTITIES) {
               val var10001: PoseStack = event.getPoseStack()
               this.prepareAndRenderEntities(var10001, event.getPartialTick().getGameTimeDeltaPartialTick(true))
            } else if (event.getStage() === Stage.AFTER_LEVEL) {
               this.applyPostProcess(event.getPartialTick().getGameTimeDeltaPartialTick(true))
            }
         }
      }

      private fun ensureChain(mc: Minecraft): Boolean {
         if (ThermalShaderHandler.thermalChain == null) {
            try {
               ThermalShaderHandler.thermalChain = PostChain(
                  mc.getTextureManager(), mc.getResourceManager() as ResourceProvider, mc.getMainRenderTarget(), ThermalShaderHandler.THERMAL_EFFECT
               )
               val var10000: PostChain = ThermalShaderHandler.thermalChain
               var10000.resize(mc.getWindow().getWidth(), mc.getWindow().getHeight())
               ThermalShaderHandler.lastWidth = mc.getWindow().getWidth()
               ThermalShaderHandler.lastHeight = mc.getWindow().getHeight()
            } catch (var3: Exception) {
               var3.printStackTrace()
               ThermalShaderHandler.isActive = false
               return false
            }
         }

         if (ThermalShaderHandler.lastWidth != mc.getWindow().getWidth() || ThermalShaderHandler.lastHeight != mc.getWindow().getHeight()) {
            ThermalShaderHandler.lastWidth = mc.getWindow().getWidth()
            ThermalShaderHandler.lastHeight = mc.getWindow().getHeight()
            val var4: PostChain = ThermalShaderHandler.thermalChain
            var4.resize(ThermalShaderHandler.lastWidth, ThermalShaderHandler.lastHeight)
         }

         return true
      }

      private fun prepareAndRenderEntities(poseStack: PoseStack, partialTick: Float) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            if (this.ensureChain(mc)) {
               val var10000: PostChain = ThermalShaderHandler.thermalChain
               val var17: RenderTarget = var10000.getTempTarget("thermal_buffer")
               if (var17 != null) {
                  val thermalBuffer: RenderTarget = var17
                  var17.setClearColor(0.0F, 0.0F, 0.0F, 0.0F)
                  var17.clear(Minecraft.ON_OSX)
                  if (!ThermalShaderHandler.seeThroughWalls) {
                     if (mc.getMainRenderTarget().isStencilEnabled() && !var17.isStencilEnabled()) {
                        var17.enableStencil()
                     }

                     try {
                        thermalBuffer.copyDepthFrom(mc.getMainRenderTarget())
                     } catch (var16: java.lang.Throwable) {
                        ThermalShaderHandler.seeThroughWalls = true
                     }
                  }

                  var17.bindWrite(true)
                  val cameraPos: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
                  poseStack.pushPose()
                  val bufferSource: BufferSource = mc.renderBuffers().bufferSource()
                  RenderSystem.enablePolygonOffset()
                  RenderSystem.polygonOffset(-1.0F, -1.0F)
                  mc.getEntityRenderDispatcher().setRenderShadow(false)
                  val var18: ClientLevel = mc.level

                  for (entity in var18.entitiesForRendering()) {
                     if (this.isHotEntity(entity)) {
                        mc.getEntityRenderDispatcher()
                           .render(
                              entity,
                              Mth.lerp((double)partialTick, entity.xo, entity.getX()) - cameraPos.x,
                              Mth.lerp((double)partialTick, entity.yo, entity.getY()) - cameraPos.y,
                              Mth.lerp((double)partialTick, entity.zo, entity.getZ()) - cameraPos.z,
                              entity.getViewYRot(partialTick),
                              partialTick,
                              poseStack,
                              bufferSource as MultiBufferSource,
                              15728880
                           )
                        }
                  }

                  bufferSource.endBatch()
                  RenderSystem.disablePolygonOffset()
                  poseStack.popPose()
                  mc.getMainRenderTarget().bindWrite(true)
               }
            }
         }
      }

      private fun applyPostProcess(partialTick: Float) {
         if (ThermalShaderHandler.thermalChain != null) {
            try {
               val var10000: PostChain = ThermalShaderHandler.thermalChain
               var10000.process(partialTick)
            } catch (var3: Exception) {
               var3.printStackTrace()
               this.cleanup()
            }

            Minecraft.getInstance().getMainRenderTarget().bindWrite(true)
         }
      }

      private fun isHotEntity(entity: Entity?): Boolean {
         return false
      }
   }
}
