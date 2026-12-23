package frontline.combat.fcp.client.renderer.GazTigr;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.GazTigr.GazTigrMGModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrMGEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class GazTigrMGRenderer extends VehicleRenderer<GazTigrMGEntity> {
   public GazTigrMGRenderer(Context renderManager) {
      super(renderManager, new GazTigrMGModel());
   }

   public ResourceLocation getTextureLocation(GazTigrMGEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
