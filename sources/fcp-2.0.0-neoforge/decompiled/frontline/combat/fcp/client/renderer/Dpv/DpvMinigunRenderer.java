package frontline.combat.fcp.client.renderer.Dpv;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Dpv.DpvMinigunModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Dpv.DpvMinigunEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class DpvMinigunRenderer extends VehicleRenderer<DpvMinigunEntity> {
   public DpvMinigunRenderer(Context ctx) {
      super(ctx, new DpvMinigunModel());
   }

   public ResourceLocation getTextureLocation(DpvMinigunEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
