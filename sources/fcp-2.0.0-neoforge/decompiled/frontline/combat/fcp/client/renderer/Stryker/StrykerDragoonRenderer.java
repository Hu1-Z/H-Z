package frontline.combat.fcp.client.renderer.Stryker;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Stryker.StrykerDragoonModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerDragoonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class StrykerDragoonRenderer extends VehicleRenderer<StrykerDragoonEntity> {
   public StrykerDragoonRenderer(Context c) {
      super(c, new StrykerDragoonModel());
   }

   public ResourceLocation getTextureLocation(StrykerDragoonEntity e) {
      return FcpVehicleTexture.resolve(e, e.getCurrentTexture());
   }
}
