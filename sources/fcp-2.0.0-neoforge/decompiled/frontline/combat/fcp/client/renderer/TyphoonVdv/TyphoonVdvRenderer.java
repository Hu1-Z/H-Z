package frontline.combat.fcp.client.renderer.TyphoonVdv;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.TyphoonVdv.TyphoonVdvModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.TyphoonVdv.TyphoonVdvEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class TyphoonVdvRenderer extends VehicleRenderer<TyphoonVdvEntity> {
   public TyphoonVdvRenderer(Context renderManager) {
      super(renderManager, new TyphoonVdvModel());
   }

   public ResourceLocation getTextureLocation(TyphoonVdvEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
