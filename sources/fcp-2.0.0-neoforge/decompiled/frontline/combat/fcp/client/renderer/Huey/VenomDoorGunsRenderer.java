package frontline.combat.fcp.client.renderer.Huey;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Huey.VenomDoorGunsModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Huey.VenomDoorGunsEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class VenomDoorGunsRenderer extends VehicleRenderer<VenomDoorGunsEntity> {
   public VenomDoorGunsRenderer(Context renderManager) {
      super(renderManager, new VenomDoorGunsModel());
   }

   public ResourceLocation getTextureLocation(VenomDoorGunsEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
