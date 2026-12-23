package frontline.combat.fcp.client.renderer.Matv;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Matv.MATVTOWModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Matv.MATVTOWEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MATVTOWRenderer extends VehicleRenderer<MATVTOWEntity> {
   public MATVTOWRenderer(Context renderManager) {
      super(renderManager, new MATVTOWModel());
   }

   public ResourceLocation getTextureLocation(MATVTOWEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
