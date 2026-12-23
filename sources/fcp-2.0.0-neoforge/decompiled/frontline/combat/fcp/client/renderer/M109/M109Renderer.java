package frontline.combat.fcp.client.renderer.M109;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.M109.M109Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.M109.M109Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class M109Renderer extends VehicleRenderer<M109Entity> {
   public M109Renderer(Context renderManager) {
      super(renderManager, new M109Model());
   }

   public ResourceLocation getTextureLocation(M109Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
