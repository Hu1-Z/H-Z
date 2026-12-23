package frontline.combat.fcp.client.renderer.Humvee;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import frontline.combat.fcp.client.model.Humvee.HumveeUnarmedModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Humvee.HumveeUnarmedEntity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import frontline.combat.fcp.vehicle.humvee.HumveeVehicle;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class HumveeUnarmedRenderer extends VehicleRenderer<HumveeUnarmedEntity> {
   public HumveeUnarmedRenderer(Context renderManager) {
      super(renderManager, new HumveeUnarmedModel());
   }

   protected HumveeUnarmedRenderer(Context renderManager, VehicleModel<HumveeUnarmedEntity> model) {
      super(renderManager, model);
   }

   public ResourceLocation getTextureLocation(HumveeUnarmedEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }

   public void render(HumveeUnarmedEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      renderAttachmentHitboxes(entity, partialTick, poseStack, bufferSource);
   }

   public static <E extends VehicleEntity & HumveeVehicle> void renderAttachmentHitboxes(
      E entity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource
   ) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.getEntityRenderDispatcher().shouldRenderHitBoxes()) {
         if (!(Boolean)mc.options.reducedDebugInfo().get()) {
            List<HumveeAttachments.Category> categories = HumveeAttachments.categories(entity.humveeName());
            if (!categories.isEmpty()) {
               double root = entity.getRotateOffsetHeight();
               float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
               float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
               float roll = entity.getRoll(partialTick);
               VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());
               poseStack.pushPose();
               poseStack.translate(0.0, root, 0.0);
               poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
               poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
               poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
               poseStack.translate(0.0, -root, 0.0);

               for (HumveeAttachments.Category c : categories) {
                  if (!c.turret) {
                     drawBox(poseStack, lines, c.aabb);
                  }
               }

               poseStack.popPose();
               Vec3 turretPos = entity.getTurretPos();
               boolean anyTurret = categories.stream().anyMatch(cx -> cx.turret);
               if (anyTurret && turretPos != null) {
                  float turretYaw = Mth.lerp(partialTick, entity.getTurretYRotO(), entity.getTurretYRot());
                  poseStack.pushPose();
                  poseStack.translate(0.0, root, 0.0);
                  poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
                  poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
                  poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
                  poseStack.translate(0.0, -root, 0.0);
                  poseStack.translate(turretPos.x, turretPos.y, turretPos.z);
                  poseStack.mulPose(Axis.YP.rotationDegrees(turretYaw));

                  for (HumveeAttachments.Category c : categories) {
                     if (c.turret) {
                        drawBox(poseStack, lines, c.aabb);
                     }
                  }

                  poseStack.popPose();
               }
            }
         }
      }
   }

   private static void drawBox(PoseStack poseStack, VertexConsumer lines, double[] a) {
      LevelRenderer.renderLineBox(poseStack, lines, new AABB(a[0], a[1], a[2], a[3], a[4], a[5]), 0.7F, 0.3F, 1.0F, 1.0F);
   }
}
