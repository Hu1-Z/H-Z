package frontline.combat.fcp.client.renderer.Brdm;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Brdm.Brdm2Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Brdm.Brdm2Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class Brdm2Renderer extends VehicleRenderer<Brdm2Entity> {
   public Brdm2Renderer(Context ctx) {
      super(ctx, new Brdm2Model());
   }

   public ResourceLocation getTextureLocation(Brdm2Entity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
