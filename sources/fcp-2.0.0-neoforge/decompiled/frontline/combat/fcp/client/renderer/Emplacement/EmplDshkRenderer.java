package frontline.combat.fcp.client.renderer.Emplacement;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Emplacement.EmplDshkModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplDshkEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class EmplDshkRenderer extends VehicleRenderer<EmplDshkEntity> {
   public EmplDshkRenderer(Context ctx) {
      super(ctx, new EmplDshkModel());
   }

   public ResourceLocation getTextureLocation(EmplDshkEntity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
