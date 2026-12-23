package frontline.combat.fcp.client.renderer.Ch47;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import frontline.combat.fcp.client.model.Ch47.Ch47Model;
import frontline.combat.fcp.client.renderer.BoneMeshes;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Ch47.Ch47Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;

public class Ch47Renderer extends VehicleRenderer<Ch47Entity> {
   private static final ResourceLocation MESHES = ResourceLocation.fromNamespaceAndPath("fcp", "meshes/ch47.json");

   public Ch47Renderer(Context renderManager) {
      super(renderManager, new Ch47Model());
   }

   public ResourceLocation getTextureLocation(Ch47Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }

   public void renderCubesOfBone(PoseStack poseStack, GeoBone bone, VertexConsumer buffer, int packedLight, int packedOverlay, int colour) {
      super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, colour);
      if (!bone.isHidden()) {
         BoneMeshes.render(BoneMeshes.get(MESHES), bone, poseStack, buffer, packedLight, packedOverlay, colour);
      }
   }
}
