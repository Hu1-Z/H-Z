package frontline.combat.fcp.client.renderer.Uaz;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import frontline.combat.fcp.client.model.Uaz.UAZ3303Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZ3303Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class UAZ3303Renderer extends VehicleRenderer<UAZ3303Entity> {
   private static final AABB TENT_BOX = new AABB(-1.1132, 0.3965, -2.478, 1.1132, 2.5468, 0.6226);

   public UAZ3303Renderer(Context renderManager) {
      super(renderManager, new UAZ3303Model());
   }

   public ResourceLocation getTextureLocation(UAZ3303Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }

   public void render(UAZ3303Entity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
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
