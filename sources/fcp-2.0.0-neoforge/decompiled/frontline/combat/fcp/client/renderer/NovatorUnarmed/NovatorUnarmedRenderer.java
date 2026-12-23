package frontline.combat.fcp.client.renderer.NovatorUnarmed;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.NovatorUnarmed.NovatorUnarmedModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.NovatorUnarmed.NovatorUnarmedEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class NovatorUnarmedRenderer extends VehicleRenderer<NovatorUnarmedEntity> {
   public NovatorUnarmedRenderer(Context renderManager) {
      super(renderManager, new NovatorUnarmedModel());
   }

   public ResourceLocation getTextureLocation(NovatorUnarmedEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
