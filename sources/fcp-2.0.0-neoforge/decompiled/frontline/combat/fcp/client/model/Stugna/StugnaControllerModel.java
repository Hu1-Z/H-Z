package frontline.combat.fcp.client.model.Stugna;

import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Stugna.StugnaControllerEntity;
import net.minecraft.resources.ResourceLocation;

public class StugnaControllerModel extends FCPVehicleModel<StugnaControllerEntity> {
   public ResourceLocation getModelResource(StugnaControllerEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stugna_pc.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }
}
