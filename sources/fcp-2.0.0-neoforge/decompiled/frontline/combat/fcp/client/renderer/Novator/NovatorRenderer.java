package frontline.combat.fcp.client.renderer.Novator;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Novator.NovatorModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Novator.NovatorEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class NovatorRenderer extends VehicleRenderer<NovatorEntity> {
   public NovatorRenderer(Context renderManager) {
      super(renderManager, new NovatorModel());
   }

   public ResourceLocation getTextureLocation(NovatorEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
