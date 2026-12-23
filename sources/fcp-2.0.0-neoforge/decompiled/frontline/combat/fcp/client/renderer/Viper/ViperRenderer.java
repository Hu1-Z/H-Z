package frontline.combat.fcp.client.renderer.Viper;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import frontline.combat.fcp.client.model.Viper.ViperModel;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.Viper.ViperEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class ViperRenderer extends VehicleRenderer<ViperEntity> {
   public ViperRenderer(Context renderManager) {
      super(renderManager, new ViperModel());
   }

   public ResourceLocation getTextureLocation(ViperEntity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }
}
