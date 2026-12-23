package frontline.combat.fcp.client.renderer.Uaz;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Uaz.UAZSPG9Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZSPG9Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class UAZSPG9Renderer extends VehicleRenderer<UAZSPG9Entity> {
   public UAZSPG9Renderer(Context renderManager) {
      super(renderManager, new UAZSPG9Model());
   }

   public ResourceLocation getTextureLocation(UAZSPG9Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
