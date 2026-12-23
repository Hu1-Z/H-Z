package top.cnpcplus.wand.client;

import bin.cnpcplus.config.CnpcPlusConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcplus.config.ServerConfigAccess;
import top.cnpcplus.wand.WandTools;

public final class WandHitboxOverlay {
   private WandHitboxOverlay() {
   }

   public static void render(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_BLOCK_ENTITIES && ServerConfigAccess.bool(CnpcPlusConfig.WAND_HITBOX_OVERLAY, true)) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null
            && mc.player != null
            && (WandTools.showsHitboxes(mc.player.getMainHandItem()) || WandTools.showsHitboxes(mc.player.getOffhandItem()))) {
            List<EntityNPCInterface> npcs = mc.level
               .getEntitiesOfClass(EntityNPCInterface.class, mc.player.getBoundingBox().inflate(30.0), npcx -> WandTools.inRange(npcx.distanceToSqr(mc.player)));
            if (!npcs.isEmpty()) {
               PoseStack pose = event.getPoseStack();
               Vec3 camera = event.getCamera().getPosition();
               BufferSource buffers = mc.renderBuffers().bufferSource();
               pose.pushPose();

               try {
                  pose.translate(-camera.x, -camera.y, -camera.z);
                  VertexConsumer lines = buffers.getBuffer(RenderType.lines());
                  float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);

                  for (EntityNPCInterface npc : npcs) {
                     AABB box = npc.getBoundingBox()
                        .move(
                           Mth.lerp(partial, npc.xOld, npc.getX()) - npc.getX(),
                           Mth.lerp(partial, npc.yOld, npc.getY()) - npc.getY(),
                           Mth.lerp(partial, npc.zOld, npc.getZ()) - npc.getZ()
                        );
                     LevelRenderer.renderLineBox(pose, lines, box, 0.25F, 0.85F, 1.0F, 1.0F);
                  }

                  buffers.endBatch(RenderType.lines());
               } finally {
                  pose.popPose();
               }
            }
         }
      }
   }
}
