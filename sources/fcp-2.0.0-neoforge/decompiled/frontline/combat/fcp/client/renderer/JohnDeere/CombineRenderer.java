package frontline.combat.fcp.client.renderer.JohnDeere;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.JohnDeere.CombineModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.JohnDeere.CombineEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class CombineRenderer extends VehicleRenderer<CombineEntity> {
   public CombineRenderer(Context renderManager) {
      super(renderManager, new CombineModel());
   }

   public ResourceLocation getTextureLocation(CombineEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
