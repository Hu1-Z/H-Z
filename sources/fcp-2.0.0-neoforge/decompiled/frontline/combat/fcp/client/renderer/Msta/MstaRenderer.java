package frontline.combat.fcp.client.renderer.Msta;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Msta.MstaModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Msta.MstaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MstaRenderer extends VehicleRenderer<MstaEntity> {
   public MstaRenderer(Context renderManager) {
      super(renderManager, new MstaModel());
   }

   public ResourceLocation getTextureLocation(MstaEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
