package frontline.combat.fcp.client.renderer.GazTigr;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.GazTigr.GazTigrGLModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrGLEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class GazTigrGLRenderer extends VehicleRenderer<GazTigrGLEntity> {
   public GazTigrGLRenderer(Context renderManager) {
      super(renderManager, new GazTigrGLModel());
   }

   public ResourceLocation getTextureLocation(GazTigrGLEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
