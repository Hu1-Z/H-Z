package frontline.combat.fcp.client.renderer.Btr;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Btr.BTR82ATModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Btr.BTR82ATEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class BTR82ATRenderer extends VehicleRenderer<BTR82ATEntity> {
   public BTR82ATRenderer(Context c) {
      super(c, new BTR82ATModel());
   }

   public ResourceLocation getTextureLocation(BTR82ATEntity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
