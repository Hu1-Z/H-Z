package frontline.combat.fcp.client.renderer.Trailers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Trailers.AbstractTrailerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public abstract class TrailerRenderer<T extends AbstractTrailerEntity> extends GeoEntityRenderer<T> {
   protected TrailerRenderer(Context ctx, GeoModel<T> model) {
      super(ctx, model);
   }

   protected void applyRotations(T animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
      Vec3 pin = animatable.renderPinCorrection(partialTick);
      poseStack.translate(pin.x, pin.y, pin.z);
      float yaw = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot());
      float pitch = Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot());
      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
      poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
      poseStack.mulPose(Axis.ZP.rotationDegrees(-Mth.lerp(partialTick, animatable.getPrevRoll(), animatable.getRoll())));
   }

   public ResourceLocation getTextureLocation(T entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
