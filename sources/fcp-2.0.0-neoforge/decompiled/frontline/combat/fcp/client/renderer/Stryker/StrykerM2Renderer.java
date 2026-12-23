package frontline.combat.fcp.client.renderer.Stryker;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Stryker.StrykerM2Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerM2Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class StrykerM2Renderer extends VehicleRenderer<StrykerM2Entity> {
   public StrykerM2Renderer(Context renderManager) {
      super(renderManager, new StrykerM2Model());
   }

   public ResourceLocation getTextureLocation(StrykerM2Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
