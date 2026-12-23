package frontline.combat.fcp.client.renderer.Trailers.ExampleTrailer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import frontline.combat.fcp.client.model.Trailers.ExampleTrailer.ExampleTrailerModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Trailers.ExampleTrailer.ExampleTrailerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ExampleTrailerRenderer extends GeoEntityRenderer<ExampleTrailerEntity> {
   public ExampleTrailerRenderer(Context ctx) {
      super(ctx, new ExampleTrailerModel());
   }

   protected void applyRotations(ExampleTrailerEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
      float yaw = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot());
      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
   }

   public ResourceLocation getTextureLocation(ExampleTrailerEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
