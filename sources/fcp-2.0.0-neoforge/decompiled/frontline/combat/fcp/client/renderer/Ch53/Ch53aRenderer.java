package frontline.combat.fcp.client.renderer.Ch53;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Ch53.Ch53aModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Ch53.Ch53aEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class Ch53aRenderer extends VehicleRenderer<Ch53aEntity> {
   public Ch53aRenderer(Context renderManager) {
      super(renderManager, new Ch53aModel());
   }

   public ResourceLocation getTextureLocation(Ch53aEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
