package frontline.combat.fcp.client.renderer.Matv;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Matv.MATVCrowsModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Matv.MATVCrowsEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MATVCrowsRenderer extends VehicleRenderer<MATVCrowsEntity> {
   public MATVCrowsRenderer(Context renderManager) {
      super(renderManager, new MATVCrowsModel());
   }

   public ResourceLocation getTextureLocation(MATVCrowsEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
