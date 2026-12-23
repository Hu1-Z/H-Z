package frontline.combat.fcp.client.renderer.GenericSuv;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.GenericSuv.GenericSuvModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.GenericSuv.GenericSuvEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class GenericSuvRenderer extends VehicleRenderer<GenericSuvEntity> {
   public GenericSuvRenderer(Context renderManager) {
      super(renderManager, new GenericSuvModel());
   }

   public ResourceLocation getTextureLocation(GenericSuvEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
