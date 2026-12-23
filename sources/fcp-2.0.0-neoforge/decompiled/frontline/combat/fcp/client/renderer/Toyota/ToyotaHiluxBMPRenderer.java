package frontline.combat.fcp.client.renderer.Toyota;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Toyota.ToyotaHiluxBMPModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxBMPEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class ToyotaHiluxBMPRenderer extends VehicleRenderer<ToyotaHiluxBMPEntity> {
   public ToyotaHiluxBMPRenderer(Context renderManager) {
      super(renderManager, new ToyotaHiluxBMPModel());
   }

   public ResourceLocation getTextureLocation(ToyotaHiluxBMPEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
