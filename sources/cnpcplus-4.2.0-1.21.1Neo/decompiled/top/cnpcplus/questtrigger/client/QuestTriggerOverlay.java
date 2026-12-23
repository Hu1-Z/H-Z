package top.cnpcplus.questtrigger.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

public final class QuestTriggerOverlay {
   private static final float R = 1.0F;
   private static final float G = 0.2F;
   private static final float B = 0.2F;
   private static final float A = 1.0F;
   private static BlockPos pos;
   private static int areaMode;
   private static int sizeX;
   private static int sizeY;
   private static int sizeZ;
   private static int radius;
   private static boolean visible;

   private QuestTriggerOverlay() {
   }

   public static boolean isVisible() {
      return visible;
   }

   public static void show(BlockPos position, int mode, int x, int y, int z, int r) {
      updateData(position, mode, x, y, z, r);
      visible = true;
   }

   public static void updateData(BlockPos position, int mode, int x, int y, int z, int r) {
      pos = position;
      areaMode = mode;
      sizeX = x;
      sizeY = y;
      sizeZ = z;
      radius = r;
   }

   public static void hide() {
      visible = false;
   }

   public static void onRenderLevelStage(RenderLevelStageEvent event) {
      if (visible && pos != null && event.getStage() == Stage.AFTER_BLOCK_ENTITIES) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            if (mc.screen instanceof GuiQuestTrigger gui) {
               gui.syncOverlay();
            }

            if (!(mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 65536.0)) {
               PoseStack pose = event.getPoseStack();
               Vec3 camera = event.getCamera().getPosition();
               BufferSource buffers = mc.renderBuffers().bufferSource();
               VertexConsumer vc = buffers.getBuffer(RenderType.lines());
               if (areaMode == 0) {
                  AABB box = new AABB(pos).inflate(Math.max(0, sizeX), Math.max(0, sizeY), Math.max(0, sizeZ));
                  LevelRenderer.renderLineBox(pose, vc, box.move(-camera.x, -camera.y, -camera.z), 1.0F, 0.2F, 0.2F, 1.0F);
               } else {
                  double r = Math.max(0, radius) + 0.5;
                  Vec3 center = Vec3.atCenterOf(pos).subtract(camera);
                  circle(pose, vc, center, r, 0);
                  circle(pose, vc, center, r, 1);
                  circle(pose, vc, center, r, 2);
               }

               buffers.endBatch(RenderType.lines());
            }
         }
      }
   }

   private static void circle(PoseStack pose, VertexConsumer vc, Vec3 center, double radius, int axis) {
      Vec3 previous = null;

      for (int i = 0; i <= 32; i++) {
         double a = (Math.PI * 2) * i / 32.0;
         double c = radius * Math.cos(a);
         double s = radius * Math.sin(a);
         Vec3 point = center.add(axis == 2 ? 0.0 : c, axis == 1 ? 0.0 : s, axis == 0 ? 0.0 : (axis == 1 ? s : c));
         if (previous != null) {
            vc.addVertex(pose.last().pose(), (float)previous.x, (float)previous.y, (float)previous.z)
               .setColor(1.0F, 0.2F, 0.2F, 1.0F)
               .setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
            vc.addVertex(pose.last().pose(), (float)point.x, (float)point.y, (float)point.z)
               .setColor(1.0F, 0.2F, 0.2F, 1.0F)
               .setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
         }

         previous = point;
      }
   }
}
