package frontline.combat.fcp.client.renderer.TyphoonVdvUnarmed;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.TyphoonVdvUnarmed.TyphoonVdvUnarmedModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.TyphoonVdvUnarmed.TyphoonVdvUnarmedEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class TyphoonVdvUnarmedRenderer extends VehicleRenderer<TyphoonVdvUnarmedEntity> {
   public TyphoonVdvUnarmedRenderer(Context renderManager) {
      super(renderManager, new TyphoonVdvUnarmedModel());
   }

   public ResourceLocation getTextureLocation(TyphoonVdvUnarmedEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
