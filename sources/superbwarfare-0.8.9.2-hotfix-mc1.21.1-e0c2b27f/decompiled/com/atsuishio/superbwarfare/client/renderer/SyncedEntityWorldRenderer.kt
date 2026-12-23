package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.mojang.blaze3d.shaders.FogShape
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.VertexSorting
import net.minecraft.client.Camera
import net.minecraft.client.DeltaTracker
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.Level
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage
import org.joml.Matrix4f
import org.joml.Matrix4fc

@EventBusSubscriber([Dist.CLIENT])
public object SyncedEntityWorldRenderer {
   @SubscribeEvent
   public fun onRenderLevelStage(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_ENTITIES) {
         if (SyncConfig.ENABLE_RENDER_SYNCED_ENTITIES.get() as java.lang.Boolean) {
            val var10000: ClientLevel = clientLevel
            if (var10000 != null) {
               val level: ClientLevel = var10000
               val camera: Camera = event.getCamera()
               val dispatcher: EntityRenderDispatcher = mc.getEntityRenderDispatcher()
               val bufferSource: BufferSource = mc.renderBuffers().bufferSource()
               val partialTick: DeltaTracker = event.getPartialTick()
               val uniqueEntities: java.util.List = ClientSyncedEntityHandler.getSyncedWorldRenderEntities(var10000 as Level)
               bufferSource.endBatch()
               val savedProj: Matrix4f = Matrix4f(RenderSystem.getProjectionMatrix() as Matrix4fc)
               val savedFogStart: Float = RenderSystem.getShaderFogStart()
               val savedFogEnd: Float = RenderSystem.getShaderFogEnd()
               val savedFogShape: FogShape = RenderSystem.getShaderFogShape()
               RenderSystem.setProjectionMatrix(this.createExtendedProjection(savedProj), VertexSorting.DISTANCE_TO_ORIGIN)
               RenderSystem.setShaderFogStart(savedFogEnd)
               RenderSystem.setShaderFogEnd((float)(SyncConfig.MAX_RENDER_DISTANCE.get() as java.lang.Number).intValue())
               RenderSystem.setShaderFogShape(FogShape.SPHERE)

               try {
                  for (entity in uniqueEntities) {
                     if (level.getEntity(entity.getId()) == null) {
                        var ix: Double = 0.0
                        var iy: Double = 0.0
                        var iz: Double = 0.0
                        val var45: ClientSyncedEntityHandler.ClientSyncedEntity = ClientSyncedEntityHandler.getWorldRenderEntry(level as Level, entity.getId())
                        if (var45 != null && !(var45.entity.getY() < (SyncConfig.MIN_RENDER_HEIGHT.get() as java.lang.Number).intValue())) {
                           entity.xRotO = entity.getXRot()
                           val elapsedTicks: Double = RangesKt.coerceIn((double)(System.currentTimeMillis() - var45.timeStamp) / 50.0, 0.0, 2.0)
                           ix = entity.getX() + var45.velocity.x * elapsedTicks
                           iy = entity.getY() + var45.velocity.y * elapsedTicks
                           iz = entity.getZ() + var45.velocity.z * elapsedTicks
                           val dx: Double = ix - camera.getPosition().x
                           val dy: Double = iy - camera.getPosition().y
                           val dz: Double = iz - camera.getPosition().z
                           val distSq: Double = dx * dx + dy * dy + dz * dz
                           val var10001: Int = (SyncConfig.MAX_RENDER_DISTANCE.get() as java.lang.Number).intValue()
                           val var10002: Any = SyncConfig.MAX_RENDER_DISTANCE.get()
                           if (!(distSq > var10001 * (var10002 as java.lang.Number).intValue())) {
                              dispatcher.render(
                                 entity,
                                 ix - camera.getPosition().x,
                                 iy - camera.getPosition().y,
                                 iz - camera.getPosition().z,
                                 entity.getYRot(),
                                 partialTick.getGameTimeDeltaPartialTick(true),
                                 event.getPoseStack(),
                                 bufferSource as MultiBufferSource,
                                 LevelRenderer.getLightColor(level as BlockAndTintGetter, BlockPos.containing(ix, iy, iz))
                              )
                           }
                        }
                     }
                  }
               } finally {
                  bufferSource.endBatch()
                  RenderSystem.setProjectionMatrix(savedProj, VertexSorting.DISTANCE_TO_ORIGIN)
                  RenderSystem.setShaderFogStart(savedFogStart)
                  RenderSystem.setShaderFogEnd(savedFogEnd)
                  RenderSystem.setShaderFogShape(savedFogShape)
               }
            }
         }
      }
   }

   private fun createExtendedProjection(projection: Matrix4f): Matrix4f {
      val extended: Matrix4f = Matrix4f(projection as Matrix4fc)
      val near: Float = projection.m32() / (projection.m22() - 1.0F)
      val far: Float = (SyncConfig.MAX_RENDER_DISTANCE.get() as java.lang.Number).intValue() + 512.0F
      extended.m22(-(far + near) / (far - near))
      extended.m32(-(2.0F * far * near) / (far - near))
      return extended
   }
}
