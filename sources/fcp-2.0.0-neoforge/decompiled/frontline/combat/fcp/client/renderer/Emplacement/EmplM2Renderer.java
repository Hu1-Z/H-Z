package frontline.combat.fcp.client.renderer.Emplacement;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Emplacement.EmplM2Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplM2Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class EmplM2Renderer extends VehicleRenderer<EmplM2Entity> {
   public EmplM2Renderer(Context ctx) {
      super(ctx, new EmplM2Model());
   }

   public ResourceLocation getTextureLocation(EmplM2Entity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
