package com.atsuishio.superbwarfare.client.renderer.special

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes
import com.atsuishio.superbwarfare.entity.misc.CatapultShuttleEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import java.util.ArrayList
import net.minecraft.client.Camera
import net.minecraft.client.DeltaTracker
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.LevelEntityGetter
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage
import org.joml.Matrix4f

@EventBusSubscriber([Dist.CLIENT])
public object TowingChainRenderer {
   private const val LINK_LENGTH: Float = 0.5F
   private const val HALF_WIDTH: Float = 0.25F
   private final val CHAIN_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/item/towline_chain.png")
   private final val TOW_BAR_CHAIN_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/item/towline_bar.png")

   private fun getCenterPosition(entity: Entity, partialTick: Float): Vec3 {
      var height: Double = entity.getBbHeight() / 2.0
      if (entity is CatapultShuttleEntity) {
         height = 1.1
      }

      return Vec3(
         Mth.lerp((double)partialTick, entity.xo, entity.getX()),
         Mth.lerp((double)partialTick, entity.yo, entity.getY()) + height,
         Mth.lerp((double)partialTick, entity.zo, entity.getZ())
      )
   }

   public fun renderTowChain(pose: Matrix4f, partialTick: Float, bufferSource: BufferSource, from: Entity, to: Entity, renderType: RenderType) {
      val fromPos: Vec3 = this.getCenterPosition(from, partialTick)
      val toPos: Vec3 = this.getCenterPosition(to, partialTick)
      val b1: VertexConsumer = bufferSource.getBuffer(renderType)
      this.renderChain(b1, pose, fromPos, toPos, 0)
      bufferSource.endBatch()
      val b2: VertexConsumer = bufferSource.getBuffer(renderType)
      this.renderChain(b2, pose, fromPos, toPos, 1)
   }

   @SubscribeEvent
   public fun onRenderLevelStage(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_ENTITIES) {
         val var10000: ClientLevel = clientLevel
         if (var10000 != null) {
            val camera: Camera = event.getCamera()
            val poseStack: PoseStack = event.getPoseStack()
            val bufferSource: BufferSource = mc.renderBuffers().bufferSource()
            val partialTick: DeltaTracker = event.getPartialTick()
            poseStack.pushPose()
            poseStack.translate(-camera.getPosition().x, -camera.getPosition().y, -camera.getPosition().z)
            val pose: Matrix4f = poseStack.last().pose()
            val range: Double = (double)(options.simulationDistance().get() as java.lang.Number).intValue() * 8
            val box: AABB = AABB.ofSize(camera.getPosition(), range, range, range)
            val vehicles: java.util.List = ArrayList()
            val shuttles: java.util.List = ArrayList()
            val var29: LevelEntityGetter = EntityFindUtil.getEntities(var10000 as Level)
            if (var29 != null) {
               var29.get(box, { it: Entity ->
                  if (it is VehicleEntity && !(it as VehicleEntity).towingUUIDs.isEmpty()) {
                     `$vehicles`.add(it)
                  }

                  if (it is CatapultShuttleEntity && !StringsKt.isBlank((it as CatapultShuttleEntity).towingUUID)) {
                     `$shuttles`.add(it)
                  }
               })
            }

            val pt: Float = partialTick.getGameTimeDeltaPartialTick(true)
            val vehicleRenderType: RenderType = ModRenderTypes.TOW_CHAIN.apply(CHAIN_TEXTURE)

            for (vehicle in vehicles) {
               for (towed in vehicle.towingEntities) {
                  val var10002: Float = partialTick.getGameTimeDeltaPartialTick(true)
                  val var10004: Entity = vehicle
                  this.renderTowChain(pose, var10002, bufferSource, var10004, towed, vehicleRenderType)
               }
            }

            val var25: RenderType = ModRenderTypes.TOW_CHAIN.apply(TOW_BAR_CHAIN_TEXTURE)

            for (var27 in shuttles) {
               val var30: Entity = var27.towingEntity
               if (var30 != null) {
                  val var31: Entity = var27
                  this.renderTowChain(pose, pt, bufferSource, var31, var30, var25)
               }
            }

            poseStack.popPose()
            bufferSource.endBatch()
         }
      }
   }

   private fun renderChain(consumer: VertexConsumer, pose: Matrix4f, from: Vec3, to: Vec3, ribbon: Int) {
      val dx: Float = (float)(to.x - from.x)
      val dy: Float = (float)(to.y - from.y)
      val dz: Float = (float)(to.z - from.z)
      val dist: Float = Mth.sqrt(dx * dx + dy * dy + (float)(to.z - from.z) * (float)(to.z - from.z))
      val horizontalDist: Float = Mth.sqrt(dx * dx + dz * dz)
      val segments: Int = RangesKt.coerceAtLeast((int)(dist / 0.5F), 1)
      val invDist: Float = if (dist > 0.001F) 1.0F / dist else 1.0F
      val dirX: Float = dx * (if (dist > 0.001F) 1.0F / dist else 1.0F)
      val dirY: Float = dy * (if (dist > 0.001F) 1.0F / dist else 1.0F)
      val dirZ: Float = dz * invDist
      var perp1X: Float = 0.0F
      var perp1Z: Float = 0.0F
      if (horizontalDist > 0.001F) {
         perp1X = -dz / horizontalDist
         perp1Z = dx / horizontalDist
      } else {
         perp1X = 1.0F
         perp1Z = 0.0F
      }

      val perp2X: Float = dirY * perp1Z
      val perp2Y: Float = dirZ * perp1X - dirX * perp1Z
      val perp2Z: Float = -dirY * perp1X
      var i: Int = 0
      if (0 <= segments) {
         while (true) {
            val t: Float = (float)i / segments
val px: Float = (float)(from.x + dx * ((float)i / segments))
val py: Float = (float)(from.y + dy * ((float)i / segments))
val pz: Float = (float)(from.z + dz * t)
val u: Float = i
            when (ribbon) {
               0 -> {
                  consumer.addVertex(pose, px + perp1X * 0.25F, py, pz + perp1Z * 0.25F).setColor(255, 255, 255, 255).setUv(u, 1.0F)
                  consumer.addVertex(pose, px - perp1X * 0.25F, py, pz - perp1Z * 0.25F).setColor(255, 255, 255, 255).setUv(u, 0.0F)
               }
               1 -> {
                  consumer.addVertex(pose, px + perp2X * 0.25F, py + perp2Y * 0.25F, pz + perp2Z * 0.25F).setColor(255, 255, 255, 255).setUv(u, 1.0F)
                  consumer.addVertex(pose, px - perp2X * 0.25F, py - perp2Y * 0.25F, pz - perp2Z * 0.25F).setColor(255, 255, 255, 255).setUv(u, 0.0F)
               }
               else -> {}
            }

            if (i == segments) {
               break
            }

            i++
         }
      }
   }
}
