package frontline.combat.fcp.client.renderer.Fmtv4x4;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import frontline.combat.fcp.client.model.Fmtv4x4.FMTV4x4Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Fmtv4x4.FMTV4x4Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class FMTV4x4Renderer extends VehicleRenderer<FMTV4x4Entity> {
   private static final AABB TENT_BOX = new AABB(-1.2428, 2.0679, -3.2869, 1.2428, 3.239, 0.7819);

   public FMTV4x4Renderer(Context renderManager) {
      super(renderManager, new FMTV4x4Model());
   }

   public ResourceLocation getTextureLocation(FMTV4x4Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }

   public void render(FMTV4x4Entity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      Minecraft mc = Minecraft.getInstance();
      if (mc.getEntityRenderDispatcher().shouldRenderHitBoxes() && !(Boolean)mc.options.reducedDebugInfo().get()) {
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
         LevelRenderer.renderLineBox(poseStack, lines, TENT_BOX, 0.7F, 0.3F, 1.0F, 1.0F);
         poseStack.popPose();
      }
   }
}
