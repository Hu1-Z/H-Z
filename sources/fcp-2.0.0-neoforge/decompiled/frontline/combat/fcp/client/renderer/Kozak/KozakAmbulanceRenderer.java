package frontline.combat.fcp.client.renderer.Kozak;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Kozak.KozakAmbulanceModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Kozak.KozakAmbulanceEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class KozakAmbulanceRenderer extends VehicleRenderer<KozakAmbulanceEntity> {
   public KozakAmbulanceRenderer(Context ctx) {
      super(ctx, new KozakAmbulanceModel());
   }

   public ResourceLocation getTextureLocation(KozakAmbulanceEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
