package frontline.combat.fcp.client.renderer.Ural;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Ural.UralKungModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Ural.UralKungEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class UralKungRenderer extends VehicleRenderer<UralKungEntity> {
   public UralKungRenderer(Context ctx) {
      super(ctx, new UralKungModel());
   }

   public ResourceLocation getTextureLocation(UralKungEntity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
