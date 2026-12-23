package top.cnpcplus.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.client.EntityUtil;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.slf4j.LoggerFactory;
import top.cnpcplus.mixin.EntityPreviewDispatcherAccess;

public final class SafeEntityPreview {
   private static long lastError;

   private SafeEntityPreview() {
   }

   public static boolean inventory(GuiGraphics g, int x, int y, int size, Quaternionf pose, Quaternionf camera, LivingEntity entity) {
      EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
      Quaternionf oldCamera = new Quaternionf(dispatcher.cameraOrientation());
      boolean shadow = ((EntityPreviewDispatcherAccess)dispatcher).cnpcplus$renderShadow();
      PoseStack matrix = new PoseStack();
      matrix.last().pose().set(g.pose().last().pose());
      matrix.last().normal().set(g.pose().last().normal());
      boolean rendered = false;

      try {
         matrix.translate(x, y, 50.0F);
         matrix.mulPose(new Matrix4f().scaling(size, size, -size));
         matrix.mulPose(pose);
         Lighting.setupForEntityInInventory();
         if (camera != null) {
            dispatcher.overrideCameraOrientation(new Quaternionf(camera).conjugate());
         }

         dispatcher.setRenderShadow(false);
         RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 1.0F, matrix, g.bufferSource(), 15728880));
         rendered = true;
      } catch (RuntimeException | LinkageError e) {
         failure(e);
      } finally {
         try {
            g.flush();
         } catch (RuntimeException | LinkageError e) {
            rendered = false;
            failure(e);
         } finally {
            dispatcher.setRenderShadow(shadow);
            dispatcher.overrideCameraOrientation(oldCamera);
            Lighting.setupFor3DItems();
         }
      }

      return rendered;
   }

   public static boolean nativeDisplay(
      GuiGraphics g, LivingEntity entity, int x, int y, float zoom, int rotation, int mx, int my, float left, float top, boolean follow, boolean riders
   ) {
      EntityNPCInterface npc = entity instanceof EntityNPCInterface value ? value : null;
      float yaw = entity.getYRot();
      float pitch = entity.getXRot();
      float body = entity.yBodyRot;
      float head = entity.yHeadRot;
      float oldHead = entity.yHeadRotO;
      int orientation = npc == null ? 0 : npc.ais.orientation;
      int name = npc == null ? 0 : npc.display.getShowName();

      try {
         float height = entity.getBbHeight();
         float scale = height > 2.4F ? 2.0F / height : 1.0F;
         float dx = left + x - mx;
         float dy = top + y - 50.0F * scale * zoom - my;
         entity.setYRot(follow ? (float)Math.atan(dx / 80.0F) * 40.0F + rotation : rotation);
         entity.setXRot(follow ? -((float)Math.atan(dy / 40.0F)) * 20.0F : 0.0F);
         entity.yHeadRot = entity.yHeadRotO = entity.yBodyRot = entity.getYRot();
         if (npc != null) {
            npc.ais.orientation = (int)entity.getYRot();
            npc.display.setShowName(1);
         }

         copyModel(npc);
         Quaternionf pose = Axis.YP.rotationDegrees(180.0F).mul(Axis.ZP.rotationDegrees(180.0F)).mul(Axis.YN.rotationDegrees(rotation));
         return inventory(g, (int)left + x, (int)top + y, Math.max(1, (int)(30.0F * scale * zoom)), pose, new Quaternionf(), entity);
      } finally {
         entity.setYRot(yaw);
         entity.setXRot(pitch);
         entity.yBodyRot = body;
         entity.yHeadRot = head;
         entity.yHeadRotO = oldHead;
         if (npc != null) {
            npc.ais.orientation = orientation;
            npc.display.setShowName(name);
         }

         copyModel(npc);
      }
   }

   private static void copyModel(EntityNPCInterface npc) {
      if (npc instanceof EntityCustomNpc custom) {
         LivingEntity model = custom.modelData.getEntity(custom);
         if (model != null) {
            EntityUtil.Copy(npc, model);
         }
      }
   }

   private static void failure(Throwable error) {
      long now = System.nanoTime();
      if (lastError == 0L || now - lastError > TimeUnit.SECONDS.toNanos(10L)) {
         lastError = now;
         LoggerFactory.getLogger("cnpcplus").warn("[preview] model rendering failed; GUI state restored", error);
      }
   }
}
