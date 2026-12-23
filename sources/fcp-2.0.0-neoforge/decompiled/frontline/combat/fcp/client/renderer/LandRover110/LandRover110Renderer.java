package frontline.combat.fcp.client.renderer.LandRover110;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.LandRover110.LandRover110Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.LandRover110.LandRover110Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LandRover110Renderer extends VehicleRenderer<LandRover110Entity> {
   public LandRover110Renderer(Context renderManager) {
      super(renderManager, new LandRover110Model());
   }

   public ResourceLocation getTextureLocation(LandRover110Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
