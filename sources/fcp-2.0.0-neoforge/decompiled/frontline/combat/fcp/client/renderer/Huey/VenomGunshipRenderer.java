package frontline.combat.fcp.client.renderer.Huey;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Huey.VenomGunshipModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Huey.VenomGunshipEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class VenomGunshipRenderer extends VehicleRenderer<VenomGunshipEntity> {
   public VenomGunshipRenderer(Context renderManager) {
      super(renderManager, new VenomGunshipModel());
   }

   public ResourceLocation getTextureLocation(VenomGunshipEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
