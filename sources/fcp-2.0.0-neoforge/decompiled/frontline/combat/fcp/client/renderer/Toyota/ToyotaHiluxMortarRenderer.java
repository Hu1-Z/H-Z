package frontline.combat.fcp.client.renderer.Toyota;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Toyota.ToyotaHiluxMortarModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxMortarEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class ToyotaHiluxMortarRenderer extends VehicleRenderer<ToyotaHiluxMortarEntity> {
   public ToyotaHiluxMortarRenderer(Context c) {
      super(c, new ToyotaHiluxMortarModel());
   }

   public ResourceLocation getTextureLocation(ToyotaHiluxMortarEntity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
