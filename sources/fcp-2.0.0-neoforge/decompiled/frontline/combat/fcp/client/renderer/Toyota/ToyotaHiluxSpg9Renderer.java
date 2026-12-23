package frontline.combat.fcp.client.renderer.Toyota;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Toyota.ToyotaHiluxSpg9Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxSpg9Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class ToyotaHiluxSpg9Renderer extends VehicleRenderer<ToyotaHiluxSpg9Entity> {
   public ToyotaHiluxSpg9Renderer(Context renderManager) {
      super(renderManager, new ToyotaHiluxSpg9Model());
   }

   public ResourceLocation getTextureLocation(ToyotaHiluxSpg9Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
