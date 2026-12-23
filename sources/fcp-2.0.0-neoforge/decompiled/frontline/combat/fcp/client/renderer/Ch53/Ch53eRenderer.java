package frontline.combat.fcp.client.renderer.Ch53;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Ch53.Ch53eModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Ch53.Ch53eEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class Ch53eRenderer extends VehicleRenderer<Ch53eEntity> {
   public Ch53eRenderer(Context renderManager) {
      super(renderManager, new Ch53eModel());
   }

   public ResourceLocation getTextureLocation(Ch53eEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
