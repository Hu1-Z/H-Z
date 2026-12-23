package frontline.combat.fcp.client.renderer.Vena;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Vena.VenaModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Vena.VenaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class VenaRenderer extends VehicleRenderer<VenaEntity> {
   public VenaRenderer(Context renderManager) {
      super(renderManager, new VenaModel());
   }

   public ResourceLocation getTextureLocation(VenaEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
