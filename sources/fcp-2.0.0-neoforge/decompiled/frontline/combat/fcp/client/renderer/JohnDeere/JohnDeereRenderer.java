package frontline.combat.fcp.client.renderer.JohnDeere;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.JohnDeere.JohnDeereModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.JohnDeere.JohnDeereEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class JohnDeereRenderer extends VehicleRenderer<JohnDeereEntity> {
   public JohnDeereRenderer(Context renderManager) {
      super(renderManager, new JohnDeereModel());
   }

   public ResourceLocation getTextureLocation(JohnDeereEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
