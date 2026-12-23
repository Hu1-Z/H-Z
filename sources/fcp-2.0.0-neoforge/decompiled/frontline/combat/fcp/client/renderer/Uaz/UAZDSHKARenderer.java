package frontline.combat.fcp.client.renderer.Uaz;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Uaz.UAZDSHKAModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZDSHKAEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class UAZDSHKARenderer extends VehicleRenderer<UAZDSHKAEntity> {
   public UAZDSHKARenderer(Context renderManager) {
      super(renderManager, new UAZDSHKAModel());
   }

   public ResourceLocation getTextureLocation(UAZDSHKAEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
