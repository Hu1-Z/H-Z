package frontline.combat.fcp.client.renderer.Kozak;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Kozak.Kozak5Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Kozak.Kozak5Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class Kozak5Renderer extends VehicleRenderer<Kozak5Entity> {
   public Kozak5Renderer(Context ctx) {
      super(ctx, new Kozak5Model());
   }

   public ResourceLocation getTextureLocation(Kozak5Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
