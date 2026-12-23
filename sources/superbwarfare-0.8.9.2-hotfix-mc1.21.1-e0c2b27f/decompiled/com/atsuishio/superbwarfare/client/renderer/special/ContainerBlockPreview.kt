package com.atsuishio.superbwarfare.client.renderer.special

import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.block.entity.ContainerBlockEntity
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes
import com.atsuishio.superbwarfare.init.ModTags
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage
import org.joml.Matrix4f

@EventBusSubscriber([Dist.CLIENT])
public object ContainerBlockPreview {
   @SubscribeEvent
   public fun render(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            if (var10000.getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR)) {
               val level: Level = var10000.level()
               val look: Vec3 = var10000.getLookAngle()
               val result: BlockHitResult = var10000.level()
                  .clip(
                     ClipContext(
                        var10000.position().add(0.0, (double)var10000.getEyeHeight(), 0.0),
                        var10000.position().add(look.x * (double)32, look.y * (double)32 + (double)var10000.getEyeHeight(), look.z * (double)32),
                        Block.COLLIDER,
                        Fluid.NONE,
                        var10000 as Entity
                     )
                  )
                  if (result.getType() != Type.MISS) {
                  val blockEntity: BlockEntity = level.getBlockEntity(result.getBlockPos())
                  if (blockEntity is ContainerBlockEntity) {
                     if ((blockEntity as ContainerBlockEntity).entityType != null) {
                        val entityType: EntityType = (blockEntity as ContainerBlockEntity).entityType
                        val entityTag: CompoundTag = (blockEntity as ContainerBlockEntity).entityTag
                        val entity: Entity = (blockEntity as ContainerBlockEntity).entityType.create(level)
                        if (entity != null && entityTag != null) {
                           entity.load(entityTag)
                        }

                        var w: Int = (int)(entityType.getDimensions().width() / 2 + 1)
                        var h: Int = (int)(entityType.getDimensions().height() + 1)
                        if (entity != null) {
                           w = (int)(entity.getType().getDimensions().width() / 2 + 1)
                           h = (int)(entity.getType().getDimensions().height() + 1)
                        }

                        if (w != 0 && h != 0) {
                           val poseStack: PoseStack = event.getPoseStack()
                           poseStack.pushPose()
                           val pos: BlockPos = (blockEntity as ContainerBlockEntity).getBlockPos()
                           val view: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
                           poseStack.translate((double)pos.getX() - view.x, (double)pos.getY() - view.y + (double)1, (double)pos.getZ() - view.z)
                           val aabb: AABB = AABB(pos).inflate((double)w, 0.0, (double)w).expandTowards(0.0, (double)(h - 1), 0.0).move(0.0, -1.0, 0.0)
                           val startX: Float = (float)aabb.minX - 0.001F - pos.getX()
                           val startY: Float = (float)aabb.minY - 0.001F - pos.getY()
                           val startZ: Float = (float)aabb.minZ - 0.001F - pos.getZ()
                           val endX: Float = (float)aabb.maxX + 0.001F - pos.getX()
                           val endY: Float = (float)aabb.maxY + 0.001F - pos.getY()
                           val endZ: Float = (float)aabb.maxZ + 0.001F - pos.getZ()
                           val var34: ContainerBlock.Companion = ContainerBlock.Companion
                           val red: Int = if (var34.canOpen(level, pos, entityType, entityTag)) 0 else 1
                           val green: Int = 1 - red
                           val builder: VertexConsumer = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(ModRenderTypes.BLOCK_OVERLAY)
                           val m4f: Matrix4f = poseStack.last().pose()
                           builder.addVertex(m4f, startX, startY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, endY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, endY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, startY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, startY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, startY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, endY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, endY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, startY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, endY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, endY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, startY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, startY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, startY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, endY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, endY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, endY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, endY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, endY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, endY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, startY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, startY, startZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, endX, startY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           builder.addVertex(m4f, startX, startY, endZ).setColor((float)red, (float)green, 0.0F, 0.2F)
                           poseStack.popPose()
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
