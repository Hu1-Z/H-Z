package com.concorddeco.client;

import com.concorddeco.block.ReinforcedDoorBlock;
import com.concorddeco.block.entity.ReinforcedDoorBlockEntity;
import com.concorddeco.init.ModItems;
import com.concorddeco.platform.ClientTime;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class DoorValveHighlight {
   private static final int CHUNK_RANGE = 1;
   private static final double RANGE = 16.0;

   private DoorValveHighlight() {
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      LocalPlayer player = minecraft.player;
      if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS
         && level != null
         && player != null
         && (player.getMainHandItem().is(ModItems.DOOR_VALVE.get()) || player.getOffhandItem().is(ModItems.DOOR_VALVE.get()))) {
         Vec3 camera = event.getCamera().getPosition();
         Vec3 eye = player.getEyePosition(ClientTime.partialTick(event));
         PoseStack pose = event.getPoseStack();
         BufferSource buffers = minecraft.renderBuffers().bufferSource();
         VertexConsumer lines = buffers.getBuffer(RenderType.lines());
         float pulse = 0.55F + 0.45F * Mth.sin((float)(Util.getMillis() % 100000L) / 180.0F);
         int chunkX = SectionPos.blockToSectionCoord(player.getBlockX());
         int chunkZ = SectionPos.blockToSectionCoord(player.getBlockZ());

         for (int x = chunkX - 1; x <= chunkX + 1; x++) {
            for (int z = chunkZ - 1; z <= chunkZ + 1; z++) {
               LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
               if (chunk != null) {
                  for (BlockEntity entity : chunk.getBlockEntities().values()) {
                     if (entity instanceof ReinforcedDoorBlockEntity && !(entity.getBlockPos().distToCenterSqr(eye) > 256.0)) {
                        BlockState state = entity.getBlockState();
                        if (state.getBlock() instanceof ReinforcedDoorBlock door && !(Boolean)state.getValue(ReinforcedDoorBlock.OPEN)) {
                           ReinforcedDoorBlock.Side near = door.sideOf(state, entity.getBlockPos(), eye);

                           for (ReinforcedDoorBlock.Side side : ReinforcedDoorBlock.Side.values()) {
                              if (!(Boolean)state.getValue(side.valve())) {
                                 AABB box = door.valveBox(state, entity.getBlockPos(), side).inflate(0.02).move(-camera.x, -camera.y, -camera.z);
                                 if (side == near) {
                                    LevelRenderer.renderLineBox(pose, lines, box, 1.0F, 0.85F, 0.25F, pulse);
                                 } else {
                                    LevelRenderer.renderLineBox(pose, lines, box, 1.0F, 1.0F, 1.0F, 0.25F);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         buffers.endBatch(RenderType.lines());
      }
   }
}
