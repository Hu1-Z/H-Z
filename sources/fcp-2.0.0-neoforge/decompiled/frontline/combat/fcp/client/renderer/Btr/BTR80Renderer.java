package frontline.combat.fcp.client.renderer.Btr;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Btr.BTR80Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Btr.BTR80Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class BTR80Renderer extends VehicleRenderer<BTR80Entity> {
   public BTR80Renderer(Context c) {
      super(c, new BTR80Model());
   }

   public ResourceLocation getTextureLocation(BTR80Entity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
