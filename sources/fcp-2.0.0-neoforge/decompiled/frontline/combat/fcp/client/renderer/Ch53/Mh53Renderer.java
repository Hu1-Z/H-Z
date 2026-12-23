package frontline.combat.fcp.client.renderer.Ch53;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Ch53.Mh53Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Ch53.Mh53Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class Mh53Renderer extends VehicleRenderer<Mh53Entity> {
   public Mh53Renderer(Context renderManager) {
      super(renderManager, new Mh53Model());
   }

   public ResourceLocation getTextureLocation(Mh53Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
